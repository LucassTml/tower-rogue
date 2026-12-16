package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.run.RunState;
import io.github.lucasstml.towerrogue.run.Snapshot;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Icons;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Timeline of a run. The measures have very different sizes, so each selected one gets its own
 * lane with its own scale, stacked over a shared axis of nodes, act bands and one crosshair.
 */
final class RunChart {
    private static final Color SURFACE = new Color(0x241A18), GRID = new Color(255, 255, 255, 22);

    private enum Marker { CIRCLE, SQUARE, DIAMOND, TRIANGLE, CROSS, HEX }

    private enum Series {
        HP("HP", 0xE05561, Marker.CIRCLE, false),
        GOLD("Gold", 0xC98500, Marker.SQUARE, false),
        DAMAGE("Damage", 0x9085E9, Marker.DIAMOND, true),
        KILLS("Kills", 0x199E70, Marker.TRIANGLE, true),
        LEAKS("Leaks", 0xD95926, Marker.CROSS, true),
        RELICS("Relics", 0x3987E5, Marker.HEX, true);

        final String label;
        final Color color;
        final Marker marker;
        /** Running totals can also be shown per node. */
        final boolean counter;

        Series(String label, int color, Marker marker, boolean counter) {
            this.label = label;
            this.color = new Color(color);
            this.marker = marker;
            this.counter = counter;
        }

        double total(Snapshot s) {
            return switch (this) {
                case HP -> s.hp();
                case GOLD -> s.gold();
                case DAMAGE -> s.damage();
                case KILLS -> s.kills();
                case LEAKS -> s.leaks();
                case RELICS -> s.relics();
            };
        }
    }

    private final Content content;
    private final RunState run;
    private final List<Snapshot> points;
    private final Set<Series> shown = EnumSet.of(Series.HP, Series.GOLD, Series.DAMAGE, Series.KILLS);
    private boolean perNode;

    RunChart(Content content, RunState run) {
        this.content = content;
        this.run = run;
        this.points = run.timeline;
    }

    private double value(Series s, int i) {
        double v = s.total(points.get(i));
        return perNode && s.counter && i > 0 ? v - s.total(points.get(i - 1)) : v;
    }

    void render(Graphics2D g, Ui ui, double x, double y, double w, double h) {
        Draw.panel(g, x, y, w, h, SURFACE, Theme.BORDER);
        controls(g, ui, x + 14, y + 12, w - 28);
        if (points.size() < 2) {
            Draw.textCentered(g, "The run ended before the first node, so there is nothing to plot.", x + w / 2, y + h / 2, Theme.font(15), Theme.TEXT_DIM);
            return;
        }
        double left = x + 62, right = x + w - 22, top = y + 88, bottom = y + h - 40;
        double step = (right - left) / (points.size() - 1);
        acts(g, left, right, step, y + 52, top, bottom);
        axis(g, left, right, step, bottom);

        int hover = -1;
        if (ui.hover(left - 12, y + 52, right - left + 24, bottom - y - 34)) {
            hover = (int) Math.max(0, Math.min(points.size() - 1, Math.round((ui.in.mx - left) / step)));
            double hx = left + hover * step;
            Draw.line(g, hx, top, hx, bottom, Theme.alpha(Theme.TEXT, 0.55), 1);
        }
        double gap = 10, laneH = (bottom - top - gap * (shown.size() - 1)) / shown.size(), ly = top;
        for (Series s : shown) {
            lane(g, s, left, right, step, ly, laneH, hover);
            ly += laneH + gap;
        }
        if (hover >= 0) tooltip(ui, hover);
    }

    // ------------------------------------------------------------------ parts

    private void controls(Graphics2D g, Ui ui, double x, double y, double w) {
        double cx = x;
        for (Series s : Series.values()) {
            boolean on = shown.contains(s);
            double cw = Draw.width(g, s.label, Theme.bold(14)) + 38;
            boolean hover = ui.hover(cx, y, cw, 28);
            Draw.fillRound(g, cx, y, cw, 28, 8, on ? new Color(255, 255, 255, 26) : new Color(0, 0, 0, 60));
            Draw.strokeRound(g, cx + 0.5, y + 0.5, cw - 1, 27, 8, hover ? Theme.TEXT_DIM : on ? Theme.BORDER_LIGHT : Theme.BORDER, 1.2);
            mark(g, s.marker, cx + 15, y + 14, 5, on ? s.color : Theme.TEXT_FAINT, false);
            Draw.textLeftMid(g, s.label, cx + 27, y + 14, Theme.bold(14), on ? Theme.TEXT : Theme.TEXT_FAINT);
            if (hover) ui.tooltip(s.label, List.of(on ? "Click to hide." : "Click to show."));
            if (ui.clicked(cx, y, cw, 28)) {
                if (!on) shown.add(s);
                else if (shown.size() > 1) shown.remove(s);
            }
            cx += cw + 6;
        }
        String mode = perNode ? "Showing: per node" : "Showing: totals";
        double mw = Math.min(170, x + w - cx - 4);
        if (ui.button(mode, x + w - mw, y, mw, 28, true, Ui.Style.GHOST, Theme.bold(13))) perNode = !perNode;
        if (ui.hover(x + w - mw, y, mw, 28)) ui.tooltip("Totals or per node", List.of("Switches damage, kills, leaks and relics between the running total and what each node added."));
    }

    private void acts(Graphics2D g, double left, double right, double step, double labelY, double top, double bottom) {
        int from = 0;
        for (int i = 1; i <= points.size(); i++) {
            if (i < points.size() && points.get(i).act() == points.get(from).act()) continue;
            int act = points.get(from).act();
            double x0 = from == 0 ? left - 8 : left + (from - 0.5) * step, x1 = i == points.size() ? right + 8 : left + (i - 0.5) * step;
            Pix.box(g, x0, labelY, x1 - x0, bottom - labelY, new Color(255, 255, 255, act % 2 == 0 ? 14 : 5));
            String name = "Act " + act, full = name;
            if (act <= run.biomes.size() && content.hasBiome(run.biomes.get(act - 1))) full += " · " + content.biome(run.biomes.get(act - 1)).name();
            String label = Draw.width(g, full, Theme.bold(12)) < x1 - x0 - 10 ? full : Draw.width(g, name, Theme.bold(12)) < x1 - x0 - 4 ? name : "";
            Draw.text(g, label, x0 + 6, labelY + 13, Theme.bold(12), Theme.TEXT_DIM);
            if (i < points.size()) Draw.line(g, x1, labelY, x1, bottom, new Color(255, 255, 255, 50), 1);
            from = i;
        }
        for (int i = 0; i < points.size(); i++) {
            String kind = points.get(i).label();
            boolean boss = kind.startsWith("Boss"), elite = kind.startsWith("Elite");
            if (!boss && !elite) continue;
            double px = left + i * step;
            g.setColor(Theme.alpha(boss ? Theme.BOSS : Theme.ELITE, 0.35));
            g.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1, new float[]{3, 3}, 0));
            g.draw(new java.awt.geom.Line2D.Double(px, top, px, bottom));
            if (boss) Icons.skull(g, px, labelY + 26, 15, Theme.BOSS);
            else Icons.sword(g, px, labelY + 26, 14, Theme.ELITE);
        }
    }

    private void axis(Graphics2D g, double left, double right, double step, double bottom) {
        int every = 1;
        while (every * step < 26) every += every == 1 ? 1 : every == 2 ? 3 : 5;
        for (int i = 0; i < points.size(); i += every) {
            double px = left + i * step;
            Draw.line(g, px, bottom, px, bottom + 4, Theme.BORDER_LIGHT, 1);
            Draw.textCentered(g, String.valueOf(i), px, bottom + 13, Theme.font(12), Theme.TEXT_DIM);
        }
        Draw.textCentered(g, "Nodes visited", (left + right) / 2, bottom + 29, Theme.font(12), Theme.TEXT_FAINT);
    }

    private void lane(Graphics2D g, Series s, double left, double right, double step, double y, double h, int hover) {
        double peak = s == Series.HP ? points.stream().mapToInt(Snapshot::maxHp).max().orElse(1) : 0;
        for (int i = 0; i < points.size(); i++) peak = Math.max(peak, value(s, i));
        double max = MetaUi.niceMax(peak, true), base = y + h;
        int ticks = h > 220 ? 4 : h > 90 ? 2 : 1;
        if (max / ticks != Math.rint(max / ticks)) ticks = 1;
        for (int t = 0; t <= ticks; t++) {
            double ty = base - h * t / ticks;
            Draw.line(g, left - 8, ty, right + 8, ty, t == 0 ? new Color(255, 255, 255, 60) : GRID, 1);
            Draw.textRight(g, MetaUi.compact(max * t / ticks), left - 13, ty + (t == 0 ? 1 : t == ticks ? 9 : 4), Theme.font(11), Theme.TEXT_DIM);
        }
        boolean bars = perNode && s.counter;
        if (bars) {
            double bw = Math.max(2, Math.min(24, step - 2));
            for (int i = 1; i < points.size(); i++) {
                double v = Math.max(0, value(s, i)), bh = h * v / max;
                if (bh > 0) Pix.box(g, left + i * step - bw / 2, base - Math.max(1, bh), bw, Math.max(1, bh), i == hover ? Theme.shade(s.color, 1.3) : s.color);
            }
        } else {
            if (s == Series.HP) {
                Path2D cap = new Path2D.Double();
                for (int i = 0; i < points.size(); i++) {
                    double px = left + i * step, py = base - h * points.get(i).maxHp() / max;
                    if (i == 0) cap.moveTo(px, py);
                    else cap.lineTo(px, py);
                }
                g.setColor(Theme.alpha(s.color, 0.6));
                g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1, new float[]{4, 4}, 0));
                g.draw(cap);
            }
            Path2D line = new Path2D.Double();
            for (int i = 0; i < points.size(); i++) {
                double px = left + i * step, py = base - h * value(s, i) / max;
                if (i == 0) line.moveTo(px, py);
                else line.lineTo(px, py);
            }
            Path2D area = new Path2D.Double(line);
            area.lineTo(right, base);
            area.lineTo(left, base);
            area.closePath();
            g.setColor(Theme.alpha(s.color, 0.12));
            g.fill(area);
            g.setColor(s.color);
            g.setStroke(Draw.stroke(2));
            g.draw(line);
            for (int i = 0; i < points.size(); i++) {
                if (step < 14 && i != hover && i != points.size() - 1) continue;
                mark(g, s.marker, left + i * step, base - h * value(s, i) / max, i == hover ? 6 : 4, s.color, true);
            }
        }
        String title = s.label + (bars ? " per node" : s == Series.HP ? " (dashed: maximum)" : "");
        double tw = Draw.width(g, title, Theme.bold(12));
        Draw.fillRound(g, left - 4, y + 1, tw + 24, 17, 5, Theme.alpha(SURFACE, 0.82));
        mark(g, s.marker, left + 4, y + 10, 4, s.color, false);
        Draw.textLeftMid(g, title, left + 13, y + 10, Theme.bold(12), Theme.TEXT);
    }

    private void tooltip(Ui ui, int i) {
        Snapshot s = points.get(i);
        List<String> lines = new ArrayList<>();
        lines.add(i == 0 ? "Before the first node" : "Node " + i + "  ·  act " + s.act() + ", floor " + s.floor() + "  ·  " + MetaUi.clock(s.seconds()));
        lines.add("");
        lines.add("HP  " + s.hp() + " / " + s.maxHp());
        lines.add("Gold  " + MetaUi.exact(s.gold()));
        lines.add("Damage  " + grown(Series.DAMAGE, i));
        lines.add("Kills  " + grown(Series.KILLS, i));
        lines.add("Leaks  " + grown(Series.LEAKS, i));
        lines.add("Relics  " + grown(Series.RELICS, i));
        lines.add("Towers  " + s.towers());
        ui.tooltip(s.label(), lines);
    }

    private String grown(Series s, int i) {
        double now = s.total(points.get(i)), before = i == 0 ? now : s.total(points.get(i - 1));
        return MetaUi.exact((long) now) + (now > before ? "  (+" + MetaUi.exact((long) (now - before)) + ")" : "");
    }

    private static void mark(Graphics2D g, Marker m, double cx, double cy, double r, Color c, boolean ring) {
        if (ring) Draw.circle(g, cx, cy, r + 2, SURFACE);
        Path2D p = new Path2D.Double();
        switch (m) {
            case CIRCLE -> Draw.circle(g, cx, cy, r, c);
            case SQUARE -> Pix.box(g, cx - r * 0.9, cy - r * 0.9, r * 1.8, r * 1.8, c);
            case CROSS -> {
                Draw.line(g, cx - r * 0.8, cy - r * 0.8, cx + r * 0.8, cy + r * 0.8, c, 2.5);
                Draw.line(g, cx + r * 0.8, cy - r * 0.8, cx - r * 0.8, cy + r * 0.8, c, 2.5);
            }
            default -> {
                int n = m == Marker.DIAMOND ? 4 : m == Marker.TRIANGLE ? 3 : 6;
                for (int i = 0; i < n; i++) {
                    double a = -Math.PI / 2 + i * Math.PI * 2 / n;
                    if (i == 0) p.moveTo(cx + Math.cos(a) * r * 1.2, cy + Math.sin(a) * r * 1.2);
                    else p.lineTo(cx + Math.cos(a) * r * 1.2, cy + Math.sin(a) * r * 1.2);
                }
                p.closePath();
                g.setColor(c);
                g.fill(p);
            }
        }
    }
}
