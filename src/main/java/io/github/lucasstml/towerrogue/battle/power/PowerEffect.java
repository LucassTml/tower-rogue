package io.github.lucasstml.towerrogue.battle.power;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.content.PowerDef;

/** One effect of an active power. {@code x/y} is the target point in tiles (board centre if untargeted). */
@FunctionalInterface
public interface PowerEffect {
    void cast(Battle battle, PowerDef power, double x, double y);
}
