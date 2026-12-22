package io.github.lucasstml.towerrogue.audio;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * Soundtrack side of the trailer tool: records the sound effects the game asks for while clips are filmed,
 * and renders the game's own songs plus those effects into one WAV, offline, with the game's synth.
 * Lives in the audio package (on the classpath beside the game) to reach the package-private synth.
 */
public final class TrailerMusic {
    /** A sound effect at {@code t} seconds into the video. */
    public record Cue(double t, String sfx, double pitch, double gain) {
    }

    /** One song playing from {@code from} to {@code to} seconds, with fades. */
    public record Part(double from, double to, String song, double gain, double fadeIn, double fadeOut, long seed) {
    }

    private TrailerMusic() {
    }

    /** Makes {@link Audio#play} queue requests (without opening a sound line) so they can be drained. */
    public static void capture() throws Exception {
        set("running", true);
        set("muted", false);
        set("sfxVolume", 0.8);
    }

    private static void set(String name, Object v) throws Exception {
        Field f = Audio.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(null, v);
    }

    /** Takes every effect the game queued since the last call, stamped with time {@code t}. */
    @SuppressWarnings("unchecked")
    public static List<Cue> drain(double t) {
        List<Cue> out = new ArrayList<>();
        try {
            Field f = Audio.class.getDeclaredField("QUEUE");
            f.setAccessible(true);
            Queue<Object> q = (Queue<Object>) f.get(null);
            for (Object r = q.poll(); r != null; r = q.poll()) {
                Method s = r.getClass().getDeclaredMethod("sfx"), p = r.getClass().getDeclaredMethod("pitch"), g = r.getClass().getDeclaredMethod("gain");
                s.setAccessible(true);
                p.setAccessible(true);
                g.setAccessible(true);
                out.add(new Cue(t, ((Sfx) s.invoke(r)).name(), (double) p.invoke(r), (double) g.invoke(r)));
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        return out;
    }

    public static void render(File wav, double seconds, List<Part> parts, List<Cue> cues) throws IOException {
        int rate = Synth.RATE, n = (int) (seconds * rate);
        float[] mix = new float[n * 2];
        final int block = 512;
        float[] buf = new float[block * 2];
        for (Part p : parts) {
            if (p.song().startsWith("INTRO_")) {
                float[] st = p.song().equals("INTRO_STUDIO") ? IntroMusic.studio(p.to() - p.from()) : IntroMusic.trailer();
                int start = (int) (p.from() * rate);
                for (int i = 0; i < st.length / 2 && start + i < n; i++) {
                    double g = env(p, (start + i) / (double) rate);
                    mix[(start + i) * 2] += (float) (st[i * 2] * g);
                    mix[(start + i) * 2 + 1] += (float) (st[i * 2 + 1] * g);
                }
                continue;
            }
            Composer c = new Composer(Song.valueOf(p.song()), p.seed());
            c.targetIntensity = 1;
            int start = (int) (p.from() * rate), end = Math.min(n, (int) (p.to() * rate));
            for (int at = start; at < end; at += block) {
                int len = Math.min(block, end - at);
                java.util.Arrays.fill(buf, 0);
                double t0 = at / (double) rate, t1 = (at + len) / (double) rate;
                c.render(buf, len, env(p, t0), env(p, t1));
                for (int i = 0; i < len * 2; i++) mix[at * 2 + i] += buf[i];
            }
        }
        Map<Sfx, float[]> bank = new EnumMap<>(Sfx.class);
        Map<Sfx, Double> last = new EnumMap<>(Sfx.class);
        for (Cue q : cues) {
            Sfx s = Sfx.valueOf(q.sfx());
            Double prev = last.get(s);
            if (prev != null && q.t() - prev < s.gapMillis / 1000.0) continue;
            last.put(s, q.t());
            float[] d = bank.computeIfAbsent(s, Sfx::render);
            int at = (int) (q.t() * rate);
            double pos = 0;
            for (int i = at; i < n; i++) {
                int k = (int) pos;
                if (k + 1 >= d.length) break;
                double f = pos - k, x = (d[k] * (1 - f) + d[k + 1] * f) * q.gain();
                mix[i * 2] += (float) x;
                mix[i * 2 + 1] += (float) x;
                pos += q.pitch();
            }
        }
        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(wav)))) {
            int bytes = n * 4;
            out.writeBytes("RIFF");
            out.writeInt(Integer.reverseBytes(36 + bytes));
            out.writeBytes("WAVEfmt ");
            out.writeInt(Integer.reverseBytes(16));
            out.writeShort(Short.reverseBytes((short) 1));
            out.writeShort(Short.reverseBytes((short) 2));
            out.writeInt(Integer.reverseBytes(rate));
            out.writeInt(Integer.reverseBytes(rate * 4));
            out.writeShort(Short.reverseBytes((short) 4));
            out.writeShort(Short.reverseBytes((short) 16));
            out.writeBytes("data");
            out.writeInt(Integer.reverseBytes(bytes));
            for (float v : mix) out.writeShort(Short.reverseBytes((short) (Audio.limit(v) * 32000)));
        }
    }

    private static double env(Part p, double t) {
        double a = p.fadeIn() <= 0 ? 1 : Math.min(1, Math.max(0, (t - p.from()) / p.fadeIn()));
        double b = p.fadeOut() <= 0 ? 1 : Math.min(1, Math.max(0, (p.to() - t) / p.fadeOut()));
        return p.gain() * a * b;
    }
}
