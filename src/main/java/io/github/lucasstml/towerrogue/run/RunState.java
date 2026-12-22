package io.github.lucasstml.towerrogue.run;

import io.github.lucasstml.towerrogue.content.EncounterKind;
import io.github.lucasstml.towerrogue.core.Rng;
import io.github.lucasstml.towerrogue.core.Stats;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Complete, serializable state of a run. Everything needed to resume exactly where the
 * player stopped is here, including the internal state of every random stream. The act
 * map is NOT stored: it is regenerated from the seed (determinism makes that safe).
 */
public final class RunState {
    public long seed;
    public int difficulty;
    public String character = "warden";
    /** Mastery level of the hero when the run started. */
    public int mastery;
    /** The run is won by beating the boss of this act. */
    public int finalAct = 3;
    /** Biome chosen for each act (index 0 = act 1). */
    public final List<String> biomes = new ArrayList<>();
    /** Omen of the current act, or null. */
    public String omen;
    public int act = 1;
    /** Map generator version and floor count of the current act, so a saved map never changes under the player. */
    public int mapStyle = RunMapGenerator.STYLE_LAYOUTS;
    public int mapFloors;
    /** Leaks since the current act began. */
    public int actLeaks;
    public int currentNode = -1;
    public final List<Integer> visited = new ArrayList<>();
    public int hp;
    public int maxHp;
    public int gold;
    public final List<Blueprint> blueprints = new ArrayList<>();
    public final List<String> relics = new ArrayList<>();
    /** Active powers in slot order. */
    public final List<String> powers = new ArrayList<>();
    public RunPhase phase = RunPhase.MAP;

    // ---- route beyond act 4 (see Paths) ----
    /** Path unlocks of the profile when the run started: which doors this run may see. */
    public final List<String> pathUnlocks = new ArrayList<>();
    /** Doors taken, in order. */
    public final List<String> route = new ArrayList<>();
    /** Doors on offer while the phase is CROSSROADS. */
    public final List<String> doors = new ArrayList<>();
    /** Key halves held (Paths.GATE_HALF, Paths.DOOR_HALF). */
    public final List<String> keys = new ArrayList<>();
    /** Node of the current act map guarded by the Gatekeeper, or -1. */
    public int gatekeeperNode = -1;
    /** Event node of the current act map that hides the Locked Door, or -1. */
    public int lockedDoorNode = -1;
    /** Last ending reached in this run (paths.json), or null. */
    public String ending;

    public final List<LoadoutCard> loadout = new ArrayList<>();
    public int rerolls;

    /** Independent random streams, so e.g. shop rolls never shift event outcomes. */
    public final Rng rewardRng;
    public final Rng shopRng;
    public final Rng eventRng;
    public final Rng loadoutRng;

    public double rarePity;
    public int forgeUses;
    public int battleCounter;
    /** Battles whose tower XP already went into the profile. */
    public int battlesBanked;

    /** Snapshot of unlocked content and perks at run start (later unlocks don't affect a saved run). */
    public final List<String> towerPool = new ArrayList<>();
    public final List<String> relicPool = new ArrayList<>();
    public final List<String> powerPool = new ArrayList<>();
    public final Map<String, Integer> perks = new LinkedHashMap<>();
    public final List<String> seenEvents = new ArrayList<>();

    // ---- state of the node being resolved ----
    public EncounterKind battleKind = EncounterKind.NORMAL;
    public final List<RewardOption> rewards = new ArrayList<>();
    public int lastGoldReward;
    public ShopStock shop;
    public String eventId;
    public boolean eventResolved;
    public final List<String> eventLog = new ArrayList<>();
    public boolean eventBattlePending;
    /** A table game of the current event still in play (a {@link Blackjack} hand), or null. */
    public String eventGame;

    // ---- statistics ----
    public int floorsCleared;
    public int kills;
    public int elitesKilled;
    public int bossesKilled;
    public int leaks;
    public long damage;
    /** All named counters of this run (battle counters merged, plus run-level ones). */
    public final Stats stats = new Stats();
    /** Counters of the most recent battle only, for "in a single battle" achievements. */
    public Stats lastBattle = new Stats();
    public final List<Snapshot> timeline = new ArrayList<>();
    /** Mastery XP each tower type earned in this run. */
    public final Map<String, Long> towerXp = new LinkedHashMap<>();
    /** Achievements earned during this run, in order. */
    public final List<String> earned = new ArrayList<>();

    public RunState(long seed) {
        this.seed = seed;
        this.rewardRng = Rng.derive(seed, "rewards");
        this.shopRng = Rng.derive(seed, "shop");
        this.eventRng = Rng.derive(seed, "events");
        this.loadoutRng = Rng.derive(seed, "loadout");
    }

    public Blueprint blueprint(String towerId) {
        for (Blueprint b : blueprints) if (b.towerId.equals(towerId)) return b;
        return null;
    }

    public boolean owns(String towerId) {
        return blueprint(towerId) != null;
    }

    public List<Blueprint> upgradeableBlueprints() {
        List<Blueprint> out = new ArrayList<>();
        for (Blueprint b : blueprints) if (b.canUpgrade()) out.add(b);
        return out;
    }

    public int perk(String id) {
        return perks.getOrDefault(id, 0);
    }

    /** Blueprints improved at least once. */
    public int upgradedBlueprints() {
        int n = 0;
        for (Blueprint b : blueprints) if (b.tier > 0) n++;
        return n;
    }
}
