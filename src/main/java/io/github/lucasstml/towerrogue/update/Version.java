package io.github.lucasstml.towerrogue.update;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A release number. The one of this build comes from {@code /version.txt}, the only place it is written down. */
public record Version(int major, int minor, int patch) implements Comparable<Version> {
    private static final Pattern FORMAT = Pattern.compile("v?(\\d{1,5})(?:\\.(\\d{1,5}))?(?:\\.(\\d{1,5}))?");
    private static final Comparator<Version> ORDER =
            Comparator.comparingInt(Version::major).thenComparingInt(Version::minor).thenComparingInt(Version::patch);
    private static final Version CURRENT = read();

    /** Reads "3.2.0", "3.2" or "v3.2"; null for anything else, test releases such as "3.3-beta" included. */
    public static Version parse(String text) {
        Matcher m = FORMAT.matcher(text == null ? "" : text.strip());
        return m.matches() ? new Version(part(m, 1), part(m, 2), part(m, 3)) : null;
    }

    private static int part(Matcher m, int group) {
        return m.group(group) == null ? 0 : Integer.parseInt(m.group(group));
    }

    public static Version current() {
        return CURRENT;
    }

    private static Version read() {
        try (InputStream in = Version.class.getResourceAsStream("/version.txt")) {
            Version v = in == null ? null : parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            if (v != null) return v;
        } catch (IOException e) {
            System.err.println("Could not read version.txt: " + e.getMessage());
        }
        return new Version(0, 0, 0);
    }

    /** Short form for the player: 3.2 instead of 3.2.0. */
    /** Major and minor only, for the "Alpha v3.2" line players see. */
    public String shortLabel() {
        return major + "." + minor;
    }

    public String label() {
        return major + "." + minor + (patch == 0 ? "" : "." + patch);
    }

    @Override
    public int compareTo(Version o) {
        return ORDER.compare(this, o);
    }

    @Override
    public String toString() {
        return major + "." + minor + "." + patch;
    }
}
