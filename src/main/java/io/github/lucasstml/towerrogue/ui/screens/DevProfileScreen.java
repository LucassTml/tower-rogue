package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.AchievementDef;
import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.content.CharacterDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.PowerDef;
import io.github.lucasstml.towerrogue.content.RelicDef;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.meta.Profile;
import io.github.lucasstml.towerrogue.meta.TowerMastery;
import io.github.lucasstml.towerrogue.save.SaveManager;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Screen;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Dev mode: builds a profile by hand (unlocks, Essence, wins, difficulty, tower mastery, achievements)
 * or from zero, and writes it into the slot in use or into a new slot.
 */
public final class DevProfileScreen implements Screen {
    private static final double X = 30, Y = 64, W = 1220, H = 640, LW = 380;
    private static final List<String> TABS = List.of("Towers", "Relics", "Powers", "Heroes", "Areas", "Achievements");

    /** One toggle of the right-hand list. */
    private record Item(String id, String name, boolean achievement) {
    }

    private final App app;
    private final Scroll scroll = new Scroll();
    private Profile draft;
    private int tab;
    private int towerLevel;
    private String note = "";
    private double time;

    public DevProfileScreen(App app) {
        this.app = app;
        this.draft = copy(app.profile);
        this.towerLevel = 0;
    }

    /** A deep copy through the save format, so the draft never touches the live profile. */
    private static Profile copy(Profile p) {
        return SaveManager.copyProfile(p);
    }

    @Override
    public void update(double dt) {
        time += dt;
    }

    @Override
    public void render(Graphics2D g, Ui ui, double frameDt) {
        Widgets.background(g, time, Theme.BAD);
        boolean leave = MetaUi.header(g, ui, app, "Dev: custom profile", Theme.BAD);
        left(g, ui);
        right(g, ui);
        if (leave || !app.settings.dev) app.toMainMenu();
    }

    // ================================================================== numbers and actions

    private void left(Graphics2D g, Ui ui) {
        Draw.panel(g, X, Y, LW, H);
        double x = X + 18, y = Y + 18;
        Draw.text(g, "Draft: " + ProfileSlots.label(draft, app.saves.slot()), x, y + 14, Theme.bold(16), Theme.TEXT);
        Draw.text(g, ProfileSlots.summary(app, draft, false), x, y + 34, Theme.font(12), Theme.TEXT_DIM);
        y += 54;
        draft.essence = (int) stepper(g, ui, "Essence", draft.essence, new long[]{-1000, -100, 100, 1000, 10000}, x, y, 0, 9_999_999);
        draft.totalEssence = Math.max(draft.totalEssence, draft.essence);
        y += 56;
        int wins = (int) stepper(g, ui, "Wins", draft.wins, new long[]{-5, -1, 1, 5, 15}, x, y, 0, 9999);
        if (wins != draft.wins) {
            draft.stats.set("wins", wins);
            draft.wins = wins;
            draft.runs = Math.max(draft.runs, wins);
            draft.stats.set("runs", Math.max(draft.stats.get("runs"), draft.runs));
        }
        y += 56;
        draft.runs = (int) stepper(g, ui, "Runs", draft.runs, new long[]{-5, -1, 1, 5, 20}, x, y, draft.wins, 9999);
        y += 56;
        int max = app.content.balance().maxDifficulty();
        draft.maxDifficulty = (int) stepper(g, ui, "Difficulty open", draft.maxDifficulty, new long[]{-1, 1}, x, y, 0, max);
        Draw.textRight(g, DifficultyBar.name(app, draft.maxDifficulty), X + LW - 18, y + 14, Theme.bold(14), DifficultyBar.color(draft.maxDifficulty));
        y += 56;
        towerLevel = (int) stepper(g, ui, "Tower mastery (all)", towerLevel, new long[]{-1, 1}, x, y, 0, TowerMastery.MAX_LEVEL);
        Draw.textRight(g, "level " + towerLevel, X + LW - 18, y + 14, Theme.bold(14), Theme.TEXT);
        if (ui.button("Set", x + 250, y + 22, 90, 26, true, Ui.Style.NORMAL, Theme.bold(13))) {
            for (TowerDef t : app.content.towers()) {
                if (towerLevel == 0) draft.towerXp.remove(t.id());
                else draft.towerXp.put(t.id(), TowerMastery.xpFor(towerLevel));
            }
            draft.skins.clear();
            note = "Every tower at mastery level " + towerLevel + ".";
        }
        y += 64;
        double bw = (LW - 46) / 2;
        if (ui.button("Start from zero", x, y, bw, 32, true, Ui.Style.DANGER, Theme.bold(13))) {
            String name = draft.name;
            draft = new Profile();
            draft.name = name;
            note = "Draft reset: nothing unlocked.";
        }
        if (ui.button("Copy this slot", x + bw + 10, y, bw, 32, true, Ui.Style.GHOST, Theme.bold(13))) {
            draft = copy(app.profile);
            note = "Draft copied from slot " + app.saves.slot() + ".";
        }
        y += 40;
        if (ui.button("Unlock everything", x, y, bw, 32, true, Ui.Style.GHOST, Theme.bold(13))) {
            for (Item it : all()) if (!it.achievement()) draft.unlocked.add(it.id());
            draft.unlocked.add("act4");
            draft.unlocked.add("act5");
            note = "Every item, hero and area unlocked.";
        }
        if (ui.button("Every achievement", x + bw + 10, y, bw, 32, true, Ui.Style.GHOST, Theme.bold(13))) {
            for (AchievementDef a : app.content.achievements()) grant(a);
            note = "Every achievement and its unlocks.";
        }

        double by = Y + H - 96;
        Draw.text(g, Draw.ellipsize(g, note, Theme.font(13), LW - 36), x, by - 10, Theme.font(13), Theme.GOOD);
        if (ui.button("Apply to slot " + app.saves.slot(), x, by, LW - 36, 34, true, Ui.Style.PRIMARY, Theme.bold(14))) {
            app.replaceProfile(copy(draft));
            note = "Slot " + app.saves.slot() + " now holds the draft.";
        }
        int free = freeSlot();
        if (ui.button("Write to new slot " + free, x, by + 42, LW - 36, 34, true, Ui.Style.NORMAL, Theme.bold(14))) {
            Profile p = copy(draft);
            if (p.name.isBlank()) p.name = "Dev " + free;
            app.createSlot(free, p.name);
            app.replaceProfile(p);
            note = "Written to slot " + free + ", now in use.";
        }
    }

    /** First slot with no profile, past the three normal ones if they are full. */
    private int freeSlot() {
        for (int i = 1; i < 10; i++) if (!app.saves.slotUsed(i) && i != app.saves.slot()) return i;
        return 9;
    }

    private void grant(AchievementDef a) {
        draft.achievements.add(a.id());
        draft.unlocked.addAll(a.unlocks());
    }

    /** A label, the value and a row of step buttons; returns the new value. */
    private long stepper(Graphics2D g, Ui ui, String label, long value, long[] steps, double x, double y, long min, long max) {
        Draw.text(g, label, x, y + 14, Theme.bold(14), Theme.TEXT_DIM);
        if (!label.startsWith("Difficulty") && !label.startsWith("Tower")) {
            Draw.textRight(g, MetaUi.exact(value), X + LW - 18, y + 14, Theme.bold(15), Theme.TEXT);
        }
        double bx = x, bw = Math.min(62, (LW - 36 - 100) / steps.length - 4);
        for (long s : steps) {
            String t = (s > 0 ? "+" : "") + (Math.abs(s) >= 1000 ? s / 1000 + "k" : String.valueOf(s));
            if (ui.button(t, bx, y + 22, bw, 26, true, Ui.Style.GHOST, Theme.bold(12))) value = Math.max(min, Math.min(max, value + s));
            bx += bw + 4;
        }
        return value;
    }

    // ================================================================== toggles

    private List<Item> items(int tab) {
        Content c = app.content;
        List<Item> out = new ArrayList<>();
        switch (tab) {
            case 0 -> { for (TowerDef t : c.towers()) if (t.locked()) out.add(new Item(t.id(), t.name(), false)); }
            case 1 -> { for (RelicDef t : c.relics()) if (t.locked()) out.add(new Item(t.id(), t.name(), false)); }
            case 2 -> { for (PowerDef t : c.powers()) if (t.locked()) out.add(new Item(t.id(), t.name(), false)); }
            case 3 -> { for (CharacterDef t : c.characters()) if (t.locked()) out.add(new Item(t.id(), Pix.heroName(t), false)); }
            case 4 -> {
                for (ActDef a : c.acts()) if (a.locked()) out.add(new Item(a.id(), a.name(), false));
                out.add(new Item("act4", "Act 4", false));
                out.add(new Item("act5", "Act 5", false));
                for (AchievementDef a : c.achievements()) {
                    for (String u : a.unlocks()) {
                        if (!c.hasTower(u) && !c.hasRelic(u) && !c.hasPower(u) && !c.hasCharacter(u) && !c.hasBiome(u)
                                && !u.equals("act4") && !u.equals("act5") && out.stream().noneMatch(i -> i.id().equals(u))) {
                            out.add(new Item(u, MetaUi.fromId(u.replace(':', ' ')), false));
                        }
                    }
                }
            }
            default -> { for (AchievementDef a : c.achievements()) out.add(new Item(a.id(), a.name(), true)); }
        }
        return out;
    }

    private List<Item> all() {
        List<Item> out = new ArrayList<>();
        for (int i = 0; i < 5; i++) out.addAll(items(i));
        return out;
    }

    private boolean on(Item it) {
        return it.achievement() ? draft.achievements.contains(it.id()) : draft.unlocked.contains(it.id());
    }

    private void right(Graphics2D g, Ui ui) {
        double x = X + LW + 12, w = W - LW - 12;
        Draw.panel(g, x, Y, w, H);
        int old = tab;
        tab = MetaUi.tabs(g, ui, TABS, tab, x + 12, Y + 12, w - 24);
        if (old != tab) scroll.reset();
        List<Item> list = items(tab);
        long n = list.stream().filter(this::on).count();
        Draw.text(g, n + " / " + list.size() + " on", x + 16, Y + 70, Theme.bold(14), Theme.TEXT_DIM);
        if (ui.button("All", x + w - 196, Y + 54, 86, 26, true, Ui.Style.GHOST, Theme.bold(12))) {
            for (Item it : list) set(it, true);
        }
        if (ui.button("None", x + w - 102, Y + 54, 86, 26, true, Ui.Style.GHOST, Theme.bold(12))) {
            for (Item it : list) set(it, false);
        }
        boolean blocked = MetaUi.blocked(ui);
        int cols = 3;
        double rh = 30, cw = (w - 40) / cols, top = scroll.begin(g, ui, x + 8, Y + 88, w - 14, H - 98, (list.size() + cols - 1) / cols * rh);
        for (int i = 0; i < list.size(); i++) {
            double ix = x + 14 + i % cols * cw, iy = top + i / cols * rh;
            if (!scroll.visible(iy, rh)) continue;
            Item it = list.get(i);
            boolean on = on(it);
            if (ui.button(Draw.ellipsize(g, it.name(), Theme.font(13), cw - 20), ix, iy, cw - 6, rh - 4, true,
                    on ? Ui.Style.PRIMARY : Ui.Style.GHOST, Theme.font(13))) set(it, !on);
        }
        scroll.end(g, ui, blocked);
    }

    private void set(Item it, boolean on) {
        if (it.achievement()) {
            AchievementDef a = app.content.achievements().stream().filter(d -> d.id().equals(it.id())).findFirst().orElse(null);
            if (a == null) return;
            if (on) grant(a);
            else draft.achievements.remove(a.id());
        } else if (on) {
            draft.unlocked.add(it.id());
        } else {
            draft.unlocked.remove(it.id());
        }
    }
}
