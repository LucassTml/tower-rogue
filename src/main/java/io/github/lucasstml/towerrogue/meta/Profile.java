package io.github.lucasstml.towerrogue.meta;

import io.github.lucasstml.towerrogue.core.Stats;
import io.github.lucasstml.towerrogue.run.Snapshot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Persistent player profile: everything that survives between runs. */
public final class Profile {
    public static final int HISTORY_SIZE = 60;

    /**
     * One finished run, shown on the history page.
     *
     * @param detail what the run held and its timeline; null for runs recorded before alpha 3.2 update 2
     */
    public record HistoryEntry(String seed, int difficulty, boolean won, int act, int floors, int essence, String date,
                               String character, long kills, long damage, long seconds, boolean dev, RunDetail detail) {
        public HistoryEntry(String seed, int difficulty, boolean won, int act, int floors, int essence, String date,
                            String character, long kills, long damage, long seconds) {
            this(seed, difficulty, won, act, floors, essence, date, character, kills, damage, seconds, false, null);
        }
    }

    /**
     * The part of a finished run the match history shows beyond the totals.
     *
     * @param ending ending reached (paths.json id) or "" when the run ended normally or was lost
     */
    public record RunDetail(List<String> relics, List<String> towers, List<String> powers, List<String> biomes,
                            List<Snapshot> timeline, int finalAct, String ending, long leaks, long bosses) {
    }

    public int essence;
    public int totalEssence;
    public final Set<String> unlocked = new LinkedHashSet<>();
    public final Map<String, Integer> perks = new LinkedHashMap<>();
    /** Mastery level bought per hero id. */
    public final Map<String, Integer> mastery = new LinkedHashMap<>();
    /** Experience per tower type, see {@link TowerMastery}. */
    public final Map<String, Long> towerXp = new LinkedHashMap<>();
    /** Equipped skin per tower type; towers with their original look are not listed. */
    public final Map<String, Integer> skins = new LinkedHashMap<>();
    public final Set<String> achievements = new LinkedHashSet<>();
    /** Lifetime counters (every finished run merged). */
    public final Stats stats = new Stats();
    public String lastCharacter = "warden";
    /** Highest difficulty level the player may select (0 = only the first). */
    public int maxDifficulty;
    public int runs;
    public int wins;
    public int bestFloor;
    public int totalKills;
    public int bossesKilled;
    /** Name shown on the profile slot. */
    public String name = "";
    public final List<HistoryEntry> history = new ArrayList<>();

    public int masteryLevel(String character) {
        return mastery.getOrDefault(character, 0);
    }

    public int perkLevel(String id) {
        return perks.getOrDefault(id, 0);
    }
}
