package io.github.lucasstml.towerrogue.relic;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.BattleEvents;
import io.github.lucasstml.towerrogue.battle.BattleHook;
import io.github.lucasstml.towerrogue.battle.Enemy;
import io.github.lucasstml.towerrogue.battle.Fx;
import io.github.lucasstml.towerrogue.battle.Hit;
import io.github.lucasstml.towerrogue.battle.Tower;
import io.github.lucasstml.towerrogue.content.ContentException;
import io.github.lucasstml.towerrogue.content.DamageType;
import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/**
 * The {@code "on"} effect: when a trigger fires (and passes the filters), run some actions. All
 * state lives in the instance, and one instance serves one battle. While its actions run it ignores
 * further triggers, so "kills explode" style relics cannot recurse into themselves forever.
 */
final class Reaction implements BattleHook {
    private final String trigger;
    private final String tag;
    private final DamageType damageType;
    private final Predicate<Enemy> target;
    private final Predicate<Battle> when;
    private final int every, max;
    private final double chance, cooldown, seconds, threshold;
    private final boolean chain;
    private final String text;
    private final List<BattleAction> actions;

    private Battle battle;
    private int count, fired, depth;
    private double clock;
    private long readyAt;
    private final List<BattleAction.Ctx> queue = new ArrayList<>();

    Reaction(JsonObject p) {
        trigger = p.getString("trigger");
        tag = p.getString("tag", null);
        String type = p.getString("damageType", null);
        damageType = type == null ? null : DamageType.valueOf(type.toUpperCase(Locale.ROOT));
        threshold = p.getDouble("threshold", 0.25);
        target = p.has("target") ? Conditions.enemy(p.getString("target"), threshold) : null;
        when = Conditions.battle(p.getString("when", "always"), p.getDouble("whenThreshold", 0.5));
        every = Math.max(1, p.getInt("every", 1));
        max = p.getInt("max", Integer.MAX_VALUE);
        chance = p.getDouble("chance", 1);
        cooldown = p.getDouble("cooldown", 0);
        seconds = p.getDouble("seconds", 10);
        chain = p.getBool("chain", false);
        text = p.getString("text", null);
        actions = BattleActions.createAll(p);
        switch (trigger) {
            case "kill", "leak", "spawn", "hit", "crit", "shatter", "transform", "waveStart", "earlyCall", "waveClear", "victory",
                 "battleStart", "build", "sell", "upgrade", "cast", "time", "lowHp" -> { }
            default -> throw new ContentException("unknown trigger '" + trigger + "'");
        }
    }

    @Override
    public void attach(Battle b) {
        battle = b;
        for (BattleAction a : actions) a.attach(b);
        double bx = b.map().baseX() + 0.5, by = b.map().baseY() + 0.5;
        switch (trigger) {
            case "kill" -> b.bus().subscribe(BattleEvents.EnemyKilled.class, e -> enemy(e.enemy(), e.killer(), e.enemy().maxHp));
            case "leak" -> b.bus().subscribe(BattleEvents.EnemyLeaked.class, e -> enemy(e.enemy, null, e.damage));
            case "spawn" -> b.bus().subscribe(BattleEvents.EnemySpawned.class, e -> enemy(e.enemy(), null, e.enemy().maxHp));
            case "transform" -> b.bus().subscribe(BattleEvents.BossTransformed.class, e -> enemy(e.into(), null, e.into().maxHp));
            case "hit", "crit", "shatter" -> b.bus().subscribe(Hit.class, h -> {
                if (h.source == null || h.dot) return;
                if (trigger.equals("crit") && !h.crit) return;
                if (trigger.equals("shatter") && !(h.type == DamageType.PHYSICAL && h.target.status.frozen())) return;
                if (damageType != null && h.type != damageType) return;
                enemy(h.target, h.source, h.amount);
            });
            case "waveStart" -> b.bus().subscribe(BattleEvents.WaveStarted.class, e -> fire(null, null, bx, by, 0));
            case "earlyCall" -> b.bus().subscribe(BattleEvents.WaveStarted.class, e -> {
                if (e.early()) fire(null, null, bx, by, 0);
            });
            case "waveClear" -> b.bus().subscribe(BattleEvents.WaveCleared.class, e -> fire(null, null, bx, by, 0));
            case "victory" -> b.bus().subscribe(BattleEvents.WaveCleared.class, e -> {
                if (b.hp() > 0 && b.wavesCleared() >= b.totalWaves()) fire(null, null, bx, by, 0);
            });
            case "battleStart" -> b.bus().subscribe(BattleEvents.Tick.class, e -> {
                if (count == 0) fire(null, null, bx, by, 0);
            });
            case "build" -> b.bus().subscribe(BattleEvents.TowerBuilt.class, e -> tower(e.tower()));
            case "sell" -> b.bus().subscribe(BattleEvents.TowerSold.class, e -> {
                // Selling before the first wave is a free re-plan and must not be farmed.
                if (b.wavesStarted() > 0) tower(e.tower());
            });
            case "upgrade" -> b.bus().subscribe(BattleEvents.TowerUpgraded.class, e -> tower(e.tower()));
            case "cast" -> b.bus().subscribe(BattleEvents.PowerCast.class, e -> fire(null, null, e.x(), e.y(), e.power().manaCost()));
            case "lowHp" -> b.bus().subscribe(BattleEvents.Tick.class, e -> {
                if (count == 0 && b.hp() <= threshold * b.maxHp()) fire(null, null, bx, by, 0);
            });
            case "time" -> b.bus().subscribe(BattleEvents.Tick.class, e -> {
                if (b.enemies().isEmpty()) return;
                clock += Battle.DT;
                if (clock < seconds) return;
                clock = 0;
                Enemy subject = b.combatRng().pick(b.enemies());
                fire(subject, null, subject.x, subject.y, subject.maxHp);
            });
            default -> throw new IllegalStateException(trigger);
        }
    }

    private void enemy(Enemy e, Tower source, double amount) {
        if (target != null && !target.test(e)) return;
        if (tag != null && (source == null || !source.def.hasTag(tag))) return;
        fire(e, source, e.x, e.y, amount);
    }

    private void tower(Tower t) {
        if (tag == null || t.def.hasTag(tag)) fire(null, t, t.x(), t.y(), t.invested());
    }

    private void fire(Enemy e, Tower t, double x, double y, double amount) {
        if (depth > 0 && !chain) return;
        if (fired >= max || battle.tick() < readyAt || !when.test(battle)) return;
        if (++count % every != 0) return;
        if (chance < 1 && !battle.combatRng().chance(chance)) return;
        fired++;
        if (cooldown > 0) readyAt = battle.tick() + Math.round(cooldown / Battle.DT);
        queue.add(new BattleAction.Ctx(battle, e, t, x, y, amount));
        if (depth > 0) return; // chained triggers run one after the other instead of nesting
        depth++;
        while (!queue.isEmpty()) {
            BattleAction.Ctx c = queue.remove(0);
            if (text != null) battle.emit(Fx.text(c.x(), c.y() - 0.9, text, 0xF2C14E));
            for (BattleAction a : actions) a.run(c);
        }
        depth--;
    }
}
