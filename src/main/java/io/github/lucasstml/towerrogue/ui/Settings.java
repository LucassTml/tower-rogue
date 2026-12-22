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
    /** Speeds offered for {@link #defaultSpeed}; 5x ({@link #FAST_SPEED}) comes on top once unlocked. */
    public static final int MAX_SPEED = 3;
    /** The battle speed unlocked after many wins (balance.json "fastSpeedWins"). */
    public static final int FAST_SPEED = 5;

    /** One of {@link Lang#CODES}; starts as the system language. */
    public String language = Lang.systemDefault();
    /** Text font, an index into {@link Theme#FONT_NAMES}. */
    public int font;
    /** Volumes, 0 (off) to 1. */
    public double music = 0.6;
    public double sounds = 0.8;
    public boolean muteInBackground = true;

    public boolean damageNumbers = true;
    /** Screen shake strength, 0 (off) to 1. */
    public double shake = 1;
    /** Share of the decorative particles that is drawn, 0 to 1. */
    public double particles = 1;
    /** Profile slot in use (1-3, more in dev mode); every slot keeps its own profile and run. */
    public int slot = 1;
    /** Battle speed (1x, 2x, 3x, 5x once unlocked) a battle starts with. */
    public int defaultSpeed = 1;
    /** Start the next wave without waiting for the player. */
    public boolean autoWaves;
    /** Pause the battle while the window is not focused, see {@link App#windowFocused}. */
    public boolean pauseOnFocusLoss = true;
    public boolean fullscreen;
    /** Look for a new version when the game starts. Installing one always takes a click. */
    public boolean checkUpdates = true;
    /** Play the intro (ui/screens/IntroScreen) when the game starts. */
    public boolean intro = true;
    /** Developer tools unlocked with the owner's password, see {@link #unlockDev(String)}. */
    public boolean dev;
    /** Dev panel look: size (0.4-1), opacity (0.25-1), top-left corner, and whether the game keeps running behind it. */
    public double devScale = 1, devAlpha = 1, devX = 30, devY = 24;
    public boolean devLive;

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
        font = Math.max(0, Math.min(Theme.FONT_NAMES.size() - 1, o.getInt("font", font)));
        music = clamp(o.getDouble("music", music));
        sounds = clamp(o.getDouble("sounds", sounds));
        muteInBackground = o.getBool("muteInBackground", muteInBackground);
        shake = clamp(o.getDouble("shake", shake));
        particles = clamp(o.getDouble("particles", particles));
        defaultSpeed = Math.max(1, Math.min(FAST_SPEED, o.getInt("defaultSpeed", defaultSpeed)));
        slot = Math.max(1, o.getInt("slot", slot));
        autoWaves = o.getBool("autoWaves", autoWaves);
        pauseOnFocusLoss = o.getBool("pauseOnFocusLoss", pauseOnFocusLoss);
        fullscreen = o.getBool("fullscreen", fullscreen);
        checkUpdates = o.getBool("checkUpdates", checkUpdates);
        intro = o.getBool("intro", intro);
        dev = o.getBool("dev", dev);
        devScale = Math.max(0.4, Math.min(1, o.getDouble("devScale", devScale)));
        devAlpha = Math.max(0.25, Math.min(1, o.getDouble("devAlpha", devAlpha)));
        devX = o.getDouble("devX", devX);
        devY = o.getDouble("devY", devY);
        devLive = o.getBool("devLive", devLive);
    }

    /** SHA-256 of the owner's password; the password itself is not stored anywhere. */
    private static final String DEV_HASH = "91739451b1ff137d15e533672738b63ad84b4f6406c2f03ee0503f7bbb1f5c6e";

    /** Unlocks the developer tools if the password matches. */
    public boolean unlockDev(String password) {
        if (!sha256(password).equals(DEV_HASH)) return false;
        dev = true;
        return true;
    }

    static String sha256(String text) {
        try {
            byte[] d = java.security.MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder out = new StringBuilder();
            for (byte b : d) out.append(String.format("%02x", b & 0xFF));
            return out.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public void save() {
        JsonObject o = new JsonObject()
                .put("damageNumbers", damageNumbers)
                .put("language", language)
                .put("font", font)
                .put("music", music)
                .put("sounds", sounds)
                .put("muteInBackground", muteInBackground)
                .put("shake", shake)
                .put("particles", particles)
                .put("defaultSpeed", defaultSpeed)
                .put("slot", slot)
                .put("autoWaves", autoWaves)
                .put("pauseOnFocusLoss", pauseOnFocusLoss)
                .put("fullscreen", fullscreen)
                .put("checkUpdates", checkUpdates)
                .put("intro", intro)
                .put("dev", dev)
                .put("devScale", devScale)
                .put("devAlpha", devAlpha)
                .put("devX", devX)
                .put("devY", devY)
                .put("devLive", devLive);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, JsonWriter.write(o, true), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Could not save settings: " + e.getMessage());
        }
    }

    /** Battle speeds the player may pick, in order. */
    public static java.util.List<Integer> speeds(boolean fast) {
        return fast ? java.util.List.of(1, 2, 3, FAST_SPEED) : java.util.List.of(1, 2, 3);
    }

    /** The speed after {@code speed} when cycling with a key. */
    public static int nextSpeed(int speed, boolean fast) {
        java.util.List<Integer> all = speeds(fast);
        int i = all.indexOf(speed);
        return all.get((i + 1) % all.size());
    }

    /** A stored speed the player may not have (5x not unlocked yet) falls back to the fastest allowed. */
    public static int allowedSpeed(int speed, boolean fast) {
        return Math.max(1, Math.min(speed, fast ? FAST_SPEED : MAX_SPEED));
    }

    private static double clamp(double v) {
        return Math.max(0, Math.min(1, v));
    }
}
