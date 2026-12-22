package io.github.lucasstml.towerrogue.run;

import java.util.List;
import java.util.Map;

/**
 * Everything the meta layer decides before a run starts: hero, difficulty and the snapshot of
 * unlocked content. Later unlocks never change a run in progress.
 *
 * @param paths path unlocks (doors of paths.json the run may see)
 */
public record RunSetup(long seed, int difficulty, String character, int mastery, int finalAct,
                       List<String> towers, List<String> relics, List<String> powers, List<String> biomes,
                       Map<String, Integer> perks, List<String> paths) {

    public RunSetup(long seed, int difficulty, String character, int mastery, int finalAct, List<String> towers,
                    List<String> relics, List<String> powers, List<String> biomes, Map<String, Integer> perks) {
        this(seed, difficulty, character, mastery, finalAct, towers, relics, powers, biomes, perks, List.of());
    }
}
