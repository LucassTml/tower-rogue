package io.github.lucasstml.towerrogue.run;

import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.Rarity;
import io.github.lucasstml.towerrogue.content.RelicDef;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.core.Rng;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Shared random-pick helpers for rewards, shops and events. */
final class Loot {
    private Loot() {
    }

    /** @param weights along {@link Rarity#LADDER}; may be shorter than the ladder */
    static Rarity rollRarity(Rng rng, double[] weights) {
        double total = 0;
        for (double w : weights) total += Math.max(0, w);
        double roll = rng.nextDouble() * total;
        for (int i = 0; i < weights.length; i++) {
            roll -= Math.max(0, weights[i]);
            if (roll < 0) return Rarity.LADDER.get(i);
        }
        return Rarity.COMMON;
    }

    /** Luck makes each rarer step proportionally likelier; negative luck does the opposite. */
    static double[] lucky(double[] weights, double luck, double step) {
        double[] out = weights.clone();
        for (int i = 1; i < out.length; i++) out[i] *= Math.max(0.1, 1 + luck * step * i);
        return out;
    }

    /**
     * A tower from the run's pool not yet owned or excluded, preferring {@code rarity}
     * and falling back to the closest other rarity. Null if nothing is left.
     */
    static String pickTower(RunState run, Content content, Rarity rarity, Set<String> exclude, Rng rng) {
        for (Rarity r : fallbackOrder(rarity)) {
            List<String> c = new ArrayList<>();
            for (String id : run.towerPool) {
                TowerDef d = content.tower(id);
                if (d.rarity().lootTier() == r && !run.owns(id) && !exclude.contains(id)) c.add(id);
            }
            if (!c.isEmpty()) return rng.pick(c);
        }
        return null;
    }

    static String pickRelic(RunState run, Content content, Rarity rarity, Set<String> exclude, Rng rng) {
        List<Rarity> order = rarity == Rarity.BOSS ? List.of(Rarity.BOSS, Rarity.EPIC, Rarity.RARE) : fallbackOrder(rarity);
        for (Rarity r : order) {
            List<String> c = new ArrayList<>();
            for (String id : run.relicPool) {
                RelicDef d = content.relic(id);
                if (d.rarity() == r && !run.relics.contains(id) && !exclude.contains(id)) c.add(id);
            }
            if (!c.isEmpty()) return rng.pick(c);
        }
        return null;
    }

    static String pickPower(RunState run, Content content, Rarity rarity, Set<String> exclude, Rng rng) {
        for (Rarity r : fallbackOrder(rarity)) {
            List<String> c = new ArrayList<>();
            for (String id : run.powerPool) {
                if (content.power(id).rarity() == r && !run.powers.contains(id) && !exclude.contains(id)) c.add(id);
            }
            if (!c.isEmpty()) return rng.pick(c);
        }
        return null;
    }

    /** The wanted tier, then ever more common ones, and only then rarer ones. */
    private static List<Rarity> fallbackOrder(Rarity r) {
        List<Rarity> out = new ArrayList<>();
        int i = Math.max(0, Rarity.LADDER.indexOf(r.lootTier()));
        for (int k = i; k >= 0; k--) out.add(Rarity.LADDER.get(k));
        for (int k = i + 1; k < Rarity.LADDER.size(); k++) out.add(Rarity.LADDER.get(k));
        return out;
    }
}
