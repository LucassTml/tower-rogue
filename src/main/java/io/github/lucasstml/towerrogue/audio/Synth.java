package io.github.lucasstml.towerrogue.audio;

import java.util.Random;

/** Building blocks for sound effects: every sound in the game is computed, there are no audio files. */
final class Synth {
    static final int RATE = 44100;

    enum Wave { SINE, SQUARE, PULSE, TRIANGLE, SAW }

    private Synth() {
    }

    static double wave(Wave w, double phase) {
        double p = phase - Math.floor(phase);
        return switch (w) {
            case SINE -> Math.sin(p * Math.PI * 2);
            case SQUARE -> p < 0.5 ? 0.7 : -0.7;
            case PULSE -> p < 0.25 ? 0.9 : -0.3;
            case TRIANGLE -> 4 * Math.abs(p - 0.5) - 1;
            case SAW -> (2 * p - 1) * 0.7;
        };
    }

    /** Tone gliding from {@code f0} to {@code f1} Hz with a short attack and an exponential-feeling decay. */
    static float[] tone(Wave w, double f0, double f1, double seconds, double curve) {
        float[] out = new float[(int) (seconds * RATE)];
        double phase = 0;
        for (int i = 0; i < out.length; i++) {
            double k = i / (double) out.length, f = f0 * Math.pow(f1 / f0, k);
            phase += f / RATE;
            out[i] = (float) (wave(w, phase) * envelope(i, k, curve));
        }
        return out;
    }

    /** Noise through a one-pole low-pass sweeping from {@code c0} to {@code c1} Hz. */
    static float[] noise(double c0, double c1, double seconds, double curve) {
        float[] out = new float[(int) (seconds * RATE)];
        Random r = new Random(7);
        double low = 0;
        for (int i = 0; i < out.length; i++) {
            double k = i / (double) out.length, c = c0 * Math.pow(c1 / c0, k);
            double a = 1 - Math.exp(-2 * Math.PI * c / RATE);
            low += a * (r.nextDouble() * 2 - 1 - low);
            out[i] = (float) (low * Math.min(3, 1 / Math.sqrt(a)) * 0.6 * envelope(i, k, curve));
        }
        return out;
    }

    /** Noise with the low end removed: ticks, hats, glass. */
    static float[] hiss(double cut, double seconds, double curve) {
        float[] n = noise(16000, 16000, seconds, curve);
        double a = 1 - Math.exp(-2 * Math.PI * cut / RATE), low = 0;
        for (int i = 0; i < n.length; i++) {
            low += a * (n[i] - low);
            n[i] -= (float) low;
        }
        return n;
    }

    /** Struck bell (two-operator FM). */
    static float[] bell(double f, double ratio, double depth, double seconds) {
        float[] out = new float[(int) (seconds * RATE)];
        for (int i = 0; i < out.length; i++) {
            double t = i / (double) RATE, k = i / (double) out.length, p = 2 * Math.PI * f * t;
            out[i] = (float) (Math.sin(p + depth * Math.exp(-6 * k) * Math.sin(p * ratio)) * envelope(i, k, 3));
        }
        return out;
    }

    private static double envelope(int i, double k, double curve) {
        return Math.min(1, i / 60.0) * Math.pow(1 - k, curve);
    }

    static float[] gain(float[] a, double g) {
        for (int i = 0; i < a.length; i++) a[i] *= (float) g;
        return a;
    }

    static float[] mix(float[]... parts) {
        int n = 0;
        for (float[] p : parts) n = Math.max(n, p.length);
        float[] out = new float[n];
        for (float[] p : parts) for (int i = 0; i < p.length; i++) out[i] += p[i];
        return out;
    }

    /** Places {@code b} on top of {@code a}, starting {@code at} seconds in. */
    static float[] at(float[] a, double at, float[] b) {
        int s = (int) (at * RATE);
        float[] out = java.util.Arrays.copyOf(a, Math.max(a.length, s + b.length));
        for (int i = 0; i < b.length; i++) out[s + i] += b[i];
        return out;
    }

    /** Notes (MIDI numbers) one after the other, {@code step} seconds apart, each ringing for {@code ring} seconds. */
    static float[] melody(Wave w, double step, double ring, int... midi) {
        float[] out = new float[0];
        for (int i = 0; i < midi.length; i++) out = at(out, i * step, tone(w, hz(midi[i]), hz(midi[i]), ring, 2));
        return out;
    }

    static float[] bells(double step, double ring, int... midi) {
        float[] out = new float[0];
        for (int i = 0; i < midi.length; i++) out = at(out, i * step, gain(bell(hz(midi[i]), 3.5, 1.2, ring), 0.6));
        return out;
    }

    static float[] echo(float[] a, double delay, double feedback, int times) {
        float[] out = a;
        double g = feedback;
        for (int i = 1; i <= times; i++, g *= feedback) out = at(out, delay * i, gain(a.clone(), g));
        return out;
    }

    /** Scales to a peak of {@code peak} and fades the last milliseconds, so nothing clips or clicks. */
    static float[] finish(float[] a, double peak) {
        float max = 1e-6f;
        for (float v : a) max = Math.max(max, Math.abs(v));
        gain(a, peak / max);
        int fade = Math.min(200, a.length);
        for (int i = 0; i < fade; i++) a[a.length - 1 - i] *= i / (float) fade;
        return a;
    }

    static double hz(double midi) {
        return 440 * Math.pow(2, (midi - 69) / 12);
    }
}
