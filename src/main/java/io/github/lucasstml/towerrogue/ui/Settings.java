package io.github.lucasstml.towerrogue.ui;

import io.github.lucasstml.towerrogue.json.JsonObject;
import io.github.lucasstml.towerrogue.json.JsonParser;
import io.github.lucasstml.towerrogue.json.JsonWriter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Player preferences, stored as {@code settings.json} next to the saves. Screens read the
 * fields through {@code app.settings}; whoever changes one calls {@link #save()}.
 */
public final class Settings {
    /** Speeds offered for {@link #defaultSpeed}. */
    public static final int MAX_SPEED = 3;

    /** One of {@link Lang#CODES}; starts as the system language. */
    public String language = Lang.systemDefault();
    /** Volumes, 0 (off) to 1. */
    public double music = 0.6;
    public double sounds = 0.8;
    public boolean muteInBackground = true;

    public boolean damageNumbers = true;
    /** Screen shake strength, 0 (off) to 1. */
    public double shake = 1;
    /** Share of the decorative particles that is drawn, 0 to 1. */
    public double particles = 1;
    /** Battle speed (1x, 2x, 3x) a battle starts with. */
    public int defaultSpeed = 1;
    /** Start the next wave without waiting for the player. */
    public boolean autoWaves;
    /** Pause the battle while the window is not focused, see {@link App#windowFocused}. */
    public boolean pauseOnFocusLoss = true;
    public boolean fullscreen;

    private final Path file;

    private Settings(Path file) {
        this.file = file;
    }

    public static Settings load(Path directory) {
        Settings s = new Settings(directory.resolve("settings.json"));
        if (!Files.exists(s.file)) return s;
        try {
            if (JsonParser.parse(Files.readString(s.file, StandardCharsets.UTF_8)) instanceof JsonObject o) s.read(o);
        } catch (IOException | RuntimeException e) {
            System.err.println("Ignoring unreadable settings: " + e.getMessage());
        }
        return s;
    }

    private void read(JsonObject o) {
        damageNumbers = o.getBool("damageNumbers", damageNumbers);
        String l = o.getString("language", language);
        if (Lang.CODES.contains(l)) language = l;
        music = clamp(o.getDouble("music", music));
        sounds = clamp(o.getDouble("sounds", sounds));
        muteInBackground = o.getBool("muteInBackground", muteInBackground);
        shake = clamp(o.getDouble("shake", shake));
        particles = clamp(o.getDouble("particles", particles));
        defaultSpeed = Math.max(1, Math.min(MAX_SPEED, o.getInt("defaultSpeed", defaultSpeed)));
        autoWaves = o.getBool("autoWaves", autoWaves);
        pauseOnFocusLoss = o.getBool("pauseOnFocusLoss", pauseOnFocusLoss);
        fullscreen = o.getBool("fullscreen", fullscreen);
    }

    public void save() {
        JsonObject o = new JsonObject()
                .put("damageNumbers", damageNumbers)
                .put("language", language)
                .put("music", music)
                .put("sounds", sounds)
                .put("muteInBackground", muteInBackground)
                .put("shake", shake)
                .put("particles", particles)
                .put("defaultSpeed", defaultSpeed)
                .put("autoWaves", autoWaves)
                .put("pauseOnFocusLoss", pauseOnFocusLoss)
                .put("fullscreen", fullscreen);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, JsonWriter.write(o, true), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Could not save settings: " + e.getMessage());
        }
    }

    private static double clamp(double v) {
        return Math.max(0, Math.min(1, v));
    }
}
