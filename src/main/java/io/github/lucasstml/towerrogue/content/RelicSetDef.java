package io.github.lucasstml.towerrogue.content;

import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.List;

/** Owning {@code need} of the listed relics transforms the hero and grants extra effects. */
public record RelicSetDef(String id, String name, String description, int color, List<String> relics, int need,
                          List<EffectDef> effects) {

    public int owned(List<String> have) {
        int n = 0;
        for (String r : relics) if (have.contains(r)) n++;
        return n;
    }

    public boolean active(List<String> have) {
        return owned(have) >= need;
    }

    public static RelicSetDef parse(JsonObject o) {
        return new RelicSetDef(o.getString("id"), o.getString("name"), o.getString("description"),
                ContentLoader.parseColor(o.getString("color", "#f2c14e")),
                List.copyOf(o.getArray("relics").strings()), o.getInt("need", 3), EffectDef.parseList(o.getArray("effects")));
    }
}
