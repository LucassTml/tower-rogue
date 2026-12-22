package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.AchievementDef;
import io.github.lucasstml.towerrogue.content.Balance;
import io.github.lucasstml.towerrogue.content.CharacterDef;
import io.github.lucasstml.towerrogue.content.PowerDef;
import io.github.lucasstml.towerrogue.content.RelicDef;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.core.SeedCodec;
import io.github.lucasstml.towerrogue.meta.MetaProgression;
import io.github.lucasstml.towerrogue.meta.Profile;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Hero roster: pick a hero or their twisted version, buy masteries, choose difficulty and seed. */
public final class CharacterSelectScreen implements Screen {
    private static final double TOP = 184, BOTTOM = 604;

    private final App app;
    private final List<CharacterDef> heroes = new ArrayList<>();
    private final Map<String, CharacterDef> alternates = new LinkedHashMap<>();
    private final StringBuilder seed = new StringBuilder();
    private int index;
    private boolean alternate;
    private int difficulty;
    private boolean seedFocus;
    private boolean confirm;
    private RunState saved;
    private double time;

    public CharacterSelectScreen(App app) {
        this.app = app;
        for (CharacterDef c : app.content.characters()) {
            if (c.variantOf() == null || !app.content.hasCharacter(c.variantOf())) heroes.add(c);
            else alternates.put(c.variantOf(), c);
        }
    }

    @Override
    public void enter() {
        saved = app.saves.hasRun() ? app.saves.loadRun() : null;
        difficulty = app.profile.maxDifficulty;
        for (int i = 0; i < heroes.size(); i++) {
            CharacterDef alt = alternates.get(heroes.get(i).id());
            if (heroes.get(i).id().equals(app.profile.lastCharacter)) index = i;
            if (alt != null && alt.id().equals(app.profile.lastCharacter)) {
                index = i;
                alternate = true;
            }
        }
    }

    @Override
    public void update(double dt) {
        time += dt;
    }

    private CharacterDef selected() {
        CharacterDef base = heroes.get(index);
        return alternate && alternates.containsKey(base.id()) ? alternates.get(base.id()) : base;
    }

    private void select(int i) {
        index = Math.floorMod(i, heroes.size());
        confirm = false;
        if (!alternates.containsKey(heroes.get(index).id())) alternate = false;
    }

    private void toggleAlternate() {
        if (alternates.containsKey(heroes.get(index).id())) alternate = !alternate;
        confirm = false;
    }

    @Override
    public void render(Graphics2D g, Ui ui, double frameDt) {
        app.textInputActive = seedFocus;
        CharacterDef d = selected();
        boolean open = MetaProgression.isUnlocked(app.profile, d);
        Widgets.background(g, time, open ? Theme.rgb(d.color()) : Theme.BORDER_LIGHT);

        boolean back = ui.button("Back", 24, 14, 110, 34, true, Ui.Style.GHOST);
        Draw.shadowText(g, "Choose your hero", 640, 32, Theme.title(32), Theme.TEXT);
        Icons.essence(g, 1160, 32, 24);
        Draw.textLeftMid(g, String.valueOf(app.profile.essence), 1180, 32, Theme.bold(20), new Color(0xE9C8FF));

        roster(g, ui);
        stage(g, ui, d, open, 24, 306);
        details(g, ui, d, open, 342, 504);
        mastery(g, ui, d, open, 858, 398);
        boolean begin = bottomBar(g, ui, d, open);

        boolean enter = ui.in.keyPressed(KeyEvent.VK_ENTER), escape = ui.in.keyPressed(KeyEvent.VK_ESCAPE);
        if (seedFocus) {
            if (enter || escape) seedFocus = false;
            enter = escape = false;
        } else {
            if (ui.in.keyPressed(KeyEvent.VK_LEFT)) select(index - 1);
            if (ui.in.keyPressed(KeyEvent.VK_RIGHT)) select(index + 1);
            if (ui.in.keyPressed(KeyEvent.VK_UP) || ui.in.keyPressed(KeyEvent.VK_DOWN)) toggleAlternate();
        }
        if (back || escape) {
            app.textInputActive = false;
            app.toMainMenu();
        } else if (open && (begin || enter)) {
            if (saved != null && !confirm) {
                confirm = true;
                return;
            }
            app.textInputActive = false;
            long s = seed.isEmpty() ? SeedCodec.randomSeed() : SeedCodec.decode(seed.toString());
            app.newRun(s, difficulty, d.id());
        }
    }

    // ================================================================== roster

    private void roster(Graphics2D g, Ui ui) {
        int n = heroes.size();
        double gap = 8, w = Math.min(116, (1232 - gap * (n - 1)) / n), x = 640 - (n * w + (n - 1) * gap) / 2, y = 60, h = 112;
        for (int i = 0; i < n; i++) {
            CharacterDef c = heroes.get(i), alt = alternates.get(c.id());
            boolean open = MetaProgression.isUnlocked(app.profile, c), sel = i == index, hover = ui.hover(x, y, w, h);
            Color edge = sel ? Theme.GOLD : hover ? Theme.BORDER_LIGHT : Theme.BORDER;
            Draw.panel(g, x, y, w, h, sel || hover ? Theme.PANEL_LIGHT : Theme.PANEL, edge);
            CharacterDef shown = sel ? selected() : c;
            boolean shownOpen = MetaProgression.isUnlocked(app.profile, shown);
            Pix.hero(g, shown, x + w / 2, y + 46, Math.min(72, w - 12), sel ? time : 0, !shownOpen);
            String name = open ? c.name() : "???";
            int size = 14;
            while (size > 10 && Draw.width(g, name, Theme.bold(size)) > w - 10) size--;
            Draw.textCentered(g, Draw.ellipsize(g, name, Theme.bold(size), w - 8), x + w / 2, y + 96, Theme.bold(size), open ? Theme.TEXT : Theme.TEXT_FAINT);
            if (wins(c) > 0) Icons.crown(g, x + 16, y + 15, 16, Theme.GOLD);
            if (alt != null && wins(alt) > 0) Icons.crown(g, x + w - 16, y + 15, 16, Theme.BOSS);
            if (ui.clicked(x, y, w, h)) {
                if (sel) toggleAlternate();
                else select(i);
            }
            x += w + gap;
        }
    }

    private long wins(CharacterDef c) {
        return app.profile.stats.get("wins." + c.id());
    }

    // ================================================================== selected hero

    private void stage(Graphics2D g, Ui ui, CharacterDef d, boolean open, double x, double w) {
        Draw.panel(g, x, TOP, w, BOTTOM - TOP);
        double cx = x + w / 2, floor = TOP + 246;
        Color c = open ? Theme.rgb(d.color()) : Theme.BORDER;
        for (int i = 4; i >= 1; i--) {
            g.setColor(Theme.alpha(c, 0.07));
            g.fillOval((int) (cx - 34 * i), (int) (TOP + 132 - 30 * i), 68 * i, 60 * i);
        }
        for (int i = 0; i < 3; i++) {
            double pw = 190 - i * 26;
            Pix.box(g, cx - pw / 2, floor + 16 - i * 10, pw, 10, Theme.shade(c, 0.28 + i * 0.1));
        }
        Pix.hero(g, d, cx, floor - 98, 200, time, !open);
        if (!open) Icons.lock(g, cx, floor - 60, 34, Theme.TEXT_DIM);

        String name = open ? d.name() : "???";
        Draw.shadowText(g, Draw.ellipsize(g, name, Theme.title(28), w - 24), cx, floor + 56, Theme.title(28), open ? Theme.rgb(d.color()) : Theme.TEXT_FAINT);
        Draw.textCentered(g, open ? Draw.ellipsize(g, d.title(), Theme.font(14), w - 24) : "Locked", cx, floor + 84, Theme.font(14), Theme.TEXT_DIM);

        CharacterDef alt = alternates.get(heroes.get(index).id());
        if (alt != null) {
            boolean altOpen = MetaProgression.isUnlocked(app.profile, alt);
            String label = alternate ? "Back to the original" : altOpen ? "Twisted version" : "Twisted version (locked)";
            if (ui.button(label, x + 32, BOTTOM - 58, w - 64, 40, true, alternate ? Ui.Style.PRIMARY : Ui.Style.NORMAL)) toggleAlternate();
        }
    }

    private void details(Graphics2D g, Ui ui, CharacterDef d, boolean open, double x, double w) {
        Draw.panel(g, x, TOP, w, BOTTOM - TOP);
        Draw.fillRound(g, x + 16, TOP + 16, 136, 136, 8, open ? new Color(0, 0, 0, 100) : MetaUi.LOCKED);
        bust(g, d, x + 84, TOP + 84, open);
        double tx = x + 168, tw = w - 186;
        if (!open) {
            Draw.text(g, "How to unlock", tx, TOP + 40, Theme.bold(16), Theme.TEXT);
            Draw.paragraph(g, hint(d), tx, TOP + 66, tw, Theme.font(15), Theme.TEXT_DIM, 20);
            return;
        }
        List<String> about = Draw.wrap(g, d.description(), Theme.font(14), tw);
        for (int i = 0; i < about.size() && i < 7; i++) Draw.text(g, about.get(i), tx, TOP + 32 + i * 19, Theme.font(14), Theme.TEXT);

        double sy = TOP + 168, sw = (w - 32 - 24) / 4;
        stat(g, x + 16, sy, sw, "Max HP", String.valueOf(d.maxHp()), Theme.HP);
        stat(g, x + 16 + (sw + 8), sy, sw, "Gold", String.valueOf(d.startGold()), Theme.GOLD);
        stat(g, x + 16 + (sw + 8) * 2, sy, sw, "Luck", (d.luck() > 0 ? "+" : "") + Widgets.fmt(d.luck()), Theme.GOOD);
        stat(g, x + 16 + (sw + 8) * 3, sy, sw, "Rerolls", String.valueOf(app.content.balance().loadoutRerolls + d.rerolls()), Theme.MANA);

        double ky = sy + 74;
        Draw.text(g, "Starts with", x + 18, ky, Theme.bold(14), Theme.TEXT);
        int n = d.starterTowers().size() + d.startRelics().size() + d.startPowers().size();
        double step = Math.min(60, (w - 36) / Math.max(1, n)), ix = x + 18 + step / 2, iy = ky + 36;
        for (String id : d.starterTowers()) {
            TowerDef t = app.content.tower(id);
            Pix.tower(g, t, ix, iy, 52, time, false);
            if (ui.hover(ix - step / 2, iy - 26, step, 52)) Widgets.towerTooltip(ui, app.content, t, 0);
            ix += step;
        }
        for (String id : d.startRelics()) {
            RelicDef r = app.content.relic(id);
            Pix.relic(g, r, ix, iy, 48, false);
            if (ui.hover(ix - step / 2, iy - 26, step, 52)) Widgets.relicTooltip(ui, r);
            ix += step;
        }
        for (String id : d.startPowers()) {
            PowerDef p = app.content.power(id);
            Pix.power(g, p, ix, iy, 48, false);
            if (ui.hover(ix - step / 2, iy - 26, step, 52)) LoadoutScreen.powerTooltip(ui, p);
            ix += step;
        }

        double ry = ky + 84;
        List<String> traits = EffectText.describe(d.effects());
        if (traits.isEmpty()) return;
        Draw.text(g, "Passive traits", x + 18, ry, Theme.bold(14), Theme.TEXT);
        ry += 20;
        for (String t : traits) {
            Pix.box(g, x + 21, ry - 7, 5, 5, Theme.rgb(d.color()));
            for (String line : Draw.wrap(g, t, Theme.font(13), w - 52)) {
                if (ry > BOTTOM - 10) return;
                Draw.text(g, line, x + 34, ry, Theme.font(13), Theme.TEXT_DIM);
                ry += 17;
            }
        }
    }

    /**
     * The close-up beside the big hero: a 21x21 crop of the same sprite on a pixel medallion, drawn on the
     * same 6-pixel grid as the stage picture so both read as one art style.
     */
    /** The close-up: the hero redrawn nearer the face (30x30 at 4 screen pixels a pixel) in a pixel frame. */
    private void bust(Graphics2D g, CharacterDef d, double cx, double cy, boolean open) {
        int n = 34, u = 4;
        double x0 = Math.round(cx - n * u / 2.0), y0 = Math.round(cy - n * u / 2.0);
        boolean twisted = d.variantOf() != null;
        Color base = open ? Theme.rgb(d.color()) : Theme.BORDER;
        Color deep = Theme.shade(base, 0.26), mid = Theme.shade(base, 0.38), rim = Theme.shade(base, twisted ? 0.55 : 0.75);
        Color dark = new Color(0x120A0E);
        for (int j = 0; j < n; j++) {
            for (int i = 0; i < n; i++) {
                boolean corner = (i == 0 || i == n - 1) && (j == 0 || j == n - 1);
                if (corner) continue;
                Color col;
                if (i == 0 || j == 0 || i == n - 1 || j == n - 1) col = dark;
                else if (i == 1 || j == 1 || i == n - 2 || j == n - 2) col = rim;
                else {
                    double r = Math.hypot(i - n / 2.0, (j - n * 0.42));
                    col = r < 11 ? mid : (i + j) % 2 == 0 && r < 14 ? mid : deep;
                    if (twisted && (i * 7 + j * 3) % 13 == 0) col = Theme.shade(base, 0.5);
                }
                Pix.box(g, x0 + i * u, y0 + j * u, u, u, col);
            }
        }
        if (!Pix.sprite(g, "heroes/" + d.id() + "_bust", 0, cx, cy, 30 * u, time, !open, false)) Pix.portrait(g, d, cx, cy, 120, time, !open);
    }

    private static void stat(Graphics2D g, double x, double y, double w, String label, String value, Color c) {
        Draw.fillRound(g, x, y, w, 50, 8, new Color(0, 0, 0, 80));
        Draw.textCentered(g, value, x + w / 2, y + 17, Theme.bold(18), c);
        Draw.textCentered(g, label, x + w / 2, y + 38, Theme.font(12), Theme.TEXT_DIM);
    }

    private String hint(CharacterDef d) {
        if (!d.hint().isEmpty()) return d.hint();
        for (AchievementDef a : app.content.achievements()) {
            if (a.unlocks().contains(d.id())) return a.hidden() ? "A secret achievement." : a.description();
        }
        return "Nobody knows yet.";
    }

    private void mastery(Graphics2D g, Ui ui, CharacterDef d, boolean open, double x, double w) {
        Draw.panel(g, x, TOP, w, BOTTOM - TOP);
        Profile p = app.profile;
        Draw.text(g, "Mastery", x + 18, TOP + 30, Theme.bold(18), Theme.TEXT);
        Draw.textRight(g, "permanent, bought with Essence", x + w - 18, TOP + 29, Theme.font(12), Theme.TEXT_FAINT);
        int level = p.masteryLevel(d.id()), n = d.mastery().size();
        double y = TOP + 46, rowH = Math.min(62, 290.0 / Math.max(1, n));
        for (int i = 0; i < n; i++) {
            CharacterDef.Mastery m = d.mastery().get(i);
            boolean have = i < level, next = i == level && open;
            Draw.fillRound(g, x + 14, y, w - 28, rowH - 6, 8, new Color(0, 0, 0, have ? 120 : 70));
            Draw.circle(g, x + 34, y + (rowH - 6) / 2, 11, have ? Theme.GOLD : Theme.BORDER);
            Draw.textCentered(g, String.valueOf(i + 1), x + 34, y + (rowH - 6) / 2, Theme.bold(13), have ? Theme.BG : Theme.TEXT_DIM);
            List<String> lines = open ? Draw.wrap(g, m.description(), Theme.font(13), w - 164) : List.of("???");
            int show = Math.min(lines.size(), rowH > 50 ? 3 : 2);
            for (int k = 0; k < show; k++) {
                Draw.textLeftMid(g, lines.get(k), x + 56, y + (rowH - 6) / 2 + (k - (show - 1) / 2.0) * 16, Theme.font(13), have ? Theme.TEXT : Theme.TEXT_DIM);
            }
            if (show < lines.size() && ui.hover(x + 14, y, w - 110, rowH - 6)) ui.tooltip("Mastery " + (i + 1), List.of(m.description()));
            double bx = x + w - 100, by = y + (rowH - 6) / 2 - 16;
            if (have) {
                Draw.textCentered(g, "Learned", bx + 40, by + 16, Theme.bold(13), Theme.GOOD);
            } else if (next) {
                boolean can = p.essence >= m.cost();
                if (ui.button("   " + m.cost(), bx, by, 78, 32, can, Ui.Style.PRIMARY, Theme.bold(14)) && MetaProgression.buyMastery(d, p)) app.saveProfile();
                Icons.essence(g, bx + 17, by + 16, 16);
            } else {
                Icons.essence(g, bx + 17, by + 16, 14);
                Draw.textLeftMid(g, String.valueOf(m.cost()), bx + 30, by + 16, Theme.font(13), Theme.TEXT_FAINT);
            }
            y += rowH;
        }
        if (n == 0) Draw.text(g, "Nothing to master here.", x + 18, y + 20, Theme.font(13), Theme.TEXT_FAINT);

        double fy = BOTTOM - 62;
        Draw.line(g, x + 18, fy, x + w - 18, fy, Theme.BORDER, 1);
        long runs = p.stats.get("runs." + d.id()), wins = wins(d);
        Draw.text(g, "Runs " + runs + "   ·   Wins " + wins, x + 18, fy + 24, Theme.bold(14), Theme.TEXT);
        String best = wins > 0 ? "Hardest difficulty beaten: " + DifficultyBar.name(app, (int) p.stats.get("max.difficulty.won." + d.id())) : "No win with this hero yet.";
        Draw.text(g, best, x + 18, fy + 46, Theme.font(13), Theme.TEXT_DIM);
    }

    // ================================================================== run options

    private boolean bottomBar(Graphics2D g, Ui ui, CharacterDef d, boolean open) {
        double y = 616, h = 92;
        Draw.panel(g, 24, y, 1232, h);
        Balance b = app.content.balance();
        difficulty = DifficultyBar.render(g, ui, app, 44, y, difficulty);

        Draw.text(g, "Seed", 300, y + 32, Theme.bold(15), Theme.TEXT);
        seedField(g, ui, 352, y + 12, 250, 32);
        if (!seed.isEmpty() && ui.hover(352, y + 12, 250, 32)) {
            ui.tooltip("Seed " + SeedCodec.encode(SeedCodec.decode(seed.toString())), List.of("The same seed and hero give the same run."));
        }

        double bx = 976;
        if (saved != null) {
            String hero = app.content.hasCharacter(saved.character) ? app.content.character(saved.character).name() + ", " : "";
            Draw.textRight(g, "This discards your saved run", bx - 20, y + 42, Theme.bold(14), Theme.HP);
            Draw.textRight(g, hero + "act " + saved.act + ", " + saved.hp + "/" + saved.maxHp + " HP", bx - 20, y + 62, Theme.font(13), Theme.TEXT_DIM);
        }
        String label = !open ? "Locked" : confirm ? "Discard and begin" : "Begin";
        return ui.button(label, bx, y + 16, 260, 60, open, confirm ? Ui.Style.DANGER : Ui.Style.PRIMARY, Theme.bold(confirm ? 18 : 22));
    }

    private void seedField(Graphics2D g, Ui ui, double x, double y, double w, double h) {
        boolean inside = ui.hover(x, y, w, h);
        if (ui.in.clicked()) seedFocus = inside;
        if (inside && ui.in.clicked()) ui.in.consumeClick();
        if (seedFocus) {
            ui.textField(seed, x, y, w, h, "type a code or any text", 24);
            return;
        }
        Draw.fillRound(g, x, y, w, h, 8, new Color(0, 0, 0, 110));
        Draw.strokeRound(g, x + 0.5, y + 0.5, w - 1, h - 1, 8, inside ? Theme.BORDER_LIGHT : Theme.BORDER, 1.2);
        String shown = seed.isEmpty() ? "random, click to set" : seed.toString();
        Draw.textLeftMid(g, Draw.ellipsize(g, shown, Theme.font(14), w - 20), x + 12, y + h / 2, Theme.font(14), seed.isEmpty() ? Theme.TEXT_FAINT : Theme.TEXT);
    }
}
