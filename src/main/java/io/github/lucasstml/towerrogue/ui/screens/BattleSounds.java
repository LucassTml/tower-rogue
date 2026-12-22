package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.audio.Audio;
import io.github.lucasstml.towerrogue.audio.Sfx;
import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.BattleCommand;
import io.github.lucasstml.towerrogue.battle.Enemy;
import io.github.lucasstml.towerrogue.battle.Fx;
import io.github.lucasstml.towerrogue.content.EncounterKind;
import io.github.lucasstml.towerrogue.content.TowerDef;

import java.util.HashMap;
import java.util.Map;

/** Turns what happens in a battle into sound and steers how full the music plays. */
final class BattleSounds {
    private final Battle battle;
    private final boolean lastStretch;
    /** Muzzle flashes only carry the tower's colour, which is enough to pick a shot sound. */
    private final Map<Integer, Sfx> shots = new HashMap<>();
    private int cleared;
    private long bossKills;
    private boolean transformed, ended, bossAlive;

    /** @param lastStretch act 4 and deeper, or the final act: bosses get the heavier theme */
    BattleSounds(Battle battle, boolean lastStretch) {
        this.battle = battle;
        this.lastStretch = lastStretch;
        for (String id : battle.config().blueprints().keySet()) {
            TowerDef d = battle.content().tower(id);
            shots.put(d.color(), shot(d));
        }
    }

    private static Sfx shot(TowerDef d) {
        return switch (d.damageType()) {
            case FIRE -> Sfx.SHOT_FIRE;
            case FROST -> Sfx.SHOT_FROST;
            case POISON -> Sfx.SHOT_POISON;
            case ARCANE -> Sfx.SHOT_ARCANE;
            case PHYSICAL -> d.hasTag("siege") ? Sfx.SHOT_CANNON : Sfx.SHOT_BOW;
        };
    }

    Audio.Scene scene() {
        if (!bossAlive) return Audio.Scene.BATTLE;
        if (transformed) return lastStretch ? Audio.Scene.LAST_FORM : Audio.Scene.BOSS_FORM; // second form, own tune
        return lastStretch ? Audio.Scene.LAST_BOSS : Audio.Scene.BOSS;
    }

    void accept(Fx f) {
        switch (f.type()) {
            case HIT -> {
                if (f.text() == null) Audio.play(Sfx.HIT);
            }
            case CRIT -> Audio.play(Sfx.CRIT);
            // bigger enemies die lower
            case DEATH -> Audio.play(Sfx.DEATH, Math.max(0.5, Math.min(1.5, 0.28 / Math.max(0.1, f.value()))), 1);
            case CHAIN -> Audio.play(Sfx.ZAP);
            case PULSE -> Audio.play(Sfx.PULSE);
            case EXPLOSION -> Audio.play(Sfx.EXPLOSION, Math.max(0.6, Math.min(1.3, 1.2 / Math.max(0.6, f.value()))), 1);
            case LEAK -> Audio.play(Sfx.LEAK);
            case SHOCKWAVE -> Audio.play(Sfx.SHOCKWAVE);
            case PHASE -> Audio.play(Sfx.BOSS_PHASE);
            case SHATTER -> Audio.play(Sfx.SHATTER);
            case HEAL -> Audio.play(Sfx.HEAL);
            case BLINK -> Audio.play(Sfx.BLINK);
            case MUZZLE -> Audio.play(shots.getOrDefault(f.color(), Sfx.SHOT_BOW));
            case BEAM -> Audio.play(Sfx.BEAM, 0.8 + f.value() * 0.6, 1);
            case CONE -> Audio.play(Sfx.SHOT_CANNON, 1.3, 0.9);
            case POWER -> Audio.play(power(f.text() == null ? "" : f.text()));
            case TRANSFORM -> {
                transformed = true;
                Audio.play(Sfx.BOSS_TRANSFORM);
            }
            case TEXT, MANA, SPAWN -> { }
        }
    }

    private static Sfx power(String id) {
        return switch (id) {
            case "meteor", "inferno", "armageddon", "earthquake" -> Sfx.POWER_FIRE;
            case "frostnova", "timestop" -> Sfx.POWER_ICE;
            case "chainbolt", "starfall", "arrowrain" -> Sfx.POWER_STORM;
            case "blackhole", "banish", "reap", "hex", "venomcloud" -> Sfx.POWER_VOID;
            default -> Sfx.POWER_GOOD;
        };
    }

    void command(BattleCommand c, boolean accepted) {
        if (!accepted) {
            Audio.play(Sfx.ERROR);
            return;
        }
        switch (c) {
            case BattleCommand.Place p -> Audio.play(Sfx.BUILD);
            case BattleCommand.Upgrade u -> Audio.play(Sfx.UPGRADE);
            case BattleCommand.ChooseBranch b -> Audio.play(Sfx.SPECIALIZE);
            case BattleCommand.Sell s -> Audio.play(Sfx.SELL);
            case BattleCommand.SetTarget t -> Audio.play(Sfx.CLICK);
            case BattleCommand.StartWave w -> Audio.play(Sfx.WAVE_START);
            case BattleCommand.ClearObstacle o -> Audio.play(Sfx.SELL);
            case BattleCommand.CastPower p -> { }
            case BattleCommand.Dev d -> Audio.play(Sfx.CLICK);
        }
    }

    void update() {
        Battle.State state = battle.state();
        Audio.intensity(state == Battle.State.WAVE ? 1 : 0.15);
        bossAlive = false;
        for (Enemy e : battle.enemies()) if (e.alive && e.boss()) bossAlive = true;
        long kills = battle.stats().get("kills.boss");
        if (kills > bossKills && !transformed) Audio.play(Sfx.BOSS_DEATH);
        bossKills = kills;
        transformed = false;
        boolean over = state == Battle.State.WON || state == Battle.State.LOST;
        if (battle.wavesCleared() > cleared && !over) Audio.play(Sfx.WAVE_CLEAR);
        cleared = battle.wavesCleared();
        if (over && !ended) {
            ended = true;
            if (state == Battle.State.LOST) Audio.play(Sfx.DEFEAT);
            else if (battle.kind() == EncounterKind.BOSS) Audio.play(Sfx.VICTORY, 1, 1);
            else Audio.play(Sfx.VICTORY, 1.12, 0.7);
        }
    }
}
