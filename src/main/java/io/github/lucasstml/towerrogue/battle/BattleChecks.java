package io.github.lucasstml.towerrogue.battle;

import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.ContentLoader;
import io.github.lucasstml.towerrogue.content.EncounterKind;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.rules.Modifiers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Small self-checks of battle rules that are easy to break and hard to see in play: clearing
 * rocks, flight routes, zero-HP forms and minions released at the gate.
 * Run with {@code java -cp <classes> io.github.lucasstml.towerrogue.battle.BattleChecks}; exit code = failures.
 */
public final class BattleChecks {
    private int failures;

    private BattleChecks() {
    }

    public static void main(String[] args) {
        System.exit(run(ContentLoader.loadDefault()));
    }

    public static int run(Content content) {
        BattleChecks c = new BattleChecks();
        c.clearing(content);
        c.flight(content);
        c.zeroHp(content);
        c.gate(content);
        System.out.println(c.failures == 0 ? "battle checks passed" : c.failures + " battle check(s) failed");
        return c.failures;
    }

    private void check(boolean ok, String what) {
        if (!ok) failures++;
        System.out.println((ok ? "  ok    " : "  FAIL  ") + what);
    }

    private static Battle battle(Content content, long seed, int act) {
        ActDef biome = content.biomes(act).get(0);
        Map<String, Integer> bp = new LinkedHashMap<>();
        for (String id : content.balance().starterTowers) bp.put(id, 0);
        BattleConfig cfg = new BattleConfig(seed, act, biome.id(), EncounterKind.NORMAL, 3, null, bp, List.of(),
                new Modifiers(), List.of(), 30, 30);
        return new Battle(content, cfg);
    }

    private void clearing(Content content) {
        Battle b = null;
        int[] rock = null, rune = null, road = null;
        for (long seed = 1; seed < 200 && (rock == null || rune == null); seed++) {
            b = battle(content, seed, 1);
            rock = rune = road = null;
            for (int x = 0; x < BattleMap.COLS; x++) {
                for (int y = 0; y < BattleMap.ROWS; y++) {
                    BattleMap.Tile t = b.map().tile(x, y);
                    if (t == BattleMap.Tile.ROCK && rock == null) rock = new int[]{x, y};
                    if (t == BattleMap.Tile.RUNE && rune == null) rune = new int[]{x, y};
                    if (t == BattleMap.Tile.PATH && road == null) road = new int[]{x, y};
                }
            }
        }
        if (rock == null || rune == null) {
            check(false, "a map with a rock and a rune");
            return;
        }
        int mana = b.mana(), cost = b.clearCost(), rocks = b.map().rockCount();
        b.submit(new BattleCommand.ClearObstacle(rune[0], rune[1]));
        b.submit(new BattleCommand.ClearObstacle(road[0], road[1]));
        b.processCommands();
        check(b.mana() == mana && b.map().tile(rune[0], rune[1]) == BattleMap.Tile.RUNE, "runes and roads cannot be cleared");
        b.submit(new BattleCommand.ClearObstacle(rock[0], rock[1]));
        b.processCommands();
        check(b.mana() == mana - cost && b.map().tile(rock[0], rock[1]) == BattleMap.Tile.GRASS
                && b.map().rockCount() == rocks - 1, "clearing a rock costs " + cost + " mana and leaves grass");
        check(b.clearCost() > cost, "the next rock costs more (" + b.clearCost() + ")");
        TowerDef archer = content.tower(content.balance().starterTowers.get(0));
        check(b.placementProblem(archer, rock[0], rock[1]) == null, "a tower can be built on a cleared rock");
        check(battle(content, 1, 3).clearCost() > battle(content, 1, 1).clearCost(), "rocks cost more in later acts");
    }

    private void flight(Content content) {
        boolean ends = true, ratio = true, board = true, same = true;
        double lo = 9, hi = 0;
        for (long seed = 1; seed <= 60; seed++) {
            Battle b = battle(content, seed, 1 + (int) (seed % 5));
            BattleMap m = b.map();
            for (int lane = 0; lane < m.laneCount(); lane++) {
                Lane line = m.airLanes().get(lane);
                Lane r = m.flightRoute(lane, io.github.lucasstml.towerrogue.core.Rng.derive(seed, "f" + lane));
                Lane again = m.flightRoute(lane, io.github.lucasstml.towerrogue.core.Rng.derive(seed, "f" + lane));
                same &= r.length() == again.length();
                int last = r.pointCount() - 1;
                ends &= r.pointX(0) == line.pointX(0) && r.pointY(0) == line.pointY(0)
                        && Math.abs(r.pointX(last) - (m.baseX() + 0.5)) < 1e-9 && Math.abs(r.pointY(last) - (m.baseY() + 0.5)) < 1e-9;
                double q = r.length() / line.length();
                lo = Math.min(lo, q);
                hi = Math.max(hi, q);
                ratio &= q >= 1.2 && q <= 1.65;
                for (int i = 1; i < last; i++) {
                    board &= r.pointX(i) >= Math.min(0.39, line.pointX(0)) && r.pointX(i) <= BattleMap.COLS - 0.39
                            && r.pointY(i) >= Math.min(0.39, line.pointY(0)) && r.pointY(i) <= Math.max(BattleMap.ROWS - 0.39, line.pointY(0));
                }
            }
        }
        check(ends, "flight routes start at the spawn and end at the castle");
        check(ratio, String.format("flight routes are 1.2-1.65x the straight line (seen %.2f-%.2f)", lo, hi));
        check(board, "flight routes stay on the board");
        check(same, "flight routes are deterministic");
    }

    private void zeroHp(Content content) {
        Battle b = battle(content, 7, 1);
        Enemy e = b.spawn(content.enemy("grunt"), 0, 0, List.of(), 0, 0);
        check(e.maxHp >= 1 && e.hp >= 1 && e.hpFraction() == 1, "an enemy (or boss form) scaled to zero HP still has 1 HP");
    }

    private void gate(Content content) {
        Battle b = battle(content, 11, 1);
        Enemy carrier = b.spawn(content.enemy("war_wagon"), 0, 0, List.of(), 1, 0);
        carrier.setDist(carrier.lane().length() - 0.1);
        int before = b.enemies().size();
        b.summon(carrier, "grunt", 3, 2);
        boolean ok = b.enemies().size() == before + 3;
        for (int i = before; i < b.enemies().size(); i++) ok &= b.enemies().get(i).remaining() >= 0.99;
        check(ok, "minions released at the gate land at least a tile before it");
        Enemy bat = b.spawn(content.enemy("bat"), 0, 0, List.of(), 1, 0);
        b.summon(bat, "bat", 2);
        Enemy child = b.enemies().get(b.enemies().size() - 1);
        check(child.lane() == bat.lane() && Math.abs(child.x - bat.x) < 0.6, "a flyer born from a flyer keeps to its route");
    }
}
