package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.content.PathDef;
import io.github.lucasstml.towerrogue.run.Paths;
import io.github.lucasstml.towerrogue.run.RunController;
import io.github.lucasstml.towerrogue.run.RunState;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Screen;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/** After a boss: the doors into the path acts (run/Paths), shut ones saying what opens them, or walk away as a winner. */
public final class CrossroadsScreen implements Screen {
    private final App app;
    private final RunController run;
    private double time;

    public CrossroadsScreen(App app) {
        this.app = app;
        this.run = app.run();
    }

    @Override
    public void update(double dt) {
        time += dt;
    }

    @Override
    public void render(Graphics2D g, Ui ui, double frameDt) {
        RunState s = run.state();
        Widgets.background(g, time, new Color(0xC0304A));
        Widgets.runHud(g, ui, app, "The Crossroads");
        Draw.shadowText(g, s.act == 4 ? "The Crossroads" : "The Edge of the Page", 640, 84, Theme.title(38), Theme.TEXT);
        Draw.textCentered(g, "The boss is dead. The road does not end here, unless you want it to.", 640, 120, Theme.font(16), Theme.TEXT_DIM);

        List<String> open = run.openDoors();
        int n = s.doors.size();
        double w = 270, gap = 26, x = 640 - (n * w + (n - 1) * gap) / 2;
        for (String id : s.doors) {
            door(g, ui, app.content.paths().door(id), open.contains(id), x, 150, w, 440);
            x += w + gap;
        }
        if (Paths.keyHunt(app.content, s)) {
            Draw.text(g, "Key halves", 40, 640, Theme.bold(15), Theme.TEXT);
            PathArt.keys(g, 92, 672, 4, s.keys);
            if (ui.hover(40, 620, 120, 70)) {
                ui.tooltip("Key halves " + s.keys.size() + "/2", List.of("One is carried by the Gatekeeper, a rare elite.",
                        "The other waits behind a Locked Door, a rare event."));
            }
        }
        String leave = open.isEmpty() ? "Leave in triumph" : "Walk away (win the run)";
        if (ui.button(leave, 500, 630, 280, 50, true, open.isEmpty() ? Ui.Style.PRIMARY : Ui.Style.GHOST, Theme.bold(17))) {
            run.chooseDoor(Paths.LEAVE);
            app.showRunPhase();
        }
    }

    private void door(Graphics2D g, Ui ui, PathDef.Door d, boolean open, double x, double y, double w, double h) {
        boolean hover = open && ui.hover(x, y, w, h);
        Draw.panel(g, x, y, w, h, hover ? Theme.PANEL_LIGHT : Theme.PANEL, hover ? Theme.rgb(d.color()) : Theme.BORDER);
        PathArt.door(g, x + w / 2, y + 214, 9, d.color(), open, time);
        Draw.shadowText(g, d.name(), x + w / 2, y + 240, Theme.title(22), open ? Theme.rgb(d.color()) : Theme.TEXT_FAINT);
        double ty = y + 266;
        ty += Draw.paragraph(g, d.text(), x + 16, ty, w - 32, Theme.font(13), open ? Theme.TEXT : Theme.TEXT_FAINT, 17) + 8;
        if (open) {
            ActDef biome = app.content.biome(d.biome());
            Draw.text(g, "Act " + d.act() + ": " + biome.name(), x + 16, ty + 4, Theme.bold(14), Theme.GOLD);
            Draw.textCentered(g, hover ? "Click to go through" : "Open", x + w / 2, y + h - 22, Theme.bold(15), hover ? Theme.GOLD : Theme.GOOD);
            if (ui.clicked(x, y, w, h) && run.chooseDoor(d.id())) app.showRunPhase();
        } else {
            List<String> lines = new ArrayList<>();
            boolean known = Paths.known(run.state(), d);
            lines.add(known && d.keys() ? "Needs both key halves (you hold " + run.state().keys.size() + "/2)." : d.locked());
            Draw.text(g, "Locked", x + 16, ty + 4, Theme.bold(14), Theme.BAD);
            Draw.paragraph(g, lines.get(0), x + 16, ty + 24, w - 32, Theme.font(13), Theme.TEXT_DIM, 17);
        }
    }
}
