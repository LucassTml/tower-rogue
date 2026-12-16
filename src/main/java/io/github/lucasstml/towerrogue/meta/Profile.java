package io.github.lucasstml.towerrogue.meta;

import io.github.lucasstml.towerrogue.core.Stats;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Persistent player profile: everything that survives between runs. */
public final class Profile {
    public static final int HISTORY_SIZE = 40;

    /** One finished run, shown on the history panel. */
    public record HistoryEntry(String seed, int ascension, boolean won, int act, int floors, int essence, String date,
                               String character, long kills, long damage, long seconds) {
    }

    public int essence;
    public int totalEssence;
    public final Set<String> unlocked = new LinkedHashSet<>();
    public final Map<String, Integer> perks = new LinkedHashMap<>();
    /** Mastery level bought per hero id. */
    public final Map<String, Integer> mastery = new LinkedHashMap<>();
    public final Set<String> achievements = new LinkedHashSet<>();
    /** Lifetime counters (every finished run merged). */
    public final Stats stats = new Stats();
    public String lastCharacter = "warden";
    /** Highest Ascension level the player may select. */
    public int maxAscension;
    public int runs;
    public int wins;
    public int bestFloor;
    public int totalKills;
    public int bossesKilled;
    public final List<HistoryEntry> history = new ArrayList<>();

    public int masteryLevel(String character) {
        return mastery.getOrDefault(character, 0);
    }

    public int perkLevel(String id) {
        return perks.getOrDefault(id, 0);
    }
}
