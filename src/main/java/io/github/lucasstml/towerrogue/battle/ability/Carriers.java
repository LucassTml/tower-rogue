package io.github.lucasstml.towerrogue.battle.ability;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.Enemy;
import io.github.lucasstml.towerrogue.battle.Fx;
import io.github.lucasstml.towerrogue.content.StatusType;
import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/** Enemies that are mostly packaging: what matters is what gets out of them, and when. */
final class Carriers {
    private Carriers() {
    }

    static void register(Map<String, Function<JsonObject, EnemyAbility>> r) {
        r.put("carrier", p -> new Carrier(p.getArray("crew").objects(), p.getDouble("ahead", 0),
                p.has("unless") ? StatusType.valueOf(p.getString("unless").toUpperCase(Locale.ROOT)) : null, p.getString("sealed", null)));
        r.put("hatch", p -> new Hatch(p.getString("enemy"), p.getInt("count", 1), p.getDouble("every")));
        r.put("gestate", p -> new Gestate(p.getString("enemy"), p.getInt("start", 1), p.getInt("max"), p.getDouble("interval")));
    }

    /** Releases its crew on death, unless it dies with a certain status on it. */
    static final class Carrier implements EnemyAbility {
        private final List<JsonObject> crew;
        private final double ahead;
        private final StatusType unless;
        private final String sealed;

        Carrier(List<JsonObject> crew, double ahead, StatusType unless, String sealed) {
            this.crew = crew;
            this.ahead = ahead;
            this.unless = unless;
            this.sealed = sealed;
        }

        @Override
        public void onDeath(Battle b, Enemy e) {
            if (unless != null && e.status.has(unless)) {
                if (sealed != null) b.emit(Fx.text(e.x, e.y - 0.6, sealed, unless.color));
                return;
            }
            double lead = ahead;
            for (JsonObject c : crew) {
                int n = c.getInt("count", 1);
                b.summon(e, c.getString("enemy"), n, lead);
                lead = Math.max(0, lead - 0.25 * n);
            }
        }
    }

    /** Lets a few out for every share of HP it loses, the last share included. */
    static final class Hatch implements EnemyAbility {
        private final String enemy;
        private final int count;
        private final double every;
        private double next;

        Hatch(String enemy, int count, double every) {
            this.enemy = enemy;
            this.count = count;
            this.every = Math.max(0.01, every); // 0 would hatch forever
            this.next = 1 - this.every;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            while (next > 0.01 && e.hpFraction() <= next) {
                next -= every;
                b.summon(e, enemy, count);
            }
        }

        @Override
        public void onDeath(Battle b, Enemy e) {
            for (; next > -0.01; next -= every) b.summon(e, enemy, count);
        }
    }

    /** Carries one more for every few seconds it lives. */
    static final class Gestate implements EnemyAbility {
        private final String enemy;
        private final int max;
        private final double interval;
        private double timer;
        private int inside;

        Gestate(String enemy, int start, int max, double interval) {
            this.enemy = enemy;
            this.inside = start;
            this.max = max;
            this.interval = interval;
            this.timer = interval;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            if (inside >= max || e.status.frozen() || (timer -= dt) > 0) return;
            timer = interval;
            inside++;
            b.emit(Fx.text(e.x, e.y - 0.6, inside + " INSIDE", e.def.color()));
        }

        @Override
        public void onDeath(Battle b, Enemy e) {
            b.summon(e, enemy, inside);
        }
    }
}
