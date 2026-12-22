package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Screen;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Graphics2D;

/**
 * The two read-only views every run menu can open: the run map (view only) and the Collection. A view
 * covers the screen and returns to it on Back, so the screen underneath (a battle too) keeps its state.
 *
 * <p>Use: {@code if (views.cover(g, ui, dt)) return;} first where the menu is drawn, and
 * {@code views.viewButtons(...)} inside the menu.
 */
public final class RunMenu {
    private final App app;
    private Screen viewer;
    

    public RunMenu(App app) {
        this.app = app;
    }

    /** True while a view is up. */
    public boolean isOpen() {
        return viewer != null;
    }

    /** Draws the open view over the whole frame; true when it did (the caller draws nothing else). */
    public boolean cover(Graphics2D g, Ui ui, double frameDt) {
        return cover(g, ui, frameDt, false);
    }

    /** As above, for callers that read Escape themselves (App's menu clears keys): {@code escape} closes the view. */
    public boolean cover(Graphics2D g, Ui ui, double frameDt, boolean escape) {
        if (viewer == null) return false;
        if (escape) {
            closeView();
            return true;
        }
        Screen v = viewer;
        v.update(frameDt);
        ui.setBlocked(false);
        v.render(g, ui, frameDt);
        return true;
    }

    public void openMap() {
        show(new RunMapScreen(app, this::closeView));
    }

    public void openCollection() {
        show(new CollectionScreen(app).readOnly(this::closeView));
    }

    private void show(Screen s) {
        s.enter();
        viewer = s;
    }

    private void closeView() {
        viewer = null;
    }

    /** "Run map" and "Collection" side by side, for any run menu. */
    public void viewButtons(Ui ui, double x, double y, double w, double h) {
        double half = (w - 10) / 2;
        if (ui.button("Run map", x, y, half, h, true)) openMap();
        if (ui.button("Collection", x + half + 10, y, half, h, true)) openCollection();
    }
}
