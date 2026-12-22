package io.github.lucasstml.towerrogue.relic;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.BattleEvents;
import io.github.lucasstml.towerrogue.battle.Enemy;
import io.github.lucasstml.towerrogue.battle.Fx;
import io.github.lucasstml.towerrogue.battle.Hit;
import io.github.lucasstml.towerrogue.battle.Tower;
import io.github.lucasstml.towerrogue.battle.power.Powers;
import io.github.lucasstml.towerrogue.content.ContentException;
import io.github.lucasstml.towerrogue.content.DamageType;
import io.github.lucasstml.towerrogue.content.PowerDef;
import io.github.lucasstml.towerrogue.content.Rarity;
import io.github.lucasstml.towerrogue.content.StatusType;
import io.github.lucasstml.towerrogue.json.JsonArray;
import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Registry of the actions an {@code "on"} effect can perform. Documented for content writers at the
 * top of {@code relics.json}. Damage dealt here has no source tower, so it never counts as a tower
 * hit and cannot trigger "hit" or "crit" effects again.
 */
final class BattleActions {
    private static final int GOLD = 0xF2C14E, MANA = 0x5AB0FF, HEAL = 0x6AD182, BAD = 0xE05561;
    private static final Map<String, Function<JsonObject, BattleAction>> REGISTRY = new HashMap<>();

    static {
        REGISTRY.put("mana", p -> {
            double amount = p.getDouble("amount", 0), perAct = p.getDouble("perAct", 0), pct = p.getDouble("pct", 0);
            return c -> {
                int n = (int) Math.round(amount + perAct * (act(c) - 1) + pct * c.amount());
                c.battle().addMana(n);
                popup(c, n, "mana", MANA);
            };
        });
        REGISTRY.put("gold", p -> {
            int amount = p.getInt("amount");
            return c -> {
                c.battle().stats().add("gold.found", amount);
                popup(c, amount, "gold", GOLD);
            };
        });
        REGISTRY.put("maxHp", p -> {
            int amount = p.getInt("amount");
            return c -> {
                c.battle().stats().add("maxhp.found", amount);
                popup(c, amount, "max HP", HEAL);
            };
        });
        REGISTRY.put("heal", p -> {
            int amount = p.getInt("amount");
            return c -> {
                c.battle().healBase(amount);
                popup(c, amount, "HP", HEAL);
            };
        });
        REGISTRY.put("hurt", p -> {
            int amount = p.getInt("amount");
            return c -> {
                c.battle().hurtBase(amount);
                popup(c, -amount, "HP", BAD);
            };
        });
        REGISTRY.put("damage", BattleActions::damage);
        REGISTRY.put("status", p -> {
            StatusType status = StatusType.valueOf(p.getString("status").toUpperCase(Locale.ROOT));
            double mag = p.getDouble("magnitude", 0), perAct = p.getDouble("perAct", 0), dur = p.getDouble("duration");
            int stacks = p.getInt("stacks", 1);
            Targets targets = targets(p, "subject");
            return c -> {
                for (Enemy e : targets.pick(c)) {
                    for (int i = 0; i < stacks; i++) {
                        c.battle().applyStatus(e, status, mag + perAct * (act(c) - 1), dur, c.tower());
                    }
                    if (e != c.enemy()) c.battle().emit(Fx.at(Fx.Type.PULSE, e.x, e.y, 0.5, status.color));
                }
            };
        });
        REGISTRY.put("push", p -> {
            double tiles = p.getDouble("tiles");
            Targets targets = targets(p, "subject");
            return c -> {
                for (Enemy e : targets.pick(c)) {
                    double fromX = e.x, fromY = e.y;
                    e.setDist(e.dist() - (e.boss() ? tiles * 0.25 : tiles));
                    c.battle().emit(Fx.line(Fx.Type.BLINK, fromX, fromY, fromX, fromY, 0xC08CFF));
                }
            };
        });
        REGISTRY.put("execute", p -> {
            Targets targets = targets(p, "subject");
            return c -> {
                for (Enemy e : targets.pick(c)) {
                    if (e.boss()) continue;
                    c.battle().emit(Fx.text(e.x, e.y - 0.6, p.getString("text", "SNIP"), BAD));
                    c.battle().damage(new Hit(null, e, DamageType.ARCANE, (e.hp + e.shield) * 50));
                }
            };
        });
        REGISTRY.put("twin", p -> {
            int count = p.getInt("count", 1);
            return c -> {
                if (c.enemy() == null || c.enemy().boss()) return;
                int before = c.battle().enemies().size();
                c.battle().summon(c.enemy(), c.enemy().def.id(), count);
                // Twins are copies: they pay no mana when killed.
                for (int i = before; i < c.battle().enemies().size(); i++) c.battle().enemies().get(i).barren = true;
            };
        });
        REGISTRY.put("boost", TimedBoost::new);
        REGISTRY.put("ward", p -> new Ward(p.getInt("charges", 1), p.getInt("max", 5)));
        REGISTRY.put("recharge", p -> {
            double seconds = p.getBool("full", false) ? 1e6 : p.getDouble("seconds");
            return c -> c.battle().rechargePowers(seconds);
        });
        REGISTRY.put("freeTower", p -> c -> {
            c.battle().addFreeTowers(p.getInt("count", 1));
            c.battle().emit(Fx.text(c.x(), c.y() - 0.6, "Free tower!", GOLD));
        });
        REGISTRY.put("jam", p -> {
            double seconds = p.getDouble("seconds");
            int count = p.getInt("count", 1);
            return c -> {
                List<Tower> towers = new ArrayList<>(c.battle().towers());
                c.battle().combatRng().shuffle(towers);
                for (Tower t : towers.subList(0, Math.min(count, towers.size()))) {
                    c.battle().disableTower(t, seconds);
                    c.battle().emit(Fx.text(t.x(), t.y() - 0.5, p.getString("text", "Zzz"), 0xBBBBBB));
                }
            };
        });
        REGISTRY.put("cast", BattleActions::cast);
        REGISTRY.put("oneOf", p -> {
            List<BattleAction> options = new ArrayList<>();
            for (JsonObject o : p.getArray("options").objects()) options.add(create(o));
            return new BattleAction() {
                @Override
                public void run(Ctx c) {
                    c.battle().combatRng().pick(options).run(c);
                }

                @Override
                public void attach(Battle b) {
                    for (BattleAction a : options) a.attach(b);
                }
            };
        });
    }

    private BattleActions() {
    }

    static BattleAction create(JsonObject o) {
        String name = o.getString("action");
        Function<JsonObject, BattleAction> f = REGISTRY.get(name);
        if (f == null) throw new ContentException("unknown action '" + name + "'");
        return f.apply(o);
    }

    /** Parses a "do" value: one action object or an array of them, run in order. */
    static List<BattleAction> createAll(JsonObject owner) {
        Object v = owner.get("do");
        JsonArray list = v instanceof JsonArray a ? a : new JsonArray().add(owner.getObject("do"));
        List<BattleAction> out = new ArrayList<>();
        for (JsonObject o : list.objects()) out.add(create(o));
        return out;
    }

    private static int act(BattleAction.Ctx c) {
        return c.battle().config().act();
    }

    private static void popup(BattleAction.Ctx c, int n, String unit, int color) {
        if (n != 0) c.battle().emit(Fx.text(c.x(), c.y() - 0.4, (n > 0 ? "+" : "") + n + " " + unit, color));
    }

    // ------------------------------------------------------------------ targets

    @FunctionalInterface
    private interface Targets {
        List<Enemy> pick(BattleAction.Ctx c);
    }

    private static Targets targets(JsonObject p, String def) {
        String to = p.getString("to", def);
        double radius = p.getDouble("radius", 1.5);
        int count = p.getInt("count", 1);
        Predicate<Enemy> filter = Conditions.enemy(p.getString("target", "any"), p.getDouble("threshold", 0.25));
        Targets base = switch (to) {
            case "subject" -> c -> c.enemy() != null && c.enemy().alive ? List.of(c.enemy()) : List.of();
            case "area" -> c -> c.battle().targeting().inRadius(c.x(), c.y(), radius, 2, c.battle().enemies());
            case "all" -> c -> alive(c.battle());
            case "random" -> c -> {
                List<Enemy> list = alive(c.battle());
                list.remove(c.enemy());
                list.removeIf(filter.negate());
                c.battle().combatRng().shuffle(list);
                return list.subList(0, Math.min(count, list.size()));
            };
            case "first" -> c -> {
                List<Enemy> list = alive(c.battle());
                list.removeIf(filter.negate());
                list.sort(java.util.Comparator.comparingDouble(Enemy::remaining).thenComparingInt(e -> e.id));
                return list.subList(0, Math.min(count, list.size()));
            };
            default -> throw new ContentException("unknown 'to' value '" + to + "'");
        };
        return c -> {
            List<Enemy> out = new ArrayList<>(base.pick(c));
            out.removeIf(filter.negate());
            return out;
        };
    }

    private static List<Enemy> alive(Battle b) {
        List<Enemy> out = new ArrayList<>();
        for (Enemy e : b.enemies()) if (e.alive) out.add(e);
        return out;
    }

    // ------------------------------------------------------------------ bigger actions

    private static BattleAction damage(JsonObject p) {
        DamageType type = DamageType.valueOf(p.getString("damageType", "arcane").toUpperCase(Locale.ROOT));
        double amount = p.getDouble("amount", 0), perAct = p.getDouble("perAct", 0);
        double pct = p.getDouble("pct", 0), ownPct = p.getDouble("targetHpPct", 0);
        double radius = p.getDouble("radius", 1.5);
        String to = p.getString("to", "subject");
        Targets targets = targets(p, "subject");
        return c -> {
            Battle b = c.battle();
            double dmg = amount + perAct * (act(c) - 1) + pct * c.amount();
            if (to.equals("area")) b.emit(Fx.at(Fx.Type.EXPLOSION, c.x(), c.y(), radius, type.color));
            for (Enemy e : targets.pick(c)) {
                if (to.equals("random") || to.equals("first")) {
                    b.emit(Fx.line(Fx.Type.CHAIN, c.x(), c.y(), e.x, e.y, type.color));
                }
                Hit h = new Hit(null, e, type, dmg + ownPct * e.maxHp * (e.boss() ? 0.25 : 1));
                h.explosive = to.equals("area");
                b.damage(h);
            }
        };
    }

    /** Casts a power for free. It does not publish PowerCast, so free casts never chain into each other. */
    private static BattleAction cast(JsonObject p) {
        String id = p.getString("power", "random");
        Rarity max = Rarity.valueOf(p.getString("maxRarity", "uncommon").toUpperCase(Locale.ROOT));
        return c -> {
            Battle b = c.battle();
            PowerDef power;
            if (id.equals("random")) {
                List<PowerDef> pool = new ArrayList<>();
                for (PowerDef d : b.content().powers()) if (d.rarity().lootTier().ordinal() <= max.ordinal()) pool.add(d);
                if (pool.isEmpty()) return;
                power = b.combatRng().pick(pool);
            } else {
                if (!b.content().hasPower(id)) return;
                power = b.content().power(id);
            }
            b.emit(new Fx(Fx.Type.POWER, c.x(), c.y(), c.x(), c.y(), power.radius(), power.color(), power.id()));
            b.emit(Fx.text(c.x(), c.y() - 0.8, power.name() + "!", power.color()));
            Powers.cast(b, power, c.x(), c.y());
        };
    }

    /** Blocks the damage of the next leaks (not bosses). */
    private static final class Ward implements BattleAction {
        private final int add, max;
        private int charges;

        Ward(int add, int max) {
            this.add = add;
            this.max = max;
        }

        @Override
        public void attach(Battle b) {
            b.bus().subscribe(BattleEvents.EnemyLeaked.class, e -> {
                if (charges > 0 && e.damage > 0 && !e.enemy.boss()) {
                    charges--;
                    e.damage = 0;
                    b.emit(Fx.text(e.enemy.x, e.enemy.y - 0.5, "BLOCKED", MANA));
                }
            });
        }

        @Override
        public void run(Ctx c) {
            charges = Math.min(max, charges + add);
        }
    }

    /** A temporary damage / attack speed bonus for every tower (with a tag) or only for the triggering tower. */
    private static final class TimedBoost implements BattleAction {
        private record Entry(long until, int stacks) {
        }

        private final double damage, speed, seconds;
        private final int maxStacks;
        private final boolean self;
        private final String tag;
        /** Keyed by tower id, or 0 for every tower. */
        private final Map<Integer, Entry> active = new HashMap<>();
        private SpeedBuff speedBuff;

        TimedBoost(JsonObject p) {
            damage = p.getDouble("damage", 0);
            speed = p.getDouble("speed", 0);
            seconds = p.getDouble("seconds");
            maxStacks = p.getInt("stacks", 1);
            self = p.getBool("self", false);
            tag = p.getString("tag", null);
        }

        private int stacks(Battle b, Tower t) {
            if (tag != null && (t == null || !t.def.hasTag(tag))) return 0;
            if (self && t == null) return 0;
            Entry e = active.get(self ? t.id : 0);
            return e == null || e.until < b.tick() ? 0 : e.stacks;
        }

        @Override
        public void attach(Battle b) {
            if (damage != 0) {
                b.bus().subscribe(Hit.class, h -> h.multiplier *= Math.max(0, 1 + damage * stacks(b, h.source)));
            }
            if (speed != 0) speedBuff = new SpeedBuff(b, t -> speed * stacks(b, t));
        }

        @Override
        public void run(Ctx c) {
            if (self && c.tower() == null) return;
            Battle b = c.battle();
            int key = self ? c.tower().id : 0;
            Entry old = active.get(key);
            int stacks = old == null || old.until < b.tick() ? 1 : Math.min(maxStacks, old.stacks + 1);
            active.put(key, new Entry(b.tick() + Math.round(seconds / Battle.DT), stacks));
            if (speedBuff != null) speedBuff.refresh();
        }
    }
}
