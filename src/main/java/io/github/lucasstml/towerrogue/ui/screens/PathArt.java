package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.CharacterDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.EnemyDef;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.pixel.PixelBuffer;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.util.List;

/** Pixel art of the route beyond act 4: doors, key halves and the pictures of the endings, built from existing sprites. */
final class PathArt {
    private static final int INK = Widgets.INK;

    private PathArt() {
    }

    // ================================================================== doors and keys

    /**
     * A stone arch, {@code u} screen pixels per art pixel, standing on {@code bottom}. Open doors glow in their colour,
     * shut ones are planks with a padlock.
     */
    static void door(Graphics2D g, double cx, double bottom, int u, int rgb, boolean open, double time) {
        int w = 15, h = 22;
        double x0 = Math.round(cx - w * u / 2.0), y0 = Math.round(bottom - h * u);
        for (int row = 0; row < h; row++) {
            int inset = arch(row);
            double y = y0 + row * u;
            Widgets.rect(g, x0 + inset * u, y, (w - 2 * inset) * u, u, INK);
            if (row == 0) continue;
            int in2 = arch(row) + 1;
            Widgets.rect(g, x0 + in2 * u, y, (w - 2 * in2) * u, u, row % 4 == 0 ? 0x5A4E52 : 0x6E6266);
            int in3 = Math.max(arch(row - 1), arch(row)) + 3;
            if (row < 3 || in3 * 2 >= w) continue;
            int fill;
            if (open) {
                double t = 0.5 + 0.5 * Math.sin(time * 3 - row * 0.4);
                fill = PixelBuffer.mix(rgb, 0xFFFFFF, (int) (40 + 60 * t * (row / (double) h)));
            } else {
                fill = (in3 + row) % 2 == 0 ? 0x4A3022 : 0x3E281C;
            }
            Widgets.rect(g, x0 + in3 * u, y, (w - 2 * in3) * u, u, row == h - 1 ? INK : fill);
            if (!open && row % 5 == 0) Widgets.rect(g, x0 + in3 * u, y, (w - 2 * in3) * u, u, 0x2A1A12);
        }
        if (open) {
            Draw2.glow(g, cx, bottom - h * u * 0.45, w * u * 0.9, Theme.rgb(rgb), 0.16 + 0.06 * Math.sin(time * 2));
        } else {
            double lx = cx - 2 * u, ly = bottom - 10 * u;
            Widgets.rect(g, lx + u, ly - 2 * u, 2 * u, u, 0x8A8A92);
            Widgets.rect(g, lx, ly - u, u, 2 * u, 0x8A8A92);
            Widgets.rect(g, lx + 3 * u, ly - u, u, 2 * u, 0x8A8A92);
            Widgets.rect(g, lx - u, ly + u, 6 * u, 4 * u, INK);
            Widgets.rect(g, lx, ly + u, 4 * u, 3 * u, 0xC9A04A);
            Widgets.rect(g, lx + 1.5 * u, ly + 2 * u, u, u, INK);
        }
    }

    /** How far the arch is pulled in at a row from the top. */
    private static int arch(int row) {
        return row >= 5 ? 0 : new int[]{4, 2, 1, 1, 0}[row];
    }

    /** Half of the Margin key: the bow (left) or the blade (right); outlined when not held. */
    static void keyHalf(Graphics2D g, double cx, double cy, int u, boolean bow, boolean held) {
        int body = held ? 0xF2BF4C : 0x5A4C50, shine = held ? 0xFFF0B0 : 0x6A5C60;
        double x = Math.round(cx - 4 * u), y = Math.round(cy - 3 * u);
        if (bow) {
            Widgets.rect(g, x, y, 6 * u, 6 * u, INK);
            Widgets.rect(g, x + u, y + u, 4 * u, 4 * u, body);
            Widgets.rect(g, x + 2 * u, y + 2 * u, 2 * u, 2 * u, INK);
            Widgets.rect(g, x + 6 * u, y + 2 * u, 2 * u, 2 * u, INK);
            Widgets.rect(g, x + 5 * u, y + 2.5 * u, 3 * u, u, body);
            Widgets.rect(g, x + u, y + u, u, u, shine);
        } else {
            Widgets.rect(g, x, y + 2 * u, 8 * u, 2 * u, INK);
            Widgets.rect(g, x, y + 2.5 * u, 7 * u, u, body);
            Widgets.rect(g, x + 4 * u, y + 3.5 * u, u, 2 * u, INK);
            Widgets.rect(g, x + 6 * u, y + 3.5 * u, u, 2.5 * u, INK);
            Widgets.rect(g, x + 4 * u, y + 3.5 * u, u, 1.5 * u, body);
            Widgets.rect(g, x + 6 * u, y + 3.5 * u, u, 2 * u, body);
            Widgets.rect(g, x + u, y + 2.5 * u, u, u, shine);
        }
    }

    /** Both halves side by side, the bow on the left. */
    static void keys(Graphics2D g, double cx, double cy, int u, List<String> held) {
        keyHalf(g, cx - 4.5 * u, cy, u, true, held.contains("gate"));
        keyHalf(g, cx + 4.5 * u, cy, u, false, held.contains("door"));
    }

    // ================================================================== ending pictures

    /** The picture of an ending inside a box, from sprites of the game: hero, bosses and the world. */
    static void ending(Graphics2D g, Content c, String ending, CharacterDef hero, double x, double y, double w, double h, double time) {
        Shape clip = g.getClip();
        g.clipRect((int) x, (int) y, (int) w, (int) h);
        double cx = x + w / 2, floor = y + h * 0.82;
        switch (ending) {
            case "heaven" -> {
                sky(g, x, y, w, h, 0xFFF4D0, 0x8FB8E8);
                for (int i = 0; i < 7; i++) cloud(g, x + (i * 173 + time * 9) % (w + 120) - 60, y + 40 + i * 37 % 150, 3 + i % 3, 0xFFFFFF);
                boss(g, c, "the_radiance", "spire", cx + w * 0.34, y + h * 0.24, h * 0.46, time, 0.6);
                for (int i = 0; i < 9; i++) {
                    double sx = x + w * 0.08 + i * w * 0.07, sy = floor - i * h * 0.06;
                    Widgets.rect(g, sx, sy, w * 0.09, h * 0.06, INK);
                    Widgets.rect(g, sx + 2, sy + 2, w * 0.09 - 4, h * 0.03, 0xFFF8E8);
                }
                Pix.hero(g, hero, x + w * 0.08 + 8 * w * 0.07 + w * 0.045, floor - 8 * h * 0.06 - h * 0.09, h * 0.2, time, false);
                bell(g, x + w * 0.08 + 8 * w * 0.07 + w * 0.045, y + h * 0.08, 4);
            }
            case "hell" -> {
                sky(g, x, y, w, h, 0x1A0608, 0x8A2010);
                for (int i = 0; i < 30; i++) {
                    double ex = x + (i * 97) % w, ey = y + h - (time * (20 + i % 5 * 9) + i * 61) % h;
                    Widgets.rect(g, ex, ey, 4, 4, i % 3 == 0 ? 0xFFB040 : 0xE0402A);
                }
                boss(g, c, "the_adversary", "pit", cx, y + h * 0.26, h * 0.5, time, 0.35);
                String[] heap = {"mushroom_king", "gravekeeper", "frost_wyrm", "forge_titan", "warlord", "drowned_queen", "cinder_god", "void_king", "archbishop"};
                for (int i = 0; i < heap.length; i++) {
                    if (!c.hasEnemy(heap[i])) continue;
                    int row = i < 4 ? 0 : i < 7 ? 1 : 2, first = row == 0 ? 0 : row == 1 ? 4 : 7, n = row == 0 ? 4 : row == 1 ? 3 : 2;
                    double px = cx + (i - first - (n - 1) / 2.0) * h * 0.17, py = floor + h * 0.04 - row * h * 0.11;
                    Pix.enemy(g, c.enemy(heap[i]), px, py, h * 0.22, 0, true, i % 2 == 0);
                }
                Pix.hero(g, hero, cx, floor - h * 0.33, h * 0.2, time, false);
                crown(g, cx + h * 0.1, floor - h * 0.42, 3);
            }
            case "lore" -> {
                sky(g, x, y, w, h, 0x2A0610, 0x5A1020);
                double beat = Math.max(0, Math.sin(time * 5)) * 0.06;
                if (c.hasEnemy("heart_of_dread")) Pix.enemy(g, c.enemy("heart_of_dread"), cx, y + h * 0.36, h * (0.55 + beat), time, false, false);
                int i = 0, n = 0;
                for (CharacterDef d : c.characters()) if (d.variantOf() == null && !d.id().equals(hero.id())) n++;
                for (CharacterDef d : c.characters()) {
                    if (d.variantOf() != null || d.id().equals(hero.id())) continue;
                    int col = i % 7, row = i++ / 7;
                    double px = x + w * 0.1 + col * w * 0.8 / 6 + row * w * 0.06, py = floor - h * 0.04 - row * h * 0.1;
                    Pix.hero(g, d, px, py, h * 0.16, 0, true);
                }
                Pix.hero(g, hero, cx, floor + h * 0.06, h * 0.24, time, false);
            }
            default -> {
                sky(g, x, y, w, h, 0xE8DCC0, 0xD0BC94);
                for (int k = 0; k < 14; k++) {
                    double ly = y + 24 + k * h / 15, lw = w * (0.5 + (k * 37 % 30) / 100.0);
                    Widgets.rect(g, x + w * 0.2, ly, lw * 0.75, 3, 0x6A5A48);
                    if (k % 4 == 1) Widgets.rect(g, x + w * 0.2, ly - 1, lw * 0.5, 5, 0x2A1A12);
                }
                Widgets.rect(g, x + w * 0.16, y, 3, h, 0xC0302A);
                boss(g, c, "the_reader", "margin", x + w * 0.74, y + h * 0.4, h * 0.46, time, 0.8);
                if (c.hasEnemy("the_author")) Pix.enemy(g, c.enemy("the_author"), x + w * 0.74, floor - h * 0.1, h * 0.3, time, false, true);
                Pix.hero(g, hero, x + w * 0.38, floor - h * 0.1, h * 0.24, time, false);
                quill(g, x + w * 0.38 + h * 0.07, floor - h * 0.1, 3);
            }
        }
        for (int i = 0; i < 6; i++) {
            int a = 110 - i * 18;
            g.setColor(new Color(0, 0, 0, Math.max(0, a)));
            g.fillRect((int) x, (int) y + i * 4, (int) w, 4);
            g.fillRect((int) x, (int) (y + h) - (i + 1) * 4, (int) w, 4);
        }
        g.setClip(clip);
    }

    private static void sky(Graphics2D g, double x, double y, double w, double h, int top, int bottom) {
        for (int i = 0; i < 16; i++) Widgets.rect(g, x, y + i * h / 16, w, h / 16 + 1, PixelBuffer.mix(top, bottom, i * 16));
    }

    private static void cloud(Graphics2D g, double x, double y, int u, int rgb) {
        Widgets.rect(g, x, y + 4 * u, 16 * u, 4 * u, rgb);
        Widgets.rect(g, x + 3 * u, y + u, 6 * u, 4 * u, rgb);
        Widgets.rect(g, x + 8 * u, y + 2 * u, 5 * u, 3 * u, rgb);
    }

    /** A boss (or else the first boss of a biome), large and faint, as the ending's presence. */
    private static void boss(Graphics2D g, Content c, String id, String biome, double cx, double cy, double box, double time, double alpha) {
        EnemyDef d;
        if (c.hasEnemy(id)) d = c.enemy(id);
        else if (c.hasBiome(biome) && !c.biome(biome).bosses().isEmpty()) d = c.enemy(c.biome(biome).bosses().get(0));
        else return;
        var comp = g.getComposite();
        g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, (float) alpha));
        Pix.enemy(g, d, cx, cy, box, time, false, true);
        g.setComposite(comp);
    }

    private static void bell(Graphics2D g, double cx, double y, int u) {
        Widgets.rect(g, cx - 5 * u, y + 2 * u, 10 * u, 8 * u, INK);
        Widgets.rect(g, cx - 4 * u, y + 3 * u, 8 * u, 6 * u, 0xE0B040);
        Widgets.rect(g, cx - 6 * u, y + 9 * u, 12 * u, 2 * u, INK);
        Widgets.rect(g, cx - u, y, 2 * u, 3 * u, INK);
        Widgets.rect(g, cx - u, y + 10 * u, 2 * u, 2 * u, 0x8A6A20);
        Widgets.rect(g, cx - 3 * u, y + 4 * u, u, 3 * u, 0xFFF0B0);
    }

    private static void crown(Graphics2D g, double cx, double y, int u) {
        Widgets.rect(g, cx - 5 * u, y + 2 * u, 10 * u, 5 * u, INK);
        Widgets.rect(g, cx - 4 * u, y + 3 * u, 8 * u, 3 * u, 0xF2BF4C);
        for (int i = 0; i < 3; i++) {
            Widgets.rect(g, cx - 5 * u + i * 4 * u, y, 2 * u, 3 * u, INK);
            Widgets.rect(g, cx - 4.5 * u + i * 4 * u, y + 0.5 * u, u, 2.5 * u, 0xF2BF4C);
        }
        Widgets.rect(g, cx - u, y + 4 * u, 2 * u, u, 0xE0402A);
    }

    private static void quill(Graphics2D g, double x, double y, int u) {
        for (int i = 0; i < 9; i++) {
            Widgets.rect(g, x + i * u, y - i * u, 2 * u, 2 * u, INK);
            Widgets.rect(g, x + i * u + u * 0.5, y - i * u + u * 0.5, u, u, i < 3 ? 0x2A1A12 : 0xF6EAD0);
        }
        Widgets.rect(g, x + 4 * u, y - 7 * u, 3 * u, 2 * u, 0xF6EAD0);
    }

    /** Soft round glow. */
    private static final class Draw2 {
        static void glow(Graphics2D g, double cx, double cy, double r, Color c, double alpha) {
            for (int i = 4; i >= 1; i--) io.github.lucasstml.towerrogue.ui.Draw.circle(g, cx, cy, r * i / 4, Theme.alpha(c, alpha / 2));
        }
    }
}
