package io.github.lucasstml.towerrogue.content;

import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.List;
import java.util.Locale;

/**
 * An active ability the player casts during battle. Each effect type maps to code in
 * {@code battle.power.Powers}.
 *
 * @param targeted true: the player clicks a point ({@code radius} tiles is the preview circle)
 * @param cooldown battle seconds between casts
 */
public record PowerDef(String id, String name, String description, Rarity rarity, int color,
                       boolean targeted, double radius, double cooldown, int manaCost,
                       List<EffectDef> effects, boolean locked, int unlockCost) {

    public static PowerDef parse(JsonObject o) {
        return new PowerDef(o.getString("id"), o.getString("name"), o.getString("description"),
                Rarity.valueOf(o.getString("rarity").toUpperCase(Locale.ROOT)),
                ContentLoader.parseColor(o.getString("color", "#5ab0ff")),
                o.getBool("targeted", false), o.getDouble("radius", 0), o.getDouble("cooldown"),
                o.getInt("manaCost", 0), EffectDef.parseList(o.getArray("effects")),
                o.getBool("locked", false), o.getInt("unlockCost", 0));
    }
}
