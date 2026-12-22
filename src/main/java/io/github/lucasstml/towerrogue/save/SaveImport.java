package io.github.lucasstml.towerrogue.save;

import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.meta.Profile;
import io.github.lucasstml.towerrogue.update.SaveBackup;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Brings a save from another folder: an old installation, a copied ".towerrogue" folder or a backup.
 * The source is never changed; the current save is backed up first and the files are checked by loading
 * copies of them before anything is replaced.
 */
public final class SaveImport {
    /** What happened, in plain words for the settings screen. */
    public record Result(boolean ok, String message) {
    }

    private SaveImport() {
    }

    /**
     * @param saves folder of the profile slot that receives the save
     * @param root  the save folder, whose every slot is backed up first
     */
    public static Result run(Content content, Path chosen, Path saves, Path root) {
        Path from = find(chosen);
        if (from == null) {
            return new Result(false, "No save found there. The first release kept its save in " + saves.toAbsolutePath()
                    + ", which this version already uses.");
        }
        try {
            if (Files.exists(saves) && Files.isSameFile(from, saves)) return new Result(false, "That is already the save this version is using.");
            Path check = Files.createTempDirectory("twicecursed-import");
            for (String f : List.of("profile.json", "run.json")) {
                if (Files.exists(from.resolve(f))) Files.copy(from.resolve(f), check.resolve(f));
            }
            SaveManager probe = new SaveManager(content, check);
            Profile p = probe.loadProfile();
            if (!Files.exists(check.resolve("profile.json"))) return new Result(false, "That save could not be read. Nothing was changed.");
            boolean run = Files.exists(check.resolve("run.json")) && probe.loadRun() != null;
            Files.createDirectories(saves);
            SaveBackup.create(root);
            Files.copy(from.resolve("profile.json"), saves.resolve("profile.json"), StandardCopyOption.REPLACE_EXISTING);
            if (run) Files.copy(from.resolve("run.json"), saves.resolve("run.json"), StandardCopyOption.REPLACE_EXISTING);
            else Files.deleteIfExists(saves.resolve("run.json"));
            return new Result(true, "Imported: " + p.runs + " runs, " + p.achievements.size() + " achievements"
                    + (run ? ", and the run in progress." : ". Your old save was backed up."));
        } catch (IOException | RuntimeException e) {
            return new Result(false, "The import failed and nothing was changed: " + e.getMessage());
        }
    }

    /** The folder holding profile.json: the choice itself, its .towerrogue folder, or one a few levels below. */
    static Path find(Path chosen) {
        if (chosen == null || !Files.isDirectory(chosen)) return null;
        for (Path p : List.of(chosen, chosen.resolve(".towerrogue"))) {
            if (Files.isRegularFile(p.resolve("profile.json"))) return p;
        }
        List<Path> found = new ArrayList<>();
        try (Stream<Path> walk = Files.find(chosen, 3, (p, a) -> a.isRegularFile() && p.getFileName().toString().equals("profile.json"))) {
            walk.limit(20).forEach(p -> found.add(p.getParent()));
        } catch (IOException | RuntimeException e) {
            return null;
        }
        // Prefer a real save folder over a backup copy.
        for (Path p : found) if (!p.toString().contains("backups")) return p;
        return found.isEmpty() ? null : found.get(0);
    }
}
