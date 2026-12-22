package io.github.lucasstml.towerrogue.content;

import io.github.lucasstml.towerrogue.json.JsonArray;
import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Global tuning numbers from {@code balance.json}. Kept in one file so balancing is one place. */
public final class Balance {
    public final int startHp;
    public final int startGold;
    public final List<String> starterTowers;
    public final int waveClearMana;
    public final int waveClearManaPerWave;
    public final int earlyCallMana;
    public final double sellRefund;
    public final int burnMaxStacks;
    public final int poisonMaxStacks;
    public final int shredMaxStacks;
    /** Modifiers granted by blueprint tier 1, 2... (cumulative). */
    public final List<List<StatMod>> blueprintTiers;
    public final List<StatMod> runeTileMods;
    public final double restHealPct;
    public final double actHealPct;
    public final Map<EncounterKind, int[]> goldReward;
    /** Weights along {@link Rarity#LADDER} per encounter kind. */
    public final Map<EncounterKind, double[]> rarityWeights;
    /** Pre-run summoning: how many cards of each kind, free rerolls and ladder weights. */
    public final int loadoutTowers, loadoutRelics, loadoutPowers, loadoutRerolls;
    public final double[] loadoutWeights;
    public final double[] relicWeights;
    /** Each point of luck multiplies the weight of ladder step i by (1 + luckStep * i). */
    public final double luckStep;
    public final double omenChance;
    public final double rarePityStep;
    public final int draftChoices;
    public final double upgradeOfferChance;
    public final Map<Rarity, Integer> towerPrice;
    public final Map<Rarity, Integer> relicPrice;
    public final Map<Rarity, Integer> powerPrice;
    public final int forgePriceBase;
    public final int forgePriceStep;
    public final int healPrice;
    public final double healServicePct;
    public final int essencePerFloor;
    public final int essencePerElite;
    public final int essencePerBoss;
    public final int essenceWin;
    /** Difficulty levels by index; level 0 is open from the start. */
    public final List<DifficultyLevel> difficulty;
    /** Total run wins that open the 5x battle speed. */
    public final int fastSpeedWins;
    /** The whole file: systems read their own sections from it with defaults ({@link #section}). */
    public final JsonObject raw;

    /** @param essence Essence bonus of runs on this level (0.5 = +50%) */
    public record DifficultyLevel(int level, String name, List<String> rules, double essence, JsonObject effects) {
    }

    public Balance(JsonObject o) {
        startHp = o.getInt("startHp");
        startGold = o.getInt("startGold");
        starterTowers = List.copyOf(o.getArray("starterTowers").strings());
        JsonObject battle = o.getObject("battle");
        waveClearMana = battle.getInt("waveClearMana");
        waveClearManaPerWave = battle.getInt("waveClearManaPerWave");
        earlyCallMana = battle.getInt("earlyCallMana");
        sellRefund = battle.getDouble("sellRefund");
        burnMaxStacks = battle.getInt("burnMaxStacks");
        poisonMaxStacks = battle.getInt("poisonMaxStacks");
        shredMaxStacks = battle.getInt("shredMaxStacks");
        runeTileMods = StatMod.parseList(battle.getArray("runeTileMods"));

        List<List<StatMod>> tiers = new ArrayList<>();
        for (Object t : o.getArray("blueprintTiers")) tiers.add(StatMod.parseList((JsonArray) t));
        blueprintTiers = List.copyOf(tiers);

        JsonObject run = o.getObject("run");
        restHealPct = run.getDouble("restHealPct");
        actHealPct = run.getDouble("actHealPct");

        JsonObject rewards = o.getObject("rewards");
        goldReward = new EnumMap<>(EncounterKind.class);
        rarityWeights = new EnumMap<>(EncounterKind.class);
        for (EncounterKind k : EncounterKind.values()) {
            String key = k.name().toLowerCase(Locale.ROOT);
            JsonArray g = rewards.getObject("gold").getArray(key);
            goldReward.put(k, new int[]{g.getInt(0), g.getInt(1)});
            JsonArray w = rewards.getObject("rarityWeights").getArray(key);
            rarityWeights.put(k, doubles(w));
        }
        relicWeights = doubles(rewards.getArray("relicWeights"));
        luckStep = rewards.getDouble("luckStep");
        JsonObject lo = o.getObject("loadout");
        loadoutTowers = lo.getInt("towers");
        loadoutRelics = lo.getInt("relics");
        loadoutPowers = lo.getInt("powers");
        loadoutRerolls = lo.getInt("rerolls");
        loadoutWeights = doubles(lo.getArray("weights"));
        omenChance = run.getDouble("omenChance");
        rarePityStep = rewards.getDouble("rarePityStep");
        draftChoices = rewards.getInt("draftChoices");
        upgradeOfferChance = rewards.getDouble("upgradeOfferChance");

        JsonObject shop = o.getObject("shop");
        towerPrice = rarityMap(shop.getObject("towerPrice"));
        relicPrice = rarityMap(shop.getObject("relicPrice"));
        powerPrice = rarityMap(shop.getObject("powerPrice"));
        forgePriceBase = shop.getInt("forgePriceBase");
        forgePriceStep = shop.getInt("forgePriceStep");
        healPrice = shop.getInt("healPrice");
        healServicePct = shop.getDouble("healServicePct");

        JsonObject ess = o.getObject("essence");
        essencePerFloor = ess.getInt("perFloor");
        essencePerElite = ess.getInt("perElite");
        essencePerBoss = ess.getInt("perBoss");
        essenceWin = ess.getInt("win");

        List<DifficultyLevel> levels = new ArrayList<>();
        for (JsonObject a : o.getArray("difficulty").objects()) {
            levels.add(new DifficultyLevel(a.getInt("level"), a.getString("name"), List.copyOf(a.getArray("rules").strings()),
                    a.getDouble("essence", 0), a.getObject("effects")));
        }
        difficulty = List.copyOf(levels);
        fastSpeedWins = o.getInt("fastSpeedWins", 15);
        raw = o;
    }

    /** A tuning section of balance.json, or an empty object when it is absent (every key then keeps its default). */
    public JsonObject section(String name) {
        return raw.optObject(name);
    }

    /** One effect of a difficulty level (levels do not stack: each lists all of its effects). */
    public double difficultyTotal(String effect, int level) {
        return level(level).effects().getDouble(effect, 0);
    }

    /** The difficulty level, clamped to the ones that exist. */
    public DifficultyLevel level(int level) {
        return difficulty.get(Math.max(0, Math.min(level, difficulty.size() - 1)));
    }

    /** Difficulty level that matches a level of the old Ascension ladder (0-15), for old saves. */
    public static int difficultyOfAscension(int ascension) {
        return ascension <= 0 ? 0 : ascension <= 4 ? 1 : ascension <= 9 ? 2 : 3;
    }

    private static double[] doubles(JsonArray a) {
        double[] out = new double[a.size()];
        for (int i = 0; i < out.length; i++) out[i] = a.getDouble(i);
        return out;
    }

    private static Map<Rarity, Integer> rarityMap(JsonObject o) {
        Map<Rarity, Integer> m = new EnumMap<>(Rarity.class);
        for (String k : o.keys()) m.put(Rarity.valueOf(k.toUpperCase(Locale.ROOT)), o.getInt(k));
        return m;
    }

    /** Highest difficulty level. */
    public int maxDifficulty() {
        return difficulty.size() - 1;
    }
}
