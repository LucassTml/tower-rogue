package io.github.lucasstml.towerrogue.run;

import io.github.lucasstml.towerrogue.battle.BattleConfig;
import io.github.lucasstml.towerrogue.battle.BattleResult;
import io.github.lucasstml.towerrogue.content.Balance;
import io.github.lucasstml.towerrogue.battle.BattleHook;
import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.content.CharacterDef;
import io.github.lucasstml.towerrogue.content.EffectDef;
import io.github.lucasstml.towerrogue.content.OmenDef;
import io.github.lucasstml.towerrogue.content.RelicSetDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.EncounterKind;
import io.github.lucasstml.towerrogue.content.EventDef;
import io.github.lucasstml.towerrogue.content.NodeType;
import io.github.lucasstml.towerrogue.content.PathDef;
import io.github.lucasstml.towerrogue.content.PerkDef;
import io.github.lucasstml.towerrogue.content.Rarity;
import io.github.lucasstml.towerrogue.core.Rng;
import io.github.lucasstml.towerrogue.relic.RelicEffects;
import io.github.lucasstml.towerrogue.rules.Modifiers;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Game logic of a run: a state machine over {@link RunPhase}. Screens call these methods;
 * nothing here knows about Swing or files. After every transition {@link #onChange} fires,
 * which the application uses to autosave.
 */
public final class RunController {
    public static final String BLESSING_EVENT = "blessing";

    private final Content content;
    private final Balance balance;
    private final RunState run;
    private RunMap map;
    private Modifiers mods;
    private Runnable onChange = () -> { };
    private final List<GambleRoll> gambles = new ArrayList<>();
    private final List<String> gained = new ArrayList<>();

    public RunController(Content content, RunState run) {
        this.content = content;
        this.balance = content.balance();
        this.run = run;
        if (run.mapFloors <= 0) run.mapFloors = biome().floors();
        regenerateMap();
        rebuildModifiers();
    }

    /** Builds a fresh run. The meta layer passes unlocks in, so this class stays free of profile code. */
    public static RunState create(Content content, RunSetup setup) {
        Balance b = content.balance();
        CharacterDef hero = content.character(setup.character());
        RunState r = new RunState(setup.seed());
        r.difficulty = setup.difficulty();
        r.character = hero.id();
        r.mastery = Math.min(setup.mastery(), hero.mastery().size());
        r.finalAct = Math.max(1, Math.min(setup.finalAct(), content.actCount()));
        r.towerPool.addAll(setup.towers());
        r.relicPool.addAll(setup.relics());
        r.powerPool.addAll(setup.powers());
        r.perks.putAll(setup.perks());
        r.pathUnlocks.addAll(setup.paths());
        for (int act = 1; act <= content.actCount(); act++) {
            List<String> options = new ArrayList<>();
            // Path biomes are only ever reached through a door (see Paths).
            for (ActDef a : content.biomes(act)) {
                if (setup.biomes().contains(a.id()) && !content.paths().pathBiome(a.id())) options.add(a.id());
            }
            r.biomes.add(options.isEmpty() ? content.act(act).id() : Rng.derive(r.seed, "biome:" + act).pick(options));
        }
        Modifiers asc = new Modifiers();
        asc.applyDifficulty(b, r.difficulty);
        r.maxHp = hero.maxHp() + asc.maxHpBonus + (int) perkTotal(content, r.perks, "maxHp");
        for (List<EffectDef> effects : heroEffects(hero, r.mastery)) r.maxHp += RelicEffects.maxHpOnPickup(hero.id(), effects);
        // Difficulty may not push a fragile hero below half of what the hero is built around.
        r.maxHp = Math.max(Math.max(1, hero.maxHp() / 2), r.maxHp);
        r.hp = r.maxHp;
        r.gold = hero.startGold() + (int) perkTotal(content, r.perks, "startGold");
        for (String id : hero.starterTowers()) r.blueprints.add(new Blueprint(id, 0));
        r.powers.addAll(hero.startPowers());
        r.phase = RunPhase.LOADOUT;
        r.omen = rollOmen(content, r);
        RunController ctl = new RunController(content, r);
        ctl.changeMaxHp(ctl.omenMaxHp());
        for (String id : hero.startRelics()) ctl.gainRelic(id);
        if (perkTotal(content, r.perks, "startRelic") > 0) ctl.gainRandomRelic(Rarity.COMMON);
        for (int i = 0; i < (int) perkTotal(content, r.perks, "startUpgrade"); i++) ctl.upgradeRandomBlueprint();
        r.rerolls = Math.max(0, b.loadoutRerolls + hero.rerolls() + (int) perkTotal(content, r.perks, "rerolls")
                + (int) b.difficultyTotal("rerolls", r.difficulty) + ctl.mods.rerolls);
        ctl.dealLoadout();
        ctl.snapshot("Start");
        return r;
    }

    private static List<List<EffectDef>> heroEffects(CharacterDef hero, int mastery) {
        List<List<EffectDef>> out = new ArrayList<>();
        out.add(hero.effects());
        for (int i = 0; i < Math.min(mastery, hero.mastery().size()); i++) out.add(hero.mastery().get(i).effects());
        return out;
    }

    private static String rollOmen(Content content, RunState r) {
        Rng rng = Rng.derive(r.seed, "omen:" + r.act);
        Balance b = content.balance();
        if (!rng.chance(b.omenChance + b.difficultyTotal("omenChance", r.difficulty))) return null;
        boolean onlyCurses = b.difficultyTotal("onlyCurses", r.difficulty) > 0;
        List<OmenDef> options = new ArrayList<>();
        for (OmenDef o : content.omens()) if (r.act >= o.minAct() && (o.curse() || !onlyCurses)) options.add(o);
        OmenDef o = rng.weighted(options, OmenDef::weight);
        return o == null ? null : o.id();
    }

    /** Max HP change of the current omen. It lasts as long as the omen, so it is undone when the act ends. */
    private int omenMaxHp() {
        return run.omen == null ? 0 : RelicEffects.maxHpOnPickup(run.omen, content.omen(run.omen).effects());
    }

    /** Every non-relic source of effects: hero, masteries, omen and completed relic sets. */
    private List<Source> effectSources() {
        List<Source> out = new ArrayList<>();
        CharacterDef hero = content.character(run.character);
        for (List<EffectDef> e : heroEffects(hero, run.mastery)) out.add(new Source(hero.id(), e));
        if (run.omen != null) out.add(new Source(run.omen, content.omen(run.omen).effects()));
        for (RelicSetDef s : content.sets()) if (s.active(run.relics)) out.add(new Source(s.id(), s.effects()));
        return out;
    }

    private record Source(String id, List<EffectDef> effects) {
    }

    // ================================================================== loadout

    private double totalLuck() {
        return mods.luck + content.character(run.character).luck() + perkTotal(content, run.perks, "luck");
    }

    private double[] lootWeights(double[] base) {
        return Loot.lucky(base, totalLuck(), balance.luckStep);
    }

    /** Chance (0 to 1) of each {@link Rarity#LADDER} step for one loadout card, luck included. */
    public double[] loadoutOdds() {
        double[] w = lootWeights(balance.loadoutWeights);
        double total = 0;
        for (double v : w) total += Math.max(0, v);
        for (int i = 0; i < w.length; i++) w[i] = Math.max(0, w[i]) / total;
        return w;
    }

    private void dealLoadout() {
        run.loadout.clear();
        for (int i = 0; i < balance.loadoutTowers; i++) addLoadoutCard(LoadoutCard.Kind.TOWER);
        for (int i = 0; i < balance.loadoutRelics; i++) addLoadoutCard(LoadoutCard.Kind.RELIC);
        for (int i = 0; i < balance.loadoutPowers; i++) addLoadoutCard(LoadoutCard.Kind.POWER);
    }

    private void addLoadoutCard(LoadoutCard.Kind kind) {
        LoadoutCard c = new LoadoutCard(kind, null, Rarity.COMMON);
        if (rollCard(c)) run.loadout.add(c);
    }

    /** Rolls a new item for the card, never repeating one already on the table. */
    private boolean rollCard(LoadoutCard c) {
        Set<String> taken = new HashSet<>();
        for (LoadoutCard o : run.loadout) taken.add(o.id);
        if (c.id != null) taken.add(c.id);
        Rarity want = Loot.rollRarity(run.loadoutRng, lootWeights(balance.loadoutWeights));
        String id = switch (c.kind) {
            case TOWER -> Loot.pickTower(run, content, want, taken, run.loadoutRng);
            case RELIC -> Loot.pickRelic(run, content, want, taken, run.loadoutRng);
            case POWER -> Loot.pickPower(run, content, want, taken, run.loadoutRng);
        };
        if (id == null) return false;
        c.id = id;
        c.rarity = switch (c.kind) {
            case TOWER -> content.tower(id).rarity().lootTier();
            case RELIC -> content.relic(id).rarity();
            case POWER -> content.power(id).rarity();
        };
        return true;
    }

    public boolean rerollLoadout(int index) {
        if (run.phase != RunPhase.LOADOUT || run.rerolls <= 0 || index < 0 || index >= run.loadout.size()) return false;
        LoadoutCard c = run.loadout.get(index);
        if (!rollCard(c)) return false;
        c.rerolled++;
        run.rerolls--;
        run.stats.add("loadout.rerolls", 1);
        changed();
        return true;
    }

    /** Keeps the dealt cards and sets off. */
    public void acceptLoadout() {
        if (run.phase != RunPhase.LOADOUT) return;
        for (LoadoutCard c : run.loadout) {
            run.stats.add("loadout." + c.rarity.name().toLowerCase(java.util.Locale.ROOT), 1);
            switch (c.kind) {
                case TOWER -> gainTower(c.id);
                case RELIC -> gainRelic(c.id);
                case POWER -> gainPower(c.id);
            }
        }
        run.phase = RunPhase.EVENT;
        run.eventId = BLESSING_EVENT;
        changed();
    }

    static double perkTotal(Content content, Map<String, Integer> perks, String effect) {
        double total = 0;
        for (Map.Entry<String, Integer> e : perks.entrySet()) {
            PerkDef p = content.perk(e.getKey());
            if (p.effect().equals(effect)) total += p.perLevel() * e.getValue();
        }
        return total;
    }

    private void regenerateMap() {
        map = RunMapGenerator.generate(Rng.derive(run.seed, "map:" + run.act), run.mapFloors, run.mapStyle);
    }

    /** Hides this act's Gatekeeper and Locked Door, if the run hunts for key halves. Called once when an act begins. */
    private void placeSecrets() {
        run.gatekeeperNode = run.lockedDoorNode = -1;
        if (!Paths.keyHunt(content, run)) return;
        Rng rng = Rng.derive(run.seed, "secrets:" + run.act);
        PathDef.Secret gate = content.paths().gatekeeper(), door = content.paths().lockedDoor();
        boolean gateRoll = rng.chance(gate.chance()), doorRoll = rng.chance(door.chance());
        if (gateRoll && gate.acts().contains(run.act) && !run.keys.contains(Paths.GATE_HALF) && content.hasEnemy(gate.id())) {
            run.gatekeeperNode = secretNode(rng, NodeType.ELITE);
        }
        if (doorRoll && door.acts().contains(run.act) && !run.keys.contains(Paths.DOOR_HALF) && content.hasEvent(door.id())) {
            run.lockedDoorNode = secretNode(rng, NodeType.EVENT);
        }
    }

    private int secretNode(Rng rng, NodeType type) {
        List<Integer> ids = new ArrayList<>();
        for (RunMap.Node n : map.nodes()) if (n.type == type) ids.add(n.id);
        return ids.isEmpty() ? -1 : rng.pick(ids);
    }

    /** Recomputes all rule modifiers from difficulty + perks + relics. */
    private void rebuildModifiers() {
        Modifiers m = new Modifiers();
        m.facts.put("gold", (double) run.gold);
        m.facts.put("relics", (double) run.relics.size());
        m.facts.put("powers", (double) run.powers.size());
        m.facts.put("blueprints", (double) run.blueprints.size());
        m.facts.put("sets", (double) activeSets().size());
        m.facts.put("maxHp", (double) run.maxHp);
        m.facts.put("missingHp", (double) run.maxHp - run.hp);
        m.facts.put("act", (double) run.act);
        m.applyDifficulty(balance, run.difficulty);
        m.startMana += (int) perkTotal(content, run.perks, "startMana");
        m.rareChance += perkTotal(content, run.perks, "rareChance");
        m.restHealPct += perkTotal(content, run.perks, "restHeal");
        m.draftChoices += (int) perkTotal(content, run.perks, "draftChoices");
        m.healAfterCombat += (int) perkTotal(content, run.perks, "healAfterCombat");
        m.powerCooldownPct += perkTotal(content, run.perks, "powerCooldown");
        m.shopPricePct -= perkTotal(content, run.perks, "shopDiscount");
        m.goldPct += perkTotal(content, run.perks, "goldMult");
        m.eventLuck += perkTotal(content, run.perks, "eventLuck");
        for (Source s : effectSources()) RelicEffects.contribute(s.id(), s.effects(), m);
        RelicEffects.contributeAll(content, run.relics, m);
        mods = m;
    }

    private void changed() {
        onChange.run();
    }

    // ================================================================== map

    public List<RunMap.Node> reachableNodes() {
        List<RunMap.Node> out = new ArrayList<>();
        if (run.phase != RunPhase.MAP) return out;
        if (run.currentNode < 0) {
            for (RunMap.Node n : map.nodes()) if (n.floor == 0) out.add(n);
        } else {
            for (int id : map.node(run.currentNode).next) out.add(map.node(id));
        }
        return out;
    }

    public boolean chooseNode(int id) {
        boolean ok = false;
        for (RunMap.Node n : reachableNodes()) if (n.id == id) ok = true;
        if (!ok) return false;
        run.currentNode = id;
        run.visited.add(id);
        RunMap.Node n = map.node(id);
        switch (n.type) {
            case COMBAT -> startBattle(EncounterKind.NORMAL);
            case ELITE -> startBattle(EncounterKind.ELITE);
            case BOSS -> startBattle(EncounterKind.BOSS);
            case EVENT -> {
                if (id == run.lockedDoorNode) startEvent(content.event(content.paths().lockedDoor().id()));
                else startEvent();
            }
            case SHOP -> {
                run.shop = generateShop();
                run.phase = RunPhase.SHOP;
            }
            case REST -> run.phase = RunPhase.REST;
            case TREASURE -> {
                run.rewards.clear();
                int gold = (int) Math.round(run.rewardRng.range(20, 35) * mods.goldMult());
                changeGold(gold);
                run.lastGoldReward = gold;
                for (int i = 0; i <= mods.relicChoices; i++) addRelicReward(Loot.rollRarity(run.rewardRng, lootWeights(balance.relicWeights)));
                run.phase = RunPhase.REWARD;
            }
        }
        changed();
        return true;
    }

    private void startBattle(EncounterKind kind) {
        run.battleKind = kind;
        run.phase = RunPhase.BATTLE;
    }

    private void startEvent() {
        List<EventDef> pool = new ArrayList<>();
        for (EventDef e : content.events()) {
            if (e.special() || run.seenEvents.contains(e.id())) continue;
            if (e.acts().isEmpty() || e.acts().contains(run.act)) pool.add(e);
        }
        if (pool.isEmpty()) {
            // Everything that fits this act was seen already: allow repeats, but stay in the act.
            for (EventDef e : content.events()) {
                if (!e.special() && (e.acts().isEmpty() || e.acts().contains(run.act))) pool.add(e);
            }
        }
        if (pool.isEmpty()) {
            for (EventDef e : content.events()) if (!e.special()) pool.add(e);
        }
        startEvent(run.eventRng.pick(pool));
    }

    private void startEvent(EventDef chosen) {
        run.seenEvents.add(chosen.id());
        run.eventId = chosen.id();
        run.eventResolved = false;
        run.eventBattlePending = false;
        run.eventLog.clear();
        run.phase = RunPhase.EVENT;
    }

    // ================================================================== battle

    /** Battle seed depends on run seed, act, node and a counter, so a reloaded battle is identical. */
    public BattleConfig battleConfig() {
        rebuildModifiers(); // gold and HP may have changed since the last relic
        long seed = Rng.deriveSeed(run.seed, "battle:" + run.act + ":" + run.currentNode + ":" + run.battleCounter);
        Map<String, Integer> bp = new LinkedHashMap<>();
        for (Blueprint b : run.blueprints) bp.put(b.towerId, b.tier);
        int floor = run.currentNode >= 0 ? map.node(run.currentNode).floor : 0;
        List<BattleHook> hooks = new ArrayList<>();
        for (Source s : effectSources()) hooks.addAll(RelicEffects.hooksFor(s.id(), s.effects()));
        hooks.addAll(RelicEffects.hooksFor(content, run.relics));
        // An elite fight against a non-boss "boss" brings that enemy as its last elite: the Gatekeeper.
        String boss = gatekeeperFight() ? content.paths().gatekeeper().id() : bossId();
        return new BattleConfig(seed, run.act, biome().id(), run.battleKind, floor, boss, bp,
                List.copyOf(run.powers.subList(0, Math.min(run.powers.size(), powerSlots()))), mods, hooks, run.hp, run.maxHp);
    }

    /** The battle being fought is the Gatekeeper's. */
    public boolean gatekeeperFight() {
        return run.battleKind == EncounterKind.ELITE && run.currentNode >= 0 && run.currentNode == run.gatekeeperNode;
    }

    public ActDef biome() {
        return content.biome(run.biomes.get(run.act - 1));
    }

    /** The boss waiting at the end of the current act. */
    public String bossId() {
        int forced = (int) run.stats.get("dev.boss." + run.act); // picked in the dev panel (1-based)
        if (forced > 0 && forced <= biome().bosses().size()) return biome().bosses().get(forced - 1);
        return Rng.derive(run.seed, "boss:" + run.act).pick(biome().bosses());
    }

    public void finishBattle(BattleResult r) {
        if (run.phase != RunPhase.BATTLE) return;
        run.lastBattle = r.stats();
        run.stats.merge(r.stats());
        run.battleCounter++;
        run.kills += r.kills();
        run.leaks += r.leaks();
        run.actLeaks += r.leaks();
        run.damage += (long) r.damage();
        run.elitesKilled += r.elitesKilled();
        run.hp = r.hp();
        if (!r.won()) {
            run.hp = 0;
            run.phase = RunPhase.DEFEAT;
            snapshot("Defeat");
            changed();
            return;
        }
        if (run.battleKind == EncounterKind.BOSS) {
            run.bossesKilled++;
        }
        if (gatekeeperFight()) {
            run.stats.add("keys.gatekeeper", 1);
            gainKey(Paths.GATE_HALF);
        }
        if (run.currentNode >= 0 && map.node(run.currentNode).type == NodeType.BOSS) {
            PathDef.Door door = Paths.current(content, run);
            if (door != null && door.act() == run.act) {
                run.ending = door.ending();
                run.stats.add("ending." + door.ending(), 1);
            }
            run.stats.add("boss.act" + run.act, 1);
            run.stats.add("biome." + biome().id(), 1);
            if (run.actLeaks == 0) run.stats.add("acts.flawless", 1);
            if (run.omen != null) run.stats.add(content.omen(run.omen).curse() ? "omens.curse" : "omens.blessing", 1);
        }
        int found = (int) r.stats().get("gold.found"), grown = (int) r.stats().get("maxhp.found");
        if (found != 0) changeGold(found);
        if (grown != 0) changeMaxHp(grown);
        run.hp = Math.max(1, Math.min(run.maxHp, run.hp + mods.healAfterCombat));
        generateRewards(run.battleKind);
        run.phase = RunPhase.REWARD;
        changed();
    }

    // ================================================================== rewards

    private void generateRewards(EncounterKind kind) {
        run.rewards.clear();
        int[] g = balance.goldReward.get(kind);
        int gold = (int) Math.round(run.rewardRng.range(g[0], g[1]) * mods.goldMult());
        changeGold(gold);
        run.lastGoldReward = gold;
        draft(kind);
        if (kind == EncounterKind.ELITE) {
            for (int i = 0; i <= mods.relicChoices; i++) addRelicReward(Loot.rollRarity(run.rewardRng, lootWeights(balance.relicWeights)));
            if (run.rewardRng.chance(0.35)) addPowerReward();
        } else if (kind == EncounterKind.BOSS) {
            Set<String> offered = new HashSet<>();
            for (int i = 0; i < 3 + mods.relicChoices; i++) {
                String id = Loot.pickRelic(run, content, Rarity.BOSS, offered, run.rewardRng);
                if (id == null) break;
                offered.add(id);
                run.rewards.add(new RewardOption(RewardOption.Kind.RELIC, id, 0, RewardOption.GROUP_RELIC,
                        content.relic(id).rarity()));
            }
        }
    }

    private void addRelicReward(Rarity rarity) {
        Set<String> offered = new HashSet<>();
        for (RewardOption o : run.rewards) offered.add(o.id);
        String id = Loot.pickRelic(run, content, rarity, offered, run.rewardRng);
        if (id != null) {
            run.rewards.add(new RewardOption(RewardOption.Kind.RELIC, id, 0, RewardOption.GROUP_RELIC,
                    content.relic(id).rarity()));
        } else {
            run.rewards.add(new RewardOption(RewardOption.Kind.GOLD, "gold", 50, RewardOption.GROUP_RELIC, Rarity.COMMON));
        }
    }

    private void addPowerReward() {
        String id = Loot.pickPower(run, content, Loot.rollRarity(run.rewardRng, lootWeights(balance.relicWeights)), Set.of(), run.rewardRng);
        if (id != null) {
            run.rewards.add(new RewardOption(RewardOption.Kind.POWER, id, 0, RewardOption.GROUP_RELIC, content.power(id).rarity()));
        }
    }

    /** "Pick 1 of N" tower draft with rarity weights and bad-luck protection for rares. */
    private void draft(EncounterKind kind) {
        int n = Math.max(1, balance.draftChoices + mods.draftChoices);
        double[] w = lootWeights(balance.rarityWeights.get(kind));
        w[2] += run.rarePity + mods.rareChance;
        Set<String> offered = new HashSet<>();
        Set<String> upgradesOffered = new HashSet<>();
        boolean rareOffered = false;
        for (int i = 0; i < n; i++) {
            List<Blueprint> up = new ArrayList<>();
            for (Blueprint b : run.upgradeableBlueprints()) if (!upgradesOffered.contains(b.towerId)) up.add(b);
            if (!up.isEmpty() && upgradesOffered.isEmpty() && run.rewardRng.chance(balance.upgradeOfferChance)) {
                addUpgradeOption(run.rewardRng.pick(up), upgradesOffered);
                continue;
            }
            Rarity r = Loot.rollRarity(run.rewardRng, w);
            String id = Loot.pickTower(run, content, r, offered, run.rewardRng);
            if (id != null) {
                offered.add(id);
                Rarity actual = content.tower(id).rarity();
                if (actual.ordinal() >= Rarity.RARE.ordinal() && actual != Rarity.BOSS) rareOffered = true;
                run.rewards.add(new RewardOption(RewardOption.Kind.NEW_TOWER, id, 0, RewardOption.GROUP_DRAFT, actual));
            } else if (!up.isEmpty()) {
                addUpgradeOption(run.rewardRng.pick(up), upgradesOffered);
            } else {
                run.rewards.add(new RewardOption(RewardOption.Kind.GOLD, "gold", 25, RewardOption.GROUP_DRAFT, Rarity.COMMON));
            }
        }
        run.rarePity = rareOffered ? 0 : run.rarePity + balance.rarePityStep;
    }

    private void addUpgradeOption(Blueprint b, Set<String> upgradesOffered) {
        upgradesOffered.add(b.towerId);
        run.rewards.add(new RewardOption(RewardOption.Kind.UPGRADE_TOWER, b.towerId, b.tier + 1,
                RewardOption.GROUP_DRAFT, content.tower(b.towerId).rarity()));
    }

    public boolean groupResolved(int group) {
        for (RewardOption o : run.rewards) if (o.group == group && o.taken) return true;
        return false;
    }

    public boolean takeReward(int index) {
        if (run.phase != RunPhase.REWARD || index < 0 || index >= run.rewards.size()) return false;
        RewardOption o = run.rewards.get(index);
        if (o.taken || groupResolved(o.group)) return false;
        switch (o.kind) {
            case NEW_TOWER -> gainTower(o.id);
            case POWER -> gainPower(o.id);
            case UPGRADE_TOWER -> {
                Blueprint b = run.blueprint(o.id);
                if (b != null && b.canUpgrade()) {
                    b.tier++;
                    noteUpgrade(b);
                }
            }
            case RELIC -> gainRelic(o.id);
            case GOLD -> changeGold(o.amount);
        }
        o.taken = true;
        changed();
        return true;
    }

    public void continueFromRewards() {
        if (run.phase == RunPhase.REWARD) finishNode();
    }

    // ================================================================== shop

    private ShopStock generateShop() {
        ShopStock s = new ShopStock();
        double pm = mods.shopPriceMult();
        Set<String> ex = new HashSet<>();
        for (int i = 0; i < 3; i++) {
            String id = Loot.pickTower(run, content, Loot.rollRarity(run.shopRng, lootWeights(balance.relicWeights)), ex, run.shopRng);
            if (id == null) break;
            ex.add(id);
            int base = balance.towerPrice.getOrDefault(content.tower(id).rarity(), 100);
            s.items.add(new ShopStock.Item(ShopStock.Kind.TOWER, id, (int) Math.round(base * pm * run.shopRng.range(0.9, 1.1))));
        }
        for (int i = 0; i < 3; i++) {
            String id = Loot.pickRelic(run, content, Loot.rollRarity(run.shopRng, lootWeights(balance.relicWeights)), ex, run.shopRng);
            if (id == null) break;
            ex.add(id);
            int base = balance.relicPrice.getOrDefault(content.relic(id).rarity(), 200);
            s.items.add(new ShopStock.Item(ShopStock.Kind.RELIC, id, (int) Math.round(base * pm * run.shopRng.range(0.9, 1.1))));
        }
        String power = Loot.pickPower(run, content, Loot.rollRarity(run.shopRng, lootWeights(balance.relicWeights)), ex, run.shopRng);
        if (power != null) {
            int base = balance.powerPrice.getOrDefault(content.power(power).rarity(), 150);
            s.items.add(new ShopStock.Item(ShopStock.Kind.POWER, power, (int) Math.round(base * pm * run.shopRng.range(0.9, 1.1))));
        }
        s.forgePrice = (int) Math.round((balance.forgePriceBase + run.forgeUses * balance.forgePriceStep) * pm);
        s.healPrice = (int) Math.round(balance.healPrice * pm);
        return s;
    }

    public boolean buyItem(int index) {
        ShopStock s = run.shop;
        if (run.phase != RunPhase.SHOP || s == null || index < 0 || index >= s.items.size()) return false;
        ShopStock.Item it = s.items.get(index);
        if (it.sold || run.gold < it.price) return false;
        spend(it.price);
        it.sold = true;
        switch (it.kind) {
            case TOWER -> gainTower(it.id);
            case RELIC -> gainRelic(it.id);
            case POWER -> gainPower(it.id);
        }
        changed();
        return true;
    }

    public boolean buyForge(String towerId) {
        ShopStock s = run.shop;
        Blueprint b = run.blueprint(towerId);
        if (run.phase != RunPhase.SHOP || s == null || s.forgeUsed || b == null || !b.canUpgrade()) return false;
        if (run.gold < s.forgePrice) return false;
        spend(s.forgePrice);
        b.tier++;
        noteUpgrade(b);
        run.forgeUses++;
        s.forgeUsed = true;
        changed();
        return true;
    }

    public boolean buyHeal() {
        ShopStock s = run.shop;
        if (run.phase != RunPhase.SHOP || s == null || s.healUsed || run.gold < s.healPrice || run.hp >= run.maxHp) return false;
        spend(s.healPrice);
        heal(balance.healServicePct);
        s.healUsed = true;
        changed();
        return true;
    }

    public void leaveShop() {
        if (run.phase == RunPhase.SHOP) finishNode();
    }

    // ================================================================== rest

    public int restHealAmount() {
        return (int) Math.round(run.maxHp * Math.max(0, balance.restHealPct + mods.restHealPct));
    }

    public void rest() {
        if (run.phase != RunPhase.REST) return;
        run.hp = Math.min(run.maxHp, run.hp + restHealAmount());
        for (int i = 0; i < mods.restUpgrades; i++) upgradeRandomBlueprint();
        finishNode();
    }

    public boolean restForge(String towerId) {
        Blueprint b = run.blueprint(towerId);
        if (run.phase != RunPhase.REST || b == null || !b.canUpgrade()) return false;
        b.tier++;
        finishNode();
        return true;
    }

    // ================================================================== events

    public EventDef currentEvent() {
        return run.eventId == null ? null : content.event(run.eventId);
    }

    public boolean choiceAvailable(EventDef.Choice c) {
        return run.gold >= c.requires().getInt("gold", 0) && run.hp >= c.requires().getInt("hp", 0)
                && run.relics.size() >= c.requires().getInt("relics", 0) && run.powers.size() >= c.requires().getInt("powers", 0)
                && run.blueprints.size() >= c.requires().getInt("blueprints", 0)
                && (run.omen != null || !c.requires().getBool("omen", false));
    }

    /** Relics and powers gained since the UI last looked, for the pickup moment; the UI empties it. Not saved. */
    public List<String> gained() {
        return gained;
    }

    /** A blueprint went up a tier: the UI shows it as "upgrade:towerId:newTier" in the pickup moment. */
    void noteUpgrade(Blueprint b) {
        gained.add("upgrade:" + b.towerId + ":" + b.tier);
    }

    /** Gambles of the last event choice that the player has not seen yet; the screen empties it. Not saved. */
    public List<GambleRoll> gambles() {
        return gambles;
    }

    /** Real odds of a choice's first gamble, empty if it has none. */
    public List<GambleRoll.Stake> odds(EventDef.Choice c) {
        for (var o : c.outcomes().objects()) if (o.getString("type").equals("gamble")) return EventEngine.odds(this, o);
        return List.of();
    }

    public void chooseEvent(int index) {
        EventDef e = currentEvent();
        if (run.phase != RunPhase.EVENT || e == null || run.eventResolved) return;
        if (index < 0 || index >= e.choices().size()) return;
        EventDef.Choice c = e.choices().get(index);
        if (!choiceAvailable(c)) return;
        run.eventLog.clear();
        gambles.clear();
        EventEngine.resolve(this, c.outcomes(), run.eventLog, gambles);
        if (run.eventLog.isEmpty()) run.eventLog.add("You move on.");
        run.eventResolved = true;
        changed();
    }

    /** A move in the event's table game (H, S, D, settle); saved at once, so no move can be taken back. */
    public void playEvent(String move) {
        if (run.phase != RunPhase.EVENT || run.eventGame == null) return;
        EventEngine.play(this, move, run.eventLog);
        changed();
    }

    public void continueEvent() {
        if (run.phase != RunPhase.EVENT || !run.eventResolved || run.eventGame != null) return;
        gambles.clear();
        if (run.eventBattlePending) {
            run.eventBattlePending = false;
            startBattle(run.battleKind);
            changed();
        } else {
            finishNode();
        }
    }

    // ================================================================== progression

    private void finishNode() {
        run.rewards.clear();
        run.shop = null;
        run.eventResolved = false;
        run.eventLog.clear();
        if (run.currentNode < 0) {
            run.eventId = null;
            // The graphs should start from what the hero actually sets off with.
            run.timeline.clear();
            snapshot("Start");
            run.phase = RunPhase.MAP;
            changed();
            return;
        }
        run.eventId = null;
        run.floorsCleared++;
        RunMap.Node n = map.node(run.currentNode);
        run.stats.add("nodes." + n.type.name().toLowerCase(java.util.Locale.ROOT), 1);
        snapshot(n.type.label);
        if (n.type == NodeType.BOSS) {
            run.doors.clear();
            if (run.act < run.finalAct) nextAct();
            else {
                run.doors.addAll(Paths.doorsAfter(content, run, run.act));
                run.phase = run.doors.isEmpty() ? RunPhase.VICTORY : RunPhase.CROSSROADS;
            }
        } else {
            run.phase = RunPhase.MAP;
        }
        changed();
    }

    private void nextAct() {
        changeMaxHp(-omenMaxHp());
        run.act++;
        run.actLeaks = 0;
        run.mapStyle = RunMapGenerator.STYLE_LAYOUTS;
        run.mapFloors = biome().floors();
        run.omen = rollOmen(content, run);
        changeMaxHp(omenMaxHp());
        rebuildModifiers();
        run.currentNode = -1;
        run.visited.clear();
        regenerateMap();
        placeSecrets();
        int missing = run.maxHp - run.hp;
        run.hp += (int) Math.round(missing * balance.actHealPct);
        run.phase = RunPhase.MAP;
    }

    // ================================================================== crossroads

    /** Doors on offer that can be walked through now. */
    public List<String> openDoors() {
        List<String> out = new ArrayList<>();
        if (run.phase != RunPhase.CROSSROADS) return out;
        for (String id : run.doors) if (Paths.open(content, run, content.paths().door(id))) out.add(id);
        return out;
    }

    /** Walks through a door into its path act, or {@link Paths#LEAVE} to end the run as a win. */
    public boolean chooseDoor(String id) {
        if (run.phase != RunPhase.CROSSROADS) return false;
        run.stats.add("door." + id, 1);
        if (id.equals(Paths.LEAVE)) {
            run.doors.clear();
            run.phase = RunPhase.VICTORY;
            changed();
            return true;
        }
        if (!openDoors().contains(id)) return false;
        PathDef.Door d = content.paths().door(id);
        run.doors.clear();
        run.route.add(id);
        run.biomes.set(d.act() - 1, d.biome());
        run.finalAct = d.act();
        if (d.keys()) run.keys.clear(); // the key is used up in the lock
        nextAct();
        snapshot(d.name());
        changed();
        return true;
    }

    /** Adds a key half; at most one of each. */
    void gainKey(String half) {
        if (!run.keys.contains(half)) run.keys.add(half);
        run.stats.add("keys.found", 1);
    }

    public void abandon() {
        if (!run.phase.finished()) {
            run.phase = RunPhase.DEFEAT;
            snapshot("Abandoned");
            changed();
        }
    }

    private void snapshot(String label) {
        int floor = run.currentNode >= 0 ? map.node(run.currentNode).floor + 1 : 0;
        run.timeline.add(new Snapshot(run.act, floor, label, run.hp, run.maxHp, run.gold, run.kills, run.damage,
                run.leaks, run.relics.size(), run.blueprints.size(), run.stats.get("seconds")));
    }

    // ================================================================== mutations used by events

    void changeGold(int amount) {
        run.gold = Math.max(0, run.gold + amount);
        if (amount > 0) run.stats.add("gold.earned", amount);
        run.stats.max("gold", run.gold);
    }

    private void spend(int amount) {
        run.gold -= amount;
        run.stats.add("gold.spent", amount);
    }

    public int powerSlots() {
        return Math.max(1, 2 + mods.powerSlots);
    }

    /** Learns a power; with every slot full the oldest one is replaced. */
    public void gainPower(String id) {
        if (run.powers.contains(id)) return;
        while (run.powers.size() >= powerSlots()) run.powers.remove(0);
        run.powers.add(id);
        run.stats.add("powers.gained", 1);
        gained.add(id);
    }

    public void gainTower(String id) {
        if (run.owns(id)) return;
        run.blueprints.add(new Blueprint(id, 0));
        run.stats.add("towers.gained", 1);
    }

    /** Events never kill: HP loss stops at 1. */
    void changeHp(int amount) {
        run.hp = Math.max(1, Math.min(run.maxHp, run.hp + amount));
    }

    int heal(double pct) {
        int before = run.hp;
        run.hp = Math.min(run.maxHp, run.hp + (int) Math.round(run.maxHp * pct));
        return run.hp - before;
    }

    void changeMaxHp(int amount) {
        // Losing max HP stops at 5, but never raises a hero that is already below that.
        run.maxHp = Math.max(Math.min(5, run.maxHp), run.maxHp + amount);
        if (amount > 0) run.hp += amount;
        run.hp = Math.max(1, Math.min(run.hp, run.maxHp));
    }

    public void gainRelic(String id) {
        if (run.relics.contains(id)) return;
        Set<String> before = activeSets();
        run.relics.add(id);
        run.stats.add("relics.gained", 1);
        gained.add(id);
        int hpChange = RelicEffects.maxHpOnPickup(content, id);
        for (String s : activeSets()) {
            if (before.contains(s)) continue;
            hpChange += RelicEffects.maxHpOnPickup(s, content.set(s).effects());
            run.stats.add("sets.completed", 1);
        }
        if (hpChange != 0) changeMaxHp(hpChange);
        rebuildModifiers();
        for (var outcomes : RelicEffects.pickupOutcomes(content, id)) EventEngine.resolve(this, outcomes, new ArrayList<>());
    }

    /** Ids of the relic sets currently completed. */
    public Set<String> activeSets() {
        Set<String> out = new java.util.LinkedHashSet<>();
        for (RelicSetDef s : content.sets()) if (s.active(run.relics)) out.add(s.id());
        return out;
    }

    String gainRandomPower(Rarity rarity) {
        String id = Loot.pickPower(run, content, rarity, Set.of(), run.eventRng);
        if (id != null) gainPower(id);
        return id;
    }

    String gainRandomRelic(Rarity rarity) {
        String id = Loot.pickRelic(run, content, rarity, Set.of(), run.eventRng);
        if (id != null) gainRelic(id);
        return id;
    }

    String gainRandomBlueprint(Rarity rarity) {
        String id = Loot.pickTower(run, content, rarity, Set.of(), run.eventRng);
        if (id != null) gainTower(id);
        return id;
    }

    /** @return the id of the lost relic, or null if there was none. Max HP it granted stays. */
    String loseRandomRelic() {
        if (run.relics.isEmpty()) return null;
        String id = run.eventRng.pick(run.relics);
        run.relics.remove(id);
        rebuildModifiers();
        while (run.powers.size() > powerSlots()) run.powers.remove(0);
        return id;
    }

    String loseRandomPower() {
        return run.powers.isEmpty() ? null : run.powers.remove(run.eventRng.nextInt(run.powers.size()));
    }

    /**
     * Swaps a random blueprint for an unowned one of the next rarity up (or the best left), keeping its tier.
     *
     * @return old and new tower id, or null if nothing could change
     */
    String[] transformRandomBlueprint() {
        Blueprint old = run.eventRng.pick(run.blueprints);
        int step = Rarity.LADDER.indexOf(content.tower(old.towerId).rarity().lootTier()) + 1;
        Rarity want = Rarity.LADDER.get(Math.min(step, Rarity.LADDER.size() - 1));
        String id = Loot.pickTower(run, content, want, Set.of(), run.eventRng);
        if (id == null) return null;
        run.blueprints.set(run.blueprints.indexOf(old), new Blueprint(id, old.tier));
        run.stats.add("towers.gained", 1);
        return new String[]{old.towerId, id};
    }

    /** Replaces the omen of the current act with a random curse or blessing; null clears it. */
    OmenDef changeOmen(Boolean curse) {
        changeMaxHp(-omenMaxHp());
        String before = run.omen;
        run.omen = null;
        OmenDef picked = null;
        if (curse != null) {
            List<OmenDef> options = new ArrayList<>();
            for (OmenDef o : content.omens()) {
                if (o.curse() == curse && run.act >= o.minAct() && !o.id().equals(before)) options.add(o);
            }
            picked = run.eventRng.weighted(options, OmenDef::weight);
            if (picked != null) run.omen = picked.id();
        }
        changeMaxHp(omenMaxHp());
        rebuildModifiers();
        return picked;
    }

    Blueprint upgradeRandomBlueprint() {
        List<Blueprint> up = run.upgradeableBlueprints();
        if (up.isEmpty()) return null;
        Blueprint b = run.eventRng.pick(up);
        b.tier++;
        noteUpgrade(b);
        return b;
    }

    // ================================================================== developer tools

    /**
     * Applies a dev panel change, rebuilds what derives from the state (map, modifiers) and saves
     * like any transition. The run is marked "dev" in its stats and history. See {@link DevTools}.
     */
    public void devApply(Runnable change) {
        change.run();
        run.stats.set("dev", 1);
        regenerateMap();
        rebuildModifiers();
        changed();
    }

    // ================================================================== accessors

    public Content content() { return content; }
    public RunState state() { return run; }
    public RunMap map() { return map; }
    public Modifiers modifiers() { return mods; }

    public void setOnChange(Runnable onChange) {
        this.onChange = onChange == null ? () -> { } : onChange;
    }
}
