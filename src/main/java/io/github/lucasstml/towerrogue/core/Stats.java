package io.github.lucasstml.towerrogue.core;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/**
 * Named counters ("kills", "damage.tower.archer"...) collected by battles and runs and fed to
 * achievements and the end-of-run report. Keys starting with {@code max.} keep the highest
 * value when merged; every other key is summed.
 */
public final class Stats {
    private final Map<String, Long> values = new TreeMap<>();

    public void add(String key, long amount) {
        if (amount != 0) values.merge(key, amount, Long::sum);
    }

    /** Records a high-water mark under {@code max.<key>}. */
    public void max(String key, long value) {
        values.merge("max." + key, value, Math::max);
    }

    public void set(String key, long value) {
        values.put(key, value);
    }

    public long get(String key) {
        return values.getOrDefault(key, 0L);
    }

    public void merge(Stats other) {
        other.values.forEach((k, v) -> {
            if (k.startsWith("max.")) values.merge(k, v, Math::max);
            else values.merge(k, v, Long::sum);
        });
    }

    public Map<String, Long> view() {
        return Collections.unmodifiableMap(values);
    }

    /** Entries under a prefix with the prefix removed, e.g. {@code withPrefix("damage.tower.")}. */
    public Map<String, Long> withPrefix(String prefix) {
        Map<String, Long> out = new TreeMap<>();
        values.forEach((k, v) -> {
            if (k.startsWith(prefix)) out.put(k.substring(prefix.length()), v);
        });
        return out;
    }
}
