package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.AchievementDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.PerkDef;
import io.github.lucasstml.towerrogue.content.PowerDef;
import io.github.lucasstml.towerrogue.content.Rarity;
import io.github.lucasstml.towerrogue.content.RelicDef;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.core.Stats;
import io.github.lucasstml.towerrogue.meta.MetaProgression;
import io.github.lucasstml.towerrogue.meta.Profile;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Icons;
import io.github.lucasstml.towerrogue.ui.Screen;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Meta-progression hub: perks, relics and powers for sale, achievement rewards, lifetime records and recent runs. */
public final class SanctumScreen implements Screen {
    private static final double X = 30, Y = 108, W = 1220, H = 596;
    private static final String[] METRICS = {"Floors", "Kills", "Damage"};
    /** Perk groups in page order: id, title, hint. */
    private static final String[][] GROUPS = {
            {"defense", "Defense", "Keep the castle standing."},
            {"economy", "Economy", "More gold, cheaper shops."},
            {"battle", "Battle", "Stronger from the first wave."},
            {"fortune", "Fortune", "Better drafts, luck and choices."}};

    /** Lockable content. {@code source} is the achievement that grants it, or null. */
    private record Offer(Object def, String id, String name, String kind, Rarity rarity, int cost, AchievementDef source) {
    }

    private final App app;
    private final List<Offer> forSale = new ArrayList<>();
    private final List<Offer> earned = new ArrayList<>();
    private final Scroll scroll = new Scroll();
    private int tab;
    private int metric;
    /** A run clicked in the list: opened on the match history page. */
    private Profile.HistoryEntry picked;
    private double time;

    public SanctumScreen(App app) {
        this.app = app;
        Content c = app.content;
        Map<String, AchievementDef> sources = new HashMap<>();
        for (AchievementDef a : c.achievements()) for (String id : a.unlocks()) sources.putIfAbsent(id, a);
        // Towers are never sold: each one is an achievement reward.
        for (TowerDef t : c.towers()) if (t.locked()) offer(new Offer(t, t.id(), t.name(), "tower", t.rarity(), 0, sources.get(t.id())));
        for (PowerDef p : c.powers()) if (p.locked()) offer(new Offer(p, p.id(), p.name(), "power", p.rarity(), p.unlockCost(), sources.get(p.id())));
        for (RelicDef r : c.relics()) if (r.locked()) offer(new Offer(r, r.id(), r.name(), "relic", r.rarity(), r.unlockCost(), sources.get(r.id())));
    }

    private void offer(Offer o) {
        (o.cost() > 0 ? forSale : earned).add(o);
    }

    @Override
    public void update(double dt) {
        time += dt;
    }

    private boolean has(Offer o) {
        return app.profile.unlocked.contains(o.id());
    }

    @Override
    public void render(Graphics2D g, Ui ui, double frameDt) {
        Widgets.background(g, time, Theme.BOSS);
        boolean leave = MetaUi.header(g, ui, app, "The Sanctum", Theme.BOSS);
        int levels = 0, bought = 0, open = 0;
        for (PerkDef p : app.content.perks()) {
            levels += p.maxLevel();
            bought += app.profile.perkLevel(p.id());
        }
        for (Offer o : forSale) if (has(o)) open++;
        for (Offer o : earned) if (has(o)) open++;
        int old = tab;
        tab = MetaUi.tabs(g, ui, List.of("Perks " + bought + "/" + levels, "Unlocks " + open + "/" + (forSale.size() + earned.size()), "Records", "Match history"), tab, X, 64, W);
        if (tab == 3) {
            tab = old;
            app.toHistory();
            return;
        }
        if (tab != old) scroll.reset();
        switch (tab) {
            case 0 -> perks(g, ui);
            case 1 -> unlocks(g, ui);
            default -> {
                records(g, X, Y, 380, H);
                chart(g, ui, 424, Y, 826, 290);
                history(g, ui, 424, Y + 302, 826, H - 302);
            }
        }
        if (picked != null) app.toHistory(picked);
        else if (leave) app.toMainMenu();
    }

    // ================================================================== perks

    private void perks(Graphics2D g, Ui ui) {
        Draw.panel(g, X, Y, W, H);
        Profile p = app.profile;
        boolean blocked = MetaUi.blocked(ui);
        double rh = 81, cw = (W - 46) / 2, head = 40, full = 0;
        List<List<PerkDef>> groups = new ArrayList<>();
        for (String[] grp : GROUPS) {
            List<PerkDef> list = new ArrayList<>();
            for (PerkDef perk : app.content.perks()) if (perk.category().equals(grp[0])) list.add(perk);
            groups.add(list);
            if (!list.isEmpty()) full += head + (list.size() + 1) / 2 * rh;
        }
        double y0 = scroll.begin(g, ui, X + 10, Y + 14, W - 18, H - 26, full);
        for (int gi = 0; gi < GROUPS.length; gi++) {
            List<PerkDef> list = groups.get(gi);
            if (list.isEmpty()) continue;
            if (scroll.visible(y0, head)) {
                Draw.text(g, GROUPS[gi][1], X + 18, y0 + 26, Theme.bold(17), Theme.BOSS);
                Draw.text(g, GROUPS[gi][2], X + 34 + Draw.width(g, GROUPS[gi][1], Theme.bold(17)), y0 + 26, Theme.font(13), Theme.TEXT_FAINT);
            }
            y0 += head;
            perkRows(g, ui, p, list, y0, rh, cw);
            y0 += (list.size() + 1) / 2 * rh;
        }
        scroll.end(g, ui, blocked);
    }

    private void perkRows(Graphics2D g, Ui ui, Profile p, List<PerkDef> list, double top, double rh, double cw) {
        for (int i = 0; i < list.size(); i++) {
            PerkDef perk = list.get(i);
            double x = X + 14 + i % 2 * (cw + 8), y = top + i / 2 * rh, h = rh - 8;
            if (!scroll.visible(y, rh)) continue;
            int level = p.perkLevel(perk.id()), cost = MetaProgression.perkCost(perk, p);
            Draw.fillRound(g, x, y, cw, h, 8, level > 0 ? Theme.alpha(Theme.BOSS, 0.12) : new Color(0, 0, 0, 90));
            Draw.text(g, Draw.ellipsize(g, perk.name(), Theme.bold(16), cw - 250), x + 16, y + 28, Theme.bold(16), Theme.TEXT);
            for (int k = 0; k < perk.maxLevel(); k++) {
                double px = x + cw - 134 - (perk.maxLevel() - k) * 18;
                Pix.box(g, px, y + 16, 14, 14, Theme.INK);
                Pix.box(g, px + 2, y + 18, 10, 10, k < level ? Theme.BOSS : Theme.BORDER);
            }
            List<String> lines = Draw.wrap(g, perk.description(), Theme.font(14), cw - 150);
            for (int k = 0; k < Math.min(2, lines.size()); k++) Draw.text(g, lines.get(k), x + 16, y + 49 + k * 17, Theme.font(14), Theme.TEXT_DIM);
            if (cost < 0) {
                Draw.textCentered(g, "Mastered", x + cw - 64, y + h / 2, Theme.bold(14), Theme.GOOD);
            } else if (price(g, ui, cost, x + cw - 114, y + h / 2 - 18) && MetaProgression.buyPerk(perk, p)) {
                app.saveProfile();
            }
        }
    }

    private boolean price(Graphics2D g, Ui ui, int cost, double x, double y) {
        boolean can = app.profile.essence >= cost;
        boolean hit = ui.button("    " + cost, x, y, 100, 36, can, can ? Ui.Style.PRIMARY : Ui.Style.GHOST, Theme.bold(15));
        Icons.essence(g, x + 24, y + 16, 18);
        if (!can && ui.hover(x, y, 100, 36)) {
            ui.tooltip("Not enough Essence", Theme.TEXT_DIM, List.of(MetaUi.exact(cost - app.profile.essence) + " more needed."));
        }
        return hit;
    }

    // ================================================================== unlocks

    private void unlocks(Graphics2D g, Ui ui) {
        Draw.panel(g, X, Y, W, H);
        double rh = 74, cw = (W - 46) / 2, head = 46;
        double full = head * 2 + ((forSale.size() + 1) / 2 + (earned.size() + 1) / 2) * rh;
        boolean blocked = MetaUi.blocked(ui);
        double y = scroll.begin(g, ui, X + 10, Y + 12, W - 18, H - 24, full);
        y = section(g, ui, "Relics and powers for sale", "Bought with Essence, then they can appear in every future run.", forSale, y, head, rh, cw);
        section(g, ui, "Achievement rewards", "Every tower and more. Not for sale: reach the goal and it is yours.", earned, y, head, rh, cw);
        scroll.end(g, ui, blocked);
    }

    private double section(Graphics2D g, Ui ui, String title, String hint, List<Offer> list, double y, double head, double rh, double cw) {
        Draw.text(g, title, X + 18, y + 26, Theme.bold(17), Theme.TEXT);
        Draw.text(g, hint, X + 34 + Draw.width(g, title, Theme.bold(17)), y + 26, Theme.font(13), Theme.TEXT_FAINT);
        for (int i = 0; i < list.size(); i++) {
            double ry = y + head + i / 2 * rh;
            if (scroll.visible(ry, rh)) row(g, ui, list.get(i), X + 14 + i % 2 * (cw + 8), ry, cw, rh - 8);
        }
        return y + head + (list.size() + 1) / 2 * rh;
    }

    private void row(Graphics2D g, Ui ui, Offer o, double x, double y, double w, double h) {
        boolean has = has(o), sale = o.cost() > 0;
        Draw.fillRound(g, x, y, w, h, 8, new Color(0, 0, 0, 90));
        boolean dark = !has && !sale;
        Draw.fillRound(g, x + 7, y + 7, h - 14, h - 14, 6, dark ? MetaUi.LOCKED : new Color(0, 0, 0, 110));
        Pix.item(g, app.content, o.id(), x + h / 2, y + h / 2, 48, time, dark);
        double tx = x + h + 6, tw = w - h - 136;
        boolean secret = dark && o.source() != null && o.source().hidden();
        Draw.text(g, Draw.ellipsize(g, secret ? "???" : o.name(), Theme.bold(15), tw - 130), tx, y + 24, Theme.bold(15), Theme.TEXT);
        double nw = Math.min(tw - 130, Draw.width(g, secret ? "???" : o.name(), Theme.bold(15)));
        Draw.text(g, o.rarity().label + " " + o.kind(), tx + nw + 12, y + 24, Theme.font(13), Theme.rgb(o.rarity().color));
        String line;
        if (sale || has) line = describe(o);
        else if (o.source() == null) line = "No known way to get this yet.";
        else line = secret ? "A secret achievement." : o.source().name() + ": " + o.source().description();
        double lineW = has || sale ? tw : w - h - 22;
        Draw.text(g, Draw.ellipsize(g, line, Theme.font(13), lineW), tx, y + 46, Theme.font(13), dark ? Theme.GOLD : Theme.TEXT_DIM);

        if (has) {
            Draw.textCentered(g, "Unlocked", x + w - 64, y + h / 2, Theme.bold(14), Theme.GOOD);
        } else if (sale && price(g, ui, o.cost(), x + w - 114, y + h / 2 - 18) && MetaProgression.unlock(app.profile, o.id(), o.cost())) {
            app.saveProfile();
        }
        if (!ui.hover(x, y, w - 120, h)) return;
        if (dark) {
            if (Draw.width(g, line, Theme.font(13)) > lineW) ui.tooltip(o.source().name(), Theme.GOLD, List.of(o.source().description()));
        } else {
            switch (o.def()) {
                case TowerDef t -> Widgets.towerTooltip(ui, app.content, t, 0);
                case PowerDef p -> LoadoutScreen.powerTooltip(ui, p);
                case RelicDef r -> Widgets.relicTooltip(ui, r);
                default -> { }
            }
        }
    }

    private static String describe(Offer o) {
        return switch (o.def()) {
            case TowerDef t -> t.description();
            case PowerDef p -> p.description();
            case RelicDef r -> r.description();
            default -> "";
        };
    }

    // ================================================================== records

    private void records(Graphics2D g, double x, double y, double w, double h) {
        Draw.panel(g, x, y, w, h);
        Profile p = app.profile;
        Stats s = p.stats;
        Draw.text(g, "Lifetime", x + 18, y + 32, Theme.bold(17), Theme.TEXT);
        String[][] rows = {
                {"Runs", MetaUi.exact(p.runs)},
                {"Wins", MetaUi.exact(p.wins)},
                {"Best run", p.bestFloor + " floors"},
                {"Hardest difficulty open", DifficultyBar.name(app, p.maxDifficulty)},
                {"Battles won", MetaUi.exact(s.get("battles.won"))},
                {"Flawless battles", MetaUi.exact(s.get("battles.flawless"))},
                {"Enemies defeated", MetaUi.exact(p.totalKills)},
                {"Elites defeated", MetaUi.exact(s.get("kills.elite"))},
                {"Bosses slain", MetaUi.exact(p.bossesKilled)},
                {"Biggest hit", MetaUi.exact(s.get("max.hit"))},
                {"Critical hits", MetaUi.exact(s.get("crits"))},
                {"Towers built", MetaUi.exact(s.get("built"))},
                {"Powers cast", MetaUi.exact(s.get("powers.cast"))},
                {"Gold earned", MetaUi.exact(s.get("gold.earned"))},
                {"Essence earned", MetaUi.exact(p.totalEssence)},
                {"Battle time", MetaUi.clock(s.get("seconds"))},
        };
        double rh = (h - 62) / rows.length;
        for (int i = 0; i < rows.length; i++) {
            double ry = y + 50 + i * rh;
            if (i % 2 == 0) Draw.fillRound(g, x + 10, ry, w - 20, rh, 6, new Color(0, 0, 0, 60));
            Draw.textLeftMid(g, rows[i][0], x + 20, ry + rh / 2, Theme.font(14), Theme.TEXT_DIM);
            double vw = Draw.width(g, rows[i][1], Theme.bold(15));
            Draw.textLeftMid(g, rows[i][1], x + w - 20 - vw, ry + rh / 2, Theme.bold(15), Theme.TEXT);
        }
    }

    private long value(Profile.HistoryEntry e) {
        return metric == 0 ? e.floors() : metric == 1 ? e.kills() : e.damage();
    }

    /** One column per recent run, oldest on the left; wins carry a crown. */
    private void chart(Graphics2D g, Ui ui, double x, double y, double w, double h) {
        Draw.panel(g, x, y, w, h);
        Draw.text(g, "Recent runs", x + 18, y + 32, Theme.bold(17), Theme.TEXT);
        for (int i = 0; i < METRICS.length; i++) {
            if (ui.button(METRICS[i], x + w - 18 - (METRICS.length - i) * 98, y + 12, 92, 28, true, i == metric ? Ui.Style.PRIMARY : Ui.Style.GHOST, Theme.bold(13))) metric = i;
        }
        List<Profile.HistoryEntry> runs = app.profile.history;
        if (runs.isEmpty()) {
            Draw.textCentered(g, "Finish a run and it shows up here.", x + w / 2, y + h / 2 + 10, Theme.font(15), Theme.TEXT_DIM);
            return;
        }
        double left = x + 66, right = x + w - 20, top = y + 68, bottom = y + h - 34, peak = 1;
        for (Profile.HistoryEntry e : runs) peak = Math.max(peak, value(e));
        double max = MetaUi.niceMax(peak, true);
        int ticks = max % 4 == 0 ? 4 : max % 2 == 0 ? 2 : 1;
        for (int t = 0; t <= ticks; t++) {
            double ty = bottom - (bottom - top) * t / ticks;
            Draw.line(g, left, ty, right, ty, t == 0 ? Theme.BORDER_LIGHT : new Color(255, 255, 255, 22), 1);
            Draw.textRight(g, MetaUi.compact(max * t / ticks), left - 8, ty + 5, Theme.font(12), Theme.TEXT_DIM);
        }
        int n = runs.size();
        double step = Math.min(46, (right - left) / n), bar = Math.max(3, Math.min(26, step - 4));
        for (int i = 0; i < n; i++) {
            Profile.HistoryEntry e = runs.get(n - 1 - i);
            double cx = left + (i + 0.5) * step, bh = Math.max(2, (bottom - top) * value(e) / max);
            boolean hover = ui.hover(cx - step / 2, top - 18, step, bottom - top + 18);
            Color c = e.won() ? Theme.rgb(0xC98500) : Theme.rgb(0x9085E9);
            Pix.box(g, cx - bar / 2, bottom - bh, bar, bh, hover ? Theme.shade(c, 1.35) : c);
            if (e.won()) Icons.crown(g, cx, bottom - bh - 10, 14, Theme.GOLD);
            if (hover) tooltip(ui, e);
        }
        Draw.text(g, "older", left, bottom + 20, Theme.font(12), Theme.TEXT_FAINT);
        if (n * step > 120) Draw.textRight(g, "newer", left + n * step, bottom + 20, Theme.font(12), Theme.TEXT_FAINT);
        double lx = x + 40 + Draw.width(g, "Recent runs", Theme.bold(17));
        Icons.crown(g, lx, y + 27, 14, Theme.GOLD);
        Draw.text(g, "won", lx + 12, y + 32, Theme.font(13), Theme.TEXT_DIM);
    }

    private String hero(Profile.HistoryEntry e) {
        return app.content.hasCharacter(e.character()) ? Pix.heroName(app.content.character(e.character())) : "Unknown hero";
    }

    private void tooltip(Ui ui, Profile.HistoryEntry e) {
        ui.tooltip(hero(e), e.won() ? Theme.GOLD : Theme.TEXT, List.of(
                (e.won() ? "Won" : "Fell") + " in act " + e.act() + " on " + e.date(),
                e.floors() + " floors, " + DifficultyBar.name(app, e.difficulty()),
                MetaUi.exact(e.kills()) + " kills, " + MetaUi.exact(e.damage()) + " damage",
                MetaUi.clock(e.seconds()) + " of battle, +" + e.essence() + " Essence",
                "Seed " + e.seed()));
    }

    private void history(Graphics2D g, Ui ui, double x, double y, double w, double h) {
        Draw.panel(g, x, y, w, h);
        List<Profile.HistoryEntry> runs = app.profile.history;
        if (runs.isEmpty()) {
            Draw.textCentered(g, "No runs yet.", x + w / 2, y + h / 2, Theme.font(15), Theme.TEXT_FAINT);
            return;
        }
        boolean blocked = MetaUi.blocked(ui);
        double rh = 46, ry = scroll.begin(g, ui, x + 10, y + 12, w - 18, h - 24, runs.size() * rh);
        for (Profile.HistoryEntry e : runs) {
            if (scroll.visible(ry, rh)) {
                double cy = ry + (rh - 4) / 2;
                Draw.fillRound(g, x + 14, ry, w - 44, rh - 4, 8, e.won() ? Theme.alpha(Theme.GOLD, 0.14) : new Color(0, 0, 0, 80));
                if (app.content.hasCharacter(e.character())) Pix.hero(g, app.content.character(e.character()), x + 38, cy, 32, 0, false);
                Draw.textLeftMid(g, Draw.ellipsize(g, hero(e), Theme.bold(14), 210), x + 64, cy, Theme.bold(14), Theme.TEXT);
                Draw.textLeftMid(g, e.won() ? "Victory" : "Act " + e.act(), x + 290, cy, Theme.bold(14), e.won() ? Theme.GOLD : Theme.TEXT_DIM);
                Draw.textLeftMid(g, e.floors() + " floors", x + 370, cy, Theme.font(13), Theme.TEXT_DIM);
                Draw.textLeftMid(g, e.difficulty() > 0 ? DifficultyBar.name(app, e.difficulty()) : "", x + 450, cy, Theme.font(12), DifficultyBar.color(e.difficulty()));
                if (e.dev()) Draw.textLeftMid(g, "dev", x + 545, cy, Theme.bold(12), Theme.BAD);
                Draw.textLeftMid(g, "+" + e.essence(), x + 580, cy, Theme.font(13), MetaUi.ESSENCE);
                Draw.textLeftMid(g, e.date(), x + 630, cy, Theme.font(13), Theme.TEXT_FAINT);
                Draw.textRight(g, e.seed(), x + w - 42, cy + 5, Theme.font(12), Theme.TEXT_FAINT);
                if (ui.hover(x + 14, ry, w - 44, rh - 4)) {
                    tooltip(ui, e);
                    if (ui.in.clicked()) picked = e;
                }
            }
            ry += rh;
        }
        scroll.end(g, ui, blocked);
    }
}
