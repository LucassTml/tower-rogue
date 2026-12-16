package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.run.Blueprint;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;

/** Modal "choose a blueprint to upgrade" overlay used by the forge (shop and campfire). */
final class BlueprintPicker {
    private static final int PER_ROW = 6, PAGE = PER_ROW * 2;

    private boolean open;
    private int page;

    void open() {
        open = true;
        page = 0;
    }

    void close() {
        open = false;
    }

    boolean isOpen() {
        return open;
    }

    /** @return the tower id the player picked this frame, or null */
    String render(Graphics2D g, Ui ui, App app, String title) {
        if (!open) return null;
        g.setColor(new Color(5, 6, 10, 190));
        g.fillRect(0, 0, 1280, 720);
        Draw.shadowText(g, title, 640, 62, Theme.title(30), Theme.GOLD);
        Draw.textCentered(g, "Upgrades are permanent for this run: +25% damage and stronger effects per tier.", 640, 96,
                Theme.font(14), Theme.TEXT_DIM);
        List<Blueprint> list = app.run().state().upgradeableBlueprints();
        double w = 194, h = 254, gap = 14;
        int pages = Math.max(1, (list.size() + PAGE - 1) / PAGE);
        page = Math.min(page, pages - 1);
        String picked = null;
        int from = page * PAGE, n = Math.min(PAGE, list.size() - from);
        for (int i = 0; i < n; i++) {
            Blueprint b = list.get(from + i);
            TowerDef def = app.content.tower(b.towerId);
            int row = i / PER_ROW, col = i % PER_ROW;
            int inRow = Math.min(PER_ROW, n - row * PER_ROW);
            double x = 640 - (inRow * w + (inRow - 1) * gap) / 2 + col * (w + gap);
            double y = (n <= PER_ROW ? 230 : 122) + row * (h + gap);
            Widgets.towerCard(g, ui, app, def, b.tier + 1, "TO" + Blueprint.tierName(b.tier + 1), x, y, w, h, false);
            if (ui.clicked(x, y, w, h)) picked = b.towerId;
        }
        if (pages > 1) {
            if (ui.button("<", 480, 662, 44, 42, true)) page = (page + pages - 1) % pages;
            if (ui.button(">", 756, 662, 44, 42, true)) page = (page + 1) % pages;
            Draw.textCentered(g, (page + 1) + "/" + pages, 830, 683, Theme.bold(14), Theme.TEXT_DIM);
        }
        if (list.isEmpty()) Draw.textCentered(g, "Every blueprint is fully upgraded.", 640, 300, Theme.bold(18), Theme.TEXT_DIM);
        if (ui.button("Cancel", 640 - 90, 662, 180, 42, true) || ui.in.keyPressed(KeyEvent.VK_ESCAPE)) open = false;
        if (picked != null) open = false;
        return picked;
    }
}
