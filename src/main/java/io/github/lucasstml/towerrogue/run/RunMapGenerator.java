package io.github.lucasstml.towerrogue.run;

import io.github.lucasstml.towerrogue.content.NodeType;
import io.github.lucasstml.towerrogue.core.Rng;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Slay-the-Spire-style map generation.
 *
 * <ol>
 *   <li>Roll a {@link Layout}: the shape (width, number of paths) and the temper (type weights,
 *       where the treasure is) of this act, so acts do not all read the same.</li>
 *   <li>Trace several random walks from the bottom floor to the top; each step moves to the
 *       column below-left, below or below-right. A step that would cross an existing edge
 *       picks another direction, so the drawn map never has crossing lines.</li>
 *   <li>The union of visited cells becomes the node graph; every top node links to the boss.</li>
 *   <li>Node types are assigned floor by floor with fixed anchors (first floor = combat,
 *       last = campfire) and weighted random types elsewhere, re-rolling when a rule is broken
 *       (no elite before floor 2, no two shops/elites/campfires in a row).</li>
 * </ol>
 */
public final class RunMapGenerator {
    /** Maps of saves written before layouts existed; must keep producing the same graph. */
    public static final int STYLE_CLASSIC = 1;
    public static final int STYLE_LAYOUTS = 2;

    private enum Treasure {
        /** A whole treasure floor in the middle of the act. */
        MIDDLE,
        /** The middle floor alternates treasure with elites: the chest is a choice, not a given. */
        GUARDED,
        /** Only a few chests, anywhere after the first two floors. */
        SCATTERED
    }

    /** Cumulative weights are read in the order combat, event, elite, shop, rest. */
    private record Layout(String name, double weight, int width, int paths, Treasure treasure,
                          double combat, double event, double elite, double shop, double rest) {
    }

    private static final Layout CLASSIC = new Layout("The Old Road", 30, 5, 6, Treasure.MIDDLE, 45, 22, 14, 9, 10);
    private static final List<Layout> LAYOUTS = List.of(
            CLASSIC,
            new Layout("The Narrow Pass", 15, 4, 4, Treasure.GUARDED, 42, 18, 22, 9, 9),
            new Layout("The Crossroads", 17, 6, 8, Treasure.MIDDLE, 42, 25, 12, 10, 11),
            new Layout("The Whispering Way", 14, 5, 6, Treasure.SCATTERED, 30, 44, 9, 8, 9),
            new Layout("The Warpath", 12, 5, 5, Treasure.GUARDED, 44, 9, 31, 7, 9),
            new Layout("The Trade Route", 12, 5, 7, Treasure.SCATTERED, 43, 20, 11, 19, 7));

    private RunMapGenerator() {
    }

    public static RunMap generate(Rng rng, int floors) {
        return generate(rng, floors, STYLE_LAYOUTS);
    }

    public static RunMap generate(Rng rng, int floors, int style) {
        Layout layout = style == STYLE_CLASSIC ? CLASSIC : rng.weighted(LAYOUTS, Layout::weight);
        int width = layout.width();
        int[][] ids = new int[floors][width];
        for (int[] row : ids) java.util.Arrays.fill(row, -1);
        List<RunMap.Node> nodes = new ArrayList<>();
        Set<Long> edges = new HashSet<>();

        int firstStart = rng.nextInt(width);
        for (int p = 0; p < layout.paths(); p++) {
            int col = p == 0 ? firstStart : rng.nextInt(width);
            if (p == 1) {
                while (col == firstStart) col = rng.nextInt(width);
            }
            node(nodes, ids, 0, col, rng);
            for (int f = 0; f < floors - 1; f++) {
                List<Integer> options = new ArrayList<>();
                for (int d = -1; d <= 1; d++) {
                    int c = col + d;
                    if (c >= 0 && c < width) options.add(c);
                }
                rng.shuffle(options);
                int chosen = options.get(0);
                for (int c : options) {
                    // Crossing check: going (f,col)->(f+1,c) crosses an existing (f,c)->(f+1,col).
                    if (c == col || !edges.contains(edgeKey(f, c, col))) {
                        chosen = c;
                        break;
                    }
                }
                RunMap.Node from = node(nodes, ids, f, col, rng);
                RunMap.Node to = node(nodes, ids, f + 1, chosen, rng);
                if (!from.next.contains(to.id)) from.next.add(to.id);
                edges.add(edgeKey(f, col, chosen));
                col = chosen;
            }
        }
        RunMap.Node boss = new RunMap.Node(nodes.size(), floors, width / 2, 0, 0);
        boss.type = NodeType.BOSS;
        nodes.add(boss);
        for (RunMap.Node n : nodes) {
            if (n.floor == floors - 1) n.next.add(boss.id);
            n.next.sort(Integer::compare);
        }
        RunMap map = new RunMap(nodes, floors, width, boss.id, layout.name());
        assignTypes(map, layout, rng);
        return map;
    }

    private static RunMap.Node node(List<RunMap.Node> nodes, int[][] ids, int floor, int col, Rng rng) {
        if (ids[floor][col] >= 0) return nodes.get(ids[floor][col]);
        RunMap.Node n = new RunMap.Node(nodes.size(), floor, col, rng.range(-0.22, 0.22), rng.range(-0.18, 0.18));
        nodes.add(n);
        ids[floor][col] = n.id;
        return n;
    }

    private static long edgeKey(int floor, int fromCol, int toCol) {
        return ((long) floor << 16) | ((long) fromCol << 8) | toCol;
    }

    private static void assignTypes(RunMap map, Layout layout, Rng rng) {
        int floors = map.floors();
        int treasureFloor = floors / 2;
        List<RunMap.Node> ordered = new ArrayList<>(map.nodes());
        ordered.sort((a, b) -> a.floor != b.floor ? Integer.compare(a.floor, b.floor) : Integer.compare(a.col, b.col));
        boolean chest = true;
        for (RunMap.Node n : ordered) {
            if (n.type == NodeType.BOSS) continue;
            if (n.floor == 0) n.type = NodeType.COMBAT;
            else if (n.floor == floors - 1) n.type = NodeType.REST;
            else if (n.floor == treasureFloor && layout.treasure() == Treasure.MIDDLE) n.type = NodeType.TREASURE;
            else if (n.floor == treasureFloor && layout.treasure() == Treasure.GUARDED) {
                n.type = chest ? NodeType.TREASURE : NodeType.ELITE;
                chest = !chest;
            } else n.type = rollType(map, layout, n, rng, floors);
        }
        if (layout.treasure() == Treasure.SCATTERED) scatterTreasure(map, rng, floors);
        ensure(map, rng, NodeType.SHOP, floors);
        ensure(map, rng, NodeType.ELITE, floors);
    }

    private static NodeType rollType(RunMap map, Layout w, RunMap.Node n, Rng rng, int floors) {
        List<RunMap.Node> parents = map.parentsOf(n);
        for (int attempt = 0; attempt < 12; attempt++) {
            double roll = rng.nextDouble() * 100;
            NodeType t;
            if (roll < w.combat()) t = NodeType.COMBAT;
            else if (roll < w.combat() + w.event()) t = NodeType.EVENT;
            else if (roll < w.combat() + w.event() + w.elite()) t = NodeType.ELITE;
            else if (roll < w.combat() + w.event() + w.elite() + w.shop()) t = NodeType.SHOP;
            else t = NodeType.REST;
            if (t == NodeType.ELITE && n.floor < 2) continue;
            if (t == NodeType.REST && (n.floor < 2 || n.floor >= floors - 2)) continue;
            boolean repeats = false;
            if (t == NodeType.ELITE || t == NodeType.SHOP || t == NodeType.REST) {
                for (RunMap.Node p : parents) if (p.type == t) repeats = true;
            }
            if (!repeats) return t;
        }
        return NodeType.COMBAT;
    }

    /** Turns two to four plain nodes, on different floors when possible, into chests. */
    private static void scatterTreasure(RunMap map, Rng rng, int floors) {
        int left = rng.range(2, 4);
        Set<Integer> used = new HashSet<>();
        for (int pass = 0; pass < 2 && left > 0; pass++) {
            List<RunMap.Node> plain = plainNodes(map, floors);
            rng.shuffle(plain);
            for (RunMap.Node n : plain) {
                if (left == 0 || (pass == 0 && !used.add(n.floor))) continue;
                n.type = NodeType.TREASURE;
                left--;
            }
        }
    }

    private static List<RunMap.Node> plainNodes(RunMap map, int floors) {
        List<RunMap.Node> out = new ArrayList<>();
        for (RunMap.Node n : map.nodes()) {
            if ((n.type == NodeType.COMBAT || n.type == NodeType.EVENT) && n.floor >= 2 && n.floor <= floors - 2) out.add(n);
        }
        return out;
    }

    /** Guarantees at least one node of the type exists, converting a plain node if needed. */
    private static void ensure(RunMap map, Rng rng, NodeType type, int floors) {
        for (RunMap.Node n : map.nodes()) if (n.type == type) return;
        List<RunMap.Node> candidates = plainNodes(map, floors);
        if (candidates.isEmpty() && type == NodeType.SHOP) {
            // Every plain node is taken: a shop matters more than one of several elites or the first fork.
            int elites = 0;
            for (RunMap.Node n : map.nodes()) if (n.type == NodeType.ELITE) elites++;
            for (RunMap.Node n : map.nodes()) {
                if ((n.type == NodeType.ELITE && elites > 1) || n.floor == 1) candidates.add(n);
            }
        }
        if (!candidates.isEmpty()) rng.pick(candidates).type = type;
    }
}
