package io.github.lucasstml.towerrogue.update;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Updates a game that was built from its own git checkout: fetch, fast-forward, build into a separate
 * folder. Local work always wins; with changed files or own commits there is no update.
 */
final class GitSource implements UpdateSource {
    private static final String JAR = "TwiceCursed.jar";
    private static final String UPSTREAM = "@{upstream}", VERSION_FILE = "src/main/resources/version.txt";

    private final Path root, build, jar;
    /** Written before a pull. While it is newer than the jar, the sources are ahead of the game. */
    private final Path pulled;

    private GitSource(Path jar) {
        this.jar = jar;
        this.build = jar.getParent();
        this.root = build.getParent();
        this.pulled = build.resolve("pulled");
    }

    /** The source for {@code <checkout>/build/TwiceCursed.jar}, or null if the jar is somewhere else. */
    static GitSource of(Path jar) {
        Path build = jar.getParent(), root = build == null ? null : build.getParent();
        if (root == null || !jar.getFileName().toString().equals(JAR) || !build.getFileName().toString().equals("build")) return null;
        return Files.exists(root.resolve(".git")) && Files.exists(root.resolve(script())) ? new GitSource(jar) : null;
    }

    private static String script() {
        return Commands.WINDOWS ? "build.ps1" : "build.sh";
    }

    Path folder() {
        return build;
    }

    @Override
    public String installed() {
        return git(10, "rev-parse", "HEAD").output() + (unfinished() ? " unbuilt" : "");
    }

    private boolean unfinished() {
        try {
            return Files.exists(pulled) && Files.getLastModifiedTime(pulled).compareTo(Files.getLastModifiedTime(jar)) > 0;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public Found check() throws UpdateException {
        Commands.Result inside = git(10, "rev-parse", "--is-inside-work-tree");
        if (inside.code() == Commands.NOT_FOUND) throw new UpdateException("Git is not installed.");
        if (!inside.ok()) throw failed("Git cannot read this folder.", inside);
        if (!git(10, "rev-parse", "--verify", "--quiet", UPSTREAM).ok()) {
            throw UpdateException.answered("This copy does not follow a remote branch.");
        }
        Commands.Result fetch = git(90, "fetch", "--quiet");
        if (!fetch.ok()) throw failed("Git could not reach the repository.", fetch);
        return compare();
    }

    private Found compare() throws UpdateException {
        Commands.Result count = git(20, "rev-list", "--left-right", "--count", "HEAD..." + UPSTREAM);
        String[] sides = count.output().split("\\s+");
        if (!count.ok() || sides.length != 2) throw failed("Git cannot read this folder.", count);
        int own = Integer.parseInt(sides[0]), fresh = Integer.parseInt(sides[1]);
        if (fresh == 0 && !unfinished()) return null;
        Version next = Version.parse(git(10, "show", (fresh == 0 ? "HEAD" : UPSTREAM) + ":" + VERSION_FILE).output());
        boolean renumbered = next != null && next.compareTo(Version.current()) > 0;
        return new Found(renumbered ? next : Version.current(), renumbered ? 0 : Math.max(1, fresh), blocked(own, fresh), false);
    }

    private String blocked(int own, int fresh) {
        if (own > 0 && fresh > 0) return "Your branch has commits of its own. Merge by hand.";
        Commands.Result status = git(30, "status", "--porcelain");
        if (!status.ok() || !status.output().isEmpty()) return "You changed files here. Commit or stash them first.";
        if (ownJdk() == null && !Commands.run(root, 20, Map.of(), List.of("javac", "-version")).ok()) {
            return "Building it needs a JDK, version 21 or newer.";
        }
        return null;
    }

    @Override
    public Staging prepare(Found wanted, Progress progress) throws UpdateException {
        progress.at("Asking git", -1);
        Found found = check();
        if (found == null) throw new UpdateException("This is already the newest version.");
        if (found.blocked() != null) throw new UpdateException(found.blocked());
        Staging s = Staging.begin(build, launch());
        boolean behind = unfinished();
        String head = git(10, "rev-parse", "HEAD").output();
        try {
            Files.writeString(pulled, "The sources are newer than the jar until it is built again.\n");
        } catch (IOException e) {
            throw new UpdateException("The game folder is read-only.", e);
        }
        Commands.Result pull = git(180, "pull", "--ff-only", "--no-rebase", "--quiet");
        if (!pull.ok()) {
            if (!behind && head.equals(git(10, "rev-parse", "HEAD").output())) pulled.toFile().delete();
            throw failed("Git could not update this copy. Your files are as they were.", pull);
        }

        progress.at("Building", -1);
        Path out = s.file("build");
        List<String> command = new ArrayList<>(Commands.WINDOWS ? Commands.powershell(root.resolve(script()).toString()) : List.of("/bin/sh", script()));
        if (Commands.WINDOWS) command.add("-Out");
        command.add(out.toString());
        Commands.Result built = Commands.run(root, 600, buildEnvironment(), command);
        if (!built.ok() || !Files.exists(out.resolve(JAR))) throw failed("The new version does not build. This one stays.", built);

        progress.at("Testing the new version", -1);
        Path made = out.resolve(JAR);
        s.test(List.of(java(), "-jar", made.toString()), versionInTree());
        try {
            Files.createDirectory(s.fresh());
            Files.move(made, s.fresh().resolve(JAR));
            Staging.delete(out);
        } catch (IOException e) {
            throw new UpdateException("The new version does not build. This one stays.", e);
        }
        return s;
    }

    private Version versionInTree() throws UpdateException {
        try {
            Version v = Version.parse(Files.readString(root.resolve(VERSION_FILE)));
            if (v != null) return v;
        } catch (IOException ignored) {
            // reported below
        }
        throw new UpdateException("The new version does not build. This one stays.");
    }

    private List<String> launch() {
        List<String> command = new ArrayList<>();
        command.add(java());
        String home = System.getProperty("towerrogue.home");
        if (home != null) command.add("-Dtowerrogue.home=" + Path.of(home).toAbsolutePath());
        command.add("-jar");
        command.add(jar.toString());
        return command;
    }

    private static String java() {
        Path bin = Path.of(System.getProperty("java.home"), "bin");
        // javaw is the one without a console window.
        return bin.resolve(Commands.WINDOWS ? "javaw.exe" : "java").toString();
    }

    /** The bin folder of the running Java if it can compile, or null. */
    private static Path ownJdk() {
        Path bin = Path.of(System.getProperty("java.home"), "bin");
        return Files.exists(bin.resolve(Commands.WINDOWS ? "javac.exe" : "javac")) ? bin : null;
    }

    private static Map<String, String> buildEnvironment() {
        Map<String, String> env = new HashMap<>();
        env.put("PSModulePath", null);
        Path jdk = ownJdk();
        if (jdk != null) env.put("PATH", jdk + File.pathSeparator + System.getenv().getOrDefault("PATH", ""));
        return env;
    }

    private Commands.Result git(int seconds, String... arguments) {
        List<String> command = new ArrayList<>(List.of("git"));
        command.addAll(List.of(arguments));
        Map<String, String> env = new HashMap<>();
        // Never wait for someone to type a password.
        env.put("GIT_TERMINAL_PROMPT", "0");
        env.put("GIT_ASKPASS", "");
        env.put("SSH_ASKPASS_REQUIRE", "never");
        env.put("GCM_INTERACTIVE", "never");
        env.put("GIT_OPTIONAL_LOCKS", "0");
        for (String name : List.of("GIT_DIR", "GIT_WORK_TREE", "GIT_INDEX_FILE")) env.put(name, null);
        if (System.getenv("GIT_SSH_COMMAND") == null && arguments[0].matches("fetch|pull") && !git(10, "config", "core.sshCommand").ok()) {
            env.put("GIT_SSH_COMMAND", "ssh -o BatchMode=yes");
        }
        return Commands.run(root, seconds, env, command);
    }

    private static UpdateException failed(String message, Commands.Result r) {
        return new UpdateException(message, new IOException("exit code " + r.code() + "\n" + r.output()));
    }
}
