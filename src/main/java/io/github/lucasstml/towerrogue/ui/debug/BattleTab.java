package io.github.lucasstml.towerrogue.ui.debug;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.BattleCommand;
import io.github.lucasstml.towerrogue.battle.WavePlan;
import io.github.lucasstml.towerrogue.content.EnemyDef;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;
import io.github.lucasstml.towerrogue.ui.screens.BattleScreen;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static io.github.lucasstml.towerrogue.ui.debug.DevPanel.*;

/** Dev panel tab: every future wave with exact spawns, spawning, win/lose/clear, invulnerable castle, speed. */
final class BattleTab {
    private final DevScroll waves = new DevScroll();
    private final DevScroll enemies = new DevScroll();
    private int lane;
    private boolean bosses;

    void render(Graphics2D g, Ui ui, App app, DevPanel panel) {
        double x = X + 24, y = TOP + 26;
        if (!(app.screenShown() instanceof BattleScreen bs)) {
            heading(g, "No battle on screen", x, y);
            note(g, "Open a battle (Run tab: click a combat, elite or boss node) to use these tools.", x, y + 24);
            return;
        }
        Battle b = bs.battle();
        heading(g, "Battle", x, y);
        note(g, b.state().name().toLowerCase(Locale.ROOT) + " · wave " + b.wavesStarted() + "/" + b.totalWaves() + " · HP " + b.hp() + "/" + b.maxHp()
                + " · mana " + b.mana() + " · tick " + b.tick(), x + 70, y);
        y += 12;
        boolean live = b.state() != Battle.State.WON && b.state() != Battle.State.LOST;
        if (btn(ui, "Win battle", x, y, 110, live, Ui.Style.PRIMARY)) bs.devSubmit(new BattleCommand.Dev("win", "", 0));
        if (btn(ui, "Lose battle", x + 116, y, 110, live, Ui.Style.DANGER)) bs.devSubmit(new BattleCommand.Dev("lose", "", 0));
        if (btn(ui, "Clear the wave", x + 232, y, 130, live)) bs.devSubmit(new BattleCommand.Dev("clear", "", 0));
        boolean inv = b.devInvulnerable();
        if (btn(ui, inv ? "Castle invulnerable: on" : "Castle invulnerable: off", x + 368, y, 200, live, inv ? Ui.Style.PRIMARY : Ui.Style.GHOST)) {
            bs.devSubmit(new BattleCommand.Dev("invulnerable", "", 0));
        }
        y += 32;
        Draw.textLeftMid(g, "Speed", x, y + 12, LABEL, Theme.TEXT);
        int[] speeds = {1, 2, 3, 5, 10};
        for (int i = 0; i < speeds.length; i++) {
            if (btn(ui, speeds[i] + "x", x + 60 + i * 56, y, 50, true, bs.devSpeedNow() == speeds[i] ? Ui.Style.PRIMARY : Ui.Style.GHOST)) bs.devSpeed(speeds[i]);
        }
        note(g, "Same outcome at any speed.", x + 350, y + 17);
        y += 40;

        heading(g, "Spawn", x, y + 14);
        int lanes = b.map().laneCount();
        for (int i = 0; i < lanes; i++) {
            if (btn(ui, "Lane " + (i + 1), x + 70 + i * 76, y, 70, true, i == lane ? Ui.Style.PRIMARY : Ui.Style.GHOST)) lane = i;
        }
        lane = Math.min(lane, lanes - 1);
        double bx = x + 80 + lanes * 76;
        if (btn(ui, "Enemies", bx, y, 90, true, bosses ? Ui.Style.GHOST : Ui.Style.PRIMARY)) {
            bosses = false;
            enemies.reset();
        }
        if (btn(ui, "Bosses", bx + 96, y, 90, true, bosses ? Ui.Style.PRIMARY : Ui.Style.GHOST)) {
            bosses = true;
            enemies.reset();
        }
        y += 32;
        List<EnemyDef> list = new ArrayList<>();
        for (EnemyDef e : app.content.enemies()) if (e.boss() == bosses) list.add(e);
        double w = 560, h = BOTTOM - y, cw = (w - 12) / 3, rh = 27;
        double start = enemies.begin(g, ui, x, y, w, h, Math.ceil(list.size() / 3.0) * rh);
        boolean inside = ui.hover(x, y, w, h);
        for (int i = 0; i < list.size(); i++) {
            EnemyDef e = list.get(i);
            double ix = x + (i % 3) * cw, iy = start + (i / 3) * rh;
            if (!enemies.visible(iy, rh)) continue;
            if (btn(ui, Draw.ellipsize(g, e.name(), BTN, cw - 16), ix, iy, cw - 6, live && inside)) {
                bs.devSubmit(new BattleCommand.Dev("spawn", e.id(), lane));
            }
            if (inside && ui.hover(ix, iy, cw - 6, 24)) ui.tooltip(e.name(), List.of(e.id() + (e.flying() ? " · flying" : "")));
        }
        enemies.end(g);

        wavesList(g, ui, app, b, X + 620, TOP + 12, W - 634, BOTTOM - TOP - 12);
    }

    /** One line per group of identical spawns (same enemy, lane and affixes, back to back). */
    private void wavesList(Graphics2D g, Ui ui, App app, Battle b, double x, double y, double w, double h) {
        heading(g, "Waves from here on", x, y + 14);
        List<String[]> lines = new ArrayList<>();
        for (int i = Math.max(0, b.wavesStarted() - 1); i < b.totalWaves(); i++) {
            WavePlan p = b.waves().get(i);
            lines.add(new String[]{"Wave " + (i + 1) + (i < b.wavesStarted() ? " (current)" : "") + " · " + p.spawns().size() + " enemies", "h"});
            List<WavePlan.Spawn> s = p.spawns();
            for (int k = 0; k < s.size(); ) {
                int j = k;
                WavePlan.Spawn a = s.get(k);
                while (j + 1 < s.size() && s.get(j + 1).enemyId().equals(a.enemyId()) && s.get(j + 1).lane() == a.lane()
                        && s.get(j + 1).affixes().equals(a.affixes())) j++;
                String name = app.content.hasEnemy(a.enemyId()) ? app.content.enemy(a.enemyId()).name() : a.enemyId();
                String time = j > k ? fmt(a.time()) + "-" + fmt(s.get(j).time()) + "s" : fmt(a.time()) + "s";
                String affix = a.affixes().isEmpty() ? "" : "  [" + String.join(", ", a.affixes()) + "]";
                lines.add(new String[]{time + "  " + name + " x" + (j - k + 1) + "  lane " + (a.lane() + 1) + "  hp x" + fmt(a.hpScale()) + affix,
                        app.content.hasEnemy(a.enemyId()) && app.content.enemy(a.enemyId()).boss() ? "b" : a.affixes().isEmpty() ? "" : "e"});
                k = j + 1;
            }
        }
        double top = y + 26, rh = 19;
        double start = waves.begin(g, ui, x, top, w, h - 26, lines.size() * rh);
        Draw.fillRound(g, x, top, w, h - 26, 6, new Color(0, 0, 0, 60));
        for (int i = 0; i < lines.size(); i++) {
            double ly = start + i * rh;
            if (!waves.visible(ly, rh)) continue;
            String[] l = lines.get(i);
            Color c = switch (l[1]) {
                case "h" -> Theme.GOLD;
                case "b" -> Theme.BOSS;
                case "e" -> Theme.ELITE;
                default -> Theme.TEXT_DIM;
            };
            Draw.text(g, Draw.ellipsize(g, l[0], l[1].equals("h") ? LABEL : SMALL, w - 24), x + (l[1].equals("h") ? 8 : 20), ly + 14, l[1].equals("h") ? LABEL : SMALL, c);
        }
        waves.end(g);
    }

    private static String fmt(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }
}
