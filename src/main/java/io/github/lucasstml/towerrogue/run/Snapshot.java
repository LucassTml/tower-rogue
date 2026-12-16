package io.github.lucasstml.towerrogue.run;

/**
 * One point of the run timeline, recorded every time a node is finished (and at the end).
 * The end-of-run graphs are drawn from these. Counters are running totals.
 *
 * @param label node kind ("Combat", "Elite", "Boss", "Start"...)
 */
public record Snapshot(int act, int floor, String label, int hp, int maxHp, int gold, long kills, long damage,
                       long leaks, int relics, int towers, long seconds) {
}
