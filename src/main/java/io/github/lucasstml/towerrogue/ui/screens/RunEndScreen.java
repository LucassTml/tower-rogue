package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.AchievementDef;
import io.github.lucasstml.towerrogue.content.CharacterDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.DamageType;
import io.github.lucasstml.towerrogue.content.PathDef;
import io.github.lucasstml.towerrogue.content.PowerDef;
import io.github.lucasstml.towerrogue.content.RelicDef;
import io.github.lucasstml.towerrogue.content.RelicSetDef;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.core.SeedCodec;
import io.github.lucasstml.towerrogue.meta.Profile;
import io.github.lucasstml.towerrogue.run.Blueprint;
import io.github.lucasstml.towerrogue.run.RunPhase;
import io.github.lucasstml.towerrogue.run.RunState;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Icons;
import io.github.lucasstml.towerrogue.ui.Screen;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.ToLongFunction;

/** Report of a finished run: timeline graph, key numbers, damage, the final build and achievements. */
public final class RunEndScreen implements Screen {
    private static final double TOP = 150, HEIGHT = 492;

    private final App app;
    private final int essence;
    private final RunState run;
    private final Content content;
    private final boolean won;
    private final RunChart chart;
    private final TowerMasteryPanel mastery;
    private final List<Row> rows = new ArrayList<>();
    private final List<AchievementDef> earned = new ArrayList<>();
    private final int bonusEssence;
    private final Scroll scroll = new Scroll();
    private int tab;
    private double time;
    /** The ending's own page comes first, until the player moves on. */
    private boolean showEnding;

    /** @param record true when the value beats every earlier run */
    private record Row(String label, String value, boolean record) {
    }

    public RunEndScreen(App app, int essence) {
        this.app = app;
        this.essence = essence;
        this.run = app.run().state();
        this.content = app.content;
        this.won = run.phase == RunPhase.VICTORY;
        this.chart = new RunChart(content, run);
        this.mastery = new TowerMasteryPanel(content, app.profile, run);
        int bonus = 0;
        for (String id : run.earned) {
            AchievementDef a = content.achievement(id);
            earned.add(a);
            bonus += a.essence();
        }
        this.bonusEssence = bonus;
        this.showEnding = won && run.ending != null && content.paths().endings().stream().anyMatch(e -> e.id().equals(run.ending));
        collectRows();
    }

    /** History entry 0 is this run; everything after it is the past. */
    private List<Profile.HistoryEntry> past() {
        List<Profile.HistoryEntry> h = app.profile.history;
        return h.isEmpty() ? List.of() : h.subList(1, h.size());
    }

    private boolean best(long value, ToLongFunction<Profile.HistoryEntry> f) {
        if (past().isEmpty() || value <= 0) return false;
        for (Profile.HistoryEntry e : past()) if (f.applyAsLong(e) >= value) return false;
        return true;
    }

    private void collectRows() {
        long seconds = run.stats.get("seconds"), hit = run.stats.get("max.hit");
        boolean fastest = won && past().stream().anyMatch(Profile.HistoryEntry::won);
        for (Profile.HistoryEntry e : past()) if (e.won() && e.seconds() <= seconds) fastest = false;
        rows.add(new Row(fastest ? "Battle time (fastest win)" : "Battle time", MetaUi.clock(seconds), fastest));
        rows.add(new Row("Floors cleared", String.valueOf(run.floorsCleared), best(run.floorsCleared, Profile.HistoryEntry::floors)));
        rows.add(new Row("Enemies defeated", MetaUi.exact(run.kills), best(run.kills, Profile.HistoryEntry::kills)));
        rows.add(new Row("Elites / bosses", run.elitesKilled + " / " + run.bossesKilled, false));
        rows.add(new Row("Total damage", MetaUi.exact(run.damage), best(run.damage, Profile.HistoryEntry::damage)));
        rows.add(new Row("Biggest hit", MetaUi.exact(hit), hit > 0 && !past().isEmpty() && hit >= app.profile.stats.get("max.hit")));
        rows.add(new Row("Critical hits", MetaUi.exact(run.stats.get("crits")), false));
        rows.add(new Row("Towers built", MetaUi.exact(run.stats.get("built")), false));
        rows.add(new Row("Powers cast", MetaUi.exact(run.stats.get("powers.cast")), false));
        rows.add(new Row("Enemies leaked", MetaUi.exact(run.leaks), false));
        rows.add(new Row("Gold earned", MetaUi.exact(run.stats.get("gold.earned")), false));
        rows.add(new Row("Flawless battles", MetaUi.exact(run.stats.get("battles.flawless")), false));
    }

    @Override
    public void update(double dt) {
        time += dt;
    }

    @Override
    public void render(Graphics2D g, Ui ui, double frameDt) {
        if (showEnding) {
            ending(g, ui);
            return;
        }
        Color c = won ? Theme.GOLD : Theme.HP;
        Widgets.background(g, time, c);
        header(g, ui, c);

        List<String> labels = List.of("Run graph", "Damage", "Final build",
                "Tower mastery" + (mastery.newSkins() == 0 ? "" : " (" + mastery.newSkins() + ")"), "Achievements" + (earned.isEmpty() ? "" : " (" + earned.size() + ")"));
        int old = tab;
        tab = MetaUi.tabs(g, ui, labels, tab, 30, 106, 1220);
        if (tab != old) scroll.reset();
        switch (tab) {
            case 0 -> {
                chart.render(g, ui, 30, TOP, 848, HEIGHT);
                keyStats(g, ui, 892, TOP, 358, HEIGHT);
            }
            case 1 -> {
                towerDamage(g, ui, 30, TOP, 740, HEIGHT);
                typeDamage(g, 784, TOP, 466, HEIGHT);
            }
            case 2 -> build(g, ui, 30, TOP, 1220, HEIGHT);
            case 3 -> mastery.render(g, ui, 30, TOP, 1220, HEIGHT);
            default -> achievements(g, ui, 30, TOP, 1220, HEIGHT);
        }

        if (ui.button("Sanctum", 372, 656, 150, 46, true, Ui.Style.GHOST)) app.toSanctum();
        if (ui.button("New run", 808, 656, 150, 46, true, Ui.Style.NORMAL)) app.toCharacterSelect();
        if (ui.button("Back to title", 534, 656, 262, 46, true, Ui.Style.PRIMARY, Theme.bold(17))
                || ui.in.keyPressed(KeyEvent.VK_ENTER) || ui.in.keyPressed(KeyEvent.VK_ESCAPE)) app.toMainMenu();
    }

    /** The ending: its title, the picture, the words, and what it unlocked. */
    private void ending(Graphics2D g, Ui ui) {
        PathDef.Ending e = content.paths().ending(run.ending);
        Color c = Theme.rgb(e.color());
        Widgets.background(g, time, c);
        int index = content.paths().endings().indexOf(e) + 1;
        Draw.textCentered(g, "Ending " + index + " of " + content.paths().endings().size(), 640, 34, Theme.bold(15), Theme.TEXT_DIM);
        Draw.shadowText(g, e.title(), 640, 72, Theme.title(42), c);
        Draw.panel(g, 40, 112, 640, 470);
        PathArt.ending(g, content, e.id(), content.character(run.character), 52, 124, 616, 446, time);
        Draw.panel(g, 700, 112, 540, 470);
        double y = 150 + Draw.paragraph(g, e.text(), 726, 150, 490, Theme.font(17), Theme.TEXT, 25);
        List<AchievementDef> gained = new ArrayList<>();
        for (AchievementDef a : earned) if (!a.unlocks().isEmpty()) gained.add(a);
        if (!gained.isEmpty()) {
            y += 18;
            Draw.text(g, "Unlocked", 726, y, Theme.bold(16), Theme.GOLD);
            for (int i = 0; i < gained.size() && y < 560; i++) {
                y += 22;
                Draw.text(g, Draw.ellipsize(g, gained.get(i).name() + ": " + Pix.unlockList(content, gained.get(i)), Theme.font(14), 490),
                        726, y, Theme.font(14), Theme.TEXT_DIM);
            }
        }
        if (ui.button("Continue", 540, 620, 200, 50, true, Ui.Style.PRIMARY, Theme.bold(18))
                || ui.in.keyPressed(KeyEvent.VK_ENTER) || ui.in.keyPressed(KeyEvent.VK_ESCAPE)) {
            showEnding = false;
            ui.in.clearKeys();
        }
    }

    private void header(Graphics2D g, Ui ui, Color c) {
        CharacterDef hero = content.character(run.character);
        Pix.hero(g, hero, 72, 54, 80, won ? time : 0, false);
        Draw.text(g, Draw.ellipsize(g, hero.name(), Theme.bold(17), 250), 122, 46, Theme.bold(17), Theme.rgb(hero.color()));
        String sub = run.difficulty > 0 ? DifficultyBar.name(app, run.difficulty) : Draw.ellipsize(g, hero.title(), Theme.font(13), 250);
        Draw.text(g, sub, 122, 66, Theme.font(13), run.difficulty > 0 ? DifficultyBar.color(run.difficulty) : Theme.TEXT_DIM);
        Draw.text(g, "Seed " + SeedCodec.encode(run.seed), 122, 85, Theme.font(12), Theme.TEXT_FAINT);

        Draw.shadowText(g, won ? "VICTORY" : "DEFEAT", 640, 36, Theme.title(48), c);
        Draw.textCentered(g, Draw.ellipsize(g, epitaph(), Theme.font(15), 560), 640, 80, Theme.font(15), Theme.TEXT_DIM);

        String gain = "+" + (essence + bonusEssence) + " Essence";
        double w = Draw.width(g, gain, Theme.bold(22));
        Draw.textLeftMid(g, gain, 1250 - w, 40, Theme.bold(22), MetaUi.ESSENCE);
        Icons.essence(g, 1250 - w - 20, 39, 28);
        String detail = bonusEssence > 0 ? essence + " from the run, " + bonusEssence + " from achievements" : "Spend it in the Sanctum.";
        if (newDifficulty()) detail = DifficultyBar.name(app, app.profile.maxDifficulty) + " difficulty unlocked!";
        Draw.textRight(g, detail, 1250, 72, Theme.font(13), newDifficulty() ? DifficultyBar.color(app.profile.maxDifficulty) : Theme.TEXT_DIM);
        if (newDifficulty() && ui.hover(1000, 20, 250, 62)) {
            ui.tooltip(DifficultyBar.name(app, app.profile.maxDifficulty), DifficultyBar.color(app.profile.maxDifficulty), List.of("A harder difficulty is open on the hero screen.",
                    essence + " Essence from the run, " + bonusEssence + " from achievements."));
        }
    }

    private boolean newDifficulty() {
        if (!won || run.difficulty + 1 != app.profile.maxDifficulty) return false;
        for (Profile.HistoryEntry e : past()) if (e.won() && e.difficulty() == run.difficulty) return false;
        return true;
    }

    private String epitaph() {
        String place = app.run().biome().name();
        if (won) return "The horrors of " + place + " are silenced. The realm is safe, for now.";
        boolean gaveUp = !run.timeline.isEmpty() && run.timeline.get(run.timeline.size() - 1).label().equals("Abandoned");
        return (gaveUp ? "The run was abandoned in act " : "Your defenses crumbled in act ") + run.act + ", " + place + ".";
    }

    // ================================================================== tabs

    private void keyStats(Graphics2D g, Ui ui, double x, double y, double w, double h) {
        Draw.panel(g, x, y, w, h);
        Draw.text(g, "Key numbers", x + 18, y + 30, Theme.bold(17), Theme.TEXT);
        if (rows.stream().anyMatch(Row::record)) {
            Icons.star(g, x + w - 116, y + 24, 7, Theme.GOLD);
            Draw.textRight(g, "new record", x + w - 18, y + 29, Theme.font(13), Theme.GOLD);
        }
        double rh = (h - 54) / rows.size();
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            double ry = y + 46 + i * rh;
            if (r.record()) Draw.fillRound(g, x + 10, ry, w - 20, rh - 4, 8, Theme.alpha(Theme.GOLD, 0.14));
            Draw.textLeftMid(g, r.label(), x + 20, ry + rh / 2 - 2, Theme.font(14), Theme.TEXT_DIM);
            double vw = Draw.width(g, r.value(), Theme.bold(16));
            Draw.textLeftMid(g, r.value(), x + w - 20 - vw, ry + rh / 2 - 2, Theme.bold(16), r.record() ? Theme.GOLD : Theme.TEXT);
            if (r.record()) Icons.star(g, x + w - 34 - vw, ry + rh / 2 - 2, 7, Theme.GOLD);
        }
    }

    private void towerDamage(Graphics2D g, Ui ui, double x, double y, double w, double h) {
        Draw.panel(g, x, y, w, h);
        Draw.text(g, "Damage by tower", x + 18, y + 30, Theme.bold(17), Theme.TEXT);
        List<Map.Entry<String, Long>> list = new ArrayList<>(run.stats.withPrefix("damage.tower.").entrySet());
        list.removeIf(e -> e.getValue() <= 0);
        list.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        if (list.isEmpty()) {
            Draw.text(g, "No tower dealt any damage.", x + 18, y + 64, Theme.font(14), Theme.TEXT_DIM);
            return;
        }
        long total = 0, top = list.get(0).getValue();
        for (var e : list) total += e.getValue();
        boolean blocked = MetaUi.blocked(ui);
        double rh = 44, ry = scroll.begin(g, ui, x + 8, y + 44, w - 14, h - 54, list.size() * rh);
        for (var e : list) {
            String id = e.getKey();
            long v = e.getValue(), kills = run.stats.get("kills.tower." + id);
            String name = content.hasTower(id) ? content.tower(id).name() : MetaUi.fromId(id);
            if (content.hasTower(id)) Pix.tower(g, content.tower(id), x + 36, ry + 20, 40, time, false);
            Draw.textLeftMid(g, Draw.ellipsize(g, name, Theme.bold(14), 130), x + 64, ry + 20, Theme.bold(14), Theme.TEXT);
            double bx = x + 202, bw = w - 202 - 170;
            boolean hover = ui.hover(x + 10, ry, w - 30, rh);
            Pix.box(g, bx, ry + 10, bw, 20, new Color(0, 0, 0, 70));
            Pix.box(g, bx, ry + 10, Math.max(2, bw * v / top), 20, hover ? new Color(0xB4ACF5) : new Color(0x9085E9));
            Draw.textRight(g, MetaUi.compact(v) + "  ·  " + percent(v, total), x + w - 26, ry + 25, Theme.bold(14), Theme.TEXT);
            if (hover) ui.tooltip(name, List.of(MetaUi.exact(v) + " damage", percent(v, total) + " of all tower damage", MetaUi.exact(kills) + " kills"));
            ry += rh;
        }
        scroll.end(g, ui, blocked);
    }

    private void typeDamage(Graphics2D g, double x, double y, double w, double h) {
        Draw.panel(g, x, y, w, h);
        Draw.text(g, "Damage by type", x + 18, y + 30, Theme.bold(17), Theme.TEXT);
        Map<String, Long> types = run.stats.withPrefix("damage.type.");
        long total = 0, top = 1;
        for (long v : types.values()) {
            total += v;
            top = Math.max(top, v);
        }
        double ry = y + 58;
        for (DamageType t : DamageType.values()) {
            long v = types.getOrDefault(t.name().toLowerCase(java.util.Locale.ROOT), 0L);
            Draw.text(g, t.label, x + 18, ry + 14, Theme.bold(14), Theme.TEXT);
            Draw.textRight(g, MetaUi.exact(v) + "  ·  " + percent(v, total), x + w - 18, ry + 14, Theme.font(14), Theme.TEXT_DIM);
            Pix.box(g, x + 18, ry + 24, w - 36, 16, new Color(0, 0, 0, 70));
            if (v > 0) Pix.box(g, x + 18, ry + 24, Math.max(2, (w - 36) * v / top), 16, Theme.rgb(t.color));
            ry += 62;
        }
        Draw.line(g, x + 18, ry + 4, x + w - 18, ry + 4, Theme.BORDER, 1);
        Draw.text(g, "Shattered enemies", x + 18, ry + 34, Theme.font(14), Theme.TEXT_DIM);
        Draw.textRight(g, MetaUi.exact(run.stats.get("shatters")), x + w - 18, ry + 34, Theme.bold(15), Theme.TEXT);
        Draw.text(g, "Flying enemies shot down", x + 18, ry + 62, Theme.font(14), Theme.TEXT_DIM);
        Draw.textRight(g, MetaUi.exact(run.stats.get("kills.flying")), x + w - 18, ry + 62, Theme.bold(15), Theme.TEXT);
        Draw.text(g, "Flawless waves", x + 18, ry + 90, Theme.font(14), Theme.TEXT_DIM);
        Draw.textRight(g, MetaUi.exact(run.stats.get("waves.flawless")), x + w - 18, ry + 90, Theme.bold(15), Theme.TEXT);
    }

    private static String percent(long v, long total) {
        if (total <= 0 || v <= 0) return "0%";
        long p = Math.round(v * 100.0 / total);
        return p == 0 ? "<1%" : p + "%";
    }

    private void build(Graphics2D g, Ui ui, double x, double y, double w, double h) {
        Draw.panel(g, x, y, w, h);
        boolean blocked = MetaUi.blocked(ui);
        int perRow = 13;
        double cell = (w - 50) / perRow;
        List<RelicSetDef> sets = new ArrayList<>();
        for (RelicSetDef s : content.sets()) if (s.active(run.relics)) sets.add(s);
        double full = 40 + rows(run.blueprints.size(), perRow) * 92 + 40 + rows(run.relics.size(), perRow) * 66 + 110 + (sets.isEmpty() ? 0 : 64);
        double yy = scroll.begin(g, ui, x + 8, y + 10, w - 14, h - 20, full);
        double x0 = x + 18;

        Draw.text(g, "Towers (" + run.blueprints.size() + ")", x0, yy + 20, Theme.bold(16), Theme.TEXT);
        yy += 34;
        for (int i = 0; i < run.blueprints.size(); i++) {
            Blueprint b = run.blueprints.get(i);
            TowerDef t = content.tower(b.towerId);
            double cx = x0 + (i % perRow + 0.5) * cell, cy = yy + (i / perRow) * 92 + 30;
            Pix.tower(g, t, cx, cy, 60, time, false);
            for (int k = 0; k < Blueprint.MAX_TIER; k++) Icons.star(g, cx - (Blueprint.MAX_TIER - 1) * 7 + k * 14, cy + 40, 6, k < b.tier ? Theme.GOLD : Theme.BORDER);
            if (ui.hover(cx - cell / 2, cy - 32, cell, 84)) Widgets.towerTooltip(ui, content, t, b.tier);
        }
        yy += rows(run.blueprints.size(), perRow) * 92 + 8;

        Draw.text(g, "Relics (" + run.relics.size() + ")", x0, yy + 20, Theme.bold(16), Theme.TEXT);
        if (run.relics.isEmpty()) Draw.text(g, "None.", x0, yy + 50, Theme.font(14), Theme.TEXT_FAINT);
        yy += 34;
        for (int i = 0; i < run.relics.size(); i++) {
            RelicDef r = content.relic(run.relics.get(i));
            double cx = x0 + (i % perRow + 0.5) * cell, cy = yy + (i / perRow) * 66 + 28;
            Pix.relic(g, r, cx, cy, 50, false);
            if (ui.hover(cx - cell / 2, cy - 30, cell, 62)) Widgets.relicTooltip(ui, r);
        }
        yy += rows(run.relics.size(), perRow) * 66 + 8;

        if (!sets.isEmpty()) {
            Draw.text(g, "Completed sets", x0, yy + 20, Theme.bold(16), Theme.TEXT);
            double sx = x0;
            for (RelicSetDef s : sets) {
                double sw = Draw.width(g, s.name(), Theme.bold(14)) + 24;
                Draw.fillRound(g, sx, yy + 28, sw, 28, 8, Theme.alpha(s.color(), 0.25));
                Draw.textCentered(g, s.name(), sx + sw / 2, yy + 42, Theme.bold(14), Theme.rgb(s.color()));
                if (ui.hover(sx, yy + 28, sw, 28)) ui.tooltip(s.name(), Theme.rgb(s.color()), List.of(s.description()));
                sx += sw + 8;
            }
            yy += 64;
        }

        Draw.text(g, "Powers (" + run.powers.size() + ")", x0, yy + 20, Theme.bold(16), Theme.TEXT);
        if (run.powers.isEmpty()) Draw.text(g, "None.", x0, yy + 50, Theme.font(14), Theme.TEXT_FAINT);
        for (int i = 0; i < run.powers.size(); i++) {
            PowerDef p = content.power(run.powers.get(i));
            double px = x0 + 30 + i * 250;
            Pix.power(g, p, px, yy + 62, 50, false);
            Draw.textLeftMid(g, Draw.ellipsize(g, p.name(), Theme.bold(14), 170), px + 36, yy + 54, Theme.bold(14), Theme.TEXT);
            Draw.textLeftMid(g, "cast " + MetaUi.exact(run.stats.get("powers.cast." + p.id())) + " times", px + 36, yy + 73, Theme.font(13), Theme.TEXT_DIM);
            if (ui.hover(px - 30, yy + 34, 230, 56)) LoadoutScreen.powerTooltip(ui, p);
        }
        scroll.end(g, ui, blocked);
    }

    private static int rows(int n, int perRow) {
        return Math.max(1, (n + perRow - 1) / perRow);
    }

    private void achievements(Graphics2D g, Ui ui, double x, double y, double w, double h) {
        Draw.panel(g, x, y, w, h);
        if (earned.isEmpty()) {
            Draw.textCentered(g, "No achievements this time.", x + w / 2, y + h / 2 - 34, Theme.bold(18), Theme.TEXT);
            Draw.textCentered(g, "They unlock new heroes, towers, relics and powers.", x + w / 2, y + h / 2 - 6, Theme.font(14), Theme.TEXT_DIM);
            if (ui.button("See all goals", x + w / 2 - 90, y + h / 2 + 18, 180, 40, true)) app.toAchievements();
            return;
        }
        boolean blocked = MetaUi.blocked(ui);
        double rh = 84, ry = scroll.begin(g, ui, x + 10, y + 12, w - 18, h - 24, earned.size() * rh);
        for (AchievementDef a : earned) {
            Draw.fillRound(g, x + 14, ry, w - 46, rh - 8, 8, new Color(0, 0, 0, 80));
            Pix.achievement(g, content, a, x + 54, ry + 38, 60, time);
            Draw.text(g, Draw.ellipsize(g, a.name(), Theme.bold(16), 520), x + 98, ry + 32, Theme.bold(16), Theme.GOLD);
            Draw.text(g, Draw.ellipsize(g, a.description(), Theme.font(14), 560), x + 98, ry + 54, Theme.font(14), Theme.TEXT_DIM);
            String unlocks = Pix.unlockList(content, a);
            if (!unlocks.isEmpty()) {
                Draw.text(g, "Reward", x + 690, ry + 26, Theme.font(13), Theme.TEXT_FAINT);
                List<String> lines = Draw.wrap(g, unlocks, Theme.bold(14), w - 690 - 50);
                for (int i = 0; i < Math.min(2, lines.size()); i++) Draw.text(g, lines.get(i), x + 690, ry + 45 + i * 18, Theme.bold(14), Theme.GOOD);
            }
            ry += rh;
        }
        scroll.end(g, ui, blocked);
    }
}
