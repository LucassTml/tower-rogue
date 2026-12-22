package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.EffectDef;
import io.github.lucasstml.towerrogue.content.Stat;
import io.github.lucasstml.towerrogue.content.StatMod;
import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

/** One-line descriptions of passive effects, for the traits list of a hero. */
final class EffectText {
    private EffectText() {
    }

    /** Effects without a generic wording are left out; the hero's description covers those. */
    static List<String> describe(List<EffectDef> effects) {
        List<String> out = new ArrayList<>();
        for (EffectDef e : effects) {
            String s = describe(e);
            if (s != null) out.add(capital(s));
        }
        return out;
    }

    private static String describe(EffectDef e) {
        JsonObject p = e.params();
        return switch (e.type()) {
            case "towerStat" -> towers(p) + ": " + mods(p);
            case "scaledStat" -> towers(p) + ": " + mods(p) + " per " + Widgets.fmt(p.getDouble("each", 1)) + " " + fact(p.getString("per"))
                    + (p.has("max") ? " (up to " + Widgets.fmt(p.getDouble("max")) + " times)" : "");
            case "aegis" -> "Blocks the first " + (p.getInt("charges") == 1 ? "leak" : p.getInt("charges") + " leaks")
                    + " of every " + (p.getBool("perWave", false) ? "wave" : "battle") + " (except bosses)";
            case "damageVs" -> signed(p.getDouble("pct")) + " damage to " + who(p.getString("condition"));
            case "sellRefund" -> "Selling refunds " + Math.round(p.getDouble("value") * 100) + "% of the mana";
            case "wildDamage" -> "Every hit deals " + Math.round(p.getDouble("min") * 100) + "% to " + Math.round(p.getDouble("max") * 100) + "% damage";
            case "onKillExplode" -> p.has("status") ? who(p.getString("status")) + " explode when they die" : "Enemies explode when they die";
            case "onKillSpread" -> who(p.getString("status")) + " infect their neighbours when they die";
            case "revive" -> "Survives " + p.getInt("charges", 1) + " fatal leak" + (p.getInt("charges", 1) == 1 ? "" : "s") + " per battle";
            case "enemyStart" -> p.has("maxHpPct") ? pctOf(p, "maxHpPct", "enemy HP") : null;
            case "restUpgrade" -> "Campfires upgrade " + (p.getInt("count", 1) == 1 ? "a random blueprint" : p.getInt("count") + " random blueprints");
            case "buff" -> buff(p);
            case "on" -> reaction(p);
            case "startMana" -> amount(p, "starting mana");
            case "killMana" -> amount(p, "mana per kill");
            case "earlyCallBonus" -> amount(p, "mana for calling waves early");
            case "goldMult" -> p.getDouble("pct") <= -1 ? "Battles give no gold" : pct(p, "gold from battles");
            case "luck" -> amount(p, "luck");
            case "rerolls" -> amount(p, "summoning rerolls");
            case "shopDiscount" -> "Shops are " + Math.round(p.getDouble("pct") * 100) + "% cheaper";
            case "restHeal" -> pct(p, "campfire healing");
            case "healAfterCombat" -> "Heals " + p.getInt("amount") + " HP after each battle";
            case "towerCost" -> pct(p, "tower mana cost");
            case "draftChoices" -> amount(p, "tower choices after battles");
            case "relicChoices" -> amount(p, "relic choices");
            case "enemyHp" -> pct(p, "enemy HP");
            case "enemySpeed" -> pct(p, "enemy speed");
            case "burnStacks" -> amount(p, "maximum burn stacks");
            case "poisonStacks" -> amount(p, "maximum poison stacks");
            case "freeTower" -> p.getInt("count") == 1 ? "First tower of each battle is free"
                    : "First " + p.getInt("count") + " towers of each battle are free";
            case "powerCooldown" -> pct(p, "power cooldowns");
            case "powerDamage" -> pct(p, "power strength");
            case "powerSlots" -> amount(p, "power slots");
            case "bossForms" -> pct(p, "chance of bosses transforming");
            default -> null;
        };
    }

    private static String towers(JsonObject p) {
        String tag = p.getString("tag", null);
        return tag == null ? "All towers" : capital(tag) + " towers";
    }

    private static String mods(JsonObject p) {
        List<String> out = new ArrayList<>();
        for (StatMod m : StatMod.parseList(p.getArray("mods"))) {
            boolean share = m.op() == StatMod.Op.ADD && (m.stat() == Stat.CRIT_CHANCE || m.stat() == Stat.CRIT_MULT);
            out.add(m.op() == StatMod.Op.MUL ? signed(m.value() - 1) + " " + m.stat().label
                    : share ? signed(m.value()) + " " + m.stat().label : m.describe());
        }
        return String.join(", ", out);
    }

    /** Enemy groups as the rest of the game words them. */
    private static String who(String condition) {
        return switch (condition) {
            case "burn", "burning" -> "burning enemies";
            case "poison", "poisoned" -> "poisoned enemies";
            case "slow", "chilled" -> "chilled enemies";
            case "freeze", "frozen" -> "frozen enemies";
            case "flying" -> "flying enemies";
            case "elite" -> "elites and bosses";
            case "lowHp" -> "badly hurt enemies";
            default -> condition + " enemies";
        };
    }

    private static String fact(String per) {
        return switch (per) {
            case "missingHp" -> "missing HP";
            case "gold" -> "gold carried";
            default -> per;
        };
    }

    private static String buff(JsonObject p) {
        String what = signed(p.getDouble("pct", 0)) + " " + p.getString("stat").replace('_', ' ');
        if (p.has("per")) {
            double each = p.getDouble("each", 1);
            what += " per " + (each == 1 ? "" : Widgets.fmt(each) + " ") + fact(p.getString("per"));
        }
        if (p.has("cap")) what += " (max " + Math.round(p.getDouble("cap") * 100) + "%)";
        String n = Widgets.fmt(p.getDouble("threshold", 0));
        return switch (p.getString("when", "always")) {
            case "always" -> what;
            case "towersAtMost" -> what + " with " + n + " towers or fewer";
            case "towersAtLeast" -> what + " with " + n + " towers or more";
            case "hpBelow" -> what + " at " + Math.round(p.getDouble("threshold") * 100) + "% HP or less";
            case "noLeaks" -> what + " while nothing has leaked";
            default -> null;
        };
    }

    private static String reaction(JsonObject p) {
        // "do" is one action object or an array of them (BattleActions.createAll)
        List<JsonObject> actions = new ArrayList<>();
        if (p.get("do") instanceof io.github.lucasstml.towerrogue.json.JsonArray arr) {
            for (int i = 0; i < arr.size(); i++) if (arr.get(i) instanceof JsonObject o) actions.add(o);
        } else actions.add(p.getObject("do"));
        if (actions.isEmpty()) return null;
        JsonObject d = actions.get(0);
        int every = p.getInt("every", 1);
        String what = null;
        for (JsonObject a : actions) {
            String one = action(a);
            if (one != null) what = what == null ? one : what + " and " + one;
        }
        if ("status".equals(d.getString("action")) && "spawn".equals(p.getString("trigger")) && every == 1) {
            return "Enemies arrive with " + d.getString("status") + " on them";
        }
        String when = switch (p.getString("trigger")) {
            case "kill" -> every == 1 ? "Every kill" : "Every " + every + "th kill";
            case "waveStart" -> "Every wave";
            case "time" -> "Every " + Widgets.fmt(p.getDouble("seconds")) + " seconds a glitch";
            default -> null;
        };
        return what == null || when == null ? null : when + " " + what;
    }

    private static String action(JsonObject d) {
        int n = d.getInt("amount", 1);
        return switch (d.getString("action")) {
            case "heal" -> "heals " + n + " HP";
            case "hurt" -> "costs " + n + " HP";
            case "ward" -> "blocks a future leak (holds " + d.getInt("max", 1) + ")";
            case "jam" -> d.getInt("count", 1) == 1 ? "stops a random tower for " + Widgets.fmt(d.getDouble("seconds")) + "s"
                    : "stops " + d.getInt("count", 1) + " towers for " + Widgets.fmt(d.getDouble("seconds")) + "s";
            case "status" -> ("freeze".equals(d.getString("status", "")) ? "freezes " : "puts " + d.getString("status", "") + " on ")
                    + ("all".equals(d.getString("to", "")) ? "every enemy" : "enemies") + (d.has("duration") ? " for " + Widgets.fmt(d.getDouble("duration")) + "s" : "");
            default -> null;
        };
    }

    private static String signed(double v) {
        return (v >= 0 ? "+" : "") + Math.round(v * 100) + "%";
    }

    private static String capital(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static String amount(JsonObject p, String what) {
        double v = p.getDouble("amount");
        return (v >= 0 ? "+" : "") + Widgets.fmt(v) + " " + what;
    }

    private static String pct(JsonObject p, String what) {
        return pctOf(p, "pct", what);
    }

    private static String pctOf(JsonObject p, String key, String what) {
        return signed(p.getDouble(key)) + " " + what;
    }
}
