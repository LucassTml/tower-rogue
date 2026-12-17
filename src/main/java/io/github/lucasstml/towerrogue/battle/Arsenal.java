package io.github.lucasstml.towerrogue.battle;

import io.github.lucasstml.towerrogue.battle.Ward.Source;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.EffectDef;
import io.github.lucasstml.towerrogue.content.OnHitDef;
import io.github.lucasstml.towerrogue.content.PowerDef;
import io.github.lucasstml.towerrogue.content.Stat;
import io.github.lucasstml.towerrogue.content.StatusType;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * What the player's blueprints and powers can do against each {@link Ward}. Read once from the battle
 * config, so waves never contain an enemy that nothing in the loadout can hurt.
 */
public final class Arsenal {
    private final List<TowerDef> towers = new ArrayList<>();
    private final List<PowerDef> powers = new ArrayList<>();

    Arsenal(Content content, BattleConfig cfg) {
        for (String id : cfg.blueprints().keySet()) towers.add(content.tower(id));
        for (String id : cfg.powers()) powers.add(content.power(id));
    }

    /** Blueprints that hurt it without any upgrade, in display order. */
    public List<TowerDef> towersFor(Ward w) {
        List<TowerDef> out = new ArrayList<>();
        for (TowerDef t : towers) if (answers(t, w)) out.add(t);
        return out;
    }

    public List<PowerDef> powersFor(Ward w) {
        List<PowerDef> out = new ArrayList<>();
        for (PowerDef p : powers) if (answers(p.effects(), w)) out.add(p);
        return out;
    }

    /** Rough number of answers: a solid tower type counts as 1, a feeble one or a power as about half. */
    double strength(Ward w) {
        double s = 0.5 * powersFor(w).size();
        for (TowerDef t : towersFor(w)) s += Math.max(0.5, Math.min(1.5, baseDps(t) / 9));
        return s;
    }

    static boolean answers(TowerDef t, Ward w) {
        if (t.baseStat(Stat.DAMAGE) <= 0) return false;
        for (Source s : w.only()) {
            boolean ok = switch (s) {
                case EXPLOSION -> t.baseStat(Stat.EXPLOSIVE) > 0.5;
                case FIRE -> s.matches(t.damageType()) || Ward.inflicts(t.onHit(), StatusType.BURN);
                case POISON -> s.matches(t.damageType()) || Ward.inflicts(t.onHit(), StatusType.POISON);
                case FROZEN -> Ward.inflicts(t.onHit(), StatusType.FREEZE);
                default -> s.matches(t.damageType());
            };
            if (ok) return true;
        }
        return false;
    }

    private static double baseDps(TowerDef t) {
        double dps = t.baseStat(Stat.DAMAGE) * (1 + t.baseStat(Stat.BOUNCE) * 0.5) / t.baseStat(Stat.COOLDOWN);
        for (OnHitDef o : t.onHit()) {
            if (o.status() == StatusType.BURN || o.status() == StatusType.POISON) dps += o.magnitude() * 3;
        }
        return dps;
    }

    private static boolean answers(List<EffectDef> effects, Ward w) {
        for (EffectDef e : effects) if (answers(e.type(), e.params(), w)) return true;
        return false;
    }

    private static boolean answers(String type, JsonObject p, Ward w) {
        for (String nested : List.of("effects", "end")) {
            for (JsonObject o : p.optArray(nested).objects()) if (answers(o.getString("type"), o, w)) return true;
        }
        for (Source s : w.only()) {
            boolean ok = switch (type) {
                case "damage", "chain" -> s == Source.EXPLOSION ? p.getBool("explosive", false)
                        : s.name().equalsIgnoreCase(p.getString("damageType", "arcane"));
                case "status" -> s == Source.FIRE && p.getString("status").equals("burn") || s == Source.POISON && p.getString("status").equals("poison");
                case "stun" -> s == Source.FROZEN;
                default -> false;
            };
            if (ok) return true;
        }
        return false;
    }

    /** Names of everything that answers a ward, for tooltips. */
    public List<String> namesFor(Ward w) {
        List<String> out = new ArrayList<>();
        for (TowerDef t : towersFor(w)) out.add(t.name());
        for (PowerDef p : powersFor(w)) out.add(p.name());
        return out;
    }

    /** Weaknesses the towers standing now can exploit, in tower order without repeats. */
    static List<Source> standing(List<Tower> towers) {
        Map<Source, Boolean> seen = new java.util.EnumMap<>(Source.class);
        for (Tower t : towers) {
            if (t.stats().get(Stat.DAMAGE) <= 0) continue;
            if (t.stats().flag(Stat.EXPLOSIVE)) seen.put(Source.EXPLOSION, true);
            for (Source s : Source.values()) if (s.matches(t.def.damageType())) seen.put(s, true);
        }
        return new ArrayList<>(seen.keySet());
    }
}
