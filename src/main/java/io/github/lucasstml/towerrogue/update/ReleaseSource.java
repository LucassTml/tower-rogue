package io.github.lucasstml.towerrogue.update;

import io.github.lucasstml.towerrogue.json.JsonObject;
import io.github.lucasstml.towerrogue.json.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Updates the packaged game (the zip with its own Java) from the releases on GitHub. */
final class ReleaseSource implements UpdateSource {
    static final String REPOSITORY = "LucassTml/tower-rogue";
    static final String PAGE = "https://github.com/" + REPOSITORY + "/releases/latest";
    private static final String NAME = "TwiceCursed", SUMS = "SHA256SUMS.txt";
    private static final String DAMAGED = "The download came out damaged. Nothing was changed.";
    private static final String READ_ONLY = "The game folder is read-only.";
    /** What our zip puts into {@code lib} on Linux; anything else there is not ours to move. */
    private static final Set<String> LIB = Set.of("app", "runtime", "libapplauncher.so", NAME + ".png");

    private record Release(String tag, Version version, String asset, long size, boolean sums) {
    }

    private final Path root;
    private final Http http = new Http();
    private final Version current;

    private ReleaseSource(Path root) {
        this.root = root;
        Version pretended = http.testing() ? Version.parse(System.getProperty("towerrogue.update.from")) : null;
        this.current = pretended != null ? pretended : Version.current();
    }

    /** The source for a jar inside a packaged game, or null if it is somewhere else. */
    static ReleaseSource of(Path jar) {
        Path app = jar.getParent();
        if (app == null || app.getParent() == null || !app.getFileName().toString().equals("app")) return null;
        Path root = Commands.WINDOWS ? app.getParent() : app.getParent().getParent();
        return root != null && Files.exists(launcher(root)) ? new ReleaseSource(root) : null;
    }

    private static Path launcher(Path root) {
        return Commands.WINDOWS ? root.resolve(NAME + ".exe") : root.resolve("bin").resolve(NAME);
    }

    Path root() {
        return root;
    }

    @Override
    public String installed() {
        return current.toString();
    }

    @Override
    public Found check() throws UpdateException {
        Release r = latest();
        return r.version.compareTo(current) > 0 ? found(r) : null;
    }

    private Found found(Release r) {
        String blocked = null;
        if (r.size <= 0) blocked = "There is no download for this system.";
        else if (!r.sums) blocked = "This release has no checksums to verify it with.";
        else if (!Files.isWritable(root)) blocked = READ_ONLY;
        else if (!onlyOurs()) blocked = "The game folder is mixed with other programs.";
        return new Found(r.version, 0, blocked, blocked != null);
    }

    private Release latest() throws UpdateException {
        String json = http.text("api.github.com", "/repos/" + REPOSITORY + "/releases/latest", 2_000_000);
        try {
            JsonObject o = (JsonObject) JsonParser.parse(json);
            String tag = o.getString("tag_name").strip();
            Version version = Version.parse(tag);
            if (version == null) throw UpdateException.answered("No update information: private, or nothing released yet.");
            String asset = NAME + "-" + tag + (Commands.WINDOWS ? "-windows.zip" : "-linux.zip");
            long size = 0;
            boolean sums = false;
            for (JsonObject a : o.getArray("assets").objects()) {
                if (a.getString("name").equals(asset)) size = a.getLong("size");
                sums |= a.getString("name").equals(SUMS);
            }
            return new Release(tag, version, asset, size, sums);
        } catch (RuntimeException e) {
            throw new UpdateException("The server sent something unexpected.", e);
        }
    }

    @Override
    public Staging prepare(Found wanted, Progress progress) throws UpdateException {
        Release r = latest();
        Found found = found(r);
        if (found.blocked() != null) throw UpdateException.withPage(found.blocked());
        if (r.version.compareTo(current) <= 0) throw new UpdateException("The server sent something unexpected.");
        Path play = root.resolve("play.sh");
        Staging s = begin(List.of((!Commands.WINDOWS && Files.exists(play) ? play : launcher(root)).toString()));
        try {
            if (Files.getFileStore(root).getUsableSpace() < r.size * 4) throw new UpdateException("There is not enough space on the disk.");
            String base = "/" + REPOSITORY + "/releases/download/" + r.tag + "/";
            String sum = checksum(http.text("github.com", base + SUMS, 100_000), r.asset);
            Path zip = s.file("download.zip");
            http.download("github.com", base + r.asset, zip, r.size, progress);
            if (!sha256(zip).equals(sum)) throw new UpdateException(DAMAGED);
            Path unpacked = s.file("unpacked");
            Unzip.unpack(zip, unpacked, progress);
            Files.delete(zip);
            if (!Files.isRegularFile(launcher(unpacked.resolve(NAME)))) throw new IOException("no game inside");
            Files.move(unpacked.resolve(NAME), s.fresh());
        } catch (IOException e) {
            throw new UpdateException(DAMAGED, e);
        }
        progress.at("Testing the new version", -1);
        s.test(List.of(launcher(s.fresh()).toString()), r.version);
        return s;
    }

    private Staging begin(List<String> launch) throws UpdateException {
        try {
            return Staging.begin(root, launch);
        } catch (UpdateException e) {
            throw e.getCause() == null ? e : UpdateException.withPage(READ_ONLY);
        }
    }

    /** On Linux the folders are called bin and lib, so someone may have unpacked the zip over other things. */
    private boolean onlyOurs() {
        if (Commands.WINDOWS) return true;
        try (Stream<Path> bin = Files.list(root.resolve("bin")); Stream<Path> lib = Files.list(root.resolve("lib"))) {
            return bin.allMatch(p -> p.getFileName().toString().equals(NAME)) && lib.allMatch(p -> LIB.contains(p.getFileName().toString()));
        } catch (IOException e) {
            return false;
        }
    }

    private static String checksum(String sums, String asset) throws UpdateException {
        Matcher m = Pattern.compile("(?m)^([0-9a-fA-F]{64}) [ *]" + Pattern.quote(asset) + "\\r?$").matcher(sums);
        if (!m.find()) throw UpdateException.withPage("This release has no checksums to verify it with.");
        return m.group(1).toLowerCase(Locale.ROOT);
    }

    private static String sha256(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            MessageDigest d = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[65536];
            for (int n = in.read(buffer); n >= 0; n = in.read(buffer)) d.update(buffer, 0, n);
            return HexFormat.of().formatHex(d.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new IOException(e);
        }
    }
}
