package io.github.lucasstml.towerrogue.run;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.BattleConfig;
import io.github.lucasstml.towerrogue.battle.WavePlan;
import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.content.Balance;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.EffectDef;
import io.github.lucasstml.towerrogue.content.EncounterKind;
import io.github.lucasstml.towerrogue.content.EnemyDef;
import io.github.lucasstml.towerrogue.content.EventDef;
import io.github.lucasstml.towerrogue.content.Rarity;
import io.github.lucasstml.towerrogue.core.Rng;
import io.github.lucasstml.towerrogue.json.JsonArray;
import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Run-side developer tools behind the dev panel. Changes go through {@link RunController#devApply},
 * so they are saved and marked like any transition. The RNG lab samplers call the real loot, event
 * and wave code on a scratch copy of the run, never on the run itself.
 */
public final class DevTools {
    private DevTools() {
    }

    // ================================================================== changes

    public static void gold(RunController c, int amount) {
        c.devApply(() -> c.changeGold(amount));
    }

    public static void hp(RunController c, int amount) {
        RunState s = c.state();
        c.devApply(() -> s.hp = Math.max(1, Math.min(s.maxHp, s.hp + amount)));
    }

    public static void maxHp(RunController c, int amount) {
        c.devApply(() -> c.changeMaxHp(amount));
    }

    public static void tower(RunController c, String id) {
        c.devApply(() -> c.gainTower(id));
    }

    public static void relic(RunController c, String id) {
        c.devApply(() -> c.gainRelic(id));
    }

    public static void power(RunController c, String id) {
        c.devApply(() -> c.gainPower(id));
    }

    public static void upgradeAll(RunController c) {
        c.devApply(() -> {
            for (Blueprint b : c.state().blueprints) while (b.canUpgrade()) b.tier++;
        });
    }

    /** Moves the run to the start of an act in the given biome (the act's map, nothing visited). */
    public static void jump(RunController c, int act, String biome) {
        Content content = c.content();
        RunState s = c.state();
        c.devApply(() -> {
            while (s.biomes.size() < act) s.biomes.add(content.act(s.biomes.size() + 1).id());
            s.biomes.set(act - 1, biome);
            s.act = act;
            s.finalAct = Math.max(s.finalAct, act);
            s.mapStyle = RunMapGenerator.STYLE_LAYOUTS;
            s.mapFloors = content.biome(biome).floors();
            s.actLeaks = 0;
            resetNode(s);
        });
    }

    /** Enters any node of the current act's map, as if the player had walked there. */
    public static boolean enter(RunController c, int node) {
        RunState s = c.state();
        RunMap.Node n = c.map().node(node);
        List<RunMap.Node> parents = c.map().parentsOf(n);
        c.devApply(() -> {
            resetNode(s);
            s.currentNode = n.floor == 0 || parents.isEmpty() ? -1 : parents.get(0).id;
        });
        return c.chooseNode(node);
    }

    private static void resetNode(RunState s) {
        s.currentNode = -1;
        s.visited.clear();
        s.phase = RunPhase.MAP;
        s.rewards.clear();
        s.shop = null;
        s.eventId = null;
        s.eventResolved = false;
        s.eventBattlePending = false;
        s.eventLog.clear();
    }

    /** Forces the boss of the current act (kept in the run's stats, so it is saved). */
    public static void boss(RunController c, String enemyId) {
        RunState s = c.state();
        int index = c.biome().bosses().indexOf(enemyId);
        if (index >= 0) c.devApply(() -> s.stats.set("dev.boss." + s.act, index + 1));
    }

    /** New seed for the map, battles, boss and every random stream of the run. */
    public static void reseed(RunController c, long seed) {
        RunState s = c.state();
        c.devApply(() -> {
            s.seed = seed;
            s.rewardRng.setState(Rng.derive(seed, "rewards").getState());
            s.shopRng.setState(Rng.derive(seed, "shop").getState());
            s.eventRng.setState(Rng.derive(seed, "events").getState());
            s.loadoutRng.setState(Rng.derive(seed, "loadout").getState());
        });
    }

    // ================================================================== RNG lab

    /**
     * One experiment: categories, the odds the game claims (null = no exact expectation) and a
     * sampler that adds one draw (or several, for wave plans) to the counts.
     */
    public record Lab(String title, List<String> labels, double[] expected, Sampler sampler, String note) {
    }

    public interface Sampler {
        void draw(Rng rng, long[] counts);
    }

    /** Experiment names for the lab's picker; options are listed by {@link #options}. */
    public static final List<String> KINDS = List.of("rarity", "loadout", "draft", "relic", "shop", "gamble", "event", "waves", "bossforms");

    public static List<String> options(RunController c, String kind) {
        Content content = c.content();
        List<String> out = new ArrayList<>();
        switch (kind) {
            case "loadout", "shop" -> out.addAll(List.of("tower", "relic", "power"));
            case "draft", "waves" -> out.addAll(List.of("normal", "elite", "boss"));
            case "gamble" -> {
                for (EventDef e : content.events()) {
                    for (int i = 0; i < e.choices().size(); i++) if (gambleOf(e.choices().get(i)) != null) out.add(e.id() + "#" + i);
                }
            }
            case "bossforms" -> {
                for (EnemyDef e : content.enemies()) if (formsOf(e) != null) out.add(e.id());
            }
            default -> out.add("-");
        }
        if (out.isEmpty()) out.add("-");
        return out;
    }

    public static Lab lab(RunController c, String kind, String option) {
        Content content = c.content();
        Balance b = content.balance();
        RunState scratch = scratch(c.state());
        List<String> ladder = new ArrayList<>();
        for (Rarity r : Rarity.LADDER) ladder.add(r.label);
        double luck = c.modifiers().luck + content.character(c.state().character).luck()
                + RunController.perkTotal(content, c.state().perks, "luck");
        return switch (kind) {
            case "rarity" -> {
                double[] w = c.loadoutOdds();
                yield new Lab("Loot rarity roll (loadout weights, luck included)", ladder, normalize(w),
                        (rng, n) -> n[Rarity.LADDER.indexOf(Loot.rollRarity(rng, w))]++, "Loot.rollRarity alone.");
            }
            case "loadout", "shop" -> {
                double[] w = kind.equals("loadout") ? c.loadoutOdds() : Loot.lucky(b.relicWeights, luck, b.luckStep);
                String what = option.equals("-") ? "tower" : option;
                yield new Lab((kind.equals("loadout") ? "Loadout card" : "Shop stock") + ": " + what + " rarity after picking",
                        ladder, normalize(w), (rng, n) -> {
                            Rarity r = Loot.rollRarity(rng, w);
                            Rarity got = pickRarity(scratch, content, what, r, rng);
                            if (got != null) n[Rarity.LADDER.indexOf(got)]++;
                        }, "Empty rarity pools fall back to the next tier, so pools bend the odds.");
            }
            case "draft" -> {
                EncounterKind k = encounter(option);
                double[] w = Loot.lucky(b.rarityWeights.get(k), luck, b.luckStep);
                if (w.length > 2) w[2] += c.state().rarePity + c.modifiers().rareChance;
                yield new Lab("Tower draft offer (" + k.name().toLowerCase(java.util.Locale.ROOT) + "), pity included", ladder, normalize(w),
                        (rng, n) -> {
                            Rarity got = pickRarity(scratch, content, "tower", Loot.rollRarity(rng, w), rng);
                            if (got != null) n[Rarity.LADDER.indexOf(got)]++;
                        }, "Upgrade offers are left out.");
            }
            case "relic" -> {
                double[] w = Loot.lucky(b.relicWeights, luck, b.luckStep);
                yield new Lab("Relic reward rarity", ladder, normalize(w), (rng, n) -> {
                    Rarity got = pickRarity(scratch, content, "relic", Loot.rollRarity(rng, w), rng);
                    if (got != null) n[Rarity.LADDER.indexOf(got)]++;
                }, "Elite and treasure relics.");
            }
            case "gamble" -> gambleLab(c, option);
            case "event" -> {
                List<EventDef> pool = eventPool(content, c.state());
                List<String> labels = new ArrayList<>();
                for (EventDef e : pool) labels.add(e.title());
                double[] exp = new double[pool.size()];
                java.util.Arrays.fill(exp, 1.0 / Math.max(1, pool.size()));
                yield new Lab("Event picked on act " + c.state().act + " (unseen events)", labels, exp,
                        (rng, n) -> { if (!pool.isEmpty()) n[pool.indexOf(rng.pick(pool))]++; }, "");
            }
            case "waves" -> wavesLab(c, encounter(option));
            case "bossforms" -> formsLab(c, content.hasEnemy(option) ? content.enemy(option) : null);
            default -> new Lab(kind, List.of(), new double[0], (rng, n) -> { }, "");
        };
    }

    private static EncounterKind encounter(String option) {
        return switch (option) {
            case "elite" -> EncounterKind.ELITE;
            case "boss" -> EncounterKind.BOSS;
            default -> EncounterKind.NORMAL;
        };
    }

    private static Rarity pickRarity(RunState s, Content content, String what, Rarity r, Rng rng) {
        return switch (what) {
            case "relic" -> {
                String id = Loot.pickRelic(s, content, r, Set.of(), rng);
                yield id == null ? null : content.relic(id).rarity().lootTier();
            }
            case "power" -> {
                String id = Loot.pickPower(s, content, r, Set.of(), rng);
                yield id == null ? null : content.power(id).rarity().lootTier();
            }
            default -> {
                String id = Loot.pickTower(s, content, r, Set.of(), rng);
                yield id == null ? null : content.tower(id).rarity().lootTier();
            }
        };
    }

    private static JsonObject gambleOf(EventDef.Choice choice) {
        for (JsonObject o : choice.outcomes().objects()) if (o.getString("type").equals("gamble")) return o;
        return null;
    }

    /** Real odds from the event engine against outcomes rolled by the event engine on a scratch run. */
    private static Lab gambleLab(RunController c, String option) {
        int hash = option.lastIndexOf('#');
        if (hash < 0 || !c.content().events().stream().anyMatch(e -> e.id().equals(option.substring(0, hash)))) {
            return new Lab("No gamble", List.of(), new double[0], (rng, n) -> { }, "");
        }
        EventDef e = c.content().event(option.substring(0, hash));
        EventDef.Choice choice = e.choices().get(Integer.parseInt(option.substring(hash + 1)));
        JsonObject gamble = gambleOf(choice);
        List<GambleRoll.Stake> stakes = c.odds(choice);
        List<String> labels = new ArrayList<>();
        double[] exp = new double[stakes.size()];
        for (int i = 0; i < stakes.size(); i++) {
            exp[i] = stakes.get(i).chance();
            labels.add((stakes.get(i).good() ? "good: " : "bad: ") + summary(stakes.get(i).outcomes()));
        }
        Content content = c.content();
        RunState base = c.state();
        RunController[] holder = {null};
        JsonArray only = new JsonArray().add(gamble);
        Sampler s = (rng, n) -> {
            RunController x = holder[0];
            if (x == null || x.state().relics.size() != base.relics.size() || x.state().powers.size() != base.powers.size()
                    || !java.util.Objects.equals(x.state().omen, base.omen)) {
                x = holder[0] = new RunController(content, scratch(base));
            }
            x.state().eventRng.setState(rng.nextLong());
            List<GambleRoll> rolls = new ArrayList<>();
            EventEngine.resolve(x, only, new ArrayList<>(), rolls);
            if (!rolls.isEmpty()) n[rolls.get(0).landed()]++;
        };
        return new Lab("Gamble: " + e.title() + " / " + choice.label(), labels, exp, s, "Luck from relics included.");
    }

    private static String summary(JsonArray outcomes) {
        List<String> parts = new ArrayList<>();
        for (JsonObject o : outcomes.objects()) {
            String t = o.getString("type");
            if (o.has("amount")) t += " " + o.get("amount");
            else if (o.has("pct")) t += " " + o.get("pct");
            else if (o.has("rarity")) t += " " + o.get("rarity");
            parts.add(t);
        }
        return parts.isEmpty() ? "nothing" : String.join(", ", parts);
    }

    /** The pool {@link RunController} picks events from on this act. */
    private static List<EventDef> eventPool(Content content, RunState run) {
        List<EventDef> pool = new ArrayList<>();
        for (EventDef e : content.events()) {
            if (e.special() || run.seenEvents.contains(e.id())) continue;
            if (e.acts().isEmpty() || e.acts().contains(run.act)) pool.add(e);
        }
        if (pool.isEmpty()) {
            for (EventDef e : content.events()) if (!e.special() && (e.acts().isEmpty() || e.acts().contains(run.act))) pool.add(e);
        }
        return pool;
    }

    /** Every spawn of whole battles built by the real wave director; the pool weights are only a guide. */
    private static Lab wavesLab(RunController c, EncounterKind kind) {
        Content content = c.content();
        BattleConfig base = c.battleConfig();
        ActDef act = c.biome();
        Map<String, Integer> index = new LinkedHashMap<>();
        List<String> labels = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        double total = 0;
        for (ActDef.PoolEntry p : act.pool()) {
            if (index.containsKey(p.enemy())) continue;
            index.put(p.enemy(), labels.size());
            labels.add(content.enemy(p.enemy()).name());
            weights.add(p.weight());
            total += p.weight();
        }
        List<String> extra = new ArrayList<>(act.elites());
        extra.addAll(act.bosses());
        for (String id : extra) {
            if (index.containsKey(id)) continue;
            index.put(id, labels.size());
            labels.add(content.enemy(id).name());
            weights.add(0.0);
        }
        int other = labels.size();
        labels.add("other");
        weights.add(0.0);
        double[] exp = new double[weights.size()];
        for (int i = 0; i < exp.length; i++) exp[i] = total > 0 ? weights.get(i) / total : 0;
        Sampler s = (rng, n) -> {
            BattleConfig cfg = new BattleConfig(rng.nextLong(), base.act(), base.biome(), kind, base.floor(), base.boss(),
                    base.blueprints(), base.powers(), base.mods(), List.of(), base.hp(), base.maxHp());
            for (WavePlan w : new Battle(content, cfg).waves()) {
                for (WavePlan.Spawn sp : w.spawns()) n[index.getOrDefault(sp.enemyId(), other)]++;
            }
        };
        return new Lab("Wave plans: every spawn of a " + kind.name().toLowerCase(java.util.Locale.ROOT) + " battle in " + act.name(),
                labels, exp, s, "Expected: pool weight share; budgets and group sizes bend it, so no fit test.");
    }

    private static List<JsonObject> formsOf(EnemyDef e) {
        for (EffectDef ab : e.abilities()) if (ab.type().equals("becomes")) return ab.params().optArray("forms").objects();
        return null;
    }

    private static double formChance(EnemyDef e) {
        for (EffectDef ab : e.abilities()) if (ab.type().equals("becomes")) return ab.params().getDouble("chance", 1);
        return 0;
    }

    /** Same draw as the "becomes" ability: the chance (with relic bonus), then a weighted form. */
    private static Lab formsLab(RunController c, EnemyDef boss) {
        if (boss == null || formsOf(boss) == null) return new Lab("No boss with forms", List.of(), new double[0], (rng, n) -> { }, "");
        List<JsonObject> forms = formsOf(boss);
        double chance = Math.max(0, Math.min(1, formChance(boss) + c.modifiers().bossFormChance));
        double sum = 0;
        for (JsonObject f : forms) sum += Math.max(0, f.getDouble("weight", 1));
        List<String> labels = new ArrayList<>(List.of("stays " + boss.name()));
        double[] exp = new double[forms.size() + 1];
        exp[0] = 1 - chance;
        for (int i = 0; i < forms.size(); i++) {
            String id = forms.get(i).getString("enemy");
            labels.add("becomes " + (c.content().hasEnemy(id) ? c.content().enemy(id).name() : id));
            exp[i + 1] = sum > 0 ? chance * Math.max(0, forms.get(i).getDouble("weight", 1)) / sum : 0;
        }
        Sampler s = (rng, n) -> {
            if (!rng.chance(chance)) {
                n[0]++;
                return;
            }
            JsonObject f = rng.weighted(forms, o -> o.getDouble("weight", 1));
            n[f == null ? 0 : forms.indexOf(f) + 1]++;
        };
        return new Lab("Boss forms of " + boss.name(), labels, exp, s, "Mirrors the becomes ability's two rolls.");
    }

    private static double[] normalize(double[] w) {
        double total = 0;
        for (double v : w) total += Math.max(0, v);
        double[] out = new double[Rarity.LADDER.size()];
        for (int i = 0; i < Math.min(w.length, out.length); i++) out[i] = total > 0 ? Math.max(0, w[i]) / total : 0;
        return out;
    }

    /** Copy of what loot and events look at, so the lab never touches the real run. */
    static RunState scratch(RunState r) {
        RunState s = new RunState(r.seed);
        s.character = r.character;
        s.difficulty = r.difficulty;
        s.mastery = r.mastery;
        s.finalAct = r.finalAct;
        s.biomes.addAll(r.biomes);
        s.omen = r.omen;
        s.act = r.act;
        s.mapStyle = r.mapStyle;
        s.mapFloors = r.mapFloors;
        s.hp = r.hp;
        s.maxHp = r.maxHp;
        s.gold = r.gold;
        for (Blueprint b : r.blueprints) s.blueprints.add(new Blueprint(b.towerId, b.tier));
        s.relics.addAll(r.relics);
        s.powers.addAll(r.powers);
        s.towerPool.addAll(r.towerPool);
        s.relicPool.addAll(r.relicPool);
        s.powerPool.addAll(r.powerPool);
        s.perks.putAll(r.perks);
        s.seenEvents.addAll(r.seenEvents);
        s.stats.merge(r.stats);
        s.phase = RunPhase.EVENT;
        return s;
    }
}
