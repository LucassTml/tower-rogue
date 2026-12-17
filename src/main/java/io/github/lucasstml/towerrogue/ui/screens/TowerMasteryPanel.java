package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.SkinDef;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.meta.Profile;
import io.github.lucasstml.towerrogue.meta.TowerMastery;
import io.github.lucasstml.towerrogue.run.RunState;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/** "Tower mastery" tab of the run report: XP, level-ups and skins every tower earned in this run. */
final class TowerMasteryPanel {
    private static final double ROW = 78;

    /** @param skin best skin unlocked in this run, 0 for none */
    private record Row(TowerDef tower, long gained, long xp, int before, int after, int skin) {
    }

    private final Content content;
    private final List<Row> rows = new ArrayList<>();
    private final Scroll scroll = new Scroll();
    private int newSkins;

    TowerMasteryPanel(Content content, Profile profile, RunState run) {
        this.content = content;
        run.towerXp.forEach((id, gained) -> {
            if (gained <= 0 || !content.hasTower(id)) return;
            long xp = TowerMastery.xp(profile, id);
            int before = TowerMastery.level(xp - gained), after = TowerMastery.level(xp), skin = 0;
            for (int s = 1; s <= SkinDef.COUNT; s++) {
                if (before >= TowerMastery.skinLevel(s) || after < TowerMastery.skinLevel(s)) continue;
                skin = s;
                newSkins++;
            }
            rows.add(new Row(content.tower(id), gained, xp, before, after, skin));
        });
        rows.sort((a, b) -> a.skin() != b.skin() ? b.skin() - a.skin() : Long.compare(b.gained(), a.gained()));
    }

    int newSkins() {
        return newSkins;
    }

    void render(Graphics2D g, Ui ui, double x, double y, double w, double h) {
        Draw.panel(g, x, y, w, h);
        Draw.text(g, "Tower mastery", x + 18, y + 30, Theme.bold(17), Theme.TEXT);
        Draw.textRight(g, "Skins wait in the Collection, under Towers.", x + w - 22, y + 30, Theme.font(13), Theme.TEXT_FAINT);
        if (rows.isEmpty()) {
            Draw.text(g, "No tower earned XP: it takes a battle fought to the end.", x + 18, y + 64, Theme.font(14), Theme.TEXT_DIM);
            return;
        }
        boolean blocked = MetaUi.blocked(ui);
        double top = scroll.begin(g, ui, x + 8, y + 44, w - 14, h - 54, (rows.size() + 1) / 2 * ROW), cw = (w - 52) / 2;
        for (int i = 0; i < rows.size(); i++) {
            double ry = top + i / 2 * ROW;
            if (scroll.visible(ry, ROW)) row(g, ui, rows.get(i), x + 14 + i % 2 * (cw + 8), ry, cw, ROW - 8);
        }
        scroll.end(g, ui, blocked);
    }

    private void row(Graphics2D g, Ui ui, Row r, double x, double y, double w, double h) {
        boolean up = r.after() > r.before();
        Draw.fillRound(g, x, y, w, h, 8, r.skin() > 0 ? Theme.alpha(Theme.GOLD, 0.16) : new Color(0, 0, 0, 80));
        Widgets.towerWindow(g, r.tower(), x + 8, y + 5, 60, h - 10, 1, ui.time());
        TowerSkinsView.badge(g, r.after(), x + 62, y + h - 16, 12);
        double tx = x + 88, right = x + w - (r.skin() > 0 ? 70 : 16);
        String level = up ? "Level " + r.before() + " → " + r.after() : "Level " + r.after();
        String gain = "+" + MetaUi.exact(r.gained()) + " XP";
        double lw = Draw.width(g, level, Theme.bold(14)), gw = Draw.width(g, gain, Theme.bold(14));
        Draw.textRight(g, gain, right, y + 24, Theme.bold(14), Theme.TEXT);
        Draw.textRight(g, level, right - Math.max(80, gw) - 10, y + 24, Theme.bold(14), up ? Theme.GOOD : Theme.TEXT_DIM);
        Draw.text(g, Draw.ellipsize(g, r.tower().name(), Theme.bold(15), right - Math.max(80, gw) - lw - 24 - tx), tx, y + 24, Theme.bold(15), Theme.TEXT);
        TowerSkinsView.bar(g, tx, y + 32, right - tx, 12, r.xp(), r.gained());
        if (r.skin() > 0) {
            Draw.text(g, Draw.ellipsize(g, "New skin: " + content.skins(r.tower().id()).name(r.skin()), Theme.bold(13), right - tx), tx, y + 61, Theme.bold(13), Theme.GOLD);
            Pix.tower(g, r.tower(), r.skin(), x + w - 34, y + h / 2, 48, ui.time(), false);
        } else {
            String next = r.after() == TowerMastery.MAX_LEVEL ? "Highest mastery"
                    : MetaUi.exact(TowerMastery.xpFor(r.after() + 1) - r.xp()) + " XP to level " + (r.after() + 1);
            Draw.text(g, next, tx, y + 61, Theme.font(12), Theme.TEXT_FAINT);
        }
    }
}
