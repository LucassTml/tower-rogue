package io.github.lucasstml.towerrogue.meta;

import io.github.lucasstml.towerrogue.content.AchievementDef;
import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.content.CharacterDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.ContentException;
import io.github.lucasstml.towerrogue.content.EffectDef;
import io.github.lucasstml.towerrogue.content.EnemyDef;
import io.github.lucasstml.towerrogue.content.PowerDef;
import io.github.lucasstml.towerrogue.content.RelicDef;
import io.github.lucasstml.towerrogue.content.RelicSetDef;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Proves that a new player can eventually get everything. Starting from a fresh profile it grants
 * every achievement whose hero, items, enemies and acts are available, repeats until nothing
 * changes, and reports whatever is left locked (including unlock circles such as a hero whose
 * unlock needs that same hero). It judges ids, not difficulty.
 */
public final class Reachability {
    private final Content content;
    private final Set<String> have = new LinkedHashSet<>();
    private final Set<String> earned = new LinkedHashSet<>();
    private final Set<String> enemies = new LinkedHashSet<>();
    private int acts = 3;

    private Reachability(Content content) {
        this.content = content;
    }

    /** One line per locked item, hero, biome or act, and per achievement, that can never be obtained. */
    public static List<String> problems(Content content) {
        Reachability r = new Reachability(content);
        r.solve();
        List<String> out = new ArrayList<>();
        for (TowerDef t : content.towers()) r.report(out, "tower", t.id());
        for (RelicDef t : content.relics()) r.report(out, "relic", t.id());
        for (PowerDef t : content.powers()) r.report(out, "power", t.id());
        for (CharacterDef t : content.characters()) r.report(out, "hero", t.id());
        for (ActDef t : content.acts()) r.report(out, "biome", t.id());
        if (content.actCount() >= 4) r.report(out, "ending", "act4");
        if (content.actCount() >= 5) r.report(out, "ending", "act5");
        for (AchievementDef a : content.achievements()) {
            if (!r.earned.contains(a.id())) out.add("achievement '" + a.id() + "' can never be earned");
            for (String u : a.unlocks()) if (!r.locked(u)) out.add("achievement '" + a.id() + "' unlocks '" + u + "', which is not locked");
        }
        return out;
    }

    private void report(List<String> out, String kind, String id) {
        if (!have.contains(id)) out.add("locked " + kind + " '" + id + "' is not unlocked by any reachable achievement");
    }

    private boolean locked(String id) {
        if (content.hasTower(id)) return content.tower(id).locked();
        if (content.hasRelic(id)) return content.relic(id).locked();
        if (content.hasPower(id)) return content.power(id).locked();
        if (content.hasCharacter(id)) return content.character(id).locked();
        return !content.hasBiome(id) || content.biome(id).locked();
    }

    private void solve() {
        for (TowerDef t : content.towers()) if (!t.locked() || t.unlockCost() > 0) have.add(t.id());
        for (RelicDef t : content.relics()) if (!t.locked() || t.unlockCost() > 0) have.add(t.id());
        for (PowerDef t : content.powers()) if (!t.locked() || t.unlockCost() > 0) have.add(t.id());
        for (CharacterDef t : content.characters()) if (!t.locked()) have.add(t.id());
        for (ActDef t : content.acts()) if (!t.locked()) have.add(t.id());
        boolean changed = true;
        while (changed) {
            changed = false;
            acts = Math.min(content.actCount(), have.contains("act4") ? have.contains("act5") ? 5 : 4 : 3);
            collectEnemies();
            for (AchievementDef a : content.achievements()) {
                if (earned.contains(a.id()) || !possible(a)) continue;
                earned.add(a.id());
                have.addAll(a.unlocks());
                changed = true;
            }
        }
    }

    private void collectEnemies() {
        for (ActDef a : content.acts()) {
            // A fully locked act falls back to its first biome, exactly like RunController does.
            boolean fallback = content.act(a.act()) == a && content.biomes(a.act()).stream().noneMatch(b -> have.contains(b.id()));
            if (a.act() > acts || !have.contains(a.id()) && !fallback) continue;
            have.add("biome:" + a.id());
            a.pool().forEach(p -> addEnemy(p.enemy()));
            a.elites().forEach(this::addEnemy);
            a.bosses().forEach(this::addEnemy);
            a.bossEscorts().forEach(this::addEnemy);
        }
    }

    private void addEnemy(String id) {
        if (!enemies.add(id)) return;
        EnemyDef e = content.enemy(id);
        for (EffectDef ab : e.abilities()) {
            for (String key : ab.params().keys()) {
                if (ab.params().get(key) instanceof String s && isEnemy(s)) addEnemy(s);
            }
            for (JsonObject f : ab.params().optArray("forms").objects()) addEnemy(f.getString("enemy"));
        }
    }

    private boolean isEnemy(String id) {
        try {
            content.enemy(id);
            return true;
        } catch (ContentException e) {
            return false;
        }
    }

    private boolean possible(AchievementDef a) {
        if (a.character() != null && !have.contains(a.character())) return false;
        for (AchievementDef.Condition c : a.conditions()) if (c.min() > 0 && !possible(c)) return false;
        return true;
    }

    private boolean possible(AchievementDef.Condition c) {
        String s = c.stat();
        switch (c.scope()) {
            case "own" -> {
                int i = s.indexOf(':');
                String id = s.substring(i + 1);
                if (s.equals("act")) return c.min() <= acts;
                if (s.equals("ascension")) return c.min() <= content.balance().maxAscension();
                if (i < 0 || s.startsWith("omen:")) return true;
                if (s.startsWith("set:")) {
                    RelicSetDef set = content.set(id);
                    return set.owned(new ArrayList<>(have)) >= set.need();
                }
                return have.contains(id);
            }
            case "meta" -> {
                long heroes = content.characters().stream().filter(h -> have.contains(h.id())).count();
                if (s.startsWith("heroes.")) return c.min() <= heroes;
                return !s.equals("achievements") || c.min() <= earned.size();
            }
            default -> {
                for (String prefix : List.of("wins.act", "boss.act")) {
                    if (s.startsWith(prefix)) return Integer.parseInt(s.substring(prefix.length())) <= acts;
                }
                for (String prefix : List.of("max.ascension.won.", "wins.", "runs.", "built.tag.", "built.", "damage.tower.",
                        "kills.tower.", "powers.cast.")) {
                    if (!s.startsWith(prefix)) continue;
                    String id = s.substring(prefix.length());
                    return prefix.equals("built.tag.") ? tagAvailable(id) : have.contains(id);
                }
                for (String prefix : List.of("max.bosskill.tag.", "max.tag.")) {
                    if (s.startsWith(prefix)) return tagAvailable(s.substring(prefix.length()));
                }
                if (s.startsWith("kill.enemy.")) return enemies.contains(s.substring("kill.enemy.".length()));
                if (s.startsWith("biome.")) return have.contains("biome:" + s.substring("biome.".length()));
                return true;
            }
        }
    }

    private boolean tagAvailable(String tag) {
        for (TowerDef t : content.towers()) if (t.hasTag(tag) && have.contains(t.id())) return true;
        return false;
    }
}
