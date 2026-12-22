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
    /** Gold on the table, set by a {@code stake} outcome and paid back by {@code payout}. */
    private static int wager;

    private EventEngine() {
    }

    static void resolve(RunController ctl, JsonArray outcomes, List<String> log) {
        resolve(ctl, outcomes, log, null);
    }

    /** Like {@link #resolve(RunController, JsonArray, List)}, and notes every gamble on the way for the screen. */
    static void resolve(RunController ctl, JsonArray outcomes, List<String> log, List<GambleRoll> rolls) {
        if (rolls != null) wager = 0;
        for (JsonObject o : outcomes.objects()) {
            if (rolls != null && Tables.is(o.getString("type"))) {
                RunState before = glance(ctl.state());
                int[] faces = table(ctl, o, log);
                rolls.add(new GambleRoll(tableOdds(o), Tables.branch(o, faces), before, wager, o, faces));
                continue;
            }
            if (rolls == null || !o.getString("type").equals("gamble")) {
                apply(ctl, o, log, null);
                continue;
            }
            List<GambleRoll.Stake> stakes = odds(ctl, o);
            RunState before = glance(ctl.state());
            List<Boolean> wins = new ArrayList<>();
            apply(ctl, o, log, wins);
            rolls.add(new GambleRoll(stakes, landed(o, wins, 0), before, wager, null, null));
        }
    }

    /** The branches of a table game with their true chances. */
    static List<GambleRoll.Stake> tableOdds(JsonObject o) {
        List<GambleRoll.Stake> out = new ArrayList<>();
        List<String> names = Tables.branches(o);
        double[] p = Tables.chances(o);
        for (int i = 0; i < names.size(); i++) out.add(new GambleRoll.Stake(p[i], good(o.optArray(names.get(i)), i == 0), o.optArray(names.get(i))));
        return out;
    }

    private static int[] table(RunController ctl, JsonObject o, List<String> log) {
        int[] faces = Tables.throwFaces(o, ctl.state().eventRng);
        log.add(Tables.describe(o, faces));
        JsonArray branch = o.optArray(Tables.branches(o).get(Tables.branch(o, faces)));
        for (JsonObject next : branch.objects()) apply(ctl, next, log, null);
        if (wager > 0 && !pays(branch)) log.add("The house keeps your " + wager + " gold.");
        return faces;
    }

    private static boolean pays(JsonArray branch) {
        for (JsonObject o : branch.objects()) if (o.getString("type").equals("payout")) return true;
        return false;
    }

    // ================================================================== blackjack

    /** A move of the event's blackjack hand: H, S, D, or "settle" once the hand is over (pays it out and ends the game). */
    static void play(RunController ctl, String move, List<String> log) {
        RunState run = ctl.state();
        if (!Blackjack.is(run.eventGame) || move.isEmpty()) return;
        Blackjack bj = Blackjack.parse(run.eventGame);
        if (move.equals("settle")) {
            if (bj.over()) settle(ctl, bj, log);
            return;
        }
        char m = Character.toUpperCase(move.charAt(0));
        if (m == 'D' && (bj.stake == 0 || run.gold < bj.stake)) m = 'H'; // cannot cover the double: a plain hit
        if (m == 'D' && bj.canDouble()) {
            ctl.changeGold(-bj.stake);
            log.add("You double your bet to " + bj.stake * 2 + " gold.");
        }
        if (bj.move(m)) run.eventGame = bj.save();
    }

    private static void settle(RunController ctl, Blackjack bj, List<String> log) {
        RunState run = ctl.state();
        JsonObject def = null;
        for (JsonObject o : ctl.currentEvent().choices().get(bj.choice).outcomes().objects()) if (o.getString("type").equals("blackjack")) def = o;
        run.eventGame = null;
        if (def == null) return;
        wager = bj.atRisk();
        Blackjack.Result r = bj.result();
        log.add("Your hand: " + Blackjack.total(bj.player()) + ". The dealer's: " + Blackjack.total(bj.dealer()) + ".");
        log.add(switch (r) {
            case NATURAL -> "Blackjack!";
            case WIN -> Blackjack.total(bj.dealer()) > 21 ? "The dealer busts. You win the hand." : "You win the hand.";
            case PUSH -> "A push. Your bet comes back.";
            case LOSE -> Blackjack.total(bj.player()) > 21 ? "Bust." : "The dealer wins.";
        });
        String key = r == Blackjack.Result.NATURAL && !def.has("natural") ? "win" : r.name().toLowerCase(Locale.ROOT);
        JsonArray branch = def.optArray(key);
        for (JsonObject next : branch.objects()) apply(ctl, next, log, null);
        if (r == Blackjack.Result.LOSE && wager > 0 && !pays(branch)) log.add("The house keeps your " + wager + " gold.");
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
                case "payout" -> {
                    return true;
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
        c.difficulty = r.difficulty;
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
                    log.add(tag("relic", id) + "Obtained relic: " + ctl.content().relic(id).name() + ".");
                } else {
                    ctl.changeGold(50);
                    log.add("No relics left to find. Gained 50 gold instead.");
                }
            }
            case "power" -> {
                String id = ctl.gainRandomPower(rarity(run, o.getString("rarity", "random")));
                if (id != null) log.add(tag("power", id) + "Learned power: " + ctl.content().power(id).name() + ".");
                else log.add("There is nothing left to learn here.");
            }
            case "blueprint" -> {
                String id = ctl.gainRandomBlueprint(rarity(run, o.getString("rarity", "random")));
                if (id != null) {
                    log.add(tag("tower", id) + "New blueprint: " + ctl.content().tower(id).name() + ".");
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
                    ctl.noteUpgrade(b);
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
                log.add(id != null ? tag("lostrelic", id) + "Lost relic: " + ctl.content().relic(id).name() + "." : "You have no relic to lose.");
            }
            case "losePower" -> {
                String id = ctl.loseRandomPower();
                log.add(id != null ? tag("lostpower", id) + "Forgot power: " + ctl.content().power(id).name() + "." : "You have no power to forget.");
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
            case "stake" -> {
                wager = GambleRoll.stakeOf(run.gold, o);
                ctl.changeGold(-wager);
                log.add("You put " + wager + " gold on the table.");
            }
            case "payout" -> {
                int amt = (int) Math.round(wager * o.getDouble("times"));
                if (amt > 0) {
                    ctl.changeGold(amt);
                    log.add("The table pays " + amt + " gold.");
                }
            }
            case "roulette", "sevens", "slots" -> table(ctl, o, log);
            case "blackjack" -> {
                int stake = o.has("pct") ? GambleRoll.stakeOf(run.gold, o) : 0;
                int choice = 0;
                var choices = ctl.currentEvent().choices();
                for (int i = 0; i < choices.size(); i++) for (JsonObject x : choices.get(i).outcomes().objects()) if (x == o) choice = i;
                ctl.changeGold(-stake);
                log.add(stake > 0 ? "You put " + stake + " gold on the table." : "You sit down at the table.");
                run.eventGame = Blackjack.deal(run.eventRng, stake, choice).save();
            }
            case "key" -> { // a key half of the Margin door (see Paths)
                ctl.gainKey(o.getString("half", Paths.DOOR_HALF));
                log.add("You found half of a key.");
            }
            default -> throw new ContentException("unknown event outcome '" + type + "'");
        }
    }

    /** Marks a log line with the icon of what it names; the event screen draws it (kinds: relic, power, tower, lostrelic, lostpower). */
    static String tag(String kind, String id) {
        return "[" + kind + ":" + id + "] ";
    }

    private static String name(RunController ctl, Blueprint b) {
        return ctl.content().tower(b.towerId).name() + Blueprint.tierName(b.tier);
    }

    private static Rarity rarity(RunState run, String s) {
        if (s.equals("random")) return Loot.rollRarity(run.eventRng, RANDOM_RARITY);
        return Rarity.valueOf(s.toUpperCase(Locale.ROOT));
    }
}
