package io.github.lucasstml.towerrogue.ui.debug;

import io.github.lucasstml.towerrogue.content.AchievementDef;
import io.github.lucasstml.towerrogue.meta.Achievements;
import io.github.lucasstml.towerrogue.run.RunState;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import static io.github.lucasstml.towerrogue.ui.debug.DevPanel.*;

/** Dev panel tab: every achievement (hidden ones too) with its exact conditions, progress and Grant/Revoke. */
final class AchievementsTab {
    private final DevScroll scroll = new DevScroll();
    private int filter;

    void render(Graphics2D g, Ui ui, App app) {
        double x = X + 24, y = TOP + 10;
        String[] filters = {"All", "Locked", "Earned", "Hidden"};
        for (int i = 0; i < filters.length; i++) {
            if (btn(ui, filters[i], x + i * 96, y, 90, true, i == filter ? Ui.Style.PRIMARY : Ui.Style.GHOST)) {
                filter = i;
                scroll.reset();
            }
        }
        if (btn(ui, "Grant all", x + 400, y, 110, true)) for (AchievementDef a : app.content.achievements()) DevActions.grant(app, a);
        note(g, "Earned while dev mode is on still counts. Revoke keeps the essence.", x + 524, y + 17);
        RunState run = app.run() != null ? app.run().state() : null;
        List<AchievementDef> list = new ArrayList<>();
        for (AchievementDef a : app.content.achievements()) {
            boolean has = app.profile.achievements.contains(a.id());
            if (filter == 1 && has || filter == 2 && !has || filter == 3 && !a.hidden()) continue;
            list.add(a);
        }
        double top = y + 34, h = BOTTOM - top, w = W - 48, rh = 46;
        double start = scroll.begin(g, ui, x, top, w, h, list.size() * rh);
        boolean inside = ui.hover(x, top, w, h);
        for (int i = 0; i < list.size(); i++) {
            AchievementDef a = list.get(i);
            double ry = start + i * rh;
            if (!scroll.visible(ry, rh)) continue;
            boolean has = app.profile.achievements.contains(a.id());
            Draw.fillRound(g, x, ry, w - 10, rh - 4, 6, has ? Theme.alpha(Theme.GOLD, 0.12) : new Color(0, 0, 0, 70));
            String title = a.name() + (a.hidden() ? "  [hidden]" : "") + "  · " + a.category() + (a.character() != null ? " · " + a.character() : "")
                    + (a.won() ? " · on a won run" : "");
            Draw.text(g, Draw.ellipsize(g, title, LABEL, 440), x + 10, ry + 17, LABEL, has ? Theme.GOLD : a.hidden() ? Theme.BOSS : Theme.TEXT);
            Draw.text(g, Draw.ellipsize(g, a.description() + (a.hint().isEmpty() ? "" : "  (hint: " + a.hint() + ")"), SMALL, w - 590), x + 460, ry + 17, SMALL, Theme.TEXT_DIM);
            List<String> cs = new ArrayList<>();
            for (AchievementDef.Condition c : a.conditions()) {
                long now;
                try {
                    now = Achievements.value(app.content, app.profile, run, c, false);
                } catch (RuntimeException e) {
                    now = 0;
                }
                String range = c.max() == Long.MAX_VALUE ? ">= " + c.min() : c.min() == Long.MIN_VALUE ? "<= " + c.max() : c.min() + ".." + c.max();
                cs.add(c.scope() + " " + c.stat() + " " + range + " (now " + now + ")");
            }
            String cond = (cs.isEmpty() ? "no conditions" : String.join(" and ", cs))
                    + (a.unlocks().isEmpty() ? "" : "  -> " + String.join(", ", a.unlocks())) + (a.essence() > 0 ? "  +" + a.essence() + " essence" : "");
            Draw.text(g, Draw.ellipsize(g, cond, SMALL, w - 140), x + 10, ry + 35, SMALL, Theme.TEXT_FAINT);
            if (has) {
                if (btn(ui, "Revoke", x + w - 110, ry + 9, 90, inside, Ui.Style.GHOST)) DevActions.revoke(app, a);
            } else if (btn(ui, "Grant", x + w - 110, ry + 9, 90, inside, Ui.Style.PRIMARY)) {
                DevActions.grant(app, a);
            }
            if (inside && ui.hover(x, ry, w - 120, rh - 4)) {
                List<String> tip = new ArrayList<>(List.of(a.description()));
                if (!a.hint().isEmpty()) tip.add("Hint: " + a.hint());
                tip.addAll(cs);
                if (!a.unlocks().isEmpty()) tip.add("Unlocks: " + String.join(", ", a.unlocks()));
                ui.tooltip(a.name(), tip);
            }
        }
        scroll.end(g);
    }
}
