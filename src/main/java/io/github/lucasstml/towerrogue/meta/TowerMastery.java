package io.github.lucasstml.towerrogue.meta;

import io.github.lucasstml.towerrogue.content.AttackKind;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.SkinDef;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.core.Stats;
import io.github.lucasstml.towerrogue.run.RunState;

import java.util.ArrayList;
import java.util.List;

/**
 * Experience of each tower type. Every finished battle, won or lost, pays XP for what the type did
 * in it; levels only unlock skins. An unfinished battle pays nothing, so quitting cannot farm it.
 */
public final class TowerMastery {
    public static final int MAX_LEVEL = 10;
    /** Total XP at which level index + 1 begins. */
    private static int[] LEVELS = {0, 260, 650, 1050, 1500, 2000, 2700, 3500, 4300, 5200};
    /** Level that unlocks skin 1, 2 and 3. */
    private static final int[] SKIN_LEVELS = {3, 6, 10};

    private static double PER_WAVE = 1.5, PER_WAVE_SUPPORT = 2.2, PER_WAVE_OF_DAMAGE = 2, PER_KILL = 0.05, PER_LEVEL = 1, PER_BRANCH = 3;

    /** A skin that just became available. */
    public record Unlock(TowerDef tower, int skin) {
    }

    private TowerMastery() {
    }

    /** Reads the XP curve and rewards from balance.json "mastery"; missing keys keep the values above. */
    public static void tune(io.github.lucasstml.towerrogue.content.Balance b) {
        io.github.lucasstml.towerrogue.json.JsonObject o = b.section("mastery");
        io.github.lucasstml.towerrogue.json.JsonArray levels = o.optArray("levels");
        if (levels.size() == MAX_LEVEL) {
            int[] l = new int[MAX_LEVEL];
            for (int i = 0; i < l.length; i++) l[i] = levels.getInt(i);
            LEVELS = l;
        }
        PER_WAVE = o.getDouble("perWave", PER_WAVE);
        PER_WAVE_SUPPORT = o.getDouble("perWaveSupport", PER_WAVE_SUPPORT);
        PER_WAVE_OF_DAMAGE = o.getDouble("perWaveOfDamage", PER_WAVE_OF_DAMAGE);
        PER_KILL = o.getDouble("perKill", PER_KILL);
        PER_LEVEL = o.getDouble("perLevel", PER_LEVEL);
        PER_BRANCH = o.getDouble("perBranch", PER_BRANCH);
    }

    public static int level(long xp) {
        int l = 1;
        while (l < MAX_LEVEL && xp >= LEVELS[l]) l++;
        return l;
    }

    public static int level(Profile p, String tower) {
        return level(xp(p, tower));
    }

    public static long xp(Profile p, String tower) {
        return p.towerXp.getOrDefault(tower, 0L);
    }

    /** Total XP at which a level begins. */
    public static long xpFor(int level) {
        return LEVELS[Math.max(1, Math.min(MAX_LEVEL, level)) - 1];
    }

    /** Progress through the current level, 0..1 (1 at the highest level). */
    public static double progress(long xp) {
        int l = level(xp);
        return l == MAX_LEVEL ? 1 : (xp - xpFor(l)) / (double) (xpFor(l + 1) - xpFor(l));
    }

    /** Level at which a skin unlocks; the original look (0) is always there. */
    public static int skinLevel(int skin) {
        return skin <= 0 ? 1 : SKIN_LEVELS[skin - 1];
    }

    public static boolean hasSkin(Profile p, String tower, int skin) {
        return skin >= 0 && skin <= SkinDef.COUNT && level(p, tower) >= skinLevel(skin);
    }

    /** The next skin still locked at this level, or 0 when all are open. */
    public static int nextSkin(int level) {
        for (int s = 1; s <= SkinDef.COUNT; s++) if (level < skinLevel(s)) return s;
        return 0;
    }

    public static boolean equip(Profile p, String tower, int skin) {
        if (!hasSkin(p, tower, skin)) return false;
        if (skin == 0) p.skins.remove(tower);
        else p.skins.put(tower, skin);
        return true;
    }

    /** XP one battle is worth for a tower type. */
    static int battleXp(TowerDef t, Stats battle) {
        long waves = battle.get("waves.tower." + t.id()), total = 0;
        if (waves <= 0) return 0;
        for (long v : battle.withPrefix("damage.tower.").values()) total += v;
        double share = total <= 0 ? 0 : battle.get("damage.tower." + t.id()) / (double) total;
        boolean helper = t.kind() == AttackKind.SUPPORT || t.kind() == AttackKind.GENERATOR;
        return (int) Math.round(waves * (helper ? PER_WAVE_SUPPORT : PER_WAVE)
                + share * battle.get("waves.cleared") * PER_WAVE_OF_DAMAGE
                + battle.get("kills.tower." + t.id()) * PER_KILL
                + battle.get("levels.tower." + t.id()) * PER_LEVEL
                + battle.get("branches.tower." + t.id()) * PER_BRANCH);
    }

    /**
     * Pays the XP of the battle that just ended into the profile, once per battle. Returns the
     * skins it unlocked.
     */
    public static List<Unlock> bank(Content content, Profile p, RunState run) {
        List<Unlock> out = new ArrayList<>();
        if (run.battlesBanked >= run.battleCounter) return out;
        run.battlesBanked = run.battleCounter;
        for (TowerDef t : content.towers()) {
            long gain = battleXp(t, run.lastBattle);
            if (gain <= 0) continue;
            int before = level(p, t.id());
            p.towerXp.merge(t.id(), gain, Long::sum);
            run.towerXp.merge(t.id(), gain, Long::sum);
            int after = level(p, t.id());
            for (int s = 1; s <= SkinDef.COUNT; s++) if (before < skinLevel(s) && after >= skinLevel(s)) out.add(new Unlock(t, s));
        }
        return out;
    }
}
