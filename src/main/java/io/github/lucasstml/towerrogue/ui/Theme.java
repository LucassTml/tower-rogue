package io.github.lucasstml.towerrogue.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.awt.font.TextAttribute;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Palette and fonts. One place to restyle the whole game. */
public final class Theme {
    public static final Color BG = new Color(0x16100F);
    public static final Color BG_ALT = new Color(0x211816);
    public static final Color PANEL = new Color(0x31241F);
    public static final Color PANEL_LIGHT = new Color(0x48352B);
    public static final Color BORDER = new Color(0x6B4E3C);
    public static final Color BORDER_LIGHT = new Color(0x9A7657);
    public static final Color TEXT = new Color(0xF6EAD0);
    public static final Color TEXT_DIM = new Color(0xDCCBAF);
    public static final Color TEXT_FAINT = new Color(0xB29C86);
    public static final Color GOLD = new Color(0xF2BF4C);
    public static final Color MANA = new Color(0x72B8F0);
    public static final Color HP = new Color(0xDE4F4A);
    public static final Color GOOD = new Color(0xA2D060);
    public static final Color BAD = new Color(0xF0705C);
    public static final Color ELITE = new Color(0xF09A3A);
    public static final Color BOSS = new Color(0xCB86EA);
    /** Outline colour shared by every sprite, panel and shadow. */
    public static final Color INK = new Color(0x1B1018);
    /** Sunken areas: list rows, card art wells, text fields. */
    public static final Color WELL = new Color(0x1E1514);
    /** Pale paper for {@link Draw#parchment}; write on it with {@link #INK}. */
    public static final Color PARCHMENT = new Color(0xDCC49A);

    private static final String SANS = pick("Segoe UI", "Helvetica Neue", "Arial", "SansSerif");
    private static final String SERIF = pick("Georgia", "Palatino Linotype", "Times New Roman", "Serif");
    /** Pixel designs (tools/art/font.py), all drawn on a 16-pixel em so size 16·k is crisp. Null when missing. */
    private static final Font SMALL = load("ink_small"), SMALL_BOLD = load("ink_small_bold"),
            BODY = load("ink_body"), BODY_BOLD = load("ink_body_bold"), SLAB = load("ink_title");
    /** DejaVu Sans (free licence, fonts/DEJAVU-LICENSE.txt): smooth faces that stay sharp at any window size. */
    private static final Font SANS_FONT = load("dejavu_sans"), SANS_FONT_BOLD = load("dejavu_sans_bold");
    /** Text font choices in Settings, in order. */
    public static final List<String> FONT_NAMES = List.of("Pixel (original)", "Pixel bold", "Clean", "Readable, large",
            "Pixel serif", "Pixel typewriter", "Storybook");
    public static final List<String> FONT_NOTES = List.of("The game's pixel letters", "Heavier pixel letters",
            "Smooth, sharp at 1080p", "Bigger, more spaced letters", "Book letters with serifs, in pixels",
            "Typewriter letters, in pixels", "Smooth book serif, like an old tale");
    /** Pixel variants (tools/art/font.py): regular small, bold small, regular body, bold body, per style 4-6. */
    private static final Font[][] VARIANTS = {variant("serif"), variant("mono")};
    /** Noto Serif (free licence in fonts/NOTO-LICENSE.txt) for the Storybook style. */
    private static final Font SERIF_FONT = load("noto_serif"), SERIF_FONT_BOLD = load("noto_serif_bold");

    /** Pixel versions of free typefaces (tools/art/pixelize.py): small, small bold, body, body bold. */
    private static Font[] variant(String key) {
        return new Font[]{load("px_small_" + key), load("px_small_bold_" + key), load("px_body_" + key), load("px_body_bold_" + key)};
    }

    private static boolean smoothStyle(int s) {
        return s == 2 || s == 3 || s == 6;
    }

    /** The pixel face for this slot in the chosen style (0 small, 1 small bold, 2 body, 3 body bold). */
    private static Font face(int slot, Font original) {
        if (fontStyle < 4 || fontStyle > 5) return original;
        Font f = VARIANTS[fontStyle - 4][slot];
        return f != null ? f : original;
    }
    private static int fontStyle;
    private static final Map<Integer, Font> CACHE = new HashMap<>();
    private static final Map<Float, Map<Font, Font>> RESIZED = new HashMap<>();

    private Theme() {
    }

    private static Font load(String name) {
        try (InputStream in = Theme.class.getResourceAsStream("/fonts/" + name + ".ttf")) {
            return in == null ? null : Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (IOException | FontFormatException e) {
            System.err.println("Could not load font " + name + ": " + e.getMessage());
            return null;
        }
    }

    private static String pick(String... families) {
        Set<String> available;
        try {
            available = Set.of(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        } catch (Throwable t) {
            return families[families.length - 1];
        }
        for (String f : families) if (available.contains(f)) return f;
        return families[families.length - 1];
    }

    // Requested sizes are the old sans sizes; each maps to the pixel design and whole multiple closest in height and width.

    /** Bold and title faces are already heavy; only the regular faces get thickened at in-between scales. */
    public static boolean heavyFont(Font f) {
        String n = f.getFontName().toLowerCase(java.util.Locale.ROOT);
        return f.isBold() || n.contains("bold") || n.contains("title");
    }

    public static int fontStyle() {
        return fontStyle;
    }

    /** Switches every text to one of {@link #FONT_NAMES}; titles keep the pixel slab in every style. */
    public static synchronized void useFont(int style) {
        style = Math.max(0, Math.min(FONT_NAMES.size() - 1, style));
        if (smoothStyle(style) && (style == 6 ? SERIF_FONT : SANS_FONT) == null) style = 0;
        if (style == fontStyle) return;
        fontStyle = style;
        CACHE.clear();
    }

    private static Font smooth(boolean bold, int size) {
        boolean big = fontStyle == 3;
        float sz = size * (big ? 1.0f : 0.92f);
        Map<TextAttribute, Object> a = new HashMap<>();
        a.put(TextAttribute.SIZE, sz);
        a.put(TextAttribute.KERNING, TextAttribute.KERNING_ON);
        if (big) a.put(TextAttribute.TRACKING, 0.035f);
        Font regular = fontStyle == 6 ? SERIF_FONT : SANS_FONT, heavy = fontStyle == 6 ? SERIF_FONT_BOLD : SANS_FONT_BOLD;
        return (bold && heavy != null ? heavy : regular).deriveFont(a);
    }

    public static Font font(int size) {
        if (smoothStyle(fontStyle)) return CACHE.computeIfAbsent(size * 4, x -> smooth(false, size));
        if (fontStyle == 1) return bold(size);
        Font f = size <= 11 ? face(0, SMALL) : size <= 18 ? face(2, BODY) : size <= 22 ? face(0, SMALL) : size <= 31 ? face(2, BODY) : face(0, SMALL);
        int k = size <= 18 ? 1 : size <= 31 ? 2 : Math.max(3, Math.round(size * 0.714f / 7));
        return get(f, SANS, Font.PLAIN, size, k, 0);
    }

    public static Font bold(int size) {
        if (smoothStyle(fontStyle)) return CACHE.computeIfAbsent(size * 4 + 1, x -> smooth(true, size));
        Font f = size <= 11 ? face(1, SMALL_BOLD) : size <= 15 ? face(3, BODY_BOLD) : size <= 22 ? SLAB : size <= 30 ? face(3, BODY_BOLD) : SLAB;
        int k = size <= 22 ? 1 : size <= 30 ? 2 : Math.max(2, Math.round(size * 0.7f / 12));
        return get(f, SANS, Font.BOLD, size, k, 1);
    }

    public static Font title(int size) {
        int k = size <= 24 ? 1 : Math.max(2, Math.round(size * 0.7f / 12));
        return get(size <= 11 ? SMALL_BOLD : size <= 14 ? BODY_BOLD : SLAB, SERIF, Font.BOLD, size, k, 2);
    }

    private static Font get(Font pixel, String family, int style, int size, int k, int slot) {
        return CACHE.computeIfAbsent(size * 4 + slot, x -> pixel != null ? sized(pixel, 16f * k) : new Font(family, style, size));
    }

    /** Pixel fonts carry kerning pairs (tools/art/font.py); Java applies them only when asked. */
    private static Font sized(Font pixel, float size) {
        return pixel.deriveFont(Map.of(TextAttribute.SIZE, size, TextAttribute.KERNING, TextAttribute.KERNING_ON));
    }

    /** Whether f is one of the pixel designs (drawn crisp, see {@link Draw}). */
    public static boolean pixel(Font f) {
        return f.getFontName().startsWith("Rogue");
    }

    /** The same pixel font at another size, cached (used to land font pixels on whole screen pixels). */
    public static Font resized(Font f, float size) {
        return RESIZED.computeIfAbsent(size, x -> new HashMap<>()).computeIfAbsent(f, x -> sized(f, size));
    }

    public static Color rgb(int rgb) {
        return new Color(rgb);
    }

    public static Color alpha(Color c, double a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) Math.max(0, Math.min(255, a * 255)));
    }

    public static Color alpha(int rgb, double a) {
        return new Color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, (int) Math.max(0, Math.min(255, a * 255)));
    }

    public static Color shade(Color c, double f) {
        if (f < 1) {
            return new Color((int) (c.getRed() * f), (int) (c.getGreen() * f), (int) (c.getBlue() * f), c.getAlpha());
        }
        double t = f - 1;
        return new Color((int) (c.getRed() + (255 - c.getRed()) * t), (int) (c.getGreen() + (255 - c.getGreen()) * t),
                (int) (c.getBlue() + (255 - c.getBlue()) * t), c.getAlpha());
    }
}
