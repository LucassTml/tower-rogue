package io.github.lucasstml.towerrogue.content;

import java.util.List;

public enum Rarity {
    STARTER("Starter", 0x9A9A9A),
    COMMON("Common", 0xD0D0D0),
    UNCOMMON("Uncommon", 0x5AB0FF),
    RARE("Rare", 0xF2C14E),
    EPIC("Epic", 0xC56CF0),
    LEGENDARY("Legendary", 0xFF7A3D),
    /** Boss relics: outside the normal loot ladder. */
    BOSS("Boss", 0xE0455E);

    /** The loot ladder, most common first. Weight arrays in balance.json follow this order. */
    public static final List<Rarity> LADDER = List.of(COMMON, UNCOMMON, RARE, EPIC, LEGENDARY);

    public final String label;
    public final int color;

    Rarity(String label, int color) {
        this.label = label;
        this.color = color;
    }

    /** Starters count as common when they show up as loot for another character. */
    public Rarity lootTier() {
        return this == STARTER ? COMMON : this;
    }
}
