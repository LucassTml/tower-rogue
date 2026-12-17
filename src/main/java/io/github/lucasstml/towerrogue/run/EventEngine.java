package io.github.lucasstml.towerrogue.run;

import io.github.lucasstml.towerrogue.content.ContentException;
import io.github.lucasstml.towerrogue.content.EncounterKind;
import io.github.lucasstml.towerrogue.content.OmenDef;
import io.github.lucasstml.towerrogue.content.Rarity;
import io.github.lucasstml.towerrogue.json.JsonArray;
import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Interpreter for event outcomes declared in {@code events.json}. Outcomes form a tiny
 * declarative language (gold, hp, relic, gamble with nested branches...), so writers can
 * add events without touching Java. Every outcome appends a human-readable line to the log.
 */
final class EventEngine {
    private static final double[] RANDOM_RARITY = {55, 30, 12, 2.5, 0.5};

    private EventEngine() {
    }

    static void resolve(RunController ctl, JsonArray outcomes, List<String> log) {
        resolve(ctl, outcomes, log, null);
    }

    /** Like {@link #resolve(RunController, JsonArray, List)}, and notes every gamble on the way for the screen. */
    static void resolve(RunController ctl, JsonArray outcomes, List<String> log, List<GambleRoll> rolls) {
        for (JsonObject o : outcomes.objects()) {
            if (rolls == null || !o.getString("type").equals("gamble")) {
                apply(ctl, o, log, null);
                continue;
            }
            List<GambleRoll.Stake> stakes = odds(ctl, o);
            RunState before = glance(ctl.state());
            List<Boolean> wins = new ArrayList<>();
            apply(ctl, o, log, wins);
            rolls.add(new GambleRoll(stakes, landed(o, wins, 0), before));
        }
    }

    /** Everything a gamble can lead to, with its real chance: luck included, gambles inside gambles flattened. */
    static List<GambleRoll.Stake> odds(RunController ctl, JsonObject gamble) {
        List<GambleRoll.Stake> out = new ArrayList<>();
        odds(ctl, gamble, 1, out);
        return out;
    }

    private static void odds(RunController ctl, JsonObject gamble, double share, List<GambleRoll.Stake> out) {
        double win = Math.max(0, Math.min(1, chance(ctl, gamble)));
        for (boolean won : new boolean[]{true, false}) {
            JsonArray branch = gamble.optArray(won ? "win" : "lose");
            JsonObject inner = inner(branch);
            double part = share * (won ? win : 1 - win);
            if (inner != null) odds(ctl, inner, part, out);
            else out.add(new GambleRoll.Stake(part, good(branch, won), branch));
        }
    }

    private static JsonObject inner(JsonArray branch) {
        for (JsonObject o : branch.objects()) if (o.getString("type").equals("gamble")) return o;
        return null;
    }

    private static int stakes(JsonArray branch) {
        JsonObject inner = inner(branch);
        return inner == null ? 1 : stakes(inner.optArray("win")) + stakes(inner.optArray("lose"));
    }

    /** Index of the stake that a series of wins and losses leads to, in the order of {@link #odds}. */
    private static int landed(JsonObject gamble, List<Boolean> wins, int depth) {
        boolean won = wins.get(depth);
        JsonObject inner = inner(gamble.optArray(won ? "win" : "lose"));
        return (won ? 0 : stakes(gamble.optArray("win"))) + (inner == null ? 0 : landed(inner, wins, depth + 1));
    }

    /** Good or bad news: the first outcome that clearly is one of them; a branch of mere words counts as it was declared. */
    private static boolean good(JsonArray branch, boolean won) {
        for (JsonObject o : branch.objects()) {
            switch (o.getString("type")) {
                case "gold", "hp", "maxHp" -> {
                    return o.getInt("amount") > 0;
                }
                case "goldPct" -> {
                    return o.getDouble("pct") > 0;
                }
                case "relic", "power", "blueprint", "upgradeAll", "upgradeRandom", "heal", "bless", "liftOmen", "transform" -> {
                    return true;
                }
                case "curse", "battle", "loseRelic", "losePower" -> {
                    return false;
                }
                default -> { }
            }
        }
        return won;
    }

    private static double chance(RunController ctl, JsonObject gamble) {
        return gamble.getDouble("chance") + ctl.modifiers().eventLuck;
    }

    /** Copy of what the top bar shows. */
    private static RunState glance(RunState r) {
        RunState c = new RunState(r.seed);
        c.character = r.character;
        c.ascension = r.ascension;
        c.act = r.act;
        c.hp = r.hp;
        c.maxHp = r.maxHp;
        c.gold = r.gold;
        c.omen = r.omen;
        c.biomes.addAll(r.biomes);
        c.relics.addAll(r.relics);
        c.powers.addAll(r.powers);
        return c;
    }

    /** @param wins collects how each gamble went, outermost first; null when nobody asks */
    private static void apply(RunController ctl, JsonObject o, List<String> log, List<Boolean> wins) {
        RunState run = ctl.state();
        String type = o.getString("type");
        switch (type) {
            case "gold" -> {
                int amt = o.getInt("amount");
                ctl.changeGold(amt);
                log.add(amt >= 0 ? "Gained " + amt + " gold." : "Lost " + (-amt) + " gold.");
            }
            case "hp" -> {
                int amt = o.getInt("amount");
                ctl.changeHp(amt);
                log.add(amt >= 0 ? "Healed " + amt + " HP." : "Lost " + (-amt) + " HP.");
            }
            case "heal" -> log.add("Healed " + ctl.heal(o.getDouble("pct")) + " HP.");
            case "maxHp" -> {
                int amt = o.getInt("amount");
                ctl.changeMaxHp(amt);
                log.add((amt >= 0 ? "+" : "") + amt + " max HP.");
            }
            case "relic" -> {
                String id = ctl.gainRandomRelic(rarity(run, o.getString("rarity", "random")));
                if (id != null) {
                    log.add("Obtained relic: " + ctl.content().relic(id).name() + ".");
                } else {
                    ctl.changeGold(50);
                    log.add("No relics left to find. Gained 50 gold instead.");
                }
            }
            case "power" -> {
                String id = ctl.gainRandomPower(rarity(run, o.getString("rarity", "random")));
                if (id != null) log.add("Learned power: " + ctl.content().power(id).name() + ".");
                else log.add("There is nothing left to learn here.");
            }
            case "blueprint" -> {
                String id = ctl.gainRandomBlueprint(rarity(run, o.getString("rarity", "random")));
                if (id != null) {
                    log.add("New blueprint: " + ctl.content().tower(id).name() + ".");
                } else {
                    Blueprint b = ctl.upgradeRandomBlueprint();
                    log.add(b != null ? "You already know every design. Upgraded " + name(ctl, b) + "."
                            : "Nothing new to learn.");
                }
            }
            case "upgradeAll" -> {
                int n = 0;
                for (Blueprint b : run.upgradeableBlueprints()) {
                    b.tier++;
                    n++;
                }
                log.add(n > 0 ? "Upgraded " + n + " blueprints." : "All blueprints are already fully upgraded.");
            }
            case "goldPct" -> {
                int amt = (int) Math.round(run.gold * o.getDouble("pct"));
                if (o.has("cap")) amt = Math.min(amt, o.getInt("cap"));
                ctl.changeGold(amt);
                log.add(amt >= 0 ? "Gained " + amt + " gold." : "Lost " + (-amt) + " gold.");
            }
            case "loseRelic" -> {
                String id = ctl.loseRandomRelic();
                log.add(id != null ? "Lost relic: " + ctl.content().relic(id).name() + "." : "You have no relic to lose.");
            }
            case "losePower" -> {
                String id = ctl.loseRandomPower();
                log.add(id != null ? "Forgot power: " + ctl.content().power(id).name() + "." : "You have no power to forget.");
            }
            case "transform" -> {
                String[] swap = ctl.transformRandomBlueprint();
                log.add(swap == null ? "Nothing happens." : ctl.content().tower(swap[0]).name() + " became "
                        + ctl.content().tower(swap[1]).name() + ".");
            }
            case "curse", "bless" -> {
                OmenDef omen = ctl.changeOmen(type.equals("curse"));
                log.add(omen == null ? "The sky shrugs." : omen.name() + " hangs over this act: " + omen.description());
            }
            case "liftOmen" -> {
                ctl.changeOmen(null);
                log.add("The sky clears. No omen hangs over this act any more.");
            }
            case "upgradeRandom" -> {
                int count = o.getInt("count", 1);
                for (int i = 0; i < count; i++) {
                    Blueprint b = ctl.upgradeRandomBlueprint();
                    log.add(b != null ? "Upgraded " + name(ctl, b) + "." : "All blueprints are already fully upgraded.");
                    if (b == null) break;
                }
            }
            case "gamble" -> {
                boolean win = run.eventRng.chance(chance(ctl, o));
                if (wins != null) wins.add(win);
                log.add(win ? "Fortune smiles on you." : "Luck is not on your side.");
                for (JsonObject next : (win ? o.optArray("win") : o.optArray("lose")).objects()) apply(ctl, next, log, wins);
            }
            case "battle" -> {
                run.battleKind = EncounterKind.valueOf(o.getString("kind", "normal").toUpperCase(Locale.ROOT));
                run.eventBattlePending = true;
                log.add(run.battleKind == EncounterKind.ELITE ? "Elite enemies attack!" : "Enemies attack!");
            }
            case "text" -> log.add(o.getString("text"));
            case "key" -> { // a key half of the Margin door (see Paths)
                ctl.gainKey(o.getString("half", Paths.DOOR_HALF));
                log.add("You found half of a key.");
            }
            default -> throw new ContentException("unknown event outcome '" + type + "'");
        }
    }

    private static String name(RunController ctl, Blueprint b) {
        return ctl.content().tower(b.towerId).name() + Blueprint.tierName(b.tier);
    }

    private static Rarity rarity(RunState run, String s) {
        if (s.equals("random")) return Loot.rollRarity(run.eventRng, RANDOM_RARITY);
        return Rarity.valueOf(s.toUpperCase(Locale.ROOT));
    }
}
