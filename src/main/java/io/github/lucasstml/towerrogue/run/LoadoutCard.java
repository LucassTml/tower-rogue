package io.github.lucasstml.towerrogue.run;

import io.github.lucasstml.towerrogue.content.Rarity;

/** One card of the pre-run summoning: a random tower, relic or power the run starts with. */
public final class LoadoutCard {
    public enum Kind { TOWER, RELIC, POWER }

    public final Kind kind;
    public String id;
    public Rarity rarity;
    public int rerolled;

    public LoadoutCard(Kind kind, String id, Rarity rarity) {
        this.kind = kind;
        this.id = id;
        this.rarity = rarity;
    }
}
