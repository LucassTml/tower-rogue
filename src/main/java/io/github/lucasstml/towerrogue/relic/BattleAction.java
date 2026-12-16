package io.github.lucasstml.towerrogue.relic;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.Enemy;
import io.github.lucasstml.towerrogue.battle.Tower;

/** Something a reactive effect does when its trigger fires. Created once per battle, so it may keep state. */
interface BattleAction {

    /**
     * Where and why a trigger fired.
     *
     * @param enemy  the enemy involved, or null
     * @param tower  the tower involved (killer, built, sold...), or null
     * @param amount trigger specific: max HP of a kill, mana cost of a power, mana invested in a sold tower
     */
    record Ctx(Battle battle, Enemy enemy, Tower tower, double x, double y, double amount) {
    }

    void run(Ctx c);

    /** Called once when the battle starts, for actions that listen to events themselves. */
    default void attach(Battle b) {
    }
}
