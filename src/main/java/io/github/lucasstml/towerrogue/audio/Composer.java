package io.github.lucasstml.towerrogue.audio;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Plays a {@link Song} sample by sample: schedules bass, chords, arpeggio and drums from the score
 * and improvises a melody with a motif that returns, in eight sections of four bars.
 */
final class Composer {
    private static final int BARS = 4;
    /** Melody section per part of the form; -1 rests the melody. */
    private static final int[] FORM = {-1, 0, 0, 1, 0, -1, 1, 0};
    private static final String[] RHYTHMS = {"x...x.x.x...x...", "x..x..x.x.......", "x.x.x...x.x.x...", "x.......x.x.x.x.", "x...x...x.......", "..x.x.x.x..x..x."};

    private static final class Note {
        final Voice voice;
        final double freq, held, gain, left, right;
        double t, phase;

        Note(Voice voice, double freq, double held, double gain, double pan) {
            this.voice = voice;
            this.freq = freq;
            this.held = held;
            this.gain = gain * voice.level;
            this.left = Math.min(1, 1 - pan);
            this.right = Math.min(1, 1 + pan);
        }
    }

    private static final class Drum {
        final float[] data;
        final double gain, pan;
        int pos;

        Drum(float[] data, double gain, double pan) {
            this.data = data;
            this.gain = gain;
            this.pan = pan;
        }
    }

    private static final float[] KICK = Synth.finish(Synth.mix(Synth.tone(Synth.Wave.SINE, 150, 42, 0.2, 1.6), Synth.gain(Synth.hiss(2000, 0.01, 1), 0.3)), 0.55);
    private static final float[] SNARE = Synth.finish(Synth.mix(Synth.noise(5200, 1800, 0.15, 2), Synth.gain(Synth.tone(Synth.Wave.TRIANGLE, 220, 140, 0.09, 2), 0.7)), 0.34);
    private static final float[] HAT = Synth.finish(Synth.hiss(6000, 0.045, 2.5), 0.1);

    final Song song;
    private final Random random;
    private final List<Note> notes = new ArrayList<>();
    private final List<Drum> drums = new ArrayList<>();
    /** Melody sections: scale degree per sixteenth, or {@code REST}. */
    private final int[][] melodies = new int[2][];
    private static final int REST = Integer.MIN_VALUE;
    private final float[] delayL, delayR;
    private int delayPos;
    private long step = -1;
    private double untilStep;
    /** 0 = calm (between waves), 1 = full band. Glides towards {@link #targetIntensity}. */
    private double intensity = 1;
    volatile double targetIntensity = 1;

    Composer(Song song, long seed) {
        this.song = song;
        this.random = new Random(seed);
        int d = (int) (stepSeconds() * 6 * Synth.RATE);
        delayL = new float[d];
        delayR = new float[d];
        melodies[0] = improvise(song.chords[0]);
        melodies[1] = improvise(song.chords[1]);
        intensity = song.battle() ? 0 : 1;
    }

    private double stepSeconds() {
        return 60 / song.bpm / 4;
    }

    /** Four bars: bars 1 and 3 share a rhythm, strong beats land on chord tones, the rest moves by step. */
    private int[] improvise(int[] chords) {
        int n = song.steps();
        int[] out = new int[n * BARS];
        String a = RHYTHMS[random.nextInt(RHYTHMS.length)], b = RHYTHMS[random.nextInt(RHYTHMS.length)];
        int at = 14 + random.nextInt(4), lean = random.nextBoolean() ? 1 : -1;
        for (int i = 0; i < out.length; i++) {
            int bar = i / n, s = i % n;
            String r = bar % 2 == 0 ? a : b;
            boolean strong = s % 8 == 0;
            if (r.charAt(s) != 'x' || (!strong && random.nextDouble() > song.density + 0.3)) {
                out[i] = REST;
                continue;
            }
            if (strong) {
                int best = at, dist = 99;
                for (int k = -14; k <= 28; k++) {
                    int rel = Math.floorMod(k - chords[bar], 7);
                    if (rel != 0 && rel != 2 && rel != 4) continue;
                    int d = Math.abs(k - at - lean) * 2 + (rel == 0 ? 0 : 1);
                    if (d < dist) {
                        dist = d;
                        best = k;
                    }
                }
                at = best;
            } else {
                at += random.nextDouble() < 0.75 ? lean : -lean * 2;
            }
            if (at > 19) lean = -1;
            if (at < 11) lean = 1;
            if (random.nextDouble() < 0.18) lean = -lean;
            out[i] = at;
        }
        // Close the phrase on the last chord's root.
        int last = (BARS - 1) * n + n / 2;
        for (int i = last; i < out.length; i++) out[i] = REST;
        out[last] = chords[BARS - 1] + 7 * (int) Math.round((at - chords[BARS - 1]) / 7.0);
        return out;
    }

    private void play(Voice v, int degree, int octave, double steps, double gain, double pan) {
        notes.add(new Note(v, Synth.hz(song.note(degree) + 12 * octave), steps * stepSeconds() * 0.95, gain, pan));
    }

    private void nextStep() {
        step++;
        int n = song.steps(), bar = (int) (step / n), s = (int) (step % n), section = bar / BARS;
        int part = section % FORM.length, which = FORM[part];
        if (s == 0 && bar % BARS == 0 && part == 0 && section > 0) melodies[1] = improvise(song.chords[1]);
        int[] chords = song.chords[Math.max(0, which)];
        int chord = chords[bar % BARS];
        boolean full = intensity > 0.5, breakdown = part == 5;

        // harmony
        if (song.pad == Voice.STAB) {
            if (full && (s == 0 || s == 6 || s == 12)) for (int k = 0; k < 5; k += 2) play(Voice.STAB, chord + k, 1, 2, 1, k * 0.2 - 0.4);
            else if (!full && s == 0) for (int k = 0; k < 5; k += 2) play(Voice.PAD, chord + k, 1, n, 1, k * 0.2 - 0.4);
        } else if (s == 0) {
            for (int k = 0; k < 5; k += 2) play(song.pad, chord + k, 1, n, 1, k * 0.2 - 0.4);
        }

        // bass
        boolean busy = song.battle() && full;
        if (s == 0) play(song.bass, chord, 0, busy ? 3 : n * 0.8, 1, 0);
        else if (busy && song.bass == Voice.GRIT && s % 2 == 0) play(song.bass, chord, s % 8 == 6 ? 1 : 0, 1.4, 0.8, 0);
        else if (busy && (s == n / 2 || s == n - 2)) play(song.bass, chord + (s == n / 2 ? 4 : 0), 0, 2, 0.85, 0);

        // arpeggio
        int tone = arpTone(s);
        if (tone != REST && (full || s % 4 == 0)) play(song.bass == Voice.GRIT ? Voice.PLUCK : Voice.BOX, chord + tone, 2, 2, 0.34, s % 4 < 2 ? -0.5 : 0.5);

        // melody
        if (which >= 0 && full) {
            int deg = melodies[which][(int) (step % ((long) n * BARS))];
            if (deg != REST) {
                int len = 1;
                int[] m = melodies[which];
                int i = (int) (step % m.length);
                while (len < 6 && i + len < m.length && m[i + len] == REST) len++;
                play(song.lead, deg, song.lead == Voice.BOX || song.lead == Voice.BELL ? 1 : 0, len, 0.8, 0.12);
            }
        }

        // drums
        if (full && !breakdown) {
            hit(song.kick, s, KICK, 1, 0);
            hit(song.snare, s, SNARE, 1, 0.1);
            if (bar % 8 == 7 && s >= n - 4 && song.battle()) drums.add(new Drum(SNARE, 0.5 + 0.1 * (s - n + 4), 0.1));
        } else if (song.battle() && s == 0) {
            drums.add(new Drum(KICK, 0.5, 0));
        }
        if (full || !song.battle()) hit(song.hat, s, HAT, 1, -0.3);
    }

    private int arpTone(int s) {
        int[] up = {0, 2, 4, 7};
        return switch (song.arp) {
            case NONE -> REST;
            case SLOW -> s % 4 == 0 ? up[s / 4 % 4] : REST;
            case UP -> s % 2 == 0 ? up[s / 2 % 4] : REST;
            case UPDOWN -> s % 2 == 0 ? new int[]{0, 2, 4, 7, 9, 7, 4, 2}[s / 2 % 8] : REST;
            case SYNCOPE -> s % 3 == 0 ? up[s / 3 % 4] : REST;
            case DRIVE -> up[new int[]{0, 2, 1, 3}[s % 4]];
            case OOMPAH -> s % 4 == 0 && s > 0 ? up[s / 4] : REST;
        };
    }

    private void hit(String pattern, int s, float[] sound, double gain, double pan) {
        char c = pattern.charAt(s);
        if (c != '.') drums.add(new Drum(sound, c == 'x' ? gain : gain * 0.55, pan));
    }

    /** Adds {@code frames} stereo frames to {@code out} (interleaved), scaled from {@code g0} to {@code g1}. */
    void render(float[] out, int frames, double g0, double g1) {
        double dt = 1.0 / Synth.RATE;
        for (int i = 0; i < frames; i++) {
            if (untilStep <= 0) {
                untilStep += stepSeconds();
                intensity += Math.max(-0.12, Math.min(0.34, targetIntensity - intensity));
                nextStep();
            }
            untilStep -= dt;
            double l = 0, r = 0;
            for (int k = 0; k < notes.size(); k++) {
                Note v = notes.get(k);
                double x = v.voice.sample(v.phase, v.t) * v.voice.envelope(v.t, v.held) * v.gain;
                v.phase += v.freq * dt;
                v.t += dt;
                l += x * v.left;
                r += x * v.right;
            }
            for (int k = 0; k < drums.size(); k++) {
                Drum d = drums.get(k);
                if (d.pos >= d.data.length) continue;
                double x = d.data[d.pos++] * d.gain;
                l += x * (1 - Math.max(0, d.pan));
                r += x * (1 + Math.min(0, d.pan));
            }
            // ping-pong echo, two delays apart
            float el = delayL[delayPos], er = delayR[delayPos];
            delayL[delayPos] = (float) (l * 0.22 + er * 0.35);
            delayR[delayPos] = (float) (r * 0.22 + el * 0.35);
            delayPos = (delayPos + 1) % delayL.length;
            double g = (g0 + (g1 - g0) * i / frames) * song.gain;
            out[i * 2] += (float) ((l + el) * g);
            out[i * 2 + 1] += (float) ((r + er) * g);
        }
        for (Iterator<Note> it = notes.iterator(); it.hasNext(); ) {
            Note v = it.next();
            if (v.t > v.held + v.voice.release || (v.voice.sustain == 0 && v.t > v.voice.decay * 2.2)) it.remove();
        }
        drums.removeIf(d -> d.pos >= d.data.length);
    }
}
