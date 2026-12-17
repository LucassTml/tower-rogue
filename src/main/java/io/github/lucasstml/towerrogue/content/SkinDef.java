package io.github.lucasstml.towerrogue.content;

import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

/** Names of the unlockable looks of one tower, from {@code skins.json}; purely cosmetic. */
public record SkinDef(String tower, List<String> names) {
    /** Skins per tower; the last one is the gold prestige skin. */
    public static final int COUNT = 3;

    /** @param skin 0 is the original look */
    public String name(int skin) {
        return skin == 0 ? "Original" : skin <= names.size() ? names.get(skin - 1) : "Skin " + skin;
    }

    public static SkinDef parse(JsonObject o) {
        List<String> names = new ArrayList<>();
        for (JsonObject s : o.getArray("skins").objects()) names.add(s.getString("name"));
        if (names.size() > COUNT) throw new ContentException("at most " + COUNT + " skins per tower");
        return new SkinDef(o.getString("tower"), List.copyOf(names));
    }
}
