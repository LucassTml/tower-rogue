package io.github.lucasstml.towerrogue.ui.debug;

import io.github.lucasstml.towerrogue.battle.BattleCommand;
import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.core.SeedCodec;
import io.github.lucasstml.towerrogue.run.DevTools;
import io.github.lucasstml.towerrogue.run.RunController;
import io.github.lucasstml.towerrogue.run.RunMap;
import io.github.lucasstml.towerrogue.run.RunState;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Settings;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;
import io.github.lucasstml.towerrogue.ui.screens.BattleScreen;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Developer panel (F1 or the DEV side tab, once unlocked in Settings): give, battle, run,
 * achievements, RNG lab and data reload. Opens above any screen, which stands still meanwhile.
 */
public final class DevPanel {
    static final double X = 30, Y = 24, W = 1220, H = 672, TOP = Y + 78, BOTTOM = Y + H - 14;
    static final Font SMALL = Theme.font(13), LABEL = Theme.bold(13), BTN = Theme.bold(12);
    private static final int MAX = Integer.MIN_VALUE;
    private static final List<String> TABS = List.of("Give", "Battle", "Inspect", "Run", "Achievements", "RNG lab", "Data");

    private boolean open;
    private int tab;
    String typed = "";
    boolean enter;
    private boolean confirmReset;
    private int itemKind;
    private final DevScroll items = new DevScroll();
    private final DevScroll nodes = new DevScroll();
    private int runAct = 1;
    private final StringBuilder seed = new StringBuilder();
    private boolean seedFocus;
    private DevActions.Reload lastReload;
    private final BattleTab battle = new BattleTab();
    private final InspectTab inspect = new InspectTab();
    private final AchievementsTab achievements = new AchievementsTab();
    private final RngLab lab = new RngLab();

    public void open() {
        open = true;
    }

    public void close() {
        open = false;
        seedFocus = false;
        confirmReset = false;
    }

    public boolean isOpen() {
        return open;
    }

    /** Text typed and Enter pressed this frame. */
    public void keys(String typed, boolean enter) {
        this.typed = typed;
        this.enter = enter;
    }

    /** The small DEV tab on the left edge of every screen; true when clicked. */
    public static boolean sideTab(Graphics2D g, Ui ui) {
        double x = 0, y = 300, w = 18, h = 60;
        boolean hot = ui.hover(x, y, w + 4, h);
        Draw.fillRound(g, x - 6, y, w + 6, h, 6, hot ? new Color(0x8E5A1C) : new Color(40, 24, 20, 190));
        Draw.strokeRound(g, x - 6, y, w + 6, h, 6, hot ? Theme.GOLD : Theme.BORDER, 1.5);
        for (int i = 0; i < 3; i++) Draw.textCentered(g, "DEV".substring(i, i + 1), x + w / 2, y + 15 + i * 15, Theme.bold(12), hot ? Theme.TEXT : Theme.TEXT_DIM);
        if (hot) ui.tooltip("Dev panel", List.of("F1 also opens it."));
        return ui.clicked(x, y, w + 4, h);
    }

    // ================================================================== size, opacity and dragging

    private boolean dragging;
    private double grabX, grabY;

    /** Where the panel sits on screen right now (virtual pixels). */
    public static double[] rect(App app) {
        double s = app.settings.devScale, w = W * s, h = H * s;
        double x = Math.max(-w + 80, Math.min(1280 - 80, app.settings.devX));
        double y = Math.max(0, Math.min(720 - 40, app.settings.devY));
        return new double[]{x, y, w, h};
    }

    /** The game keeps running and takes input outside the panel. */
    public static boolean live(App app) {
        return app.settings.devLive;
    }

    public static boolean covers(App app, double mx, double my) {
        double[] r = rect(app);
        return mx >= r[0] && my >= r[1] && mx < r[0] + r[2] && my < r[1] + r[3];
    }

    public void render(Graphics2D g, Ui ui, App app, boolean closeKey) {
        double[] r = rect(app);
        double s = app.settings.devScale;
        if (!app.settings.devLive && s >= 0.99) {
            g.setColor(new Color(5, 6, 10, 170));
            g.fillRect(0, 0, 1280, 720);
        }
        java.awt.geom.AffineTransform keep = g.getTransform();
        java.awt.Composite comp = g.getComposite();
        double mx = ui.in.mx, my = ui.in.my;
        // drag by the title bar, in screen coordinates
        boolean overTitle = mx >= r[0] && mx < r[0] + r[2] * 0.42 && my >= r[1] && my < r[1] + 40 * s;
        if (!dragging && overTitle && ui.in.clicked()) {
            dragging = true;
            grabX = mx - r[0];
            grabY = my - r[1];
            ui.in.consumeClick();
        }
        if (dragging) {
            if (ui.in.leftDown) {
                app.settings.devX = mx - grabX;
                app.settings.devY = my - grabY;
                r = rect(app);
            } else {
                dragging = false;
                app.settings.save();
            }
        }
        g.translate(r[0], r[1]);
        g.scale(s, s);
        g.translate(-X, -Y);
        g.setComposite(java.awt.AlphaComposite.SrcOver.derive((float) app.settings.devAlpha));
        boolean inside = covers(app, mx, my);
        ui.in.mx = inside ? (mx - r[0]) / s + X : -1000;
        ui.in.my = inside ? (my - r[1]) / s + Y : -1000;
        try {
            body(g, ui, app, closeKey);
        } finally {
            ui.in.mx = mx;
            ui.in.my = my;
            g.setComposite(comp);
            g.setTransform(keep);
        }
    }

    /** Size, opacity and "game live" controls in the header. */
    private void viewControls(Ui ui, App app) {
        Settings st = app.settings;
        double x = X + W - 520, y = Y + 12;
        Draw.textRight(ui.g(), "Size", x - 6, y + 18, BTN, Theme.TEXT_FAINT);
        if (ui.button("-", x, y, 26, 28, st.devScale > 0.41, Ui.Style.GHOST, BTN)) st.devScale = Math.max(0.4, st.devScale - 0.1);
        Draw.textCentered(ui.g(), Math.round(st.devScale * 100) + "%", x + 52, y + 14, BTN, Theme.TEXT);
        if (ui.button("+", x + 78, y, 26, 28, st.devScale < 0.99, Ui.Style.GHOST, BTN)) st.devScale = Math.min(1, st.devScale + 0.1);
        x += 150;
        Draw.textRight(ui.g(), "Opacity", x - 6, y + 18, BTN, Theme.TEXT_FAINT);
        if (ui.button("-", x, y, 26, 28, st.devAlpha > 0.26, Ui.Style.GHOST, BTN)) st.devAlpha = Math.max(0.25, st.devAlpha - 0.15);
        Draw.textCentered(ui.g(), Math.round(st.devAlpha * 100) + "%", x + 52, y + 14, BTN, Theme.TEXT);
        if (ui.button("+", x + 78, y, 26, 28, st.devAlpha < 0.99, Ui.Style.GHOST, BTN)) st.devAlpha = Math.min(1, st.devAlpha + 0.15);
        x += 116;
        if (ui.button(st.devLive ? "Game live" : "Game paused", x, y, 100, 28, true, st.devLive ? Ui.Style.PRIMARY : Ui.Style.GHOST, BTN)) st.devLive = !st.devLive;
        if (ui.hover(x, y, 100, 28)) ui.tooltip("Game behind the panel", List.of("Live: the game keeps running and takes clicks outside the panel.",
                "Drag the panel by its title. Small + live + see-through works like an overlay."));
    }

    private void body(Graphics2D g, Ui ui, App app, boolean closeKey) {
        Draw.panel(g, X, Y, W, H);
        Draw.text(g, "Developer", X + 20, Y + 34, Theme.title(24), Theme.GOLD);
        RunController run = app.run();
        if (run != null) {
            String mark = run.state().stats.get("dev") > 0 ? "  · run marked dev" : "";
            Draw.text(g, "Seed " + SeedCodec.encode(run.state().seed) + " · act " + run.state().act + " · " + run.state().phase.name().toLowerCase() + mark,
                    X + 190, Y + 32, SMALL, Theme.TEXT_FAINT);
        }
        double tx = X + 20;
        for (int i = 0; i < TABS.size(); i++) {
            double w = 120;
            if (ui.button(TABS.get(i), tx, Y + 44, w, 28, true, i == tab ? Ui.Style.PRIMARY : Ui.Style.GHOST, BTN)) {
                tab = i;
                seedFocus = false;
            }
            tx += w + 6;
        }
        if (ui.button("Close  (F1)", X + W - 130, Y + 12, 112, 28, true, Ui.Style.GHOST, BTN) || closeKey) {
            app.settings.save();
            close();
        }
        viewControls(ui, app);
        Draw.line(g, X + 14, TOP - 2, X + W - 14, TOP - 2, Theme.BORDER, 1);
        switch (tab) {
            case 0 -> give(g, ui, app);
            case 1 -> battle.render(g, ui, app, this);
            case 2 -> inspect.render(g, ui, app);
            case 3 -> run(g, ui, app);
            case 4 -> achievements.render(g, ui, app);
            case 5 -> lab.render(g, ui, app, this);
            default -> data(g, ui, app);
        }
        app.textInputActive = seedFocus || lab.typing();
    }

    // ================================================================== shared widgets

    static boolean btn(Ui ui, String label, double x, double y, double w, boolean enabled) {
        return ui.button(label, x, y, w, 24, enabled, Ui.Style.NORMAL, BTN);
    }

    static boolean btn(Ui ui, String label, double x, double y, double w, boolean enabled, Ui.Style style) {
        return ui.button(label, x, y, w, 24, enabled, style, BTN);
    }

    static void heading(Graphics2D g, String text, double x, double y) {
        Draw.text(g, text, x, y, Theme.bold(15), Theme.GOLD);
    }

    static void note(Graphics2D g, String text, double x, double y) {
        Draw.text(g, text, x, y, SMALL, Theme.TEXT_FAINT);
    }

    /** Edits a text field from this frame's typed characters. */
    static void type(StringBuilder value, String typed, int max) {
        for (char c : typed.toCharArray()) {
            if (c == '\b') {
                if (!value.isEmpty()) value.setLength(value.length() - 1);
            } else if (c >= 32 && c < 127 && value.length() < max) {
                value.append(c);
            }
        }
    }

    /** A focusable one-line field; returns the new focus. */
    static boolean field(Graphics2D g, Ui ui, StringBuilder value, String placeholder, double x, double y, double w, boolean focus, String typed, double time) {
        if (ui.clicked(x, y, w, 24)) focus = true;
        else if (ui.in.clicked() && !ui.hover(x, y, w, 24)) focus = false;
        if (focus) type(value, typed, 24);
        Draw.fillRound(g, x, y, w, 24, 5, new Color(0x150D12));
        Draw.strokeRound(g, x, y, w, 24, 5, focus ? Theme.GOLD : Theme.BORDER_LIGHT, 1.5);
        String shown = value.isEmpty() && !focus ? placeholder : value.toString() + (focus && (int) (time * 2) % 2 == 0 ? "|" : "");
        Draw.textLeftMid(g, shown, x + 8, y + 12, SMALL, value.isEmpty() && !focus ? Theme.TEXT_FAINT : Theme.TEXT);
        return focus;
    }

    /** Sends a dev command to the battle on screen, if there is one. */
    static boolean battleCommand(App app, BattleCommand.Dev c) {
        return app.screenShown() instanceof BattleScreen bs && bs.devSubmit(c);
    }

    static boolean inBattle(App app) {
        return app.screenShown() instanceof BattleScreen;
    }

    static boolean runActive(App app) {
        return app.run() != null && !app.run().state().phase.finished();
    }

    // ================================================================== give

    private void give(Graphics2D g, Ui ui, App app) {
        double x = X + 24, y = TOP + 26;
        RunController run = app.run();
        boolean active = runActive(app), inBattle = app.screenShown() instanceof BattleScreen;
        heading(g, "Run", x, y);
        if (!active) note(g, "No run in progress: start one to give gold, HP or items.", x + 60, y);
        else {
            RunState s = run.state();
            note(g, "Gold " + s.gold + " · HP " + s.hp + "/" + s.maxHp + (inBattle ? " · battle HP and mana change the battle" : ""), x + 60, y);
        }
        y += 14;
        y = amounts(g, ui, "Gold", x, y, active, new int[]{-100, -10, 10, 100, 1000}, v -> DevTools.gold(run, v));
        y = amounts(g, ui, "HP", x, y, active, new int[]{-10, -1, 1, 10, 999}, v -> {
            if (inBattle) battleCommand(app, new BattleCommand.Dev("hp", "", v));
            else DevTools.hp(run, v);
        });
        y = amounts(g, ui, "Max HP", x, y, active, new int[]{-10, -1, 1, 10, 50}, v -> DevTools.maxHp(run, v));
        y = amounts(g, ui, "Mana", x, y, inBattle, new int[]{-100, 50, 200, 1000, 5000}, v -> battleCommand(app, new BattleCommand.Dev("mana", "", v)));
        if (btn(ui, "Upgrade every blueprint", x + 110, y + 4, 200, active)) {
            DevTools.upgradeAll(run);
            if (inBattle) for (var bp : run.state().blueprints) battleCommand(app, new BattleCommand.Dev("blueprint", bp.towerId, bp.tier));
        }
        y += 44;

        heading(g, "Profile", x, y);
        note(g, "Essence " + app.profile.essence + " · " + app.profile.unlocked.size() + " unlocks · " + app.profile.achievements.size() + " achievements", x + 80, y);
        y += 14;
        y = amounts(g, ui, "Essence", x, y, true, new int[]{-100, 100, 1000, 10000, 100000}, v -> DevActions.essence(app, v));
        y = amounts(g, ui, "Mastery XP", x, y, true, new int[]{100, 500, 2000, 10000, MAX}, v -> DevActions.masteryXp(app, v == MAX ? -1 : v));
        note(g, "Mastery XP goes to every tower; \"max\" reaches the top level, which unlocks every skin.", x + 110, y + 14);
        y += 26;
        if (btn(ui, "Unlock everything", x + 110, y, 170, true)) DevActions.unlockAll(app);
        if (btn(ui, "Max hero masteries", x + 290, y, 170, true)) DevActions.heroMastery(app);
        if (!confirmReset) {
            if (btn(ui, "Reset profile...", x + 470, y, 150, true, Ui.Style.DANGER)) confirmReset = true;
            // Profile slots and the custom profile builder (menus only, not during a run).
            if (btn(ui, "Custom profile / slots...", x + 110, y + 30, 210, app.run() == null)) {
                close();
                app.toDevProfile();
            }
        } else {
            Draw.text(g, "Erase the whole profile?", x + 110, y + 46, LABEL, Theme.BAD);
            if (btn(ui, "Yes, erase it", x + 300, y + 30, 130, true, Ui.Style.DANGER)) {
                DevActions.resetProfile(app);
                confirmReset = false;
            }
            if (btn(ui, "Keep it", x + 440, y + 30, 100, true, Ui.Style.GHOST)) confirmReset = false;
        }
        itemPicker(g, ui, app, X + 660, TOP + 12, W - 674, BOTTOM - TOP - 12, active);
    }

    private double amounts(Graphics2D g, Ui ui, String label, double x, double y, boolean enabled, int[] steps, java.util.function.IntConsumer act) {
        y += 8;
        Draw.textLeftMid(g, label, x, y + 12, LABEL, enabled ? Theme.TEXT : Theme.TEXT_FAINT);
        double bx = x + 110;
        for (int v : steps) {
            String t = v == MAX ? "max" : v == 999 ? "full" : (v > 0 ? "+" : "") + v;
            if (btn(ui, t, bx, y, 78, enabled)) act.accept(v);
            bx += 84;
        }
        return y + 26;
    }

    private void itemPicker(Graphics2D g, Ui ui, App app, double x, double y, double w, double h, boolean active) {
        Content c = app.content;
        String[] kinds = {"Towers", "Relics", "Powers"};
        for (int i = 0; i < 3; i++) {
            if (btn(ui, kinds[i], x + i * 96, y, 90, true, i == itemKind ? Ui.Style.PRIMARY : Ui.Style.GHOST)) {
                itemKind = i;
                items.reset();
            }
        }
        note(g, active ? "Click to give (owned ones are lit)" : "Needs a run", x + 300, y + 17);
        record Item(String id, String name, String rarity, boolean owned) {
        }
        List<Item> list = new ArrayList<>();
        RunState s = active ? app.run().state() : null;
        switch (itemKind) {
            case 0 -> c.towers().forEach(t -> list.add(new Item(t.id(), t.name(), t.rarity().label, s != null && s.owns(t.id()))));
            case 1 -> c.relics().forEach(t -> list.add(new Item(t.id(), t.name(), t.rarity().label, s != null && s.relics.contains(t.id()))));
            default -> c.powers().forEach(t -> list.add(new Item(t.id(), t.name(), t.rarity().label, s != null && s.powers.contains(t.id()))));
        }
        double top = y + 32, cols = 3, cw = (w - 14) / cols, rh = 27;
        double start = items.begin(g, ui, x, top, w, h - 32, Math.ceil(list.size() / cols) * rh);
        for (int i = 0; i < list.size(); i++) {
            Item it = list.get(i);
            double ix = x + (i % 3) * cw, iy = start + (i / 3) * rh;
            if (!items.visible(iy, rh)) continue;
            String label = Draw.ellipsize(g, it.name(), BTN, cw - 14);
            boolean hot = ui.hover(x, top, w, h - 32) && ui.hover(ix, iy, cw - 6, 24);
            if (ui.button(label, ix, iy, cw - 6, 24, active && hot || active, it.owned() ? Ui.Style.PRIMARY : Ui.Style.GHOST, BTN) && ui.hover(x, top, w, h - 32)) {
                switch (itemKind) {
                    case 0 -> {
                        DevTools.tower(app.run(), it.id());
                        // usable at once in the battle on screen, at the blueprint's tier
                        if (inBattle(app)) {
                            var bp = app.run().state().blueprint(it.id());
                            battleCommand(app, new BattleCommand.Dev("blueprint", it.id(), bp == null ? 0 : bp.tier));
                        }
                    }
                    case 1 -> DevTools.relic(app.run(), it.id());
                    default -> DevTools.power(app.run(), it.id());
                }
            }
            if (hot) ui.tooltip(it.name(), List.of(it.id() + " · " + it.rarity()));
        }
        items.end(g);
    }

    // ================================================================== run

    private void run(Graphics2D g, Ui ui, App app) {
        double x = X + 24, y = TOP + 26;
        RunController run = app.run();
        if (!runActive(app)) {
            heading(g, "No run in progress", x, y);
            note(g, "Start or continue a run, then come back to jump between acts and nodes.", x, y + 24);
            return;
        }
        Content c = app.content;
        RunState s = run.state();
        runAct = Math.max(1, Math.min(c.actCount(), runAct));
        heading(g, "Act", x, y);
        for (int a = 1; a <= c.actCount(); a++) {
            if (btn(ui, a + (a == s.act ? " (now)" : ""), x + 50 + (a - 1) * 84, y - 16, 78, true, a == runAct ? Ui.Style.PRIMARY : Ui.Style.GHOST)) runAct = a;
        }
        y += 22;
        heading(g, "Biome", x, y + 16);
        String current = runAct - 1 < s.biomes.size() ? s.biomes.get(runAct - 1) : c.act(runAct).id();
        double bx = x + 70;
        for (ActDef b : c.biomes(runAct)) {
            String label = b.name() + (b.locked() ? " *" : "");
            double w = Math.max(110, Draw.width(g, label, BTN) + 22);
            if (btn(ui, label, bx, y, w, true, b.id().equals(current) ? Ui.Style.PRIMARY : Ui.Style.GHOST)) {
                DevTools.jump(run, runAct, b.id());
                app.showRunPhase();
            }
            bx += w + 6;
        }
        note(g, "Clicking a biome jumps to the start of that act in it (* locked in the profile).", x + 70, y + 42);
        y += 62;
        heading(g, "Boss", x, y + 16);
        bx = x + 70;
        if (runAct != s.act) {
            note(g, "Jump to act " + runAct + " first to pick its boss.", bx, y + 16);
        } else {
            String boss = run.bossId();
            for (String id : run.biome().bosses()) {
                String label = c.enemy(id).name();
                double w = Math.max(110, Draw.width(g, label, BTN) + 22);
                if (btn(ui, label, bx, y, w, true, id.equals(boss) ? Ui.Style.PRIMARY : Ui.Style.GHOST)) DevTools.boss(run, id);
                bx += w + 6;
            }
        }
        y += 48;
        heading(g, "Seed", x, y + 16);
        if (seed.isEmpty() && !seedFocus) seed.append(SeedCodec.encode(s.seed));
        seedFocus = field(g, ui, seed, "seed", x + 70, y, 180, seedFocus, typed, ui.time());
        if (btn(ui, "Apply seed", x + 260, y, 110, !seed.isEmpty()) || (seedFocus && enter)) {
            Long parsed = parseSeed(seed.toString());
            if (parsed != null) {
                DevTools.reseed(run, parsed);
                app.showRunPhase();
                seedFocus = false;
            }
        }
        note(g, "Re-seeds map, battles, boss and every loot stream of this run.", x + 380, y + 17);

        y += 46;
        heading(g, "Nodes of act " + s.act, x, y + 12);
        note(g, "Click a node to enter it at once.", x + 150, y + 12);
        RunMap map = run.map();
        double top = y + 24, h = BOTTOM - top;
        int floors = 0;
        for (RunMap.Node n : map.nodes()) floors = Math.max(floors, n.floor + 1);
        double rh = 28;
        double start = nodes.begin(g, ui, x, top, W - 48, h, floors * rh);
        for (int f = 0; f < floors; f++) {
            double ry = start + f * rh;
            if (!nodes.visible(ry, rh)) continue;
            Draw.textLeftMid(g, "Floor " + (f + 1), x, ry + 12, LABEL, Theme.TEXT_DIM);
            double nx = x + 80;
            for (RunMap.Node n : map.nodes()) {
                if (n.floor != f) continue;
                boolean here = n.id == s.currentNode, seen = s.visited.contains(n.id);
                String label = n.type.label + (here ? " (here)" : "");
                double w = Math.max(96, Draw.width(g, label, BTN) + 20);
                if (btn(ui, label, nx, ry, w, ui.hover(x, top, W - 48, h), here ? Ui.Style.PRIMARY : seen ? Ui.Style.NORMAL : Ui.Style.GHOST)) {
                    DevTools.enter(run, n.id);
                    app.showRunPhase();
                }
                nx += w + 6;
            }
        }
        nodes.end(g);
    }

    static Long parseSeed(String text) {
        try {
            return SeedCodec.decode(text.trim());
        } catch (RuntimeException e) {
            try {
                return Long.parseLong(text.trim());
            } catch (NumberFormatException e2) {
                return null;
            }
        }
    }

    // ================================================================== data

    private void data(Graphics2D g, Ui ui, App app) {
        double x = X + 24, y = TOP + 26;
        heading(g, "Reload data", x, y);
        note(g, "Reads every JSON data file again and checks it. Nothing changes unless all of it is valid.", x, y + 22);
        Draw.text(g, "Source: " + (DevActions.dataFolder() == null ? "classpath /data (start from the project folder or set -Dtowerrogue.data to read src files)"
                : DevActions.dataFolder().toAbsolutePath().normalize()), x, y + 44, SMALL, Theme.TEXT_DIM);
        if (btn(ui, "Reload data", x, y + 58, 160, true, Ui.Style.PRIMARY)) lastReload = DevActions.reload(app);
        note(g, "New definitions apply to the next battle; a run in progress keeps its balance numbers until the next run.", x + 176, y + 75);
        if (lastReload == null) return;
        y += 112;
        if (lastReload.errors().isEmpty()) {
            Draw.text(g, "Loaded: " + lastReload.summary(), x, y, LABEL, Theme.GOOD);
            return;
        }
        Draw.text(g, "Not applied: the old data is still in use.", x, y, LABEL, Theme.BAD);
        y += 24;
        for (String e : lastReload.errors()) {
            for (String line : Draw.wrap(g, e, SMALL, W - 60)) {
                if (y > BOTTOM - 10) return;
                Draw.text(g, line, x, y, SMALL, Theme.BAD);
                y += 18;
            }
        }
    }
}
