package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.meta.Profile;
import io.github.lucasstml.towerrogue.run.RunState;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Screen;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

/** Match history: every recent run of this profile, with what it held and its timeline. */
public final class HistoryScreen implements Screen {
    private static final double LX = 30, LY = 64, LW = 452, LH = 640, DX = 494, DW = 756;

    private final App app;
    private final Scroll scroll = new Scroll();
    private int selected;
    private boolean winsOnly;
    private RunChart chart;
    private int chartFor = -1;
    private double time;

    public HistoryScreen(App app, Profile.HistoryEntry first) {
        this.app = app;
        int i = first == null ? 0 : app.profile.history.indexOf(first);
        selected = Math.max(0, i);
    }

    @Override
    public void update(double dt) {
        time += dt;
    }

    private List<Profile.HistoryEntry> runs() {
        List<Profile.HistoryEntry> all = app.profile.history;
        return winsOnly ? all.stream().filter(Profile.HistoryEntry::won).toList() : all;
    }

    @Override
    public void render(Graphics2D g, Ui ui, double frameDt) {
        Widgets.background(g, time, Theme.GOLD);
        boolean leave = MetaUi.header(g, ui, app, "Match history", Theme.GOLD);
        List<Profile.HistoryEntry> runs = runs();
        list(g, ui, runs);
        if (runs.isEmpty()) {
            Draw.panel(g, DX, LY, DW, LH);
            Draw.textCentered(g, winsOnly ? "No wins yet on this profile." : "Finish a run and it shows up here.", DX + DW / 2, LY + LH / 2, Theme.font(16), Theme.TEXT_DIM);
        } else {
            selected = Math.min(selected, runs.size() - 1);
            detail(g, ui, runs.get(selected));
        }
        if (leave) app.toMainMenu();
    }

    // ================================================================== list

    private void list(Graphics2D g, Ui ui, List<Profile.HistoryEntry> runs) {
        Draw.panel(g, LX, LY, LW, LH);
        Profile p = app.profile;
        Draw.text(g, p.runs + (p.runs == 1 ? " run, " : " runs, ") + p.wins + (p.wins == 1 ? " win" : " wins"), LX + 16, LY + 28, Theme.bold(15), Theme.TEXT);
        if (ui.button(winsOnly ? "Wins only" : "All runs", LX + LW - 130, LY + 10, 114, 28, true, winsOnly ? Ui.Style.PRIMARY : Ui.Style.GHOST, Theme.bold(13))) {
            winsOnly = !winsOnly;
            selected = 0;
            scroll.reset();
        }
        boolean blocked = MetaUi.blocked(ui);
        double rh = 52, y = scroll.begin(g, ui, LX + 8, LY + 46, LW - 14, LH - 56, runs.size() * rh);
        for (int i = 0; i < runs.size(); i++, y += rh) {
            if (!scroll.visible(y, rh)) continue;
            Profile.HistoryEntry e = runs.get(i);
            double x = LX + 12, w = LW - 40, h = rh - 5, cy = y + h / 2;
            boolean hover = ui.hover(x, y, w, h), on = i == selected;
            Color fill = on ? Theme.alpha(Theme.GOLD, 0.22) : e.won() ? Theme.alpha(Theme.GOLD, 0.09) : new Color(0, 0, 0, hover ? 120 : 80);
            Draw.fillRound(g, x, y, w, h, 8, fill);
            if (on) Draw.strokeRound(g, x + 0.5, y + 0.5, w - 1, h - 1, 8, Theme.GOLD, 1.5);
            if (app.content.hasCharacter(e.character())) Pix.hero(g, app.content.character(e.character()), x + 24, cy, 34, 0, false);
            Draw.text(g, Draw.ellipsize(g, hero(e), Theme.bold(14), 190), x + 48, cy - 3, Theme.bold(14), Theme.TEXT);
            Draw.text(g, e.date() + (e.dev() ? "  ·  dev" : ""), x + 48, cy + 15, Theme.font(12), Theme.TEXT_FAINT);
            Draw.textRight(g, result(e), x + w - 12, cy - 3, Theme.bold(14), e.won() ? Theme.GOLD : Theme.TEXT_DIM);
            Draw.textRight(g, DifficultyBar.name(app, e.difficulty()), x + w - 12, cy + 15, Theme.font(12), DifficultyBar.color(e.difficulty()));
            if (hover && ui.in.clicked()) {
                ui.in.consumeClick();
                selected = i;
            }
        }
        scroll.end(g, ui, blocked);
    }

    private String hero(Profile.HistoryEntry e) {
        return app.content.hasCharacter(e.character()) ? Pix.heroName(app.content.character(e.character())) : "Unknown hero";
    }

    private static String result(Profile.HistoryEntry e) {
        return e.won() ? "Victory" : "Fell in act " + e.act();
    }

    // ================================================================== detail

    private void detail(Graphics2D g, Ui ui, Profile.HistoryEntry e) {
        Content c = app.content;
        Draw.panel(g, DX, LY, DW, LH);
        double x = DX + 20, y = LY + 16;
        if (c.hasCharacter(e.character())) Pix.hero(g, c.character(e.character()), x + 30, y + 32, 60, time, false);
        Draw.text(g, Draw.ellipsize(g, hero(e), Theme.bold(20), 380), x + 74, y + 26, Theme.bold(20), Theme.TEXT);
        Draw.text(g, result(e) + "  ·  " + DifficultyBar.name(app, e.difficulty()) + "  ·  " + e.date(), x + 74, y + 50, Theme.font(14),
                e.won() ? Theme.GOLD : Theme.TEXT_DIM);
        Draw.textRight(g, "Seed " + e.seed(), DX + DW - 20, y + 26, Theme.font(13), Theme.TEXT_FAINT);
        String plus = "+" + e.essence() + " Essence";
        Draw.textRight(g, plus, DX + DW - 20, y + 50, Theme.bold(14), MetaUi.ESSENCE);

        Profile.RunDetail d = e.detail();
        String[][] stats = {
                {"Act reached", String.valueOf(e.act()) + (d != null ? " of " + d.finalAct() : "")},
                {"Floors", String.valueOf(e.floors())},
                {"Battle time", MetaUi.clock(e.seconds())},
                {"Kills", MetaUi.exact(e.kills())},
                {"Damage", MetaUi.exact(e.damage())},
                {"Leaks", d == null ? "-" : MetaUi.exact(d.leaks())},
                {"Bosses", d == null ? "-" : MetaUi.exact(d.bosses())},
                {"Relics", d == null ? "-" : String.valueOf(d.relics().size())}};
        double sy = y + 74, cw = (DW - 40) / 4.0;
        for (int i = 0; i < stats.length; i++) {
            double sx = x + i % 4 * cw, ry = sy + i / 4 * 44;
            Draw.fillRound(g, sx, ry, cw - 8, 38, 6, new Color(0, 0, 0, 70));
            Draw.text(g, stats[i][0], sx + 10, ry + 15, Theme.font(12), Theme.TEXT_FAINT);
            Draw.text(g, stats[i][1], sx + 10, ry + 32, Theme.bold(15), Theme.TEXT);
        }
        double iy = sy + 96;
        if (d == null) {
            Draw.textCentered(g, "This run was recorded before the match history kept details.", DX + DW / 2, iy + 60, Theme.font(14), Theme.TEXT_DIM);
            return;
        }
        if (!d.ending().isEmpty()) {
            String ending = c.paths().endings().stream().filter(en -> en.id().equals(d.ending())).map(en -> en.title()).findFirst().orElse(MetaUi.fromId(d.ending()));
            Draw.textRight(g, "Ending: " + ending, DX + DW - 20, y + 70, Theme.font(13), Theme.BOSS);
        }
        iy = items(g, ui, "Relics", d.relics(), x, iy);
        iy = items(g, ui, "Towers", d.towers(), x, iy);
        iy = items(g, ui, "Powers", d.powers(), x, iy);
        double ch = LY + LH - 12 - iy;
        if (d.timeline().size() < 2 || ch < 120) return;
        int index = app.profile.history.indexOf(e);
        if (chart == null || chartFor != index) {
            RunState stub = new RunState(0);
            stub.timeline.addAll(d.timeline());
            stub.biomes.addAll(d.biomes());
            chart = new RunChart(c, stub);
            chartFor = index;
        }
        chart.render(g, ui, DX + 10, iy, DW - 20, ch);
    }

    /** One labelled row of item icons with tooltips; returns the y below it. */
    private double items(Graphics2D g, Ui ui, String label, List<String> ids, double x, double y) {
        Draw.text(g, label + " (" + ids.size() + ")", x, y + 14, Theme.bold(13), Theme.TEXT_DIM);
        if (ids.isEmpty()) {
            Draw.text(g, "none", x + 110, y + 14, Theme.font(13), Theme.TEXT_FAINT);
            return y + 26;
        }
        double size = 30, step = 33, room = DW - 150;
        int perRow = (int) (room / step), rows = (ids.size() + perRow - 1) / perRow;
        Content c = app.content;
        for (int i = 0; i < ids.size(); i++) {
            double cx = x + 110 + i % perRow * step + size / 2, cy = y + 8 + i / perRow * step;
            String id = ids.get(i);
            Pix.item(g, c, id, cx, cy, size, time, false);
            if (!ui.hover(cx - size / 2, cy - size / 2, size, size)) continue;
            if (c.hasRelic(id)) Widgets.relicTooltip(ui, c.relic(id));
            else if (c.hasTower(id)) Widgets.towerTooltip(ui, c, c.tower(id), 0);
            else if (c.hasPower(id)) LoadoutScreen.powerTooltip(ui, c.power(id));
        }
        return y + Math.max(1, rows) * step + 6;
    }
}
