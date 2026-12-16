package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.content.AttackKind;
import io.github.lucasstml.towerrogue.content.EnemyDef;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.meta.MetaProgression;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Particles;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.pixel.Sprites;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Living title picture: a short siege of unlocked towers and enemies from one biome. */
final class MenuBackdrop {
    private static final double GRASS = 536, ROAD = 596, TILE = 60, GATE = 1166;

    private static final class Walker {
        EnemyDef def;
        double x;
        double hp = 6;
    }

    private static final class Shot {
        double x, y, t;
        Walker target;
        TowerDef tower;
    }

    private record Post(TowerDef def, double x) {
    }

    private final App app;
    private final Random rnd;
    private final ActDef biome;
    private final List<Post> posts = new ArrayList<>();
    private final double[] reload;
    private final List<Walker> walkers = new ArrayList<>();
    private final List<Shot> shots = new ArrayList<>();
    private final Particles fx = new Particles();
    private final int[] ground = new int[66];
    private double spawn;
    private double time;

    MenuBackdrop(App app) {
        this.app = app;
        this.rnd = new Random(app.profile.runs * 31L + 7);
        List<ActDef> biomes = new ArrayList<>();
        for (ActDef a : app.content.acts()) if (MetaProgression.isUnlocked(app.profile, a) && a.act() <= 1 + app.profile.wins) biomes.add(a);
        this.biome = biomes.isEmpty() ? app.content.acts().get(0) : biomes.get(rnd.nextInt(biomes.size()));
        List<TowerDef> towers = new ArrayList<>();
        for (TowerDef t : app.content.towers()) if (MetaProgression.isUnlocked(app.profile, t)) towers.add(t);
        Collections.shuffle(towers, rnd);
        int n = Math.min(11, towers.size());
        for (int i = 0; i < n; i++) posts.add(new Post(towers.get(i), 70 + i * 1020.0 / Math.max(1, n - 1)));
        this.reload = new double[n];
        for (int i = 0; i < n; i++) reload[i] = rnd.nextDouble() * 2;
        for (int i = 0; i < ground.length; i++) ground[i] = rnd.nextInt(1000);
        for (int i = 0; i < 1500; i++) update(1 / 60.0);
    }

    void update(double dt) {
        time += dt;
        fx.update(dt);
        spawn -= dt;
        if (spawn <= 0 && !biome.pool().isEmpty()) {
            spawn = 0.8 + rnd.nextDouble();
            Walker w = new Walker();
            w.def = app.content.enemy(biome.pool().get(rnd.nextInt(biome.pool().size())).enemy());
            w.x = -40;
            walkers.add(w);
        }
        for (Walker w : walkers) {
            w.x += dt * (34 + 26 * Math.min(2, w.def.speed()));
            if (w.x > GATE - 20) {
                w.hp = 0;
                puff(w);
            }
        }
        for (int i = 0; i < posts.size(); i++) {
            reload[i] -= dt;
            AttackKind kind = posts.get(i).def().kind();
            if (reload[i] > 0 || kind == AttackKind.SUPPORT || kind == AttackKind.GENERATOR) continue;
            Walker best = null;
            for (Walker w : walkers) {
                double d = Math.abs(w.x - posts.get(i).x());
                if (w.x > 20 && d < 170 && (best == null || d < Math.abs(best.x - posts.get(i).x()))) best = w;
            }
            if (best == null) continue;
            reload[i] = 1.8 + rnd.nextDouble() * 1.4;
            Shot s = new Shot();
            s.x = posts.get(i).x();
            s.y = GRASS + 14;
            s.target = best;
            s.tower = posts.get(i).def();
            shots.add(s);
        }
        for (Shot s : shots) {
            s.t += dt / 0.35;
            if (s.t < 1) continue;
            s.target.hp--;
            fx.burst(s.target.x, feet(s.target) - 20, Theme.rgb(s.tower.color()), 6, 90, 2.5, 0.35);
            if (s.target.hp == 0) puff(s.target);
        }
        shots.removeIf(s -> s.t >= 1);
        walkers.removeIf(w -> w.hp <= 0);
    }

    private void puff(Walker w) {
        fx.burst(w.x, feet(w) - 20, Theme.rgb(w.def.color()), 16, 130, 4, 0.6);
    }

    private static double feet(Walker w) {
        return ROAD + (w.def.flying() ? 18 : 48);
    }

    /** Hills and ground in one image: separate tiles would show seams at fractional window scales. */
    private BufferedImage paintLand() {
        BufferedImage img = new BufferedImage(1280, 720, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Color accent = Theme.rgb(biome.theme().grass());
        for (int layer = 0; layer < 2; layer++) {
            g.setColor(Theme.shade(accent, 0.26 + layer * 0.14));
            for (int i = 0; i <= 80; i++) {
                double h = 44 + 30 * Math.sin(i * (0.21 - layer * 0.05) + layer * 2.3) + 14 * Math.sin(i * 0.57 + layer) - layer * 26;
                g.fillRect(i * 16, (int) GRASS - (int) (h / 4) * 4, 16, (int) h + 8);
            }
        }
        row(g, "_ground", GRASS, 0);
        row(g, "_path", ROAD, 22);
        row(g, "_ground", ROAD + TILE, 44);
        g.dispose();
        return img;
    }

    private BufferedImage land;

    void render(Graphics2D g) {
        if (land == null) land = paintLand();
        g.drawImage(land, 0, 0, null);
        Sprites.Sprite props = Sprites.get("tiles/" + biome.id() + "_props", 30);
        if (props != null) {
            for (int i = 0; i < 9; i++) {
                int k = ground[i * 5];
                Sprites.draw(g, props.frame(k), 40 + i * 144 + k % 50, ROAD + TILE + 34, 2, false);
            }
        }
        Pix.sprite(g, "tiles/castle", 48, GATE + 44, ROAD - 8, 144, time, false, false);
        for (int i = 0; i < posts.size(); i++) {
            Pix.tower(g, posts.get(i).def(), posts.get(i).x(), GRASS + 20 - (reload[i] > 1.7 ? 2 : 0), 80, time + i * 0.37, false);
        }
        for (Walker w : walkers) {
            double bob = w.def.flying() ? Math.sin(time * 4 + w.x * 0.02) * 4 : 0;
            Pix.enemy(g, w.def, w.x, feet(w) - 24 + bob, 48, time * 1.4 + w.hp, false, false);
        }
        app.content.characters().stream().filter(c -> c.id().equals(app.profile.lastCharacter)).findFirst()
                .ifPresent(c -> Pix.hero(g, c, GATE - 34, ROAD + 34, 64, time, false));
        for (Shot s : shots) {
            double tx = s.target.x, ty = feet(s.target) - 22, x = s.x + (tx - s.x) * s.t, y = s.y + (ty - s.y) * s.t - Math.sin(s.t * Math.PI) * 18;
            if (!Pix.sprite(g, "projectiles/" + s.tower.id(), 12, x, y, 24, time, false, tx < s.x)) {
                Pix.box(g, x - 4, y - 4, 8, 8, Theme.rgb(s.tower.color()));
            }
        }
        fx.render(g);
        g.setPaint(new GradientPaint(0, 640, new Color(0, 0, 0, 0), 0, 720, new Color(8, 5, 10, 190)));
        g.fillRect(0, 640, 1280, 80);
    }

    private void row(Graphics2D g, String kind, double y, int offset) {
        Sprites.Sprite s = Sprites.get("tiles/" + biome.id() + kind, 30);
        for (int i = 0; i < 22; i++) {
            if (s != null) Sprites.draw(g, s.frame(ground[offset + i]), i * TILE + TILE / 2, y + TILE / 2, 2, false);
            else Pix.box(g, i * TILE, y, TILE, TILE, Theme.rgb(kind.equals("_path") ? biome.theme().path() : biome.theme().grass()));
        }
    }
}
