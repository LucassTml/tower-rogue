package io.github.lucasstml.towerrogue.ui.debug;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.battle.BattleCommand;
import io.github.lucasstml.towerrogue.battle.Enemy;
import io.github.lucasstml.towerrogue.battle.Tower;
import io.github.lucasstml.towerrogue.content.AffixDef;
import io.github.lucasstml.towerrogue.content.DamageType;
import io.github.lucasstml.towerrogue.content.EffectDef;
import io.github.lucasstml.towerrogue.content.OnHitDef;
import io.github.lucasstml.towerrogue.content.Stat;
import io.github.lucasstml.towerrogue.content.StatusType;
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

/**
 * Dev panel tab: everything about one tower and one enemy of the battle on screen (every computed stat and
 * where its modifiers come from), editing them, board toggles (all ranges, rocks) and a log of recent damage.
 * Edits are dev battle commands, so they are logged and replays stay exact.
 */
final class InspectTab {
    private final DevScroll towers = new DevScroll();
    private final DevScroll enemies = new DevScroll();
    private final DevScroll towerInfo = new DevScroll();
    private final DevScroll enemyInfo = new DevScroll();
    private final DevScroll log = new DevScroll();
    private int towerId = -1, enemyId = -1;
    private boolean showLog;

    void render(Graphics2D g, Ui ui, App app) {
        double x = X + 24, y = TOP + 26;
        if (!(app.screenShown() instanceof BattleScreen bs)) {
            heading(g, "No battle on screen", x, y);
            note(g, "Open a battle to inspect its towers and enemies.", x, y + 24);
            return;
        }
        Battle b = bs.battle();
        if (bs.devSelectedTower() != null) towerId = bs.devSelectedTower().id;
        boolean live = b.state() != Battle.State.WON && b.state() != Battle.State.LOST;
        heading(g, "Board", x, y);
        double bx = x + 64;
        if (btn(ui, BattleScreen.devShowRanges ? "All ranges: on" : "All ranges: off", bx, y - 16, 130, true,
                BattleScreen.devShowRanges ? Ui.Style.PRIMARY : Ui.Style.GHOST)) BattleScreen.devShowRanges = !BattleScreen.devShowRanges;
        if (btn(ui, b.devRocksGone() ? "Rocks: removed" : "Rocks: on", bx + 136, y - 16, 120, live, b.devRocksGone() ? Ui.Style.PRIMARY : Ui.Style.GHOST)) {
            bs.devSubmit(new BattleCommand.Dev("rocks", "", 0));
        }
        if (btn(ui, showLog ? "Damage log: on" : "Damage log: off", bx + 262, y - 16, 140, true, showLog ? Ui.Style.PRIMARY : Ui.Style.GHOST)) {
            showLog = !showLog;
            b.recordDamage(showLog);
        }
        note(g, "No fog in this game: only rocks block the board. Select a tower on the board or below.", bx + 412, y);
        y += 16;

        Tower t = null;
        for (Tower o : b.towers()) if (o.id == towerId) t = o;
        Enemy e = null;
        for (Enemy o : b.enemies()) if (o.alive && o.id == enemyId) e = o;

        double listW = 250, colTop = y;
        y = towerList(g, ui, b, x, colTop, listW, 200);
        enemyList(g, ui, b, x, y + 8, listW, BOTTOM - y - 8);
        double mx = x + listW + 16, mw = 440;
        if (showLog) {
            damageLog(g, ui, b, mx, colTop, W - (mx - X) - 24, BOTTOM - colTop);
            return;
        }
        towerPanel(g, ui, bs, b, t, mx, colTop, mw, BOTTOM - colTop, live);
        enemyPanel(g, ui, bs, b, e, mx + mw + 14, colTop, W - (mx + mw + 14 - X) - 24, BOTTOM - colTop, live);
    }

    private double towerList(Graphics2D g, Ui ui, Battle b, double x, double y, double w, double h) {
        Draw.text(g, "Towers (" + b.towers().size() + ")", x, y + 14, LABEL, Theme.GOLD);
        double top = y + 22, rh = 24;
        double start = towers.begin(g, ui, x, top, w, h - 22, b.towers().size() * rh);
        boolean inside = ui.hover(x, top, w, h - 22);
        for (int i = 0; i < b.towers().size(); i++) {
            Tower o = b.towers().get(i);
            double iy = start + i * rh;
            if (!towers.visible(iy, rh)) continue;
            String label = Draw.ellipsize(g, "#" + o.id + " " + o.def.name() + " Lv" + o.level(), BTN, w - 20);
            if (ui.button(label, x, iy, w - 10, 22, inside, o.id == towerId ? Ui.Style.PRIMARY : Ui.Style.GHOST, BTN) && inside) towerId = o.id;
        }
        towers.end(g);
        return y + h;
    }

    private void enemyList(Graphics2D g, Ui ui, Battle b, double x, double y, double w, double h) {
        List<Enemy> alive = new ArrayList<>();
        for (Enemy o : b.enemies()) if (o.alive) alive.add(o);
        Draw.text(g, "Enemies (" + alive.size() + ")", x, y + 14, LABEL, Theme.GOLD);
        double top = y + 22, rh = 24;
        double start = enemies.begin(g, ui, x, top, w, h - 22, alive.size() * rh);
        boolean inside = ui.hover(x, top, w, h - 22);
        for (int i = 0; i < alive.size(); i++) {
            Enemy o = alive.get(i);
            double iy = start + i * rh;
            if (!enemies.visible(iy, rh)) continue;
            String label = Draw.ellipsize(g, "#" + o.id + " " + (o.elite() ? "Elite " : "") + o.def.name() + " " + Math.round(o.hpFraction() * 100) + "%", BTN, w - 20);
            Ui.Style st = o.id == enemyId ? Ui.Style.PRIMARY : o.boss() ? Ui.Style.DANGER : Ui.Style.GHOST;
            if (ui.button(label, x, iy, w - 10, 22, inside, st, BTN) && inside) enemyId = o.id;
        }
        enemies.end(g);
    }

    private void towerPanel(Graphics2D g, Ui ui, BattleScreen bs, Battle b, Tower t, double x, double y, double w, double h, boolean live) {
        Draw.fillRound(g, x, y, w, h, 8, new Color(0, 0, 0, 60));
        if (t == null) {
            note(g, "Pick a tower.", x + 12, y + 22);
            return;
        }
        Draw.text(g, "#" + t.id + " " + t.def.name() + " · Lv " + t.level() + (t.branch() != null ? " · " + t.branch().name() : "")
                + (t.onRune ? " · rune" : ""), x + 10, y + 20, LABEL, Theme.TEXT);
        // edit row
        double ey = y + 30;
        String[][] edits = {{"Dmg x2", "damage", "200"}, {"Dmg /2", "damage", "50"}, {"Speed x2", "cooldown", "50"}, {"Range x1.5", "range", "150"}};
        for (int i = 0; i < edits.length; i++) {
            if (btn(ui, edits[i][0], x + 10 + i * 84, ey, 80, live)) bs.devSubmit(new BattleCommand.Dev("towerMul", t.id + ":" + edits[i][1], Integer.parseInt(edits[i][2])));
        }
        if (btn(ui, "Reset", x + 10 + 4 * 84, ey, 70, live, Ui.Style.GHOST)) bs.devSubmit(new BattleCommand.Dev("towerReset", String.valueOf(t.id), 0));

        List<String[]> lines = new ArrayList<>();
        lines.add(new String[]{"Now", "h"});
        lines.add(new String[]{String.format(Locale.ROOT, "Damage %.1f per hit · %.2f attacks/s · %.0f DPS (est.)", t.effectiveDamage(), 1 / t.effectiveCooldown(), t.estimatedDps()), ""});
        lines.add(new String[]{String.format(Locale.ROOT, "Range %.2f · hits flyers: %s · kills %d · dealt %d", t.range(), t.hitsAir() ? "yes" : "no", t.kills(), Math.round(t.damageDealt())), ""});
        for (String s : t.debugState()) lines.add(new String[]{s, ""});
        for (OnHitDef o : t.onHit()) lines.add(new String[]{"On hit: " + o.describe(), ""});
        lines.add(new String[]{"Stat sheet (base -> now)", "h"});
        for (Stat s : Stat.values()) {
            double now = t.stats().get(s), base = t.def.baseStat(s);
            if (now == s.defaultValue && base == s.defaultValue) continue;
            lines.add(new String[]{String.format(Locale.ROOT, "%-18s %8s -> %s", s.label, num(base), num(now)), now != base ? "c" : ""});
        }
        lines.add(new String[]{"Modifiers and where they come from", "h"});
        List<String[]> src = b.statSources(t);
        if (src.isEmpty()) lines.add(new String[]{"none", ""});
        for (String[] m : src) lines.add(new String[]{m[0] + ": " + m[1], ""});
        list(g, ui, towerInfo, lines, x, ey + 30, w, h - (ey + 30 - y));
    }

    private void enemyPanel(Graphics2D g, Ui ui, BattleScreen bs, Battle b, Enemy e, double x, double y, double w, double h, boolean live) {
        Draw.fillRound(g, x, y, w, h, 8, new Color(0, 0, 0, 60));
        if (e == null) {
            note(g, "Pick an enemy.", x + 12, y + 22);
            return;
        }
        Draw.text(g, Draw.ellipsize(g, "#" + e.id + " " + (e.elite() ? "Elite " : "") + e.def.name() + " (" + e.def.id() + ")", LABEL, w - 20), x + 10, y + 20, LABEL,
                e.boss() ? Theme.BOSS : Theme.TEXT);
        double ey = y + 30;
        int[] pct = {100, 50, 10, 1, 0};
        String[] names = {"HP 100%", "50%", "10%", "1%", "Kill"};
        double bw = (w - 20 - 4 * 6) / 5;
        for (int i = 0; i < pct.length; i++) {
            if (btn(ui, names[i], x + 10 + i * (bw + 6), ey, bw, live, i == 4 ? Ui.Style.DANGER : Ui.Style.NORMAL)) {
                bs.devSubmit(new BattleCommand.Dev("enemyHp", String.valueOf(e.id), pct[i]));
            }
        }
        List<String[]> lines = new ArrayList<>();
        lines.add(new String[]{"Now", "h"});
        lines.add(new String[]{String.format(Locale.ROOT, "HP %.0f / %.0f · shield %.0f / %.0f · scale x%.2f", e.hp, e.maxHp, e.shield, e.maxShield, e.scale), ""});
        lines.add(new String[]{String.format(Locale.ROOT, "Armor %.1f (-%.1f shred) · speed %.2f (base %.2f, x%.2f)", e.armor, e.status.armorReduction(), e.currentSpeed, e.baseSpeed, e.speedMult), ""});
        lines.add(new String[]{String.format(Locale.ROOT, "Road %.0f%% · lane %d · wave %d · form %d%s%s", e.progress() * 100, e.laneIndex() + 1, e.wave + 1, e.form,
                e.flying() ? " · flying" : "", e.sieging ? " · SIEGE " + num(b.siegeDps(e)) + " HP/s" : ""), e.sieging ? "c" : ""});
        if (e.invulnerable > 0 || e.hidden > 0 || e.ghost > 0 || e.rooted > 0 || e.hpFloor > 0) {
            lines.add(new String[]{String.format(Locale.ROOT, "Immune %.1fs · hidden %.1fs · ghost %.1fs · rooted %.1fs · HP floor %.0f",
                    e.invulnerable, e.hidden, e.ghost, e.rooted, e.hpFloor), "c"});
        }
        if (e.ward() != null) lines.add(new String[]{"Ward: " + e.ward().describe(), "c"});
        lines.add(new String[]{"Damage taken", "h"});
        StringBuilder res = new StringBuilder();
        for (DamageType d : DamageType.values()) res.append(d.label).append(' ').append(Math.round((1 - e.resistance(d)) * (1 + e.status.vulnerability()) * 100)).append("%  ");
        lines.add(new String[]{res.toString().trim(), ""});
        lines.add(new String[]{"Status", "h"});
        StringBuilder st = new StringBuilder();
        for (StatusType s : StatusType.values()) {
            if (e.status.has(s)) st.append(s.label).append("  ");
        }
        lines.add(new String[]{st.isEmpty() ? "none" : st.toString().trim(), ""});
        lines.add(new String[]{String.format(Locale.ROOT, "Burn stacks %d · poison stacks %d · slow %.0f%% · vulnerable %+.0f%%", e.status.burnStacks(), e.status.poisonStacks(),
                e.status.slowMagnitude() * 100, e.status.vulnerability() * 100), ""});
        StringBuilder sr = new StringBuilder();
        for (StatusType s : StatusType.values()) {
            double r = e.statusResistance(s);
            if (r != 0) sr.append(s.label).append(' ').append(Math.round(r * 100)).append("%  ");
        }
        if (!sr.isEmpty()) lines.add(new String[]{"Status resistance: " + sr.toString().trim(), ""});
        lines.add(new String[]{"Abilities", "h"});
        for (EffectDef a : e.def.abilities()) lines.add(new String[]{a.type() + " " + a.params(), ""});
        for (AffixDef a : e.affixes) lines.add(new String[]{"Affix " + a.name() + ": " + a.description(), "c"});
        lines.add(new String[]{"Base: hp " + num(e.def.hp()) + " · speed " + num(e.def.speed()) + " · leak " + e.def.leak() + " · mana " + e.def.mana(), ""});
        list(g, ui, enemyInfo, lines, x, ey + 30, w, h - (ey + 30 - y));
    }

    private void damageLog(Graphics2D g, Ui ui, Battle b, double x, double y, double w, double h) {
        List<Battle.DamageEvent> events = b.damageLog();
        List<String[]> lines = new ArrayList<>();
        lines.add(new String[]{"Newest first (" + events.size() + " kept, at most 300) · " + (b.towers().isEmpty() ? "no towers" : "tick " + b.tick()), "h"});
        for (int i = events.size() - 1; i >= 0; i--) {
            Battle.DamageEvent d = events.get(i);
            String what = d.blocked() ? "IMMUNE" : String.format(Locale.ROOT, "%.1f", d.dealt());
            String tags = (d.crit() ? " crit" : "") + (d.dot() ? " dot" : "") + (d.killed() ? " KILL" : "");
            lines.add(new String[]{String.format(Locale.ROOT, "t%-6d %-22s -> #%d %-18s %-8s %s%s", d.tick(), d.source(), d.targetId(), d.target(), d.type().label, what, tags),
                    d.killed() || d.blocked() ? "c" : ""});
        }
        if (events.isEmpty()) lines.add(new String[]{"Nothing yet: let the battle run with the log on.", ""});
        list(g, ui, log, lines, x, y, w, h);
    }

    private static void list(Graphics2D g, Ui ui, DevScroll scroll, List<String[]> lines, double x, double y, double w, double h) {
        double rh = 17;
        double start = scroll.begin(g, ui, x, y, w, h, lines.size() * rh + 8);
        for (int i = 0; i < lines.size(); i++) {
            double ly = start + 4 + i * rh;
            if (!scroll.visible(ly, rh)) continue;
            String[] l = lines.get(i);
            boolean head = l[1].equals("h");
            Color c = head ? Theme.GOLD : l[1].equals("c") ? Theme.TEXT : Theme.TEXT_DIM;
            Draw.text(g, Draw.ellipsize(g, l[0], head ? LABEL : SMALL, w - 24), x + (head ? 8 : 16), ly + 13, head ? LABEL : SMALL, c);
        }
        scroll.end(g);
    }

    private static String num(double v) {
        if (Math.abs(v - Math.rint(v)) < 1e-6) return String.valueOf((long) Math.rint(v));
        return String.format(Locale.ROOT, "%.2f", v);
    }
}
