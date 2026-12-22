package io.github.lucasstml.towerrogue.battle;

import io.github.lucasstml.towerrogue.battle.ability.Abilities;
import io.github.lucasstml.towerrogue.battle.ability.EnemyAbility;
import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.content.AffixDef;
import io.github.lucasstml.towerrogue.content.Balance;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.DamageType;
import io.github.lucasstml.towerrogue.content.EffectDef;
import io.github.lucasstml.towerrogue.content.EncounterKind;
import io.github.lucasstml.towerrogue.content.EnemyDef;
import io.github.lucasstml.towerrogue.content.OnHitDef;
import io.github.lucasstml.towerrogue.content.Stat;
import io.github.lucasstml.towerrogue.content.StatMod;
import io.github.lucasstml.towerrogue.content.StatSheet;
import io.github.lucasstml.towerrogue.content.StatusType;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.core.EventBus;
import io.github.lucasstml.towerrogue.battle.power.Powers;
import io.github.lucasstml.towerrogue.content.PowerDef;
import io.github.lucasstml.towerrogue.core.Rng;
import io.github.lucasstml.towerrogue.core.Stats;
import io.github.lucasstml.towerrogue.rules.Modifiers;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * The tower-defense simulation. Pure Java with no UI dependency.
 *
 * <h2>Determinism</h2>
 * The simulation advances only through {@link #step()}, in fixed increments of {@link #DT}.
 * Every random decision comes from streams derived from the battle seed, all collections
 * are iterated in insertion order, and player input arrives as {@link BattleCommand}s
 * executed at a known tick. Since Java 17 floating point is strict on every platform, so the
 * same seed + config + command log produces a bit-identical battle on any machine
 * ({@link #stateHash()} is used to verify it).
 *
 * <h2>Speed control</h2>
 * Fast-forward calls {@code step()} several times per frame. The physics never sees a
 * bigger timestep, so 3x speed produces exactly the same outcome as 1x.
 */
public final class Battle {
    public static final double DT = 1.0 / 60.0;
    /** Towers of one type that can stand at the same time (default of balance.json battle.maxPerType). */
    public static final int MAX_PER_TYPE = 2;

    public enum State { PREP, WAVE, WON, LOST }

    private static final class ActiveWave {
        final int index;
        final WavePlan plan;
        double time;
        int next;

        ActiveWave(int index, WavePlan plan) {
            this.index = index;
            this.plan = plan;
        }

        boolean doneSpawning() {
            return next >= plan.spawns().size();
        }
    }

    private final Content content;
    private final BattleConfig cfg;
    private final ActDef act;
    private final Balance balance;
    private final Modifiers mods;
    private final Rng combatRng;
    private final EventBus bus = new EventBus();
    private final Targeting targeting = new Targeting();
    private final Synergies synergies;
    private final BattleMap map;
    private final Arsenal arsenal;
    private final List<WavePlan> waves;
    private final StatusEffects.Caps caps;
    private final int maxPerType;
    private final Tuning field;
    private final double flightSpeed;
    private final double summonGateGap;
    private final double bossWarning;
    private final Tuning siegeTune;
    private final Tuning manaTune;
    private double killManaCarry;
    private final java.util.Map<String, Unanswered> unanswered = new java.util.LinkedHashMap<>();

    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Tower> towers = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    private final List<Enemy> enemiesView = Collections.unmodifiableList(enemies);
    private final List<Tower> towersView = Collections.unmodifiableList(towers);
    private final List<Projectile> projectilesView = Collections.unmodifiableList(projectiles);
    private final List<Zone> zones = new ArrayList<>();
    private final List<Zone> zonesView = Collections.unmodifiableList(zones);
    private final Tower[][] grid = new Tower[BattleMap.COLS][BattleMap.ROWS];
    private final ArrayDeque<BattleCommand> pending = new ArrayDeque<>();
    private final List<BattleCommand.Logged> log = new ArrayList<>();
    private final List<ActiveWave> activeWaves = new ArrayList<>();
    private final int[] aliveByWave;
    private final boolean[] cleared;
    final double[] scratch = new double[2];

    private Consumer<Fx> fxSink = f -> { };
    private State state = State.PREP;
    private long tick;
    private int mana;
    private int hp;
    private final int maxHp;
    private int wavesStarted;
    private int wavesCleared;
    private int nextEnemyId = 1;
    private int nextTowerId = 1;
    private int freeTowersLeft;
    private int kills;
    private int leaks;
    private int elitesKilled;
    private boolean bossKilled;
    private double totalDamage;
    private String lastRejection;
    private final List<PowerDef> powers = new ArrayList<>();
    private final double[] powerCooldown;
    private final Stats stats = new Stats();
    private final StatTracker tracker;
    private boolean statsFinished;
    private int baseShield;
    private int bountyMana;
    private double bountyTime;
    private double healCarry;
    private boolean devInvulnerable;
    /** Dev: blueprints given during this battle (id -> tier), usable at once. */
    private final java.util.Map<String, Integer> devBlueprints = new java.util.LinkedHashMap<>();
    /** Dev: stat multipliers on single towers (tower id -> mods). */
    private final java.util.Map<Integer, List<StatMod>> devTowerMods = new java.util.HashMap<>();
    private boolean devRocksGone;
    /** Dev: the last damage events, newest last; null while nobody watches (costs nothing then). */
    private ArrayDeque<DamageEvent> damageLog;

    public Battle(Content content, BattleConfig cfg) {
        this.content = content;
        this.cfg = cfg;
        this.act = content.biome(cfg.biome());
        this.balance = content.balance();
        this.mods = cfg.mods();
        Rng mapRng = Rng.derive(cfg.seed(), "map");
        Rng waveRng = Rng.derive(cfg.seed(), "waves");
        this.combatRng = Rng.derive(cfg.seed(), "combat");
        this.map = BattleMap.generate(mapRng, act, balance);
        Tuning tune = Tuning.of(balance, "battle");
        this.maxPerType = Math.max(1, tune.i("maxPerType", MAX_PER_TYPE));
        this.summonGateGap = tune.d("summonGateGap", 1.0);
        this.bossWarning = tune.d("bossWarning", 0.72);
        this.siegeTune = Tuning.of(balance, "siege");
        this.manaTune = Tuning.of(balance, "killMana");
        this.field = Tuning.of(balance, "battlefield");
        this.flightSpeed = Tuning.of(balance, "flight").d("speedMult", 1.15);
        this.arsenal = new Arsenal(content, cfg);
        this.waves = List.copyOf(WaveDirector.plan(content, act, cfg.kind(), cfg.floor(), cfg.boss(), mods, waveRng, map, arsenal));
        this.aliveByWave = new int[waves.size()];
        this.cleared = new boolean[waves.size()];
        this.synergies = new Synergies(content.synergies());
        this.synergies.recompute(towers);
        this.caps = new StatusEffects.Caps(balance.burnMaxStacks + mods.burnStacks,
                balance.poisonMaxStacks + mods.poisonStacks, balance.shredMaxStacks);
        this.mana = Math.max(0, act.startMana() + mods.startMana);
        this.hp = cfg.hp();
        this.maxHp = cfg.maxHp();
        this.freeTowersLeft = mods.freeTowers;
        for (String p : cfg.powers()) powers.add(content.power(p));
        this.powerCooldown = new double[powers.size()];
        this.tracker = new StatTracker(this, stats);
        Tower.attachRules(this);
        for (BattleHook hook : cfg.hooks()) hook.attach(this);
    }

    // =================================================================== commands

    /** Queues a player command; it runs at the start of the next {@link #processCommands()}. */
    public void submit(BattleCommand command) {
        pending.add(command);
    }

    /**
     * Executes queued commands at the current tick. Called by {@link #step()} and also by the UI
     * while paused, so building during a pause works. A replay executes the logged commands
     * at the same ticks, before the step of that tick, which reproduces this exactly.
     */
    public void processCommands() {
        while (!pending.isEmpty()) {
            BattleCommand c = pending.poll();
            if (execute(c)) log.add(new BattleCommand.Logged(tick, c));
        }
    }

    private boolean execute(BattleCommand c) {
        if (state == State.WON || state == State.LOST) return false;
        return switch (c) {
            case BattleCommand.Place p -> place(p.towerId(), p.x(), p.y());
            case BattleCommand.Upgrade u -> upgrade(towerById(u.towerId()));
            case BattleCommand.ChooseBranch b -> chooseBranch(towerById(b.towerId()), b.branchIndex());
            case BattleCommand.Sell s -> sell(towerById(s.towerId()));
            case BattleCommand.SetTarget t -> {
                Tower tw = towerById(t.towerId());
                if (tw == null) yield false;
                tw.targetMode = t.mode();
                yield true;
            }
            case BattleCommand.CastPower p -> castPower(p.slot(), p.x(), p.y());
            case BattleCommand.StartWave w -> startWave();
            case BattleCommand.ClearObstacle o -> clearObstacle(o.x(), o.y());
            case BattleCommand.Dev d -> dev(d);
        };
    }

    /** Developer actions; the battle is marked "dev" in its stats. */
    private boolean dev(BattleCommand.Dev d) {
        stats.set("dev", 1);
        switch (d.action()) {
            case "mana" -> mana = Math.max(0, mana + d.amount());
            case "hp" -> hp = Math.max(1, Math.min(maxHp, hp + d.amount()));
            case "invulnerable" -> devInvulnerable = !devInvulnerable;
            case "blueprint" -> {
                if (!content.hasTower(d.arg())) return reject("Unknown tower");
                devBlueprints.put(d.arg(), Math.max(0, d.amount()));
                recomputeTowers();
            }
            case "towerMul" -> {
                int colon = d.arg().indexOf(':');
                Tower t = colon < 0 ? null : towerById(Integer.parseInt(d.arg().substring(0, colon)));
                if (t == null) return reject("No tower");
                Stat stat = Stat.byKey(d.arg().substring(colon + 1));
                devTowerMods.computeIfAbsent(t.id, k -> new ArrayList<>()).add(new StatMod(stat, StatMod.Op.MUL, d.amount() / 100.0));
                recomputeTowers();
            }
            case "towerReset" -> {
                devTowerMods.remove(Integer.parseInt(d.arg()));
                recomputeTowers();
            }
            case "enemyHp" -> {
                Enemy target = null;
                for (Enemy e : enemies) if (e.alive && String.valueOf(e.id).equals(d.arg())) target = e;
                if (target == null) return reject("No enemy");
                if (d.amount() <= 0) {
                    target.hpFloor = 0;
                    target.invulnerable = 0;
                    target.shield = 0;
                    target.hp = 0;
                    kill(target, null);
                } else {
                    target.hp = Math.max(1, target.maxHp * d.amount() / 100.0);
                }
            }
            case "rocks" -> devRocksGone = map.devToggleRocks((x, y) -> grid[x][y] == null);
            case "spawn" -> {
                if (!content.hasEnemy(d.arg())) return reject("Unknown enemy");
                int wave = Math.max(0, Math.min(waves.size() - 1, wavesStarted - 1));
                List<WavePlan.Spawn> plan = waves.get(wave).spawns();
                double scale = plan.isEmpty() ? 1 : plan.get(0).hpScale();
                if (content.enemy(d.arg()).boss()) for (WavePlan.Spawn s : plan) if (content.enemy(s.enemyId()).boss()) scale = s.hpScale();
                spawn(content.enemy(d.arg()), Math.max(0, d.amount()), 0, List.of(), scale, wave);
            }
            case "clear", "win" -> {
                for (Enemy e : enemies) {
                    if (!e.alive) continue;
                    e.alive = false;
                    aliveByWave[e.wave]--;
                }
                for (ActiveWave aw : activeWaves) aw.next = aw.plan.spawns().size();
                if (d.action().equals("win")) {
                    for (int i = wavesStarted; i < waves.size(); i++) activeWaves.add(new ActiveWave(i, waves.get(i)));
                    for (ActiveWave aw : activeWaves) aw.next = aw.plan.spawns().size();
                    wavesStarted = waves.size();
                    state = State.WAVE;
                }
                checkWaves();
            }
            case "lose" -> {
                hp = 0;
                state = State.LOST;
            }
            default -> {
                return reject("Unknown dev action");
            }
        }
        return true;
    }

    public boolean devInvulnerable() { return devInvulnerable; }

    private boolean reject(String reason) {
        lastRejection = reason;
        return false;
    }

    private boolean castPower(int slot, double x, double y) {
        if (slot < 0 || slot >= powers.size()) return reject("No power in that slot");
        PowerDef p = powers.get(slot);
        if (powerCooldown[slot] > 0) return reject("Power is recharging");
        if (mana < p.manaCost()) return reject("Not enough mana");
        mana -= p.manaCost();
        powerCooldown[slot] = p.cooldown() * mods.powerCooldownMult();
        double px = p.targeted() ? x : BattleMap.COLS / 2.0, py = p.targeted() ? y : BattleMap.ROWS / 2.0;
        emit(new Fx(Fx.Type.POWER, px, py, px, py, p.radius(), p.color(), p.id()));
        bus.publish(new BattleEvents.PowerCast(p, px, py));
        Powers.cast(this, p, px, py);
        return true;
    }

    private boolean place(String towerId, int x, int y) {
        if (!cfg.blueprints().containsKey(towerId) && !devBlueprints.containsKey(towerId)) return reject("Blueprint not owned");
        TowerDef def = content.tower(towerId);
        String problem = placementProblem(def, x, y);
        if (problem != null) return reject(problem);
        int cost = buildCost(def);
        mana -= cost;
        if (freeTowersLeft > 0) freeTowersLeft--;
        Tower t = new Tower(nextTowerId++, def, x, y, map.tile(x, y) == BattleMap.Tile.RUNE, cost);
        towers.add(t);
        grid[x][y] = t;
        recomputeTowers();
        emit(Fx.at(Fx.Type.SPAWN, t.x(), t.y(), 0.6, def.color()));
        bus.publish(new BattleEvents.TowerBuilt(t));
        return true;
    }

    private boolean upgrade(Tower t) {
        if (t == null || t.isMaxLevel()) return reject("Already max level");
        int cost = upgradeCost(t);
        if (mana < cost) return reject("Not enough mana");
        mana -= cost;
        t.invested += cost;
        t.level++;
        recomputeTowers();
        emit(Fx.at(Fx.Type.SPAWN, t.x(), t.y(), 0.7, 0xF2C14E));
        bus.publish(new BattleEvents.TowerUpgraded(t));
        return true;
    }

    private boolean chooseBranch(Tower t, int index) {
        if (t == null || !t.isMaxLevel() || t.branch != null) return reject("Cannot specialize");
        if (index < 0 || index >= t.def.branches().size()) return reject("Invalid branch");
        int cost = branchCost(t, index);
        if (mana < cost) return reject("Not enough mana");
        mana -= cost;
        t.invested += cost;
        t.branch = t.def.branches().get(index);
        recomputeTowers();
        emit(Fx.at(Fx.Type.SPAWN, t.x(), t.y(), 0.9, 0xC56CF0));
        emit(Fx.text(t.x(), t.y() - 0.6, t.branch.name(), 0xF2C14E));
        bus.publish(new BattleEvents.TowerUpgraded(t));
        return true;
    }

    private boolean sell(Tower t) {
        if (t == null) return reject("No tower");
        int refund = sellValue(t);
        mana += refund;
        towers.remove(t);
        for (Projectile p : projectiles) if (p.source == t && p.mode != Projectile.Mode.SHOT) p.alive = false;
        stats.add("sold", 1);
        stats.add("damage.tower." + t.def.id(), Math.round(t.damageDealt));
        grid[t.cx][t.cy] = null;
        recomputeTowers();
        emit(Fx.text(t.x(), t.y() - 0.3, "+" + refund, 0x5AB0FF));
        bus.publish(new BattleEvents.TowerSold(t));
        return true;
    }

    private boolean clearObstacle(int x, int y) {
        String problem = clearProblem(x, y);
        if (problem != null) return reject(problem);
        int cost = clearCost();
        mana -= cost;
        map.clearRock(x, y);
        stats.add("rocks.cleared", 1);
        emit(Fx.at(Fx.Type.DEATH, x + 0.5, y + 0.6, 0.7, act.theme().rock()));
        emit(Fx.at(Fx.Type.SHOCKWAVE, x + 0.5, y + 0.6, 0.6, act.theme().rock()));
        emit(Fx.text(x + 0.5, y + 0.2, "-" + cost, 0x5AB0FF));
        return true;
    }

    /** Waves start one at a time: the next one only once the last one is beaten (no early calls). */
    private boolean startWave() {
        if (!canStartWave()) return reject("Wave still in progress");
        int index = wavesStarted++;
        activeWaves.add(new ActiveWave(index, waves.get(index)));
        state = State.WAVE;
        bus.publish(new BattleEvents.WaveStarted(index, false));
        return true;
    }

    // =================================================================== queries

    public String placementProblem(TowerDef def, int x, int y) {
        if (!map.buildable(x, y)) return "Can't build there";
        if (grid[x][y] != null) return "Tile occupied";
        if (typeFull(def)) return "Only " + maxPerType + " of each tower";
        if (mana < buildCost(def)) return "Not enough mana";
        return null;
    }

    /** How many towers of this type are standing. */
    public int countOf(TowerDef def) {
        int n = 0;
        for (Tower t : towers) if (t.def == def) n++;
        return n;
    }

    public boolean typeFull(TowerDef def) {
        return countOf(def) >= maxPerType;
    }

    /** Towers of one type that can stand at the same time. */
    public int maxPerType() {
        return maxPerType;
    }

    /** Share of its road a boss has walked when the screen starts warning about it. */
    public double bossWarning() {
        return bossWarning;
    }

    /** Why the rock at (x, y) cannot be cleared now, or null if it can. Runes and roads never can. */
    public String clearProblem(int x, int y) {
        if (!BattleMap.inBounds(x, y) || map.tile(x, y) != BattleMap.Tile.ROCK) return "Nothing to clear";
        if (mana < clearCost()) return "Not enough mana";
        return null;
    }

    /** Mana the next rock costs: more in later acts and for every rock already cleared in this battle. */
    public int clearCost() {
        double base = field.d("clearCost", 25) + field.d("clearCostPerAct", 15) * Math.max(0, act.act() - 1);
        return (int) Math.round(base * (1 + field.d("clearCostPerCleared", 0.25) * map.obstaclesCleared()) * mods.towerCostMult());
    }

    public int buildCost(TowerDef def) {
        if (freeTowersLeft > 0) return 0;
        return (int) Math.round(def.cost() * mods.towerCostMult());
    }

    public int upgradeCost(Tower t) {
        return (int) Math.round(t.def.upgrades().get(t.level - 1).cost() * mods.towerCostMult());
    }

    public int branchCost(Tower t, int index) {
        return (int) Math.round(t.def.branches().get(index).cost() * mods.towerCostMult());
    }

    /** Full refund before the first wave (free re-planning), partial afterwards. */
    public int sellValue(Tower t) {
        if (wavesStarted == 0) return t.invested;
        double pct = mods.sellRefund >= 0 ? mods.sellRefund : balance.sellRefund;
        return (int) Math.floor(t.invested * pct);
    }

    public boolean canStartWave() {
        return state == State.PREP && activeWaves.isEmpty() && wavesStarted < waves.size();
    }

    public List<WavePlan.Group> nextWavePreview() {
        return wavesStarted < waves.size() ? waves.get(wavesStarted).preview() : List.of();
    }

    public Tower towerAt(int x, int y) {
        return BattleMap.inBounds(x, y) ? grid[x][y] : null;
    }

    public Tower towerById(int id) {
        for (Tower t : towers) if (t.id == id) return t;
        return null;
    }

    public int blueprintTier(String towerId) {
        Integer dev = devBlueprints.get(towerId);
        return dev != null ? dev : cfg.blueprints().getOrDefault(towerId, 0);
    }

    /** Blueprints that can be built in this battle: the loadout, then any given through the dev panel. */
    public List<String> blueprintIds() {
        List<String> out = new ArrayList<>(cfg.blueprints().keySet());
        for (String id : devBlueprints.keySet()) if (!out.contains(id)) out.add(id);
        return out;
    }

    public boolean devRocksGone() {
        return devRocksGone;
    }

    /** One line of the dev damage log. */
    public record DamageEvent(long tick, String source, String target, int targetId, DamageType type, double dealt, boolean crit, boolean dot,
                              boolean blocked, boolean killed) {
    }

    /** Dev: starts (or stops) recording recent damage events. Never changes the simulation. */
    public void recordDamage(boolean on) {
        damageLog = on ? (damageLog != null ? damageLog : new ArrayDeque<>()) : null;
    }

    public List<DamageEvent> damageLog() {
        return damageLog == null ? List.of() : List.copyOf(damageLog);
    }

    private void logDamage(Hit h, double dealt, boolean blocked) {
        if (damageLog == null) return;
        String src = h.source != null ? h.source.def.name() + " #" + h.source.id : h.dot ? "status" : "power/relic";
        damageLog.addLast(new DamageEvent(tick, src, h.target.def.name(), h.target.id, h.type, dealt, h.crit, h.dot, blocked, !h.target.alive));
        while (damageLog.size() > 300) damageLog.removeFirst();
    }

    /**
     * Where a tower's stats come from, for the dev inspector: one {source, modifier} pair per stat change,
     * in the order they are applied (auras and timed boosts are applied on top and listed by the caller).
     */
    public List<String[]> statSources(Tower t) {
        List<String[]> out = new ArrayList<>();
        for (int i = 0; i < t.level - 1; i++) for (StatMod m : t.def.upgrades().get(i).mods()) out.add(new String[]{"Level " + (i + 2), m.describe()});
        if (t.branch != null) for (StatMod m : t.branch.mods()) out.add(new String[]{"Branch " + t.branch.name(), m.describe()});
        int tier = Math.min(blueprintTier(t.def.id()), balance.blueprintTiers.size());
        for (int k = 0; k < tier; k++) for (StatMod m : balance.blueprintTiers.get(k)) out.add(new String[]{"Blueprint Mk " + (k == 0 ? "II" : "III"), m.describe()});
        if (t.onRune) for (StatMod m : balance.runeTileMods) out.add(new String[]{"Rune tile", m.describe()});
        for (Modifiers.ScopedMod m : mods.towerMods) {
            if (m.tag() == null || t.def.hasTag(m.tag())) out.add(new String[]{"Relics/hero" + (m.tag() == null ? "" : " (" + m.tag() + ")"), m.mod().describe()});
        }
        for (StatMod m : synergies.modsFor(t.def)) out.add(new String[]{"Synergies", m.describe()});
        for (StatMod m : devTowerMods.getOrDefault(t.id, List.of())) out.add(new String[]{"Dev", m.describe()});
        return out;
    }

    /** Stats a tower of this type would have if built now (for tooltips). */
    public StatSheet previewStats(TowerDef def, boolean onRune) {
        return StatSheet.compute(def.base(), collectMods(def, 1, null, onRune));
    }

    /** Stats a standing tower would have one level higher, or with a branch when {@code branch} is not null. */
    public StatSheet previewUpgrade(Tower t, TowerDef.Branch branch) {
        int level = branch == null ? Math.min(t.level + 1, t.def.maxLevel()) : t.level;
        return StatSheet.compute(t.def.base(), collectMods(t.def, level, branch, t.onRune));
    }

    // =================================================================== simulation

    /** Advances the simulation by exactly one fixed tick. */
    public void step() {
        processCommands();
        if (state == State.WON || state == State.LOST) return;
        tick++;
        bus.publish(new BattleEvents.Tick(tick));
        if (state == State.WAVE) {
            // Only during waves, so waiting between waves cannot farm healing or mana.
            for (int i = 0; i < powerCooldown.length; i++) powerCooldown[i] = Math.max(0, powerCooldown[i] - DT);
            bountyTime = Math.max(0, bountyTime - DT);
        }
        updateWaves();
        updateAuras();
        for (int i = 0; i < enemies.size(); i++) enemies.get(i).update(this, DT);
        for (int i = 0; i < towers.size(); i++) towers.get(i).update(this, DT);
        for (int i = 0; i < projectiles.size(); i++) projectiles.get(i).update(this, DT);
        updateZones();
        enemies.removeIf(e -> !e.alive);
        projectiles.removeIf(p -> !p.alive);
        checkWaves();
    }

    private void updateZones() {
        int n = zones.size();
        List<Zone> expired = new ArrayList<>();
        for (int i = 0; i < n; i++) if (!zones.get(i).update(this, DT)) expired.add(zones.get(i));
        zones.removeAll(expired);
    }

    private void updateWaves() {
        for (int i = 0; i < activeWaves.size(); i++) {
            ActiveWave aw = activeWaves.get(i);
            aw.time += DT;
            List<WavePlan.Spawn> spawns = aw.plan.spawns();
            while (aw.next < spawns.size() && spawns.get(aw.next).time() <= aw.time) {
                WavePlan.Spawn s = spawns.get(aw.next++);
                List<AffixDef> affixes = new ArrayList<>();
                for (String a : s.affixes()) affixes.add(content.affix(a));
                spawn(content.enemy(s.enemyId()), s.lane(), 0, affixes, s.hpScale(), aw.index);
            }
        }
    }

    private void updateAuras() {
        for (Tower t : towers) {
            t.auraDamage = 0;
            t.auraSpeed = 0;
            t.auraRange = 0;
        }
        for (Tower s : towers) {
            if (!s.providesAura() || s.disabled > 0) continue;
            double r = s.stats.flag(Stat.GLOBAL_AURA) ? 100 : s.stats.get(Stat.RANGE), r2 = r * r;
            double grown = s.growth();
            double dmg = (s.stats.get(Stat.SUPPORT_DAMAGE) + s.stats.get(Stat.WEALTH) * Math.min(4, mana / 100.0)) * grown;
            double spd = s.stats.get(Stat.SUPPORT_SPEED) * grown, rng = s.stats.get(Stat.SUPPORT_RANGE);
            for (Tower t : towers) {
                if (t == s) continue;
                double dx = t.x() - s.x(), dy = t.y() - s.y();
                if (dx * dx + dy * dy <= r2) {
                    t.auraDamage += dmg;
                    t.auraSpeed += spd;
                    // Range does not stack, and aura towers keep their own radius.
                    if (!t.providesAura()) t.auraRange = Math.max(t.auraRange, rng);
                }
            }
        }
    }

    private void checkWaves() {
        for (ActiveWave aw : activeWaves) {
            if (!cleared[aw.index] && aw.doneSpawning() && aliveByWave[aw.index] <= 0) {
                cleared[aw.index] = true;
                wavesCleared++;
                int bonus = (int) Math.round((balance.waveClearMana + balance.waveClearManaPerWave * aw.index) * act.manaMult());
                mana += bonus;
                emit(Fx.text(map.baseX() + 0.5, map.baseY() - 0.4, "Wave " + (aw.index + 1) + " cleared  +" + bonus, 0x5AB0FF));
                bus.publish(new BattleEvents.WaveCleared(aw.index));
                waveClearedTowers();
            }
        }
        activeWaves.removeIf(aw -> cleared[aw.index]);
        if (state == State.LOST) return;
        if (activeWaves.isEmpty()) state = wavesStarted >= waves.size() ? State.WON : State.PREP;
    }

    /** Towers that grow, heal or pay interest when a wave ends. */
    private void waveClearedTowers() {
        for (Tower t : towers) {
            t.wavesGrown++;
            if (t.stats.get(Stat.GROWTH) > 0) emit(Fx.at(Fx.Type.HEAL, t.x(), t.y(), 0.9, t.def.color()));
            if (t.stats.get(Stat.REGROWTH) > 0) healFraction(t.stats.get(Stat.REGROWTH));
            int interest = (int) Math.min(t.stats.get(Stat.INTEREST_CAP), Math.floor(mana * t.stats.get(Stat.INTEREST)));
            if (interest > 0) {
                addMana(interest);
                emit(Fx.text(t.x(), t.y() - 0.5, "Interest +" + interest, 0xF2C14E));
            }
        }
    }

    /** For flyers {@code dist} is measured along the straight flight line and mapped onto the enemy's own route. */
    Enemy spawn(EnemyDef def, int lane, double dist, List<AffixDef> affixes, double hpScale, int wave) {
        return spawn(def, lane, null, dist, affixes, hpScale, wave);
    }

    /** @param route a flight route to share (a flyer born from a flyer), or null for the lane's road or a route of its own */
    private Enemy spawn(EnemyDef def, int lane, Lane route, double dist, List<AffixDef> affixes, double hpScale, int wave) {
        Enemy e = new Enemy(nextEnemyId++, def, affixes, wave, hpScale);
        int li = Math.max(0, Math.min(lane, map.laneCount() - 1));
        e.laneIndex = li;
        if (!def.flying()) {
            e.lane = map.groundLanes().get(li);
        } else if (route != null) {
            e.lane = route;
        } else {
            // Every flyer wavers along a route of its own, seeded by the battle seed and its id.
            e.lane = map.flightRoute(li, Rng.derive(cfg.seed(), "flight:" + e.id));
            dist *= e.lane.length() / map.airLanes().get(li).length();
        }
        double hpMult = 1, speedMult = 1, armorAdd = 0;
        for (AffixDef a : affixes) {
            hpMult *= a.hpMult();
            speedMult *= a.speedMult();
            armorAdd += a.armorAdd();
        }
        // Never zero: a form or copy with no HP would be immortal until hit and breaks HP fractions.
        e.maxHp = e.hp = Math.max(1, def.hp() * hpScale * hpMult);
        e.armor = def.armor() + armorAdd;
        e.baseSpeed = def.speed() * speedMult * Math.max(0.2, 1 + mods.enemySpeedPct) * (def.flying() ? flightSpeed : 1);
        e.currentSpeed = e.baseSpeed;
        e.setDist(dist);
        e.lane.positionAt(e.dist, scratch);
        e.x = scratch[0];
        e.y = scratch[1];
        for (EffectDef ad : def.abilities()) e.abilities.add(Abilities.create(ad));
        for (AffixDef a : affixes) for (EffectDef ad : a.abilities()) e.abilities.add(Abilities.create(ad));
        enemies.add(e);
        aliveByWave[wave]++;
        for (EnemyAbility ab : e.abilities) ab.onSpawn(this, e);
        bus.publish(new BattleEvents.EnemySpawned(e));
        return e;
    }

    /** Spawns minions at the parent's position; they belong to the parent's wave. */
    public void summon(Enemy parent, String enemyId, int count) {
        summon(parent, enemyId, count, 0);
    }

    /** @param ahead tiles in front of the parent where the first one lands (never right at the gate) */
    public void summon(Enemy parent, String enemyId, int count, double ahead) {
        EnemyDef def = content.enemy(enemyId);
        // A flyer born from a flyer keeps to the parent's route; distances are then measured along it.
        Lane shared = def.flying() && parent.flying() ? parent.lane : null;
        Lane line = shared != null ? shared : (def.flying() ? map.airLanes() : map.groundLanes()).get(parent.laneIndex);
        for (int i = 0; i < count; i++) {
            double d;
            if (def.flying() == parent.flying()) {
                d = parent.dist - 0.25 * i;
            } else if (def.flying()) {
                d = parent.progress() * line.length();
            } else {
                d = line.closestDistance(parent.x, parent.y) - 0.25 * i;
            }
            if (ahead > 0) d = Math.max(d, Math.min(d + ahead, line.length() - 3));
            // Released at the gate (a carrier killed on the doorstep): land a little before it, so it can still be stopped.
            d = Math.min(d, line.length() - (parent.sieging ? siegeTune.d("summonGap", 3) : summonGateGap));
            spawn(def, parent.laneIndex, shared, Math.max(0, d), List.of(), parent.scale, parent.wave);
        }
        emit(Fx.at(Fx.Type.SPAWN, parent.x, parent.y, 0.8, def.color()));
    }

    /**
     * Replaces a dying boss with another one on the same spot and wave. The new form is briefly
     * invulnerable so the transformation can be seen.
     */
    public Enemy transformBoss(Enemy from, String enemyId, double hpScale) {
        EnemyDef def = content.enemy(enemyId);
        Lane shared = def.flying() && from.flying() ? from.lane : null;
        Lane lane = shared != null ? shared : def.flying() ? map.airLanes().get(from.laneIndex) : map.groundLanes().get(from.laneIndex);
        double d = shared != null ? from.dist : def.flying() ? from.progress() * lane.length() : lane.closestDistance(from.x, from.y);
        Enemy into = spawn(def, from.laneIndex, shared, Math.max(0, d), from.affixes, from.scale * hpScale, from.wave);
        into.invulnerable = 2.5;
        into.form = from.form + 1;
        into.arrived = from.arrived;
        into.sieging = from.sieging;
        emit(new Fx(Fx.Type.TRANSFORM, into.x, into.y, into.x, into.y, 2, def.color(), def.name()));
        bus.publish(new BattleEvents.BossTransformed(from, into));
        return into;
    }

    void fireProjectile(Tower t, Enemy target) {
        double dmg = t.effectiveDamage();
        boolean crit = combatRng.chance(t.stats.get(Stat.CRIT_CHANCE));
        if (crit) dmg *= t.stats.get(Stat.CRIT_MULT);
        double speed = t.stats.get(Stat.PROJECTILE_SPEED);
        double tx = target.x, ty = target.y;
        if (!t.def.homing()) {
            // Lead the target: predict where it will be when the shell lands (2 refinements).
            double flight = Math.hypot(target.x - t.x(), target.y - t.y()) / speed;
            for (int i = 0; i < 2; i++) {
                target.predict(target.currentSpeed * flight, scratch);
                flight = Math.hypot(scratch[0] - t.x(), scratch[1] - t.y()) / speed;
            }
            tx = scratch[0];
            ty = scratch[1];
        }
        projectiles.add(new Projectile(t, target, dmg, crit, speed, t.stats.get(Stat.SPLASH), t.def.homing(), tx, ty));
    }

    void addProjectile(Projectile p) {
        projectiles.add(p);
    }

    /** Traps, bees or clouds of a tower that are still around. */
    int countProjectiles(Tower t) {
        int n = 0;
        for (Projectile p : projectiles) if (p.source == t && p.alive) n++;
        return n;
    }

    void throwSaw(Tower t, double angle) {
        boolean crit = combatRng.chance(t.stats.get(Stat.CRIT_CHANCE));
        double dmg = t.effectiveDamage() * (crit ? t.stats.get(Stat.CRIT_MULT) : 1);
        projectiles.add(Projectile.saw(t, angle, t.range() * 1.15, dmg, crit));
    }

    /** A random spot on the path in the tower's range, away from its other traps; null if there is no path. */
    double[] trapSpot(Tower t) {
        List<double[]> spots = new ArrayList<>(), free = new ArrayList<>();
        double r2 = t.range() * t.range();
        for (Lane lane : map.groundLanes()) {
            for (double d = 1; d < lane.length() - 0.5; d += 0.35) {
                lane.positionAt(d, scratch);
                double dx = scratch[0] - t.x(), dy = scratch[1] - t.y();
                if (dx * dx + dy * dy <= r2) spots.add(new double[]{scratch[0], scratch[1]});
            }
        }
        for (double[] s : spots) {
            boolean taken = false;
            for (Projectile p : projectiles) if (p.source == t && Math.hypot(p.x - s[0], p.y - s[1]) < 0.3) taken = true;
            if (!taken) free.add(s);
        }
        if (spots.isEmpty()) return null;
        return combatRng.pick(free.isEmpty() ? spots : free);
    }

    /** Instant hit (chain/pulse): rolls crit here. */
    void strike(Tower src, Enemy e, double dmg) {
        boolean crit = combatRng.chance(src.stats.get(Stat.CRIT_CHANCE));
        if (crit) dmg *= src.stats.get(Stat.CRIT_MULT);
        strike(src, e, dmg, crit, src.onHit);
    }

    void strike(Tower src, Enemy e, double dmg, boolean crit, List<OnHitDef> onHit) {
        strike(src, e, dmg, crit, onHit, src.stats.flag(Stat.EXPLOSIVE));
    }

    void strike(Tower src, Enemy e, double dmg, boolean crit, List<OnHitDef> onHit, boolean explosive) {
        if (!e.alive) return;
        dmg = src.beforeStrike(e, dmg);
        double hpPct = src.stats.get(Stat.HP_PCT);
        if (hpPct > 0) dmg += hpPct * e.maxHp * (e.boss() ? 0.2 : 1);
        Hit h = new Hit(src, e, src.def.damageType(), dmg);
        h.crit = crit;
        h.explosive = explosive;
        h.armorPen = src.stats.get(Stat.ARMOR_PEN);
        boolean landed = damage(h) > 0;
        if (landed) src.afterStrike(this, e, dmg, explosive);
        if (!e.alive) return;
        for (OnHitDef o : onHit) {
            if (o.chance() >= 1 || combatRng.chance(o.chance())) {
                applyStatus(e, o.status(), o.magnitude(), o.duration(), src);
            }
        }
        pushBack(e, src.stats.get(Stat.KNOCKBACK));
        // Only a hit that got through executes: a ward that lets this tower's burns in still stops its blows.
        if (landed && e.hpFraction() < src.stats.get(Stat.EXECUTE)) execute(e, src);
    }

    /**
     * The damage pipeline: relic multipliers (via the bus) → Shatter reaction → armor or
     * resistance → Vulnerable → shield → HP (respecting boss phase gates) → death.
     *
     * @return damage actually removed from shield + HP
     */
    public double damage(Hit h) {
        Enemy e = h.target;
        if (!e.alive) return 0;
        if (e.invulnerable > 0) {
            if (!h.dot && combatRng.chance(0.15)) emit(Fx.text(e.x, e.y - 0.5, "IMMUNE", 0xBBBBBB));
            return 0;
        }
        if (e.hidden > 0 && !h.dot) return 0;
        if (e.ward != null && !e.ward.lets(h)) {
            logDamage(h, 0, true);
            if (!h.dot && tick >= e.immuneShownUntil) {
                e.immuneShownUntil = tick + 45;
                emit(Fx.text(e.x, e.y - 0.5, "IMMUNE", 0xBBBBBB));
            }
            return 0;
        }
        for (EnemyAbility ab : e.abilities) ab.onHit(this, e, h);
        bus.publish(h);
        if (!e.alive) return 0; // a hook reacting to this hit already killed it
        double amt = h.amount * h.multiplier;
        if (!h.dot && h.type == DamageType.PHYSICAL && e.status.frozen()) {
            amt *= 2;
            e.status.clearFreeze();
            stats.add("shatters", 1);
            emit(Fx.at(Fx.Type.SHATTER, e.x, e.y, e.radius(), 0xBFF0FF));
            emit(Fx.text(e.x, e.y - 0.6, "SHATTER", 0xBFF0FF));
        }
        if (h.type == DamageType.PHYSICAL && !h.ignoreArmor) {
            double armor = Math.max(0, e.armor - e.status.armorReduction() - h.armorPen);
            amt = Math.max(amt * 0.25, amt - armor);
        }
        amt *= 1 - e.resistance(h.type);
        amt *= 1 + e.status.vulnerability();
        if (amt <= 0) return 0;

        double absorbed = 0;
        if (e.shield > 0) {
            absorbed = Math.min(e.shield, amt);
            e.shield -= absorbed;
            amt -= absorbed;
        }
        e.timeSinceHit = 0;
        double before = e.hp;
        e.hp -= amt;
        if (e.hpFloor > 0 && e.hp < e.hpFloor) e.hp = e.hpFloor;
        double dealt = (before - Math.max(0, e.hp)) + absorbed;
        totalDamage += dealt;
        if (h.source != null) h.source.damageDealt += dealt;
        tracker.damage(h, dealt);
        emit(new Fx(h.crit ? Fx.Type.CRIT : Fx.Type.HIT, e.x, e.y, e.x, e.y, dealt,
                h.type.color, h.dot ? "dot" : null));
        if (e.hp <= 0) kill(e, h.source);
        logDamage(h, dealt, false);
        return dealt;
    }

    public void applyStatus(Enemy e, StatusType type, double magnitude, double duration, Tower source) {
        if (!e.alive) return;
        double res = e.statusResistance(type);
        if (res >= 1) return;
        double f = 1 - res;
        double mag = type == StatusType.FREEZE ? magnitude : magnitude * f;
        e.status.apply(type, mag, duration * f, source, caps);
    }

    private void kill(Enemy e, Tower killer) {
        for (EnemyAbility ab : e.abilities) {
            if (ab.preventDeath(this, e)) return;
        }
        e.alive = false;
        e.hp = 0;
        aliveByWave[e.wave]--;
        kills++;
        if (e.elite()) elitesKilled++;
        if (e.boss()) bossKilled = true;
        if (killer != null) killer.kills++;
        int reward = killMana(e) + mods.killMana;
        if (bountyTime > 0) reward += bountyMana;
        if (e.barren) reward = 0;
        if (reward > 0) mana += reward;
        emit(Fx.at(Fx.Type.DEATH, e.x, e.y, e.radius(), e.def.color()));
        if (reward > 0) emit(Fx.at(Fx.Type.MANA, e.x, e.y, reward, 0x5AB0FF));
        bus.publish(new BattleEvents.EnemyKilled(e, killer));
        for (EnemyAbility ab : e.abilities) ab.onDeath(this, e);
        for (int i = 0; i < enemies.size(); i++) {
            Enemy o = enemies.get(i);
            if (o.alive && o != e) for (EnemyAbility ab : o.abilities) ab.onAllyDeath(this, o, e);
        }
        for (Tower t : towers) {
            if (t.stats.get(Stat.SOULS) <= 0 || t.souls >= t.stats.get(Stat.SOUL_CAP)) continue;
            if (Math.hypot(e.x - t.x(), e.y - t.y()) <= t.range() + 0.5) {
                t.souls++;
                emit(Fx.line(Fx.Type.BLINK, e.x, e.y, t.x(), t.y(), t.def.color()));
            }
        }
        if (killer != null) rewardKiller(e, killer);
    }

    /**
     * Mana a kill pays before relic bonuses. It thins out in later acts, while a lot of mana sits unspent and once a
     * battle has seen very many kills, so a player who is winning big does not float thousands of mana; fractions carry over.
     */
    private int killMana(Enemy e) {
        double base = e.def.mana() * (e.elite() ? 2 : 1) * act.manaMult() * manaTune.at("actMult", act.act() - 1, 1, 0.9, 0.8, 0.72, 0.66, 0.62);
        double free = manaTune.d("freeKills", 140), half = manaTune.d("halfKills", 160);
        double f = kills <= free ? 1 : Math.max(manaTune.d("minMult", 0.6), 1 / (1 + (kills - free) / half));
        double hoard = manaTune.d("hoard", 350) * act.manaMult();
        if (mana > hoard) f *= Math.max(manaTune.d("hoardMin", 0.25), hoard / mana);
        killManaCarry += base * f;
        int whole = (int) Math.floor(killManaCarry + 1e-9);
        killManaCarry -= whole;
        return whole;
    }

    /** Leech heals the base; corpse explosions can chain because their kills count as the tower's. */
    private void rewardKiller(Enemy e, Tower killer) {
        if (killer.stats.get(Stat.LEECH) > 0) healFraction(killer.stats.get(Stat.LEECH));
        double blast = killer.stats.get(Stat.KILL_BLAST);
        if (blast <= 0) return;
        emit(Fx.at(Fx.Type.EXPLOSION, e.x, e.y, 1.2, killer.def.color()));
        for (Enemy o : targeting.inRadius(e.x, e.y, 1.2, killer.hitsAir() ? 2 : 0, enemies)) {
            damage(Hit.explosion(killer, o, killer.def.damageType(), blast * e.maxHp));
        }
    }

    /**
     * An enemy reached the base. A boss does not get in or go round again: it deals its arrival damage once,
     * then stays at the castle and hammers it ({@link #siege}) until it dies or the castle falls.
     */
    void leak(Enemy e) {
        if (!e.alive) return;
        if (e.boss() && e.arrived) {
            e.sieging = true;
            moveTo(e, e.lane.length());
            return;
        }
        leaks++;
        noteUnanswered(e);
        int dmg = Math.max(1, e.def.leak() + (e.elite() ? 1 : 0) + mods.leakDamage);
        BattleEvents.EnemyLeaked ev = new BattleEvents.EnemyLeaked(e, dmg, false);
        bus.publish(ev);
        if (baseShield > 0 && ev.damage > 0 && !e.boss()) {
            baseShield--;
            ev.damage = 0;
            emit(Fx.text(e.x, e.y - 0.5, "SHIELDED", 0x8FC8FF));
        }
        bus.publish(new BattleEvents.LeakResolved(ev));
        if (devInvulnerable) ev.damage = 0;
        hp = Math.max(0, hp - ev.damage);
        emit(Fx.at(Fx.Type.LEAK, e.x, e.y, ev.damage, 0xE05561));
        for (EnemyAbility ab : e.abilities) ab.onLeak(this, e);
        if (e.boss() && e.alive) {
            e.arrived = true;
            e.sieging = true;
            moveTo(e, e.lane.length());
            stats.add("boss.sieges", 1);
            emit(Fx.text(e.x - 0.5, e.y - 0.9, e.def.name() + " lays siege!", 0xE05561));
        } else if (e.alive) {
            e.alive = false;
            e.leaked = true;
            aliveByWave[e.wave]--;
        }
        if (hp <= 0) state = State.LOST;
    }

    /** Castle HP per second a boss at the gate deals: grows with the act and with every form it took. */
    public double siegeDps(Enemy e) {
        double base = siegeTune.d("dps", 1.2) + siegeTune.d("perAct", 0.6) * Math.max(0, act.act() - 1);
        return base * (1 + siegeTune.d("perForm", 0.35) * e.form) * (e.elite() ? siegeTune.d("elite", 1.25) : 1) * (1 + mods.leakDamage * 0.25);
    }

    /** One tick of a boss hammering the castle. Frozen, held or rooted bosses do nothing; a revive can still survive the last blow. */
    void siege(Enemy e, double dt) {
        if (state != State.WAVE || e.rooted > 0 || e.status.speedFactor() <= 0 || e.invulnerable > 0) return;
        e.siegeCarry += siegeDps(e) * dt;
        int whole = (int) Math.floor(e.siegeCarry);
        if (whole <= 0) return;
        e.siegeCarry -= whole;
        if (devInvulnerable) return;
        stats.add("boss.siege.damage", whole);
        if (whole >= hp) {
            BattleEvents.EnemyLeaked ev = new BattleEvents.EnemyLeaked(e, whole, true);
            bus.publish(new BattleEvents.LeakResolved(ev));
            whole = ev.survived() ? ev.damage : hp;
        }
        hp = Math.max(0, hp - whole);
        if (whole > 0) emit(Fx.at(Fx.Type.LEAK, map.baseX() + 0.5, map.baseY() + 0.4, whole, 0xE05561));
        if (hp <= 0) state = State.LOST;
    }

    /** Enemy types that walked in because nothing standing could hurt them, for the side alert. Cleared with the battle. */
    public record Unanswered(EnemyDef def, String reason, int count) {
    }

    public List<Unanswered> unanswered() {
        return List.copyOf(unanswered.values());
    }

    private void noteUnanswered(Enemy e) {
        if (e.boss()) return;
        String reason = null;
        if (e.flying()) {
            boolean air = false;
            for (Tower t : towers) air |= t.hitsAir() && t.stats.get(Stat.DAMAGE) > 0;
            if (!air) reason = "air";
        }
        if (reason == null && e.ward != null) {
            boolean any = false;
            for (Tower t : towers) any |= t.stats.get(Stat.DAMAGE) > 0 && e.ward.vulnerableTo(t, e) && (!e.flying() || t.hitsAir());
            if (!any) reason = "ward";
        }
        if (reason == null) return;
        String key = e.def.id() + ":" + reason;
        Unanswered u = unanswered.get(key);
        unanswered.put(key, new Unanswered(e.def, reason, u == null ? 1 : u.count() + 1));
    }

    // =================================================================== powers & crowd control

    public void addZone(Zone zone) {
        zones.add(zone);
    }

    /** Throws an enemy back along its lane. Bosses resist, and every push makes the next one weaker. */
    public void pushBack(Enemy e, double tiles) {
        if (!e.alive || e.invulnerable > 0 || tiles <= 0) return;
        double t = tiles * (e.boss() ? 0.2 : 1) / (1 + e.status.displaced / 4);
        double before = e.dist;
        moveTo(e, e.dist - t);
        e.status.displaced += before - e.dist;
    }

    /** Drags an enemy along its lane towards the nearby lane point closest to (x, y), at most {@code tiles}. */
    public void dragTowards(Enemy e, double x, double y, double tiles) {
        if (!e.alive || e.invulnerable > 0) return;
        double best = e.dist, bestD2 = Double.MAX_VALUE;
        for (int i = -12; i <= 12; i++) {
            double d = e.dist + i * 0.25;
            if (d < 0 || d > e.lane.length() - 0.5) continue;
            e.lane.positionAt(d, scratch);
            double d2 = (scratch[0] - x) * (scratch[0] - x) + (scratch[1] - y) * (scratch[1] - y);
            if (d2 < bestD2 - 1e-9) {
                bestD2 = d2;
                best = d;
            }
        }
        if (best < e.dist) pushBack(e, Math.min(tiles, e.dist - best));
        else moveTo(e, e.dist + Math.min(tiles * (e.boss() ? 0.2 : 0.5), best - e.dist));
    }

    private void moveTo(Enemy e, double dist) {
        e.setDist(dist);
        e.lane.positionAt(e.dist, scratch);
        e.x = scratch[0];
        e.y = scratch[1];
    }

    /** Stops an enemy in time, ignoring status resistances (bosses: about a third as long). */
    public void hold(Enemy e, double seconds) {
        if (e.alive) e.status.holdTime = Math.max(e.status.holdTime, seconds * (e.boss() ? 0.35 : 1));
    }

    /** Kills a non-boss enemy outright (death abilities still work). Returns false if it is immune or warded. */
    public boolean execute(Enemy e, Tower source) {
        if (!e.alive || e.boss() || e.invulnerable > 0 || e.hidden > 0 || e.hpFloor > 0) return false;
        if (e.ward != null && (source == null || !e.canBeHurtBy(source))) return false;
        double dealt = e.hp + e.shield;
        totalDamage += dealt;
        if (source != null) source.damageDealt += dealt;
        e.shield = 0;
        emit(Fx.text(e.x, e.y - 0.6, "EXECUTED", 0xE05561));
        kill(e, source);
        return true;
    }

    /** The next {@code charges} leaks deal no damage (bosses walk right through). */
    public void addBaseShield(int charges) {
        baseShield += Math.max(0, charges);
    }

    /** Every kill pays {@code mana} more for a while. */
    public void addBounty(int mana, double seconds) {
        bountyMana = bountyTime > 0 ? Math.max(bountyMana, mana) : mana;
        bountyTime = Math.max(bountyTime, seconds);
    }

    /** Heals fractions of HP: they add up until a whole point is healed. */
    void healFraction(double amount) {
        healCarry += amount;
        int whole = (int) Math.floor(healCarry + 1e-9);
        if (whole <= 0) return;
        healCarry -= whole;
        if (hp >= maxHp) return;
        healBase(whole);
        emit(Fx.text(map.baseX() + 0.5, map.baseY() - 0.2, "+" + whole + " HP", 0x6AD182));
    }

    public void disableTower(Tower t, double duration) {
        t.disabled = Math.max(t.disabled, duration);
    }

    public void addMana(int amount) {
        mana = Math.max(0, mana + amount);
        if (amount > 0) stats.add("mana.bonus", amount);
    }

    public void emit(Fx fx) {
        fxSink.accept(fx);
    }

    // =================================================================== stat computation

    private void recomputeTowers() {
        synergies.recompute(towers);
        for (Tower t : towers) computeStats(t);
    }

    private List<StatMod> collectMods(TowerDef def, int level, TowerDef.Branch branch, boolean onRune) {
        List<StatMod> m = new ArrayList<>();
        for (int i = 0; i < level - 1; i++) m.addAll(def.upgrades().get(i).mods());
        if (branch != null) m.addAll(branch.mods());
        int tier = Math.min(blueprintTier(def.id()), balance.blueprintTiers.size());
        for (int k = 0; k < tier; k++) m.addAll(balance.blueprintTiers.get(k));
        if (onRune) m.addAll(balance.runeTileMods);
        m.addAll(mods.towerModsFor(def));
        m.addAll(synergies.modsFor(def));
        return m;
    }

    private void computeStats(Tower t) {
        List<StatMod> all = collectMods(t.def, t.level, t.branch, t.onRune);
        List<StatMod> dev = devTowerMods.get(t.id);
        if (dev != null) all.addAll(dev);
        t.stats = StatSheet.compute(t.def.base(), all);
        List<OnHitDef> raw = new ArrayList<>(t.def.onHit());
        if (t.branch != null) raw.addAll(t.branch.onHit());
        double power = t.stats.get(Stat.STATUS_POWER);
        double duration = t.stats.get(Stat.STATUS_DURATION);
        double chance = t.stats.get(Stat.STATUS_CHANCE);
        List<OnHitDef> out = new ArrayList<>(raw.size());
        for (OnHitDef o : raw) {
            double c = o.chance() < 1 ? Math.min(1, o.chance() + chance) : 1;
            out.add(new OnHitDef(o.status(), o.magnitude() * power, o.duration() * duration, c));
        }
        t.onHit = List.copyOf(out);
    }

    // =================================================================== results & verification

    public BattleResult result() {
        if (!statsFinished) {
            statsFinished = true;
            for (Tower t : towers) stats.add("damage.tower." + t.def.id(), Math.round(t.damageDealt));
            tracker.finish(this, state == State.WON);
        }
        return new BattleResult(state == State.WON, hp, kills, leaks, totalDamage, elitesKilled, bossKilled,
                wavesCleared, tick, stats);
    }

    /** Hash of the observable simulation state; equal hashes after a replay prove determinism. */
    public long stateHash() {
        long h = 0x84222325CBF29CE4L;
        h = mixIn(h, tick);
        h = mixIn(h, mana);
        h = mixIn(h, hp);
        h = mixIn(h, state.ordinal());
        h = mixIn(h, kills);
        h = mixIn(h, Double.doubleToLongBits(totalDamage));
        for (Enemy e : enemies) {
            h = mixIn(h, e.id);
            h = mixIn(h, Double.doubleToLongBits(e.hp));
            h = mixIn(h, Double.doubleToLongBits(e.dist));
        }
        for (Tower t : towers) {
            h = mixIn(h, t.id);
            h = mixIn(h, t.level);
            h = mixIn(h, Double.doubleToLongBits(t.damageDealt));
        }
        return h;
    }

    private static long mixIn(long h, long v) {
        return Rng.mix(h ^ (v + 0x9E3779B97F4A7C15L + (h << 6) + (h >>> 2)));
    }

    // =================================================================== accessors

    public Content content() { return content; }
    public BattleConfig config() { return cfg; }
    public ActDef act() { return act; }
    public EncounterKind kind() { return cfg.kind(); }
    public BattleMap map() { return map; }
    public Arsenal arsenal() { return arsenal; }
    /** Kinds of damage the standing towers deal. */
    public List<Ward.Source> standingSources() { return Arsenal.standing(towers); }
    public State state() { return state; }
    public long tick() { return tick; }
    public double time() { return tick * DT; }
    public int mana() { return mana; }
    public int hp() { return hp; }
    public int maxHp() { return maxHp; }
    public int wavesStarted() { return wavesStarted; }
    public int wavesCleared() { return wavesCleared; }
    public int totalWaves() { return waves.size(); }
    public List<WavePlan> waves() { return waves; }
    public List<Enemy> enemies() { return enemiesView; }
    public List<Tower> towers() { return towersView; }
    public List<Projectile> projectiles() { return projectilesView; }
    public Synergies synergies() { return synergies; }
    public EventBus bus() { return bus; }
    public Targeting targeting() { return targeting; }
    public Rng combatRng() { return combatRng; }
    public Modifiers mods() { return mods; }
    public List<BattleCommand.Logged> commandLog() { return Collections.unmodifiableList(log); }
    public List<PowerDef> powers() { return powers; }
    public double powerCooldown(int slot) { return powerCooldown[slot]; }
    public Stats stats() { return stats; }
    /** Lasting areas from powers and towers, oldest first (radius 0 = invisible timer). */
    public List<Zone> zones() { return zonesView; }
    /** Leaks the base shield will still absorb. */
    public int baseShield() { return baseShield; }
    public double bountyTime() { return bountyTime; }
    /** Heals the base (never above max HP). */
    public void healBase(int amount) { hp = Math.min(maxHp, hp + Math.max(0, amount)); }
    /** Damages the base without ever killing it (self-harm effects). */
    public void hurtBase(int amount) { hp = Math.max(Math.min(hp, 1), hp - Math.max(0, amount)); }
    public int freeTowersLeft() { return freeTowersLeft; }
    public void addFreeTowers(int count) { freeTowersLeft += count; }
    /** Takes seconds off every power's recharge. */
    public void rechargePowers(double seconds) {
        for (int i = 0; i < powerCooldown.length; i++) powerCooldown[i] = Math.max(0, powerCooldown[i] - seconds);
    }
    public String lastRejection() { return lastRejection; }
    public void clearRejection() { lastRejection = null; }

    public void setFxSink(Consumer<Fx> sink) {
        this.fxSink = sink == null ? f -> { } : sink;
    }
}
