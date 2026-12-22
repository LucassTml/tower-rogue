package io.github.lucasstml.towerrogue.content;

import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * A goal that unlocks content. Every condition must hold at the same time.
 *
 * @param character only counts while playing this hero (null = any)
 * @param won       only checked when a run is won
 * @param unlocks   ids of towers, relics, powers, characters, biomes or "act4"/"act5"
 * @param hint      line shown instead of the description while a hidden achievement is locked ("" = generic)
 */
public record AchievementDef(String id, String name, String description, String category, boolean hidden,
                             String character, boolean won, List<Condition> conditions,
                             List<String> unlocks, int essence, String hint) {

    /**
     * @param scope "battle" (the battle that just ended), "run", "life" (all runs), "own"
     *              (stat is "relic:id", "tower:id", "power:id", "set:id", "omen:id", "omen", "relics",
     *              "towers", "powers", "sets", "epic", "legendary", "bossRelics", "upgraded", "maxTier",
     *              "difficulty", "act", "hp", "maxHp", "gold", "defeated", "keys" (key halves held), "door:id" (door taken))
     *              or "meta" ("heroes.won", "heroes.unlocked", "heroes.mastered", "mastery", "achievements", "essence",
     *              "endings" (different endings reached))
     */
    public record Condition(String scope, String stat, long min, long max) {
    }

    public static AchievementDef parse(JsonObject o) {
        List<Condition> cs = new ArrayList<>();
        for (JsonObject c : o.optArray("conditions").objects()) {
            cs.add(new Condition(c.getString("scope"), c.getString("stat"),
                    c.getLong("min", c.has("max") ? Long.MIN_VALUE : 1), c.getLong("max", Long.MAX_VALUE)));
        }
        return new AchievementDef(o.getString("id"), o.getString("name"), o.getString("description"),
                o.getString("category", "general"), o.getBool("hidden", false), o.getString("character", null),
                o.getBool("won", false), List.copyOf(cs), List.copyOf(o.optArray("unlocks").strings()),
                o.getInt("essence", 0), o.getString("hint", ""));
    }
}
