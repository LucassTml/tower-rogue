package io.github.lucasstml.towerrogue.audio;

import io.github.lucasstml.towerrogue.audio.Synth.Wave;

import java.util.function.Supplier;

import static io.github.lucasstml.towerrogue.audio.Synth.at;
import static io.github.lucasstml.towerrogue.audio.Synth.bell;
import static io.github.lucasstml.towerrogue.audio.Synth.bells;
import static io.github.lucasstml.towerrogue.audio.Synth.echo;
import static io.github.lucasstml.towerrogue.audio.Synth.gain;
import static io.github.lucasstml.towerrogue.audio.Synth.hiss;
import static io.github.lucasstml.towerrogue.audio.Synth.melody;
import static io.github.lucasstml.towerrogue.audio.Synth.mix;
import static io.github.lucasstml.towerrogue.audio.Synth.noise;
import static io.github.lucasstml.towerrogue.audio.Synth.tone;

/**
 * Every sound effect: loudness (peak, 0..1), the shortest time between two plays (a late battle
 * triggers hundreds per second) and random pitch spread.
 */
public enum Sfx {
    // ---- interface
    HOVER(0.07, 30, 0.02, () -> tone(Wave.TRIANGLE, 900, 820, 0.03, 2)),
    CLICK(0.24, 30, 0.03, () -> mix(tone(Wave.SQUARE, 420, 240, 0.05, 2), gain(hiss(2500, 0.02, 2), 0.5))),
    ERROR(0.26, 90, 0, () -> at(tone(Wave.SQUARE, 170, 150, 0.08, 1), 0.09, tone(Wave.SQUARE, 130, 110, 0.12, 1.5))),
    COIN(0.18, 60, 0.02, () -> at(tone(Wave.SQUARE, 988, 988, 0.06, 1), 0.06, tone(Wave.SQUARE, 1319, 1319, 0.22, 2))),
    ITEM(0.34, 120, 0, () -> echo(melody(Wave.PULSE, 0.07, 0.25, 67, 71, 74, 79, 83), 0.16, 0.35, 2)),
    /** The item-get fanfare of the pickup moment: a rising arpeggio, then a shimmer as the item is held up. */
    PICKUP(0.42, 300, 0, () -> echo(mix(melody(Wave.PULSE, 0.06, 0.3, 60, 64, 67, 72, 76), at(new float[1], 0.3,
            mix(melody(Wave.TRIANGLE, 0.11, 0.6, 79, 84), bells(0.07, 0.9, 88, 91, 96), gain(noise(900, 6000, 0.5, 0.8), 0.25)))), 0.18, 0.3, 2)),
    ACHIEVEMENT(0.4, 400, 0, () -> echo(mix(melody(Wave.PULSE, 0.1, 0.3, 72, 76, 79, 84, 79, 84), bells(0.1, 0.7, 84, 88, 91, 96)), 0.2, 0.3, 2)),

    // ---- summoning
    CARD(0.2, 40, 0.08, () -> noise(3000, 900, 0.09, 1.5)),
    REVEAL_COMMON(0.28, 40, 0, () -> melody(Wave.TRIANGLE, 0.07, 0.2, 67, 72)),
    REVEAL_UNCOMMON(0.32, 40, 0, () -> melody(Wave.PULSE, 0.07, 0.25, 67, 72, 76)),
    REVEAL_RARE(0.38, 40, 0, () -> echo(melody(Wave.PULSE, 0.07, 0.3, 67, 72, 76, 79), 0.18, 0.35, 2)),
    REVEAL_EPIC(0.45, 40, 0, () -> echo(mix(noise(400, 6000, 0.5, 0.6), melody(Wave.PULSE, 0.08, 0.4, 65, 69, 72, 77, 81, 84)), 0.2, 0.4, 3)),
    REVEAL_LEGENDARY(0.55, 40, 0, () -> echo(at(mix(noise(200, 8000, 0.7, 0.4), tone(Wave.SAW, 55, 220, 0.7, 0.3)), 0.6,
            mix(melody(Wave.PULSE, 0.1, 0.7, 60, 64, 67, 72, 76, 79, 84, 88), bells(0.1, 1.4, 72, 76, 79, 84, 88, 91, 96, 100), boom(0.9))), 0.24, 0.4, 3)),

    // ---- building
    BUILD(0.36, 40, 0.06, () -> mix(tone(Wave.TRIANGLE, 190, 70, 0.14, 2), noise(1800, 300, 0.12, 2))),
    UPGRADE(0.32, 40, 0, () -> mix(melody(Wave.PULSE, 0.06, 0.18, 64, 69, 76), gain(noise(1200, 4000, 0.15, 2), 0.3))),
    SPECIALIZE(0.4, 60, 0, () -> echo(mix(melody(Wave.PULSE, 0.07, 0.35, 62, 69, 74, 78, 81), gain(noise(600, 7000, 0.4, 1), 0.4)), 0.15, 0.35, 2)),
    SELL(0.2, 40, 0.04, () -> at(noise(2500, 500, 0.08, 2), 0.05, at(tone(Wave.SQUARE, 1319, 1319, 0.06, 1), 0.06, tone(Wave.SQUARE, 988, 988, 0.15, 2)))),

    // ---- towers
    SHOT_BOW(0.12, 70, 0.1, () -> mix(tone(Wave.TRIANGLE, 700, 260, 0.07, 2), gain(hiss(3000, 0.04, 2), 0.5))),
    SHOT_CANNON(0.24, 90, 0.1, () -> mix(tone(Wave.SINE, 150, 45, 0.18, 1.6), noise(1400, 200, 0.13, 2))),
    SHOT_FROST(0.11, 80, 0.12, () -> bell(1500, 2.7, 1.5, 0.14)),
    SHOT_FIRE(0.14, 110, 0.12, () -> noise(700, 2600, 0.2, 1.4)),
    SHOT_POISON(0.12, 80, 0.15, () -> tone(Wave.SINE, 240, 620, 0.08, 1.2)),
    SHOT_ARCANE(0.12, 80, 0.12, () -> tone(Wave.SAW, 1300, 320, 0.11, 1.8)),
    ZAP(0.15, 90, 0.15, () -> mix(tone(Wave.SAW, 2200, 180, 0.1, 1.5), hiss(3500, 0.08, 1.5))),
    BEAM(0.07, 160, 0.04, () -> mix(tone(Wave.SAW, 220, 235, 0.2, 0.7), gain(tone(Wave.SINE, 660, 690, 0.2, 0.7), 0.5))),
    PULSE(0.14, 120, 0.1, () -> tone(Wave.SINE, 130, 320, 0.2, 1.3)),

    // ---- battle
    HIT(0.06, 55, 0.2, () -> hiss(1800, 0.03, 2)),
    CRIT(0.17, 80, 0.08, () -> mix(tone(Wave.SQUARE, 1100, 500, 0.07, 1.6), hiss(2500, 0.05, 2))),
    DEATH(0.17, 60, 0.15, () -> mix(tone(Wave.SQUARE, 380, 70, 0.12, 1.5), noise(1800, 300, 0.1, 2))),
    EXPLOSION(0.34, 100, 0.12, () -> boom(0.4)),
    SHATTER(0.24, 100, 0.1, () -> mix(hiss(3500, 0.16, 2), gain(bell(2300, 1.41, 3, 0.25), 0.5), gain(bell(3100, 1.73, 3, 0.18), 0.4))),
    HEAL(0.18, 200, 0, () -> melody(Wave.SINE, 0.06, 0.25, 72, 76, 81)),
    BLINK(0.13, 120, 0.1, () -> tone(Wave.SINE, 400, 1500, 0.12, 1.2)),
    LEAK(0.5, 120, 0.04, () -> mix(tone(Wave.SQUARE, 220, 60, 0.32, 1.4), noise(900, 120, 0.3, 1.6))),
    SHOCKWAVE(0.5, 200, 0.05, () -> mix(tone(Wave.SINE, 90, 30, 0.7, 1.2), noise(500, 60, 0.7, 1.4))),
    WAVE_START(0.36, 300, 0, () -> horn(50, 57)),
    WAVE_CLEAR(0.32, 300, 0, () -> melody(Wave.PULSE, 0.09, 0.28, 67, 71, 74)),

    // ---- powers
    POWER_FIRE(0.5, 150, 0.04, () -> at(noise(300, 4000, 0.3, 0.5), 0.22, boom(0.8))),
    POWER_ICE(0.42, 150, 0.04, () -> mix(hiss(3000, 0.5, 1.6), bells(0.04, 0.6, 96, 91, 88, 84, 79))),
    POWER_STORM(0.46, 150, 0.04, () -> echo(mix(tone(Wave.SAW, 3000, 60, 0.3, 1.2), hiss(1500, 0.35, 1.4)), 0.1, 0.5, 3)),
    POWER_VOID(0.46, 150, 0.02, () -> mix(tone(Wave.SINE, 240, 35, 1.1, 0.8), gain(tone(Wave.SAW, 60, 30, 1.1, 1), 0.5), gain(noise(200, 900, 1.0, 0.8), 0.4))),
    POWER_GOOD(0.36, 150, 0, () -> echo(mix(melody(Wave.SINE, 0.07, 0.5, 72, 76, 79, 84), bells(0.07, 0.8, 84, 88, 91)), 0.18, 0.35, 2)),

    // ---- gambles
    GAMBLE_ROLL(0.2, 60, 0.12, () -> at(at(hiss(1800, 0.04, 2), 0.06, hiss(2400, 0.03, 2)), 0.11, hiss(1500, 0.05, 2))),
    GAMBLE_KNOCK(0.3, 50, 0.1, () -> mix(tone(Wave.TRIANGLE, 520, 190, 0.07, 2.4), gain(hiss(2200, 0.03, 2), 0.7))),
    GAMBLE_TICK(0.2, 22, 0.02, () -> mix(tone(Wave.SQUARE, 1500, 900, 0.018, 1.5), gain(hiss(3500, 0.012, 2), 0.6))),
    GAMBLE_FLIP(0.26, 80, 0.03, () -> mix(bell(1960, 2.76, 1.4, 0.5), gain(bell(2940, 1.5, 0.8, 0.3), 0.4))),
    GAMBLE_SLIDE(0.16, 60, 0.12, () -> noise(500, 2200, 0.13, 1)),
    GAMBLE_WHIRR(0.17, 90, 0.04, () -> mix(tone(Wave.SAW, 92, 104, 0.22, 0.5), gain(tone(Wave.SQUARE, 184, 200, 0.22, 0.6), 0.4))),
    GAMBLE_CHEW(0.32, 90, 0.12, () -> at(mix(noise(900, 250, 0.09, 1.6), tone(Wave.SQUARE, 150, 80, 0.07, 1.6)), 0.09, gain(hiss(1500, 0.05, 2), 0.6))),
    GAMBLE_HEART(0.4, 120, 0, () -> at(tone(Wave.SINE, 78, 44, 0.16, 1.6), 0.17, gain(tone(Wave.SINE, 70, 40, 0.18, 1.8), 0.7))),
    GAMBLE_WIN(0.42, 300, 0, () -> echo(mix(melody(Wave.PULSE, 0.07, 0.35, 67, 72, 76, 79, 84), at(noise(800, 7000, 0.3, 0.7), 0.28, bells(0.06, 0.8, 84, 88, 91, 96))), 0.18, 0.3, 2)),
    GAMBLE_LOSE(0.42, 300, 0, () -> mix(at(boom(0.35), 0.1, melody(Wave.PULSE, 0.16, 0.3, 58, 57, 56)), at(new float[1], 0.58, tone(Wave.SAW, 208, 98, 0.55, 1.2)))),

    // ---- bosses and endings
    BOSS_INTRO(0.6, 500, 0, () -> at(mix(boom(1.1), tone(Wave.SAW, 73, 70, 1.2, 0.8), tone(Wave.SAW, 104, 100, 1.2, 0.8)), 0.45, mix(boom(1.0), tone(Wave.SAW, 69, 64, 1.5, 1), tone(Wave.SAW, 98, 92, 1.5, 1)))),
    BOSS_PHASE(0.46, 400, 0.03, () -> mix(tone(Wave.SAW, 140, 50, 0.8, 1), noise(900, 100, 0.8, 1.2))),
    BOSS_TRANSFORM(0.6, 500, 0, () -> at(mix(tone(Wave.SAW, 50, 420, 0.8, 0.2), noise(200, 6000, 0.8, 0.2)), 0.78, mix(boom(1.2), horn(38, 44)))),
    BOSS_DEATH(0.55, 500, 0, () -> at(at(boom(0.5), 0.22, boom(0.6)), 0.48, mix(boom(1.4), tone(Wave.SQUARE, 300, 30, 1.2, 1.3)))),
    VICTORY(0.46, 500, 0, () -> echo(mix(melody(Wave.PULSE, 0.13, 0.4, 67, 67, 67, 72, 76, 79, 84), melody(Wave.TRIANGLE, 0.13, 0.4, 55, 55, 55, 60, 64, 67, 72)), 0.2, 0.3, 2)),
    DEFEAT(0.46, 500, 0, () -> echo(mix(melody(Wave.PULSE, 0.26, 0.5, 67, 66, 65, 60), melody(Wave.TRIANGLE, 0.26, 0.6, 48, 47, 46, 41)), 0.26, 0.3, 2));

    final double peak;
    final int gapMillis;
    final double spread;
    final Supplier<float[]> recipe;

    Sfx(double peak, int gapMillis, double spread, Supplier<float[]> recipe) {
        this.peak = peak;
        this.gapMillis = gapMillis;
        this.spread = spread;
        this.recipe = recipe;
    }

    float[] render() {
        return Synth.finish(recipe.get(), peak);
    }

    private static float[] boom(double seconds) {
        return mix(tone(Wave.SINE, 120, 32, seconds, 1.8), noise(2200, 90, seconds, 2.2));
    }

    private static float[] horn(int low, int high) {
        float[] a = mix(tone(Wave.SAW, Synth.hz(low), Synth.hz(low), 0.28, 0.4), gain(tone(Wave.SQUARE, Synth.hz(low - 12), Synth.hz(low - 12), 0.28, 0.4), 0.6));
        return at(a, 0.24, mix(tone(Wave.SAW, Synth.hz(high), Synth.hz(high), 0.6, 1), gain(tone(Wave.SQUARE, Synth.hz(high - 12), Synth.hz(high - 12), 0.6, 1), 0.6)));
    }
}
