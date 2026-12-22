package io.github.lucasstml.towerrogue.ui;

import io.github.lucasstml.towerrogue.audio.TrailerMusic;
import io.github.lucasstml.towerrogue.audio.TrailerMusic.Cue;
import io.github.lucasstml.towerrogue.audio.TrailerMusic.Part;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.ContentLoader;
import io.github.lucasstml.towerrogue.ui.screens.IntroScreen;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.File;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Renders the game's intro ({@link IntroScreen}, the very screen the game plays at start) to a video:
 * frames piped to ffmpeg, soundtrack mixed offline from the same pieces plus the effects the intro plays.
 * Then a few seconds of the main menu it lands on. Usage: TrailerMaker &lt;out-dir&gt;
 */
public final class TrailerMaker {
    public static void main(String[] a) throws Exception {
        System.setProperty("java.awt.headless", "true");
        System.setProperty("towerrogue.home", Files.createTempDirectory("towerrogue-trailer").toString());
        TrailerMusic.capture();
        File out = new File(a[0]);
        out.mkdirs();
        Content content = ContentLoader.loadDefault();
        Input input = new Input();
        App app = new App(content, input);
        IntroScreen intro = new IntroScreen(app, true);
        app.showNow(intro);

        int w = GameApp.WIDTH, h = GameApp.HEIGHT, fps = 60;
        Process ff = new ProcessBuilder("ffmpeg", "-loglevel", "error", "-y", "-f", "rawvideo", "-pix_fmt", "bgr0", "-s", w + "x" + h,
                "-r", "" + fps, "-i", "-", "-c:v", "libx264", "-preset", "medium", "-crf", "17", "-pix_fmt", "yuv420p",
                new File(out, "video.mp4").getPath()).redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.INHERIT).start();
        OutputStream video = ff.getOutputStream();
        BufferedImage canvas = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        ByteBuffer bytes = ByteBuffer.allocate(w * h * 4).order(ByteOrder.LITTLE_ENDIAN);
        List<Cue> cues = new ArrayList<>();
        double end = IntroScreen.length() + 4.5;
        long t0 = System.nanoTime();
        int frames = (int) Math.round(end * fps);
        for (int f = 0; f < frames; f++) {
            double t = f / (double) fps;
            input.poll(1, 0, 0);
            app.update(1.0 / fps);
            Graphics2D g = canvas.createGraphics();
            GameApp.applyHints(g);
            app.renderFrame(g, 1.0 / fps);
            g.dispose();
            // as the game mixes them: softer under the intro soundtrack, normal on the menu
            double gain = (intro.finished() ? 1.0 : 0.45) * 0.8;
            for (Cue q : TrailerMusic.drain(t)) cues.add(new Cue(q.t(), q.sfx(), q.pitch(), q.gain() * gain));
            bytes.clear();
            bytes.asIntBuffer().put(((DataBufferInt) canvas.getRaster().getDataBuffer()).getData());
            video.write(bytes.array());
            if (f % 600 == 0) System.out.printf("  %.0f s (%.1f s elapsed)%n", t, (System.nanoTime() - t0) / 1e9);
        }
        video.close();
        ff.waitFor();
        double land = IntroScreen.length();
        List<Part> parts = List.of(
                new Part(0, IntroScreen.T0, "INTRO_STUDIO", 0.8, 0, 0, 0),
                new Part(IntroScreen.T0, land, "INTRO_TRAILER", 0.8, 0, 0, 0),
                new Part(land, end, "MENU", 0.242, 0.7, 0.8, 3)); // the menu tune at the default music volume
        TrailerMusic.render(new File(out, "audio.wav"), end, parts, cues);
        System.out.printf("frames %d, %.2f s, cues %d, %.1f s to render%n", frames, end, cues.size(), (System.nanoTime() - t0) / 1e9);
    }
}
