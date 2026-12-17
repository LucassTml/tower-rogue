package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.battle.Zone;
import io.github.lucasstml.towerrogue.ui.pixel.PixelBuffer;

/**
 * Draws the lasting areas of a battle under the units. Every kind has its own texture; all share a
 * rim that empties clockwise as the zone runs out.
 */
final class ZonePainter {
    private static final int INK = 0x1B1018;
    private static final double TAU = Math.PI * 2;

    private enum Look { ICE, VORTEX, CLOUD, ARROWS, FIRE, PLAIN }

    private ZonePainter() {
    }

    static void paint(PixelBuffer b, Zone z, int tile, double time) {
        if (z.radius <= 0) return; // a timer, not an area
        if (BattleFx.puddle(b, z, tile, time)) return;
        double x = z.x * tile, y = z.y * tile, r = z.radius * tile * Math.min(1, 0.3 + z.age() * 5);
        double left = z.remainingFraction(), fade = Math.min(1, left * 4);
        int a = (int) (256 * fade);
        switch (look(z)) {
            case ICE -> ice(b, x, y, r, a);
            case VORTEX -> vortex(b, x, y, r, a, z.color, time);
            case CLOUD -> cloud(b, x, y, r, a, z.color, time);
            case ARROWS -> arrows(b, x, y, r, a, time);
            case FIRE -> fire(b, x, y, r, a, time);
            case PLAIN -> {
                b.ellipse(x, y, r, r, z.color, a / 3, true);
                b.ring(x, y, r * (0.4 + 0.5 * (time * 0.7 % 1)), 1, z.color, a / 2);
            }
        }
        b.ring(x, y, r, 1, INK, a / 3);
        b.arc(x, y, r, 2, left, PixelBuffer.mix(z.color, 0xFFFFFF, 70), Math.min(256, a + 40));
    }

    private static Look look(Zone z) {
        return switch (z.id) {
            case "cryomortar", "frostnova", "frost" -> Look.ICE;
            case "gravwell", "blackhole", "banish" -> Look.VORTEX;
            case "venomcloud", "venom" -> Look.CLOUD;
            case "arrowrain" -> Look.ARROWS;
            case "inferno", "brazier", "dragonhead", "sunforge", "meteor", "cannon", "mortar" -> Look.FIRE;
            default -> Look.PLAIN;
        };
    }

    /** Stable pseudo-random number in 0..1 for the i-th detail of a zone. */
    private static double rnd(int i, int salt) {
        int h = i * 374761393 + salt * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) & 0xFFFF) / 65536.0;
    }

    private static void ice(PixelBuffer b, double x, double y, double r, int a) {
        b.disc(x, y, r, 0x8CCCE8, a * 2 / 5);
        for (int i = 0; i < 6; i++) {
            double an = i * TAU / 6 + 0.4, d = r * 0.62;
            b.ellipse(x + Math.cos(an) * d, y + Math.sin(an) * d, r * 0.32, r * 0.24, 0xDCF8FC, a * 2 / 5, i % 2 == 0);
        }
        for (int i = 0; i < 7; i++) {
            double an = i * TAU / 7 + rnd(i, 3), mid = r * (0.35 + rnd(i, 4) * 0.2);
            double mx = x + Math.cos(an) * mid, my = y + Math.sin(an) * mid;
            b.line(x, y, mx, my, 1, 0xF4FCFF, a * 3 / 5);
            b.line(mx, my, x + Math.cos(an + 0.35) * r * 0.85, y + Math.sin(an + 0.35) * r * 0.85, 1, 0xF4FCFF, a / 2);
        }
        for (int i = 0; i < 8; i++) {
            double an = i * TAU / 8 + rnd(i, 5) * 0.5, d = r * (0.6 + rnd(i, 6) * 0.3);
            int px = PixelBuffer.snap(x + Math.cos(an) * d), py = PixelBuffer.snap(y + Math.sin(an) * d), h = 6 + (int) (rnd(i, 7) * 5) * 2;
            b.rect(px - 4, py - h / 2, 8, h / 2, 0x5494C8, a);
            b.rect(px - 2, py - h, 4, h, 0x8CCCE8, a);
            b.rect(px - 2, py - h, 2, h, 0xF4FCFF, a);
        }
    }

    private static void vortex(PixelBuffer b, double x, double y, double r, int a, int rgb, double time) {
        b.disc(x, y, r, 0x22143E, a / 3);
        b.disc(x, y, r * 0.7, 0x180E2C, a / 2);
        int steps = (int) Math.max(16, r / 4);
        for (int arm = 0; arm < 5; arm++) {
            for (int i = 0; i < steps; i++) {
                double d = (i + 1) / (double) steps, an = arm * TAU / 5 + d * 3.6 + time * 4.5;
                int c = i % 4 == 0 ? 0xDCA8F0 : rgb;
                b.dot(x + Math.cos(an) * r * d, y + Math.sin(an) * r * d, d < 0.5 ? 3 : d < 0.8 ? 2 : 1, c, (int) (a * (1.1 - d * 0.6)));
            }
        }
        b.disc(x, y, r * 0.26, 0x0C0A14, a);
        b.ring(x, y, r * 0.3, 2, 0xDCA8F0, a);
    }

    private static void cloud(PixelBuffer b, double x, double y, double r, int a, int rgb, double time) {
        b.ellipse(x, y, r, r, PixelBuffer.mix(rgb, INK, 120), a / 3, false);
        for (int i = 0; i < 12; i++) {
            double an = i * TAU / 12 + time * (i % 2 == 0 ? 0.35 : -0.25), d = r * (0.25 + rnd(i, 1) * 0.5);
            double size = r * (0.22 + rnd(i, 2) * 0.14) * (1 + 0.12 * Math.sin(time * 2 + i));
            int c = i % 3 == 0 ? PixelBuffer.mix(rgb, 0xFFFFFF, 70) : i % 3 == 1 ? rgb : PixelBuffer.mix(rgb, INK, 90);
            b.ellipse(x + Math.cos(an) * d, y + Math.sin(an) * d, size, size * 0.8, c, a / 2, true);
        }
        for (int i = 0; i < 9; i++) {
            double t = (time * 0.7 + rnd(i, 8)) % 1, d = r * 0.8 * Math.sqrt(rnd(i, 9)), an = rnd(i, 10) * TAU;
            b.dot(x + Math.cos(an) * d, y + Math.sin(an) * d - t * 26, t < 0.5 ? 3 : 2, PixelBuffer.mix(rgb, 0xFFFFFF, 120), (int) (a * (1 - t)));
        }
    }

    private static void arrows(PixelBuffer b, double x, double y, double r, int a, double time) {
        b.ellipse(x, y, r, r, 0x6C4C3A, a / 4, true);
        for (int i = 0; i < 22; i++) {
            double life = time * 1.4 + rnd(i, 1), t = life % 1;
            int n = (int) life * 31 + i;
            double d = r * 0.92 * Math.sqrt(rnd(n, 2)), an = rnd(n, 3) * TAU, px = x + Math.cos(an) * d, py = y + Math.sin(an) * d;
            double fall = Math.max(0, 0.25 - t) * 4, ox = fall * 50, oy = fall * 210;
            int k = (int) (a * Math.min(1, (1 - t) * 3));
            b.line(px + ox, py - oy, px + ox + 5, py - oy - 18, 1, 0xD2A468, k);
            b.dot(px + ox + 6, py - oy - 20, 2, 0xD8483A, k);
            if (fall == 0 && t < 0.4) b.ring(px, py, 3 + t * 22, 1, 0xCBB79A, k / 2);
        }
    }

    private static void fire(PixelBuffer b, double x, double y, double r, int a, double time) {
        b.disc(x, y, r, 0x5A1620, a / 3);
        b.ellipse(x, y, r * 0.9, r * 0.9, 0xE8662A, a / 3, true);
        int n = (int) Math.min(40, 8 + r / 5);
        for (int i = 0; i < n; i++) {
            double d = r * 0.9 * Math.sqrt(rnd(i, 1)), an = rnd(i, 2) * TAU, f = 0.5 + 0.5 * Math.sin(time * 9 + i * 1.7);
            int px = PixelBuffer.snap(x + Math.cos(an) * d), py = PixelBuffer.snap(y + Math.sin(an) * d), h = 6 + (int) (f * 6) * 2;
            b.rect(px - 4, py - h / 2, 8, h / 2, 0xE8662A, a);
            b.rect(px - 2, py - h, 4, h, 0xF8A83C, a);
            b.rect(px, py - h / 2, 2, h / 2, 0xFFE68A, a);
        }
    }
}
