package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.audio.Audio;
import io.github.lucasstml.towerrogue.run.RunPhase;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Screen;

/** Which music plays on which screen (App asks every frame; Audio ignores repeats). */
public final class MusicPicker {
    private MusicPicker() {
    }

    public static Audio.Scene scene(App app, Screen s) {
        if (s instanceof BattleScreen b) return b.scene();
        if (s instanceof LoadoutScreen) return Audio.Scene.SUMMONING;
        if (s instanceof ShopScreen) return Audio.Scene.SHOP;
        if (s instanceof RestScreen) return Audio.Scene.CAMP;
        if (s instanceof EventScreen) return Audio.Scene.EVENT;
        if (s instanceof CrossroadsScreen) return Audio.Scene.CROSSROADS;
        if (s instanceof RunMapScreen || s instanceof RewardScreen) return Audio.Scene.ROAD;
        if (s instanceof RunEndScreen) {
            if (app.run() == null || app.run().state().phase != RunPhase.VICTORY) return Audio.Scene.LOST;
            return app.run().state().ending != null ? Audio.Scene.ENDING : Audio.Scene.WON;
        }
        if (s instanceof CharacterSelectScreen) return Audio.Scene.HEROES;
        String name = s == null ? "" : s.getClass().getSimpleName();
        if (s instanceof CollectionScreen || s instanceof AchievementsScreen || s instanceof SanctumScreen
                || name.contains("History") || name.contains("Profile")) return Audio.Scene.ARCHIVE;
        return Audio.Scene.MENU;
    }

    /** The biome of a battle, the act of a map, the ending reached; null where the scene has one tune. */
    public static String key(App app, Audio.Scene scene) {
        if (app.run() == null) return null;
        return switch (scene) {
            case BATTLE -> app.run().biome().id();
            case ROAD -> String.valueOf(app.run().state().act);
            case ENDING -> app.run().state().ending;
            default -> null;
        };
    }
}
