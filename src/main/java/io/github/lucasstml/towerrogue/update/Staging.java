package io.github.lucasstml.towerrogue.update;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The work folder of an update, {@code .update} inside the folder being updated (so every move is a
 * plain rename on the same disk). What lies in {@code new} replaces the entries of the same name.
 *
 * <p>Windows locks the files of a running program, so a small script does the swap after the game has
 * closed: the old files go to {@code previous-version}, and come back if anything fails. Files that
 * are not part of the game stay where they are.
 */
final class Staging {
    private static final String FOLDER = ".update";
    /** Set by jpackage launchers for their own use; a fresh launcher must not see it. */
    private static final String LAUNCHER_VARIABLE = "_JPACKAGE_LAUNCHER";

    private final Path target, dir;
    /** Starts the updated game. */
    private final List<String> launch;

    private Staging(Path target, List<String> launch) {
        this.target = target;
        this.dir = target.resolve(FOLDER);
        this.launch = launch;
    }

    static Staging begin(Path target, List<String> launch) throws UpdateException {
        Staging s = new Staging(target, launch);
        if (s.inUse()) throw new UpdateException("Another copy of the game is updating.");
        try {
            delete(s.dir);
            Files.createDirectories(s.dir);
            s.own(ProcessHandle.current().pid());
        } catch (IOException e) {
            throw new UpdateException("The game folder is read-only.", e);
        }
        return s;
    }

    /** Holds the new files; whoever prepares the update fills it. */
    Path fresh() {
        return dir.resolve("new");
    }

    Path file(String name) {
        return dir.resolve(name);
    }

    /** Runs the staged game once, without a window, to see that it loads and is the promised version. */
    void test(List<String> command, Version version) throws UpdateException {
        List<String> full = new ArrayList<>(command);
        full.add("--check-version");
        full.add(version.toString());
        Commands.Result r = Commands.run(dir, 90, environment(), full);
        if (r.ok()) return;
        System.err.println("The new version failed its test (" + r.code() + "): " + r.output());
        throw new UpdateException("The new version does not start here. This one stays.");
    }

    private static Map<String, String> environment() {
        Map<String, String> env = new HashMap<>();
        env.put(LAUNCHER_VARIABLE, null);
        return env;
    }

    /** Starts the script that waits for this process to end and then swaps the files. */
    void swapAfterExit(boolean relaunch) throws IOException {
        long pid = ProcessHandle.current().pid();
        Path script = script(Commands.WINDOWS ? "swap.ps1" : "swap.sh");
        List<String> command = new ArrayList<>();
        ProcessBuilder b = new ProcessBuilder(command).directory(target.toFile());
        b.environment().remove(LAUNCHER_VARIABLE);
        if (Commands.WINDOWS) {
            command.addAll(Commands.powershell(script.toString()));
            b.environment().remove("PSModulePath");
            b.environment().put("TC_PID", Long.toString(pid));
            b.environment().put("TC_TARGET", target.toString());
            if (relaunch) {
                b.environment().put("TC_RUN", launch.get(0));
                b.environment().put("TC_ARGS", quoted(launch.subList(1, launch.size())));
            }
            b.redirectInput(new File("NUL"));
        } else {
            command.addAll(List.of("/bin/sh", script.toString(), Long.toString(pid), target.toString()));
            if (relaunch) command.addAll(launch);
            b.redirectInput(new File("/dev/null"));
        }
        b.redirectErrorStream(true).redirectOutput(file("log.txt").toFile());
        own(b.start().pid());
    }

    /** Windows programs get one line of arguments. Paths there hold no quotes; a backslash before the closing quote counts double. */
    private static String quoted(List<String> arguments) {
        StringBuilder out = new StringBuilder();
        for (String a : arguments) {
            out.append(out.isEmpty() ? "\"" : " \"").append(a).append(a.endsWith("\\") ? "\\\"" : "\"");
        }
        return out.toString();
    }

    private Path script(String name) throws IOException {
        Path file = file(name);
        try (InputStream in = Staging.class.getResourceAsStream("/update/" + name)) {
            if (in == null) throw new IOException("missing " + name);
            Files.write(file, in.readAllBytes());
        }
        return file;
    }

    /** Clears what the last update left behind; returns "ok" or "failed" if one just ran, else null. */
    static String finishLast(Path target) {
        Staging s = new Staging(target, List.of());
        Path result = s.file("result");
        String text = null;
        try {
            if (Files.exists(result)) {
                text = Files.readString(result).strip();
                if (!text.equals("ok")) System.err.println("The last update failed: " + Files.readString(s.file("log.txt")).strip());
                Files.delete(result);
            } else if (s.inUse()) {
                return null;
            }
            delete(s.dir);
        } catch (IOException e) {
            // On Windows the script may still hold its log for a moment; the next start clears the rest.
            System.err.println("Could not clear the update folder: " + e.getMessage());
        }
        return text;
    }

    private void own(long pid) throws IOException {
        Files.writeString(file("owner"), Long.toString(pid));
    }

    /** Whether another running copy of the game, or its script, works in the folder. */
    private boolean inUse() {
        try {
            Path owner = file("owner");
            if (!Files.exists(owner)) return false;
            if (Files.getLastModifiedTime(owner).toInstant().isBefore(Instant.now().minus(Duration.ofDays(1)))) return false;
            long pid = Long.parseLong(Files.readString(owner).strip());
            return pid != ProcessHandle.current().pid() && ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false);
        } catch (IOException | NumberFormatException e) {
            return false;
        }
    }

    static void delete(Path root) throws IOException {
        if (!Files.exists(root, LinkOption.NOFOLLOW_LINKS)) return;
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes a) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException e) throws IOException {
                if (e != null) throw e;
                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
