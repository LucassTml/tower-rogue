package io.github.lucasstml.towerrogue.battle;

import io.github.lucasstml.towerrogue.content.DamageType;
import io.github.lucasstml.towerrogue.content.EffectDef;
import io.github.lucasstml.towerrogue.content.EnemyDef;
import io.github.lucasstml.towerrogue.content.OnHitDef;
import io.github.lucasstml.towerrogue.content.Stat;
import io.github.lucasstml.towerrogue.content.StatusType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Total immunity with a hole in it: a warded enemy only takes damage from the listed sources.
 * Permanent wards come from the {@code ward} ability ({@code {"type":"ward","only":["fire"]}}),
 * short ones from {@code wardPhase}.
 */
public record Ward(List<Source> only) {

    /** FROZEN lets every hit through while the enemy is frozen. */
    public enum Source {
        EXPLOSION("explosions", 0xF2A93B), PHYSICAL("physical damage", DamageType.PHYSICAL.color), FIRE("fire", DamageType.FIRE.color),
        FROST("frost", DamageType.FROST.color), ARCANE("arcane damage", DamageType.ARCANE.color), POISON("poison", DamageType.POISON.color),
        FROZEN("anything while frozen", 0xBFF0FF);

        public final String label;
        public final int color;

        Source(String label, int color) {
            this.label = label;
            this.color = color;
        }

        boolean matches(DamageType t) {
            return name().equals(t.name());
        }
    }

    public static Ward of(List<String> names) {
        List<Source> out = new ArrayList<>();
        for (String n : names) out.add(Source.valueOf(n.toUpperCase(Locale.ROOT)));
        if (out.isEmpty()) throw new IllegalArgumentException("a ward needs at least one weakness");
        return new Ward(List.copyOf(out));
    }

    /** The permanent ward of an enemy type, or null. */
    public static Ward of(EnemyDef def) {
        for (EffectDef a : def.abilities()) if (a.type().equals("ward")) return of(a.params().getArray("only").strings());
        return null;
    }

    boolean lets(Hit h) {
        for (Source s : only) {
            if (s == Source.EXPLOSION ? h.explosive : s == Source.FROZEN ? h.target.status.frozen() : s.matches(h.type)) return true;
        }
        return false;
    }

    /** Whether a tower can do anything about it right now: its hits, its burns or its poison get through. */
    boolean vulnerableTo(Tower t, Enemy e) {
        for (Source s : only) {
            switch (s) {
                case EXPLOSION -> {
                    if (t.stats.flag(Stat.EXPLOSIVE)) return true;
                }
                case FROZEN -> {
                    if (e.status.frozen() || inflicts(t.onHit, StatusType.FREEZE)) return true;
                }
                default -> {
                    if (s.matches(t.def.damageType()) || s == Source.FIRE && inflicts(t.onHit, StatusType.BURN)
                            || s == Source.POISON && inflicts(t.onHit, StatusType.POISON)) return true;
                }
            }
        }
        return false;
    }

    static boolean inflicts(List<OnHitDef> onHit, StatusType type) {
        for (OnHitDef o : onHit) if (o.status() == type) return true;
        return false;
    }

    /** The main weakness, for icons. */
    public Source icon() {
        return only.get(0);
    }

    /** "Only explosions hurt it" */
    public String describe() {
        Source s = only.get(0);
        String verb = s == Source.EXPLOSION ? " hurt it" : " hurts it";
        return "Only " + s.label + verb + (only.contains(Source.FROZEN) ? ", unless it is frozen" : "");
    }
}
