package io.github.lucasstml.towerrogue.update;

import io.github.lucasstml.towerrogue.json.JsonObject;
import io.github.lucasstml.towerrogue.json.JsonParser;
import io.github.lucasstml.towerrogue.json.JsonWriter;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Keeps the game up to date: looks for a new version in the background, prepares it when the player
 * asks, and has it installed once the game has closed. Screens draw {@link #status()}; they never wait.
 */
public final class Updater {
    public enum State {
        /** This copy can only be replaced by hand. */
        OFF,
        IDLE, CHECKING, CURRENT,
        /** The last check brought no answer; the text says why. */
        UNKNOWN,
        AVAILABLE, WORKING,
        /** Everything is prepared; {@link #restart()} or closing the game installs it. */
        READY
    }

    /**
     * @param title    what the update is called on its button
     * @param text     one line for the player, or null
     * @param progress share of the current step from 0 to 1, or -1 when unknown
     * @param page     offer the release page, because the game cannot install this itself
     */
    public record Status(State state, String title, String text, double progress, boolean page) {
    }

    private static final Duration PAUSE = Duration.ofHours(4);

    private final Path saves;
    private final UpdateSource source;
    private final Path folder;
    private volatile Status status;
    private volatile UpdateSource.Found found;
    private volatile Staging ready;
    private boolean savesCopied, relaunch;

    /** @param saves the save folder; backups and the time of the last check go there */
    public Updater(Path saves) {
        this.saves = saves;
        Path jar = jar();
        GitSource git = jar == null ? null : GitSource.of(jar);
        ReleaseSource release = jar == null || git != null ? null : ReleaseSource.of(jar);
        source = git != null ? git : release;
        folder = git != null ? git.folder() : release != null ? release.root() : null;
        status = source == null ? new Status(State.OFF, null, "This copy cannot update itself.", 0, true) : plain(State.IDLE, null);
    }

    private static Path jar() {
        try {
            Path p = Path.of(Updater.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toAbsolutePath();
            return p.toString().endsWith(".jar") ? p : null;
        } catch (URISyntaxException | RuntimeException e) {
            return null;
        }
    }

    private static Status plain(State state, String text) {
        return new Status(state, null, text, 0, false);
    }

    public Status status() {
        return status;
    }

    // ================================================================== checking

    /** Called once when the window opens: reports on the last update and, if allowed, looks for the next. */
    public void start(boolean check) {
        if (source == null) return;
        String last = Staging.finishLast(folder);
        if ("ok".equals(last)) status = plain(State.IDLE, "Updated to " + Version.current().label() + ".");
        else if (last != null) status = plain(State.IDLE, "The update could not be installed. The previous version is back.");
        if (check) launch(() -> check(false));
    }

    /** The "Check now" button. */
    public void checkNow() {
        State s = status.state;
        if (source == null || s == State.CHECKING || s == State.WORKING || s == State.READY) return;
        status = plain(State.CHECKING, null);
        launch(() -> check(true));
    }

    private void launch(Runnable work) {
        Thread t = new Thread(() -> {
            synchronized (this) {
                work.run();
            }
        }, "updater");
        t.setDaemon(true);
        t.start();
    }

    private void check(boolean now) {
        if (!now && status.state != State.IDLE) return;
        String installed = source.installed();
        String news = status.text;
        if (!now && remembered(installed)) {
            if (found != null) status = available(found, news);
            return;
        }
        status = plain(State.CHECKING, news);
        try {
            found = source.check();
            remember(installed);
            status = found == null ? plain(State.CURRENT, news) : available(found, found.blocked() == null ? news : found.blocked());
        } catch (UpdateException e) {
            log(e);
            found = null;
            if (e.answered) remember(installed);
            // At the start nobody asked, so only Settings mentions it.
            status = plain(State.UNKNOWN, e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            status = plain(State.UNKNOWN, "The update check failed.");
        }
    }

    private static Status available(UpdateSource.Found f, String text) {
        return new Status(State.AVAILABLE, title(f), text, 0, f.page());
    }

    private static String title(UpdateSource.Found f) {
        if (f.commits() == 0) return "Update to " + f.version().label();
        return f.commits() == 1 ? "Update: 1 new commit" : "Update: " + f.commits() + " new commits";
    }

    private static void log(UpdateException e) {
        if (e.getCause() != null) System.err.println(e.getMessage() + " " + e.getCause());
    }

    // The last answer is kept for a few hours, so that starting the game often does not ask each time.

    private Path memory() {
        return saves.resolve("update.json");
    }

    private boolean remembered(String installed) {
        try {
            if (!Files.exists(memory()) || !(JsonParser.parse(Files.readString(memory())) instanceof JsonObject o)) return false;
            long age = System.currentTimeMillis() - o.getLong("checked", 0);
            if (age < 0 || age > PAUSE.toMillis() || !o.getString("installed", "").equals(installed)) return false;
            Version v = Version.parse(o.getString("version", ""));
            found = v == null ? null : new UpdateSource.Found(v, o.getInt("commits", 0), null, false);
            return true;
        } catch (IOException | RuntimeException e) {
            return false;
        }
    }

    private void remember(String installed) {
        JsonObject o = new JsonObject().put("checked", System.currentTimeMillis()).put("installed", installed);
        if (found != null) o.put("version", found.version().toString()).put("commits", found.commits());
        try {
            Files.createDirectories(saves);
            Files.writeString(memory(), JsonWriter.write(o, true));
        } catch (IOException e) {
            System.err.println("Could not note the update check: " + e.getMessage());
        }
    }

    // ================================================================== updating

    /** Fetches and prepares the update the player just asked for. Only the main menu offers this. */
    public void update() {
        UpdateSource.Found f = found;
        if (f == null || status.state != State.AVAILABLE) return;
        status = new Status(State.WORKING, title(f), "Starting", -1, false);
        launch(() -> prepare(f));
    }

    private void prepare(UpdateSource.Found f) {
        try {
            ready = source.prepare(f, (text, share) -> status = new Status(State.WORKING, title(f), text, share, false));
            status = plain(State.READY, null);
        } catch (UpdateException e) {
            log(e);
            status = new Status(State.AVAILABLE, title(f), e.getMessage(), 0, e.page);
        } catch (RuntimeException e) {
            e.printStackTrace();
            status = new Status(State.AVAILABLE, title(f), "The update failed. Nothing was changed.", 0, false);
        }
    }

    /**
     * Makes the installation start the new version after it; call with everything saved, then close the game.
     *
     * @return false if the saves could not be copied first, in which case nothing happens
     */
    public boolean restart() {
        if (ready == null) return false;
        relaunch = copySaves();
        if (!relaunch) status = plain(State.READY, "The saves could not be backed up, so nothing was installed.");
        return relaunch;
    }

    /** The last thing the game does: hands a prepared update to the script that installs it. */
    public void finish() {
        if (ready == null || !copySaves()) return;
        try {
            ready.swapAfterExit(relaunch);
        } catch (IOException e) {
            System.err.println("Could not install the update: " + e.getMessage());
        }
    }

    private boolean copySaves() {
        if (savesCopied) return true;
        try {
            SaveBackup.create(saves);
            savesCopied = true;
        } catch (IOException e) {
            System.err.println("Could not back up the saves: " + e.getMessage());
        }
        return savesCopied;
    }

    /** Shows the release page in the browser. */
    public void openPage() {
        Thread t = new Thread(() -> {
            try {
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(URI.create(ReleaseSource.PAGE));
                    return;
                }
            } catch (IOException | RuntimeException e) {
                System.err.println("Could not open the browser: " + e.getMessage());
            }
            if (!Commands.WINDOWS) Commands.run(Path.of(System.getProperty("user.home")), 20, Map.of(), List.of("xdg-open", ReleaseSource.PAGE));
        }, "open-page");
        t.setDaemon(true);
        t.start();
    }

    // ================================================================== command line

    /** {@code --update}: the same without a window, installed when this process ends. */
    public int commandLine() {
        if (source == null) {
            System.out.println(status.text);
            return 1;
        }
        Staging.finishLast(folder);
        System.out.println("Version " + Version.current() + ", looking for a newer one...");
        check(true);
        if (status.state == State.AVAILABLE && status.text == null) prepare(found);
        if (status.state == State.READY) {
            finish();
            System.out.println("Ready. It is installed as soon as this program ends.");
            return 0;
        }
        if (status.title != null) System.out.println(status.title);
        System.out.println(status.state == State.CURRENT ? "This is the newest version." : status.text);
        return status.state == State.CURRENT ? 0 : 1;
    }
}
