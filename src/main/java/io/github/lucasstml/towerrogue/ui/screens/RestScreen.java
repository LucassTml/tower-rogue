package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.run.RunController;
import io.github.lucasstml.towerrogue.run.RunState;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Icons;
import io.github.lucasstml.towerrogue.ui.Particles;
import io.github.lucasstml.towerrogue.ui.Screen;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

/** Campfire: heal or permanently upgrade a blueprint. */
public final class RestScreen implements Screen {
    private static final List<String> CAST = List.of("ui/campfire_l@0.5,0.6*4!", "heroes/$hero@0.385,0.62*4");

    private final App app;
    private final RunController run;
    private final BlueprintPicker picker = new BlueprintPicker();
    private final Particles embers = new Particles();
    private double time;
    private double emberTimer;
    private Scenery camp;

    public RestScreen(App app) {
        this.app = app;
        this.run = app.run();
    }

    @Override
    public void update(double dt) {
        time += dt;
        emberTimer -= dt;
        if (emberTimer <= 0) {
            emberTimer = 0.08;
            embers.mote(640 + (Math.random() - 0.5) * 50, 400, (Math.random() - 0.5) * 40, -90 - Math.random() * 60, -30, 2 + Math.random() * 3, new Color(Math.random() < 0.5 ? 0xFFB03C : 0xE8662A), 1.4, 0);
        }
        embers.update(dt);
    }

    @Override
    public void render(Graphics2D g, Ui ui, double frameDt) {
        RunState s = run.state();
        if (camp == null) camp = new Scenery(run.biome(), 1280, 676, 0.5, 0xE8662A, s.seed + s.currentNode);
        camp.draw(g, 0, 44, time, app.content.character(s.character), CAST);
        ui.setBlocked(picker.isOpen());
        Widgets.runHud(g, ui, app, "Campfire");

        embers.render(g);
        Draw.shadowText(g, "The fire crackles. You have time for one thing.", 640, 108, Theme.title(22), Theme.TEXT);

        int heal = Math.min(run.restHealAmount(), s.maxHp - s.hp);
        boolean healthy = heal <= 0;
        double w = 310, h = 170, y = 506;
        double x1 = 640 - w - 20, x2 = 640 + 20;
        if (option(g, ui, x1, y, w, h, healthy ? "Stargaze" : "Rest",
                healthy ? "Full health: just enjoy the fire and move on" : "Heal " + heal + " HP (" + s.hp + " to " + (s.hp + heal) + ")", Theme.HP, true)) {
            run.rest();
            app.showRunPhase();
        }
        boolean canForge = !s.upgradeableBlueprints().isEmpty();
        if (option(g, ui, x2, y, w, h, "Forge", canForge ? "Permanently upgrade one blueprint" : "Every blueprint is maxed", Theme.GOLD, canForge)) {
            picker.open();
        }
        ui.setBlocked(false);

        String picked = picker.render(g, ui, app, "Forge: choose a blueprint");
        if (picked != null && run.restForge(picked)) app.showRunPhase();
    }

    private boolean option(Graphics2D g, Ui ui, double x, double y, double w, double h, String title, String desc,
                           Color c, boolean enabled) {
        boolean hover = enabled && ui.hover(x, y, w, h);
        Draw.panel(g, x, y + (hover ? -6 : 0), w, h, hover ? Theme.PANEL_LIGHT : Theme.PANEL, enabled ? c : Theme.BORDER);
        double oy = hover ? -6 : 0;
        if (!title.equals("Forge")) Icons.heart(g, x + w / 2, y + oy + 52, 54, c);
        else Icons.sword(g, x + w / 2, y + oy + 52, 54, c);
        Draw.textCentered(g, title, x + w / 2, y + oy + 104, Theme.title(24), enabled ? Theme.TEXT : Theme.TEXT_FAINT);
        Draw.textCentered(g, desc, x + w / 2, y + oy + 136, Theme.font(14), enabled ? Theme.TEXT_DIM : Theme.TEXT_FAINT);
        return enabled && ui.clicked(x, y, w, h);
    }
}
