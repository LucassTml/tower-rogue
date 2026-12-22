package io.github.lucasstml.towerrogue.audio;

import java.util.Random;

/**
 * The intro trailer's own track (see {@code ui/screens/IntroScreen}), written out note by note (not improvised by {@link Composer}): 170 bpm, A minor,
 * Am-F-C-G. Built on the game's synth building blocks plus a few richer voices (detuned saws through a moving
 * low-pass, a real drum kit, swing, small timing and velocity drift, sidechain pumping, a little reverb).
 *
 * <p>Form, in bars (the video cuts on the same grid): 0-1 intro hits, 2-3 groove builds, 4-11 hook,
 * 12-13 break, 14-15 build, 16-23 drop (hook up an octave), 24-27 second riff, 28-29 build,
 * 30 two hits then silence, 31 the title slam and a ringing chord.
 */
public final class TrailerSong {
    public static final double BPM = 170, STEP = 60 / BPM / 4, BAR = STEP * 16;
    public static final int TITLE_BAR = 31;
    static final int RATE = Synth.RATE;

    enum Osc { SAW, PULSE, SQUARE, TRI }

    final double seconds = BAR * (TITLE_BAR + 3.2);
    final int n = (int) (seconds * RATE);
    final float[] dryL = new float[n], dryR = new float[n], duckL = new float[n], duckR = new float[n], send = new float[n];
    final double[] duck = new double[n];
    final Random rnd = new Random(1701);
    float[] kickSound;

    static final int[] ROOTS = {45, 41, 48, 43}; // A2 F2 C3 G2
    static final int[][] CHORDS = {{57, 60, 64}, {53, 57, 60}, {55, 60, 64}, {55, 59, 62}};

    // hook: {step in the 4-bar phrase, length in steps, midi}
    static final int[][] HOOK = {
            {0, 2, 69}, {2, 2, 72}, {4, 4, 76}, {8, 2, 81}, {10, 2, 79}, {12, 2, 76}, {14, 2, 74},
            {16, 4, 72}, {20, 2, 69}, {22, 2, 72}, {24, 4, 77}, {28, 2, 76}, {30, 2, 72},
            {32, 2, 76}, {34, 2, 79}, {36, 4, 84}, {40, 2, 83}, {42, 2, 79}, {44, 2, 76}, {46, 2, 79},
            {48, 6, 83}, {54, 2, 81}, {56, 4, 79}, {60, 4, 74}};
    static final int[][] HOOK_END = { // last bar of the second phrase, leading back home
            {48, 3, 83}, {51, 3, 86}, {54, 2, 83}, {56, 2, 81}, {58, 2, 79}, {60, 4, 81}};
    static final int[][] RIFF = {
            {0, 76}, {2, 76}, {4, 81}, {6, 76}, {8, 84}, {10, 76}, {12, 81}, {14, 76},
            {16, 77}, {18, 77}, {20, 81}, {22, 77}, {24, 84}, {26, 77}, {28, 81}, {30, 77},
            {32, 79}, {34, 79}, {36, 84}, {38, 79}, {40, 88}, {42, 79}, {44, 84}, {46, 79},
            {48, 86}, {52, 83}, {56, 79}, {60, 83}, {62, 86}};

    public static float[] render() {
        return new TrailerSong().make();
    }

    // ------------------------------------------------------------------ score

    float[] make() {
        float[] kick = kickSound = kick(), snare = snare(), clap = clap(), hat = Synth.hiss(7500, 0.035, 2.6), open = Synth.hiss(6500, 0.24, 1.4);
        float[] crash = Synth.hiss(4200, 1.8, 1.3), impact = impact();
        for (int bar = 0; bar <= TITLE_BAR; bar++) {
            int c = bar % 4;
            String sec = bar < 2 ? "intro" : bar < 4 ? "rise" : bar < 12 ? "hook" : bar < 14 ? "break" : bar < 16 ? "build"
                    : bar < 24 ? "drop" : bar < 28 ? "riff" : bar < 30 ? "build2" : bar == 30 ? "stop" : "title";
            double b0 = bar * BAR;
            switch (sec) {
                case "intro" -> {
                    hit(impact, b0, 0.9);
                    stab(b0, c, 0.55, 6);
                    for (int s = 0; s < 16; s += 2) bass(bar, s, 2, ROOTS[c], 0.55, 700);
                    for (int s = 0; s < 16; s += 2) drum(hat, bar, s, s % 4 == 2 ? 0.5 : 0.3, 0.35);
                    drum(kick, bar, 0, 1, 0);
                    drum(kick, bar, 10, 0.8, 0);
                }
                case "rise" -> {
                    for (int s = 0; s < 16; s += 4) drum(kick, bar, s, 1, 0);
                    drum(snare, bar, 4, 0.8, 0);
                    drum(snare, bar, 12, 0.8, 0);
                    octaveBass(bar, c, 0.6, 900 + (bar - 2) * 500);
                    arp(bar, c, 0.32);
                    hats(bar, hat, open, false);
                    if (bar == 3) for (int s = 12; s < 16; s++) drum(snare, bar, s, 0.35 + (s - 12) * 0.15, 0);
                }
                case "hook", "riff" -> {
                    groove(bar, kick, snare, false);
                    hats(bar, hat, open, true);
                    octaveBass(bar, c, 0.7, 1600);
                    pad(bar, c, 0.18);
                    if (sec.equals("hook")) hook(4, bar - 4, 0, 0.5, false);
                    else riff(bar - 24, 0.42);
                    if (sec.equals("riff")) stabs(bar, c, 0.3);
                    if (bar == 4 || bar == 24) hit(crash, b0, 0.5);
                }
                case "break" -> { // half time, the dice motif on bells
                    drum(kick, bar, 0, 1, 0);
                    drum(snare, bar, 8, 0.7, 0);
                    for (int s = 0; s < 16; s += 2) drum(hat, bar, s, 0.25, 0.3);
                    pad(bar, c, 0.26);
                    arp(bar, c, 0.3);
                    int[] dice = {81, 84, 88, 84, 81, 79, 76, 79};
                    for (int i = 0; i < 8; i++) place(Synth.bell(Synth.hz(dice[(i + bar) % 8]), 3.5, 1.1, 0.5), t(bar, i * 2), 0.16, i % 2 == 0 ? -0.4 : 0.4, false, 0.4);
                    for (int s = 0; s < 16; s += 4) bass(bar, s, 3, ROOTS[c], 0.5, 600);
                }
                case "build", "build2" -> {
                    int k = sec.equals("build") ? bar - 14 : bar - 28;
                    for (int s = 0; s < 16; s += k == 0 ? 4 : 2) drum(kick, bar, s, 0.9, 0);
                    int every = k == 0 ? 2 : 1;
                    for (int s = 0; s < 16; s += every) drum(snare, bar, s, 0.25 + 0.6 * (k * 16 + s) / 32.0, 0);
                    if (k == 1) for (int s = 8; s < 16; s++) drum(snare, bar, s + 0.5, 0.3 + 0.5 * s / 16.0, 0);
                    for (int s = 0; s < 16; s += 2) bass(bar, s, 2, ROOTS[c] + (k == 1 && s >= 8 ? 2 : 0), 0.55, 500 + (k * 16 + s) * 90);
                    arp(bar, c, 0.22 + k * 0.1);
                    if (k == 0) place(riser(2 * BAR), b0, 0.5, 0, false, 0.2);
                    if (sec.equals("build") && k == 0) hook(14, 0, -12, 0.25, false); // a quiet hint of the hook, an octave down
                }
                case "drop" -> {
                    if (bar == 16 || bar == 20) {
                        hit(crash, b0, 0.7);
                        hit(impact, b0, bar == 16 ? 1 : 0.7);
                    }
                    groove(bar, kick, snare, true);
                    for (int s = 4; s < 16; s += 8) place(clap, t(bar, s), 0.55, 0.1, false, 0.3);
                    hats(bar, hat, open, true);
                    octaveBass(bar, c, 0.8, 2400);
                    stabs(bar, c, 0.42);
                    pad(bar, c, 0.14);
                    hook(16, bar - 16, 0, 0.62, false);
                    hook(16, bar - 16, 0, 0.26, true); // harmony a third below, softer
                }
                case "stop" -> { // two hits on beats 1 and 2, then nothing
                    for (int beat = 0; beat < 2; beat++) {
                        hit(impact, b0 + beat * 4 * STEP, 0.8);
                        stab(b0 + beat * 4 * STEP, beat == 0 ? 0 : 3, 0.7, 3);
                        drum(kick, bar, beat * 4, 1, 0);
                        drum(snare, bar, beat * 4, 0.9, 0);
                    }
                }
                case "title" -> {
                    hit(impact, b0, 1.2);
                    hit(crash, b0, 0.9);
                    drum(kick, bar, 0, 1.2, 0);
                    for (int note : new int[]{45, 57, 64, 69, 72, 76})
                        place(voice(Osc.SAW, note, BAR * 2.2, 5, 0.012, 0.004, 1.2, 0.7, 1.6, 3200, 900, 2.5, 0, 0), b0, 0.13, (note % 5 - 2) * 0.2, false, 0.6);
                    place(voice(Osc.PULSE, 81, BAR * 1.6, 2, 0.008, 0.005, 0.4, 0.8, 1.5, 4800, 2400, 1.5, 0.3, 0), b0, 0.22, 0, false, 0.7);
                    place(voice(Osc.SAW, 33, BAR * 2, 2, 0.006, 0.01, 0.8, 0.8, 1.2, 600, 200, 2, 0, 0), b0, 0.5, 0, false, 0);
                }
                default -> { }
            }
        }
        return mixdown();
    }

    /** Breakbeat with a pushed kick; the drop adds four on the floor under it. */
    void groove(int bar, float[] kick, float[] snare, boolean drop) {
        int[] kicks = drop ? new int[]{0, 4, 8, 11, 12} : new int[]{0, 6, 10, 13};
        if (bar % 4 == 3) kicks = drop ? new int[]{0, 4, 8, 10, 12, 14} : new int[]{0, 6, 10};
        for (int s : kicks) drum(kick, bar, s, s % 4 == 0 ? 1 : 0.8, 0);
        drum(snare, bar, 4, 0.9, 0);
        drum(snare, bar, 12, 0.95, 0);
        drum(snare, bar, 7, 0.18, 0); // ghost notes
        drum(snare, bar, 15, 0.22, 0);
        if (bar % 4 == 3) for (int s = 13; s < 16; s++) drum(snare, bar, s, 0.4 + (s - 13) * 0.2, 0);
    }

    void hats(int bar, float[] hat, float[] open, boolean busy) {
        for (int s = 0; s < 16; s++) {
            if (!busy && s % 2 == 1) continue;
            if (busy && s % 4 == 2) {
                drum(open, bar, s, 0.32, 0.25);
                continue;
            }
            double v = s % 4 == 0 ? 0.42 : s % 2 == 0 ? 0.3 : 0.18;
            drum(hat, bar, s, v, s % 2 == 0 ? 0.3 : -0.3);
        }
    }

    void octaveBass(int bar, int c, double v, double cut) {
        for (int s = 0; s < 16; s += 2) bass(bar, s, 2, ROOTS[c] + (s % 4 == 2 ? 12 : 0), v * (s % 4 == 0 ? 1 : 0.8), cut);
    }

    void bass(int bar, double s, double len, int midi, double v, double cut) {
        place(voice(Osc.SAW, midi, len * STEP * 0.9, 2, 0.008, 0.003, 0.18, 0.5, 0.05, cut * 2.2, cut, 0.12, 0, 0), t(bar, s), v * 0.38, 0, true, 0);
        place(Synth.tone(Synth.Wave.SINE, Synth.hz(midi - 12), Synth.hz(midi - 12), len * STEP, 1.2), t(bar, s), v * 0.27, 0, true, 0);
    }

    void arp(int bar, int c, double v) {
        int[] ch = CHORDS[c], order = {0, 1, 2, 3, 2, 1, 0, 1};
        for (int s = 0; s < 16; s++) {
            int i = order[s % 8], note = (i == 3 ? ch[0] + 12 : ch[i]) + 12;
            place(voice(Osc.SQUARE, note, STEP * 0.6, 1, 0, 0.002, 0.09, 0, 0.04, 5200, 1400, 0.1, 0, 0), t(bar, s), v * 0.22, s % 2 == 0 ? -0.35 : 0.35, true, 0.2);
        }
    }

    void pad(int bar, int c, double v) {
        for (int note : CHORDS[c])
            place(voice(Osc.SAW, note, BAR * 0.98, 5, 0.018, 0.12, 0.6, 0.8, 0.25, 1500, 2000, 0.8, 0, 0), t(bar, 0), v * 0.16, (note % 3 - 1) * 0.4, true, 0.5);
    }

    void stabs(int bar, int c, double v) {
        for (int s = 2; s < 16; s += 4) stab(t(bar, s), c, v, 1.3);
    }

    void stab(double at, int c, double v, double steps) {
        for (int note : CHORDS[c]) {
            place(voice(Osc.SAW, note + 12, STEP * steps, 5, 0.014, 0.003, 0.14, 0.3, 0.06, 6000, 1500, 0.15, 0, 0), at, v * 0.13, (note % 3 - 1) * 0.5, true, 0.35);
        }
    }

    /** The hook; {@code transpose} 12 = an octave up; {@code harmony} plays a diatonic third below instead. */
    void hook(int sectionBar, int barInSection, int transpose, double v, boolean harmony) {
        int phraseBar = barInSection % 4, phrase = barInSection / 4;
        int[][] notes = phrase % 2 == 1 && phraseBar == 3 ? HOOK_END : HOOK;
        for (int[] nt : notes) {
            if (nt[0] / 16 != phraseBar) continue;
            int midi = nt[2] + transpose;
            if (harmony) midi = diatonicDown(midi, 2);
            double len = nt[1] * STEP * 0.92;
            double start = (sectionBar + barInSection) * BAR + (nt[0] % 16) * STEP + jitter(0.004);
            place(voice(Osc.PULSE, midi, len, 2, 0.007, 0.005, 0.25, 0.75, 0.08, 5200, 3000, 0.3, len > STEP * 3 ? 0.22 : 0.08, 0), start, v * 0.36, harmony ? -0.3 : 0.12, false, 0.45);
            if (!harmony) echo(midi, len, start, v * 0.3);
        }
    }

    static final int[] MINOR = {9, 11, 0, 2, 4, 5, 7}; // A natural minor, pitch classes

    static int diatonicDown(int midi, int steps) {
        int m = midi;
        for (int k = 0; k < steps; k++) {
            m--;
            while (!inScale(m)) m--;
        }
        return m;
    }

    static boolean inScale(int midi) {
        int pc = Math.floorMod(midi, 12);
        for (int x : MINOR) if (x == pc) return true;
        return false;
    }

    void echo(int midi, double len, double at, double v) {
        float[] e = voice(Osc.PULSE, midi, len, 1, 0, 0.005, 0.25, 0.6, 0.08, 2600, 1800, 0.3, 0.05, 0);
        place(e, at + STEP * 3, v * 0.32, -0.6, false, 0.2);
        place(e, at + STEP * 6, v * 0.16, 0.6, false, 0.2);
    }

    void riff(int barInSection, double v) {
        for (int[] nt : RIFF) {
            if (nt[0] / 16 != barInSection % 4) continue;
            double at = (24 + barInSection) * BAR + (nt[0] % 16) * STEP;
            place(voice(Osc.SAW, nt[1], STEP * 1.7, 3, 0.01, 0.003, 0.18, 0.4, 0.05, 6000, 2200, 0.15, 0, 0), at + jitter(0.003), v * 0.24, 0.15, false, 0.35);
            echo(nt[1], STEP * 1.5, at, v * 0.5);
        }
    }

    // ------------------------------------------------------------------ drums and effects

    float[] kick() {
        return Synth.finish(Synth.mix(Synth.tone(Synth.Wave.SINE, 165, 44, 0.34, 1.3), Synth.gain(Synth.hiss(3500, 0.007, 1), 0.5),
                Synth.gain(Synth.tone(Synth.Wave.TRIANGLE, 95, 50, 0.12, 2), 0.35)), 0.9);
    }

    float[] snare() {
        return Synth.finish(Synth.mix(Synth.gain(Synth.noise(7000, 2600, 0.24, 2.3), 0.9), Synth.gain(Synth.tone(Synth.Wave.TRIANGLE, 210, 165, 0.1, 2), 0.7),
                Synth.gain(Synth.hiss(4500, 0.14, 3), 0.5)), 0.6);
    }

    float[] clap() {
        float[] burst = Synth.noise(2600, 1500, 0.018, 1);
        return Synth.finish(Synth.at(Synth.at(Synth.at(burst, 0.011, burst.clone()), 0.022, burst.clone()), 0.03, Synth.noise(2400, 1200, 0.16, 2.4)), 0.5);
    }

    float[] impact() {
        return Synth.finish(Synth.mix(Synth.tone(Synth.Wave.SINE, 120, 30, 1.6, 1.6), Synth.gain(Synth.noise(2600, 70, 1.3, 2.2), 0.8),
                Synth.gain(Synth.tone(Synth.Wave.SAW, 55, 40, 0.9, 1.5), 0.25)), 0.9);
    }

    float[] riser(double len) {
        int m = (int) (len * RATE);
        float[] out = new float[m];
        double low = 0, ph = 0;
        for (int i = 0; i < m; i++) {
            double k = i / (double) m, c = 300 * Math.pow(9000 / 300.0, k), a = 1 - Math.exp(-2 * Math.PI * c / RATE);
            low += a * (rnd.nextDouble() * 2 - 1 - low);
            ph += Synth.hz(45 + k * 36) / RATE;
            out[i] = (float) ((low * 1.4 + 0.25 * Synth.wave(Synth.Wave.SAW, ph)) * k * k);
        }
        return out;
    }

    void drum(float[] s, int bar, double step, double v, double pan) {
        double human = s.length < RATE * 0.1 || pan != 0 ? jitter(0.004) : 0;
        place(s, t(bar, step) + human, v * (0.92 + rnd.nextDouble() * 0.16), pan, false, s.length > RATE * 0.2 ? 0.05 : 0.18);
        if (s == kickSound && v >= 0.75) markKick(t(bar, step), v);
    }

    void hit(float[] s, double at, double v) {
        place(s, at, v * 0.6, 0, false, 0.3);
    }

    void markKick(double at, double v) {
        int s = (int) (at * RATE);
        for (int i = s; i < Math.min(n, s + RATE / 4); i++) duck[i] = Math.max(duck[i], 0.55 * Math.min(1, v) * Math.exp(-(i - s) / (0.085 * RATE)));
    }

    /** Time of a sixteenth inside a bar, with a light swing on the off sixteenths. */
    double t(int bar, double step) {
        double swing = ((int) Math.floor(step)) % 2 == 1 ? 0.1 * STEP : 0;
        return bar * BAR + step * STEP + swing;
    }

    double jitter(double s) {
        return rnd.nextGaussian() * s;
    }

    // ------------------------------------------------------------------ voices and mixing

    /**
     * A subtractive voice: {@code voices} detuned oscillators, ADSR amp envelope, two-pole low-pass whose cutoff
     * glides from {@code cut0} to {@code cut1} over {@code fdecay} seconds, optional delayed vibrato (semitones).
     */
    static float[] voice(Osc osc, double midi, double held, int voices, double detuneSemis, double att, double dec, double sus, double rel,
                         double cut0, double cut1, double fdecay, double vib, double unused) {
        int m = (int) ((held + rel) * RATE);
        float[] out = new float[m];
        double[] ph = new double[voices];
        Random r = new Random((long) (midi * 1000 + held * 77));
        for (int v = 0; v < voices; v++) ph[v] = r.nextDouble();
        double l1 = 0, l2 = 0, f0 = Synth.hz(midi);
        for (int i = 0; i < m; i++) {
            double t = i / (double) RATE;
            double vibrato = vib > 0 && t > 0.12 ? vib * Math.sin(2 * Math.PI * 5.6 * t) * Math.min(1, (t - 0.12) * 4) : 0;
            double x = 0;
            for (int v = 0; v < voices; v++) {
                double det = voices == 1 ? 0 : (v / (voices - 1.0) - 0.5) * 2 * detuneSemis;
                ph[v] += f0 * Math.pow(2, (det + vibrato) / 12) / RATE;
                double p = ph[v] - Math.floor(ph[v]);
                x += switch (osc) {
                    case SAW -> 2 * p - 1;
                    case PULSE -> p < 0.25 ? 1 : -0.33;
                    case SQUARE -> p < 0.5 ? 0.8 : -0.8;
                    case TRI -> 4 * Math.abs(p - 0.5) - 1;
                };
            }
            x /= Math.sqrt(voices);
            double cut = cut1 + (cut0 - cut1) * Math.exp(-t / Math.max(0.01, fdecay));
            double a = 1 - Math.exp(-2 * Math.PI * Math.min(16000, cut) / RATE);
            l1 += a * (x - l1);
            l2 += a * (l1 - l2);
            double env = t < att ? t / att : sus + (1 - sus) * Math.exp(-(t - att) / Math.max(0.001, dec) * 3);
            if (t > held) env *= Math.max(0, 1 - (t - held) / rel);
            out[i] = (float) (l2 * env);
        }
        return out;
    }

    void place(float[] s, double at, double gain, double pan, boolean ducked, double reverb) {
        int start = (int) Math.round(at * RATE);
        double gl = gain * Math.min(1, 1 - pan), gr = gain * Math.min(1, 1 + pan);
        float[] l = ducked ? duckL : dryL, r = ducked ? duckR : dryR;
        for (int i = 0; i < s.length; i++) {
            int k = start + i;
            if (k < 0) continue;
            if (k >= n) break;
            l[k] += (float) (s[i] * gl);
            r[k] += (float) (s[i] * gr);
            send[k] += (float) (s[i] * gain * reverb);
        }
    }

    float[] mixdown() {
        // the stop: silence the last two beats of bar 30 completely (tails included)
        int s0 = (int) ((30 * BAR + 8 * STEP) * RATE), s1 = (int) (TITLE_BAR * BAR * RATE);
        float[] wetL = reverb(send, 0), wetR = reverb(send, 23);
        float[] out = new float[n * 2];
        double peak = 1e-6;
        for (int i = 0; i < n; i++) {
            double g = 1 - duck[i];
            double l = dryL[i] + duckL[i] * g + wetL[i] * 0.28, r = dryR[i] + duckR[i] * g + wetR[i] * 0.28;
            if (i >= s0 && i < s1) {
                double fade = Math.max(0, 1 - (i - s0) / (0.06 * RATE));
                l *= fade;
                r *= fade;
            }
            out[i * 2] = (float) l;
            out[i * 2 + 1] = (float) r;
            peak = Math.max(peak, Math.max(Math.abs(l), Math.abs(r)));
        }
        double gain = 0.95 / peak;
        for (int i = 0; i < out.length; i++) out[i] = (float) Math.tanh(out[i] * gain * 1.25) * 0.9f;
        return out;
    }

    /** Small Schroeder reverb: four combs and two all-passes; {@code spread} offsets the right channel. */
    static float[] reverb(float[] in, int spread) {
        int[] combs = {1557, 1617, 1491, 1422};
        int[] alls = {225, 556};
        float[] out = new float[in.length];
        for (int c : combs) {
            int d = c + spread;
            float[] buf = new float[d];
            int p = 0;
            double low = 0;
            for (int i = 0; i < in.length; i++) {
                float y = buf[p];
                low = y * 0.6 + low * 0.4;
                buf[p] = (float) (in[i] + low * 0.8);
                p = (p + 1) % d;
                out[i] += y * 0.25f;
            }
        }
        for (int a : alls) {
            int d = a + spread;
            float[] buf = new float[d];
            int p = 0;
            for (int i = 0; i < out.length; i++) {
                float b = buf[p], x = out[i];
                buf[p] = x + b * 0.5f;
                out[i] = b - x * 0.5f;
                p = (p + 1) % d;
            }
        }
        return out;
    }
}
