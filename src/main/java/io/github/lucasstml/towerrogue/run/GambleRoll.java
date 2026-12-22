package io.github.lucasstml.towerrogue.run;

import io.github.lucasstml.towerrogue.json.JsonArray;
import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.List;

/**
 * One gamble of an event, already decided: what could have come out with which real chance (luck
 * included, nested gambles flattened) and what did. The screen only reveals it, so it is never
 * saved: a reloaded run goes straight to the result.
 *
 * @param stakes every possible outcome, chances adding up to 1
 * @param landed index of the stake that came out
 * @param before what the player had when the dice were thrown (hp, maxHp, gold, omen, relics, powers)
 * @param wager gold on the table for this throw (see the {@code stake} outcome), 0 if none
 * @param table the outcome of a table game ({@link Tables}), or null for a plain gamble
 * @param faces what the table game showed (pocket, dice, reels), or null
 */
public record GambleRoll(List<Stake> stakes, int landed, RunState before, int wager, JsonObject table, int[] faces) {

    /** @param good whether the player would rather have it than not */
    public record Stake(double chance, boolean good, JsonArray outcomes) {
    }

    /** Gold a {@code stake} outcome puts on the table: a share of the player's gold, at least {@code min}, never more than they have. */
    public static int stakeOf(int gold, JsonObject stake) {
        int want = (int) Math.round(gold * stake.getDouble("pct", 0));
        want = Math.max(want, stake.getInt("min", 1));
        if (stake.has("max")) want = Math.min(want, stake.getInt("max"));
        return Math.max(0, Math.min(gold, want));
    }

    public Stake result() {
        return stakes.get(landed);
    }
}
