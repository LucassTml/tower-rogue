package io.github.lucasstml.towerrogue.update;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Unpacks a zip into an empty folder. An entry that would land anywhere else spoils the whole archive. */
final class Unzip {
    private static final long MAX_BYTES = 1L << 30;
    private static final int MAX_ENTRIES = 20_000;

    private Unzip() {
    }

    static void unpack(Path zip, Path folder, UpdateSource.Progress progress) throws IOException {
        Path root = folder.toAbsolutePath().normalize();
        Files.createDirectories(root);
        byte[] buffer = new byte[65536];
        long total = 0;
        try (ZipFile z = new ZipFile(zip.toFile())) {
            if (z.size() > MAX_ENTRIES) throw new IOException("too many entries");
            // Look at every name first, so that a bad archive leaves nothing behind.
            for (Enumeration<? extends ZipEntry> all = z.entries(); all.hasMoreElements(); ) place(root, all.nextElement());
            int done = 0;
            for (Enumeration<? extends ZipEntry> all = z.entries(); all.hasMoreElements(); ) {
                ZipEntry e = all.nextElement();
                progress.at("Unpacking", done++ / (double) z.size());
                Path target = place(root, e);
                if (e.isDirectory() || e.getName().endsWith("\\")) {
                    Files.createDirectories(target);
                    continue;
                }
                Files.createDirectories(target.getParent());
                boolean first = true, program = false;
                try (InputStream in = z.getInputStream(e); OutputStream out = Files.newOutputStream(target, StandardOpenOption.CREATE_NEW)) {
                    for (int n = in.readNBytes(buffer, 0, buffer.length); n > 0; n = in.readNBytes(buffer, 0, buffer.length)) {
                        if (first) program = program(buffer, n);
                        first = false;
                        total += n;
                        if (total > MAX_BYTES) throw new IOException("too large");
                        out.write(buffer, 0, n);
                    }
                }
                if (program && !Commands.WINDOWS && !target.toFile().setExecutable(true, false)) throw new IOException("cannot mark " + target);
            }
        }
    }

    private static Path place(Path root, ZipEntry e) throws IOException {
        // Some Windows tools write backslashes.
        String name = e.getName().replace('\\', '/');
        boolean bad = name.isEmpty() || name.startsWith("/") || name.indexOf(':') >= 0 || name.indexOf('\0') >= 0;
        for (String part : name.split("/")) bad |= part.equals("..") || part.equals(".");
        try {
            Path target = root.resolve(name).normalize();
            if (!bad && target.startsWith(root) && !target.equals(root)) return target;
        } catch (InvalidPathException ignored) {
            // reported below
        }
        throw new IOException("unsafe entry " + e.getName());
    }

    /** Zip permissions are out of reach for java.util.zip, but Linux programs and scripts show by their first bytes. */
    private static boolean program(byte[] b, int n) {
        return n > 4 && (b[0] == 0x7F && b[1] == 'E' && b[2] == 'L' && b[3] == 'F' || b[0] == '#' && b[1] == '!');
    }
}
