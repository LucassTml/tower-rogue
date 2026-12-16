package io.github.lucasstml.towerrogue.battle;

import io.github.lucasstml.towerrogue.content.EncounterKind;
import io.github.lucasstml.towerrogue.rules.Modifiers;

import java.util.List;
import java.util.Map;

/**
 * Everything a battle needs from the outside world. Together with the command log this is
 * a complete, reproducible description of a battle.
 *
 * @param biome  id of the act's biome (see acts.json)
 * @param boss   enemy id of the boss for BOSS encounters
 * @param powers active powers in slot order
 * @param blueprints owned tower ids mapped to their blueprint tier (0 = base), in display order
 */
public record BattleConfig(long seed, int act, String biome, EncounterKind kind, int floor, String boss,
                           Map<String, Integer> blueprints, List<String> powers,
                           Modifiers mods, List<BattleHook> hooks, int hp, int maxHp) {
}
