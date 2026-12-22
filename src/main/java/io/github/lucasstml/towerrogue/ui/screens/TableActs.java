package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.audio.Audio;
import io.github.lucasstml.towerrogue.audio.Sfx;
import io.github.lucasstml.towerrogue.run.Tables;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.pixel.PixelBuffer;
import io.github.lucasstml.towerrogue.ui.pixel.Strip;

/**
 * Acts of the table games ({@link Tables}): the throw was made and saved before the curtain rises, and
 * these props show exactly that throw (the pocket, the reels). Positions are pixels of the stage.
 */
final class TableActs {
    private TableActs() {
    }

    /** Words for a bet as the player placed it. */
    static String bet(String bet) {
        return switch (bet) {
            case "under" -> "under 7";
            case "over" -> "over 7";
            case "seven" -> "exactly 7";
            default -> bet;
        };
    }

    // ================================================================== roulette

    /** A wheel of 37 bone pockets seen at an angle; the ball runs against the spin and drops into the pocket that was thrown. */
    static final class Roulette extends GambleAct {
        private static final int[] ORDER = {0, 32, 15, 19, 4, 21, 2, 25, 17, 34, 6, 27, 13, 36, 11, 30, 8, 23, 10, 5, 24, 16, 33, 1,
                20, 14, 31, 9, 22, 18, 29, 7, 28, 12, 35, 3, 26};
        private static final double CY = 196, RX = 176, RY = 84, POCKET = Math.PI * 2 / 37;
        private final int pocket, slot;
        private final double spins;

        Roulette(GambleShow show) {
            super(show);
            pocket = show.roll.faces()[0];
            int at = 0;
            for (int i = 0; i < 37; i++) if (ORDER[i] == pocket) at = i;
            slot = at;
            spins = 3 + show.rnd.nextInt(2);
            length = 2.55;
        }

        private double wheel(double t) {
            return 0.4 + 2.6 * (1 - Math.exp(-t / 1.1)) + 0.12 * t;
        }

        /** Angle of the ball; it settles in its pocket at {@link #length} and turns with the wheel after. */
        private double ball(double t) {
            double k = Math.max(0, 1 - t / length);
            return wheel(t) + (slot + 0.5) * POCKET - (spins * Math.PI * 2 + 1.3) * k * k;
        }

        private double radius(double t) {
            double k = t / length;
            if (k < 0.55) return 1.06;
            if (k >= 1) return 0.86;
            double d = (k - 0.55) / 0.45;
            return 1.06 - 0.2 * d + Math.abs(Math.sin(d * Math.PI * 3)) * 0.08 * (1 - d);
        }

        @Override
        void tick(double from, double to) {
            if (at(from, to, 0.02)) Audio.play(Sfx.GAMBLE_WHIRR);
            double a = Math.floor((ball(from) - wheel(from)) / POCKET), b = Math.floor((ball(to) - wheel(to)) / POCKET);
            if (to > length * 0.55 && to < length && a != b) Audio.play(Sfx.GAMBLE_TICK, 0.9 + show.rnd.nextDouble() * 0.2, 0.7);
            for (double k : new double[]{0.66, 0.77, 0.89}) {
                if (at(from, to, length * k)) {
                    Audio.play(Sfx.GAMBLE_KNOCK, 1.3, 0.5);
                    show.shake(1.5);
                }
            }
            if (at(from, to, length - 0.35)) Audio.play(Sfx.GAMBLE_HEART);
        }

        @Override
        void draw(PixelBuffer b, double t) {
            GambleShow.shadow(b, MID, CY + RY + 8, RX * 0.95, 0);
            double w = wheel(t);
            for (int y = (int) (CY - RY - 8) / 4 * 4; y < CY + RY + 16; y += 4) {
                for (int x = (int) (MID - RX - 8) / 4 * 4; x < MID + RX + 8; x += 4) {
                    double nx = (x + 2 - MID) / RX, ny = (y + 2 - CY) / RY, r = Math.hypot(nx, ny);
                    if (r > 1.12) continue;
                    double ang = Math.atan2(ny, nx);
                    int c;
                    if (r > 1.0) c = r > 1.08 ? 0x2E1A1E : 0x543028;                      // rim
                    else if (r > 0.92) c = 0x80502F;                                       // ball track
                    else if (r > 0.74) {                                                   // pockets
                        double rel = Math.floorMod((long) Math.floor((ang - w) / POCKET * 8), 37 * 8) / 8.0;
                        int i = (int) rel, n = ORDER[i];
                        c = rel - i < 0.14 ? 0xC88A2C : n == 0 ? 0x2E8A50 : Tables.red(n) ? 0xA82A2A : 0x282232;
                        if (t >= length && i == slot) c = PixelBuffer.mix(c, 0xFFF0A0, 90 + (int) (Math.sin(t * 12) * 50));
                    } else if (r > 0.3) {                                                  // cone
                        c = Math.floorMod((int) Math.floor((ang - w) / (Math.PI / 4)), 2) == 0 ? 0xAA7642 : 0x80502F;
                    } else c = r > 0.12 ? 0xC88A2C : 0xFFF0A0;                             // turret
                    double lit = -nx * 0.4 - ny * 0.6;
                    c = PixelBuffer.mix(c, lit > 0 ? 0xFFE6B0 : 0x0C060C, (int) (Math.abs(lit) * 70));
                    b.rect(x, y, 4, 4, c, 256);
                }
            }
            for (int k = 0; k < 4; k++) { // turret spokes
                double a = w + k * Math.PI / 2;
                b.line(MID, CY, MID + Math.cos(a) * RX * 0.26, CY + Math.sin(a) * RY * 0.26, 4, 0xEEC04A, 256);
            }
            double a = ball(t), r = radius(t), bx = MID + Math.cos(a) * RX * r, by = CY + Math.sin(a) * RY * r;
            b.disc(bx + 2, by + 3, 7, 0x0C060C, 120);
            b.disc(bx, by, 7, 0xE0CAA4, 256);
            b.disc(bx - 2, by - 2, 3, 0xFAF0D4, 256);
        }

        @Override
        String caption(double t) {
            if (t < length) return "Your bet: " + TableActs.bet(show.roll.table().getString("bet", ""));
            return pocket == 0 ? "0  green" : pocket + "  " + (Tables.red(pocket) ? "red" : "black");
        }

        @Override
        double focusX() {
            return MID + Math.cos(ball(length)) * RX * radius(length);
        }

        @Override
        double focusY() {
            return CY + Math.sin(ball(length)) * RY * radius(length);
        }
    }

    // ================================================================== cursed slot machine

    /** A cabinet with a mouth for a coin slot; three reels stop one by one, the last after a tease. */
    static final class Slots extends GambleAct {
        private static final String[] ICONS = {"ui/coin", "ui/chest", "ui/bolt", "ui/skull"};
        private static final double[] STOP = {1.0, 1.5, 2.3};
        private static final int TOP = 112, WIN = 84, CX0 = 248, GAP = 94, SYM = 80;
        private final Strip[] icons = new Strip[4];
        private final int[] faces;
        private final double[] laps = new double[3];

        Slots(GambleShow show) {
            super(show);
            faces = show.roll.faces();
            for (int i = 0; i < 4; i++) icons[i] = Strip.load(ICONS[i], 0);
            for (int i = 0; i < 3; i++) laps[i] = 4 * (5 + i * 2 + show.rnd.nextInt(2));
            length = 2.4;
        }

        /** Symbol position of a reel (in symbols); it lands on its face at its stop time. */
        private double pos(int reel, double t) {
            double k = Math.min(1, t / STOP[reel]);
            double ease = 1 - Math.pow(1 - k, 2.2);
            double bounce = k >= 1 ? Math.max(0, 0.18 * Math.sin((t - STOP[reel]) * 22) * Math.exp(-(t - STOP[reel]) * 9)) : 0;
            return faces[reel] + laps[reel] * (ease - 1) - bounce;
        }

        @Override
        void tick(double from, double to) {
            if (at(from, to, 0.02)) Audio.play(Sfx.GAMBLE_CHEW);
            if (at(from, to, 0.25)) Audio.play(Sfx.GAMBLE_WHIRR);
            for (int i = 0; i < 3; i++) {
                if (Math.floor(pos(i, from)) != Math.floor(pos(i, to)) && to < STOP[i]) Audio.play(Sfx.GAMBLE_TICK, 0.8 + i * 0.15, 0.5);
                if (at(from, to, STOP[i])) {
                    Audio.play(Sfx.GAMBLE_KNOCK, 1 - i * 0.1, 0.9);
                    show.shake(3 + i * 2);
                    show.fx.burst(CX0 + i * GAP, TOP + WIN, Theme.rgb(0xC88A2C), 8, 90, 3, 0.3);
                }
            }
            if (at(from, to, 1.85)) Audio.play(Sfx.GAMBLE_HEART);
        }

        @Override
        void draw(PixelBuffer b, double t) {
            int left = CX0 - 70, right = CX0 + 2 * GAP + 70;
            GambleShow.shadow(b, MID, 306, 190, 0);
            // cabinet
            b.rect(left, 36, right - left, 268, 0x2A2430, 256);
            b.rect(left + 8, 44, right - left - 16, 252, 0x4C4150, 256);
            b.rect(left + 8, 44, right - left - 16, 4, 0x766676, 256);
            b.rect(left + 8, 292, right - left - 16, 4, 0x2A2430, 256);
            // the mouth: a grin of teeth that chews at the start
            double chew = t < 0.5 ? Math.abs(Math.sin(t * 18)) * 8 : 0;
            int mw = 200, mx = (int) MID - mw / 2, my = 60;
            b.rect(mx, my, mw, 28 + (int) chew, 0x3A0D18, 256);
            for (int i = 0; i < 10; i++) {
                b.rect(mx + 4 + i * 20, my, 12, 10, 0xFAF0D4, 256);
                b.rect(mx + 4 + i * 20, my + 18 + (int) chew, 12, 10, 0xE0CAA4, 256);
            }
            boolean done = t >= length;
            int eye = !done ? 0xF8A83C : show.won() ? 0xFFF0A0 : 0xD8483A;
            for (int s = -1; s <= 1; s += 2) {
                b.rect((int) MID + s * 132 - 10, 56, 20, 20, 0x120A12, 256);
                b.rect((int) MID + s * 132 - 6, 60, 12, 12, eye, 256);
            }
            // reels
            for (int i = 0; i < 3; i++) {
                int cx = CX0 + i * GAP, wl = cx - 40;
                b.rect(wl - 6, TOP - 6, 92, WIN + 12, 0xC88A2C, 256);
                b.rect(wl, TOP, 80, WIN, 0xFAF0D4, 256);
                double p = pos(i, t);
                int base = (int) Math.floor(p);
                for (int k = -1; k <= 2; k++) {
                    int sym = Math.floorMod(base + k, 4);
                    double cy = TOP + WIN / 2.0 + (base + k - p) * SYM;
                    clipped(b, icons[sym], cx, cy, 4, TOP, TOP + WIN, t < STOP[i] - 0.05);
                }
                b.rect(wl, TOP, 80, 8, 0x0C060C, 70);
                b.rect(wl, TOP + WIN - 8, 80, 8, 0x0C060C, 70);
                if (done && show.roll.landed() < 5) b.rect(wl, TOP, 80, WIN, 0xFFF0A0, 40 + (int) (Math.sin(t * 10) * 30));
            }
            // payline and the lever
            b.rect(left + 12, TOP + WIN / 2 - 2, 8, 4, 0xD8483A, 256);
            b.rect(right - 20, TOP + WIN / 2 - 2, 8, 4, 0xD8483A, 256);
            double pull = t < 0.3 ? Math.sin(t / 0.3 * Math.PI) : 0;
            int lx = right + 18, ly = (int) (150 + pull * 70);
            b.rect(right, 196, 18, 24, 0x383F54, 256);
            b.line(lx, 206, lx, ly, 6, 0x94A0B0, 256);
            b.disc(lx, ly, 12, 0xA82A2A, 256);
            b.disc(lx - 4, ly - 4, 4, 0xF58A62, 256);
            // the coin tray
            b.rect(left + 60, 236, right - left - 120, 40, 0x120A12, 256);
            b.rect(left + 60, 236, right - left - 120, 4, 0x2A2430, 256);
        }

        /** A sprite cut to the rows of a reel window; while spinning it is smeared a little. */
        private static void clipped(PixelBuffer b, Strip s, double cx, double cy, int scale, int top, int bottom, boolean blur) {
            if (s == null) return;
            int x0 = PixelBuffer.snap(cx - s.fw * scale / 2.0), y0 = PixelBuffer.snap(cy - s.fh * scale / 2.0);
            for (int y = 0; y < s.fh; y++) {
                int py = y0 + y * scale;
                if (py < top || py + scale > bottom) continue;
                for (int x = 0; x < s.fw; x++) {
                    int c = s.argb(0, x, y);
                    if ((c >>> 24) == 0) continue;
                    b.rect(x0 + x * scale, py, scale, scale, c & 0xFFFFFF, 256);
                    if (blur && py + scale * 2 <= bottom) b.rect(x0 + x * scale, py + scale, scale, scale, c & 0xFFFFFF, 90);
                }
            }
        }

        @Override
        double focusY() {
            return TOP + WIN / 2.0;
        }
    }
}
