package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.AchievementDef;
import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.content.CharacterDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.EnemyDef;
import io.github.lucasstml.towerrogue.content.PowerDef;
import io.github.lucasstml.towerrogue.content.RelicDef;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.ui.Art;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Icons;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.pixel.Sprites;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Pictures of game content for the menu screens: the pixel sprite when there is one, else a
 * procedural stand-in. {@code dark} draws the silhouette of something still locked.
 */
final class Pix {
    static final int SHADOW = 0x07060C;

    private Pix() {
    }

    /** Draws a sprite at the largest whole pixel scale that fits the box; false if it is missing. */
    static boolean sprite(Graphics2D g, String name, int frameWidth, double cx, double cy, double box, double time,
                          boolean dark, boolean flip) {
        Sprites.Sprite s = Sprites.get(name, frameWidth);
        if (s == null) return false;
        int f = s.frames() > 1 ? s.frameAt(Math.max(0, time), 5) : 0;
        BufferedImage img = dark ? s.tinted(f, SHADOW, 1) : s.frame(f);
        double fit = box / Math.max(s.fw(), s.fh());
        Sprites.draw(g, img, cx, cy, fit >= 1 ? Math.floor(fit + 0.01) : fit, flip);
        return true;
    }

    private static void unknown(Graphics2D g, double cx, double cy, double box) {
        Draw.circle(g, cx, cy, box * 0.36, Theme.rgb(SHADOW));
        Draw.textCentered(g, "?", cx, cy, Theme.title((int) Math.max(10, box * 0.4)), Theme.BORDER_LIGHT);
    }

    static void tower(Graphics2D g, TowerDef d, double cx, double cy, double box, double time, boolean dark) {
        // what is still locked shows the shape it has in the shop, never a skin
        tower(g, d, dark ? 0 : Art.skin(d), cx, cy, box, time, dark);
    }

    /** A tower in a given skin (0 = original); a missing skin file shows the original. */
    static void tower(Graphics2D g, TowerDef d, int skin, double cx, double cy, double box, double time, boolean dark) {
        if (skin > 0 && sprite(g, "skins/" + d.id() + "_" + skin, 32, cx, cy, box, time, dark, false)) return;
        if (sprite(g, "towers/" + d.id(), 32, cx, cy, box, time, dark, false)) return;
        if (dark) unknown(g, cx, cy, box);
        else Art.tower(g, d, cx, cy, box, -Math.PI / 4, 0, false, time, false);
    }

    static void relic(Graphics2D g, RelicDef d, double cx, double cy, double box, boolean dark) {
        if (sprite(g, "relics/" + d.id(), 0, cx, cy, box, 0, dark, false)) return;
        if (dark) {
            unknown(g, cx, cy, box);
            return;
        }
        double r = box * 0.42;
        Color c = Theme.rgb(d.color());
        Draw.circle(g, cx + 1, cy + 2, r, new Color(0, 0, 0, 100));
        Draw.circle(g, cx, cy, r, Theme.shade(c, 0.4));
        Draw.ring(g, cx, cy, r, Theme.rgb(d.rarity().color), 1.6);
        Draw.textCentered(g, d.glyph(), cx, cy + 1, Theme.title((int) Math.max(9, box * 0.46)), Theme.shade(c, 1.2));
    }

    static void power(Graphics2D g, PowerDef d, double cx, double cy, double box, boolean dark) {
        if (sprite(g, "powers/" + d.id(), 0, cx, cy, box, 0, dark, false)) return;
        if (dark) unknown(g, cx, cy, box);
        else Icons.star(g, cx, cy, box * 0.42, Theme.rgb(d.color()));
    }

    /** Full-body hero sprite. */
    static void hero(Graphics2D g, CharacterDef d, double cx, double cy, double box, double time, boolean dark) {
        if (!sprite(g, "heroes/" + d.id(), 0, cx, cy, box, time, dark, false)) heroShape(g, d, cx, cy, box, time, dark);
    }

    static void portrait(Graphics2D g, CharacterDef d, double cx, double cy, double box, double time, boolean dark) {
        if (!sprite(g, "heroes/" + d.id() + "_portrait", 64, cx, cy, box, 0, dark, false)) hero(g, d, cx, cy, box, time, dark);
    }

    private static void heroShape(Graphics2D g, CharacterDef d, double cx, double cy, double box, double time, boolean dark) {
        double u = box / 16, bob = Math.sin(time * 3) > 0 ? 0 : u * 0.5;
        Color body = dark ? Theme.rgb(SHADOW) : Theme.shade(Theme.rgb(d.color()), 0.7);
        Color skin = dark ? Theme.rgb(SHADOW) : new Color(0xE8C9A8);
        Draw.circle(g, cx, cy + u * 7, u * 4, new Color(0, 0, 0, 70));
        box(g, cx - u * 3, cy + u * 2 + bob, u * 6, u * 5 - bob, body);
        box(g, cx - u * 4.5, cy - u * 6 + bob, u * 9, u * 8, skin);
        box(g, cx - u * 5, cy - u * 7 + bob, u * 10, u * 3, body);
        if (dark) return;
        box(g, cx - u * 3, cy - u * 2 + bob, u * 2, u * 2.5, new Color(0x1B1018));
        box(g, cx + u, cy - u * 2 + bob, u * 2, u * 2.5, new Color(0x1B1018));
        box(g, cx - u * 3, cy - u * 2 + bob, u * 0.8, u * 0.8, Color.WHITE);
        box(g, cx + u, cy - u * 2 + bob, u * 0.8, u * 0.8, Color.WHITE);
    }

    static void box(Graphics2D g, double x, double y, double w, double h, Color c) {
        g.setColor(c);
        int x0 = (int) Math.round(x), y0 = (int) Math.round(y);
        g.fillRect(x0, y0, (int) Math.round(x + w) - x0, (int) Math.round(y + h) - y0);
    }

    static void enemy(Graphics2D g, EnemyDef d, double cx, double cy, double box, double time, boolean dark, boolean flip) {
        if (sprite(g, "bosses/" + d.id(), 0, cx, cy, box, time, dark, flip)) return;
        if (sprite(g, "enemies/" + d.id(), 0, cx, cy, box, time, dark, flip)) return;
        if (dark) unknown(g, cx, cy, box);
        else Art.enemyIcon(g, d, cx, cy, box * 0.36, false);
    }

    /** Picture of an achievement: what it unlocks, else the hero it is about, else a trophy star. */
    static void achievement(Graphics2D g, Content c, AchievementDef a, double cx, double cy, double box, double time) {
        for (String id : a.unlocks()) if (item(g, c, id, cx, cy, box, time, false)) return;
        if (a.character() != null && c.hasCharacter(a.character())) {
            portrait(g, c.character(a.character()), cx, cy, box, time, false);
            return;
        }
        Icons.star(g, cx, cy, box * 0.4, Theme.GOLD);
    }

    /** Any unlockable id; false if there is no picture for it (biomes, deeper acts). */
    static boolean item(Graphics2D g, Content c, String id, double cx, double cy, double box, double time, boolean dark) {
        if (c.hasTower(id)) tower(g, c.tower(id), cx, cy, box, time, dark);
        else if (c.hasRelic(id)) relic(g, c.relic(id), cx, cy, box, dark);
        else if (c.hasPower(id)) power(g, c.power(id), cx, cy, box, dark);
        else if (c.hasCharacter(id)) portrait(g, c.character(id), cx, cy, box, time, dark);
        else return false;
        return true;
    }

    /** "Gatling (tower)", "Act 4"... */
    static String unlockName(Content c, String id) {
        if (c.hasTower(id)) return c.tower(id).name() + " (tower)";
        if (c.hasRelic(id)) return c.relic(id).name() + " (relic)";
        if (c.hasPower(id)) return c.power(id).name() + " (power)";
        if (c.hasCharacter(id)) return heroName(c.character(id)) + " (hero)";
        if (c.hasBiome(id)) {
            ActDef a = c.biome(id);
            return a.name() + " (act " + a.act() + " area)";
        }
        if (id.matches("act\\d+")) return "Act " + id.substring(3);
        java.util.List<String> doors = c.paths().doors().stream().filter(d -> d.requires().equals(id)).map(d -> d.name()).toList();
        if (!doors.isEmpty()) return String.join(", ", doors) + (doors.size() > 1 ? " (doors)" : " (door)");
        return id;
    }

    static String unlockList(Content c, AchievementDef a) {
        StringBuilder b = new StringBuilder();
        for (String id : a.unlocks()) b.append(b.isEmpty() ? "" : ", ").append(unlockName(c, id));
        if (a.essence() > 0) b.append(b.isEmpty() ? "" : ", ").append("+").append(a.essence()).append(" Essence");
        return b.toString();
    }

    /** Alternate versions usually share their original's name, so the title tells them apart. */
    static String heroName(CharacterDef d) {
        if (d.variantOf() == null || d.title().isEmpty() || d.title().equals(d.name())) return d.name();
        return d.name() + ", " + d.title();
    }
}
