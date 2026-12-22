package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.meta.Profile;
import io.github.lucasstml.towerrogue.save.SaveManager;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * The profile slots along the top of the main menu: pick one, start a new profile in an empty one,
 * rename or delete (with a confirmation). Every slot keeps its own profile and run.
 */
final class ProfileSlots {
    private enum Mode { NONE, CREATE, RENAME, DELETE }

    private static final double Y = 8, H = 50;

    private final App app;
    private final Runnable changed;
    private final List<Profile> profiles = new ArrayList<>();
    private final List<Boolean> runs = new ArrayList<>();
    private Mode mode = Mode.NONE;
    private int target;
    private final StringBuilder name = new StringBuilder();
    private String error = "";

    /** @param changed called after the slot in use changed, so the menu reloads its run */
    ProfileSlots(App app, Runnable changed) {
        this.app = app;
        this.changed = changed;
        refresh();
    }

    void refresh() {
        profiles.clear();
        runs.clear();
        SaveManager s = app.saves;
        for (int i = 1; i <= count(); i++) {
            profiles.add(i == s.slot() ? app.profile : s.peekProfile(i));
            runs.add(s.slotHasRun(i));
        }
    }

    /** Three slots, plus more in dev mode (one empty slot past the last used one). */
    private int count() {
        int n = Math.max(app.saves.slotCount(), app.saves.slot());
        return app.settings.dev ? Math.min(9, n + 1) : n;
    }

    boolean modal() {
        return mode != Mode.NONE;
    }

    /** A slot's name as shown; unnamed profiles are called by their number. */
    static String label(Profile p, int slot) {
        return p == null || p.name.isBlank() ? "Profile " + slot : p.name;
    }

    static String summary(App app, Profile p, boolean run) {
        if (p == null) return "Empty: click to start";
        String s = p.runs + (p.runs == 1 ? " run" : " runs") + " · " + p.wins + (p.wins == 1 ? " win" : " wins");
        s += " · " + DifficultyBar.name(app, Math.min(p.maxDifficulty, app.content.balance().maxDifficulty()));
        return run ? s + " · run going" : s;
    }

    /** The strip is folded into a small badge in the top-right corner and slides down when clicked. */
    private boolean shown = Boolean.getBoolean("shot.slots");
    private double anim = shown ? 1 : 0;
    private long last = System.nanoTime();
    private static final double BX = 1214, BY = 10, BS = 52;

    void render(Graphics2D g, Ui ui) {
        long now = System.nanoTime();
        double dt = Math.min(0.1, (now - last) / 1e9);
        last = now;
        anim = Math.max(0, Math.min(1, anim + (shown ? dt : -dt) * 5));
        badge(g, ui);
        if (anim <= 0) return;
        double e = 1 - Math.pow(1 - anim, 3);
        int n = profiles.size();
        double w = n <= 3 ? 200 : Math.max(118, 640.0 / n - 6), gap = 6, total = n * w + (n - 1) * gap, x0 = 640 - total / 2;
        double panelH = H + 46, off = -(panelH + 16) * (1 - e);
        java.awt.Composite old = g.getComposite();
        g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, (float) Math.min(1, e * 1.2)));
        g.translate(0, off);
        Draw.fillRound(g, x0 - 12, Y - 4, total + 24, panelH + 4, 10, new Color(0x1E1418));
        Draw.strokeRound(g, x0 - 11.5, Y - 3.5, total + 23, panelH + 3, 10, Theme.BORDER_LIGHT, 1.5);
        boolean live = anim >= 1;
        for (int i = 0; i < n; i++) {
            int slot = i + 1;
            double x = x0 + i * (w + gap);
            Profile p = profiles.get(i);
            boolean current = slot == app.saves.slot(), hover = live && ui.hover(x, Y + off, w, H);
            Draw.fillRound(g, x, Y, w, H, 8, current ? new Color(0x48352B) : new Color(0, 0, 0, hover ? 150 : 110));
            Draw.strokeRound(g, x + 0.5, Y + 0.5, w - 1, H - 1, 8, current ? Theme.GOLD : hover ? Theme.BORDER_LIGHT : Theme.BORDER, current ? 2 : 1.2);
            String title = slot + "  " + label(p, slot);
            Draw.text(g, Draw.ellipsize(g, title, Theme.bold(15), w - 20), x + 10, Y + 21, Theme.bold(15), p == null ? Theme.TEXT_FAINT : current ? Theme.GOLD : Theme.TEXT);
            Draw.text(g, Draw.ellipsize(g, summary(app, p, runs.get(i)), Theme.font(12), w - 20), x + 10, Y + 40, Theme.font(12), Theme.TEXT_DIM);
            if (hover && !current && ui.in.clicked()) {
                ui.in.consumeClick();
                if (p == null) open(Mode.CREATE, slot, "");
                else switchTo(slot);
            }
        }
        g.translate(0, -off);
        Profile p = app.profile;
        double bx = 640 - 105, by = Y + H + 10 + off;
        if (live) {
            if (ui.button("Rename", bx, by, 100, 24, true, Ui.Style.GHOST, Theme.font(12))) open(Mode.RENAME, app.saves.slot(), p.name);
            if (ui.button("Delete", bx + 110, by, 100, 24, true, Ui.Style.GHOST, Theme.font(12))) open(Mode.DELETE, app.saves.slot(), "");
            // A click anywhere outside the panel and the badge folds it away again.
            if (ui.in.clicked() && !ui.hover(x0 - 12, Y - 4, total + 24, panelH + 4) && !ui.hover(BX, BY, BS, BS)) shown = false;
        } else {
            Draw.fillRound(g, bx, by, 100, 24, 6, new Color(0, 0, 0, 90));
            Draw.fillRound(g, bx + 110, by, 100, 24, 6, new Color(0, 0, 0, 90));
        }
        g.setComposite(old);
    }

    /** The folded badge: a little pixel bust with the slot number; hover shows the profile's name. */
    private void badge(Graphics2D g, Ui ui) {
        boolean hover = ui.hover(BX, BY, BS, BS);
        double pop = 1 + 0.08 * Math.sin(anim * Math.PI);
        double s = BS * pop, x = BX + (BS - s) / 2, y = BY + (BS - s) / 2;
        Draw.fillRound(g, x, y, s, s, 10, shown ? new Color(0x48352B) : new Color(0, 0, 0, hover ? 170 : 120));
        Draw.strokeRound(g, x + 0.5, y + 0.5, s - 1, s - 1, 10, shown || hover ? Theme.GOLD : Theme.BORDER_LIGHT, 2);
        Color c = shown || hover ? Theme.GOLD : Theme.TEXT_DIM, dark = Theme.shade(c, 0.55), light = Theme.shade(c, 1.25);
        // a little pixel bust: round head, neck, rounded shoulders; one shade darker on the right, a highlight top-left
        String[] bust = {
                "...####...",
                "..######..",
                "..######..",
                "..######..",
                "...####...",
                "....##....",
                ".########.",
                "##########",
                "##########",
        };
        double u = Math.round(s / 15.0), bw = 10 * u, ox = Math.round(x + (s - bw) / 2 - u), oy = Math.round(y + s * 0.2);
        for (int r = 0; r < bust.length; r++) {
            for (int col = 0; col < bust[r].length(); col++) {
                if (bust[r].charAt(col) != '#') continue;
                Color px = col >= 6 || (r >= 7 && col >= 7) ? dark : c;
                if ((r == 1 && col == 3) || (r == 2 && col == 3) || (r == 6 && col == 2)) px = light;
                Pix.box(g, ox + col * u, oy + r * u, u, u, px);
            }
        }
        Pix.box(g, x + s - 19, y + s - 19, 16, 16, new Color(0x1E1418));
        Pix.box(g, x + s - 19, y + s - 19, 16, 2, shown || hover ? Theme.GOLD : Theme.BORDER_LIGHT);
        Draw.textCentered(g, String.valueOf(app.saves.slot()), x + s - 11, y + s - 11, Theme.bold(12), Theme.TEXT);
        if (hover && !shown) {
            String name = label(app.profile, app.saves.slot());
            Draw.textRight(g, name, BX - 8, BY + BS / 2 + 5, Theme.bold(14), Theme.GOLD);
        }
        if (hover && ui.in.clicked()) {
            ui.in.consumeClick();
            shown = !shown;
        }
    }

    private void open(Mode m, int slot, String start) {
        mode = m;
        target = slot;
        name.setLength(0);
        name.append(start);
        error = "";
    }

    private void switchTo(int slot) {
        app.useSlot(slot);
        refresh();
        changed.run();
    }

    /** The dialog, drawn above everything else while open. */
    void renderDialog(Graphics2D g, Ui ui) {
        if (mode == Mode.NONE) return;
        g.setColor(new Color(5, 6, 10, 190));
        g.fillRect(0, 0, 1280, 720);
        double w = 520, h = 210, x = 640 - w / 2, y = 250;
        Draw.panel(g, x, y, w, h);
        boolean enter = ui.in.keyPressed(KeyEvent.VK_ENTER), esc = ui.in.keyPressed(KeyEvent.VK_ESCAPE);
        Profile p = target == app.saves.slot() ? app.profile : app.saves.peekProfile(target);
        boolean ok;
        switch (mode) {
            case CREATE, RENAME -> {
                app.textInputActive = true;
                Draw.shadowText(g, mode == Mode.CREATE ? "New profile in slot " + target : "Rename profile " + target, 640, y + 32, Theme.title(24), Theme.GOLD);
                Draw.textCentered(g, mode == Mode.CREATE ? "A fresh start: no unlocks, no Essence. Your other profiles stay as they are."
                        : "Only the name changes.", 640, y + 64, Theme.font(13), Theme.TEXT_DIM);
                ui.textField(name, x + 40, y + 84, w - 80, 38, "Profile " + target, 20);
                if (!error.isEmpty()) Draw.textCentered(g, error, 640, y + 138, Theme.font(13), Theme.BAD);
                ok = ui.button(mode == Mode.CREATE ? "Create" : "Rename", 640 - 170, y + h - 56, 160, 40, true, Ui.Style.PRIMARY) || enter;
                if (ok) {
                    String chosen = name.toString().strip();
                    if (mode == Mode.CREATE) {
                        app.createSlot(target, chosen);
                        changed.run();
                    } else {
                        app.profile.name = chosen;
                        app.saveProfile();
                    }
                    close();
                }
            }
            case DELETE -> {
                Draw.shadowText(g, "Delete " + label(p, target) + "?", 640, y + 32, Theme.title(24), Theme.BAD);
                List<String> lines = List.of("Its runs, unlocks, Essence and the run in progress are lost.",
                        "A copy is kept in the backups folder of the save folder.", summary(app, p, app.saves.slotHasRun(target)));
                for (int i = 0; i < lines.size(); i++) {
                    Draw.textCentered(g, lines.get(i), 640, y + 68 + i * 22, Theme.font(13), i == 2 ? Theme.TEXT : Theme.TEXT_DIM);
                }
                if (!error.isEmpty()) Draw.textCentered(g, error, 640, y + 138, Theme.font(13), Theme.BAD);
                if (ui.button("Delete for good", 640 - 170, y + h - 56, 160, 40, true, Ui.Style.DANGER)) delete();
            }
            default -> { }
        }
        if (mode != Mode.NONE && (ui.button("Cancel", 640 + 10, y + h - 56, 160, 40, true, Ui.Style.GHOST) || esc)) close();
    }

    private void delete() {
        int slot = target;
        try {
            app.saves.deleteSlot(slot);
        } catch (IOException e) {
            error = "Could not delete: " + e.getMessage();
            return;
        }
        if (slot == app.saves.slot()) {
            // Move to another profile if there is one; otherwise this slot starts over, empty.
            int other = 0;
            for (int i = 1; i <= app.saves.slotCount() && other == 0; i++) if (i != slot && app.saves.slotUsed(i)) other = i;
            if (other > 0) app.useSlot(other, false);
            else app.createSlot(slot, "", false);
        }
        close();
        changed.run();
    }

    private void close() {
        mode = Mode.NONE;
        app.textInputActive = false;
        refresh();
    }
}
