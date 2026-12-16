package io.github.lucasstml.towerrogue.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Translation at the point where text is drawn. The game is written in English; {@link Draw} passes
 * every string through {@link #t}, which looks it up in {@code /lang/<code>.txt}.
 *
 * <p>The file holds {@code English = Translation} lines. {@code #} stands for any number and
 * {@code {}} for any text (itself translated), so one line covers "Wave 1 / 4" or "Boss: Kraken".
 * Text without an entry is tried piece by piece (around "·", wide gaps and commas) and finally
 * shown in English.
 */
public final class Lang {
    public static final List<String> CODES = List.of("en", "pt");
    public static final List<String> NAMES = List.of("English", "Português");

    private static final Pattern NUMBER = Pattern.compile("\\d+(?:[.,:]\\d+)*");
    private static final Pattern PIECES = Pattern.compile("\\s+·\\s+|\\s{2,}");
    private static final Pattern COMMAS = Pattern.compile(", ");

    /** @param text per capture group: true for {@code {}}, false for {@code #} */
    private record Template(Pattern pattern, String target, int fixed, List<Boolean> text) {
    }

    private static final Map<String, String> EXACT = new HashMap<>();
    private static final List<Template> TEMPLATES = new ArrayList<>();
    private static final Map<String, String> CACHE = new HashMap<>();
    private static String code = "en";
    /** When set, collects every drawn text without a translation (developer tool). */
    static Set<String> missing;

    private Lang() {
    }

    public static String code() {
        return code;
    }

    /** Portuguese on Portuguese systems, English everywhere else. */
    public static String systemDefault() {
        return Locale.getDefault().getLanguage().equals("pt") ? "pt" : "en";
    }

    public static synchronized void use(String newCode) {
        if (newCode.equals(code)) return;
        code = newCode;
        EXACT.clear();
        TEMPLATES.clear();
        CACHE.clear();
        if (code.equals("en")) return;
        try (InputStream in = Lang.class.getResourceAsStream("/lang/" + code + ".txt")) {
            if (in == null) throw new IOException("missing file");
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line = r.readLine(); line != null; line = r.readLine()) {
                int eq = line.indexOf(" = ");
                if (line.startsWith("//") || eq < 0) continue;
                add(line.substring(0, eq), line.substring(eq + 3));
            }
        } catch (IOException e) {
            System.err.println("Could not load language " + code + ": " + e.getMessage());
        }
        TEMPLATES.sort((a, b) -> Integer.compare(b.fixed(), a.fixed()));
    }

    private static void add(String from, String to) {
        EXACT.put(from, to);
        if (!from.contains("{}")) return;
        StringBuilder re = new StringBuilder();
        String rest = from;
        int fixed = 0;
        List<Boolean> text = new ArrayList<>();
        while (!rest.isEmpty()) {
            if (rest.startsWith("{}")) {
                re.append("(.+?)");
                text.add(true);
                rest = rest.substring(2);
            } else if (rest.charAt(0) == '#') {
                re.append("(\\d+(?:[.,:]\\d+)*)");
                text.add(false);
                rest = rest.substring(1);
            } else {
                re.append(Pattern.quote(rest.substring(0, 1)));
                rest = rest.substring(1);
                fixed++;
            }
        }
        TEMPLATES.add(new Template(Pattern.compile(re.toString(), Pattern.DOTALL), to, fixed, text));
    }

    /** The text in the current language. */
    public static synchronized String t(String s) {
        if (s == null || s.isEmpty() || code.equals("en")) return s;
        String hit = CACHE.get(s);
        if (hit != null) return hit;
        String out = find(s);
        if (out == null) {
            out = s;
            if (missing != null && s.chars().filter(Character::isLetter).count() > 1) missing.add(s);
        }
        if (CACHE.size() > 20000) CACHE.clear();
        CACHE.put(s, out);
        return out;
    }

    /** Marks text that is already translated (wrapped or shortened lines), so it is not looked up again. */
    static synchronized void done(String original, String translated, String line) {
        if (!original.equals(translated) || missing != null) CACHE.put(line, line);
    }

    private static String find(String s) {
        String trimmed = s.strip();
        if (!trimmed.equals(s)) {
            if (trimmed.isEmpty()) return s;
            String inner = find(trimmed);
            return inner == null ? null : s.replace(trimmed, inner);
        }
        String exact = EXACT.get(s);
        if (exact != null) return exact;
        if (s.chars().noneMatch(Character::isLetter)) return s;

        Matcher numbers = NUMBER.matcher(s);
        List<String> values = new ArrayList<>();
        while (numbers.find()) values.add(numbers.group());
        if (!values.isEmpty()) {
            String general = EXACT.get(NUMBER.matcher(s).replaceAll("#"));
            if (general != null) return fill(general, values, List.of());
        }
        for (Template t : TEMPLATES) {
            Matcher m = t.pattern().matcher(s);
            if (!m.matches()) continue;
            List<String> nums = new ArrayList<>(), texts = new ArrayList<>();
            for (int i = 1; i <= m.groupCount(); i++) {
                if (t.text().get(i - 1)) texts.add(inner(m.group(i)));
                else nums.add(m.group(i));
            }
            return fill(t.target(), nums, texts);
        }
        return pieces(s, PIECES.matcher(s).find() ? PIECES : COMMAS);
    }

    private static String inner(String g) {
        String r = find(g);
        return r == null ? g : r;
    }

    private static String pieces(String s, Pattern separator) {
        Matcher m = separator.matcher(s);
        StringBuilder out = new StringBuilder();
        int from = 0;
        boolean any = false, all = true;
        while (true) {
            boolean more = m.find(from);
            String part = s.substring(from, more ? m.start() : s.length());
            if (from == 0 && !more) return null;
            String r = part.isEmpty() ? part : find(part);
            if (r == null) all = false;
            else any = true;
            out.append(r == null ? part : r);
            if (!more) break;
            out.append(m.group());
            from = m.end();
        }
        return any && (all || missing == null) ? out.toString() : null;
    }

    private static String fill(String target, List<String> numbers, List<String> texts) {
        StringBuilder out = new StringBuilder();
        int n = 0, t = 0;
        for (int i = 0; i < target.length(); i++) {
            char c = target.charAt(i);
            if (c == '#' && n < numbers.size()) {
                out.append(numbers.get(n++));
            } else if (c == '{' && target.startsWith("{}", i) && t < texts.size()) {
                out.append(texts.get(t++));
                i++;
            } else if (c == '{' && i + 2 < target.length() && target.charAt(i + 2) == '}' && target.charAt(i + 1) - '1' < texts.size()) {
                out.append(texts.get(target.charAt(i + 1) - '1'));
                i += 2;
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    static synchronized void collect() {
        missing = new TreeSet<>();
    }
}
