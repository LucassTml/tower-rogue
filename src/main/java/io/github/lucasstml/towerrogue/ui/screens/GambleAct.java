package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.audio.Audio;
import io.github.lucasstml.towerrogue.audio.Sfx;
import io.github.lucasstml.towerrogue.run.GambleRoll;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.pixel.PixelBuffer;
import io.github.lucasstml.towerrogue.ui.pixel.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * One way to keep the player waiting for a gamble. An act knows the result from the start and steers
 * towards it; the result must be readable from the props at {@link #length}, not a moment earlier.
 * Positions are pixels of the {@link GambleShow} stage.
 */
abstract class GambleAct {
    /** Pixels of the stage per art pixel of a prop. */
    static final int S = 4;
    static final double MID = GambleShow.W / 2.0;

    final GambleShow show;
    /** Seconds of suspense before the result. */
    double length = 2.1;

    GambleAct(GambleShow show) {
        this.show = show;
    }

    static GambleAct create(String anim, GambleShow show) {
        return switch (anim) {
            case "dice" -> new Dice(show);
            case "coin" -> new Coin(show);
            case "cups" -> new Cups(show);
            case "crates" -> new Crates(show);
            case "cards" -> new Cards(show);
            case "vending" -> new Vending(show, false);
            case "kick" -> new Vending(show, true);
            case "mimic" -> new Mimic(show);
            case "roulette" -> new TableActs.Roulette(show);
            case "slots" -> new TableActs.Slots(show);
            case "sevens" -> new Dice(show);
            default -> new Wheel(show);
        };
    }

    /** Sounds, shakes and particles between two moments. */
    abstract void tick(double from, double to);

    /** Draws the moment {@code t}; it keeps running after {@link #length}. */
    abstract void draw(PixelBuffer b, double t);

    /** Words above the props at moment {@code t} (the bet, then what came out), or null. */
    String caption(double t) {
        return null;
    }

    /** Where the result bursts out. */
    double focusX() {
        return MID;
    }

    double focusY() {
        return 170;
    }

    static Strip art(String name, int frameWidth) {
        return Strip.load("gamble/" + name, frameWidth);
    }

    static boolean at(double from, double to, double moment) {
        return from < moment && to >= moment;
    }

    /** 0 before {@code a}, 1 after {@code b}, smooth in between. */
    static double ramp(double t, double a, double b) {
        double k = Math.max(0, Math.min(1, (t - a) / (b - a)));
        return k * k * (3 - 2 * k);
    }

    /** A stake other than the landed one, to fill the places the player did not get. */
    int other(int nth) {
        List<Integer> left = new ArrayList<>();
        for (int i = 0; i < show.looks.size(); i++) if (i != show.roll.landed() && show.roll.stakes().get(i).chance() > 0) left.add(i);
        return left.isEmpty() ? show.roll.landed() : left.get(nth % left.size());
    }

    /** Three stakes in the order landed, other, other; with only two, the likelier one appears twice. */
    int[] three() {
        List<GambleRoll.Stake> s = show.roll.stakes();
        int a = show.roll.landed();
        if (s.size() > 2) return new int[]{a, other(0), other(1)};
        return new int[]{a, other(0), s.size() < 2 || s.get(a).chance() > s.get(other(0)).chance() ? a : other(0)};
    }

    // ================================================================== bone dice

    /** Two dice: the first says nothing yet, the second stands on the wrong face before it tips over. High wins. */
    private static final class Dice extends GambleAct {
        private static final int[][] HIGH = {{1, 6}, {2, 6}, {3, 6}, {4, 5}, {1, 6}, {5, 6}}, LOW = {{1, 1}, {1, 1}, {2, 1}, {3, 2}, {1, 2}, {4, 1}};
        private static final double[] REST = {236, 448}, LAND = {1.05, 1.5};
        private final Strip die = art("die", 32);
        private final int first, second, rival;

        Dice(GambleShow show) {
            super(show);
            boolean snake = show.roll.result().outcomes().toString().contains("Snake eyes");
            int[] pair = show.roll.faces() != null ? show.roll.faces() : snake ? LOW[0] : (show.won() ? HIGH : LOW)[show.rnd.nextInt(6)];
            first = pair[0];
            second = pair[1];
            rival = show.roll.faces() != null ? (second <= 3 ? second + 3 : second - 3) : show.won() ? 1 : 6;
            length = 2.15;
        }

        @Override
        String caption(double t) {
            if (show.roll.faces() == null) return null;
            if (t < length) return "Your bet: " + TableActs.bet(show.roll.table().getString("bet", ""));
            return first + " + " + second + " = " + (first + second);
        }

        @Override
        void tick(double from, double to) {
            for (double t = 0; t < 0.75; t += 0.13) if (at(from, to, t + 0.02)) Audio.play(Sfx.GAMBLE_ROLL);
            for (int i = 0; i < 2; i++) {
                for (double k : new double[]{0.52, 0.8, 1}) {
                    if (!at(from, to, LAND[i] * k)) continue;
                    Audio.play(Sfx.GAMBLE_KNOCK, 1.2 - k * 0.3, 0.6 + k * 0.4);
                    show.shake(k * 5);
                    show.fx.burst(x(i, to), 284, Theme.rgb(0xB8C8A0), 6, 90, 3, 0.3);
                }
            }
            for (double t : new double[]{1.62, 1.86}) if (at(from, to, t)) Audio.play(Sfx.GAMBLE_HEART);
            if (at(from, to, 2.08)) Audio.play(Sfx.GAMBLE_KNOCK, 0.8, 1);
        }

        private static double x(int i, double t) {
            double k = Math.min(1, t / LAND[i]);
            return REST[i] - Math.pow(1 - k, 1.7) * (REST[i] + 120);
        }

        private static double height(int i, double t) {
            double k = t / LAND[i];
            if (k >= 1) return 0;
            return k < 0.52 ? 170 * (1 - Math.pow(k / 0.26 - 1, 2)) + 40 * (1 - k / 0.52) : k < 0.8 ? 64 * (1 - Math.pow((k - 0.66) / 0.14, 2)) : 20 * (1 - Math.pow((k - 0.9) / 0.1, 2));
        }

        @Override
        void draw(PixelBuffer b, double t) {
            for (int i = 0; i < 2; i++) {
                int shown = i == 0 ? first : t < 1.98 ? rival : second, turn = 0;
                double x = x(i, t), up = height(i, t), lean = 0;
                if (t < LAND[i]) turn = (int) Math.ceil(Math.pow(1 - t / LAND[i], 1.5) * 26 - 0.15);
                else if (i == 1 && t < length) { // on the edge between two faces
                    double k = (t - LAND[1]) / (length - LAND[1]);
                    lean = Math.sin(k * k * 26) * 0.2 * k;
                    if (t > 1.9) {
                        turn = t < 1.94 ? 1 : t < 1.98 ? 2 : t < 2.03 ? 6 : t < 2.08 ? 7 : 0;
                        up = 34 * Math.sin(Math.PI * Math.min(1, (t - 1.9) / 0.2));
                    }
                }
                if (t >= length && show.won()) up = Math.abs(Math.sin((t - length) * 9 + i)) * 26 * Math.max(0, 1 - (t - length) * 1.4);
                GambleShow.shadow(b, x, 286, 62, up);
                int frame = (shown - 1) * 8 + Math.floorMod(turn, 8), tint = show.won() ? 0xFFE28A : 0x5A1020;
                if (lean != 0) GambleShow.turned(b, die, frame, x + lean * 60, 230 - up, S, lean, 1);
                else GambleShow.sprite(b, die, frame, x, 230 - up, S, false, tint, t >= length ? (int) (show.won() ? Math.max(0, 200 - (t - length) * 500) : 70) : 0, 256);
            }
        }

        @Override
        double focusX() {
            return REST[1];
        }

        @Override
        double focusY() {
            return 216;
        }
    }

    // ================================================================== coin

    /** A coin with a star and a skull. It nearly settles on the wrong face before it makes its last half turn. */
    private static final class Coin extends GambleAct {
        private final Strip coin = art("coin", 40);
        private final double turns;
        private int lastFrame;

        Coin(GambleShow show) {
            super(show);
            length = 2.3;
            turns = 6 + (show.won() ? 0 : 0.5);
        }

        /** Turns still to go; 0 = lying on the final face. */
        private double left(double t) {
            double k = t / length;
            if (k < 0.7) return 0.5 + (turns - 0.5) * Math.pow(1 - k / 0.7, 1.8);
            return k < 0.86 ? 0.5 - 0.05 * Math.sin((k - 0.7) / 0.16 * Math.PI * 3) : 0.5 * (1 - ramp(k, 0.86, 0.99));
        }

        private double y(double t) {
            double k = t / length;
            if (k < 0.5) return 188 - 130 * (1 - Math.pow(k / 0.25 - 1, 2)) + 80 * Math.max(0, 1 - k / 0.12);
            if (k < 0.7) return 188 - 44 * (1 - Math.pow((k - 0.6) / 0.1, 2));
            return k < 0.8 ? 188 - 12 * (1 - Math.pow((k - 0.75) / 0.05, 2)) : 188;
        }

        @Override
        void tick(double from, double to) {
            if (at(from, to, 0.01)) Audio.play(Sfx.GAMBLE_FLIP);
            for (double k : new double[]{0.5, 0.7, 0.8}) {
                if (!at(from, to, length * k)) continue;
                Audio.play(Sfx.GAMBLE_FLIP, 1.5 - k * 0.6, 0.9 - k * 0.5);
                show.shake(8 - k * 8);
                show.fx.sparks(MID, 280, Theme.rgb(0xFFE28A), 12, 200);
            }
            if (to < length * 0.5 && show.rnd.nextInt(2) == 0) show.fx.mote(MID + show.rnd.nextInt(120) - 60, y(to), 0, 30, 40, 4, Theme.rgb(0xF8D870), 0.4, 0);
            int f = (int) (left(to) * 2);
            if (f != lastFrame && to < length * 0.55) Audio.play(Sfx.GAMBLE_TICK, 1.4, 0.5);
            lastFrame = f;
            for (double t : new double[]{1.62, 1.9}) if (at(from, to, t)) Audio.play(Sfx.GAMBLE_HEART);
        }

        @Override
        void draw(PixelBuffer b, double t) {
            double after = t - length, up = 188 - y(Math.min(t, length));
            if (after > 0 && show.won()) up = 40 * Math.abs(Math.sin(after * 8)) * Math.max(0, 1 - after * 1.6);
            // counted backwards from the final face, so the wrong one always has its moment
            double angle = (show.won() ? 0 : 0.5) - left(t);
            int frame = Math.floorMod((int) Math.round(angle * 16), 16);
            double wobble = t > length * 0.8 && after < 0 ? Math.sin(t * 34) * 3 * (1 - t / length) * 5 : 0;
            GambleShow.shadow(b, MID, 284, 84, up);
            GambleShow.sprite(b, coin, frame, MID + wobble, 188 - up, 5, false, 0xFFF4C8, after > 0 && show.won() ? (int) Math.max(0, 220 - after * 700) : 0, 256);
        }

        @Override
        double focusY() {
            return 188;
        }
    }

    // ================================================================== wheel of fortune

    /** The slices are as wide as the real chances. It creeps to a stop right next to a border. */
    private static final class Wheel extends GambleAct {
        private static final int PEGS = 16;
        private static final double CY = 176;
        private final Strip rim = art("wheel_rim", 78), hub = art("wheel_hub", 24), pointer = art("wheel_pointer", 20), stand = art("wheel_stand", 100);
        /** Start of each slice in turns, and what it stands for. */
        private final List<double[]> slices = new ArrayList<>();
        private final double end, spin;
        private double flick;

        Wheel(GambleShow show) {
            super(show);
            length = 2.5;
            List<GambleRoll.Stake> stakes = show.roll.stakes();
            int rounds = stakes.size() == 2 ? 3 : 2;
            double at = 0;
            for (int r = 0; r < rounds; r++) {
                for (int i = 0; i < stakes.size(); i++) {
                    double w = stakes.get(i).chance() / rounds;
                    if (w <= 0) continue;
                    slices.add(new double[]{at, w, i});
                    at += w;
                }
            }
            List<double[]> mine = slices.stream().filter(s -> s[2] == show.roll.landed()).toList();
            double[] goal = mine.get(show.rnd.nextInt(mine.size()));
            // either it only just made it into the slice, or one more breath would have pushed it out
            double edge = Math.min(0.012, goal[1] * 0.3);
            end = show.rnd.nextInt(3) > 0 ? goal[0] + edge : goal[0] + goal[1] - edge;
            spin = 3.2 + show.rnd.nextDouble() * 0.6;
        }

        /** Place on the wheel under the pointer, in turns. */
        private double under(double t) {
            double k = Math.min(1, t / length);
            return end - spin * Math.pow(1 - k, 2.6);
        }

        @Override
        void tick(double from, double to) {
            flick = Math.max(0, flick - (to - from) * 9);
            if (Math.floor(under(from) * PEGS) != Math.floor(under(to) * PEGS)) {
                double speed = (under(to) - under(from)) / (to - from);
                flick = 1;
                Audio.play(Sfx.GAMBLE_TICK, 0.8 + Math.min(0.6, speed * 0.2), 1);
                show.shake(1.6);
            }
            for (double t : new double[]{1.9, 2.2}) if (at(from, to, t)) Audio.play(Sfx.GAMBLE_HEART);
        }

        @Override
        void draw(PixelBuffer b, double t) {
            double at = under(t), after = t - length;
            GambleShow.sprite(b, stand, 0, MID, GambleShow.H - stand.fh * S / 2.0, S);
            double[] goal = slice(end);
            for (int y = -30; y < 30; y++) {
                for (int x = -30; x < 30; x++) {
                    double r = Math.hypot(x + 0.5, y + 0.5);
                    if (r > 30) continue;
                    double turn = Math.atan2(x + 0.5, -y - 0.5) / (Math.PI * 2) + at;
                    double[] s = slice(turn);
                    double in = turn - Math.floor(turn) - s[0], px = Math.min(in, s[1] - in) * Math.PI * 2 * r;
                    int c = tone(s);
                    if (r > 26) c = PixelBuffer.mix(c, 0x0C060C, 60);
                    else if (((int) r) % 7 == 0) c = PixelBuffer.mix(c, 0x0C060C, 22);
                    if (px < 0.75) c = 0x1B1018;
                    else if (px < 1.7) c = PixelBuffer.mix(c, 0xFFF4D0, 70);
                    if (after > 0) c = s == goal ? PixelBuffer.mix(c, 0xFFF4C8, (int) (60 + 60 * Math.sin(after * 18))) : PixelBuffer.mix(c, 0x0C060C, 120);
                    b.rect((int) MID + x * S, (int) CY + y * S, S, S, c, 256);
                }
            }
            for (double[] s : slices) {
                double a = (s[0] + s[1] / 2 - at) * Math.PI * 2, room = s[1] * Math.PI * 2 * 80;
                if (room > 26) show.icon(b, (int) s[2], MID + Math.sin(a) * 80, CY - Math.cos(a) * 80, 2);
            }
            GambleShow.sprite(b, rim, after > 0 && show.won() ? (int) (t * 12) : (int) (t * 5), MID, CY, S);
            GambleShow.sprite(b, hub, after < 0 ? 0 : show.won() ? 1 : 2, MID, CY, S);
            GambleShow.sprite(b, pointer, flick > 0.6 ? 2 : flick > 0.15 ? 1 : 0, MID, 34, S);
        }

        private double[] slice(double turn) {
            double p = turn - Math.floor(turn);
            for (double[] s : slices) if (p < s[0] + s[1]) return s;
            return slices.get(slices.size() - 1);
        }

        private int tone(double[] s) {
            int i = (int) s[2];
            boolean good = show.roll.stakes().get(i).good();
            return good ? PixelBuffer.mix(show.looks.get(i).color(), 0x3A2A1A, 70) : i % 2 == 0 ? 0x4A3450 : 0x6E2230;
        }

        @Override
        double focusY() {
            return 80;
        }
    }

    // ================================================================== cups

    /** Shows what lies where, then shuffles. An attentive eye can follow the right cup. */
    private static final class Cups extends GambleAct {
        private static final double[] X = {134, 342, 550};
        private static final double FROM = 0.72, EACH = 0.2;
        private static final int SWAPS = 5;
        private final Strip cup = art("cup", 34);
        private final int[] under = three();
        private final int[][] swaps = new int[SWAPS][];
        private final int[] start = {0, 1, 2};

        Cups(GambleShow show) {
            super(show);
            length = 2.35;
            for (int i = 2; i > 0; i--) {
                int j = show.rnd.nextInt(i + 1), x = start[i];
                start[i] = start[j];
                start[j] = x;
            }
            for (int i = 0; i < SWAPS; i++) {
                int skip = show.rnd.nextInt(3);
                swaps[i] = new int[]{skip == 0 ? 1 : 0, skip == 2 ? 1 : 2};
            }
        }

        @Override
        void tick(double from, double to) {
            if (at(from, to, 0.6)) {
                Audio.play(Sfx.GAMBLE_KNOCK, 0.7, 1);
                show.shake(6);
            }
            for (int i = 0; i < SWAPS; i++) if (at(from, to, FROM + i * EACH)) Audio.play(Sfx.GAMBLE_SLIDE, 1 + i * 0.06, 1);
            for (double t : new double[]{1.85, 2.12}) if (at(from, to, t)) Audio.play(Sfx.GAMBLE_HEART);
            if (at(from, to, length + 0.3)) Audio.play(Sfx.GAMBLE_SLIDE);
        }

        /** Slot of each cup after {@code n} swaps. */
        private int[] slots(int n) {
            int[] at = start.clone();
            for (int i = 0; i < n; i++) {
                for (int c = 0; c < 3; c++) at[c] = at[c] == swaps[i][0] ? swaps[i][1] : at[c] == swaps[i][1] ? swaps[i][0] : at[c];
            }
            return at;
        }

        @Override
        void draw(PixelBuffer b, double t) {
            double k = (t - FROM) / EACH;
            int done = (int) Math.max(0, Math.min(SWAPS, Math.floor(k)));
            double part = done >= SWAPS || k < 0 ? 0 : ramp(k - done, 0, 1);
            int[] at = slots(done), next = slots(Math.min(SWAPS, done + 1));
            for (int pass = -1; pass <= 1; pass++) {
                for (int c = 0; c < 3; c++) {
                    int way = Integer.compare(next[c], at[c]);
                    if (part == 0) way = 0;
                    if (way != pass) continue;
                    double x = X[at[c]] + (X[next[c]] - X[at[c]]) * part, y = 224 + way * Math.sin(Math.PI * part) * 34;
                    double up = 112 * (1 - ramp(t, 0.36, 0.6)), lean = 0;
                    if (c == 0 && t > 1.75) {
                        up = t < length ? 14 * Math.abs(Math.sin((t - 1.75) * 10.5)) : 130 * ramp(t, length, length + 0.12);
                        lean = t < length ? Math.sin((t - 1.75) * 21) * 0.1 : 0.35 * ramp(t, length, length + 0.12);
                    } else if (c != 0 && t > length + 0.3) {
                        up = 96 * ramp(t, length + 0.3, length + 0.5);
                    }
                    GambleShow.shadow(b, x, y + 62, 62, up);
                    if (up > 16) show.icon(b, under[c], x, y + 30, 4);
                    if (c == 0 && t >= length) b.ring(x, y + 30, 54 + Math.sin(t * 12) * 4, 2, show.won() ? 0xFFE28A : 0xE05561, 200);
                    if (lean != 0) GambleShow.turned(b, cup, 0, x + lean * 90, y - up, S, lean, 1);
                    else GambleShow.sprite(b, cup, c != 0 && t > 1.75 ? 1 : 0, x, y - up, S, false, 0x1B1018, c != 0 && t > 1.75 ? 70 : 0, 256);
                }
            }
        }

        @Override
        double focusX() {
            return X[slots(SWAPS)[0]];
        }

        @Override
        double focusY() {
            return 246;
        }
    }

    // ================================================================== crates

    /** A hand goes from crate to crate, slower and slower. Some of them look back. */
    private static final class Crates extends GambleAct {
        private static final double[] X = {134, 342, 550};
        private final Strip crate = art("crate", 40), arrow = Strip.load("ui/arrow", 0);
        private final int[] in = three();
        private final double[] steps = {0.1, 0.24, 0.38, 0.54, 0.74, 1.0, 1.36, 1.8};
        private final int chosen, growler;

        Crates(GambleShow show) {
            super(show);
            length = 2.3;
            chosen = show.rnd.nextInt(3);
            growler = (chosen + 2) % 3; // the neighbour the hand leaves last
        }

        /** Crate under the hand. */
        private int pick(double t) {
            int n = 0;
            while (n < steps.length && t >= steps[n]) n++;
            return Math.floorMod(chosen - (steps.length - n), 3);
        }

        @Override
        void tick(double from, double to) {
            for (double s : steps) {
                if (!at(from, to, s)) continue;
                Audio.play(Sfx.GAMBLE_KNOCK, 1.1 - s * 0.2, 0.9);
                show.fx.burst(X[pick(to)], 296, Theme.rgb(0xAE8C66), 5, 80, 3, 0.3);
                show.shake(3);
            }
            for (double t : new double[]{1.5, 1.95, 2.15}) if (at(from, to, t)) Audio.play(Sfx.GAMBLE_HEART);
        }

        @Override
        void draw(PixelBuffer b, double t) {
            int pick = pick(t);
            for (int i = 0; i < 3; i++) {
                int slot = Math.floorMod(i - chosen, 3), stake = in[slot], frame = 0;
                boolean mine = i == chosen, beast = show.looks.get(stake).sprite().equals("ui/sword");
                double x = X[i], hop = 0;
                if (i == pick && t < length) {
                    double since = t;
                    for (double s : steps) if (t >= s) since = t - s;
                    hop = 26 * Math.sin(Math.PI * Math.min(1, since / 0.14));
                    if (t > 1.9) x += PixelBuffer.snap(Math.sin(t * 70) * 5);
                }
                if (i == growler && t > 1.36 && t < length) frame = 1;
                if (mine && t > 2.02 && t < length) frame = 1;
                if (mine && t >= length) frame = beast ? 3 : 2;
                if (!mine && t > length + 0.3 && beast) frame = 1;
                GambleShow.shadow(b, x, 298, 78, hop);
                if (mine && t >= length && !beast) show.icon(b, stake, x, 176 - 40 * ramp(t, length, length + 0.2), 4);
                double bounce = mine && t >= length && beast ? 18 * Math.abs(Math.sin((t - length) * 14)) * Math.max(0, 1 - (t - length) * 1.5) : 0;
                GambleShow.sprite(b, crate, frame, x, 220 - hop - bounce, S, false, 0x1B1018, t >= length && !mine ? 90 : 0, 256);
            }
            if (arrow != null && t < length) hand(b, X[pick], 96 + Math.sin(t * 14) * 5);
        }

        /** A fat pointing arrow, drawn downwards. */
        private static void hand(PixelBuffer b, double x, double y) {
            int cx = PixelBuffer.snap(x), cy = PixelBuffer.snap(y);
            for (int pass = 0; pass < 2; pass++) {
                int o = pass == 0 ? 4 : 0, c = pass == 0 ? 0x1B1018 : 0xEEC04A;
                b.rect(cx - 8 - o, cy - 28 - o, 16 + o * 2, 28 + o, c, 256);
                for (int i = 0; i < 5; i++) b.rect(cx - 20 + i * 4 - o, cy + i * 4, 40 - i * 8 + o * 2, 4 + o, c, 256);
            }
            b.rect(cx - 8, cy - 28, 4, 28, 0xFFF0A0, 256);
            b.rect(cx + 4, cy - 28, 4, 28, 0xC88A2C, 256);
        }

        @Override
        double focusX() {
            return X[chosen];
        }

        @Override
        double focusY() {
            return 196;
        }
    }

    // ================================================================== cards

    /** Three cards are shuffled, one steps forward and takes its time to turn around. */
    private static final class Cards extends GambleAct {
        private static final double[] X = {150, 342, 534};
        private final Strip card = art("card", 36);
        private final int[] on = three();

        Cards(GambleShow show) {
            super(show);
            length = 2.35;
        }

        @Override
        void tick(double from, double to) {
            for (double t = 0.02; t < 1; t += 0.17) if (at(from, to, t)) Audio.play(Sfx.CARD);
            for (double t : new double[]{1.35, 1.7, 2.05}) if (at(from, to, t)) Audio.play(Sfx.GAMBLE_HEART);
            if (at(from, to, 1.48) || at(from, to, 2.2) || at(from, to, length + 0.3)) Audio.play(Sfx.CARD, 0.7, 1);
        }

        /** Half turns of the chosen card: it starts, thinks better of it, then goes through with it. */
        private double turn(double t) {
            return 0.4 * ramp(t, 1.45, 1.75) - 0.3 * ramp(t, 1.82, 2.0) + 0.4 * ramp(t, 2.12, length) + 0.5 * ramp(t, length, length + 0.12);
        }

        @Override
        void draw(PixelBuffer b, double t) {
            for (int i = 2; i >= 0; i--) {
                int slot = i == 0 ? 1 : i == 1 ? 0 : 2;
                double deal = ramp(t, 0.95, 1.25), x, y = 178, lean;
                double spin = t * 9 + i * Math.PI * 2 / 3;
                x = (MID + Math.sin(spin) * 118) * (1 - deal) + X[slot] * deal;
                y += Math.cos(spin) * 26 * (1 - deal);
                lean = Math.sin(spin) * 0.16 * (1 - deal) + (slot - 1) * 0.09 * deal;
                double half = i == 0 ? turn(t) : ramp(t, length + 0.3, length + 0.55);
                double up = i == 0 ? 34 * ramp(t, 1.25, 1.45) + (t > 1.45 && t < length ? Math.sin(t * 40) * 2 : 0) : 0;
                GambleShow.shadow(b, x, 296, 66, up);
                boolean face = half > 0.5;
                boolean good = show.roll.stakes().get(on[i]).good();
                double wide = Math.cos(half * Math.PI);
                GambleShow.turned(b, card, !face ? 0 : good ? 1 : 2, x, y - up, i == 0 ? 5 : S, lean, wide);
                if (face && Math.abs(wide) > 0.9) show.icon(b, on[i], x, y - up, i == 0 ? 5 : S);
            }
        }

        @Override
        double focusY() {
            return 144;
        }
    }

    // ================================================================== the alcove of goods

    /** The spiral turns, the parcel leans over the edge... and drops, or does not. */
    private static final class Vending extends GambleAct {
        private static final int LEFT = 106, TOP = 4;
        private static final double[] COLUMN = {21, 47, 73}, KICKS = {0.5, 1.1, 1.72};
        private final Strip alcove = art("alcove", 118), spiral = art("spiral", 26), parcel = art("parcel", 20), icons = art("icons", 16);
        private final boolean kick;
        private final double fall = 0.34;

        Vending(GambleShow show, boolean kick) {
            super(show);
            this.kick = kick;
            length = 2.45;
        }

        @Override
        void tick(double from, double to) {
            if (kick) {
                for (double t : KICKS) {
                    if (!at(from, to, t)) continue;
                    Audio.play(Sfx.GAMBLE_KNOCK, 0.5, 1);
                    Audio.play(Sfx.GAMBLE_CHEW, 0.6, 0.6);
                    show.shake(13);
                    show.fx.burst(LEFT + 10, 270, Theme.rgb(0xA0D4CC), 14, 200, 4, 0.4);
                }
            } else {
                if (at(from, to, 0.05)) Audio.play(Sfx.COIN);
                if (at(from, to, 0.3)) Audio.play(Sfx.GAMBLE_KNOCK, 1.3, 0.8);
                for (double t = 0.4; t < 1.4; t += 0.2) if (at(from, to, t)) Audio.play(Sfx.GAMBLE_WHIRR, 1 - t * 0.12, 1);
                for (double t = 1.55; t < 2; t += 0.2) if (at(from, to, t)) Audio.play(Sfx.GAMBLE_WHIRR, 0.7, 0.6);
            }
            for (double t : new double[]{1.5, 1.85}) if (at(from, to, t)) Audio.play(Sfx.GAMBLE_HEART);
            if (show.won() && at(from, to, length - 0.02)) Audio.play(Sfx.GAMBLE_KNOCK, 0.6, 1);
        }

        /** How far the parcel leans over the edge, 0 to 1. */
        private double lean(double t) {
            if (kick) {
                double v = 0;
                for (double k : KICKS) v += ramp(t, k, k + 0.1) * 0.36 - ramp(t, k + 0.1, k + 0.5) * 0.16;
                return v;
            }
            return 0.25 * ramp(t, 0.4, 1.3) + 0.45 * ramp(t, 1.3, 1.55) - 0.15 * ramp(t, 1.6, 1.8) + 0.3 * ramp(t, 1.85, 2.05);
        }

        @Override
        void draw(PixelBuffer b, double t) {
            double after = t - length, drop = t - (length - fall), push = 0;
            if (kick) for (double k : KICKS) if (t >= k && t < k + 0.2) push = 14 * Math.sin((t - k) / 0.2 * Math.PI) * Math.cos((t - k) * 60);
            int left = LEFT + PixelBuffer.snap(push);
            GambleShow.shadow(b, MID + push, 362, 250, 0);
            b.blit(alcove, 0, left, TOP, S, false, 0, 0, 256);
            boolean turning = !kick && t > 0.4 && t < 2.05;
            for (int row = 0; row < 2; row++) {
                for (int c = 0; c < 3; c++) {
                    boolean mine = row == 0 && c == 1;
                    double x = left + COLUMN[c] * S, y = TOP + (32 + row * 28) * S;
                    GambleShow.sprite(b, spiral, mine && turning ? (int) (t * 14) : c + row, x, y, S);
                    if (!mine) GambleShow.sprite(b, parcel, (c * 2 + row * 3) % 4 == 3 ? 2 : c % 2, x + push * 0.4, y - 34, S, false, 0x0E1420, 60, 256);
                }
            }
            double x = left + COLUMN[1] * S, y = TOP + 32 * S - 34, lean = lean(t);
            if (show.won() && drop > 0) {
                double k = Math.min(1, drop / fall), gone = TOP + 80 * S;
                y = y + 18 + (gone - y - 18) * k * k;
                if (k < 1) GambleShow.turned(b, parcel, 0, x, y, S, lean * 0.7 + k * 2.4, 1);
            } else if (after > 0 || drop > 0) { // stuck by one corner
                double swing = Math.sin(drop * 9) * 0.28 * Math.exp(-Math.max(0, drop) * 1.6);
                if (kick) GambleShow.turned(b, parcel, 0, x, y + 8 * lean, S, 0.3 + swing, 1);
                else GambleShow.turned(b, parcel, 0, x + 8, y + 18 + 14 * Math.min(1, drop / 0.1), S, 0.95 + swing, 1);
            } else {
                double jitter = turning && t < 1.4 ? Math.sin(t * 60) * 2 : Math.sin(t * 30) * 2 * lean;
                GambleShow.turned(b, parcel, 0, x + jitter, y + 18 * lean, S, lean * 0.7, 1);
            }
            b.blit(alcove, 1, left, TOP, S, false, 0, 0, 256);
            if (show.won() && after > 0) {
                int tone = show.looks.get(show.roll.landed()).color();
                b.rect(left + 18 * S, TOP + 75 * S, 58 * S, 8 * S, PixelBuffer.mix(tone, 0xFFFFFF, (int) (90 + 80 * Math.sin(after * 20))), 256);
            }
            face(b, left, after);
            if (!kick && t > 0.28 && t < 0.5) { // the button goes in
                int by = TOP + (show.roll.stakes().size() > 2 ? 38 : 27) * S;
                b.rect(left + 93 * S, by, 15 * S, 8 * S, 0xE0F47C, 200);
            }
            if (kick) {
                for (double k : KICKS) {
                    double d = t - k;
                    if (d > -0.16 && d < 0.2) GambleShow.turned(b, icons, 5, left - 34 - Math.abs(d) * 420, 280 + Math.abs(d) * 90, 7, -0.3 - d, 1);
                }
                if (after > 0 && !show.won()) GambleShow.turned(b, icons, 5, 58, 250 - Math.abs(Math.sin(after * 11)) * 26, 6, 0.4 * Math.sin(after * 20), 1);
            }
        }

        /** The little display has feelings. */
        private void face(PixelBuffer b, int left, double after) {
            if (after < 0) return;
            b.rect(left + 93 * S, TOP + 12 * S, 15 * S, 9 * S, 0x12302A, 256);
            for (int i = 0; i < 2; i++) {
                int x = left + (95 + i * 6) * S, y = TOP + 14 * S;
                for (int k = 0; k < 5; k++) {
                    int dy = show.won() ? Math.abs(k - 2) : (k + i) % 2 == 0 ? 1 : 2;
                    b.rect(x + k * S, y + dy * S, S, S, show.won() ? 0xB4EFC8 : 0xE88D80, 256);
                }
            }
        }

        @Override
        double focusX() {
            return LEFT + COLUMN[1] * S;
        }

        @Override
        double focusY() {
            return show.won() ? TOP + 78 * S : TOP + 30 * S;
        }
    }

    // ================================================================== the honest chest

    /** An arm goes in. The chest closes, very gently, and chews while it thinks about it. */
    private static final class Mimic extends GambleAct {
        private static final int CX = 312, TOP = 100;
        private final Strip chest = art("mimic", 72), arm = art("arm", 52);

        Mimic(GambleShow show) {
            super(show);
            length = 2.4;
        }

        @Override
        void tick(double from, double to) {
            if (at(from, to, 0.12)) Audio.play(Sfx.GAMBLE_SLIDE, 0.6, 1);
            if (at(from, to, 0.95)) Audio.play(Sfx.GAMBLE_KNOCK, 0.7, 0.6);
            for (double t = 1.15; t < 2; t += 0.28) {
                if (!at(from, to, t)) continue;
                Audio.play(Sfx.GAMBLE_CHEW, 0.9, 0.6);
                show.fx.burst(CX + 60, 222, Theme.rgb(0xB0D8FA), 3, 70, 3, 0.4);
            }
            for (double t : new double[]{0.6, 2.05, 2.25}) if (at(from, to, t)) Audio.play(Sfx.GAMBLE_HEART);
            if (show.won()) return;
            for (double t = length; t < length + 0.5; t += 0.16) {
                if (!at(from, to, t)) continue;
                Audio.play(Sfx.GAMBLE_CHEW, 1.1, 1);
                show.shake(12);
                show.fx.burst(CX + 100, 226, Theme.rgb(0xC03A3A), 12, 170, 4, 0.5);
            }
        }

        private int frame(double t) {
            if (t < 0.18) return 0;
            if (t < 0.3) return 1;
            if (t < 0.95) return 2;
            if (t < 1.1) return 1;
            if (t < 1.98) return (int) ((t - 1.1) / 0.14) % 2 == 0 ? 3 : 4;
            if (t < length) return 1; // it stops. It looks at you.
            if (show.won()) return 5;
            return t < length + 0.5 ? (int) ((t - length) / 0.08) % 2 == 0 ? 3 : 4 : (int) (t * 5) % 2 == 0 ? 6 : 7;
        }

        @Override
        void draw(PixelBuffer b, double t) {
            int f = frame(t);
            double after = t - length, wob = f == 2 ? Math.sin(t * 46) * 1.5 : 0;
            double hop = after > 0 && show.won() ? Math.abs(Math.sin(after * 9)) * 22 * Math.max(0, 1 - after * 1.3) : 0;
            GambleShow.shadow(b, CX, TOP + 61 * S, 128, hop);
            GambleShow.sprite(b, chest, f, CX + wob, TOP + 32 * S - hop, S);
            double reach = ramp(t, 0.25, 0.85), tug = f == 3 || f == 4 ? Math.sin(t * 50) * 3 : 0, out = after > 0 && show.won() ? ramp(after, 0, 0.2) : 0;
            double tip = GambleShow.W + 20 - (GambleShow.W + 20 - CX + 10) * reach + 190 * out + tug;
            boolean held = t > 0.95 && out == 0;
            reach(b, tip, TOP + (held ? 36 : 31) * S, held ? CX + 25 * S : 0);
            if (after > 0 && show.won()) show.icon(b, show.roll.landed(), tip - 10, TOP + 20 * S - 30 * out, 4);
        }

        /** The arm with its fingertips at {@code tip}; whatever is left of {@code from} is inside the chest. */
        private void reach(PixelBuffer b, double tip, double cy, double from) {
            int x0 = PixelBuffer.snap(tip), y0 = PixelBuffer.snap(cy - arm.fh * S / 2.0);
            for (int y = 0; y < arm.fh; y++) {
                for (int x = 0; x < GambleShow.W / S; x++) {
                    int c = arm.argb(0, Math.min(x, x < arm.fw - 3 ? x : 40 + x % 8), y), px = x0 + x * S;
                    if ((c >>> 24) > 0 && px >= from) b.rect(px, y0 + y * S, S, S, c & 0xFFFFFF, 256);
                }
            }
        }

        @Override
        double focusX() {
            return CX;
        }

        @Override
        double focusY() {
            return 210;
        }
    }
}
