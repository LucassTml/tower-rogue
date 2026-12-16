package io.github.lucasstml.towerrogue.tools;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.BattleCommand;
import io.github.lucasstml.towerrogue.battle.BattleMap;
import io.github.lucasstml.towerrogue.battle.Enemy;
import io.github.lucasstml.towerrogue.battle.Lane;
import io.github.lucasstml.towerrogue.battle.Tower;
import io.github.lucasstml.towerrogue.content.AttackKind;
import io.github.lucasstml.towerrogue.content.PowerDef;
import io.github.lucasstml.towerrogue.content.Rarity;
import io.github.lucasstml.towerrogue.content.Stat;
import io.github.lucasstml.towerrogue.content.StatSheet;
import io.github.lucasstml.towerrogue.content.TowerDef;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A simple deterministic bot used for headless verification and balance reports. It builds
 * on the tiles that see the most path, rotates through its blueprints, upgrades when it
 * has spare mana, casts powers at the densest group and starts waves as soon as it is ready. It is intentionally "average":
 * if the bot can win a fight, a thoughtful player can too.
 */
public final class AutoPlayer {
    private final Battle battle;
    /** Path length within reach of every tile, per tower radius (in fifths of a tile) and layer. */
    private final Map<Integer, double[][]> coverage = new HashMap<>();
    private final List<String> blueprints;
    private int rotation;
    private int branchToggle;

    public AutoPlayer(Battle battle) {
        this.battle = battle;
        this.blueprints = new ArrayList<>(battle.config().blueprints().keySet());
    }

    /** Samples every lane (flight lines at lower weight) and counts, per tile, how much path lies within {@code range}. */
    private double[][] coverage(double range, boolean air) {
        int bucket = (int) Math.round(Math.min(range, 6) * 5);
        return coverage.computeIfAbsent(bucket * 2 + (air ? 1 : 0), k -> {
            double[][] c = new double[BattleMap.COLS][BattleMap.ROWS];
            for (Lane lane : battle.map().groundLanes()) addCoverage(c, lane, 1.0, bucket / 5.0);
            if (air) for (Lane lane : battle.map().airLanes()) addCoverage(c, lane, 0.6, bucket / 5.0);
            return c;
        });
    }

    private static void addCoverage(double[][] c, Lane lane, double weight, double range) {
        double[] p = new double[2];
        for (double d = 0; d < lane.length(); d += 0.25) {
            lane.positionAt(d, p);
            for (int x = 0; x < BattleMap.COLS; x++) {
                for (int y = 0; y < BattleMap.ROWS; y++) {
                    double dx = x + 0.5 - p[0], dy = y + 0.5 - p[1];
                    if (dx * dx + dy * dy <= range * range) c[x][y] += weight;
                }
            }
        }
    }

    /** Call once per tick before {@link Battle#step()}. */
    public void think() {
        if (battle.tick() % 20 != 0) return;
        Battle.State s = battle.state();
        if (s == Battle.State.WON || s == Battle.State.LOST) return;
        if (s == Battle.State.WAVE) castPowers();
        buildAndUpgrade();
        if (s == Battle.State.PREP && battle.canStartWave()) submit(new BattleCommand.StartWave());
    }

    // ------------------------------------------------------------------ powers

    private void castPowers() {
        for (int i = 0; i < battle.powers().size(); i++) {
            PowerDef p = battle.powers().get(i);
            if (battle.powerCooldown(i) > 0 || battle.mana() < p.manaCost()) continue;
            if (p.targeted()) {
                Enemy at = densest(p.radius());
                if (at != null) submit(new BattleCommand.CastPower(i, at.x, at.y));
            } else if (worthCasting(p)) {
                submit(new BattleCommand.CastPower(i, 0, 0));
            }
        }
    }

    /** Centre of the best cluster, or null if nothing is worth a power yet. */
    private Enemy densest(double radius) {
        Enemy best = null;
        double bestValue = 0;
        for (Enemy e : battle.enemies()) {
            if (!e.alive || e.hidden > 0 || e.invulnerable > 0) continue;
            double value = 0;
            for (Enemy o : battle.targeting().inRadius(e.x, e.y, radius, 2, battle.enemies())) value += threat(o);
            if (value > bestValue) {
                bestValue = value;
                best = e;
            }
        }
        return bestValue >= 3 ? best : null;
    }

    private static double threat(Enemy e) {
        double t = e.boss() ? 4 : e.elite() ? 2 : 1;
        return t * (0.5 + 0.5 * e.hpFraction()) * (e.progress() > 0.75 ? 2 : 1);
    }

    private boolean worthCasting(PowerDef p) {
        double threat = 0, nearest = 0;
        for (Enemy e : battle.enemies()) {
            if (!e.alive) continue;
            threat += threat(e);
            nearest = Math.max(nearest, e.progress());
        }
        return switch (p.effects().get(0).type()) {
            case "heal" -> battle.hp() <= battle.maxHp() - 3;
            case "mana" -> true;
            case "shield" -> nearest > 0.8;
            default -> threat >= 6;
        };
    }

    // ------------------------------------------------------------------ building

    private void buildAndUpgrade() {
        for (int guard = 0; guard < 12; guard++) {
            if (savingUp()) return;
            boolean acted = false;
            // Keep a reserve once a few towers exist, so upgrades also happen.
            if (battle.towers().size() < 4 + battle.wavesStarted() * 2) acted = tryBuild();
            if (!acted) acted = tryUpgrade();
            if (!acted) acted = tryBuild();
            if (!acted) return;
        }
    }

    /** With a basic defense standing and no pressure, waits for the mana an epic or legendary tower costs. */
    private boolean savingUp() {
        if (battle.towers().size() < 4 || battle.wavesStarted() == 0 || battle.hp() < battle.config().hp() * 0.8) return false;
        for (String id : blueprints) {
            TowerDef def = battle.content().tower(id);
            if (def.rarity() != Rarity.EPIC && def.rarity() != Rarity.LEGENDARY) continue;
            boolean built = false;
            for (Tower t : battle.towers()) built |= t.def == def;
            if (!built) return battle.mana() < battle.buildCost(def);
        }
        return false;
    }

    /**
     * Picks the affordable blueprint with the best damage per mana, favouring anti-air when
     * the next wave has flyers and penalising types already built (keeps the board varied).
     */
    private boolean tryBuild() {
        boolean flyersNext = false;
        for (var g : battle.nextWavePreview()) if (battle.content().enemy(g.enemyId()).flying()) flyersNext = true;
        String bestId = null;
        double bestValue = -1;
        for (String id : blueprints) {
            TowerDef def = battle.content().tower(id);
            if (def.kind() == AttackKind.GENERATOR && battle.wavesStarted() > 2) continue;
            if (def.kind() == AttackKind.SUPPORT && battle.towers().size() < 2) continue;
            int cost = battle.buildCost(def);
            if (battle.mana() < cost) continue;
            StatSheet stats = battle.previewStats(def, false);
            double dps = expectedDps(def, stats);
            if (flyersNext && stats.flag(Stat.HIT_AIR)) dps *= 1.6;
            int built = 0;
            for (Tower t : battle.towers()) if (t.def == def) built++;
            double value = dps / Math.max(1, cost) * Math.pow(0.8, built) * (1 + 0.01 * ((rotation + id.length()) % 7));
            if (value > bestValue) {
                bestValue = value;
                bestId = id;
            }
        }
        if (bestId == null) return false;
        TowerDef def = battle.content().tower(bestId);
        int[] tile = bestTile(def);
        if (tile == null) return false;
        rotation++;
        return submit(new BattleCommand.Place(bestId, tile[0], tile[1]));
    }

    /** Rough damage per second against a typical group of enemies. */
    private static double expectedDps(TowerDef def, StatSheet s) {
        double area = 1 + Math.min(1.5, s.get(Stat.SPLASH)) * 1.5;
        double wide = 1 + Math.min(4, s.get(Stat.RANGE)) * 0.6;
        double hits = switch (def.kind()) {
            case SUPPORT, GENERATOR -> 0;
            case PROJECTILE -> (s.get(Stat.MULTISHOT) + s.get(Stat.BOUNCE) * 0.6) * area * (1 + s.get(Stat.LINGER) * 0.2);
            case CHAIN -> 1 + s.get(Stat.CHAIN) * 0.6;
            case PULSE, FIELD -> wide;
            case CONE -> 1 + (wide - 1) * Math.min(1, s.get(Stat.CONE) / 120);
            case BEAM -> 1 + s.get(Stat.SPLIT) * 0.5;
            case LINE -> 2.5;
            case SAW -> 2.5 * s.get(Stat.MULTISHOT);
            case TRAP -> area;
            case SWARM -> 1 + s.get(Stat.BOUNCE);
            case CLOUD -> area * s.get(Stat.CHARGES);
            case VORTEX -> area * s.get(Stat.LINGER) / 0.3;
        };
        double perHit = s.get(Stat.DAMAGE) + s.get(Stat.HP_PCT) * 150;
        double dps = perHit / s.effectiveCooldown() * hits * (1 + 0.5 * s.get(Stat.RAMP_MAX)) * (1 + 0.6 * s.get(Stat.SPIN_MAX));
        if (!def.onHit().isEmpty()) dps *= 1.4;
        // Auras and economy are worth about as much as an average tower of their price.
        return hits == 0 ? def.cost() * 0.11 : s.get(Stat.SUPPORT_RANGE) > 0 ? dps + def.cost() * 0.08 : dps;
    }

    private boolean tryUpgrade() {
        Tower best = null;
        double bestScore = -1;
        for (Tower t : battle.towers()) {
            if (t.isMaxLevel() && t.branch() != null) continue;
            double score = coverage(2.6, true)[t.cx][t.cy] * (1 + t.def.rarity().ordinal() * 0.1) - t.level() * 5;
            if (score > bestScore) {
                bestScore = score;
                best = t;
            }
        }
        if (best == null) return false;
        if (!best.isMaxLevel()) {
            if (battle.mana() < battle.upgradeCost(best)) return false;
            return submit(new BattleCommand.Upgrade(best.id));
        }
        if (best.def.branches().isEmpty()) return false;
        int idx = branchToggle++ % 2;
        if (battle.mana() < battle.branchCost(best, idx)) return false;
        return submit(new BattleCommand.ChooseBranch(best.id, idx));
    }

    private int[] bestTile(TowerDef def) {
        StatSheet s = battle.previewStats(def, false);
        boolean passive = def.kind() == AttackKind.SUPPORT || def.kind() == AttackKind.GENERATOR;
        boolean aura = s.get(Stat.SUPPORT_DAMAGE) > 0 || s.get(Stat.SUPPORT_SPEED) > 0 || s.get(Stat.SUPPORT_RANGE) > 0
                || s.get(Stat.WEALTH) > 0 || s.get(Stat.RALLY_TIME) > 0;
        double[][] reach = coverage(passive ? 2.6 : s.get(Stat.RANGE), s.flag(Stat.HIT_AIR) || passive);
        int[] best = null;
        double bestScore = -1;
        for (int x = 0; x < BattleMap.COLS; x++) {
            for (int y = 0; y < BattleMap.ROWS; y++) {
                if (!battle.map().buildable(x, y) || battle.towerAt(x, y) != null) continue;
                double score = reach[x][y];
                if (aura) score = neighbours(x, y, s.get(Stat.RANGE)) * (passive ? 10 : 3) + reach[x][y] * (passive ? 0.1 : 1);
                // An economy tower should not take the best spot.
                else if (passive) score = 100 - reach[x][y];
                if (battle.map().tile(x, y) == BattleMap.Tile.RUNE) score *= passive && !aura ? 0.5 : 1.2;
                if (score > bestScore) {
                    bestScore = score;
                    best = new int[]{x, y};
                }
            }
        }
        return best;
    }

    private int neighbours(int x, int y, double range) {
        int n = 0;
        for (Tower t : battle.towers()) if (Math.hypot(t.cx - x, t.cy - y) <= range) n++;
        return n;
    }

    private boolean submit(BattleCommand c) {
        int before = battle.commandLog().size();
        battle.submit(c);
        battle.processCommands();
        return battle.commandLog().size() > before;
    }
}
