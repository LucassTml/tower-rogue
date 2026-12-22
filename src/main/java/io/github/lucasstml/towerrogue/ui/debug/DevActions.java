package io.github.lucasstml.towerrogue.ui.debug;

import io.github.lucasstml.towerrogue.battle.power.Powers;
import io.github.lucasstml.towerrogue.content.AchievementDef;
import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.content.CharacterDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.ContentLoader;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.meta.Achievements;
import io.github.lucasstml.towerrogue.meta.Profile;
import io.github.lucasstml.towerrogue.meta.TowerMastery;
import io.github.lucasstml.towerrogue.relic.RelicEffects;
import io.github.lucasstml.towerrogue.ui.App;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Profile-side developer actions (achievements, unlocks, essence, data reload); run-side ones live in {@code run.DevTools}. */
public final class DevActions {
    private DevActions() {
    }

    /** Grants an achievement with its unlocks and essence, as if it had been earned. */
    public static void grant(App app, AchievementDef a) {
        Profile p = app.profile;
        if (!p.achievements.add(a.id())) return;
        p.unlocked.addAll(a.unlocks());
        p.essence += a.essence();
        p.totalEssence += a.essence();
        app.saveProfile();
    }

    /** Takes an achievement back, with the unlocks no other earned achievement gives. Essence stays. */
    public static void revoke(App app, AchievementDef a) {
        Profile p = app.profile;
        if (!p.achievements.remove(a.id())) return;
        for (String u : a.unlocks()) {
            boolean kept = false;
            for (AchievementDef o : app.content.achievements()) if (p.achievements.contains(o.id()) && o.unlocks().contains(u)) kept = true;
            if (!kept) p.unlocked.remove(u);
        }
        app.saveProfile();
    }

    public static void essence(App app, int amount) {
        app.profile.essence = Math.max(0, app.profile.essence + amount);
        if (amount > 0) app.profile.totalEssence += amount;
        app.saveProfile();
    }

    /** Tower mastery XP for every tower; {@code -1} fills every tower to the top level (every skin). */
    public static void masteryXp(App app, long amount) {
        for (TowerDef t : app.content.towers()) {
            long xp = amount < 0 ? TowerMastery.xpFor(TowerMastery.MAX_LEVEL) : TowerMastery.xp(app.profile, t.id()) + amount;
            app.profile.towerXp.put(t.id(), Math.max(TowerMastery.xp(app.profile, t.id()), xp));
        }
        app.saveProfile();
    }

    /** Every hero mastery bought out. */
    public static void heroMastery(App app) {
        for (CharacterDef c : app.content.characters()) app.profile.mastery.put(c.id(), c.mastery().size());
        app.saveProfile();
    }

    /** Unlocks every tower, relic, power, hero, biome and act, and every unlock any achievement names. */
    public static void unlockAll(App app) {
        Content c = app.content;
        Profile p = app.profile;
        c.towers().forEach(t -> p.unlocked.add(t.id()));
        c.relics().forEach(t -> p.unlocked.add(t.id()));
        c.powers().forEach(t -> p.unlocked.add(t.id()));
        c.characters().forEach(t -> p.unlocked.add(t.id()));
        for (ActDef a : c.acts()) p.unlocked.add(a.id());
        for (AchievementDef a : c.achievements()) p.unlocked.addAll(a.unlocks());
        p.unlocked.add("act4");
        p.unlocked.add("act5");
        p.maxDifficulty = Math.max(p.maxDifficulty, c.balance().maxDifficulty());
        app.saveProfile();
    }

    public static void resetProfile(App app) {
        app.replaceProfile(new Profile());
    }

    /** Result of {@link #reload}: what was read and every problem found (empty = applied). */
    public record Reload(String source, List<String> errors, String summary) {
    }

    /** Folder "Reload data" reads: -Dtowerrogue.data, else the project's source folder, else the classpath. */
    static Path dataFolder() {
        String prop = System.getProperty("towerrogue.data");
        if (prop != null && !prop.isBlank()) return Path.of(prop);
        Path src = Path.of("src", "main", "resources", "data");
        return Files.isDirectory(src) ? src : null;
    }

    /** Loads and validates every data file; only a fully valid set replaces the game's data. */
    public static Reload reload(App app) {
        Path dir = dataFolder();
        String source = dir == null ? "classpath /data" : dir.toAbsolutePath().normalize().toString();
        List<String> errors = new ArrayList<>();
        try {
            Content fresh = dir == null ? ContentLoader.loadDefault() : ContentLoader.loadFrom(dir);
            RelicEffects.validate(fresh);
            Powers.validate(fresh);
            Achievements.validate(fresh);
            app.content.adopt(fresh);
        } catch (RuntimeException e) {
            for (Throwable t = e; t != null; t = t.getCause()) {
                String m = t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
                if (errors.isEmpty() || !errors.get(errors.size() - 1).contains(m)) errors.add(m);
            }
            return new Reload(source, errors, "");
        }
        Content c = app.content;
        return new Reload(source, errors, c.towers().size() + " towers, " + c.enemies().size() + " enemies, " + c.relics().size()
                + " relics, " + c.powers().size() + " powers, " + c.events().size() + " events, " + c.achievements().size() + " achievements");
    }
}
