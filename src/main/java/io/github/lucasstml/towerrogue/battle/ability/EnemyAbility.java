package io.github.lucasstml.towerrogue.battle.ability;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.Enemy;
import io.github.lucasstml.towerrogue.battle.Hit;

/**
 * A behaviour component attached to an enemy (composition over inheritance): bosses are
 * ordinary enemies with several abilities, and elite affixes simply add more abilities.
 * All hooks default to no-ops so each ability overrides only what it needs.
 */
public interface EnemyAbility {

    default void onSpawn(Battle battle, Enemy self) {
    }

    default void update(Battle battle, Enemy self, double dt) {
    }

    /** Called when HP reaches 0. Returning true cancels the death (e.g. rebirth). */
    default boolean preventDeath(Battle battle, Enemy self) {
        return false;
    }

    default void onDeath(Battle battle, Enemy self) {
    }

    /** Called for every hit (damage over time included) before armor; may lower {@code hit.multiplier}. */
    default void onHit(Battle battle, Enemy self, Hit hit) {
    }

    /** Called when this enemy reaches the base (bosses: every lap). */
    default void onLeak(Battle battle, Enemy self) {
    }

    /** Called when another enemy dies. */
    default void onAllyDeath(Battle battle, Enemy self, Enemy dead) {
    }
}
