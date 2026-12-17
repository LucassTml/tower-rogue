package io.github.lucasstml.towerrogue.content;

import io.github.lucasstml.towerrogue.json.JsonArray;
import io.github.lucasstml.towerrogue.json.JsonObject;
import io.github.lucasstml.towerrogue.json.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Loads every JSON file under {@code /data} from the classpath, then cross-validates
 * references (e.g. an act pool naming an enemy that does not exist). Content bugs fail
 * fast at startup with the file name and id, instead of crashing mid-run.
 */
public final class ContentLoader {
    private ContentLoader() {
    }

    public static Content loadDefault() {
        Content c = new Content(new Balance(readObject("balance.json")));
        loadList("towers.json", TowerDef::parse, c::addTower);
        loadList("enemies.json", EnemyDef::parse, c::addEnemy);
        loadList("affixes.json", AffixDef::parse, c::addAffix);
        loadList("relics.json", RelicDef::parse, c::addRelic);
        loadList("events.json", EventDef::parse, c::addEvent);
        loadList("perks.json", PerkDef::parse, c::addPerk);
        loadList("synergies.json", SynergyDef::parse, c::addSynergy);
        loadList("acts.json", ActDef::parse, c::addAct);
        loadList("powers.json", PowerDef::parse, c::addPower);
        loadList("sets.json", RelicSetDef::parse, c::addSet);
        loadList("omens.json", OmenDef::parse, c::addOmen);
        loadList("characters.json", CharacterDef::parse, c::addCharacter);
        loadList("achievements.json", AchievementDef::parse, c::addAchievement);
        if (ContentLoader.class.getResource("/data/paths.json") != null) {
            try {
                c.setPaths(PathDef.parse(readObject("paths.json")));
            } catch (RuntimeException e) {
                throw new ContentException("paths.json: " + e.getMessage(), e);
            }
        }
        // Cosmetic only, so the game also runs without it.
        if (ContentLoader.class.getResource("/data/skins.json") != null) loadList("skins.json", SkinDef::parse, c::addSkins);
        validate(c);
        return c;
    }

    private static <T> void loadList(String file, Function<JsonObject, T> parser, Consumer<T> sink) {
        Object root = readJson(file);
        if (!(root instanceof JsonArray arr)) throw new ContentException(file + ": root must be an array");
        for (int i = 0; i < arr.size(); i++) {
            try {
                sink.accept(parser.apply(arr.getObject(i)));
            } catch (RuntimeException e) {
                throw new ContentException(file + " entry #" + i + ": " + e.getMessage(), e);
            }
        }
    }

    private static JsonObject readObject(String file) {
        Object root = readJson(file);
        if (!(root instanceof JsonObject o)) throw new ContentException(file + ": root must be an object");
        return o;
    }

    /** Folder whose files replace the classpath copies while {@link #loadFrom} runs; null = classpath only. */
    private static java.nio.file.Path override;

    /**
     * Loads like {@link #loadDefault()}, but files present in {@code dir} win over the classpath
     * (the dev panel's "Reload data" after editing src/main/resources/data). Throws on any problem.
     */
    public static synchronized Content loadFrom(java.nio.file.Path dir) {
        override = dir;
        try {
            return loadDefault();
        } finally {
            override = null;
        }
    }

    private static InputStream open(String file) throws IOException {
        if (override != null && java.nio.file.Files.isRegularFile(override.resolve(file))) {
            return java.nio.file.Files.newInputStream(override.resolve(file));
        }
        return ContentLoader.class.getResourceAsStream("/data/" + file);
    }

    private static Object readJson(String file) {
        String path = "/data/" + file;
        try (InputStream in = open(file)) {
            if (in == null) throw new ContentException("missing resource " + path);
            return JsonParser.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ContentException("cannot read " + path, e);
        } catch (RuntimeException e) {
            if (e instanceof ContentException) throw e;
            throw new ContentException(file + ": " + e.getMessage(), e);
        }
    }

    private static void validate(Content c) {
        Balance b = c.balance();
        for (String id : b.starterTowers) c.tower(id);
        for (ActDef a : c.acts()) {
            String where = "acts.json '" + a.id() + "': ";
            try {
                for (ActDef.PoolEntry p : a.pool()) c.enemy(p.enemy());
                for (String e : a.elites()) c.enemy(e);
                for (String e : a.bossEscorts()) c.enemy(e);
                if (a.bosses().isEmpty()) throw new ContentException("no bosses");
                for (String b2 : a.bosses()) {
                    if (!c.enemy(b2).boss()) throw new ContentException("'" + b2 + "' is not marked as boss");
                }
            } catch (ContentException e) {
                throw new ContentException(where + e.getMessage(), e);
            }
        }
        for (EnemyDef e : c.enemies()) {
            for (EffectDef ab : e.abilities()) {
                for (JsonObject crew : ab.params().optArray("crew").objects()) c.enemy(crew.getString("enemy"));
                String ref = ab.params().getString("enemy", null);
                if (ref != null && !ref.equals(e.id())) {
                    try {
                        c.enemy(ref);
                    } catch (ContentException ex) {
                        throw new ContentException("enemies.json '" + e.id() + "': " + ex.getMessage(), ex);
                    }
                }
            }
        }
        for (TowerDef t : c.towers()) {
            if (!t.branches().isEmpty() && t.branches().size() != 2) {
                throw new ContentException("towers.json '" + t.id() + "': expected exactly 2 branches");
            }
        }
        for (EnemyDef e : c.enemies()) {
            for (EffectDef ab : e.abilities()) {
                for (JsonObject f : ab.params().optArray("forms").objects()) {
                    if (!c.enemy(f.getString("enemy")).boss()) {
                        throw new ContentException("enemies.json '" + e.id() + "': form '" + f.getString("enemy") + "' is not a boss");
                    }
                }
            }
        }
        for (CharacterDef h : c.characters()) {
            h.starterTowers().forEach(c::tower);
            h.startRelics().forEach(c::relic);
            h.startPowers().forEach(c::power);
            if (h.variantOf() != null) c.character(h.variantOf());
        }
        for (RelicSetDef s : c.sets()) s.relics().forEach(c::relic);
        for (SkinDef s : c.skins()) c.tower(s.tower());
        for (AchievementDef a : c.achievements()) {
            if (a.character() != null) c.character(a.character());
            for (String u : a.unlocks()) {
                if (!(c.hasTower(u) || c.hasRelic(u) || c.hasPower(u) || c.hasCharacter(u) || c.hasBiome(u)
                        || u.equals("act4") || u.equals("act5") || c.paths().unlocks().contains(u))) {
                    throw new ContentException("achievements.json '" + a.id() + "': unknown unlock '" + u + "'");
                }
            }
        }
        if (c.characters().isEmpty()) throw new ContentException("characters.json: no characters defined");
        if (c.acts().isEmpty()) throw new ContentException("acts.json: no acts defined");
    }

    /** Parses "#rrggbb" into 0xRRGGBB. */
    public static int parseColor(String hex) {
        String h = hex.startsWith("#") ? hex.substring(1) : hex;
        try {
            return Integer.parseInt(h, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            throw new ContentException("bad color '" + hex + "'");
        }
    }
}
