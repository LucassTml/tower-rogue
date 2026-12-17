package io.github.lucasstml.towerrogue.battle.power;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.Enemy;
import io.github.lucasstml.towerrogue.battle.Fx;
import io.github.lucasstml.towerrogue.battle.Hit;
import io.github.lucasstml.towerrogue.battle.Tower;
import io.github.lucasstml.towerrogue.battle.Zone;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.ContentException;
import io.github.lucasstml.towerrogue.content.DamageType;
import io.github.lucasstml.towerrogue.content.EffectDef;
import io.github.lucasstml.towerrogue.content.PowerDef;
import io.github.lucasstml.towerrogue.content.StatusType;
import io.github.lucasstml.towerrogue.json.JsonArray;
import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/**
 * Registry of power effect types used by {@code powers.json}. Effects compose: {@code zone},
 * {@code strikes} and {@code wish} contain other effects, so most powers are pure data.
 */
public final class Powers {
    private static final Map<String, Function<JsonObject, PowerEffect>> REGISTRY = new HashMap<>();
    private static final double BOSS_HP_PCT = 0.2;

    static {
        REGISTRY.put("damage", p -> {
            DamageType type = damageType(p);
            double hpPct = p.getDouble("hpPct", 0);
            boolean quiet = p.getBool("global", false), explosive = p.getBool("explosive", false);
            return (b, d, x, y) -> {
                double dmg = scaled(b, p, "amount") * b.mods().powerMult();
                if (!quiet) b.emit(Fx.at(Fx.Type.EXPLOSION, x, y, radius(p, d), d.color()));
                for (Enemy e : targets(b, p, d, x, y)) {
                    double pct = hpPct * e.maxHp * (e.boss() ? BOSS_HP_PCT : 1) * b.mods().powerMult();
                    Hit h = new Hit(null, e, type, dmg + pct);
                    h.explosive = explosive;
                    b.damage(h);
                }
            };
        });
        REGISTRY.put("status", p -> {
            StatusType type = StatusType.valueOf(p.getString("status").toUpperCase(Locale.ROOT));
            double duration = p.getDouble("duration");
            int stacks = p.getInt("stacks", 1);
            boolean scales = type == StatusType.BURN || type == StatusType.POISON;
            return (b, d, x, y) -> {
                double mag = scaled(b, p, "magnitude") * (scales ? b.mods().powerMult() : 1);
                for (Enemy e : targets(b, p, d, x, y)) {
                    for (int i = 0; i < stacks; i++) b.applyStatus(e, type, mag, duration, null);
                }
            };
        });
        REGISTRY.put("stun", p -> {
            double seconds = p.getDouble("seconds");
            return (b, d, x, y) -> {
                for (Enemy e : targets(b, p, d, x, y)) b.applyStatus(e, StatusType.FREEZE, 0, seconds, null);
            };
        });
        REGISTRY.put("hold", p -> {
            double seconds = p.getDouble("seconds");
            return (b, d, x, y) -> {
                for (Enemy e : targets(b, p, d, x, y)) b.hold(e, seconds * b.mods().powerMult());
            };
        });
        REGISTRY.put("push", p -> {
            double tiles = p.getDouble("tiles");
            return (b, d, x, y) -> {
                for (Enemy e : targets(b, p, d, x, y)) {
                    double ox = e.x, oy = e.y;
                    b.pushBack(e, tiles * b.mods().powerMult());
                    b.emit(Fx.line(Fx.Type.BLINK, ox, oy, e.x, e.y, d.color()));
                }
            };
        });
        REGISTRY.put("pull", p -> {
            double tiles = p.getDouble("tiles");
            return (b, d, x, y) -> {
                for (Enemy e : targets(b, p, d, x, y)) b.dragTowards(e, x, y, tiles);
            };
        });
        REGISTRY.put("execute", p -> {
            double below = p.getDouble("below");
            return (b, d, x, y) -> {
                for (Enemy e : targets(b, p, d, x, y)) if (e.hpFraction() < below) b.execute(e, null);
            };
        });
        REGISTRY.put("chain", p -> {
            DamageType type = damageType(p);
            int jumps = p.getInt("jumps");
            double range = p.getDouble("range", 2);
            return (b, d, x, y) -> {
                double dmg = scaled(b, p, "amount") * b.mods().powerMult(), fx = x, fy = y - 3;
                List<Enemy> hit = new ArrayList<>();
                Enemy e = b.targeting().nearestExcept(x, y, radius(p, d) + 0.5, true, hit, b.enemies());
                for (int i = 0; i <= jumps && e != null; i++) {
                    b.emit(Fx.line(Fx.Type.CHAIN, fx, fy, e.x, e.y, d.color()));
                    fx = e.x;
                    fy = e.y;
                    hit.add(e);
                    b.damage(new Hit(null, e, type, dmg));
                    e = b.targeting().nearestExcept(fx, fy, range, true, hit, b.enemies());
                }
            };
        });
        REGISTRY.put("heal", p -> (b, d, x, y) -> {
            int hp = (int) Math.round(scaled(b, p, "amount") * b.mods().powerMult());
            b.healBase(hp);
            b.emit(Fx.at(Fx.Type.HEAL, b.map().baseX() + 0.5, b.map().baseY() + 0.5, 1.2, 0x6AD182));
            b.emit(Fx.text(b.map().baseX() + 0.5, b.map().baseY() - 0.2, "+" + hp + " HP", 0x6AD182));
        });
        REGISTRY.put("mana", p -> (b, d, x, y) -> {
            int mana = (int) Math.round(scaled(b, p, "amount") * b.mods().powerMult());
            b.addMana(mana);
            b.emit(Fx.text(x, y, "+" + mana + " mana", 0x5AB0FF));
        });
        REGISTRY.put("bounty", p -> {
            double seconds = p.getDouble("seconds");
            return (b, d, x, y) -> b.addBounty((int) Math.round(scaled(b, p, "amount") * b.mods().powerMult()), seconds);
        });
        REGISTRY.put("shield", p -> {
            int charges = p.getInt("charges");
            return (b, d, x, y) -> {
                int n = (int) Math.max(1, Math.round(charges * b.mods().powerMult()));
                b.addBaseShield(n);
                b.emit(Fx.at(Fx.Type.PULSE, b.map().baseX() + 0.5, b.map().baseY() + 0.5, 1.4, d.color()));
            };
        });
        REGISTRY.put("boost", p -> {
            double damage = p.getDouble("damage", 0), speed = p.getDouble("speed", 0), seconds = p.getDouble("seconds");
            boolean global = p.getBool("global", false);
            return (b, d, x, y) -> {
                double m = b.mods().powerMult(), r = radius(p, d);
                for (Tower t : b.towers()) {
                    if (!global && Math.hypot(t.x() - x, t.y() - y) > r) continue;
                    t.boost(damage * m, speed * m, seconds);
                    b.emit(Fx.at(Fx.Type.SPAWN, t.x(), t.y(), 0.7, d.color()));
                }
            };
        });
        REGISTRY.put("zone", p -> {
            List<PowerEffect> tick = list(p.getArray("effects")), end = list(p.optArray("end"));
            double seconds = p.getDouble("seconds"), interval = p.getDouble("interval");
            return (b, d, x, y) -> b.addZone(new Zone(d.id(), x, y, radius(p, d), d.color(), seconds, interval,
                    bt -> castAll(tick, bt, d, x, y), bt -> castAll(end, bt, d, x, y)));
        });
        REGISTRY.put("strikes", p -> {
            List<PowerEffect> each = list(p.getArray("effects"));
            int count = p.getInt("count");
            double interval = p.getDouble("interval");
            return (b, d, x, y) -> b.addZone(new Zone(d.id(), x, y, 0, d.color(), count * interval, interval, bt -> {
                List<Enemy> alive = new ArrayList<>();
                for (Enemy e : bt.enemies()) if (e.alive) alive.add(e);
                if (alive.isEmpty()) return;
                Enemy e = bt.combatRng().pick(alive);
                bt.emit(Fx.line(Fx.Type.CHAIN, e.x + 1.5, e.y - 4, e.x, e.y, d.color()));
                castAll(each, bt, d, e.x, e.y);
            }, null));
        });
        REGISTRY.put("wish", p -> {
            List<JsonObject> options = p.getArray("options").objects();
            List<List<PowerEffect>> effects = new ArrayList<>();
            for (JsonObject o : options) effects.add(list(o.getArray("effects")));
            return (b, d, x, y) -> {
                JsonObject o = b.combatRng().weighted(options, w -> w.getDouble("weight", 1));
                b.emit(Fx.text(x, y - 1, o.getString("text"), d.color()));
                castAll(effects.get(options.indexOf(o)), b, d, x, y);
            };
        });
    }

    private Powers() {
    }

    public static void cast(Battle b, PowerDef d, double x, double y) {
        for (EffectDef e : d.effects()) create(d, e).cast(b, d, x, y);
    }

    private static PowerEffect create(PowerDef d, EffectDef e) {
        try {
            return create(e);
        } catch (RuntimeException ex) {
            throw new ContentException("power '" + d.id() + "': " + ex.getMessage(), ex);
        }
    }

    private static PowerEffect create(EffectDef e) {
        Function<JsonObject, PowerEffect> f = REGISTRY.get(e.type());
        if (f == null) throw new ContentException("unknown effect '" + e.type() + "'");
        return f.apply(e.params());
    }

    public static void validate(Content c) {
        for (PowerDef d : c.powers()) for (EffectDef e : d.effects()) create(d, e);
    }

    // ------------------------------------------------------------------ helpers

    private static List<PowerEffect> list(JsonArray arr) {
        List<PowerEffect> out = new ArrayList<>();
        for (EffectDef e : EffectDef.parseList(arr)) out.add(create(e));
        return out;
    }

    private static void castAll(List<PowerEffect> effects, Battle b, PowerDef d, double x, double y) {
        for (PowerEffect e : effects) e.cast(b, d, x, y);
    }

    private static DamageType damageType(JsonObject p) {
        return DamageType.valueOf(p.getString("damageType", "arcane").toUpperCase(Locale.ROOT));
    }

    private static double scaled(Battle b, JsonObject p, String key) {
        return p.getDouble(key) + p.getDouble("perAct", 0) * (b.config().act() - 1);
    }

    private static double radius(JsonObject p, PowerDef d) {
        return p.getDouble("radius", d.radius());
    }

    private static List<Enemy> targets(Battle b, JsonObject p, PowerDef d, double x, double y) {
        double r = p.getBool("global", false) ? 1000 : radius(p, d);
        return b.targeting().inRadius(x, y, r, p.getBool("ground", false) ? 0 : 2, b.enemies());
    }
}
