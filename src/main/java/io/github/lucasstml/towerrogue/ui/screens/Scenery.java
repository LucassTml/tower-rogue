package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.content.CharacterDef;
import io.github.lucasstml.towerrogue.ui.Art;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Icons;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.pixel.PixelBuffer;
import io.github.lucasstml.towerrogue.ui.pixel.Sprites;
import io.github.lucasstml.towerrogue.ui.pixel.Strip;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;
import java.util.Random;

/**
 * Small dioramas for events and campfires: a night sky, the ground of the current biome and a cast
 * of existing sprites. Actors are written as {@code "sprite@x,y*scale"} with optional flags, where
 * x and y are fractions of the stage (y is where the feet stand) and the flags are {@code <} facing
 * left, {@code ~} floating, {@code #} silhouette and {@code !} glowing.
 */
final class Scenery {
    private static final int INK = 0x1B1018;

    private final PixelBuffer stage;
    private final int color;

    Scenery(ActDef biome, int w, int h, double horizon, int color, long seed) {
        this.stage = new PixelBuffer(w, h);
        this.color = color;
        Random rnd = new Random(seed);
        int hy = (int) (h * horizon) / 2 * 2;
        for (int y = 0; y < hy; y += 2) {
            double t = Math.floor(y / (double) hy * 9 + (y / 2 % 2) * 0.35) / 9;
            stage.rect(0, y, w, 2, PixelBuffer.mix(0x120C1C, PixelBuffer.mix(color, INK, 130), (int) (t * 190)), 256);
        }
        for (int i = 0; i < 46; i++) stage.dot(rnd.nextInt(w), rnd.nextInt(Math.max(1, hy - 40)), i % 9 == 0 ? 2 : 1, 0xF4E4D0, 60 + rnd.nextInt(130));
        stage.disc(w * 0.78, hy * 0.28, 30, 0xF4E4D0, 40);
        stage.disc(w * 0.78, hy * 0.28, 22, 0xF4E4D0, 210);
        stage.disc(w * 0.78 + 9, hy * 0.28 - 5, 18, PixelBuffer.mix(0x120C1C, color, 40), 256);

        List<Strip> tiles = GroundPainter.sample(biome);
        Strip props = Strip.load("tiles/" + biome.id() + "_props", 30);
        if (props != null) {
            for (int i = 0; i < 9; i++) {
                int k = 3 + rnd.nextInt(2), x = (int) (i * w / 8.0) - 15 * k + rnd.nextInt(30) - 15;
                stage.blit(props, rnd.nextInt(props.frames), x, hy - props.bottom * k + 10, k, rnd.nextBoolean(), PixelBuffer.mix(0x0E0914, color, 26), 236, 256);
            }
        }
        Strip ground = tiles.get(0), path = tiles.get(1);
        for (int y = hy; y < h; y += 60) {
            for (int x = 0; x < w; x += 60) {
                boolean road = (y - hy) / 60 == 1;
                Strip s = road ? path : ground;
                stage.blit(s, rnd.nextInt(Math.max(1, road ? s.frames : s.frames / 2 + 1)), x, y, 2, false, 0, 0, 256);
            }
            if ((y - hy) / 60 == 1) {
                for (int x = 0; x < w; x += 4) {
                    stage.rect(x, y - 2 - rnd.nextInt(2) * 2, 4, 4, INK, 120);
                    stage.rect(x, y + 58 + rnd.nextInt(2) * 2, 4, 4, INK, 120);
                }
            }
        }
        stage.rect(0, hy, w, 2, INK, 170);
        if (props != null) {
            for (int i = 0; i < 4; i++) {
                int x = i % 2 == 0 ? rnd.nextInt(w / 5) - 20 : w - 40 - rnd.nextInt(w / 5);
                stage.blit(props, rnd.nextInt(props.frames), x, hy - 26 + i / 2 * (h - hy - 60), 2, rnd.nextBoolean(), INK, 60, 256);
            }
        }
        // light pools in the middle, darkness at the rim
        for (int y = 0; y < h; y += 2) {
            for (int x = 0; x < w; x += 2) {
                double dx = (x - w / 2.0) / (w * 0.62), dy = (y - h * 0.62) / (h * 0.62);
                int a = (int) (Math.max(0, Math.min(1, dx * dx + dy * dy - 0.1)) * 230);
                if (((x + y) / 2 & 1) == 0) a += 10;
                stage.rect(x, y, 2, 2, INK, Math.min(230, a));
            }
        }
    }

    void draw(Graphics2D g, double x, double y, double time, CharacterDef hero, List<String> cast) {
        int w = stage.w, h = stage.h;
        g.drawImage(stage.image(), (int) x, (int) y, null);
        var clip = g.getClip();
        g.clipRect((int) x, (int) y, w, h);
        String twin = hero.variantOf() != null ? hero.variantOf() : hero.id() + "_alt";
        for (String a : cast) actor(g, a.replace("$twin", twin).replace("$hero", hero.id()), x, y, w, h, time);
        g.setColor(Theme.alpha(Theme.shade(Theme.rgb(color), 1.4), 0.55));
        for (int i = 0; i < 22; i++) {
            double t = (time * (0.05 + i % 5 * 0.012) + i * 0.137) % 1;
            int px = (int) (x + (i * 97 % w) + Math.sin(time + i) * 10), py = (int) (y + h - t * h);
            g.fillRect(px / 2 * 2, py / 2 * 2, i % 4 == 0 ? 4 : 2, i % 4 == 0 ? 4 : 2);
        }
        g.setClip(clip);
    }

    private static void actor(Graphics2D g, String spec, double ox, double oy, int w, int h, double time) {
        int at = spec.indexOf('@'), star = spec.indexOf('*');
        String name = spec.substring(0, at);
        String[] pos = spec.substring(at + 1, star).split(",");
        int scale = spec.charAt(star + 1) - '0';
        String flags = spec.substring(star + 2);
        double cx = ox + Double.parseDouble(pos[0]) * w, foot = oy + Double.parseDouble(pos[1]) * h;
        boolean floating = flags.contains("~");
        int phase = spec.hashCode() & 7;
        Strip s = Strip.load(name, name.startsWith("towers/") ? 32 : 0);
        double tall = s == null ? 16 * scale : (s.bottom - s.top) * scale;
        double bob = floating ? 14 + Math.round(Math.sin(time * 2.4 + phase) * 4) * 2 : 0;
        g.setColor(new Color(0, 0, 0, floating ? 60 : 100));
        double sw = s == null ? 14 * scale : (s.right - s.left) * scale;
        for (int i = 0; i < 3; i++) g.fillRect((int) (cx - sw * (0.5 - i * 0.07)), (int) foot - 5 + (i == 0 ? 2 : i == 1 ? 0 : -2), (int) (sw * (1 - i * 0.14)), i == 0 ? 2 : i == 1 ? 6 : 10);
        double cy = foot - bob;
        if (flags.contains("!")) {
            double r = tall * (0.75 + 0.05 * Math.sin(time * 3));
            for (int i = 3; i >= 1; i--) Draw.circle(g, cx, cy - tall / 2, r * i / 3 + 8, Theme.alpha(0xFFF0B0, 0.07));
        }
        if (s == null) {
            Icons.star(g, cx, cy - tall / 2, tall / 2, Theme.GOLD);
            return;
        }
        int f = s.frames > 1 ? s.frameAt(time + phase * 0.13, 4) : 0;
        double mid = cy - s.bottom * scale + s.fh * scale / 2.0;
        if (flags.contains("#")) Sprites.draw(g, s.image(f, 0x120A16, 0.87), cx, mid, scale, flags.contains("<"));
        else Art.draw(g, s, f, cx, mid, scale, flags.contains("<"));
    }
}
