package io.github.lucasstml.towerrogue.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.awt.font.TextAttribute;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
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

    public static Font font(int size) {
        Font f = size <= 11 ? SMALL : size <= 18 ? BODY : size <= 22 ? SMALL : size <= 31 ? BODY : SMALL;
        int k = size <= 18 ? 1 : size <= 31 ? 2 : Math.max(3, Math.round(size * 0.714f / 7));
        return get(f, SANS, Font.PLAIN, size, k, 0);
    }

    public static Font bold(int size) {
        Font f = size <= 11 ? SMALL_BOLD : size <= 15 ? BODY_BOLD : size <= 22 ? SLAB : size <= 30 ? BODY_BOLD : SLAB;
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
