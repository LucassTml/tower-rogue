package io.github.lucasstml.towerrogue.ui;

import io.github.lucasstml.towerrogue.content.NodeType;
import io.github.lucasstml.towerrogue.ui.pixel.Sprites;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * Pixel icons from {@code sprites/ui} (tools/art/ui.py). Every icon exists as a 16-pixel drawing and
 * most also as a 12-pixel one; the version and whole-number zoom closest to the requested size is
 * used, so pixels stay square. Available names: heart coin mana essence star lock sword skull bag
 * chest crown trophy dice clock scroll arrow gear book hero question check cross shield flag eye
 * bolt speaker door campfire.
 */
public final class Icons {
    private static final Map<String, BufferedImage> RECOLORED = new HashMap<>();

    private Icons() {
    }

    /** Draws icon {@code name} in its own colours, centred and about {@code size} pixels large. */
    public static void sprite(Graphics2D g, String name, double cx, double cy, double size) {
        sprite(g, name, cx, cy, size, 1);
    }

    public static void sprite(Graphics2D g, String name, double cx, double cy, double size, double alpha) {
        paint(g, name, cx, cy, size, 0, null, alpha, false);
    }

    /** Same icon recoloured to shades of {@code c} (whose alpha is kept). */
    public static void sprite(Graphics2D g, String name, double cx, double cy, double size, Color c) {
        paint(g, name, cx, cy, size, 0, c, c.getAlpha() / 255.0, false);
    }

    /** Arrow pointing left when {@code left} is set (page buttons, back links). */
    public static void arrow(Graphics2D g, double cx, double cy, double size, boolean left) {
        paint(g, "arrow", cx, cy, size, 0, null, 1, left);
    }

    private static void paint(Graphics2D g, String name, double cx, double cy, double size, double time, Color tint, double alpha, boolean flip) {
        String best = null;
        double bestError = 1e9;
        int zoom = 1;
        for (String v : new String[]{"ui/" + name, "ui/" + name + "_s", "ui/" + name + "_t", "ui/" + name + "_l"}) {
            Sprites.Sprite s = Sprites.get(v);
            if (s == null) continue;
            int k = Math.max(1, (int) Math.round(size / s.fh()));
            double error = Math.abs(k * s.fh() - size) + (k == 1 && s.fh() > 8 ? 2 : 0) + k * 0.4;
            if (error < bestError) {
                bestError = error;
                best = v;
                zoom = k;
            }
        }
        if (best == null || alpha <= 0.01) return;
        Sprites.Sprite s = Sprites.get(best);
        int frame = s.frameAt(time, 7);
        BufferedImage img = tint == null ? s.frame(frame) : recolored(best, s, frame, tint.getRGB() & 0xFFFFFF);
        Composite old = g.getComposite();
        if (alpha < 0.99) {
            float base = old instanceof AlphaComposite a ? a.getAlpha() : 1;
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (base * alpha)));
        }
        Sprites.draw(g, img, cx, cy, zoom, flip);
        g.setComposite(old);
    }

    /** Keeps the drawing's light and dark but takes the hue from {@code rgb}; the ink outline is untouched. */
    private static BufferedImage recolored(String name, Sprites.Sprite s, int frame, int rgb) {
        return RECOLORED.computeIfAbsent(name + frame + ":" + rgb, k -> {
            BufferedImage src = s.frame(frame), out = new BufferedImage(s.fw(), s.fh(), BufferedImage.TYPE_INT_ARGB);
            Color c = new Color(rgb);
            for (int y = 0; y < s.fh(); y++) {
                for (int x = 0; x < s.fw(); x++) {
                    int p = src.getRGB(x, y);
                    if (p >>> 24 == 0) continue;
                    double l = (((p >> 16) & 255) * 0.35 + ((p >> 8) & 255) * 0.5 + (p & 255) * 0.15) / 255;
                    if ((p & 0xFFFFFF) != 0x1B1018) p = Theme.shade(c, Math.min(1.75, 0.12 + l * 1.18)).getRGB();
                    out.setRGB(x, y, p);
                }
            }
            return out;
        });
    }

    public static void heart(Graphics2D g, double cx, double cy, double s, Color c) {
        if (c.equals(Theme.HP)) sprite(g, "heart", cx, cy, s);
        else sprite(g, "heart", cx, cy, s, c);
    }

    public static void coin(Graphics2D g, double cx, double cy, double s) {
        sprite(g, "coin", cx, cy, s);
    }

    public static void mana(Graphics2D g, double cx, double cy, double s) {
        sprite(g, "mana", cx, cy, s);
    }

    /** Essence (meta currency): a faceted violet gem. */
    public static void essence(Graphics2D g, double cx, double cy, double s) {
        sprite(g, "essence", cx, cy, s);
    }

    /** @param r radius, so the icon is about {@code 2r} wide */
    public static void star(Graphics2D g, double cx, double cy, double r, Color c) {
        if (c.equals(Theme.GOLD)) sprite(g, "star", cx, cy, r * 2);
        else sprite(g, "star", cx, cy, r * 2, c);
    }

    public static Path2D starShape(double cx, double cy, double outer, double inner, int points, double rot) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < points * 2; i++) {
            double a = rot + i * Math.PI / points;
            double r = i % 2 == 0 ? outer : inner;
            if (i == 0) p.moveTo(cx + Math.cos(a) * r, cy + Math.sin(a) * r);
            else p.lineTo(cx + Math.cos(a) * r, cy + Math.sin(a) * r);
        }
        p.closePath();
        return p;
    }

    public static void lock(Graphics2D g, double cx, double cy, double s, Color c) {
        sprite(g, "lock", cx, cy, s, c);
    }

    /** Map node icon in its own colours; pale greys (visited nodes) wash it out, and alpha fades it. */
    public static void node(Graphics2D g, NodeType type, double cx, double cy, double s, Color c) {
        String name = switch (type) {
            case COMBAT -> "sword";
            case ELITE -> "skull";
            case EVENT -> "question";
            case SHOP -> "bag";
            case REST -> "campfire";
            case TREASURE -> "chest";
            case BOSS -> "crown";
        };
        int hi = Math.max(c.getRed(), Math.max(c.getGreen(), c.getBlue())), lo = Math.min(c.getRed(), Math.min(c.getGreen(), c.getBlue()));
        if (type == NodeType.ELITE || hi - lo < 12) sprite(g, name, cx, cy, s, c);
        else sprite(g, name, cx, cy, s, c.getAlpha() / 255.0);
    }

    public static void sword(Graphics2D g, double cx, double cy, double s, Color c) {
        sprite(g, "sword", cx, cy, s, c);
    }

    public static void skull(Graphics2D g, double cx, double cy, double s, Color c) {
        sprite(g, "skull", cx, cy, s, c);
    }

    public static void bag(Graphics2D g, double cx, double cy, double s, Color c) {
        sprite(g, "bag", cx, cy, s, c);
    }

    public static void chest(Graphics2D g, double cx, double cy, double s, Color c) {
        sprite(g, "chest", cx, cy, s, c);
    }

    public static void crown(Graphics2D g, double cx, double cy, double s, Color c) {
        sprite(g, "crown", cx, cy, s, c);
    }

    /** Animated campfire; the flames keep their own colours, only the alpha of {@code c} is used. */
    public static void campfire(Graphics2D g, double cx, double cy, double s, Color c, double time) {
        paint(g, "campfire", cx, cy, s, time, null, c.getAlpha() / 255.0, false);
    }
}
