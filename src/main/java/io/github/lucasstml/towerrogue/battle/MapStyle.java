package io.github.lucasstml.towerrogue.battle;

/** Shape of the roads of a battlefield. The last two have two spawn points. */
public enum MapStyle {
    /** A random walk across the map. */
    WINDING,
    /** Long sweeps from edge to edge: plenty of time, little free space. */
    SNAKE,
    /** Short and direct through rocky ground, with extra runes to make up for it. */
    STRAIGHT,
    /** Curls around the map; the base sits in the middle. */
    SPIRAL,
    /** One road that crosses itself: the crossing is worth fighting over. */
    KNOT,
    /** A second road joins the main one. */
    MERGE,
    /** A second road cuts across the main one before joining it. */
    CROSSROADS;

    public boolean twoLanes() {
        return this == MERGE || this == CROSSROADS;
    }

    public String key() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
