package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.audio.Audio;
import io.github.lucasstml.towerrogue.audio.Sfx;
import io.github.lucasstml.towerrogue.content.NodeType;
import io.github.lucasstml.towerrogue.content.PowerDef;
import io.github.lucasstml.towerrogue.content.Rarity;
import io.github.lucasstml.towerrogue.content.RelicDef;
import io.github.lucasstml.towerrogue.run.GambleRoll;
import io.github.lucasstml.towerrogue.run.RunController;
import io.github.lucasstml.towerrogue.run.RunMap;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Input;
import io.github.lucasstml.towerrogue.ui.Screen;
import io.github.lucasstml.towerrogue.ui.Theme;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.geom.AffineTransform;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Random;

/**
 * The Isaac-style "item get" moment: a relic or power gained at an event, a treasure or a shop is
 * held up by the hero over the current screen, with rays in its rarity colour and a banner with
 * its name and text. Several gains queue up; a click or Space skips one. Gamble wins are left out
 * (the gamble already showed them), and so is everything gained on other screens (loadout, battle rewards).
 */
public final class ItemPickup {
    /** Seconds one item stays up. */
    public static final double LENGTH = 1.6;

    private final App app;
    private final ArrayDeque<String> queue = new ArrayDeque<>();
    private String current;
    private double t;
    private long seed;

    public ItemPickup(App app) {
        this.app = app;
    }

    /** Whether relics and powers gained while this screen is up get the moment. */
    public static boolean takes(Screen screen, RunController run) {
        if (run == null) return false;
        if (screen instanceof EventScreen || screen instanceof ShopScreen) return true;
        if (!(screen instanceof RewardScreen)) return false;
        int node = run.state().currentNode;
        RunMap.Node n = node < 0 || node >= run.map().nodes().size() ? null : run.map().node(node);
        return n != null && n.type == NodeType.TREASURE;
    }

    /** Collects new gains and takes the skip input before the screen sees it. True while an item is up. */
    public boolean poll(Screen screen, Input in) {
        RunController run = app.run();
        if (run == null) {
            queue.clear();
            current = null;
            return false;
        }
        List<String> got = run.gained();
        if (!got.isEmpty()) {
            if (takes(screen, run)) for (String id : got) if (!wonInGamble(run, id) && !queue.contains(id) && !id.equals(current)) queue.add(id);
            got.clear();
        }
        if (current == null) {
            // a gamble still being played out keeps the queue waiting
            if (queue.isEmpty() || !run.gambles().isEmpty()) return false;
            start(queue.poll());
        }
        boolean skip = in.clicked() || in.keyPressed(KeyEvent.VK_SPACE) || in.keyPressed(KeyEvent.VK_ENTER) || in.keyPressed(KeyEvent.VK_ESCAPE);
        if (skip && t > 0.12) {
            in.consumeClick();
            in.clearKeys();
            next();
        }
        return current != null;
    }

    /** Items the first pending gamble handed out: they were not in the hand when the dice were thrown. */
    private static boolean wonInGamble(RunController run, String id) {
        if (run.gambles().isEmpty()) return false;
        GambleRoll roll = run.gambles().get(0);
        return !roll.before().relics.contains(id) && !roll.before().powers.contains(id);
    }

    public boolean active() {
        return current != null;
    }

    private void start(String id) {
        current = id;
        t = 0;
        seed = id.hashCode() * 31L + queue.size();
        Audio.play(Sfx.PICKUP);
    }

    private void next() {
        current = null;
        if (!queue.isEmpty()) start(queue.poll());
    }

    public void render(Graphics2D g, double dt) {
        if (current == null) return;
        t += Math.min(dt, 0.1);
        if (t >= LENGTH) {
            next();
            if (current == null) return;
        }
        RelicDef relic = app.content.hasRelic(current) ? app.content.relic(current) : null;
        PowerDef power = relic == null && app.content.hasPower(current) ? app.content.power(current) : null;
        if (relic == null && power == null) {
            next();
            return;
        }
        Rarity rarity = relic != null ? relic.rarity() : power.rarity();
        Color rc = Theme.rgb(rarity.color);
        double fade = Math.min(1, t / 0.15) * Math.min(1, (LENGTH - t) / 0.25);

        Composite oldComp = g.getComposite();
        AffineTransform oldTf = g.getTransform();
        Object oldAa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        g.setComposite(AlphaComposite.SrcOver.derive((float) Math.max(0, fade)));
        g.setColor(new Color(10, 6, 10, 170));
        g.fillRect(0, 0, 1280, 720);

        // the item rises out of the hero's hands, overshoots a little and settles; a small jolt when it lands
        double rise = ease(clamp((t - 0.08) / 0.42));
        double land = t - 0.5;
        if (land > 0 && land < 0.16 && app.settings.shake > 0) {
            double a = (1 - land / 0.16) * 4 * app.settings.shake;
            g.translate(Math.round(Math.sin(t * 90) * a), Math.round(Math.cos(t * 70) * a * 0.6));
        }
        double cx = 640, heroY = 470, itemY = 430 - rise * 170;
        double glow = clamp((t - 0.2) / 0.3);

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        rays(g, cx, itemY, rc, glow);
        for (int i = 3; i >= 1; i--) {
            double r = (22 + i * 20 + Math.sin(t * 6 + i) * 3) * (0.4 + 0.6 * rise);
            Draw.circle(g, cx, itemY, r, Theme.alpha(rc, 0.10 * glow + 0.05 * rise));
        }
        sparkles(g, cx, itemY, rc, glow);

        double hop = Math.sin(Math.PI * clamp((t - 0.02) / 0.3)) * 14;
        String heroId = app.run().state().character;
        if (app.content.hasCharacter(heroId)) Pix.hero(g, app.content.character(heroId), cx, heroY - hop, 200, t, false);

        double box = 24 + 112 * rise;
        if (relic != null) Pix.relic(g, relic, cx, itemY, box, false);
        else Pix.power(g, power, cx, itemY, box, false);

        g.setTransform(oldTf);
        banner(g, relic != null ? relic.name() : power.name(), relic != null ? relic.description() : power.description(),
                rarity.label + (relic != null ? " relic" : " power"), rc);
        if (oldAa != null) g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAa);
        g.setComposite(oldComp);
    }

    /** Slowly turning wedges of light, the Isaac item pedestal glow. */
    private void rays(Graphics2D g, double cx, double cy, Color c, double k) {
        if (k <= 0) return;
        int n = 14;
        double spin = t * 0.6, r = 150 + 210 * k;
        for (int layer = 0; layer < 2; layer++) {
            double rr = layer == 0 ? r : r * 0.62;
            g.setColor(Theme.alpha(c, (layer == 0 ? 0.13 : 0.16) * k));
            for (int i = 0; i < n; i++) {
                double a0 = spin * (layer == 0 ? 1 : -1.4) + i * 2 * Math.PI / n, a1 = a0 + Math.PI / n * 0.55;
                int[] xs = {(int) cx, (int) Math.round(cx + Math.cos(a0) * rr), (int) Math.round(cx + Math.cos(a1) * rr)};
                int[] ys = {(int) cy, (int) Math.round(cy + Math.sin(a0) * rr), (int) Math.round(cy + Math.sin(a1) * rr)};
                g.fillPolygon(xs, ys, 3);
            }
        }
    }

    /** Pixel sparks drifting up around the item; fewer with the particle setting turned down. */
    private void sparkles(Graphics2D g, double cx, double cy, Color c, double k) {
        int count = (int) Math.round(22 * app.settings.particles * k);
        Random rnd = new Random(seed);
        Color bright = Theme.shade(c, 1.45);
        for (int i = 0; i < count; i++) {
            double ang = rnd.nextDouble() * Math.PI * 2, speed = 30 + rnd.nextDouble() * 60, phase = rnd.nextDouble();
            double life = (t * (0.7 + rnd.nextDouble() * 0.6) + phase) % 1;
            double d = 30 + life * speed * 1.6;
            int x = (int) Math.round(cx + Math.cos(ang) * d), y = (int) Math.round(cy + Math.sin(ang) * d * 0.7 - life * 40);
            int s = rnd.nextInt(3) == 0 ? 4 : 2;
            if (Math.sin(t * 14 + i) < -0.6) continue;
            g.setColor(Theme.alpha(i % 3 == 0 ? Color.WHITE : bright, (1 - life) * 0.9));
            g.fillRect(x - s / 2, y - s / 2, s, s);
        }
    }

    /** Name and text on a dark ribbon that slides up from below. */
    private void banner(Graphics2D g, String name, String text, String label, Color rc) {
        double in = ease(clamp((t - 0.3) / 0.3));
        if (in <= 0) return;
        double w = 660, x = 640 - w / 2;
        List<String> lines = Draw.wrap(g, text, Theme.font(16), w - 60);
        if (lines.size() > 3) lines = lines.subList(0, 3);
        double h = 98 + lines.size() * 22, y = 700 - h + (1 - in) * 60;
        Composite c = g.getComposite();
        float base = c instanceof AlphaComposite ac ? ac.getAlpha() : 1f;
        g.setComposite(AlphaComposite.SrcOver.derive((float) (base * clamp(in))));
        Draw.panel(g, x, y, w, h, Theme.PANEL, Theme.shade(rc, 0.85));
        Draw.textCentered(g, label, 640, y + 18, Theme.bold(14), rc);
        Draw.shadowText(g, name, 640, y + 46, Theme.title(28), Theme.TEXT);
        for (int i = 0; i < lines.size(); i++) Draw.textCentered(g, lines.get(i), 640, y + 78 + i * 22, Theme.font(16), Theme.TEXT_DIM);
        String hint = queue.isEmpty() ? "Click or press Space to skip" : queue.size() + " more";
        Draw.textRight(g, hint, x + w - 12, y + h - 9, Theme.font(12), Theme.TEXT_FAINT);
        g.setComposite(c);
    }

    private static double clamp(double v) {
        return Math.max(0, Math.min(1, v));
    }

    /** Ease out with a small overshoot. */
    private static double ease(double v) {
        double s = 1.6, u = v - 1;
        return 1 + u * u * ((s + 1) * u + s);
    }
}
