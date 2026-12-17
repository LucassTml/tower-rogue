package io.github.lucasstml.towerrogue.battle;

import io.github.lucasstml.towerrogue.content.Balance;
import io.github.lucasstml.towerrogue.json.JsonArray;
import io.github.lucasstml.towerrogue.json.JsonObject;

/**
 * One section of balance.json read with defaults: a missing key keeps the value the code was
 * written with, so the file only needs the numbers someone wants to change.
 */
public record Tuning(JsonObject o) {

    public static Tuning of(Balance b, String section) {
        return new Tuning(b == null ? new JsonObject() : b.section(section));
    }

    public static Tuning empty() {
        return new Tuning(new JsonObject());
    }

    public double d(String key, double def) {
        return o.getDouble(key, def);
    }

    public int i(String key, int def) {
        return o.getInt(key, def);
    }

    /** A {@code [min, max]} pair. */
    public double[] pair(String key, double min, double max) {
        JsonArray a = o.optArray(key);
        return a.size() >= 2 ? new double[]{a.getDouble(0), a.getDouble(1)} : new double[]{min, max};
    }

    /** A list of numbers, or the defaults when absent or empty. */
    public double[] list(String key, double... defs) {
        JsonArray a = o.optArray(key);
        if (a.isEmpty()) return defs;
        double[] out = new double[a.size()];
        for (int k = 0; k < out.length; k++) out[k] = a.getDouble(k);
        return out;
    }

    /** Entry {@code index} of a list, the last one for larger indices. */
    public double at(String key, int index, double... defs) {
        double[] v = list(key, defs);
        return v[Math.max(0, Math.min(index, v.length - 1))];
    }

    /** A number inside a nested object, e.g. a per-style factor. */
    public double in(String object, String key, double def) {
        return o.optObject(object).getDouble(key, def);
    }
}
