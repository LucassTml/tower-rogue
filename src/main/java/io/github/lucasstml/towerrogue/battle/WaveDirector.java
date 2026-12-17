package io.github.lucasstml.towerrogue.battle;

import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.content.AffixDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.EncounterKind;
import io.github.lucasstml.towerrogue.content.EnemyDef;
import io.github.lucasstml.towerrogue.core.MathUtil;
import io.github.lucasstml.towerrogue.core.Rng;
import io.github.lucasstml.towerrogue.rules.Modifiers;

import java.util.ArrayList;
import java.util.List;

/**
 * Procedural wave composition ("AI director" style). Each wave gets a threat budget that
 * grows with wave index and floor; the director buys weighted groups from the act's pool
 * until the budget is spent. Elite fights inject affixed elites, boss fights end with the
 * boss surrounded by escorts. All waves are planned up front from the battle seed, so replays
 * are exact.
 *
 * <p>Warded enemies of the pool are not bought like the others: {@link Wards} only plans the ones the
 * player's {@link Arsenal} answers, first one alone, then a few more as far as the answer carries.
 */
final class WaveDirector {
    /** Budget of the waves before the boss, per act (default of balance.json waves.bossPrewaves). */
    private static final double[] BOSS_PREWAVES = {0.68, 0.7, 0.65, 0.84, 1.0};

    private WaveDirector() {
    }

    static List<WavePlan> plan(Content content, ActDef act, EncounterKind kind, int floor, String boss, Modifiers mods,
                               Rng rng, BattleMap map, Arsenal arsenal) {
        Tuning tw = Tuning.of(content.balance(), "waves");
        int lanes = map.laneCount();
        int waves = act.waves(kind);
        double hpBase = act.hpMult() * (1 + act.hpPerFloor() * floor) * (1 + mods.enemyHpPct) * map.lengthFactor();
        List<ActDef.PoolEntry> pool = new ArrayList<>(), warded = new ArrayList<>();
        for (ActDef.PoolEntry p : act.pool()) (Ward.of(content.enemy(p.enemy())) == null ? pool : warded).add(p);
        Wards wards = new Wards(content, warded, arsenal, act.act(), floor, waves, rng, Tuning.of(content.balance(), "wards"));
        Groups groups = new Groups(tw);
        List<WavePlan> plans = new ArrayList<>();
        for (int w = 0; w < waves; w++) {
            double budget = act.budgetBase() + act.budgetPerWave() * w + act.budgetPerFloor() * floor;
            if (kind == EncounterKind.ELITE) budget *= tw.d("eliteBudget", 1.1);
            // A boss fight is long enough as it is: in the early acts the waves before the boss are lighter.
            if (kind == EncounterKind.BOSS) budget *= tw.at("bossPrewaves", act.act() - 1, BOSS_PREWAVES);
            double hpScale = hpBase * (1 + tw.d("hpPerWave", 0.025) * w);
            boolean last = w == waves - 1;
            List<WavePlan.Spawn> spawns = new ArrayList<>();
            double t = tw.d("firstSpawn", 0.5);

            if (kind == EncounterKind.BOSS && last) {
                List<ActDef.PoolEntry> escorts = new ArrayList<>();
                for (ActDef.PoolEntry p : pool) if (act.bossEscorts().contains(p.enemy())) escorts.add(p);
                if (escorts.isEmpty()) escorts = pool;
                t = groups.fill(content, spawns, budget * tw.d("bossEscortsBefore", 0.3), t, escorts, 99, 99, lanes, hpScale, rng);
                spawns.add(new WavePlan.Spawn(t + tw.d("bossDelay", 2), boss, 0, List.of(), hpBase * (1 + mods.bossHpPct)));
                groups.fill(content, spawns, budget * tw.d("bossEscortsAfter", 0.25), t + tw.d("bossEscortsAfterDelay", 7), escorts, 99, 99, lanes, hpScale, rng);
            } else {
                int elites = 0;
                if (kind == EncounterKind.ELITE) {
                    if (last) elites = tw.i("lastWaveElites", 1) + (floor >= tw.i("extraEliteFloor", 4) ? 1 : 0);
                    else if (w == waves / 3 || w == waves * 2 / 3) elites = 1;
                }
                if (elites > 0) budget *= tw.d("eliteWaveBudget", 0.6);
                for (int i = 0, n = wards.countFor(w); i < n; i++) {
                    spawns.add(new WavePlan.Spawn(t, wards.enemy(), lanes > 1 ? rng.nextInt(lanes) : 0, List.of(), hpScale));
                    budget -= wards.cost();
                    t += wards.first() ? tw.d("wardGapFirst", 4) : tw.d("wardGap", 1.8);
                }
                t = groups.fill(content, spawns, budget, t, pool, w, floor, lanes, hpScale, rng);
                for (int i = 0; i < elites; i++) {
                    List<AffixDef> affixPool = new ArrayList<>(content.affixes());
                    rng.shuffle(affixPool);
                    int n = Math.min(affixPool.size(), 1 + mods.eliteExtraAffixes);
                    List<String> affixes = new ArrayList<>();
                    for (int k = 0; k < n; k++) affixes.add(affixPool.get(k).id());
                    String enemy = rng.pick(act.elites());
                    // An elite fight whose "boss" is no boss (the Gatekeeper) ends with that enemy.
                    if (last && i == 0 && boss != null && content.hasEnemy(boss) && !content.enemy(boss).boss()) enemy = boss;
                    double at = rng.range(2.0, Math.max(3.0, t - 1.0));
                    spawns.add(new WavePlan.Spawn(at, enemy, lanes > 1 ? rng.nextInt(lanes) : 0, affixes, hpScale));
                }
            }
            plans.add(new WavePlan(spawns));
        }
        return plans;
    }

    /** How groups are sized and spaced (balance.json "waves"). */
    private static final class Groups {
        private final double[] big, medium, small, spacingRange, gap;
        private final double spacing;

        Groups(Tuning t) {
            big = t.pair("groupBig", 1, 2);
            medium = t.pair("groupMedium", 1, 3);
            small = t.pair("groupSmall", 3, 7);
            spacing = t.d("spacing", 0.6);
            spacingRange = t.pair("spacingRange", 0.28, 1.1);
            gap = t.pair("groupGap", 0.3, 0.9);
        }

        /** Buys enemy groups until the budget runs out. Returns the time after the last group. */
        double fill(Content content, List<WavePlan.Spawn> out, double budget, double t,
                    List<ActDef.PoolEntry> pool, int wave, int floor, int lanes, double hpScale, Rng rng) {
            while (true) {
                List<ActDef.PoolEntry> eligible = new ArrayList<>();
                for (ActDef.PoolEntry p : pool) {
                    // A free enemy would never use up the budget: the loop would not end.
                    if (p.cost() > 0 && p.minWave() <= wave && p.minFloor() <= floor && p.cost() <= budget + 1e-9) eligible.add(p);
                }
                if (eligible.isEmpty()) return t;
                ActDef.PoolEntry pick = rng.weighted(eligible, ActDef.PoolEntry::weight);
                if (pick == null) return t;
                int max = (int) Math.floor(budget / pick.cost() + 1e-9);
                double[] r = pick.cost() >= 5 ? big : pick.cost() >= 3 ? medium : small;
                int size = rng.range((int) r[0], (int) r[1]);
                size = Math.max(1, Math.min(size, max));
                EnemyDef def = content.enemy(pick.enemy());
                double interval = MathUtil.clamp(spacing / def.speed(), spacingRange[0], spacingRange[1]);
                int lane = lanes > 1 ? rng.nextInt(lanes) : 0;
                for (int i = 0; i < size; i++) {
                    out.add(new WavePlan.Spawn(t + i * interval, pick.enemy(), lane, List.of(), hpScale));
                }
                t += size * interval + rng.range(gap[0], gap[1]);
                budget -= size * pick.cost();
            }
        }
    }

    /** Decides which warded enemy (at most one kind per battle) appears in which waves, and how many. */
    private static final class Wards {
        /** Default of balance.json wards.chance. */
        private static final double[] CHANCE = {0.35, 0.55, 0.65, 0.7, 0.7};

        private ActDef.PoolEntry kind;
        private final int[] counts;
        private int planned, wave;

        Wards(Content content, List<ActDef.PoolEntry> pool, Arsenal arsenal, int act, int floor, int waves, Rng rng, Tuning t) {
            counts = new int[waves];
            List<ActDef.PoolEntry> eligible = new ArrayList<>();
            for (ActDef.PoolEntry p : pool) {
                if (p.minFloor() <= floor && arsenal.strength(Ward.of(content.enemy(p.enemy()))) >= t.d("minStrength", 0.5)) eligible.add(p);
            }
            if (eligible.isEmpty() || !rng.chance(t.at("chance", act - 1, CHANCE))) return;
            kind = rng.weighted(eligible, ActDef.PoolEntry::weight);
            if (kind == null) return;
            double strength = arsenal.strength(Ward.of(content.enemy(kind.enemy())));
            int left = (int) Math.floor(1 + strength * (act == 1 ? t.d("perStrengthAct1", 0.6) : t.d("perStrength", 1.3)));
            int most = strength >= 2.4 && act >= 3 ? 3 : strength >= 1.2 && act >= 2 ? 2 : 1;
            int at = Math.max(kind.minWave(), 1) + rng.nextInt(2);
            // The last wave is left to bosses and elites, and every second one is free of wards.
            for (int size = 1; left > 0 && at < waves - 1; at += 2, size = Math.min(most, size + 1)) {
                counts[at] = Math.min(size, left);
                left -= counts[at];
            }
        }

        int countFor(int w) {
            wave = w;
            int n = counts[w];
            planned += n;
            return n;
        }

        /** True while planning the wave that introduces it. */
        boolean first() {
            return planned == counts[wave];
        }

        String enemy() {
            return kind.enemy();
        }

        double cost() {
            return kind.cost();
        }
    }
}
