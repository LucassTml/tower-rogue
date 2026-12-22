package io.github.lucasstml.towerrogue.meta;

import io.github.lucasstml.towerrogue.content.AchievementDef;
import io.github.lucasstml.towerrogue.content.CharacterDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.Rarity;
import io.github.lucasstml.towerrogue.content.RelicSetDef;
import io.github.lucasstml.towerrogue.core.Stats;
import io.github.lucasstml.towerrogue.run.RunPhase;
import io.github.lucasstml.towerrogue.run.RunState;

import java.util.ArrayList;
import java.util.List;

/** Evaluates achievement conditions and grants their unlocks. */
public final class Achievements {
    private Achievements() {
    }

    /**
     * Checks every locked achievement against the run. Call after each run transition; while the
     * run is still going, lifetime counters include the run's counters so far.
     *
     * @return newly earned achievements (already granted to the profile)
     */
    public static List<AchievementDef> check(Content content, Profile p, RunState run, boolean runMerged) {
        List<AchievementDef> out = new ArrayList<>();
        for (AchievementDef a : content.achievements()) {
            if (p.achievements.contains(a.id()) || !holds(content, p, run, a, runMerged)) continue;
            p.achievements.add(a.id());
            p.unlocked.addAll(a.unlocks());
            p.essence += a.essence();
            p.totalEssence += a.essence();
            run.earned.add(a.id());
            out.add(a);
        }
        return out;
    }

    private static boolean holds(Content content, Profile p, RunState run, AchievementDef a, boolean runMerged) {
        if (a.conditions().isEmpty() && !a.won()) return false;
        if (a.won() && run.phase != RunPhase.VICTORY) return false;
        if (a.character() != null && !a.character().equals(run.character)) return false;
        for (AchievementDef.Condition c : a.conditions()) {
            long v = value(content, p, run, c, runMerged);
            if (v < c.min() || v > c.max()) return false;
        }
        return true;
    }

    /** Current value of a condition, also used for progress bars. {@code run} may be null outside a run. */
    public static long value(Content content, Profile p, RunState run, AchievementDef.Condition c, boolean runMerged) {
        return switch (c.scope()) {
            case "battle" -> run == null ? 0 : run.lastBattle.get(c.stat());
            case "run" -> run == null ? 0 : run.stats.get(c.stat());
            case "life" -> {
                long life = p.stats.get(c.stat());
                if (run == null || runMerged) yield life;
                long now = run.stats.get(c.stat());
                yield c.stat().startsWith("max.") ? Math.max(life, now) : life + now;
            }
            case "own" -> run == null ? 0 : owned(content, run, c.stat());
            case "meta" -> meta(content, p, c.stat());
            default -> throw new IllegalArgumentException("unknown achievement scope '" + c.scope() + "'");
        };
    }

    private static long owned(Content content, RunState run, String stat) {
        int i = stat.indexOf(':');
        String key = i < 0 ? stat : stat.substring(0, i), id = i < 0 ? "" : stat.substring(i + 1);
        return switch (key) {
            case "relic" -> run.relics.contains(id) ? 1 : 0;
            case "tower" -> run.owns(id) ? 1 : 0;
            case "power" -> run.powers.contains(id) ? 1 : 0;
            case "set" -> content.set(id).active(run.relics) ? 1 : 0;
            case "relics" -> run.relics.size();
            case "towers" -> run.blueprints.size();
            case "powers" -> run.powers.size();
            case "sets" -> {
                long n = 0;
                for (RelicSetDef s : content.sets()) if (s.active(run.relics)) n++;
                yield n;
            }
            case "legendary" -> {
                long n = 0;
                for (String r : run.relics) if (content.relic(r).rarity() == Rarity.LEGENDARY) n++;
                for (var b : run.blueprints) if (content.tower(b.towerId).rarity() == Rarity.LEGENDARY) n++;
                for (String w : run.powers) if (content.power(w).rarity() == Rarity.LEGENDARY) n++;
                yield n;
            }
            case "epic" -> {
                long n = 0;
                for (String r : run.relics) if (content.relic(r).rarity() == Rarity.EPIC) n++;
                for (var b : run.blueprints) if (content.tower(b.towerId).rarity() == Rarity.EPIC) n++;
                for (String w : run.powers) if (content.power(w).rarity() == Rarity.EPIC) n++;
                yield n;
            }
            case "bossRelics" -> {
                long n = 0;
                for (String r : run.relics) if (content.relic(r).rarity() == Rarity.BOSS) n++;
                yield n;
            }
            case "upgraded" -> run.upgradedBlueprints();
            case "omen" -> run.omen == null ? 0 : id.isEmpty() || id.equals(run.omen) ? 1 : 0;
            case "defeated" -> run.phase == RunPhase.DEFEAT ? 1 : 0;
            case "maxHp" -> run.maxHp;
            case "maxTier" -> {
                long n = 0;
                for (var b : run.blueprints) if (!b.canUpgrade()) n++;
                yield n;
            }
            case "difficulty" -> run.difficulty;
            case "keys" -> run.keys.size();
            case "door" -> run.route.contains(id) ? 1 : 0;
            case "act" -> run.act;
            case "hp" -> run.hp;
            case "gold" -> run.gold;
            default -> throw new IllegalArgumentException("unknown owned stat '" + stat + "'");
        };
    }

    /** Facts about the profile itself rather than about play counters. */
    private static long meta(Content content, Profile p, String stat) {
        return switch (stat) {
            case "heroes.won" -> {
                long n = 0;
                for (CharacterDef c : content.characters()) if (p.stats.get("wins." + c.id()) > 0) n++;
                yield n;
            }
            case "heroes.unlocked" -> {
                long n = 0;
                for (CharacterDef c : content.characters()) if (MetaProgression.isUnlocked(p, c)) n++;
                yield n;
            }
            case "heroes.mastered" -> {
                long n = 0;
                for (CharacterDef c : content.characters()) {
                    if (!c.mastery().isEmpty() && p.masteryLevel(c.id()) >= c.mastery().size()) n++;
                }
                yield n;
            }
            case "mastery" -> {
                long n = 0;
                for (int lvl : p.mastery.values()) n += lvl;
                yield n;
            }
            case "achievements" -> p.achievements.size();
            case "endings" -> {
                long n = 0;
                for (var e : content.paths().endings()) if (p.stats.get("ending." + e.id()) > 0) n++;
                yield n;
            }
            case "essence" -> p.totalEssence;
            default -> throw new IllegalArgumentException("unknown meta stat '" + stat + "'");
        };
    }

    /** Fails fast at startup on misspelled scopes or owned stats. */
    public static void validate(Content content) {
        Profile p = new Profile();
        RunState r = new RunState(1);
        for (AchievementDef a : content.achievements()) {
            for (AchievementDef.Condition c : a.conditions()) value(content, p, r, c, false);
        }
        for (String problem : Reachability.problems(content)) System.err.println("content warning: " + problem);
    }

    /** Counters that describe the finished run as a whole; merged into the lifetime stats. */
    static void addRunTotals(RunState run, Stats life) {
        boolean won = run.phase == RunPhase.VICTORY;
        life.add("runs", 1);
        life.add("runs." + run.character, 1);
        if (won) {
            life.add("wins", 1);
            life.add("wins." + run.character, 1);
            life.add("wins.act" + run.finalAct, 1);
            life.set("streak", life.get("streak") + 1);
            life.max("streak", life.get("streak"));
            life.max("difficulty.won", run.difficulty);
            life.max("difficulty.won." + run.character, run.difficulty);
            life.add("difficulty.wins." + run.difficulty, 1);
        } else {
            life.add("defeats", 1);
            life.set("streak", 0);
        }
        life.max("floors", run.floorsCleared);
    }
}
