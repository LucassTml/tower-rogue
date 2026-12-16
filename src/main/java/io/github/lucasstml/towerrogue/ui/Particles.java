package io.github.lucasstml.towerrogue.ui;

import io.github.lucasstml.towerrogue.ui.pixel.PixelBuffer;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

/**
 * Cosmetic particle system made of pixel squares. It owns its own random generator: visual
 * randomness must never consume numbers from the simulation streams, or turning effects off
 * would change gameplay. Coordinates are virtual pixels of whatever surface it is drawn on.
 */
public final class Particles {
    private static final int MAX = 1600, MAX_TEXTS = 70;

    private enum Kind { DOT, SPARK, RING, TEXT, ARC, FLASH, SHARD, SPIKE }

    private static final class P {
        Kind kind;
        double x, y, vx, vy, life, max, size, size2, gravity, delay;
        int rgb, alpha;
        Color color;
        String text;
        Font font;
        double[] pts;
    }

    private final List<P> list = new ArrayList<>();
    private final SplittableRandom rnd = new SplittableRandom(42);
    private int texts;
    /** Share of decorative particles that is emitted, 0..1. Rings, texts and lightning always show. */
    public double density = 1;

    public int count() {
        return list.size();
    }

    public void clear() {
        list.clear();
        texts = 0;
    }

    private P add(Kind kind, double x, double y, double life, Color color) {
        if (list.size() >= MAX) drop(0);
        P p = new P();
        p.kind = kind;
        p.x = x;
        p.y = y;
        p.life = p.max = life;
        p.color = color;
        p.rgb = color.getRGB() & 0xFFFFFF;
        p.alpha = color.getAlpha() + 1;
        list.add(p);
        return p;
    }

    private void drop(int i) {
        if (list.remove(i).kind == Kind.TEXT) texts--;
    }

    private int scaled(int count) {
        double n = count * Math.max(0, Math.min(1, density));
        int whole = (int) n;
        return whole + (rnd.nextDouble() < n - whole ? 1 : 0);
    }

    public void update(double dt) {
        double dragX = Math.pow(0.08, dt), dragY = Math.pow(0.2, dt);
        int keep = 0;
        for (int i = 0; i < list.size(); i++) {
            P p = list.get(i);
            if (p.delay > 0) {
                p.delay -= dt;
                list.set(keep++, p);
                continue;
            }
            p.life -= dt;
            if (p.life <= 0) {
                if (p.kind == Kind.TEXT) texts--;
                continue;
            }
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.vy += p.gravity * dt;
            p.vx *= dragX;
            if (p.kind != Kind.TEXT) p.vy *= dragY;
            list.set(keep++, p);
        }
        list.subList(keep, list.size()).clear();
    }

    /** Draws everything except floating texts on the battlefield canvas. */
    public void render(PixelBuffer b) {
        for (int i = 0; i < list.size(); i++) {
            P p = list.get(i);
            if (p.delay > 0 || p.kind == Kind.TEXT) continue;
            double t = 1 - p.life / p.max;
            int a = (int) (p.alpha * Math.min(1, (1 - t) * 1.6));
            switch (p.kind) {
                case DOT, SHARD -> b.dot(p.x, p.y, artSize(p, t), p.rgb, a);
                case SPARK -> {
                    b.dot(p.x, p.y, 1, p.rgb, a);
                    b.dot(p.x - p.vx * 0.02, p.y - p.vy * 0.02, 1, p.rgb, a / 2);
                }
                case RING -> b.ring(p.x, p.y, p.size + (p.size2 - p.size) * easeOut(t), t < 0.35 ? 3 : t < 0.7 ? 2 : 1, p.rgb, a);
                case FLASH -> {
                    double r = p.size * (0.6 + 0.4 * t);
                    if (t < 0.5) b.disc(p.x, p.y, r * 0.7, p.rgb, a);
                    b.ellipse(p.x, p.y, r, r, p.rgb, a, true);
                }
                case ARC -> {
                    for (int k = 2; k < p.pts.length; k += 2) b.line(p.pts[k - 2], p.pts[k - 1], p.pts[k], p.pts[k + 1], 2, p.rgb, a * 3 / 4);
                    for (int k = 2; k < p.pts.length; k += 2) b.line(p.pts[k - 2], p.pts[k - 1], p.pts[k], p.pts[k + 1], 1, 0xFFFFFF, a);
                }
                case SPIKE -> {
                    double len = p.size * Math.min(1, t * 6);
                    int px = PixelBuffer.snap(p.x), py = PixelBuffer.snap(p.y);
                    int hgt = (int) (len / 2);
                    for (int k = 0; k < hgt; k++) {
                        int wd = Math.max(1, (hgt - k) / 2);
                        b.rect(px - wd * 2, py - k * 2, wd * 4, 2, k % 2 == 0 ? p.rgb : PixelBuffer.mix(p.rgb, 0xFFFFFF, 90), a);
                    }
                    if (hgt > 2) b.rect(px - 2, py - hgt * 2 + 4, 2, hgt * 2 - 6, 0xFFFFFF, a);
                }
                default -> { }
            }
        }
    }

    /** Floating texts, drawn at full resolution with the surface's origin at (ox, oy). */
    public void renderTexts(Graphics2D g, double ox, double oy) {
        if (texts <= 0) return;
        for (int i = 0; i < list.size(); i++) {
            P p = list.get(i);
            if (p.kind != Kind.TEXT || p.delay > 0) continue;
            double a = Math.min(1, p.life / p.max * 2.2) * p.alpha / 256.0;
            int x = (int) Math.round(ox + p.x), y = (int) Math.round(oy + p.y);
            Color shade = Theme.alpha(0x120A12, a * 0.9);
            Draw.textCentered(g, p.text, x + 2, y + 2, p.font, shade);
            Draw.textCentered(g, p.text, x, y, p.font, Theme.alpha(p.color, a));
        }
    }

    /** Draws on an ordinary screen (campfire, menus). */
    public void render(Graphics2D g) {
        Composite old = g.getComposite();
        Object aa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        for (P p : list) {
            if (p.delay > 0 || p.kind == Kind.TEXT || p.kind == Kind.ARC || p.kind == Kind.SPIKE) continue;
            double t = 1 - p.life / p.max;
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) Math.max(0, Math.min(1, (1 - t) * 1.6))));
            g.setColor(p.color);
            if (p.kind == Kind.RING) {
                g.setStroke(new java.awt.BasicStroke(2));
                int r = (int) (p.size + (p.size2 - p.size) * easeOut(t));
                g.drawOval((int) p.x - r, (int) p.y - r, r * 2, r * 2);
            } else if (p.kind == Kind.FLASH) {
                int r = (int) (p.size * (0.6 + 0.4 * t));
                g.fillOval((int) p.x - r, (int) p.y - r, r * 2, r * 2);
            } else {
                int s = artSize(p, t) * 2;
                g.fillRect(PixelBuffer.snap(p.x - s / 2.0), PixelBuffer.snap(p.y - s / 2.0), s, s);
            }
        }
        g.setComposite(old);
        if (aa != null) g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa);
        renderTexts(g, 0, 0);
    }

    private static int artSize(P p, double t) {
        return Math.max(1, (int) Math.round(p.size * (1 - t * 0.7) * 0.6));
    }

    private static double easeOut(double t) {
        return 1 - (1 - t) * (1 - t);
    }

    // ================================================================== emitters

    public void burst(double x, double y, Color c, int count, double speed, double size, double life) {
        for (int i = scaled(count); i > 0; i--) {
            double a = rnd.nextDouble() * Math.PI * 2;
            double v = speed * (0.4 + rnd.nextDouble() * 0.8);
            Color tone = i % 3 == 0 ? Theme.shade(c, 0.6) : i % 3 == 1 ? Theme.shade(c, 1.3) : c;
            P p = add(Kind.DOT, x, y, life * (0.6 + rnd.nextDouble() * 0.6), tone);
            p.vx = Math.cos(a) * v;
            p.vy = Math.sin(a) * v;
            p.size = size * (0.7 + rnd.nextDouble() * 0.9);
            p.gravity = 60;
        }
    }

    public void sparks(double x, double y, Color c, int count, double speed) {
        for (int i = scaled(count); i > 0; i--) {
            double a = rnd.nextDouble() * Math.PI * 2;
            double v = speed * (0.5 + rnd.nextDouble());
            P p = add(Kind.SPARK, x, y, 0.18 + rnd.nextDouble() * 0.15, c);
            p.vx = Math.cos(a) * v;
            p.vy = Math.sin(a) * v;
        }
    }

    public void ring(double x, double y, double from, double to, Color c, double life) {
        ring(x, y, from, to, c, life, 0);
    }

    public void ring(double x, double y, double from, double to, Color c, double life, double delay) {
        P p = add(Kind.RING, x, y, life, c);
        p.size = from;
        p.size2 = to;
        p.delay = delay;
    }

    public void flash(double x, double y, double r, Color c, double life) {
        flash(x, y, r, c, life, 0);
    }

    public void flash(double x, double y, double r, Color c, double life, double delay) {
        P p = add(Kind.FLASH, x, y, life, c);
        p.size = r;
        p.delay = delay;
    }

    public void text(double x, double y, String text, Color c, Font font, double life) {
        if (texts >= MAX_TEXTS) {
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).kind == Kind.TEXT) {
                    drop(i);
                    break;
                }
            }
        }
        P p = add(Kind.TEXT, x, y, life, c);
        texts++;
        p.text = text;
        p.font = font;
        p.vy = -38;
        p.vx = (rnd.nextDouble() - 0.5) * 20;
    }

    public void shards(double x, double y, Color c, int count, double size) {
        for (int i = scaled(count); i > 0; i--) {
            double a = rnd.nextDouble() * Math.PI * 2;
            double v = 60 + rnd.nextDouble() * 110;
            P p = add(Kind.SHARD, x, y, 0.45 + rnd.nextDouble() * 0.25, i % 2 == 0 ? c : Theme.shade(c, 1.5));
            p.vx = Math.cos(a) * v;
            p.vy = Math.sin(a) * v - 40;
            p.size = size * (0.5 + rnd.nextDouble() * 0.5);
            p.gravity = 260;
        }
    }

    /** Jagged lightning between two points. */
    public void arc(double x1, double y1, double x2, double y2, Color c, double life) {
        arc(x1, y1, x2, y2, c, life, 0);
    }

    public void arc(double x1, double y1, double x2, double y2, Color c, double life, double delay) {
        double dx = x2 - x1, dy = y2 - y1, len = Math.max(1, Math.hypot(dx, dy));
        int segs = (int) Math.max(4, Math.min(14, len / 24));
        double[] pts = new double[(segs + 1) * 2];
        double nx = -dy / len, ny = dx / len;
        for (int i = 0; i <= segs; i++) {
            double t = i / (double) segs;
            double off = (i == 0 || i == segs) ? 0 : (rnd.nextDouble() - 0.5) * Math.min(26, len * 0.3);
            pts[i * 2] = x1 + dx * t + nx * off;
            pts[i * 2 + 1] = y1 + dy * t + ny * off;
        }
        P p = add(Kind.ARC, x1, y1, life, c);
        p.pts = pts;
        p.delay = delay;
    }

    public void bubble(double x, double y, double r, Color c) {
        if (scaled(1) == 0) return;
        P p = add(Kind.DOT, x, y, 0.5, c);
        p.size = r;
        p.vy = -30;
        p.vx = (rnd.nextDouble() - 0.5) * 20;
    }

    /** A single pixel chunk with a chosen motion. */
    public void mote(double x, double y, double vx, double vy, double gravity, double size, Color c, double life, double delay) {
        if (scaled(1) == 0) return;
        P p = add(Kind.DOT, x, y, life, c);
        p.vx = vx;
        p.vy = vy;
        p.gravity = gravity;
        p.size = size;
        p.delay = delay;
    }

    /** A crystal, thorn or flame tongue that shoots out of the ground. */
    public void spike(double x, double y, double height, Color c, double life, double delay) {
        P p = add(Kind.SPIKE, x, y, life, c);
        p.size = height;
        p.delay = delay;
    }

    /** Random number for callers that scatter effects; cosmetic only. */
    public double random() {
        return rnd.nextDouble();
    }
}
