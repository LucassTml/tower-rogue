package io.github.lucasstml.towerrogue.tools;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.BattleCommand;
import io.github.lucasstml.towerrogue.battle.BattleMap;
import io.github.lucasstml.towerrogue.battle.Enemy;
import io.github.lucasstml.towerrogue.battle.Lane;
import io.github.lucasstml.towerrogue.battle.Tower;
import io.github.lucasstml.towerrogue.battle.Ward;
import io.github.lucasstml.towerrogue.content.AttackKind;
import io.github.lucasstml.towerrogue.content.DamageType;
import io.github.lucasstml.towerrogue.content.OnHitDef;
import io.github.lucasstml.towerrogue.content.PowerDef;
import io.github.lucasstml.towerrogue.content.Stat;
import io.github.lucasstml.towerrogue.content.StatSheet;
import io.github.lucasstml.towerrogue.content.TowerDef;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A simple deterministic bot used for headless verification and balance reports. It compares every
 * tower it could build (at most two of a type) with every upgrade and specialization it could buy and
 * takes the one that adds the most damage per mana, saving up when something much better is close.
 * It casts powers at the densest group and starts waves as soon as the last one is dead. It never
 * sells, never aims and never calls early, so it is "average": if the bot can win a fight, a
 * thoughtful player can too.
 */
public final class AutoPlayer {
    private final Battle battle;
    /** Path length within reach of every tile, per tower radius (in fifths of a tile) and layer. */
    private final Map<Integer, double[][]> coverage = new HashMap<>();
    private final List<String> blueprints;
    /** Wards met so far in this battle. */
    private final Set<Ward> wards = new LinkedHashSet<>();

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
            if (air) for (Lane lane : battle.map().flightPreviews()) addCoverage(c, lane, 0.6, bucket / 5.0);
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
        for (Enemy e : battle.enemies()) if (Ward.of(e.def) != null) wards.add(Ward.of(e.def));
        if (s == Battle.State.WAVE) castPowers();
        buildAndUpgrade();
        if (battle.canStartWave() && (s == Battle.State.PREP || mopUp())) submit(new BattleCommand.StartWave());
    }

    /** Like most players: the stragglers of a wave are no reason to wait, unless a boss is about. */
    private boolean mopUp() {
        int alive = 0;
        for (Enemy e : battle.enemies()) {
            if (!e.alive) continue;
            if (e.boss() || e.progress() > 0.6) return false;
            alive++;
        }
        return alive <= 3 && battle.wavesStarted() < battle.totalWaves() - 1;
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

    /** A purchase the bot considers: how much the board gains, and what it costs. */
    private record Option(double ratio, int cost, BattleCommand command) {
    }

    private void buildAndUpgrade() {
        for (int guard = 0; guard < 12; guard++) {
            Option best = null, affordable = null;
            for (Option o : options()) {
                if (best == null || o.ratio > best.ratio) best = o;
                if (o.cost <= battle.mana() && (affordable == null || o.ratio > affordable.ratio)) affordable = o;
            }
            if (affordable == null) return;
            // Something clearly better is nearly paid for: wait, unless the board is still bare.
            boolean calm = battle.towers().size() >= 4 && battle.hp() >= battle.config().hp() * 0.6;
            if (calm && best.ratio > affordable.ratio * 1.25 && best.cost < battle.mana() * 2.5 + 60) return;
            if (!submit(affordable.command)) return;
        }
    }

    private List<Option> options() {
        double board = 0, air = 0;
        for (Tower t : battle.towers()) {
            double v = value(t);
            board += v;
            if (t.stats().flag(Stat.HIT_AIR)) air += v;
        }
        List<Option> out = new ArrayList<>();
        for (String id : blueprints) {
            TowerDef def = battle.content().tower(id);
            if (battle.typeFull(def)) continue;
            StatSheet s = battle.previewStats(def, false);
            int[] tile = bestTile(def, s);
            if (tile == null) continue;
            double gain = value(def, s, def.onHit(), tile[0], tile[1]) + support(s, tile[0], tile[1], null) + income(s);
            gain += control(def.onHit(), board, battle.countOf(def) == 0);
            if (s.flag(Stat.HIT_AIR) && air < board * 0.35) gain *= 1.4;
            gain *= wardFactor(def);
            int cost = battle.buildCost(def);
            out.add(new Option(gain / Math.max(20, cost), cost, new BattleCommand.Place(id, tile[0], tile[1])));
            // A rock may stand on the best spot: clearing it is worth it when the spot is clearly better.
            int[] rock = bestRock(def, s);
            if (rock != null) {
                double here = value(def, s, def.onHit(), tile[0], tile[1]), there = value(def, s, def.onHit(), rock[0], rock[1]);
                if (there > here * 1.2) {
                    double rockGain = gain - here + there;
                    int total = cost + battle.clearCost();
                    out.add(new Option(rockGain / Math.max(20, total), total, new BattleCommand.ClearObstacle(rock[0], rock[1])));
                }
            }
        }
        for (Tower t : battle.towers()) {
            if (!t.isMaxLevel()) {
                out.add(new Option(gain(t, null) / battle.upgradeCost(t), battle.upgradeCost(t), new BattleCommand.Upgrade(t.id)));
            } else if (t.branch() == null) {
                for (int i = 0; i < t.def.branches().size(); i++) {
                    int cost = battle.branchCost(t, i);
                    out.add(new Option(gain(t, t.def.branches().get(i)) / cost, cost, new BattleCommand.ChooseBranch(t.id, i)));
                }
            }
        }
        return out;
    }

    /** What one more level (or a branch) adds. Never quite zero, since the next level may be the good one. */
    private double gain(Tower t, TowerDef.Branch branch) {
        StatSheet next = battle.previewUpgrade(t, branch);
        List<OnHitDef> onHit = onHit(t);
        if (branch != null) onHit.addAll(branch.onHit());
        double before = value(t) + support(t.stats(), t.cx, t.cy, t) + income(t.stats());
        double after = value(t.def, next, onHit, t.cx, t.cy) + support(next, t.cx, t.cy, t) + income(next);
        return Math.max(after - before, before * 0.12);
    }

    /** Its effects before effect power, which {@link #expectedDps} applies. */
    private static List<OnHitDef> onHit(Tower t) {
        List<OnHitDef> out = new ArrayList<>(t.def.onHit());
        if (t.branch() != null) out.addAll(t.branch().onHit());
        return out;
    }

    private double value(Tower t) {
        return value(t.def, t.stats(), onHit(t), t.cx, t.cy);
    }

    /** Damage per second, weighted by how much road the tower sees from its tile. */
    private double value(TowerDef def, StatSheet s, List<OnHitDef> onHit, int x, int y) {
        double dps = expectedDps(def, s, onHit);
        return dps <= 0 ? 0 : dps * (0.2 + Math.min(1.6, coverage(s.get(Stat.RANGE), s.flag(Stat.HIT_AIR))[x][y] / 6));
    }

    /** What an aura, a rally or a longer reach adds to the towers around a tile. */
    private double support(StatSheet s, int x, int y, Tower self) {
        double bonus = s.get(Stat.SUPPORT_DAMAGE) + s.get(Stat.SUPPORT_SPEED) + s.get(Stat.SUPPORT_RANGE) * 0.8 + s.get(Stat.WEALTH)
                + (s.get(Stat.RALLY_SPEED) + s.get(Stat.RALLY_DAMAGE)) * Math.min(1, s.get(Stat.RALLY_TIME) / s.effectiveCooldown())
                + s.get(Stat.MIRROR) * 0.4 + (s.get(Stat.DAY_SPEED) + s.get(Stat.NIGHT_DAMAGE)) * 0.5;
        if (bonus <= 0) return 0;
        double near = 0, range = s.flag(Stat.GLOBAL_AURA) ? 100 : s.get(Stat.RANGE) + (s.get(Stat.MIRROR) > 0 ? 0.5 : 0);
        for (Tower t : battle.towers()) {
            if (t != self && Math.hypot(t.cx - x, t.cy - y) <= range) near += value(t);
        }
        return near * bonus;
    }

    /** Mana brewed until the battle ends, as if it bought average damage. */
    private double income(StatSheet s) {
        if (s.get(Stat.INCOME) <= 0) return 0;
        if (s.get(Stat.GOLD_RATE) > 0) return 0.3 * s.get(Stat.INCOME) / s.effectiveCooldown() * 22.0 * (battle.totalWaves() - battle.wavesStarted()) * 0.1;
        double seconds = 22.0 * (battle.totalWaves() - battle.wavesStarted());
        return Math.max(0, s.get(Stat.INCOME) / s.effectiveCooldown() * seconds - 60) * 0.1;
    }

    /** The first slowing tower makes every other one better. */
    private static double control(List<OnHitDef> onHit, double board, boolean first) {
        double best = 0;
        for (OnHitDef o : onHit) {
            switch (o.status()) {
                case SLOW -> best = Math.max(best, o.magnitude() * 0.35);
                case VULNERABLE -> best = Math.max(best, o.magnitude() * 0.6);
                case FREEZE -> best = Math.max(best, 0.1);
                default -> { }
            }
        }
        return board * best * (first ? 1 : 0.2);
    }

    /** Favours answers to the wards seen in this battle while nothing on the board can hurt them. */
    private double wardFactor(TowerDef def) {
        double f = 1;
        for (Ward w : wards) {
            if (!battle.arsenal().towersFor(w).contains(def)) continue;
            int answers = 0;
            for (Tower t : battle.towers()) if (battle.arsenal().towersFor(w).contains(t.def)) answers++;
            f = Math.max(f, answers == 0 ? 4 : answers == 1 ? 1.8 : 1);
        }
        return f;
    }

    /** Rough damage per second against a typical group of enemies. */
    static double expectedDps(TowerDef def, StatSheet s, List<OnHitDef> onHit) {
        double area = 1 + Math.min(1.8, s.get(Stat.SPLASH)) * 1.3;
        double wide = 1 + Math.min(4, s.get(Stat.RANGE)) * 0.5;
        double targets = switch (def.kind()) {
            case SUPPORT, GENERATOR -> 0;
            case PROJECTILE -> (1 + (s.get(Stat.MULTISHOT) - 1) * 0.8 + s.get(Stat.BOUNCE) * 0.45) * area * (1 + s.get(Stat.LINGER) * 0.2);
            case CHAIN -> 1 + s.get(Stat.CHAIN) * 0.45;
            case PULSE, FIELD -> wide;
            case CONE -> 1 + (wide - 1) * Math.min(1, s.get(Stat.CONE) / 120);
            case BEAM -> 1 + Math.min(3, s.get(Stat.SPLIT)) * 0.4;
            case LINE -> 2.2;
            case SAW -> 2.5 * s.get(Stat.MULTISHOT);
            case TRAP -> area;
            case SWARM -> 1 + s.get(Stat.BOUNCE) * 0.8;
            case CLOUD -> area * s.get(Stat.CHARGES);
            case VORTEX -> area * s.get(Stat.LINGER) / 0.3;
            case TAR -> area * (0.3 + s.get(Stat.IGNITE) * 0.4);
            case CART -> 2.6;
            case FENCE -> 1.3;
            case NECRO, GRAB -> 1 + s.get(Stat.MULTISHOT) * 0.5;
            case FORGE -> 1.2 * s.get(Stat.CHARGES);
            case GEYSER, EGG -> area;
            case MOON -> wide * 0.5;
        };
        if (targets == 0) return 0;
        double hit = s.get(Stat.DAMAGE) * (1 + s.get(Stat.CRIT_CHANCE) * (s.get(Stat.CRIT_MULT) - 1));
        if (def.damageType() == DamageType.PHYSICAL) {
            hit = Math.max(hit * 0.4, hit - Math.max(0, 3 - s.get(Stat.ARMOR_PEN)));
        }
        hit += s.get(Stat.HP_PCT) * 150;
        double cooldown = s.effectiveCooldown();
        double dps = hit / cooldown * targets * (1 + 0.5 * s.get(Stat.RAMP_MAX)) * (1 + 0.6 * s.get(Stat.SPIN_MAX));
        for (OnHitDef o : onHit) {
            int cap = switch (o.status()) {
                case BURN -> 5;
                case POISON -> 10;
                default -> 0;
            };
            double stacks = Math.min(cap, Math.max(1, o.duration() / cooldown * Math.min(1, o.chance())));
            if (cap > 0) dps += o.magnitude() * s.get(Stat.STATUS_POWER) * stacks * Math.sqrt(targets);
            else dps *= 1.08;
        }
        return dps * (1 + s.get(Stat.EXECUTE)) * (1 + 0.5 * s.get(Stat.KILL_BLAST));
    }

    int[] bestTile(TowerDef def, StatSheet s) {
        boolean passive = def.kind() == AttackKind.SUPPORT || def.kind() == AttackKind.GENERATOR;
        double[][] reach = coverage(passive ? 2.6 : s.get(Stat.RANGE), s.flag(Stat.HIT_AIR) || passive);
        boolean aura = support(s, BattleMap.COLS / 2, BattleMap.ROWS / 2, null) > 0 || s.get(Stat.SUPPORT_DAMAGE) > 0;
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

    /** The rock with the most road in reach of an attacking tower, or null (helpers do not need the best spot). */
    private int[] bestRock(TowerDef def, StatSheet s) {
        if (def.kind() == AttackKind.SUPPORT || def.kind() == AttackKind.GENERATOR || s.get(Stat.SUPPORT_DAMAGE) > 0) return null;
        double[][] reach = coverage(s.get(Stat.RANGE), s.flag(Stat.HIT_AIR));
        int[] best = null;
        double bestScore = 0;
        for (int x = 0; x < BattleMap.COLS; x++) {
            for (int y = 0; y < BattleMap.ROWS; y++) {
                if (battle.map().tile(x, y) != BattleMap.Tile.ROCK || reach[x][y] <= bestScore) continue;
                bestScore = reach[x][y];
                best = new int[]{x, y};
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
