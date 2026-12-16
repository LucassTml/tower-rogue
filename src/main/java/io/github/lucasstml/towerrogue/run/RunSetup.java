package io.github.lucasstml.towerrogue.run;

import java.util.List;
import java.util.Map;

/**
 * Everything the meta layer decides before a run starts: hero, difficulty and the snapshot of
 * unlocked content. Later unlocks never change a run in progress.
 */
public record RunSetup(long seed, int ascension, String character, int mastery, int finalAct,
                       List<String> towers, List<String> relics, List<String> powers, List<String> biomes,
                       Map<String, Integer> perks) {
}
