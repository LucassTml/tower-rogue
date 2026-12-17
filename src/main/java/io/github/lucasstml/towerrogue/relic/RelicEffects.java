package io.github.lucasstml.towerrogue.relic;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.BattleEvents;
import io.github.lucasstml.towerrogue.battle.BattleHook;
import io.github.lucasstml.towerrogue.battle.Enemy;
import io.github.lucasstml.towerrogue.battle.Fx;
import io.github.lucasstml.towerrogue.battle.Hit;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.ContentException;
import io.github.lucasstml.towerrogue.content.DamageType;
import io.github.lucasstml.towerrogue.content.EffectDef;
import io.github.lucasstml.towerrogue.content.CharacterDef;
import io.github.lucasstml.towerrogue.content.OmenDef;
import io.github.lucasstml.towerrogue.content.RelicDef;
import io.github.lucasstml.towerrogue.content.RelicSetDef;
import io.github.lucasstml.towerrogue.content.StatMod;
import io.github.lucasstml.towerrogue.content.StatusType;
import io.github.lucasstml.towerrogue.json.JsonArray;
import io.github.lucasstml.towerrogue.json.JsonObject;
import io.github.lucasstml.towerrogue.rules.Modifiers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Registry that turns relic {@link EffectDef}s from {@code relics.json} into code.
 * Simple numeric effects are one-line lambdas; reactive effects return {@link BattleHook}s.
 */
public final class RelicEffects {
    private static final Map<String, Function<JsonObject, RelicEffect>> REGISTRY = new HashMap<>();

    /** Run facts that "scaledStat" can count; filled in by RunController. */
    private static final Set<String> FACTS = Set.of("gold", "relics", "powers", "blueprints", "sets", "maxHp", "missingHp", "act");

    static {
        // ---- static rule modifiers ----
        REGISTRY.put("towerStat", p -> {
            String tag = p.getString("tag", null);
            List<StatMod> mods = StatMod.parseList(p.getArray("mods"));
            return contributes(m -> mods.forEach(mod -> m.towerMods.add(new Modifiers.ScopedMod(tag, mod))));
        });
        REGISTRY.put("startMana", p -> contributes(m -> m.startMana += p.getInt("amount")));
        REGISTRY.put("killMana", p -> contributes(m -> m.killMana += p.getInt("amount")));
        REGISTRY.put("earlyCallBonus", p -> contributes(m -> m.earlyCallBonus += p.getInt("amount")));
        REGISTRY.put("goldMult", p -> contributes(m -> m.goldPct += p.getDouble("pct")));
        REGISTRY.put("shopDiscount", p -> contributes(m -> m.shopPricePct -= p.getDouble("pct")));
        REGISTRY.put("restHeal", p -> contributes(m -> m.restHealPct += p.getDouble("pct")));
        REGISTRY.put("healAfterCombat", p -> contributes(m -> m.healAfterCombat += p.getInt("amount")));
        REGISTRY.put("towerCost", p -> contributes(m -> m.towerCostPct += p.getDouble("pct")));
        REGISTRY.put("sellRefund", p -> contributes(m -> m.sellRefund = Math.max(m.sellRefund, p.getDouble("value"))));
        REGISTRY.put("draftChoices", p -> contributes(m -> m.draftChoices += p.getInt("amount")));
        REGISTRY.put("rareChance", p -> contributes(m -> m.rareChance += p.getDouble("amount")));
        REGISTRY.put("enemyHp", p -> contributes(m -> m.enemyHpPct += p.getDouble("pct")));
        REGISTRY.put("enemySpeed", p -> contributes(m -> m.enemySpeedPct += p.getDouble("pct")));
        REGISTRY.put("leakReduce", p -> contributes(m -> m.leakDamage -= p.getInt("amount")));
        REGISTRY.put("burnStacks", p -> contributes(m -> m.burnStacks += p.getInt("amount")));
        REGISTRY.put("poisonStacks", p -> contributes(m -> m.poisonStacks += p.getInt("amount")));
        REGISTRY.put("freeTower", p -> contributes(m -> m.freeTowers += p.getInt("count")));
        REGISTRY.put("luck", p -> contributes(m -> m.luck += p.getDouble("amount")));
        REGISTRY.put("powerCooldown", p -> contributes(m -> m.powerCooldownPct += p.getDouble("pct")));
        REGISTRY.put("powerDamage", p -> contributes(m -> m.powerPct += p.getDouble("pct")));
        REGISTRY.put("powerSlots", p -> contributes(m -> m.powerSlots += p.getInt("amount")));
        REGISTRY.put("relicChoices", p -> contributes(m -> m.relicChoices += p.getInt("amount")));
        REGISTRY.put("bossForms", p -> contributes(m -> m.bossFormChance += p.getDouble("pct")));
        REGISTRY.put("bossHp", p -> contributes(m -> m.bossHpPct += p.getDouble("pct")));
        REGISTRY.put("eliteAffixes", p -> contributes(m -> m.eliteExtraAffixes += p.getInt("amount")));
        REGISTRY.put("rerolls", p -> contributes(m -> m.rerolls += p.getInt("amount")));
        REGISTRY.put("restUpgrade", p -> contributes(m -> m.restUpgrades += p.getInt("count", 1)));
        REGISTRY.put("eventLuck", p -> contributes(m -> m.eventLuck += p.getDouble("amount")));
        REGISTRY.put("scaledStat", p -> {
            String tag = p.getString("tag", null), per = p.getString("per");
            if (!FACTS.contains(per)) throw new ContentException("scaledStat cannot scale per '" + per + "'");
            double each = p.getDouble("each", 1), max = p.getDouble("max", Double.MAX_VALUE);
            List<StatMod> mods = StatMod.parseList(p.getArray("mods"));
            return contributes(m -> {
                double n = Math.min(max, Math.floor(m.facts.getOrDefault(per, 0.0) / each));
                if (n <= 0) return;
                for (StatMod mod : mods) {
                    m.towerMods.add(new Modifiers.ScopedMod(tag, new StatMod(mod.stat(), mod.op(), mod.value() * n)));
                }
            });
        });
        REGISTRY.put("pickup", p -> new RelicEffect() {
            @Override
            public JsonArray pickupOutcomes() {
                return p.getArray("outcomes");
            }
        });
        REGISTRY.put("maxHp", p -> new RelicEffect() {
            @Override
            public int maxHpOnPickup() {
                return p.getInt("amount");
            }
        });

        // ---- reactive battle hooks ----
        REGISTRY.put("waveMana", p -> hook(() -> b -> b.bus().subscribe(BattleEvents.WaveStarted.class, e -> {
            b.addMana(p.getInt("amount"));
        })));
        REGISTRY.put("interest", p -> hook(() -> b -> b.bus().subscribe(BattleEvents.WaveCleared.class, e -> {
            int gain = (int) Math.min(p.getInt("cap"), Math.floor(b.mana() * p.getDouble("pct")));
            if (gain > 0) {
                b.addMana(gain);
                b.emit(Fx.text(b.map().baseX() + 0.5, b.map().baseY() + 0.3, "Interest +" + gain, 0xF2C14E));
            }
        })));
        REGISTRY.put("aegis", p -> hook(() -> b -> {
            int[] charges = {p.getInt("charges")};
            if (p.getBool("perWave", false)) {
                b.bus().subscribe(BattleEvents.WaveStarted.class, e -> charges[0] = p.getInt("charges"));
            }
            b.bus().subscribe(BattleEvents.EnemyLeaked.class, e -> {
                if (charges[0] > 0 && !e.enemy.boss() && e.damage > 0) {
                    charges[0]--;
                    e.damage = 0;
                    b.emit(Fx.text(e.enemy.x, e.enemy.y - 0.5, "BLOCKED", 0x5AB0FF));
                }
            });
        }));
        REGISTRY.put("onKillExplode", p -> {
            StatusType status = p.has("status") ? status(p.getString("status")) : null;
            DamageType type = DamageType.valueOf(p.getString("damageType", "fire").toUpperCase(Locale.ROOT));
            double flat = p.getDouble("damage"), pct = p.getDouble("hpPct", 0), radius = p.getDouble("radius");
            return hook(() -> b -> b.bus().subscribe(BattleEvents.EnemyKilled.class, e -> {
                Enemy v = e.enemy();
                if (status != null && !v.status.has(status)) return;
                double dmg = flat + pct * v.maxHp;
                b.emit(Fx.at(Fx.Type.EXPLOSION, v.x, v.y, radius, type.color));
                for (Enemy o : b.targeting().inRadius(v.x, v.y, radius, 2, b.enemies())) {
                    if (o != v) b.damage(Hit.explosion(null, o, type, dmg));
                }
            }));
        });
        REGISTRY.put("onKillSpread", p -> {
            StatusType status = status(p.getString("status"));
            double mag = p.getDouble("magnitude"), dur = p.getDouble("duration"), radius = p.getDouble("radius");
            int stacks = p.getInt("stacks", 1);
            return hook(() -> b -> b.bus().subscribe(BattleEvents.EnemyKilled.class, e -> {
                Enemy v = e.enemy();
                if (!v.status.has(status)) return;
                for (Enemy o : b.targeting().inRadius(v.x, v.y, radius, 2, b.enemies())) {
                    if (o == v) continue;
                    for (int i = 0; i < stacks; i++) b.applyStatus(o, status, mag, dur, null);
                }
                b.emit(Fx.at(Fx.Type.PULSE, v.x, v.y, radius, status.color));
            }));
        });
        REGISTRY.put("damageVs", p -> {
            Predicate<Hit> cond = hitCondition(p);
            double bonus = p.getDouble("pct");
            return hook(() -> b -> b.bus().subscribe(Hit.class, h -> {
                if (cond.test(h)) h.multiplier *= Math.max(0, 1 + bonus);
            }));
        });
        REGISTRY.put("critApply", p -> {
            StatusType status = status(p.getString("status"));
            double mag = p.getDouble("magnitude"), dur = p.getDouble("duration");
            return hook(() -> b -> b.bus().subscribe(Hit.class, h -> {
                if (h.crit && !h.dot) b.applyStatus(h.target, status, mag, dur, h.source);
            }));
        });
        REGISTRY.put("on", p -> {
            new Reaction(p); // fail at startup rather than mid-battle
            return hook(() -> new Reaction(p));
        });
        REGISTRY.put("buff", p -> {
            new Buff(p);
            return hook(() -> b -> new Buff(p).attach(b, () -> true));
        });
        REGISTRY.put("waveRandom", p -> {
            for (JsonObject o : p.getArray("options").objects()) {
                if (o.has("do")) BattleActions.createAll(o);
                else new Buff(o);
            }
            return hook(() -> b -> waveRandom(p, b));
        });
        REGISTRY.put("nthHit", p -> {
            int every = p.getInt("every");
            double bonus = p.getDouble("pct");
            Predicate<Hit> cond = hitCondition(p);
            return hook(() -> b -> {
                int[] n = {0};
                b.bus().subscribe(Hit.class, h -> {
                    if (h.source == null || h.dot || !cond.test(h) || ++n[0] % every != 0) return;
                    h.multiplier *= 1 + bonus;
                    h.crit = true;
                });
            });
        });
        REGISTRY.put("luckyHit", p -> {
            double chance = p.getDouble("chance"), mult = p.getDouble("mult");
            return hook(() -> b -> b.bus().subscribe(Hit.class, h -> {
                if (h.source == null || h.dot || !b.combatRng().chance(chance)) return;
                h.multiplier *= mult;
                b.emit(Fx.text(h.target.x, h.target.y - 0.7, "LUCKY x" + (int) mult, 0xF2C14E));
            }));
        });
        REGISTRY.put("wildDamage", p -> {
            double min = p.getDouble("min"), max = p.getDouble("max");
            return hook(() -> b -> b.bus().subscribe(Hit.class, h -> {
                if (h.source != null && !h.dot) h.multiplier *= b.combatRng().range(min, max);
            }));
        });
        REGISTRY.put("enemyStart", p -> {
            Predicate<Enemy> cond = Conditions.enemy(p.getString("target", "any"), 0);
            double hp = p.getDouble("hpPct", 0), maxHp = p.getDouble("maxHpPct", 0), speed = p.getDouble("speedPct", 0);
            double armor = p.getDouble("armor", 0), shield = p.getDouble("shieldPct", 0);
            return hook(() -> b -> b.bus().subscribe(BattleEvents.EnemySpawned.class, e -> {
                Enemy v = e.enemy();
                if (!cond.test(v)) return;
                v.maxHp *= 1 + maxHp;
                v.hp *= (1 + maxHp) * (1 + hp);
                v.baseSpeed *= 1 + speed;
                v.armor = Math.max(0, v.armor + armor);
                if (shield > 0) {
                    v.maxShield += v.maxHp * shield;
                    v.shield += v.maxHp * shield;
                }
            }));
        });
        REGISTRY.put("leakMult", p -> hook(() -> b -> b.bus().subscribe(BattleEvents.EnemyLeaked.class, e -> {
            if (!e.fatal) e.damage = (int) Math.ceil(e.damage * p.getDouble("mult"));
        })));
        REGISTRY.put("leakCap", p -> hook(() -> b -> b.bus().subscribe(BattleEvents.LeakResolved.class, e -> {
            if (!e.leak().fatal) e.leak().damage = Math.min(e.leak().damage, p.getInt("max"));
        })));
        REGISTRY.put("revive", p -> hook(() -> b -> {
            int[] charges = {p.getInt("charges", 1)};
            boolean[] armed = {false};
            // Subscribes last so damage caps and shields get their say before a charge is spent.
            b.bus().subscribe(BattleEvents.WaveStarted.class, w -> {
                if (armed[0]) return;
                armed[0] = true;
                b.bus().subscribe(BattleEvents.LeakResolved.class, e -> {
                    if (charges[0] <= 0 || e.leak().survived() || !e.leak().fatal && e.leak().damage < b.hp()) return;
                    charges[0]--;
                    b.healBase(p.getInt("hp", 1) - 1);
                    e.leak().survive(b.hp() - Math.min(b.hp(), p.getInt("hp", 1)));
                    for (Enemy o : b.enemies()) o.setDist(o.dist() - (o.boss() ? 0.25 : 1) * p.getDouble("push", 0));
                    b.emit(Fx.text(b.map().baseX() + 0.5, b.map().baseY() - 0.6, p.getString("text", "NOT TODAY"), 0xFFFFFF));
                });
            });
        }));
    }

    private RelicEffects() {
    }

    public static List<RelicEffect> create(RelicDef relic) {
        return create(relic.id(), relic.effects());
    }

    /** Heroes, masteries, omens and relic sets share the relic effect vocabulary. */
    public static List<RelicEffect> create(String owner, List<EffectDef> defs) {
        List<RelicEffect> out = new ArrayList<>();
        for (EffectDef e : defs) {
            Function<JsonObject, RelicEffect> ctor = REGISTRY.get(e.type());
            if (ctor == null) throw new ContentException("'" + owner + "': unknown effect '" + e.type() + "'");
            out.add(ctor.apply(e.params()));
        }
        return out;
    }

    /** Fails fast at startup if any relic uses an unknown effect or bad parameters. */
    public static void validate(Content content) {
        for (RelicDef r : content.relics()) create(r);
        for (RelicSetDef s : content.sets()) create(s.id(), s.effects());
        for (OmenDef o : content.omens()) create(o.id(), o.effects());
        for (CharacterDef c : content.characters()) {
            create(c.id(), c.effects());
            for (CharacterDef.Mastery m : c.mastery()) create(c.id() + " mastery", m.effects());
        }
    }

    public static void contributeAll(Content content, List<String> relicIds, Modifiers m) {
        for (String id : relicIds) for (RelicEffect e : create(content.relic(id))) e.contribute(m);
    }

    public static void contribute(String owner, List<EffectDef> effects, Modifiers m) {
        for (RelicEffect e : create(owner, effects)) e.contribute(m);
    }

    public static List<BattleHook> hooksFor(String owner, List<EffectDef> effects) {
        List<BattleHook> hooks = new ArrayList<>();
        for (RelicEffect e : create(owner, effects)) {
            BattleHook h = e.newHook();
            if (h != null) hooks.add(h);
        }
        return hooks;
    }

    public static int maxHpOnPickup(String owner, List<EffectDef> effects) {
        int total = 0;
        for (RelicEffect e : create(owner, effects)) total += e.maxHpOnPickup();
        return total;
    }

    public static List<BattleHook> hooksFor(Content content, List<String> relicIds) {
        List<BattleHook> hooks = new ArrayList<>();
        for (String id : relicIds) {
            for (RelicEffect e : create(content.relic(id))) {
                BattleHook h = e.newHook();
                if (h != null) hooks.add(h);
            }
        }
        return hooks;
    }

    public static int maxHpOnPickup(Content content, String relicId) {
        int total = 0;
        for (RelicEffect e : create(content.relic(relicId))) total += e.maxHpOnPickup();
        return total;
    }

    /** One-time outcomes of obtaining the relic, in the language of events.json. */
    public static List<JsonArray> pickupOutcomes(Content content, String relicId) {
        List<JsonArray> out = new ArrayList<>();
        for (RelicEffect e : create(content.relic(relicId))) if (e.pickupOutcomes() != null) out.add(e.pickupOutcomes());
        return out;
    }

    // ------------------------------------------------------------------ helpers

    /** Picks one option at the start of every wave; buffs last until the next wave starts. */
    private static void waveRandom(JsonObject p, Battle b) {
        List<JsonObject> options = p.getArray("options").objects();
        int[] current = {-1};
        List<List<BattleAction>> actions = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            int index = i;
            JsonObject o = options.get(i);
            List<BattleAction> list = o.has("do") ? BattleActions.createAll(o) : List.of();
            for (BattleAction a : list) a.attach(b);
            actions.add(list);
            if (!o.has("do")) new Buff(o).attach(b, () -> current[0] == index);
        }
        b.bus().subscribe(BattleEvents.WaveStarted.class, e -> {
            current[0] = b.combatRng().nextInt(options.size());
            double x = b.map().baseX() + 0.5, y = b.map().baseY() + 0.5;
            b.emit(Fx.text(x, y - 0.8, options.get(current[0]).getString("text", "?"), 0xC56CF0));
            for (BattleAction a : actions.get(current[0])) a.run(new BattleAction.Ctx(b, null, null, x, y, 0));
        });
    }

    private static RelicEffect contributes(java.util.function.Consumer<Modifiers> c) {
        return new RelicEffect() {
            @Override
            public void contribute(Modifiers m) {
                c.accept(m);
            }
        };
    }

    private static RelicEffect hook(java.util.function.Supplier<BattleHook> factory) {
        return new RelicEffect() {
            @Override
            public BattleHook newHook() {
                return factory.get();
            }
        };
    }

    private static StatusType status(String s) {
        return StatusType.valueOf(s.toUpperCase(Locale.ROOT));
    }

    /** Filters shared by hit-based effects: condition, tag of the source tower, damage type. */
    private static Predicate<Hit> hitCondition(JsonObject p) {
        String name = p.getString("condition", "any");
        Predicate<Hit> base = switch (name) {
            case "dot" -> h -> h.dot;
            case "crit" -> h -> h.crit && !h.dot;
            case "power" -> h -> h.source == null && !h.dot;
            default -> {
                Predicate<Enemy> e = Conditions.enemy(name, p.getDouble("threshold", 0.25));
                yield h -> e.test(h.target);
            }
        };
        String tag = p.getString("tag", null), type = p.getString("damageType", null);
        DamageType only = type == null ? null : DamageType.valueOf(type.toUpperCase(Locale.ROOT));
        return h -> base.test(h) && (tag == null || h.source != null && h.source.def.hasTag(tag)) && (only == null || h.type == only);
    }
}
