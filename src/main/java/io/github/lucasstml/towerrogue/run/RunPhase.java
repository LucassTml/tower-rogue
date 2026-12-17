package io.github.lucasstml.towerrogue.run;

/** Top-level state machine of a run. Each phase maps to one screen. */
public enum RunPhase {
    /** Pre-run summoning of random towers, relics and powers. */
    LOADOUT,
    MAP, BATTLE, REWARD, SHOP, EVENT, REST,
    /** Between acts: choose a door into a path act (RunState.doors), or leave as a winner. */
    CROSSROADS,
    VICTORY, DEFEAT;

    public boolean finished() {
        return this == VICTORY || this == DEFEAT;
    }
}
