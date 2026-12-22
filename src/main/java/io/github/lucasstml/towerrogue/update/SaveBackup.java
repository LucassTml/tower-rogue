package io.github.lucasstml.towerrogue.update;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Copies the saves to {@code backups/<date>} in the save folder before an update. Updates never write
 * to the saves themselves; this is for the case that a new version reads them differently. Every
 * profile slot ({@code slot<n>/}) is copied, plus the shared settings and any save from before the slots.
 */
public final class SaveBackup {
    private static final List<String> FILES = List.of("profile.json", "run.json", "settings.json");
    private static final List<String> SLOT_FILES = List.of("profile.json", "run.json");
    private static final int KEEP = 5;

    private SaveBackup() {
    }

    /** @return the new folder, or null when there is nothing to copy yet */
    public static Path create(Path saves) throws IOException {
        List<String> files = files(saves);
        if (files.isEmpty()) return null;
        Path all = saves.resolve("backups");
        Files.createDirectories(all);
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS"));
        Path dir = all.resolve(stamp);
        Files.createDirectory(dir);
        for (String f : files) {
            Files.createDirectories(dir.resolve(f).getParent());
            Files.copy(saves.resolve(f), dir.resolve(f), StandardCopyOption.COPY_ATTRIBUTES);
            if (Files.mismatch(saves.resolve(f), dir.resolve(f)) >= 0) throw new IOException("the copy of " + f + " differs");
        }
        prune(all, dir);
        return dir;
    }

    /** Save files present, relative to the save folder ("settings.json", "slot2/run.json"...). */
    static List<String> files(Path saves) throws IOException {
        List<String> out = new ArrayList<>();
        for (String f : FILES) if (Files.isRegularFile(saves.resolve(f))) out.add(f);
        if (!Files.isDirectory(saves)) return out;
        List<String> slots = new ArrayList<>();
        try (DirectoryStream<Path> in = Files.newDirectoryStream(saves, "slot*")) {
            for (Path p : in) if (Files.isDirectory(p) && p.getFileName().toString().matches("slot\\d{1,2}")) slots.add(p.getFileName().toString());
        }
        Collections.sort(slots);
        for (String s : slots) {
            for (String f : SLOT_FILES) if (Files.isRegularFile(saves.resolve(s).resolve(f))) out.add(s + "/" + f);
        }
        return out;
    }

    /** Removes the oldest backups, and only folders and files this class creates. */
    private static void prune(Path all, Path fresh) {
        List<Path> dirs = new ArrayList<>();
        try (DirectoryStream<Path> in = Files.newDirectoryStream(all)) {
            for (Path p : in) if (p.getFileName().toString().matches("\\d{4}-\\d\\d-\\d\\d_\\d\\d-\\d\\d-\\d\\d-\\d{3}")) dirs.add(p);
            dirs.remove(fresh);
            Collections.sort(dirs);
            for (int i = 0; i < dirs.size() - (KEEP - 1); i++) {
                Path old = dirs.get(i);
                for (String f : files(old)) Files.deleteIfExists(old.resolve(f));
                try (DirectoryStream<Path> sub = Files.newDirectoryStream(old, "slot*")) {
                    for (Path p : sub) if (Files.isDirectory(p)) Files.delete(p);
                }
                Files.delete(old);
            }
        } catch (IOException e) {
            System.err.println("Could not remove an old save backup: " + e.getMessage());
        }
    }
}
