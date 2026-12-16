package io.github.lucasstml.towerrogue.content;

import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.List;

/** A random curse or blessing that colours one whole act. Uses the relic effect vocabulary. */
public record OmenDef(String id, String name, String description, boolean curse, int color, double weight, int minAct,
                      List<EffectDef> effects) {

    public static OmenDef parse(JsonObject o) {
        return new OmenDef(o.getString("id"), o.getString("name"), o.getString("description"),
                o.getBool("curse", false), ContentLoader.parseColor(o.getString("color", "#c56cf0")),
                o.getDouble("weight", 1), o.getInt("minAct", 1), EffectDef.parseList(o.getArray("effects")));
    }
}
