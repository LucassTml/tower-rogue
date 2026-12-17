package io.github.lucasstml.towerrogue.battle.ability;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.Enemy;
import io.github.lucasstml.towerrogue.battle.Fx;
import io.github.lucasstml.towerrogue.battle.Hit;
import io.github.lucasstml.towerrogue.battle.Ward;
import io.github.lucasstml.towerrogue.content.DamageType;
import io.github.lucasstml.towerrogue.content.StatusType;
import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Abilities that keep their owner alive: hiding, blocking, dodging, adapting, coming back. */
final class Defences {
    private Defences() {
    }

    static void register(Map<String, Function<JsonObject, EnemyAbility>> r) {
        r.put("burrow", p -> new Burrow(p.getDouble("interval"), p.getDouble("duration"), p.getDouble("speedMult", 1)));
        r.put("frontArmor", p -> new FrontArmor(p.getDouble("reduction")));
        r.put("dodge", p -> new Dodge(p.getDouble("chance")));
        r.put("shell", p -> new Shell(p.getDouble("interval"), p.getDouble("duration"), p.getDouble("reduction")));
        r.put("ethereal", p -> new Ethereal(p.getDouble("interval"), p.getDouble("duration"), p.getDouble("reduction")));
        r.put("hitCap", p -> new HitCap(p.getDouble("pct")));
        r.put("plating", p -> new Plating(p.getInt("hits")));
        r.put("adapt", p -> new Adapt(p.getDouble("gain"), p.getDouble("max")));
        r.put("reassemble", p -> new Reassemble(p.getDouble("pct"), p.getDouble("delay")));
        r.put("accelerate", p -> new Accelerate(p.getDouble("perSecond"), p.getDouble("max")));
        r.put("mitosis", p -> new Mitosis(p.getInt("count", 2), p.getDouble("hp"), p.getInt("generations", 1)));
        r.put("ward", p -> new Warded(Ward.of(p.getArray("only").strings())));
        r.put("wardPhase", p -> new WardPhase(p.getDouble("interval"), p.getDouble("duration")));
        r.put("mirror", p -> new Mirror(p.getDouble("threshold"), p.getDouble("hp")));
    }

    /** Spawns weaker copies of {@code e} at its position. */
    private static void copy(Battle b, Enemy e, int count, double hp) {
        int before = b.enemies().size();
        b.summon(e, e.def.id(), count);
        for (int i = before; i < b.enemies().size(); i++) {
            Enemy o = b.enemies().get(i);
            double scale = e.maxHp * hp / o.maxHp;
            o.generation = e.generation + 1;
            o.maxHp *= scale;
            o.hp *= scale;
            o.hpFloor *= scale;
            o.maxShield *= scale;
            o.shield *= scale;
        }
    }

    /** Dives underground every {@code interval} seconds; nothing can target it there. Damage over time still works. */
    static final class Burrow implements EnemyAbility {
        private static final double SAFE_DISTANCE = 3;

        private final double interval, duration, speedMult;
        private double timer = -1;

        Burrow(double interval, double duration, double speedMult) {
            this.interval = interval;
            this.duration = duration;
            this.speedMult = speedMult;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            if (timer < 0) timer = interval * (0.3 + 0.7 * b.combatRng().nextDouble());
            timer -= dt;
            if (timer > 0 || e.status.frozen() || e.rooted > 0 || e.remaining() < SAFE_DISTANCE) return;
            timer = interval + duration;
            e.hidden = duration;
            e.haste(speedMult, duration);
            b.emit(Fx.at(Fx.Type.SHOCKWAVE, e.x, e.y, 0.6, e.def.color()));
        }
    }

    /** Blocks most of the damage of direct hits that come from ahead. Shoot it in the back. */
    static final class FrontArmor implements EnemyAbility {
        private final double reduction;
        private final double[] dir = new double[2];
        private double textCooldown;

        FrontArmor(double reduction) {
            this.reduction = reduction;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            textCooldown -= dt;
        }

        @Override
        public void onHit(Battle b, Enemy e, Hit h) {
            if (h.dot || h.source == null || e.status.frozen()) return;
            e.heading(dir);
            double dx = h.source.x() - e.x, dy = h.source.y() - e.y;
            if (dx * dir[0] + dy * dir[1] <= 0.25 * Math.sqrt(dx * dx + dy * dy)) return;
            h.multiplier *= 1 - reduction;
            if (textCooldown <= 0) {
                textCooldown = 1.2;
                b.emit(Fx.text(e.x, e.y - 0.5, "BLOCKED", 0xB0B8C8));
            }
        }
    }

    /** Direct hits may miss completely; freezing it stops the dancing. */
    static final class Dodge implements EnemyAbility {
        private final double chance;

        Dodge(double chance) {
            this.chance = chance;
        }

        @Override
        public void onHit(Battle b, Enemy e, Hit h) {
            if (h.dot || h.source == null || e.status.frozen() || !b.combatRng().chance(chance)) return;
            h.multiplier = 0;
            b.emit(Fx.text(e.x, e.y - 0.4, "MISS", 0xBBBBBB));
        }
    }

    /** Stops and hardens for a while. Damage over time ignores the shell. */
    static final class Shell implements EnemyAbility {
        private final double interval, duration, reduction;
        private double timer, closed;

        Shell(double interval, double duration, double reduction) {
            this.interval = interval;
            this.duration = duration;
            this.reduction = reduction;
            this.timer = interval;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            closed -= dt;
            timer -= dt;
            // Only hides when something hurts, so it never wastes time alone.
            if (timer > 0 || e.timeSinceHit > 0.5) return;
            timer = interval + duration;
            closed = e.rooted = duration;
            b.emit(Fx.at(Fx.Type.PHASE, e.x, e.y, 0.7, e.def.color()));
        }

        @Override
        public void onHit(Battle b, Enemy e, Hit h) {
            if (closed > 0 && !h.dot) h.multiplier *= 1 - reduction;
        }
    }

    /** Fades out periodically: physical damage mostly passes through. Magic does not care. */
    static final class Ethereal implements EnemyAbility {
        private final double interval, duration, reduction;
        private double timer;

        Ethereal(double interval, double duration, double reduction) {
            this.interval = interval;
            this.duration = duration;
            this.reduction = reduction;
            this.timer = interval * 0.4;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            timer -= dt;
            if (timer > 0) return;
            timer = interval + duration;
            e.ghost = duration;
            b.emit(Fx.at(Fx.Type.PHASE, e.x, e.y, 0.6, e.def.color()));
        }

        @Override
        public void onHit(Battle b, Enemy e, Hit h) {
            if (e.ghost > 0 && h.type == DamageType.PHYSICAL) h.multiplier *= 1 - reduction;
        }
    }

    /** No single hit can remove more than a share of its HP: many small hits beat one big one. */
    static final class HitCap implements EnemyAbility {
        private final double pct;

        HitCap(double pct) {
            this.pct = pct;
        }

        @Override
        public void onHit(Battle b, Enemy e, Hit h) {
            double raw = h.amount * h.multiplier, cap = e.maxHp * pct;
            if (raw > cap) h.multiplier *= cap / raw;
        }
    }

    /** The first hits only break plates off, whatever their size. */
    static final class Plating implements EnemyAbility {
        private int plates;

        Plating(int hits) {
            this.plates = hits;
        }

        @Override
        public void onHit(Battle b, Enemy e, Hit h) {
            if (h.dot || plates <= 0) return;
            h.multiplier *= 0.15;
            if (--plates > 0) return;
            b.emit(Fx.at(Fx.Type.SHATTER, e.x, e.y, e.radius(), 0xB0B8C8));
            b.emit(Fx.text(e.x, e.y - 0.6, "PLATES OFF", 0xB0B8C8));
        }
    }

    /** Grows resistant to the damage type that hurts it most and forgets the others: mix your damage. */
    static final class Adapt implements EnemyAbility {
        private final double gain, max;
        private final double[] resist = new double[DamageType.values().length];

        Adapt(double gain, double max) {
            this.gain = gain;
            this.max = max;
        }

        @Override
        public void onHit(Battle b, Enemy e, Hit h) {
            int type = h.type.ordinal();
            double learned = h.amount * h.multiplier / e.maxHp * gain;
            h.multiplier *= 1 - resist[type];
            for (int i = 0; i < resist.length; i++) {
                double before = resist[i];
                resist[i] = i == type ? Math.min(max, before + learned) : Math.max(0, before - learned);
                if (i == type && before < max && resist[i] >= max) {
                    b.emit(Fx.text(e.x, e.y - 0.8, "IMMUNE-ISH TO " + h.type.label.toUpperCase(java.util.Locale.ROOT), h.type.color));
                }
            }
        }
    }

    /** Falls apart once and gets back up, unless it was burning. */
    static final class Reassemble implements EnemyAbility {
        private final double pct, delay;
        private boolean used;

        Reassemble(double pct, double delay) {
            this.pct = pct;
            this.delay = delay;
        }

        @Override
        public boolean preventDeath(Battle b, Enemy e) {
            if (used || e.status.has(StatusType.BURN)) return false;
            used = true;
            e.hp = e.maxHp * pct;
            e.invulnerable = e.rooted = delay;
            e.status.clearAll();
            b.emit(Fx.at(Fx.Type.SHATTER, e.x, e.y, e.radius(), 0xE8E0D0));
            b.emit(Fx.text(e.x, e.y - 0.5, "RATTLE", 0xE8E0D0));
            return true;
        }
    }

    /** Keeps gaining speed until something slows it down. */
    static final class Accelerate implements EnemyAbility {
        private final double perSecond, max;
        private double bonus;

        Accelerate(double perSecond, double max) {
            this.perSecond = perSecond;
            this.max = max;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            boolean stopped = e.status.frozen() || e.status.has(StatusType.SLOW);
            double next = stopped ? Math.max(0, bonus - dt * max) : Math.min(max, bonus + perSecond * dt);
            e.speedMult *= (1 + next) / (1 + bonus);
            bonus = next;
        }
    }

    /** Splits into smaller copies of itself on death, for a few generations. */
    static final class Mitosis implements EnemyAbility {
        private final int count, generations;
        private final double hp;

        Mitosis(int count, double hp, int generations) {
            this.count = count;
            this.hp = hp;
            this.generations = generations;
        }

        @Override
        public void onDeath(Battle b, Enemy e) {
            if (e.generation < generations) copy(b, e, count, hp);
        }
    }

    /** Only one kind of damage ever gets through. */
    record Warded(Ward ward) implements EnemyAbility {
        @Override
        public void onSpawn(Battle b, Enemy e) {
            e.ward(ward, 0);
        }
    }

    /** Every now and then only one kind of damage gets through for a moment; always one that a standing tower deals. */
    static final class WardPhase implements EnemyAbility {
        private final double interval, duration;
        private double timer;

        WardPhase(double interval, double duration) {
            this.interval = interval;
            this.duration = duration;
            this.timer = interval * 0.6;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            timer -= dt;
            if (timer > 0 || e.invulnerable > 0 || e.ward() != null) return;
            timer = interval + duration;
            List<Ward.Source> options = b.standingSources();
            if (options.size() < 2) return;
            Ward.Source s = b.combatRng().pick(options);
            e.ward(new Ward(List.of(s)), duration);
            b.emit(Fx.at(Fx.Type.PHASE, e.x, e.y, e.radius() * 2, s.color));
            b.emit(Fx.text(e.x, e.y - 0.8, "ONLY " + s.label.toUpperCase(java.util.Locale.ROOT), s.color));
        }
    }

    /** Steps out of itself once: a weaker mirror image joins the fight. */
    static final class Mirror implements EnemyAbility {
        private final double threshold, hp;
        private boolean used;

        Mirror(double threshold, double hp) {
            this.threshold = threshold;
            this.hp = hp;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            if (used || e.generation > 0 || e.hpFraction() > threshold) return;
            used = true;
            copy(b, e, 1, hp);
            b.emit(Fx.text(e.x, e.y - 0.8, "SPLITS IN TWO", e.def.color()));
        }
    }
}
