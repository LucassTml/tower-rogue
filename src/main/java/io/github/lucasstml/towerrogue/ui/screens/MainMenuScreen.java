package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.meta.Profile;
import io.github.lucasstml.towerrogue.run.RunState;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Icons;
import io.github.lucasstml.towerrogue.ui.Screen;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;
import io.github.lucasstml.towerrogue.update.Updater;
import io.github.lucasstml.towerrogue.update.Version;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

/** Title screen over a small animated siege. */
public final class MainMenuScreen implements Screen {
    private static final double W = 380, X = 640 - W / 2;

    private final App app;
    private MenuBackdrop backdrop;
    private RunState saved;
    private double time;

    public MainMenuScreen(App app) {
        this.app = app;
    }

    @Override
    public void enter() {
        saved = app.saves.hasRun() ? app.saves.loadRun() : null;
        backdrop = new MenuBackdrop(app);
    }

    @Override
    public void update(double dt) {
        time += dt;
        if (backdrop != null) backdrop.update(dt);
    }

    @Override
    public void render(Graphics2D g, Ui ui, double frameDt) {
        app.textInputActive = false;
        Widgets.background(g, time, Theme.GOLD);
        if (backdrop != null) backdrop.render(g);

        Draw.shadowText(g, "TWICE CURSED", 640, 84, Theme.title(78), Theme.GOLD);
        Draw.textCentered(g, "a roguelike tower defense", 640, 138, Theme.font(20), Theme.TEXT_DIM);

        double y = 176;
        boolean enter = ui.in.keyPressed(KeyEvent.VK_ENTER);
        if (saved != null) {
            String hero = app.content.hasCharacter(saved.character) ? app.content.character(saved.character).name() : "your hero";
            boolean go = ui.button("Continue as " + hero, X, y, W, 62, true, Ui.Style.PRIMARY, Theme.bold(19));
            if (app.content.hasCharacter(saved.character)) Pix.hero(g, app.content.character(saved.character), X + 40, y + 28, 48, time, false);
            y += 70;
            Draw.textCentered(g, "Act " + saved.act + "  ·  " + saved.hp + "/" + saved.maxHp + " HP  ·  " + saved.gold + " gold"
                    + (saved.ascension > 0 ? "  ·  Ascension " + saved.ascension : ""), 640, y + 4, Theme.font(14), Theme.TEXT_DIM);
            y += 18;
            if ((go || enter) && !app.continueRun()) saved = null;
        }
        if (ui.button("New run", X, y, W, 54, true, saved == null ? Ui.Style.PRIMARY : Ui.Style.NORMAL, Theme.bold(19)) || (enter && saved == null)) {
            app.toCharacterSelect();
        }
        y += 66;

        int earned = 0, total = app.content.achievements().size();
        for (var a : app.content.achievements()) if (app.profile.achievements.contains(a.id())) earned++;
        if (entry(g, ui, 0, y, "Collection", "book")) app.toCollection();
        if (entry(g, ui, 1, y, "Achievements " + earned + "/" + total, "trophy")) app.toAchievements();
        if (entry(g, ui, 0, y + 50, "Sanctum", "essence")) app.toSanctum();
        if (entry(g, ui, 1, y + 50, "Settings", "gear")) app.openSettings();
        if (entry(g, ui, 0, y + 100, "How to play [H]", "question")) app.toggleHelp();
        if (entry(g, ui, 1, y + 100, "Quit", "door")) app.quit();

        Profile p = app.profile;
        Icons.essence(g, 34, 30, 22);
        Draw.textLeftMid(g, MetaUi.exact(p.essence), 52, 31, Theme.bold(16), MetaUi.ESSENCE);
        if (p.runs > 0) {
            Draw.text(g, p.runs + (p.runs == 1 ? " run, " : " runs, ") + p.wins + (p.wins == 1 ? " win" : " wins"), 24, 66, Theme.font(13), Theme.TEXT_DIM);
            Draw.text(g, "Best: " + p.bestFloor + " floors", 24, 86, Theme.font(13), Theme.TEXT_DIM);
            if (p.maxAscension > 0) Draw.text(g, "Ascension " + p.maxAscension + " open", 24, 106, Theme.font(13), Theme.TEXT_DIM);
        }
        Draw.textRight(g, "Alpha v" + Version.current().shortLabel(), 1268, 708, Theme.bold(14), Theme.TEXT_DIM);
        update(g, ui);
    }

    /** The new version, if there is one. Nothing is fetched or installed without a click here. */
    private void update(Graphics2D g, Ui ui) {
        Updater.Status u = app.updater.status();
        double w = 300, x = 1260 - w, y = 44;
        String line = u.text();
        switch (u.state()) {
            case AVAILABLE -> {
                if (ui.button(u.page() ? "Open the download page" : u.title(), x, y, w, 40, true, Ui.Style.PRIMARY)) {
                    if (u.page()) app.updater.openPage();
                    else app.updater.update();
                }
                if (line == null) line = "Your saves stay, and are backed up first.";
            }
            case WORKING -> {
                double share = u.progress() >= 0 ? u.progress() : 0.5 - 0.5 * Math.cos(time * 2);
                Draw.bar(g, x, y + 12, w, 18, share, Theme.GOLD, Theme.BORDER);
                if (u.progress() >= 0) line = line + "  ·  " + (int) (u.progress() * 100) + "%";
            }
            case READY -> {
                if (ui.button("Restart to finish the update", x, y, w, 40, true, Ui.Style.PRIMARY)) {
                    app.saveProfile();
                    if (app.updater.restart()) app.quit();
                }
                if (line == null) line = "Or play on: it is installed when you close the game.";
            }
            case IDLE, CURRENT -> y -= 48;
            case OFF, CHECKING, UNKNOWN -> {
                return;
            }
        }
        if (line == null) return;
        y += 58;
        for (String part : Draw.wrap(g, line, Theme.font(13), w)) {
            Draw.textRight(g, part, 1260, y, Theme.font(13), Theme.TEXT_DIM);
            y += 18;
        }
    }

    private static boolean entry(Graphics2D g, Ui ui, int column, double y, String label, String icon) {
        double w = 218, x = 640 - w - 5 + column * (w + 10);
        boolean hit = ui.button("    " + label, x, y, w, 42, true, Ui.Style.GHOST, Theme.bold(15));
        Icons.sprite(g, icon, x + 24, y + 19, 24);
        return hit;
    }
}
