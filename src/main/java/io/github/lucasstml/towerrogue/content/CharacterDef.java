package io.github.lucasstml.towerrogue.content;

import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * A playable hero. Passive traits reuse relic {@link EffectDef effects}, so a hero can do
 * anything an item can. Alternate versions are separate heroes with {@code variantOf} set.
 *
 * @param mastery permanent upgrades bought with Essence, cumulative
 * @param luck    shifts loadout and loot rolls towards rarer tiers
 * @param hint    how to unlock it, shown while locked
 */
public record CharacterDef(String id, String name, String title, String description, int color,
                           int maxHp, int startGold, double luck, int rerolls,
                           List<String> starterTowers, List<String> startRelics, List<String> startPowers,
                           List<EffectDef> effects, List<Mastery> mastery,
                           String variantOf, boolean locked, String hint) {

    public record Mastery(int cost, String description, List<EffectDef> effects) {
    }

    public static CharacterDef parse(JsonObject o) {
        List<Mastery> mastery = new ArrayList<>();
        for (JsonObject m : o.optArray("mastery").objects()) {
            mastery.add(new Mastery(m.getInt("cost"), m.getString("description"), EffectDef.parseList(m.optArray("effects"))));
        }
        return new CharacterDef(o.getString("id"), o.getString("name"), o.getString("title", ""),
                o.getString("description"), ContentLoader.parseColor(o.getString("color", "#f2c14e")),
                o.getInt("maxHp", 50), o.getInt("startGold", 99), o.getDouble("luck", 0), o.getInt("rerolls", 0),
                List.copyOf(o.getArray("starterTowers").strings()), List.copyOf(o.optArray("startRelics").strings()),
                List.copyOf(o.optArray("startPowers").strings()), EffectDef.parseList(o.optArray("effects")),
                List.copyOf(mastery), o.getString("variantOf", null), o.getBool("locked", false), o.getString("hint", ""));
    }
}
