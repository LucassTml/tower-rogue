package io.github.lucasstml.towerrogue.relic;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.BattleEvents;
import io.github.lucasstml.towerrogue.battle.Tower;

import java.util.HashMap;
import java.util.Map;
import java.util.function.ToDoubleFunction;

/** Keeps one effect's attack speed contribution on every tower equal to a live formula. */
final class SpeedBuff {
    private static final int REFRESH_TICKS = 6;

    private final Battle battle;
    private final ToDoubleFunction<Tower> bonus;
    private final Map<Integer, Double> applied = new HashMap<>();

    SpeedBuff(Battle battle, ToDoubleFunction<Tower> bonus) {
        this.battle = battle;
        this.bonus = bonus;
        battle.bus().subscribe(BattleEvents.Tick.class, t -> {
            if (t.tick() % REFRESH_TICKS == 0) refresh();
        });
    }

    void refresh() {
        for (Tower t : battle.towers()) {
            double now = bonus.applyAsDouble(t), before = applied.getOrDefault(t.id, 0.0);
            if (now != before) {
                t.addHookSpeed(now - before);
                applied.put(t.id, now);
            }
        }
    }
}
