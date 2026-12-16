package io.github.lucasstml.towerrogue.audio;

/** Instruments of the soundtrack: a waveform plus an envelope (seconds). */
enum Voice {
    LEAD(0.005, 0.25, 0.55, 0.06, 0.30),
    PLUCK(0.002, 0.30, 0.0, 0.05, 0.42),
    BOX(0.001, 0.9, 0.0, 0.3, 0.40),
    BELL(0.001, 1.1, 0.0, 0.4, 0.34),
    ORGAN(0.02, 0.1, 0.85, 0.08, 0.22),
    BREATH(0.06, 0.2, 0.8, 0.15, 0.42),
    PAD(0.25, 0.4, 0.8, 0.5, 0.13),
    STAB(0.004, 0.16, 0.0, 0.05, 0.17),
    SUB(0.03, 0.4, 0.7, 0.2, 0.42),
    ROUND(0.004, 0.35, 0.45, 0.05, 0.46),
    GRIT(0.003, 0.2, 0.6, 0.04, 0.27);

    private static final double TAU = Math.PI * 2;

    final double attack, decay, sustain, release, level;

    Voice(double attack, double decay, double sustain, double release, double level) {
        this.attack = attack;
        this.decay = decay;
        this.sustain = sustain;
        this.release = release;
        this.level = level;
    }

    /** @param p phase in cycles  @param t seconds since the note began */
    double sample(double p, double t) {
        double f = p - Math.floor(p);
        return switch (this) {
            case LEAD -> (f < 0.25 ? 0.85 : -0.28) * 0.8;
            case PLUCK -> 0.7 * (4 * Math.abs(f - 0.5) - 1) + 0.35 * Math.sin(TAU * 2 * p) * Math.exp(-9 * t);
            case BOX -> Math.sin(TAU * p) + 0.35 * Math.sin(TAU * 4 * p) * Math.exp(-7 * t);
            case BELL -> Math.sin(TAU * p + 1.6 * Math.exp(-3 * t) * Math.sin(TAU * 3.5 * p));
            case ORGAN -> Math.sin(TAU * p) + 0.55 * Math.sin(TAU * 2 * p) + 0.35 * Math.sin(TAU * 3 * p) + 0.2 * Math.sin(TAU * 4 * p);
            case BREATH -> Math.sin(TAU * p + 0.12 * Math.sin(TAU * 5.2 * t) * Math.min(1, t * 2)) + 0.16 * Math.sin(TAU * 2 * p);
            case PAD -> Math.sin(TAU * p) + 0.5 * Math.sin(TAU * 1.004 * p) + 0.3 * Math.sin(TAU * 2.002 * p) + 0.15 * Math.sin(TAU * 3 * p);
            case STAB, GRIT -> (Math.sin(TAU * p) + 0.5 * Math.sin(TAU * 2 * p) + 0.33 * Math.sin(TAU * 3 * p) + 0.25 * Math.sin(TAU * 4 * p) + 0.2 * Math.sin(TAU * 5 * p));
            case SUB -> Math.sin(TAU * p);
            case ROUND -> 4 * Math.abs(f - 0.5) - 1;
        };
    }

    /** @param held seconds the key is down */
    double envelope(double t, double held) {
        double a = t < attack ? t / attack : sustain + (1 - sustain) * Math.exp(-(t - attack) / decay * 3);
        return t <= held ? a : a * Math.max(0, 1 - (t - held) / release);
    }
}
