package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.AchievementDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.meta.Achievements;
import io.github.lucasstml.towerrogue.run.RunState;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Icons;
import io.github.lucasstml.towerrogue.ui.Screen;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Every goal by category, with progress, rewards and secrets shown as ???. */
public final class AchievementsScreen implements Screen {
    private static final double X = 30, Y = 152, W = 1220, H = 552, ROW = 96;

    private final App app;
    private final List<String> categories = new ArrayList<>();
    private final Scroll scroll = new Scroll();
    private int tab;
    private boolean openOnly;
    private RunState saved;
    private double time;

    public AchievementsScreen(App app) {
        this.app = app;
        Set<String> seen = new LinkedHashSet<>();
        for (AchievementDef a : app.content.achievements()) seen.add(a.category());
        categories.add("all");
        categories.addAll(seen);
    }

    /** A run waiting to be continued already counts towards lifetime goals. */
    @Override
    public void enter() {
        saved = app.saves.hasRun() ? app.saves.loadRun() : null;
    }

    @Override
    public void update(double dt) {
        time += dt;
    }

    private boolean has(AchievementDef a) {
        return app.profile.achievements.contains(a.id());
    }

    @Override
    public void render(Graphics2D g, Ui ui, double frameDt) {
        Widgets.background(g, time, Theme.GOLD);
        boolean leave = MetaUi.header(g, ui, app, "Achievements", Theme.GOLD);
        Content c = app.content;

        int total = c.achievements().size(), done = 0;
        for (AchievementDef a : c.achievements()) if (has(a)) done++;
        double bw = 320;
        Pix.box(g, 640 - bw / 2, 68, bw, 14, new Color(0, 0, 0, 120));
        Pix.box(g, 640 - bw / 2, 68, total == 0 ? 0 : bw * done / total, 14, Theme.GOLD);
        Draw.textLeftMid(g, done + " / " + total, 640 + bw / 2 + 12, 75, Theme.bold(14), Theme.TEXT);

        List<String> labels = new ArrayList<>();
        for (String k : categories) {
            int n = 0, d = 0;
            for (AchievementDef a : c.achievements()) {
                if (!in(a, k)) continue;
                n++;
                if (has(a)) d++;
            }
            labels.add(MetaUi.fromId(k) + " " + d + "/" + n);
        }
        int old = tab;
        tab = MetaUi.tabs(g, ui, labels, tab, X, 102, W);
        if (ui.button(openOnly ? "Open goals only" : "Showing all", 1080, 58, 170, 32, true, openOnly ? Ui.Style.PRIMARY : Ui.Style.GHOST, Theme.bold(13))) {
            openOnly = !openOnly;
            scroll.reset();
        }
        if (tab != old) scroll.reset();

        List<AchievementDef> list = new ArrayList<>();
        for (AchievementDef a : c.achievements()) if (in(a, categories.get(tab)) && !(openOnly && has(a))) list.add(a);
        Draw.panel(g, X, Y, W, H);
        if (list.isEmpty()) {
            Draw.textCentered(g, openOnly ? "Nothing left to do here. Well played." : "Nothing here yet.", 640, Y + H / 2, Theme.bold(18), Theme.TEXT_DIM);
        }
        boolean blocked = MetaUi.blocked(ui);
        double top = scroll.begin(g, ui, X + 10, Y + 12, W - 18, H - 24, (list.size() + 1) / 2 * ROW), cw = (W - 46) / 2;
        for (int i = 0; i < list.size(); i++) {
            double y = top + i / 2 * ROW;
            if (scroll.visible(y, ROW)) card(g, ui, list.get(i), X + 14 + i % 2 * (cw + 8), y, cw, ROW - 8);
        }
        scroll.end(g, ui, blocked);
        if (leave) app.toMainMenu();
    }

    private static boolean in(AchievementDef a, String category) {
        return category.equals("all") || a.category().equals(category);
    }

    private void card(Graphics2D g, Ui ui, AchievementDef a, double x, double y, double w, double h) {
        boolean dev = app.settings.dev, done = has(a), secret = a.hidden() && !done && !dev;
        Draw.fillRound(g, x, y, w, h, 8, done ? Theme.alpha(Theme.GOLD, 0.13) : new Color(0, 0, 0, 90));
        if (done) Draw.strokeRound(g, x + 1, y + 1, w - 2, h - 2, 8, Theme.alpha(Theme.GOLD, 0.55), 2);
        Draw.fillRound(g, x + 10, y + 10, h - 20, h - 20, 6, done ? new Color(0, 0, 0, 110) : MetaUi.LOCKED);
        double ic = x + h / 2;
        if (secret) Draw.textCentered(g, "?", ic, y + h / 2, Theme.title(34), Theme.TEXT_DIM);
        else picture(g, a, ic, y + h / 2, h - 28, !done);

        double tx = x + h + 4, tw = w - h - 18;
        double goal = secret ? 0 : goal(a), have = goal > 0 ? progress(a) : 0;
        boolean grant = dev && !done;
        String title = secret ? "???" : a.hidden() && dev && !done ? a.name() + "  (hidden)" : a.name();
        Draw.text(g, Draw.ellipsize(g, title, Theme.bold(16), tw - (grant ? 90 : 30)), tx, y + 25, Theme.bold(16), done ? Theme.GOLD : Theme.TEXT);
        if (done) Icons.sprite(g, "check", x + w - 20, y + 19, 18);
        if (grant && ui.button("Grant", x + w - 82, y + 8, 72, 26, true, Ui.Style.PRIMARY, Theme.bold(13))) {
            io.github.lucasstml.towerrogue.ui.debug.DevActions.grant(app, a);
        }
        String what = secret ? (a.hint().isEmpty() ? "A secret. Play strangely and you may find it." : a.hint()) : a.description();
        Draw.text(g, Draw.ellipsize(g, what, Theme.font(13), tw), tx, y + 45, Theme.font(13), Theme.TEXT_DIM);

        String reward = secret ? "" : Pix.unlockList(app.content, a);
        double barW = 130;
        if (!done && goal > 0) {
            double by = y + h - 23;
            Pix.box(g, tx, by, barW, 12, new Color(0, 0, 0, 150));
            Pix.box(g, tx, by, barW * Math.min(1, have / goal), 12, Theme.rgb(0xC98500));
            String text = MetaUi.compact(Math.min(have, goal)) + " / " + MetaUi.compact(goal);
            Draw.textLeftMid(g, text, tx + barW + 8, by + 6, Theme.font(12), Theme.TEXT);
            double used = barW + 18 + Draw.width(g, text, Theme.font(12));
            if (!reward.isEmpty()) Draw.textLeftMid(g, Draw.ellipsize(g, "Reward: " + reward, Theme.font(13), tw - used), tx + used, by + 6, Theme.font(13), Theme.GOOD);
        } else if (!reward.isEmpty()) {
            Draw.textLeftMid(g, Draw.ellipsize(g, "Reward: " + reward, Theme.font(13), tw), tx, y + h - 17, Theme.font(13), Theme.GOOD);
        }
        if (!secret && ui.hover(x, y, w, h)) tooltip(ui, a, reward, done, have, goal);
    }

    private void tooltip(Ui ui, AchievementDef a, String reward, boolean done, double have, double goal) {
        List<String> lines = new ArrayList<>(List.of(a.description()));
        if (a.character() != null && app.content.hasCharacter(a.character())) lines.add("Only counts as " + Pix.heroName(app.content.character(a.character())) + ".");
        if (!done && goal > 0) lines.add("Progress: " + MetaUi.exact((long) have) + " of " + MetaUi.exact((long) goal));
        if (!reward.isEmpty()) lines.add("Reward: " + reward);
        ui.tooltip(a.name(), done ? Theme.GOLD : Theme.TEXT, lines);
    }

    /** The reward as a silhouette until it is earned. */
    private void picture(Graphics2D g, AchievementDef a, double cx, double cy, double box, boolean dark) {
        if (!dark) {
            Pix.achievement(g, app.content, a, cx, cy, box, time);
            return;
        }
        for (String id : a.unlocks()) if (Pix.item(g, app.content, id, cx, cy, box, 0, true)) return;
        Icons.lock(g, cx, cy, 34, Theme.TEXT_FAINT);
    }

    /** Lifetime goals can be filled bit by bit; everything else is all or nothing (0 = no bar). */
    private static double goal(AchievementDef a) {
        double sum = 0;
        for (AchievementDef.Condition c : a.conditions()) {
            if (!c.scope().equals("life") || c.max() != Long.MAX_VALUE) return 0;
            sum += Math.max(0, c.min());
        }
        return sum > 1 ? sum : 0;
    }

    private double progress(AchievementDef a) {
        double sum = 0;
        for (AchievementDef.Condition c : a.conditions()) {
            sum += Math.min(c.min(), Achievements.value(app.content, app.profile, saved, c, false));
        }
        return sum;
    }
}
