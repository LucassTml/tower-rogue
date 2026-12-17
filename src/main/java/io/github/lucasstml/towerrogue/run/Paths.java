package io.github.lucasstml.towerrogue.run;

import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.PathDef;

import java.util.ArrayList;
import java.util.List;

/**
 * Rules of the route beyond act 4 (doors from data/paths.json): which doors a run is shown, which
 * of them open, and the two key halves. Pure functions of the content and the run state.
 */
public final class Paths {
    /** Pseudo door: leave at the Crossroads and end the run as a win. */
    public static final String LEAVE = "leave";
    /** Key halves: the Gatekeeper's and the Locked Door's. */
    public static final String GATE_HALF = "gate", DOOR_HALF = "door";
    public static final List<String> HALVES = List.of(GATE_HALF, DOOR_HALF);
    /** Old profiles unlocked act 5 (the Heart) directly; that unlock now opens the Crossroads. */
    public static final String LEGACY_ACT5 = "act5", CROSSROADS = "crossroads";

    private Paths() {
    }

    /** A door the run knows about: its unlock was in the profile when the run started. */
    public static boolean known(RunState run, PathDef.Door d) {
        return run.pathUnlocks.contains(d.requires());
    }

    /** The door can be walked through right now. */
    public static boolean open(Content content, RunState run, PathDef.Door d) {
        return known(run, d) && (!d.keys() || run.keys.containsAll(HALVES))
                && d.act() <= content.actCount() && content.hasBiome(d.biome());
    }

    /** Doors shown when the boss of {@code act} falls: all doors into the next act, once any of them is known. */
    public static List<String> doorsAfter(Content content, RunState run, int act) {
        List<String> out = new ArrayList<>();
        List<PathDef.Door> into = content.paths().doorsInto(act + 1);
        boolean any = false;
        for (PathDef.Door d : into) any |= known(run, d) && content.hasBiome(d.biome());
        if (!any) return out;
        for (PathDef.Door d : into) out.add(d.id());
        return out;
    }

    /** The key halves can turn up in this run. */
    public static boolean keyHunt(Content content, RunState run) {
        String k = content.paths().keyUnlock();
        return k != null && run.pathUnlocks.contains(k);
    }

    /** Path unlocks of a profile's unlock list, as a run snapshots them. */
    public static List<String> unlocksOf(Content content, java.util.Collection<String> unlocked) {
        List<String> out = new ArrayList<>();
        for (String u : content.paths().unlocks()) {
            if (unlocked.contains(u) || u.equals(CROSSROADS) && unlocked.contains(LEGACY_ACT5)) out.add(u);
        }
        return out;
    }

    /** The door the run is behind (the last one taken), or null. */
    public static PathDef.Door current(Content content, RunState run) {
        if (run.route.isEmpty()) return null;
        String id = run.route.get(run.route.size() - 1);
        return content.paths().hasDoor(id) ? content.paths().door(id) : null;
    }

    /**
     * Nodes among {@code options} on the way to this act's Gatekeeper or Locked Door, or all of them when
     * neither is ahead. For bots that should find the key halves.
     */
    public static List<RunMap.Node> towardSecrets(RunController ctl, List<RunMap.Node> options) {
        RunState s = ctl.state();
        List<RunMap.Node> out = new ArrayList<>();
        for (RunMap.Node n : options) {
            if (leads(ctl.map(), n, s.gatekeeperNode) || leads(ctl.map(), n, s.lockedDoorNode)) out.add(n);
        }
        return out.isEmpty() ? options : out;
    }

    private static boolean leads(RunMap map, RunMap.Node from, int target) {
        if (target < 0) return false;
        if (from.id == target) return true;
        for (int id : from.next) if (leads(map, map.node(id), target)) return true;
        return false;
    }
}
