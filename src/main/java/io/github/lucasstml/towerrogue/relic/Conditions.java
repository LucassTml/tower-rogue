package io.github.lucasstml.towerrogue.relic;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.Enemy;
import io.github.lucasstml.towerrogue.battle.Tower;
import io.github.lucasstml.towerrogue.content.ContentException;
import io.github.lucasstml.towerrogue.content.StatusType;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

/** Named conditions and counters that effects refer to: about an enemy, about the battle, or a number to scale with. */
final class Conditions {
    private Conditions() {
    }

    static Predicate<Enemy> enemy(String name, double threshold) {
        return switch (name) {
            case "any" -> e -> true;
            case "chilled" -> e -> e.status.has(StatusType.SLOW) || e.status.frozen();
            case "frozen" -> e -> e.status.frozen();
            case "burning" -> e -> e.status.has(StatusType.BURN);
            case "poisoned" -> e -> e.status.has(StatusType.POISON);
            case "shredded" -> e -> e.status.has(StatusType.SHRED);
            case "vulnerable" -> e -> e.status.has(StatusType.VULNERABLE);
            case "flying" -> Enemy::flying;
            case "ground" -> e -> !e.flying();
            case "elite" -> e -> e.elite() || e.boss();
            case "boss" -> Enemy::boss;
            case "normal" -> e -> !e.elite() && !e.boss();
            case "armored" -> e -> e.armor > 0;
            case "lowHp" -> e -> e.hpFraction() < threshold;
            case "fullHp" -> e -> e.hpFraction() >= 0.999;
            case "nearBase" -> e -> e.progress() >= 1 - threshold;
            case "nearPortal" -> e -> e.progress() <= threshold;
            default -> throw new ContentException("unknown enemy condition '" + name + "'");
        };
    }

    static Predicate<Battle> battle(String name, double threshold) {
        return switch (name) {
            case "always" -> b -> true;
            case "hpBelow" -> b -> b.hp() <= threshold * b.maxHp();
            case "hpFull" -> b -> b.hp() >= b.maxHp();
            case "manaAbove" -> b -> b.mana() >= threshold;
            case "manaBelow" -> b -> b.mana() <= threshold;
            case "towersAtMost" -> b -> b.towers().size() <= threshold;
            case "towersAtLeast" -> b -> b.towers().size() >= threshold;
            case "waveAtMost" -> b -> b.wavesStarted() <= threshold;
            case "waveAtLeast" -> b -> b.wavesStarted() >= threshold;
            case "lastWave" -> b -> b.wavesStarted() >= b.totalWaves();
            case "noLeaks" -> b -> b.stats().get("leaks") == 0;
            case "leaked" -> b -> b.stats().get("leaks") > 0;
            default -> throw new ContentException("unknown battle condition '" + name + "'");
        };
    }

    static ToDoubleFunction<Battle> counter(String name) {
        return switch (name) {
            case "mana" -> Battle::mana;
            case "towers" -> b -> b.towers().size();
            case "towerTypes" -> b -> {
                Set<String> ids = new HashSet<>();
                for (Tower t : b.towers()) ids.add(t.def.id());
                return ids.size();
            };
            case "kills" -> b -> b.stats().get("kills");
            case "leaks" -> b -> b.stats().get("leaks");
            case "built" -> b -> b.stats().get("built");
            case "sold" -> b -> b.stats().get("sold");
            case "casts" -> b -> b.stats().get("powers.cast");
            case "waves" -> Battle::wavesCleared;
            case "enemies" -> b -> b.enemies().size();
            case "missingHp" -> b -> b.maxHp() - b.hp();
            default -> throw new ContentException("unknown battle counter '" + name + "'");
        };
    }
}
