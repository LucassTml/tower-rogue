package io.github.lucasstml.towerrogue.update;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** Runs other programs as an argument list (never through a shell), without input and with a time limit. */
final class Commands {
    static final boolean WINDOWS = System.getProperty("os.name", "").startsWith("Windows");
    static final int NOT_FOUND = 127, TIMEOUT = 124;

    /** @param code exit code, {@link #NOT_FOUND} or {@link #TIMEOUT} */
    record Result(int code, String output) {
        boolean ok() {
            return code == 0;
        }
    }

    /** Windows PowerShell running a script file, by its full path so that no other program can stand in for it. */
    static List<String> powershell(String script) {
        String windows = System.getenv().getOrDefault("SystemRoot", "C:\\Windows");
        return List.of(windows + "\\System32\\WindowsPowerShell\\v1.0\\powershell.exe", "-NoProfile", "-NonInteractive",
                "-ExecutionPolicy", "Bypass", "-WindowStyle", "Hidden", "-File", script);
    }

    private Commands() {
    }

    /** @param env variables to set; an empty value stays an empty variable, null removes it */
    static Result run(Path dir, int seconds, Map<String, String> env, List<String> command) {
        ProcessBuilder b = new ProcessBuilder(command).directory(dir.toFile()).redirectErrorStream(true);
        env.forEach((k, v) -> {
            if (v == null) b.environment().remove(k);
            else b.environment().put(k, v);
        });
        Process p;
        try {
            p = b.start();
        } catch (IOException e) {
            return new Result(NOT_FOUND, String.valueOf(e.getMessage()));
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Thread reader = new Thread(() -> copy(p.getInputStream(), out), "command-output");
        reader.setDaemon(true);
        reader.start();
        try {
            p.getOutputStream().close();
        } catch (IOException ignored) {
            // it ended already
        }
        try {
            boolean ended = p.waitFor(seconds, TimeUnit.SECONDS);
            if (!ended) {
                p.descendants().forEach(ProcessHandle::destroyForcibly);
                p.destroyForcibly().waitFor(5, TimeUnit.SECONDS);
            }
            reader.join(2000);
            return new Result(ended ? p.exitValue() : TIMEOUT, text(out));
        } catch (InterruptedException e) {
            p.destroyForcibly();
            Thread.currentThread().interrupt();
            return new Result(TIMEOUT, text(out));
        }
    }

    private static void copy(InputStream in, ByteArrayOutputStream out) {
        byte[] buffer = new byte[8192];
        try {
            for (int n = in.read(buffer); n >= 0; n = in.read(buffer)) {
                synchronized (out) {
                    if (out.size() < 1_000_000) out.write(buffer, 0, n);
                }
            }
        } catch (IOException ignored) {
            // the process is gone
        }
    }

    private static String text(ByteArrayOutputStream out) {
        synchronized (out) {
            return out.toString(StandardCharsets.UTF_8).strip();
        }
    }
}
