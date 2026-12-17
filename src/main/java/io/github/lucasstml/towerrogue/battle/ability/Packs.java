package io.github.lucasstml.towerrogue.battle.ability;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.Enemy;
import io.github.lucasstml.towerrogue.battle.Fx;
import io.github.lucasstml.towerrogue.battle.Hit;
import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Abilities about other enemies: helping, avenging, raising or eating them. Kill order matters against these. */
final class Packs {
    private static final double PULSE = 0.5;

    private Packs() {
    }

    static void register(Map<String, Function<JsonObject, EnemyAbility>> r) {
        r.put("hasteAura", p -> new HasteAura(p.getDouble("radius"), p.getDouble("amount")));
        r.put("armorAura", p -> new ArmorAura(p.getDouble("radius"), p.getDouble("armor")));
        r.put("shieldAllies", p -> new ShieldAllies(p.getDouble("radius"), p.getDouble("pct"), p.getDouble("interval")));
        r.put("cleanse", p -> new Cleanse(p.getDouble("radius"), p.getDouble("interval")));
        r.put("martyr", p -> new Martyr(p.getDouble("radius"), p.getDouble("heal"), p.getDouble("haste"), p.getDouble("duration")));
        r.put("feast", p -> new Feast(p.getDouble("radius"), p.getDouble("heal"), p.getDouble("haste")));
        r.put("resurrect", p -> new Resurrect(p.getString("enemy"), p.getInt("max"), p.getDouble("interval")));
        r.put("devour", p -> new Devour(p.getDouble("radius"), p.getDouble("heal"), p.getDouble("interval")));
        r.put("guarded", p -> new Guarded(p.getDouble("radius"), p.getDouble("reduction"), p.getBool("others", false)));
        r.put("surge", p -> new Surge(p.getDouble("radius"), p.getDouble("distance"), p.getDouble("interval")));
        r.put("summonAny", p -> new SummonAny(p.getArray("pool").strings(), p.getInt("count", 1), p.getDouble("interval")));
    }

    private static List<Enemy> near(Battle b, Enemy e, double radius) {
        List<Enemy> out = b.targeting().inRadius(e.x, e.y, radius, 2, b.enemies());
        out.remove(e);
        return out;
    }

    /** Allies close by walk faster. */
    static final class HasteAura implements EnemyAbility {
        private final double radius, amount;
        private double timer;

        HasteAura(double radius, double amount) {
            this.radius = radius;
            this.amount = amount;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            timer -= dt;
            if (timer > 0) return;
            timer += PULSE;
            for (Enemy o : near(b, e, radius)) o.haste(1 + amount, PULSE * 1.4);
        }
    }

    /** Allies close by borrow flat armor. */
    static final class ArmorAura implements EnemyAbility {
        private final double radius, armor;
        private double timer;

        ArmorAura(double radius, double armor) {
            this.radius = radius;
            this.armor = armor;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            timer -= dt;
            if (timer > 0) return;
            timer += PULSE;
            for (Enemy o : near(b, e, radius)) o.lendArmor(armor, PULSE * 1.4);
        }
    }

    /** Periodically wraps allies in a shield worth a share of their HP (a quarter of that for bosses). */
    static final class ShieldAllies implements EnemyAbility {
        private final double radius, pct, interval;
        private double timer;

        ShieldAllies(double radius, double pct, double interval) {
            this.radius = radius;
            this.pct = pct;
            this.interval = interval;
            this.timer = interval * 0.5;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            timer -= dt;
            if (timer > 0 || e.status.frozen()) return;
            timer = interval;
            boolean any = false;
            for (Enemy o : near(b, e, radius)) {
                double amount = o.maxHp * pct * (o.boss() ? 0.25 : 1);
                o.maxShield = Math.max(o.maxShield, amount);
                o.shield = Math.min(o.maxShield, o.shield + amount);
                any = true;
            }
            if (any) b.emit(Fx.at(Fx.Type.HEAL, e.x, e.y, radius, 0x5AB0FF));
        }
    }

    /** Periodically washes slows, burns and poison off everyone nearby. */
    static final class Cleanse implements EnemyAbility {
        private final double radius, interval;
        private double timer;

        Cleanse(double radius, double interval) {
            this.radius = radius;
            this.interval = interval;
            this.timer = interval;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            timer -= dt;
            if (timer > 0 || e.status.frozen()) return;
            timer = interval;
            e.status.clearAll();
            for (Enemy o : near(b, e, radius)) o.status.clearAll();
            b.emit(Fx.at(Fx.Type.HEAL, e.x, e.y, radius, 0xD8F0FF));
        }
    }

    /** Dying inspires the others: they heal and hurry. */
    static final class Martyr implements EnemyAbility {
        private final double radius, heal, haste, duration;

        Martyr(double radius, double heal, double haste, double duration) {
            this.radius = radius;
            this.heal = heal;
            this.haste = haste;
            this.duration = duration;
        }

        @Override
        public void onDeath(Battle b, Enemy e) {
            for (Enemy o : near(b, e, radius)) {
                o.hp = Math.min(o.maxHp, o.hp + o.maxHp * heal * (o.boss() ? 0.1 : 1));
                o.haste(1 + haste, duration);
            }
            b.emit(Fx.at(Fx.Type.HEAL, e.x, e.y, radius, 0xF2C14E));
        }
    }

    /** Eats whoever dies nearby: heals and runs for a moment. */
    static final class Feast implements EnemyAbility {
        private final double radius, heal, haste;

        Feast(double radius, double heal, double haste) {
            this.radius = radius;
            this.heal = heal;
            this.haste = haste;
        }

        @Override
        public void onAllyDeath(Battle b, Enemy e, Enemy dead) {
            double dx = dead.x - e.x, dy = dead.y - e.y;
            if (dx * dx + dy * dy > radius * radius) return;
            e.hp = Math.min(e.maxHp, e.hp + e.maxHp * heal);
            e.haste(1 + haste, 2);
            b.emit(Fx.at(Fx.Type.HEAL, e.x, e.y, 0.5, 0xC0392B));
        }
    }

    /** Counts the fallen and periodically raises up to {@code max} of them as {@code enemy}. */
    static final class Resurrect implements EnemyAbility {
        private final String enemy;
        private final int max;
        private final double interval;
        private double timer;
        private int graves = 1;

        Resurrect(String enemy, int max, double interval) {
            this.enemy = enemy;
            this.max = max;
            this.interval = interval;
            this.timer = interval;
        }

        @Override
        public void onAllyDeath(Battle b, Enemy e, Enemy dead) {
            if (!dead.def.id().equals(enemy)) graves++;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            timer -= dt;
            if (timer > 0 || e.invulnerable > 0) return;
            timer = interval;
            int n = Math.min(max, graves);
            graves = 0;
            if (n == 0) return;
            b.summon(e, enemy, n);
            b.emit(Fx.text(e.x, e.y - 0.8, "RISE", 0xE8E0D0));
        }
    }

    /** Periodically swallows the closest minion and heals. Starve it. */
    static final class Devour implements EnemyAbility {
        private final double radius, heal, interval;
        private double timer;

        Devour(double radius, double heal, double interval) {
            this.radius = radius;
            this.heal = heal;
            this.interval = interval;
            this.timer = interval;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            timer -= dt;
            if (timer > 0 || e.invulnerable > 0) return;
            timer = interval;
            Enemy food = null;
            double best = Double.MAX_VALUE;
            for (Enemy o : near(b, e, radius)) {
                double d2 = (o.x - e.x) * (o.x - e.x) + (o.y - e.y) * (o.y - e.y);
                if (!o.boss() && o.invulnerable <= 0 && d2 < best) {
                    best = d2;
                    food = o;
                }
            }
            if (food == null) return;
            b.emit(Fx.line(Fx.Type.CHAIN, food.x, food.y, e.x, e.y, e.def.color()));
            if (!b.execute(food, null)) return;
            e.hp = Math.min(e.maxHp, e.hp + e.maxHp * heal);
            b.emit(Fx.text(e.x, e.y - 0.8, "GULP", 0x6AD182));
        }
    }

    /** Takes much less damage while any minion ({@code others}: of another kind) stands close. Clear the choir first. */
    static final class Guarded implements EnemyAbility {
        private final double radius, reduction;
        private final boolean others;
        private double timer;
        private boolean guarded;

        Guarded(double radius, double reduction, boolean others) {
            this.radius = radius;
            this.reduction = reduction;
            this.others = others;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            timer -= dt;
            if (timer > 0) return;
            timer += 0.25;
            boolean before = guarded;
            guarded = false;
            for (Enemy o : near(b, e, radius)) if (!o.boss() && (!others || o.def != e.def)) guarded = true;
            if (guarded != before) b.emit(Fx.text(e.x, e.y - 0.8, guarded ? "GUARDED" : "EXPOSED", 0xF2C14E));
        }

        @Override
        public void onHit(Battle b, Enemy e, Hit h) {
            if (guarded) h.multiplier *= 1 - reduction;
        }
    }

    /** A wave that washes nearby allies forward (never into the base). */
    static final class Surge implements EnemyAbility {
        private final double radius, distance, interval;
        private double timer;

        Surge(double radius, double distance, double interval) {
            this.radius = radius;
            this.distance = distance;
            this.interval = interval;
            this.timer = interval;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            timer -= dt;
            if (timer > 0 || e.status.frozen()) return;
            timer = interval;
            b.emit(Fx.at(Fx.Type.SHOCKWAVE, e.x, e.y, radius, 0x6FB7E6));
            for (Enemy o : near(b, e, radius)) {
                double room = o.remaining() - 2;
                if (o.boss() || room <= 0) continue;
                double ox = o.x, oy = o.y;
                o.setDist(o.dist() + Math.min(distance, room));
                o.syncPosition();
                b.emit(Fx.line(Fx.Type.BLINK, ox, oy, o.x, o.y, 0x6FB7E6));
            }
        }
    }

    /** Summons random members of a pool. */
    static final class SummonAny implements EnemyAbility {
        private final List<String> pool;
        private final int count;
        private final double interval;
        private double timer;

        SummonAny(List<String> pool, int count, double interval) {
            this.pool = List.copyOf(pool);
            this.count = count;
            this.interval = interval;
            this.timer = interval * 0.5;
        }

        @Override
        public void update(Battle b, Enemy e, double dt) {
            if (e.invulnerable > 0) return;
            timer -= dt;
            if (timer > 0) return;
            timer = interval;
            b.summon(e, b.combatRng().pick(pool), count);
        }
    }
}
