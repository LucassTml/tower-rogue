package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.audio.Sfx;
import io.github.lucasstml.towerrogue.audio.Audio;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Lang;
import io.github.lucasstml.towerrogue.ui.Settings;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Color;
import java.awt.Graphics2D;

/** Settings dialog, opened with {@link App#openSettings()} above any screen. */
public final class SettingsOverlay {
    private static final double X = 330, W = 620, Y = 30, H = 660, ROW = 47;

    private boolean open;

    public void open() {
        open = true;
    }

    public boolean isOpen() {
        return open;
    }

    public void render(Graphics2D g, Ui ui, App app, boolean closeKey) {
        Settings s = app.settings;
        g.setColor(new Color(5, 6, 10, 200));
        g.fillRect(0, 0, 1280, 720);
        Draw.panel(g, X, Y, W, H);
        Draw.shadowText(g, "Settings", 640, Y + 40, Theme.title(30), Theme.GOLD);

        double y = Y + 70;
        s.language = language(g, ui, y, s.language);
        Lang.use(s.language);
        s.music = slider(g, ui, y += ROW, "Music", "M silences everything", s.music);
        double before = s.sounds;
        s.sounds = slider(g, ui, y += ROW, "Sound effects", "Battle, menus and jingles", s.sounds);
        if (s.sounds != before) {
            Audio.volumes(s.music, s.sounds);
            Audio.play(Sfx.COIN);
        }
        s.muteInBackground = toggle(g, ui, y += ROW, "Mute in background", "Silence when the window loses focus", s.muteInBackground);
        s.damageNumbers = toggle(g, ui, y += ROW, "Damage numbers", "Floating numbers on hits", s.damageNumbers);
        s.shake = slider(g, ui, y += ROW, "Screen shake", "Camera kick on big hits", s.shake);
        s.particles = slider(g, ui, y += ROW, "Particles", "Lower this if battles stutter", s.particles);
        s.defaultSpeed = speed(g, ui, y += ROW, s.defaultSpeed);
        s.autoWaves = toggle(g, ui, y += ROW, "Auto-start waves", "Call the next wave by itself", s.autoWaves);
        s.pauseOnFocusLoss = toggle(g, ui, y += ROW, "Pause in background", "Pause when the window loses focus", s.pauseOnFocusLoss);
        s.fullscreen = toggle(g, ui, y + ROW, "Start in fullscreen", "F11 switches at any time", s.fullscreen);

        if (ui.button("Done", 640 - 90, Y + H - 62, 180, 44, true, Ui.Style.PRIMARY) || closeKey) {
            open = false;
            app.settingsChanged();
        }
    }

    private static void label(Graphics2D g, double y, String name, String hint) {
        Draw.fillRound(g, X + 26, y, W - 52, ROW - 8, 8, new Color(0, 0, 0, 60));
        Draw.text(g, name, X + 42, y + 18, Theme.bold(16), Theme.TEXT);
        Draw.text(g, hint, X + 42, y + 33, Theme.font(12), Theme.TEXT_FAINT);
    }

    private static boolean toggle(Graphics2D g, Ui ui, double y, String name, String hint, boolean on) {
        label(g, y, name, hint);
        return ui.button(on ? "On" : "Off", X + W - 144, y + 4, 100, 32, true, on ? Ui.Style.PRIMARY : Ui.Style.GHOST) != on;
    }

    /** Ten steps, set by clicking, dragging or the mouse wheel. */
    private static double slider(Graphics2D g, Ui ui, double y, String name, String hint, double v) {
        label(g, y, name, hint);
        double x = X + W - 294, w = 180, cy = y + 20;
        int cells = 10, filled = (int) Math.round(v * cells);
        if (ui.hover(x - 8, y + 4, w + 16, 38)) {
            if (ui.in.leftDown) filled = (int) Math.round((ui.in.mx - x) / w * cells);
            else filled -= ui.in.wheel;
            filled = Math.max(0, Math.min(cells, filled));
        }
        for (int i = 0; i < cells; i++) {
            g.setColor(i < filled ? Theme.GOLD : Theme.BORDER);
            g.fillRect((int) (x + i * w / cells), (int) cy - 9, (int) (w / cells) - 3, 18);
        }
        Draw.textRight(g, filled == 0 ? "Off" : filled * 10 + "%", X + W - 44, cy + 6, Theme.bold(15), Theme.TEXT);
        return filled / (double) cells;
    }

    private static String language(Graphics2D g, Ui ui, double y, String code) {
        label(g, y, "Language", "Idioma do jogo");
        for (int i = 0; i < Lang.CODES.size(); i++) {
            double x = X + W - 44 - (Lang.CODES.size() - i) * 112 + 6;
            boolean on = Lang.CODES.get(i).equals(code);
            if (ui.button(Lang.NAMES.get(i), x, y + 4, 106, 32, true, on ? Ui.Style.PRIMARY : Ui.Style.GHOST)) code = Lang.CODES.get(i);
        }
        return code;
    }

    private static int speed(Graphics2D g, Ui ui, double y, int v) {
        label(g, y, "Battle speed", "Speed each battle starts with");
        for (int i = 1; i <= Settings.MAX_SPEED; i++) {
            double x = X + W - 44 - (Settings.MAX_SPEED - i + 1) * 56 + 6;
            if (ui.button(i + "x", x, y + 4, 50, 32, true, i == v ? Ui.Style.PRIMARY : Ui.Style.GHOST)) v = i;
        }
        return v;
    }
}
