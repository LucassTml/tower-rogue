package io.github.lucasstml.towerrogue.relic;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.Hit;
import io.github.lucasstml.towerrogue.battle.Tower;
import io.github.lucasstml.towerrogue.content.ContentException;
import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

/**
 * The {@code "buff"} effect: a damage or attack speed bonus that follows the battle, either while a
 * condition holds ({@code when}) or growing with a counter ({@code per}).
 */
final class Buff {
    private final boolean damage;
    private final double pct, each, cap;
    private final String tag, per;
    private final Predicate<Battle> when;
    private final ToDoubleFunction<Battle> counter;

    Buff(JsonObject p) {
        String stat = p.getString("stat", "damage");
        if (!stat.equals("damage") && !stat.equals("attack_speed")) {
            throw new ContentException("buff stat must be damage or attack_speed, not '" + stat + "'");
        }
        damage = stat.equals("damage");
        pct = p.getDouble("pct");
        each = p.getDouble("each", 1);
        cap = p.getDouble("cap", Double.MAX_VALUE);
        tag = p.getString("tag", null);
        per = p.getString("per", null);
        when = Conditions.battle(p.getString("when", "always"), p.getDouble("threshold", 0.5));
        counter = per == null || per.equals("towerKills") ? b -> 1 : Conditions.counter(per);
    }

    /** @param on extra switch, used by effects that rotate buffs every wave */
    void attach(Battle b, BooleanSupplier on) {
        if (damage) {
            b.bus().subscribe(Hit.class, h -> {
                if (on.getAsBoolean()) h.multiplier *= Math.max(0, 1 + value(b, h.source));
            });
        } else {
            new SpeedBuff(b, t -> on.getAsBoolean() ? value(b, t) : 0);
        }
    }

    private double value(Battle b, Tower t) {
        if (tag != null && (t == null || !t.def.hasTag(tag))) return 0;
        if (!when.test(b)) return 0;
        if (per == null) return pct;
        double n = per.equals("towerKills") ? (t == null ? 0 : t.kills()) : counter.applyAsDouble(b);
        double v = Math.floor(n / each) * pct;
        return v < 0 ? Math.max(-cap, v) : Math.min(cap, v);
    }
}
