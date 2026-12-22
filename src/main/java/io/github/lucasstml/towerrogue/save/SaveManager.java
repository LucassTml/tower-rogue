package io.github.lucasstml.towerrogue.save;

import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.json.JsonObject;
import io.github.lucasstml.towerrogue.json.JsonParser;
import io.github.lucasstml.towerrogue.json.JsonWriter;
import io.github.lucasstml.towerrogue.meta.Profile;
import io.github.lucasstml.towerrogue.run.RunState;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Reads and writes {@code profile.json} and {@code run.json} of the profile slot in use, in
 * {@code ~/.towerrogue/slot<n>} (override the folder with {@code -Dtowerrogue.home=...}). Settings and
 * backups stay in the save folder itself. Saves from before the slots are moved into slot 1 once.
 *
 * <p>Writes are atomic: data goes to a temporary file that then replaces the real one, so a
 * crash mid-save can never leave a half-written, corrupted save. A save that fails to
 * parse (e.g. from an incompatible version) is moved aside instead of crashing the game.
 */
public final class SaveManager {
    /** Slots every player has; dev mode may add more. */
    public static final int SLOTS = 3;
    static final java.util.List<String> FILES = java.util.List.of("profile.json", "run.json");

    private final Path root;
    private final boolean slotted;
    private final Content content;
    private Path dir;
    private int slot = 1;
    /** The move into slot 1 failed: slot 1 keeps living in the save folder itself. */
    private boolean legacy;

    public SaveManager(Content content) {
        this.content = content;
        this.root = Path.of(System.getProperty("towerrogue.home",
                Path.of(System.getProperty("user.home"), ".towerrogue").toString()));
        this.slotted = true;
        migrate();
        this.dir = slotDirectory(1);
    }

    /** A deep copy of a profile, through the save format. */
    public static Profile copyProfile(Profile p) {
        return Serializers.copyProfile(p);
    }

    /** Saves kept directly in {@code dir}, without slots (tools and checks). */
    public SaveManager(Content content, Path dir) {
        this.content = content;
        this.root = dir;
        this.dir = dir;
        this.slotted = false;
    }

    /** The save folder: settings, backups and the slot folders. */
    public Path directory() {
        return root;
    }

    /** Folder of the slot in use, holding its profile.json and run.json. */
    public Path slotDirectory() {
        return dir;
    }

    public Path slotDirectory(int n) {
        return slotted && !(legacy && n == 1) ? root.resolve("slot" + n) : root;
    }

    public int slot() {
        return slot;
    }

    /** Switches to another slot; the next load reads that slot's profile and run. */
    public void useSlot(int n) {
        if (!slotted) return;
        slot = Math.max(1, n);
        dir = slotDirectory(slot);
    }

    /** Slots shown: the three of every player plus any extra slot made in dev mode. */
    public int slotCount() {
        int n = SLOTS;
        if (!slotted || !Files.isDirectory(root)) return n;
        try (var in = Files.newDirectoryStream(root, "slot*")) {
            for (Path p : in) {
                String s = p.getFileName().toString().substring(4);
                if (s.matches("\\d{1,2}") && Files.isRegularFile(p.resolve("profile.json"))) n = Math.max(n, Integer.parseInt(s));
            }
        } catch (IOException ignored) {
            // the three default slots are always there
        }
        return n;
    }

    public boolean slotUsed(int n) {
        return Files.isRegularFile(slotDirectory(n).resolve("profile.json"));
    }

    public boolean slotHasRun(int n) {
        return Files.isRegularFile(slotDirectory(n).resolve("run.json"));
    }

    /** The profile of any slot, read without switching to it (null for an empty slot). */
    public Profile peekProfile(int n) {
        if (!slotUsed(n)) return null;
        return new SaveManager(content, slotDirectory(n)).loadProfile();
    }

    /** Deletes a slot's profile and run, after a backup of every slot. */
    public void deleteSlot(int n) throws IOException {
        Path d = slotDirectory(n);
        io.github.lucasstml.towerrogue.update.SaveBackup.create(root);
        for (String f : FILES) {
            Files.deleteIfExists(d.resolve(f));
            Files.deleteIfExists(d.resolve(f + ".corrupt"));
            Files.deleteIfExists(d.resolve(f + ".tmp"));
        }
        try {
            Files.deleteIfExists(d);
        } catch (IOException ignored) {
            // something else lives in the folder; leave it
        }
    }

    /**
     * Saves from before the profile slots sit in the save folder itself: they move into slot 1, copied
     * and compared first, and the originals are only removed once the copies match.
     */
    private void migrate() {
        Path to = slotDirectory(1);
        if (Files.exists(to.resolve("profile.json")) || Files.exists(to.resolve("run.json"))) return;
        if (FILES.stream().noneMatch(f -> Files.isRegularFile(root.resolve(f)))) return;
        try {
            Files.createDirectories(to);
            for (String f : FILES) {
                if (!Files.isRegularFile(root.resolve(f))) continue;
                Files.copy(root.resolve(f), to.resolve(f), StandardCopyOption.COPY_ATTRIBUTES);
                if (Files.mismatch(root.resolve(f), to.resolve(f)) >= 0) throw new IOException("the copy of " + f + " differs");
            }
            for (String f : FILES) Files.deleteIfExists(root.resolve(f));
        } catch (IOException e) {
            System.err.println("Could not move the save into profile slot 1: " + e.getMessage());
            // Keep using the old files until the move works.
            for (String f : FILES) {
                try {
                    if (Files.isRegularFile(root.resolve(f))) Files.deleteIfExists(to.resolve(f));
                } catch (IOException ignored) {
                    // best effort
                }
            }
            legacy = true;
        }
    }

    public Profile loadProfile() {
        JsonObject o = read("profile.json");
        if (o == null) return new Profile();
        try {
            return Serializers.readProfile(o);
        } catch (RuntimeException e) {
            quarantine("profile.json", e);
            return new Profile();
        }
    }

    public void saveProfile(Profile p) {
        write("profile.json", Serializers.writeProfile(p));
    }

    public boolean hasRun() {
        return Files.exists(dir.resolve("run.json"));
    }

    public RunState loadRun() {
        JsonObject o = read("run.json");
        if (o == null) return null;
        try {
            return Serializers.readRun(o, content);
        } catch (RuntimeException e) {
            quarantine("run.json", e);
            return null;
        }
    }

    public void saveRun(RunState run) {
        write("run.json", Serializers.writeRun(run));
    }

    public void deleteRun() {
        try {
            Files.deleteIfExists(dir.resolve("run.json"));
        } catch (IOException e) {
            System.err.println("Could not delete run save: " + e.getMessage());
        }
    }

    private JsonObject read(String name) {
        Path p = dir.resolve(name);
        if (!Files.exists(p)) return null;
        try {
            Object v = JsonParser.parse(Files.readString(p, StandardCharsets.UTF_8));
            return v instanceof JsonObject o ? o : null;
        } catch (IOException | RuntimeException e) {
            quarantine(name, e);
            return null;
        }
    }

    private void write(String name, JsonObject data) {
        try {
            Files.createDirectories(dir);
            Path target = dir.resolve(name);
            Path tmp = dir.resolve(name + ".tmp");
            Files.writeString(tmp, JsonWriter.write(data, true), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            System.err.println("Could not save " + name + ": " + e.getMessage());
        }
    }

    private void quarantine(String name, Exception cause) {
        System.err.println("Ignoring unreadable save " + name + ": " + cause.getMessage());
        try {
            Path p = dir.resolve(name);
            if (Files.exists(p)) Files.move(p, dir.resolve(name + ".corrupt"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
            // nothing else we can do; the game continues with fresh data
        }
    }
}
