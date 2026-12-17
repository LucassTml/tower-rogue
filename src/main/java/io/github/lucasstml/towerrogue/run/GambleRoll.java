package io.github.lucasstml.towerrogue.run;

import io.github.lucasstml.towerrogue.json.JsonArray;

import java.util.List;

/**
 * One gamble of an event, already decided: what could have come out with which real chance (luck
 * included, nested gambles flattened) and what did. The screen only reveals it, so it is never
 * saved: a reloaded run goes straight to the result.
 *
 * @param stakes every possible outcome, chances adding up to 1
 * @param landed index of the stake that came out
 * @param before what the player had when the dice were thrown (hp, maxHp, gold, omen, relics, powers)
 */
public record GambleRoll(List<Stake> stakes, int landed, RunState before) {

    /** @param good whether the player would rather have it than not */
    public record Stake(double chance, boolean good, JsonArray outcomes) {
    }

    public Stake result() {
        return stakes.get(landed);
    }
}
