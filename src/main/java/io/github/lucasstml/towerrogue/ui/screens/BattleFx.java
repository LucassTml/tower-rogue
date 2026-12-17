package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.Enemy;
import io.github.lucasstml.towerrogue.battle.Fx;
import io.github.lucasstml.towerrogue.battle.Projectile;
import io.github.lucasstml.towerrogue.battle.Tower;
import io.github.lucasstml.towerrogue.battle.Zone;
import io.github.lucasstml.towerrogue.content.AttackKind;
import io.github.lucasstml.towerrogue.ui.Particles;
import io.github.lucasstml.towerrogue.ui.Settings;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.pixel.PixelBuffer;
import io.github.lucasstml.towerrogue.ui.pixel.Strip;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Turns the simulation's {@link Fx} notifications into particles, floating texts, screen shake
 * and the longer shows that accompany powers.
 */
final class BattleFx {
    private static final int TILE = Battlefield.TILE, W = Battlefield.W, H = Battlefield.H;
    private static final int MAX_SHOWS = 220;

    /** Looks shared by powers with the same theme. */
    private enum Family { FIRE, ICE, LIGHTNING, VOID, HEAL, MANA, ARROWS, POISON, GEARS, GOLD, EARTH, DEATH, TIME, HOLY, SHIELD, STARS, WISH }

    @FunctionalInterface
    private interface Painter {
        /** @param t progress 0..1 */
        void paint(PixelBuffer b, double t);
    }

    private static final class Show {
        double delay, age, life;
        boolean below;
        Painter painter;
    }

    private final Battle battle;
    private final Battlefield field;
    private final Particles fx;
    private final Settings settings;
    private final List<Show> shows = new ArrayList<>();
    private double shake, time, texts, heals;

    BattleFx(Battle battle, Battlefield field, Settings settings) {
        this.battle = battle;
        this.field = field;
        this.fx = field.fx;
        this.settings = settings;
    }

    void update(double dt) {
        time += dt;
        shake = Math.max(0, shake - dt * 30);
        texts = Math.max(0, texts - dt * 45);
        heals = Math.max(0, heals - dt * 14);
        fx.density = settings.particles;
        for (Show s : shows) {
            if (s.delay > 0) s.delay -= dt;
            else s.age += dt;
        }
        shows.removeIf(s -> s.age >= s.life);
    }

    void shake(double amount) {
        shake = Math.max(shake, amount);
    }

    /** Board offset for this frame, on the pixel grid. */
    int shakeX() {
        return PixelBuffer.snap(Math.sin(time * 90) * shake * 0.6 * settings.shake);
    }

    int shakeY() {
        return PixelBuffer.snap(Math.cos(time * 77) * shake * 0.6 * settings.shake);
    }

    void paintBelow(PixelBuffer b) {
        paint(b, true);
    }

    void paintAbove(PixelBuffer b) {
        paint(b, false);
    }

    private void paint(PixelBuffer b, boolean below) {
        for (Show s : shows) if (s.delay <= 0 && s.below == below) s.painter.paint(b, Math.min(1, s.age / s.life));
    }

    private void show(double life, double delay, boolean below, Painter p) {
        if (shows.size() >= MAX_SHOWS) return;
        Show s = new Show();
        s.life = life;
        s.delay = delay;
        s.below = below;
        s.painter = p;
        shows.add(s);
    }

    // ================================================================== notifications

    void accept(Fx f) {
        double x = f.x() * TILE, y = f.y() * TILE, x2 = f.x2() * TILE, y2 = f.y2() * TILE, r = f.value() * TILE;
        Color c = Theme.rgb(f.color());
        switch (f.type()) {
            case HIT -> {
                if (f.text() != null) return; // damage over time: no spam
                if (settings.damageNumbers && f.value() >= 12 && texts < 30) {
                    texts++;
                    fx.text(x, y - 26, Widgets.big(f.value()), Theme.shade(c, 1.45), Theme.bold(12), 0.55);
                }
                fx.sparks(x, y - 8, c, 2, 140);
            }
            case CRIT -> {
                if (settings.damageNumbers && texts < 45) {
                    texts++;
                    fx.text(x, y - 32, Widgets.big(f.value()) + "!", Theme.GOLD, Theme.bold(17), 0.85);
                }
                fx.sparks(x, y - 8, Theme.GOLD, 6, 200);
            }
            case DEATH -> {
                fx.burst(x, y - 8, c, 11, 170, 4.6, 0.55);
                fx.flash(x, y - 8, r * 1.1, Theme.alpha(0xFFFFFF, 0.6), 0.08);
                field.splat(x, y + 8, f.color(), Math.max(14, r));
                if (f.value() >= 0.5) {
                    shake(14);
                    fx.burst(x, y, c, 40, 300, 7, 1);
                    fx.ring(x, y, 10, r * 3, Color.WHITE, 0.5);
                    fx.ring(x, y, 10, r * 4.2, c, 0.8, 0.08);
                    field.splat(x, y + 10, f.color(), r * 2);
                }
            }
            case TEXT -> fx.text(Math.max(60, Math.min(W - 70, x)), Math.max(60, y), f.text(), c, Theme.bold(14), 1.5);
            case CHAIN -> {
                if ("fence".equals(f.text())) {
                    fence(x, y - 30, x2, y2 - 30);
                    return;
                }
                field.towerFired(f.x(), f.y());
                fx.arc(x, y - (battle.towerAt((int) f.x(), (int) f.y()) != null ? 22 : 8), x2, y2 - 8, c, 0.16);
            }
            case PULSE -> {
                field.towerFired(f.x(), f.y());
                fx.ring(x, y, 12, r, Theme.alpha(c, 0.85), 0.35);
            }
            case EXPLOSION -> {
                fx.flash(x, y, r * 0.8, Theme.alpha(0xFFF4D0, 0.8), 0.1);
                fx.flash(x, y, r * 0.9, Theme.alpha(c, 0.7), 0.2, 0.04);
                fx.ring(x, y, 6, r, Theme.alpha(c, 0.9), 0.3);
                fx.burst(x, y, c, 9, 190, 4.5, 0.45);
                field.scorch(x, y, r * 0.8);
            }
            case LEAK -> {
                shake(9);
                field.baseHit();
                fx.text(x - 20, y - 30, "-" + (int) f.value() + " HP", Theme.HP, Theme.bold(18), 1.1);
                fx.burst(x, y, Theme.HP, 12, 200, 4, 0.5);
            }
            case MANA -> fx.text(x + 12, y - 30, "+" + (int) f.value(), Theme.MANA, Theme.bold(11), 0.7);
            case SHOCKWAVE -> {
                shake(11);
                fx.ring(x, y, 10, r, Theme.alpha(c, 0.9), 0.6);
                fx.ring(x, y, 4, r * 0.7, Theme.alpha(Color.WHITE, 0.7), 0.45, 0.05);
                dust(x, y + 12, 14, r);
            }
            case PHASE -> {
                shake(7);
                fx.ring(x, y, 10, r, Theme.GOLD, 0.7);
                fx.burst(x, y, Theme.GOLD, 18, 220, 4.5, 0.7);
            }
            case SHATTER -> fx.shards(x, y - 8, new Color(0xCFF4FF), 12, 5);
            case HEAL -> {
                if (heals > 10) return;
                heals += 1;
                fx.ring(x, y, 4, r, Theme.alpha(Theme.GOOD, 0.8), 0.5);
                for (int i = 0; i < 4; i++) plus(x + (i - 1.5) * 12, y + (i % 2) * 8, i * 0.06, 0x6AD182);
            }
            case BLINK -> {
                fx.ring(x, y, 2, 24, Theme.alpha(c, 0.8), 0.3);
                fx.ring(x2, y2, 24, 2, Theme.alpha(c, 0.8), 0.3);
                for (int i = 0; i <= 8; i++) fx.mote(x + (x2 - x) * i / 8, y + (y2 - y) * i / 8, 0, -14, 0, 3, c, 0.35, i * 0.015);
            }
            case SPAWN -> {
                fx.ring(x, y, 4, r, Theme.alpha(c, 0.8), 0.35);
                if (battle.towerAt((int) f.x(), (int) f.y()) != null) dust(x, y + 22, 8, 34);
            }
            case MUZZLE -> {
                field.towerFired(f.x(), f.y());
                fx.flash(x, y - 8, 9, Theme.alpha(Theme.shade(c, 1.5), 0.9), 0.07);
            }
            case BEAM -> {
                field.towerFired(f.x(), f.y());
                beam(f.text() == null ? "" : f.text(), x, y - 26, x2, y2 - 8, f.value(), f.color());
            }
            case CONE -> {
                field.towerFired(f.x(), f.y());
                cone(f.text() == null ? "" : f.text(), x, y - 10, Math.atan2(y2 - y, x2 - x), Math.hypot(x2 - x, y2 - y), f.value(), c);
            }
            case POWER -> power(f.text() == null ? "" : f.text(), x, y, r, f.color());
            case TRANSFORM -> {
                shake(16);
                fx.ring(x, y, 8, r, c, 0.9);
                fx.ring(x, y, 8, r * 2, Color.WHITE, 0.7, 0.1);
                fx.burst(x, y, c, 36, 320, 7, 1);
                show(0.5, 0, false, (b, t) -> b.veil(0xFFFFFF, (int) (230 * (1 - t) * (1 - t))));
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.PI / 3;
                    fx.arc(x, y, x + Math.cos(a) * 150, y + Math.sin(a) * 150, c, 0.3, i * 0.05);
                }
            }
            default -> {
                // newer simulation events: a neutral pulse keeps them visible
                fx.ring(x, y, 4, Math.max(20, Math.min(400, r)), Theme.alpha(c, 0.8), 0.4);
                if (f.text() != null && !f.text().isEmpty() && f.text().indexOf(' ') > 0) fx.text(x, y - 30, f.text(), c, Theme.bold(14), 1.2);
            }
        }
    }

    /** Sustained beams are redrawn by the simulation a few times per second, so each picture overlaps the next. */
    private void beam(String id, double x, double y, double x2, double y2, double heat, int rgb) {
        double len = Math.max(1, Math.hypot(x2 - x, y2 - y)), nx = -(y2 - y) / len, ny = (x2 - x) / len;
        switch (id) {
            case "prism" -> {
                int[] tones = {0xE8483A, 0xF8C83C, 0x74D850, 0x5CB8F0, 0xB468E0};
                show(0.26, 0, false, (b, t) -> {
                    int a = (int) (240 * (1 - t * t));
                    for (int k = 0; k < tones.length; k++) {
                        double o = (k - 2) * 2;
                        b.line(x, y, x2 + nx * o, y2 + ny * o, 1, tones[k], a);
                    }
                    b.line(x, y, x2, y2, 1, 0xFFFFFF, (int) (a * (0.4 + heat * 0.6)));
                });
            }
            case "leech" -> show(0.28, 0, false, (b, t) -> {
                int a = (int) (256 * (1 - t * t)), n = (int) (len / 4);
                for (int i = 0; i <= n; i++) {
                    double k = i / (double) Math.max(1, n), w = Math.sin(k * 14 + time * 18) * 5 * Math.sin(Math.PI * k);
                    boolean blob = Math.floorMod((int) (i + time * 40), 9) < 2;
                    b.dot(x + (x2 - x) * k + nx * w, y + (y2 - y) * k + ny * w, blob ? 4 : 2, blob ? 0xF05A50 : 0xA82A2A, a);
                }
            });
            case "railgun" -> {
                show(0.32, 0, false, (b, t) -> {
                    int a = (int) (256 * (1 - t));
                    b.line(x, y, x2, y2, t < 0.3 ? 5 : 3, rgb, a * 3 / 4);
                    b.line(x, y, x2, y2, t < 0.3 ? 3 : 1, 0xFFFFFF, a);
                    for (double d = 24; d < len; d += 30) {
                        double cx = x + (x2 - x) * d / len, cy = y + (y2 - y) * d / len, w = 5 + t * 12;
                        b.line(cx - nx * w, cy - ny * w, cx + nx * w, cy + ny * w, 1, 0xB0D8FA, a * 2 / 3);
                    }
                });
                shake(3);
            }
            default -> show(0.26, 0, false, (b, t) -> {
                int a = (int) (256 * (1 - t * t)), w = 2 + (int) Math.round(heat * 3);
                b.line(x, y, x2, y2, w + 2, rgb, a / 3);
                b.line(x, y, x2, y2, w, PixelBuffer.mix(rgb, 0xFFD34D, 90), a);
                b.line(x, y, x2, y2, Math.max(1, w - 2), 0xFFF8DC, a);
            });
        }
        fx.flash(x2, y2, 8 + heat * 10, Theme.alpha(rgb, 0.8), 0.14);
        if (fx.random() < 0.5) fx.sparks(x2, y2, Theme.shade(Theme.rgb(rgb), 1.4), 2, 160);
    }

    private void cone(String id, double x, double y, double axis, double reach, double angle, Color c) {
        if (id.equals("reaper")) {
            int rgb = c.getRGB() & 0xFFFFFF;
            show(0.24, 0, false, (b, t) -> {
                double from = axis - angle / 2, sweep = angle * Math.min(1, t * 1.6);
                int a = (int) (256 * (1 - t));
                for (double an = from; an < from + sweep; an += 0.035) {
                    double k = (an - from) / angle;
                    for (int d = 0; d < 1 + 6 * Math.sin(Math.PI * k); d++) {
                        b.dot(x + Math.cos(an) * (reach - d * 5), y + Math.sin(an) * (reach - d * 5), 2, d == 0 ? 0xFFFFFF : rgb, a * (7 - d) / 7);
                    }
                }
            });
            return;
        }
        boolean fire = id.equals("dragonhead");
        int n = fire ? 30 : 16;
        for (int i = 0; i < n; i++) {
            double an = axis + (fx.random() - 0.5) * angle, v = reach * (fire ? 1.6 + fx.random() * 2.2 : 4 + fx.random() * 3);
            Color tone = fire ? new Color(i % 3 == 0 ? 0xFFE68A : i % 3 == 1 ? 0xF8A83C : 0xD8483A) : new Color(i % 2 == 0 ? 0xD4DEE0 : 0xEEC04A);
            fx.mote(x + Math.cos(an) * 14, y + Math.sin(an) * 14, Math.cos(an) * v, Math.sin(an) * v, fire ? -60 : 0, fire ? 7 : 3, tone, fire ? 0.45 : 0.24, fire ? i * 0.006 : 0);
        }
        fx.flash(x + Math.cos(axis) * 20, y + Math.sin(axis) * 20, fire ? 16 : 14, new Color(0xFFF4D0), 0.08);
        show(0.14, 0, true, (b, t) -> {
            for (int side = -1; side <= 1; side += 2) {
                double an = axis + side * angle / 2;
                b.line(x, y, x + Math.cos(an) * reach, y + Math.sin(an) * reach, 1, c.getRGB() & 0xFFFFFF, (int) (110 * (1 - t)));
            }
        });
    }

    private void dust(double x, double y, int n, double spread) {
        for (int i = 0; i < n; i++) {
            double a = fx.random() * Math.PI * 2, d = spread * (0.5 + fx.random() * 0.5);
            fx.mote(x, y, Math.cos(a) * d * 3, Math.sin(a) * d * 1.4, -20, 4, new Color(i % 2 == 0 ? 0xCBB79A : 0x8C7A66), 0.4, 0);
        }
    }

    private void plus(double x, double y, double delay, int rgb) {
        show(0.7, delay, false, (b, t) -> {
            double py = y - t * 34;
            int a = (int) (256 * (1 - t));
            b.rect(PixelBuffer.snap(x) - 6, PixelBuffer.snap(py) - 2, 12, 4, rgb, a);
            b.rect(PixelBuffer.snap(x) - 2, PixelBuffer.snap(py) - 6, 4, 12, rgb, a);
        });
    }

    // ================================================================== powers

    private static Family family(String id, int color) {
        return switch (id) {
            case "meteor", "inferno", "armageddon" -> Family.FIRE;
            case "frostnova" -> Family.ICE;
            case "chainbolt" -> Family.LIGHTNING;
            case "mend" -> Family.HEAL;
            case "manasurge" -> Family.MANA;
            case "arrowrain" -> Family.ARROWS;
            case "venomcloud" -> Family.POISON;
            case "overclock" -> Family.GEARS;
            case "goldrush" -> Family.GOLD;
            case "earthquake" -> Family.EARTH;
            case "banish", "blackhole" -> Family.VOID;
            case "reap", "hex" -> Family.DEATH;
            case "timestop" -> Family.TIME;
            case "aegisdome" -> Family.SHIELD;
            case "starfall" -> Family.STARS;
            case "wish" -> Family.WISH;
            default -> guess(id.toLowerCase(Locale.ROOT), color);
        };
    }

    private static Family guess(String id, int color) {
        if (id.contains("frost") || id.contains("ice")) return Family.ICE;
        if (id.contains("fire") || id.contains("flame")) return Family.FIRE;
        if (id.contains("bolt") || id.contains("storm")) return Family.LIGHTNING;
        if (id.contains("heal") || id.contains("mend")) return Family.HEAL;
        float[] hsb = Color.RGBtoHSB(color >> 16 & 255, color >> 8 & 255, color & 255, null);
        if (hsb[1] < 0.2) return Family.HOLY;
        double hue = hsb[0] * 360;
        if (hue < 40 || hue > 340) return Family.FIRE;
        if (hue < 70) return Family.HOLY;
        if (hue < 160) return Family.POISON;
        if (hue < 235) return Family.ICE;
        return Family.VOID;
    }

    private void power(String id, double x, double y, double radius, int rgb) {
        boolean whole = radius < 10 || radius >= W / 2.0; // untargeted powers reach the entire board
        double r = whole ? 420 : radius;
        Color c = Theme.rgb(rgb);
        switch (family(id, rgb)) {
            case FIRE -> {
                int n = id.equals("armageddon") ? 16 : id.equals("inferno") ? 0 : 1;
                for (int i = 0; i < n; i++) {
                    double tx = n == 1 ? x : 60 + fx.random() * (W - 120), ty = n == 1 ? y : 60 + fx.random() * (H - 120);
                    meteor(tx, ty, n == 1 ? r : 80, i * 0.11, n == 1 ? 15 : 9);
                }
                if (n == 0) flames(x, y, whole ? 0 : r, rgb);
                if (n > 1) show(1.8, 0, false, (b, t) -> b.veil(0xA02010, (int) (70 * Math.sin(Math.PI * t))));
            }
            case ICE -> {
                fx.ring(x, y, 10, r, new Color(0xDCF8FC), 0.5);
                fx.ring(x, y, 4, r * 0.7, Theme.rgb(0x8CCCE8), 0.5, 0.08);
                show(0.9, 0, true, (b, t) -> b.ellipse(x, y, r, r, 0xBFE8FA, (int) (150 * (1 - t)), true));
                int n = (int) Math.min(70, 14 + r / 6);
                for (int i = 0; i < n; i++) {
                    double d = r * Math.sqrt(fx.random()), a = fx.random() * Math.PI * 2;
                    double sx = x + Math.cos(a) * d, sy = y + Math.sin(a) * d;
                    if (sx > 0 && sx < W && sy > 20 && sy < H) fx.spike(sx, sy, 16 + fx.random() * 26, new Color(0x8CCCE8), 0.8, d / r * 0.25);
                }
                shake(5);
            }
            case LIGHTNING -> {
                show(0.35, 0, false, (b, t) -> b.veil(0xE8E0FF, (int) (110 * (1 - t))));
                int k = 0;
                for (Enemy e : battle.enemies()) {
                    if (!e.alive || !whole && Math.hypot(e.x * TILE - x, e.y * TILE - y) > Math.max(r, 120)) continue;
                    if (k >= 10) break;
                    double ex = Battlefield.bodyX(e), ey = Battlefield.bodyY(e);
                    fx.arc(ex + (fx.random() - 0.5) * 80, -10, ex, ey, c, 0.28, k * 0.05);
                    fx.flash(ex, ey, 22, Color.WHITE, 0.12, k * 0.05);
                    k++;
                }
                if (k == 0) fx.arc(x + 30, -10, x, y, c, 0.3);
                fx.sparks(x, y, c, 20, 320);
                shake(6);
            }
            case VOID -> voidHole(x, y, whole ? 110 : r, id.equals("blackhole") ? 0.6 : 0.9, rgb);
            case HEAL -> {
                double bx = Math.min(W - 44, (battle.map().baseX() + 0.5) * TILE), by = (battle.map().baseY() + 0.5) * TILE;
                for (int i = 0; i < 16; i++) plus(bx + (fx.random() - 0.5) * 110, by + (fx.random() - 0.4) * 60, i * 0.05, i % 3 == 0 ? 0xDFFFE0 : 0x6AD182);
                fx.ring(bx, by, 8, 110, Theme.GOOD, 0.7);
                show(0.8, 0, false, (b, t) -> b.disc(bx, by, 60 * (0.6 + t * 0.4), 0x9CF0A8, (int) (90 * (1 - t))));
            }
            case MANA -> {
                for (int i = 0; i < 46; i++) {
                    double sx = fx.random() * W, sy = H * (0.25 + fx.random() * 0.75);
                    fx.mote(sx, sy, 0, -140, -60, 5, i % 3 == 0 ? new Color(0xB0D8FA) : Theme.MANA, 0.9, fx.random() * 0.5);
                }
                show(0.6, 0, false, (b, t) -> b.veil(0x3E64C0, (int) (70 * (1 - t))));
            }
            case ARROWS -> {
                int n = whole ? 70 : 34;
                for (int i = 0; i < n; i++) {
                    double d = Math.sqrt(fx.random()), a = fx.random() * Math.PI * 2;
                    double tx = whole ? fx.random() * W : x + Math.cos(a) * d * r, ty = whole ? 40 + fx.random() * (H - 40) : y + Math.sin(a) * d * r;
                    arrow(tx, ty, i * 0.9 / n);
                }
            }
            case POISON -> {
                for (int i = 0; i < 16; i++) {
                    double d = Math.sqrt(fx.random()) * 0.8, a = fx.random() * Math.PI * 2;
                    double px = x + Math.cos(a) * d * r, py = y + Math.sin(a) * d * r, size = r * (0.22 + fx.random() * 0.2);
                    int tone = i % 2 == 0 ? 0x5E9230 : 0x9CCC3E;
                    show(1.6 + fx.random(), i * 0.03, false, (b, t) -> b.ellipse(px + Math.sin(t * 6 + px) * 8, py - t * 18,
                            size * (0.6 + t * 0.6), size * 0.7 * (0.6 + t * 0.6), tone, (int) (150 * (1 - t)), true));
                }
                for (int i = 0; i < 18; i++) fx.bubble(x + (fx.random() - 0.5) * r * 1.6, y + (fx.random() - 0.5) * r, 4, new Color(0xE0F47C));
            }
            case GEARS -> {
                for (Tower t : battle.towers()) {
                    fx.ring(t.x() * TILE, t.y() * TILE, 6, 40, new Color(0xFFD34D), 0.4, fx.random() * 0.25);
                    fx.sparks(t.x() * TILE, t.y() * TILE - 10, new Color(0xFF9A3C), 5, 200);
                }
                show(0.4, 0, false, (b, t) -> b.veil(0xFFB040, (int) (60 * (1 - t))));
            }
            case GOLD -> {
                for (int i = 0; i < 60; i++) {
                    double sx = fx.random() * W;
                    fx.mote(sx, -10, 0, 120 + fx.random() * 160, 420, 5, i % 3 == 0 ? new Color(0xFFF0A0) : new Color(0xEEC04A), 1.2, fx.random() * 0.7);
                }
                show(0.5, 0, false, (b, t) -> b.veil(0xEEC04A, (int) (80 * (1 - t))));
            }
            case EARTH -> {
                shake(26);
                cracks(whole ? W / 2.0 : x, whole ? H / 2.0 : y, r);
                for (int i = 0; i < 50; i++) dust(whole ? fx.random() * W : x + (fx.random() - 0.5) * r * 2, whole ? fx.random() * H : y + (fx.random() - 0.5) * r * 2, 1, 40);
            }
            case DEATH -> {
                show(0.8, 0, false, (b, t) -> b.veil(0x140A1E, (int) (130 * Math.sin(Math.PI * t))));
                if (id.equals("reap")) scythe(whole ? W / 2.0 : x, whole ? H / 2.0 : y, whole ? 260 : r);
                else show(1.1, 0, true, (b, t) -> {
                    int a = (int) (230 * (1 - t));
                    b.ring(x, y, r, 2, rgb, a, 4, time * 2);
                    b.ring(x, y, r * 0.65, 1, rgb, a, 3, -time * 3);
                    for (int k = 0; k < 5; k++) {
                        double p = -Math.PI / 2 + k * Math.PI * 2 / 5 + t, q = p + Math.PI * 4 / 5;
                        b.line(x + Math.cos(p) * r * 0.65, y + Math.sin(p) * r * 0.65, x + Math.cos(q) * r * 0.65, y + Math.sin(q) * r * 0.65, 1, rgb, a);
                    }
                });
                for (Enemy e : battle.enemies()) {
                    if (e.alive && (whole || Math.hypot(e.x * TILE - x, e.y * TILE - y) <= r)) {
                        fx.mote(Battlefield.bodyX(e), Battlefield.bodyY(e), 0, -70, -20, 6, c, 0.8, fx.random() * 0.2);
                    }
                }
            }
            case TIME -> {
                double bx = whole ? W / 2.0 : x, by = whole ? H / 2.0 : y, cr = whole ? 130 : r;
                show(1.5, 0, false, (b, t) -> {
                    double k = Math.min(1, Math.min(t * 8, (1 - t) * 4));
                    b.desaturate((int) (220 * k));
                    b.veil(0x5A78C8, (int) (40 * k));
                    int a = (int) (256 * k);
                    b.ring(bx, by, cr, 3, 0xF0E4C0, a);
                    for (int h = 0; h < 12; h++) {
                        double an = h * Math.PI / 6;
                        b.dot(bx + Math.cos(an) * cr * 0.84, by + Math.sin(an) * cr * 0.84, h % 3 == 0 ? 4 : 2, 0xF0E4C0, a);
                    }
                    double hand = -Math.PI / 2 + (1 - Math.pow(1 - t, 3)) * 5;
                    b.line(bx, by, bx + Math.cos(hand) * cr * 0.7, by + Math.sin(hand) * cr * 0.7, 2, 0xF2C14E, a);
                    b.line(bx, by, bx + Math.cos(hand / 6) * cr * 0.45, by + Math.sin(hand / 6) * cr * 0.45, 3, 0xF0E4C0, a);
                });
            }
            case SHIELD -> {
                double bx = Math.min(W - 44, (battle.map().baseX() + 0.5) * TILE), by = (battle.map().baseY() + 0.5) * TILE;
                show(2, 0, false, (b, t) -> {
                    double rr = 78 * Math.min(1, t * 8);
                    int a = (int) (256 * Math.min(1, (1 - t) * 2));
                    b.disc(bx, by, rr, 0x6AC0FF, a / 5);
                    b.ring(bx, by, rr, 2, 0xB0D8FA, a);
                    b.ring(bx, by, rr - 10, 1, 0x6AC0FF, a * 2 / 3, 6, time * 2);
                });
                fx.ring(bx, by, 10, 130, c, 0.6);
            }
            case STARS -> {
                for (int i = 0; i < 26; i++) {
                    double tx = whole ? fx.random() * W : x + (fx.random() - 0.5) * r * 1.8, ty = whole ? 40 + fx.random() * (H - 60) : y + (fx.random() - 0.5) * r * 1.6;
                    star(tx, ty, i * 0.06, i % 3 == 0 ? 0xFFF0A0 : i % 3 == 1 ? 0xDCA8F0 : 0xB0D8FA);
                }
                show(1.8, 0, false, (b, t) -> b.veil(0x1A1240, (int) (80 * Math.sin(Math.PI * t))));
            }
            case HOLY, WISH -> {
                show(1.4, 0, false, (b, t) -> {
                    int a = (int) (70 * Math.sin(Math.PI * t));
                    for (int k = 0; k < 7; k++) {
                        double top = W * (k + 0.5) / 7 + Math.sin(t * 2 + k) * 20;
                        for (int yy = 0; yy < H; yy += 4) b.rect(PixelBuffer.snap(top - 14 - yy * 0.12 + k * yy * 0.03), yy, 28 + yy / 8, 4, 0xFFF0B0, a);
                    }
                });
                int[] tones = {0xFFF0A0, 0xFCC6C8, 0xB0D8FA, 0xBCD868};
                for (int i = 0; i < 70; i++) {
                    fx.mote(fx.random() * W, fx.random() * H, 0, -50, -20, 5, Theme.rgb(tones[i % 4]), 1.1, fx.random() * 0.8);
                }
            }
        }
    }

    private void meteor(double x, double y, double r, double delay, double hit) {
        double fall = 0.2;
        show(fall, delay, false, (b, t) -> {
            double k = 1 - t, mx = x + k * 220, my = y - k * 420;
            for (int i = 6; i >= 1; i--) b.disc(mx + i * 10, my - i * 19, 20 - i * 2.4, i > 3 ? 0xA8321E : 0xF8A83C, 200 - i * 22);
            b.disc(mx, my, 22, 0x2E1A1E, 256);
            b.disc(mx - 4, my - 2, 15, 0xE8662A, 256);
            b.disc(mx - 6, my + 2, 8, 0xFFE68A, 256);
        });
        double at = delay + fall;
        fx.flash(x, y, r * 1.1, new Color(0xFFF4D0), 0.14, at);
        fx.flash(x, y, r, new Color(0xF8A83C), 0.3, at + 0.05);
        fx.ring(x, y, 10, r * 1.25, new Color(0xE8662A), 0.45, at);
        for (int i = 0; i < 26; i++) {
            double a = fx.random() * Math.PI * 2, v = 80 + fx.random() * 260;
            fx.mote(x, y, Math.cos(a) * v, Math.sin(a) * v - 60, 160, 6, new Color(i % 3 == 0 ? 0xFFE68A : i % 3 == 1 ? 0xE8662A : 0x5A1620), 0.7, at);
        }
        show(0.05, at, true, (b, t) -> {
            if (t < 0.5) field.scorch(x, y, r * 0.5);
            shake(hit);
        });
    }

    private void flames(double x, double y, double r, int rgb) {
        for (int i = 0; i < 90; i++) {
            double fxX = r <= 0 ? fx.random() * W : x + (fx.random() - 0.5) * 2 * r, fxY = r <= 0 ? 30 + fx.random() * (H - 30) : y + (fx.random() - 0.5) * 2 * r;
            fx.spike(fxX, fxY, 18 + fx.random() * 30, new Color(i % 3 == 0 ? 0xF8A83C : i % 3 == 1 ? 0xE8662A : 0xD8483A), 0.55, fx.random() * 0.7);
            fx.mote(fxX, fxY - 10, 0, -110, 0, 4, new Color(0xFFE68A), 0.7, fx.random() * 0.8);
        }
        show(1.2, 0, false, (b, t) -> b.veil(rgb, (int) (64 * Math.sin(Math.PI * t))));
        shake(8);
    }

    private void voidHole(double x, double y, double r, double life, int rgb) {
        show(life, 0, true, (b, t) -> {
            double k = Math.min(1, t * 6) * Math.min(1, (1 - t) * 5), rr = r * k;
            b.ellipse(x, y, rr, rr, 0x22143E, 170, true);
            for (int arm = 0; arm < 4; arm++) {
                for (int i = 0; i < 26; i++) {
                    double d = i / 26.0, a = arm * Math.PI / 2 + d * 4 - time * 5;
                    b.dot(x + Math.cos(a) * rr * d, y + Math.sin(a) * rr * d, i > 16 ? 2 : 3, i % 2 == 0 ? rgb : 0xDCA8F0, 230);
                }
            }
            b.disc(x, y, rr * 0.36, 0x0C0A14, 256);
            b.ring(x, y, rr * 0.4, 2, 0xDCA8F0, 256);
        });
        for (int i = 0; i < 40; i++) {
            double a = fx.random() * Math.PI * 2, d = r * (0.9 + fx.random() * 0.6);
            fx.mote(x + Math.cos(a) * d, y + Math.sin(a) * d, -Math.cos(a) * d * 2.2, -Math.sin(a) * d * 2.2, 0, 4, Theme.rgb(rgb), 0.5, fx.random() * life * 0.7);
        }
        fx.ring(x, y, 6, r * 1.3, new Color(0xDCA8F0), 0.5, life * 0.9);
        shake(8);
    }

    private void arrow(double x, double y, double delay) {
        show(0.16, delay, false, (b, t) -> {
            double k = 1 - t, ax = x + k * 60, ay = y - k * 260;
            b.line(ax, ay, ax + 6, ay - 26, 1, 0xD2A468, 256);
            b.dot(ax, ay, 2, 0xD4DEE0, 256);
            b.dot(ax + 7, ay - 28, 2, 0xD8483A, 256);
        });
        show(0.9, delay + 0.16, true, (b, t) -> {
            int a = (int) (256 * Math.min(1, (1 - t) * 3));
            b.line(x, y, x + 5, y - 18, 1, 0xAA7642, a);
            b.dot(x + 6, y - 20, 2, 0xA82A2A, a);
        });
    }

    private void star(double x, double y, double delay, int rgb) {
        show(0.22, delay, false, (b, t) -> {
            double k = 1 - t, sx = x + k * 120, sy = y - k * 340;
            b.line(sx, sy, sx + 22, sy - 62, 1, rgb, 180);
            b.rect(PixelBuffer.snap(sx) - 8, PixelBuffer.snap(sy) - 2, 16, 4, 0xFFFFFF, 256);
            b.rect(PixelBuffer.snap(sx) - 2, PixelBuffer.snap(sy) - 8, 4, 16, 0xFFFFFF, 256);
        });
        fx.flash(x, y, 34, Theme.rgb(rgb), 0.2, delay + 0.22);
        fx.ring(x, y, 4, 46, Theme.rgb(rgb), 0.35, delay + 0.22);
    }

    private void cracks(double x, double y, double r) {
        int arms = 9;
        double[][] pts = new double[arms][];
        for (int k = 0; k < arms; k++) {
            double a = k * Math.PI * 2 / arms + fx.random() * 0.4, d = 0;
            pts[k] = new double[16];
            for (int i = 0; i < 8; i++) {
                pts[k][i * 2] = x + Math.cos(a) * d;
                pts[k][i * 2 + 1] = y + Math.sin(a) * d * 0.8;
                a += (fx.random() - 0.5) * 0.9;
                d += r / 7.0;
            }
        }
        show(1.6, 0, true, (b, t) -> {
            int a = (int) (240 * Math.min(1, (1 - t) * 2)), upto = (int) Math.min(7, t * 40);
            for (double[] p : pts) {
                for (int i = 0; i < upto; i++) {
                    b.line(p[i * 2], p[i * 2 + 1] + 2, p[i * 2 + 2], p[i * 2 + 3] + 2, 1, 0xAE8C66, a / 2);
                    b.line(p[i * 2], p[i * 2 + 1], p[i * 2 + 2], p[i * 2 + 3], i < 4 ? 2 : 1, 0x1B1018, a);
                }
            }
        });
    }

    private void scythe(double x, double y, double r) {
        show(0.45, 0, false, (b, t) -> {
            double from = -2.6 + t * 4.4;
            for (int i = 0; i < 60; i++) {
                double a = from - i * 0.028, k = 1 - i / 60.0;
                for (int d = 0; d < 7 * k; d++) {
                    b.dot(x + Math.cos(a) * (r - d * 7), y + Math.sin(a) * (r - d * 7) * 0.7, 3, i < 8 ? 0xFFFFFF : 0xD4DEE0, (int) (230 * k * (1 - t * 0.6)));
                }
            }
        });
        shake(10);
    }

    // ================================================================== tower units and puddles (v3.3)

    /** Lightning fence between two storm rods: the fx/fence strip tiled along the line. */
    private void fence(double x, double y, double x2, double y2) {
        Strip s = Strip.load("fx/fence", 30);
        double len = Math.hypot(x2 - x, y2 - y), angle = Math.atan2(y2 - y, x2 - x), step = 24;
        int n = Math.max(1, (int) Math.ceil(len / step)), seed = (int) (time * 12);
        show(0.36, 0, false, (b, t) -> {
            int a = (int) (256 * (1 - t * 0.6));
            for (int i = 0; i < n; i++) {
                double k = (i + 0.5) / n, cx = x + (x2 - x) * k, cy = y + (y2 - y) * k;
                if (s != null) b.blitRotated(s, seed + i, cx, cy, angle, 2);
                else b.dot(cx, cy + Math.sin(seed + i * 2.1) * 4, 2, 0xBFE8FF, a);
            }
        });
    }

    /** Walkers, carts and dragons drawn from their fx sprites; false lets the plain projectile drawing take over. */
    static boolean unit(PixelBuffer b, Projectile p, double time) {
        String name = switch (p.mode) {
            case WALKER -> p.source.def.kind() == AttackKind.NECRO ? "fx/skeleton" : "fx/clay_golem";
            case CART -> "fx/mine_cart";
            case DRAGON -> "fx/dragon";
            default -> null;
        };
        if (name == null) return false;
        int w = p.mode == Projectile.Mode.DRAGON ? 32 : 24;
        Strip s = Strip.load(name, w);
        if (s == null) return false;
        double x = p.x * TILE, y = p.y * TILE;
        boolean flip = p.tx < p.x;
        int fps = p.mode == Projectile.Mode.CART ? 14 : 7;
        if (p.mode == Projectile.Mode.DRAGON) {
            b.ellipse(x, y + 34, 14, 5, 0x1B1018, 70, false);
            b.blit(s, s.frameAt(time + p.startX, 8), PixelBuffer.snap(x) - w, PixelBuffer.snap(y - 20) - w, 2, flip, 0, 0, 256);
            return true;
        }
        b.ellipse(x, y + 10, 12, 4, 0x1B1018, 100, false);
        int alpha = p.mode == Projectile.Mode.WALKER ? (int) (130 + 126 * Math.min(1, p.toughness())) : 256;
        b.blit(s, s.frameAt(time + p.startX, fps), PixelBuffer.snap(x) - w, PixelBuffer.snap(y) - w - 8, 2, flip, 0, 0, alpha);
        return true;
    }

    /** Tar puddles and burning tar from fx/tar and fx/tar_fire; false for every other zone. */
    static boolean puddle(PixelBuffer b, Zone z, int tile, double time) {
        boolean fire = z.id.equals("tar_fire");
        if (!fire && !z.id.equals("tar_pit")) return false;
        Strip s = Strip.load(fire ? "fx/tar_fire" : "fx/tar", 30);
        if (s == null) return false;
        double x = z.x * tile, y = z.y * tile, left = z.remainingFraction();
        int a = (int) (256 * Math.min(1, left * 4) * Math.min(1, 0.3 + z.age() * 5));
        int frame = fire ? s.frameAt(time, 10) : Math.floorMod((int) (z.x * 7 + z.y * 13), s.frames);
        int scale = Math.max(1, (int) Math.round(z.radius * tile * 2 / 30.0));
        b.blit(s, frame, PixelBuffer.snap(x) - 15 * scale, PixelBuffer.snap(y) - 15 * scale, scale, false, 0, 0, a);
        return true;
    }
}
