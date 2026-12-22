package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.AchievementDef;
import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.content.CharacterDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.DamageType;
import io.github.lucasstml.towerrogue.content.EffectDef;
import io.github.lucasstml.towerrogue.content.EnemyDef;
import io.github.lucasstml.towerrogue.content.PowerDef;
import io.github.lucasstml.towerrogue.content.Rarity;
import io.github.lucasstml.towerrogue.content.RelicDef;
import io.github.lucasstml.towerrogue.content.RelicSetDef;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.core.Stats;
import io.github.lucasstml.towerrogue.json.JsonObject;
import io.github.lucasstml.towerrogue.meta.MetaProgression;
import io.github.lucasstml.towerrogue.meta.Profile;
import io.github.lucasstml.towerrogue.meta.TowerMastery;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Screen;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Everything that exists in the game as a wall of icons; what is still locked stays a silhouette. */
public final class CollectionScreen implements Screen {
    private static final double Y = 108, H = 596, LX = 30, LW = 806, RX = 850, RW = 400, CELL = 69;
    private static final String[] TABS = {"Relics", "Sets", "Towers", "Powers", "Heroes", "Enemies"};

    /** @param def content record; {@code group} is the heading it sits under */
    private record Item(Object def, String id, String group, Color rim, boolean known) {
    }

    private final App app;
    private final Content content;
    private final Profile profile;
    private final List<List<Item>> pages = new ArrayList<>();
    private final Map<String, AchievementDef> unlockedBy = new HashMap<>();
    private final Scroll scroll = new Scroll();
    private final Object[] selected = new Object[TABS.length];
    private int tab;
    private double time;
    private double penY;
    /** Open wardrobe of one tower, or null while the wall of icons shows. */
    private TowerSkinsView skins;
    /** Set when opened from a run menu (area C): read only, Back returns to the run. */
    private Runnable back;

    /** Read-only view opened during a run; Back and Escape call {@code back} instead of going to the main menu. */
    public CollectionScreen readOnly(Runnable back) {
        this.back = back;
        return this;
    }

    public CollectionScreen(App app) {
        this.app = app;
        this.content = app.content;
        this.profile = app.profile;
        for (AchievementDef a : content.achievements()) for (String id : a.unlocks()) unlockedBy.putIfAbsent(id, a);

        List<Item> relics = new ArrayList<>(), towers = new ArrayList<>(), powers = new ArrayList<>(), heroes = new ArrayList<>(), enemies = new ArrayList<>();
        for (Rarity r : Rarity.values()) {
            Color rim = Theme.rgb(r.color);
            for (RelicDef d : content.relics()) if (d.rarity() == r) relics.add(new Item(d, d.id(), r.label, rim, MetaProgression.isUnlocked(profile, d)));
            for (TowerDef d : content.towers()) if (d.rarity() == r) towers.add(new Item(d, d.id(), r.label, rim, MetaProgression.isUnlocked(profile, d)));
            for (PowerDef d : content.powers()) if (d.rarity() == r) powers.add(new Item(d, d.id(), r.label, rim, MetaProgression.isUnlocked(profile, d)));
        }
        for (boolean alt : new boolean[]{false, true}) {
            for (CharacterDef d : content.characters()) {
                if ((d.variantOf() != null) == alt) heroes.add(new Item(d, d.id(), alt ? "Twisted versions" : "Heroes", Theme.rgb(d.color()), MetaProgression.isUnlocked(profile, d)));
            }
        }
        for (boolean boss : new boolean[]{false, true}) {
            for (EnemyDef d : content.enemies()) {
                if (d.boss() == boss) enemies.add(new Item(d, d.id(), boss ? "Bosses" : "Enemies", Theme.rgb(d.color()), profile.stats.get("kill.enemy." + d.id()) > 0));
            }
        }
        List<Item> sets = new ArrayList<>();
        for (RelicSetDef d : content.sets()) {
            boolean all = true;
            for (String r : d.relics()) if (!MetaProgression.isUnlocked(profile, content.relic(r))) all = false;
            sets.add(new Item(d, d.id(), "", Theme.rgb(d.color()), all));
        }
        pages.addAll(List.of(relics, sets, towers, powers, heroes, enemies));
        for (int i = 0; i < pages.size(); i++) for (Item it : pages.get(i)) if (selected[i] == null || (!known(i) && it.known())) selected[i] = it;
    }

    private boolean known(int page) {
        return selected[page] instanceof Item it && it.known();
    }

    @Override
    public void update(double dt) {
        time += dt;
    }

    @Override
    public void render(Graphics2D g, Ui ui, double frameDt) {
        Widgets.background(g, time, Theme.MANA);
        boolean leave = MetaUi.header(g, ui, app, "Collection", Theme.TEXT);
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < TABS.length; i++) {
            int n = 0;
            for (Item it : pages.get(i)) if (it.known()) n++;
            labels.add(TABS[i] + " " + n + "/" + pages.get(i).size());
        }
        int old = tab;
        tab = MetaUi.tabs(g, ui, labels, tab, LX, 64, 1220);
        if (tab != old) {
            scroll.reset();
            skins = null;
        }
        if (skins != null) {
            skins.render(g, ui, LX, Y, 1220, H);
            for (Item it : pages.get(tab)) if (it.def() == skins.tower()) selected[tab] = it;
            if (leave || skins.closed()) skins = null;
            return;
        }

        if (tab == 1) {
            sets(g, ui);
        } else {
            Draw.panel(g, LX, Y, LW, H);
            grid(g, ui, pages.get(tab));
            Draw.panel(g, RX, Y, RW, H);
            if (selected[tab] instanceof Item it) details(g, it);
            else Draw.textCentered(g, "Nothing here yet.", RX + RW / 2, Y + H / 2, Theme.font(15), Theme.TEXT_DIM);
        }
        if (leave && back != null) back.run();
        else if (leave) app.toMainMenu();
    }

    // ================================================================== icon wall

    private void grid(Graphics2D g, Ui ui, List<Item> items) {
        Map<String, List<Item>> groups = new LinkedHashMap<>();
        for (Item it : items) groups.computeIfAbsent(it.group(), k -> new ArrayList<>()).add(it);
        int perRow = (int) ((LW - 40) / CELL);
        double full = 0;
        for (List<Item> l : groups.values()) full += 34 + (l.size() + perRow - 1) / perRow * CELL;
        boolean blocked = MetaUi.blocked(ui);
        double y = scroll.begin(g, ui, LX + 10, Y + 10, LW - 18, H - 20, full), x0 = LX + 20;
        for (var e : groups.entrySet()) {
            int have = 0;
            for (Item it : e.getValue()) if (it.known()) have++;
            Draw.text(g, e.getKey() + "  " + have + "/" + e.getValue().size(), x0, y + 22, Theme.bold(15), Theme.TEXT);
            y += 34;
            for (int i = 0; i < e.getValue().size(); i++) {
                Item it = e.getValue().get(i);
                double x = x0 + i % perRow * CELL, cy = y + i / perRow * CELL, s = CELL - 6;
                if (!scroll.visible(cy, CELL)) continue;
                boolean hover = ui.hover(x, cy, CELL, CELL), sel = selected[tab] == it;
                if (hover) selected[tab] = it;
                if (it.known() && it.def() instanceof TowerDef d && ui.clicked(x, cy, CELL, CELL) && back == null) openSkins(d);
                Draw.fillRound(g, x, cy, s, s, 8, it.known() ? new Color(0, 0, 0, hover || sel ? 60 : 120) : MetaUi.LOCKED);
                picture(g, it, x + s / 2, cy + s / 2, it.def() instanceof CharacterDef ? 64 : 52, sel);
                if (it.known() && it.def() instanceof TowerDef d && TowerMastery.level(profile, d.id()) > 1) {
                    TowerSkinsView.badge(g, TowerMastery.level(profile, d.id()), x + s - 12, cy + s - 12, 11);
                }
                Draw.strokeRound(g, x + 1, cy + 1, s - 2, s - 2, 8, sel ? Theme.TEXT : Theme.alpha(it.rim(), it.known() ? 0.75 : 0.35), 2);
            }
            y += (e.getValue().size() + perRow - 1) / perRow * CELL;
        }
        scroll.end(g, ui, blocked);
    }

    private void openSkins(TowerDef d) {
        List<TowerDef> known = new ArrayList<>();
        for (Item it : pages.get(tab)) if (it.known()) known.add((TowerDef) it.def());
        skins = new TowerSkinsView(app, known, d);
    }

    private void picture(Graphics2D g, Item it, double cx, double cy, double box, boolean moving) {
        boolean dark = !it.known();
        double t = moving ? time : 0;
        switch (it.def()) {
            case RelicDef d -> Pix.relic(g, d, cx, cy, box, dark);
            case TowerDef d -> Pix.tower(g, d, cx, cy, box, t, dark);
            case PowerDef d -> Pix.power(g, d, cx, cy, box, dark);
            case CharacterDef d -> {
                if (box > 100) Pix.hero(g, d, cx, cy, box, t, dark);
                else Pix.portrait(g, d, cx, cy, box, t, dark);
            }
            case EnemyDef d -> Pix.enemy(g, d, cx, cy, box, t, dark, false);
            default -> { }
        }
    }

    // ================================================================== details

    private void details(Graphics2D g, Item it) {
        double x = RX + 20, cx = RX + RW / 2;
        Draw.fillRound(g, RX + 16, Y + 16, RW - 32, 152, 8, it.known() ? new Color(0, 0, 0, 110) : MetaUi.LOCKED);
        picture(g, it, cx, Y + 92, 132, true);
        String name = switch (it.def()) {
            case RelicDef d -> d.name();
            case TowerDef d -> d.name();
            case PowerDef d -> d.name();
            case CharacterDef d -> d.name();
            case EnemyDef d -> d.name();
            default -> "";
        };
        String kind = switch (it.def()) {
            case RelicDef d -> d.rarity().label + " relic";
            case TowerDef d -> d.rarity().label + " tower, " + d.cost() + " mana";
            case PowerDef d -> d.rarity().label + " power";
            case CharacterDef d -> it.known() ? d.title() : d.variantOf() == null ? "Hero" : "Twisted version";
            case EnemyDef d -> d.boss() ? "Boss" : d.flying() ? "Flying enemy" : "Enemy";
            default -> "";
        };
        Widgets.fitted(g, it.known() ? name : "???", cx, Y + 194, RW - 36, 20, it.known() ? Theme.TEXT : Theme.TEXT_DIM);
        Color rim = it.def() instanceof EnemyDef ? Theme.TEXT_DIM : it.rim();
        Draw.textCentered(g, Draw.ellipsize(g, kind, Theme.font(13), RW - 36), cx, Y + 217, Theme.font(13), rim);
        penY = Y + 248;
        if (!it.known()) {
            howToUnlock(g, x, it);
            return;
        }
        howUnlocked(g, x, it);
        switch (it.def()) {
            case RelicDef d -> relic(g, x, d);
            case TowerDef d -> tower(g, x, d);
            case PowerDef d -> power(g, x, d);
            case CharacterDef d -> hero(g, x, d);
            case EnemyDef d -> enemy(g, x, d);
            default -> { }
        }
    }

    /** Writes a paragraph at the pen and moves the pen below it. */
    private void write(Graphics2D g, double x, String s, Font f, Color c) {
        penY += Widgets.text(g, s, x, penY, RW - 40, f, c, 18, Y + H - 14);
    }

    private void body(Graphics2D g, double x, String s) {
        write(g, x, s, Theme.font(14), Theme.TEXT_DIM);
    }

    private void heading(Graphics2D g, double x, String s) {
        penY += 8;
        write(g, x, s, Theme.bold(14), Theme.TEXT);
    }

    private void fact(Graphics2D g, double x, String label, String value) {
        if (penY > Y + H - 14) return;
        Draw.text(g, label, x, penY, Theme.font(14), Theme.TEXT_DIM);
        Draw.textRight(g, value, RX + RW - 20, penY, Theme.bold(14), Theme.TEXT);
        penY += 19;
    }

    /** For content that starts locked: the achievement (or purchase) that opened it, and what was done. */
    private void howUnlocked(Graphics2D g, double x, Item it) {
        boolean locked = switch (it.def()) {
            case RelicDef d -> d.locked();
            case TowerDef d -> d.locked();
            case PowerDef d -> d.locked();
            case CharacterDef d -> d.locked();
            default -> false;
        };
        if (!locked) return;
        AchievementDef a = unlockedBy.get(it.id());
        if (a != null && profile.achievements.contains(a.id())) {
            write(g, x, "Unlocked by: " + a.name(), Theme.bold(14), Theme.GOLD);
            body(g, x, a.description());
        } else if (sale(it) > 0) {
            write(g, x, "Bought in the Sanctum", Theme.bold(14), MetaUi.ESSENCE);
        } else if (a != null) {
            write(g, x, "Unlocked early. Its achievement: " + a.name(), Theme.bold(14), Theme.GOLD);
            body(g, x, a.description());
        } else {
            write(g, x, "Unlocked", Theme.bold(14), Theme.GOLD);
        }
        penY += 6;
    }

    /** Essence price in the Sanctum; towers are never sold. */
    private static int sale(Item it) {
        return switch (it.def()) {
            case RelicDef d -> d.unlockCost();
            case PowerDef d -> d.unlockCost();
            default -> 0;
        };
    }

    private void howToUnlock(Graphics2D g, double x, Item it) {
        if (it.def() instanceof EnemyDef) {
            body(g, x, "Not defeated yet. Meet it on the road and win.");
            return;
        }
        AchievementDef a = unlockedBy.get(it.id());
        int cost = sale(it);
        if (a != null) {
            write(g, x, "Unlocked by an achievement", Theme.bold(14), Theme.TEXT);
            write(g, x, a.hidden() ? "???" : a.name(), Theme.bold(16), Theme.GOLD);
            body(g, x, a.hidden() ? "A secret one." : a.description());
        }
        if (cost > 0) {
            heading(g, x, a == null ? "Sold in the Sanctum" : "Also sold in the Sanctum");
            write(g, x, MetaUi.exact(cost) + " Essence", Theme.bold(14), MetaUi.ESSENCE);
        }
        if (a == null && cost == 0) {
            body(g, x, it.def() instanceof CharacterDef d && !d.hint().isEmpty() ? d.hint() : "Nobody knows how to get this yet.");
        }
    }

    private void relic(Graphics2D g, double x, RelicDef d) {
        body(g, x, d.description());
        for (RelicSetDef s : content.sets()) {
            if (!s.relics().contains(d.id())) continue;
            heading(g, x, "Part of " + s.name());
            body(g, x, "With " + s.need() + " of " + s.relics().size() + ": " + s.description());
        }
    }

    private void tower(Graphics2D g, double x, TowerDef d) {
        long xp = TowerMastery.xp(profile, d.id());
        int level = TowerMastery.level(xp);
        Draw.text(g, "Mastery level " + level, x, penY, Theme.bold(14), Theme.TEXT);
        Draw.textRight(g, "Click for skins", RX + RW - 20, penY, Theme.font(13), Theme.GOLD);
        TowerSkinsView.bar(g, x, penY + 9, RW - 40, 12, xp, 0);
        penY += 44;
        body(g, x, d.description());
        penY += 6;
        for (String l : Widgets.statLines(content, d, 0)) {
            write(g, x, l, Theme.font(14), Draw.bad(l) ? Theme.BAD : Draw.good(l) ? Theme.GOOD : Theme.TEXT);
        }
        for (TowerDef.Branch b : d.branches()) {
            heading(g, x, b.name());
            body(g, x, b.description());
        }
        Stats s = profile.stats;
        if (s.get("damage.tower." + d.id()) + s.get("built." + d.id()) == 0) return;
        heading(g, x, "Your record");
        fact(g, x, "Built", MetaUi.exact(s.get("built." + d.id())));
        fact(g, x, "Damage dealt", MetaUi.exact(s.get("damage.tower." + d.id())));
        fact(g, x, "Kills", MetaUi.exact(s.get("kills.tower." + d.id())));
    }

    private void power(Graphics2D g, double x, PowerDef d) {
        body(g, x, d.description());
        penY += 6;
        for (String l : LoadoutScreen.powerLines(d)) write(g, x, l, Theme.font(14), Theme.TEXT);
        penY += 6;
        fact(g, x, "Times cast", MetaUi.exact(profile.stats.get("powers.cast." + d.id())));
    }

    private void hero(Graphics2D g, double x, CharacterDef d) {
        body(g, x, d.description());
        List<String> traits = EffectText.describe(d.effects());
        if (!traits.isEmpty()) heading(g, x, "Passive traits");
        for (String t : traits) body(g, x, t);
        penY += 8;
        fact(g, x, "Runs", MetaUi.exact(profile.stats.get("runs." + d.id())));
        fact(g, x, "Wins", MetaUi.exact(profile.stats.get("wins." + d.id())));
        fact(g, x, "Mastery", profile.masteryLevel(d.id()) + " / " + d.mastery().size());
    }

    private void enemy(Graphics2D g, double x, EnemyDef d) {
        if (!d.description().isEmpty()) body(g, x, d.description());
        penY += 8;
        fact(g, x, "Base HP", MetaUi.exact(Math.round(d.hp())));
        fact(g, x, "Speed", Widgets.fmt(d.speed()) + " tiles/s");
        if (d.armor() > 0) fact(g, x, "Armor", Widgets.fmt(d.armor()));
        fact(g, x, "Damage when it leaks", String.valueOf(d.leak()));
        for (DamageType t : DamageType.values()) {
            double r = d.resistance(t);
            if (r != 0) fact(g, x, r > 0 ? t.label + " resistance" : "Weak to " + t.label.toLowerCase(Locale.ROOT), Math.round(Math.abs(r) * 100) + "%");
        }
        fact(g, x, "Defeated", MetaUi.exact(profile.stats.get("kill.enemy." + d.id())));
        List<String> homes = new ArrayList<>();
        for (ActDef a : content.acts()) {
            boolean here = a.elites().contains(d.id()) || a.bosses().contains(d.id()) || a.bossEscorts().contains(d.id());
            for (ActDef.PoolEntry p : a.pool()) here |= p.enemy().equals(d.id());
            if (here) homes.add(a.name());
        }
        if (!homes.isEmpty()) {
            heading(g, x, "Found in");
            body(g, x, String.join(", ", homes));
        }
        List<String> forms = new ArrayList<>();
        for (EffectDef e : d.abilities()) {
            if (!e.type().equals("becomes")) continue;
            for (JsonObject f : e.params().optArray("forms").objects()) {
                String id = f.getString("enemy");
                forms.add(profile.stats.get("kill.enemy." + id) > 0 ? content.enemy(id).name() : "???");
            }
        }
        if (!forms.isEmpty()) {
            heading(g, x, "May become");
            body(g, x, String.join(", ", forms));
        }
    }

    // ================================================================== relic sets

    private void sets(Graphics2D g, Ui ui) {
        List<Item> list = pages.get(1);
        Draw.panel(g, LX, Y, 1220, H);
        boolean blocked = MetaUi.blocked(ui);
        double rh = 96, y = scroll.begin(g, ui, LX + 10, Y + 12, 1202, H - 24, list.size() * rh);
        for (Item it : list) {
            RelicSetDef s = (RelicSetDef) it.def();
            Draw.fillRound(g, LX + 14, y, 1172, rh - 8, 8, new Color(0, 0, 0, 90));
            Pix.box(g, LX + 14, y, 5, rh - 8, it.rim());
            Draw.text(g, s.name(), LX + 34, y + 26, Theme.bold(16), Theme.rgb(s.color()));
            Draw.text(g, "Own any " + s.need() + " of " + s.relics().size(), LX + 34, y + 48, Theme.font(13), Theme.TEXT_FAINT);
            List<String> lines = Draw.wrap(g, s.description(), Theme.font(14), 390);
            for (int i = 0; i < Math.min(4, lines.size()); i++) {
                Draw.textLeftMid(g, lines.get(i), LX + 236, y + (rh - 8) / 2 + (i - (Math.min(4, lines.size()) - 1) / 2.0) * 18, Theme.font(14), Theme.TEXT);
            }
            double step = Math.min(64, 540.0 / s.relics().size()), x = LX + 648;
            for (String id : s.relics()) {
                RelicDef r = content.relic(id);
                boolean open = MetaProgression.isUnlocked(profile, r);
                Draw.fillRound(g, x, y + 16, step - 5, 56, 6, open ? new Color(0, 0, 0, 100) : MetaUi.LOCKED);
                Pix.relic(g, r, x + (step - 5) / 2, y + 44, 50, !open);
                if (ui.hover(x, y + 16, step, 56)) {
                    if (open) Widgets.relicTooltip(ui, r);
                    else ui.tooltip("???", Theme.TEXT_DIM, List.of(relicHint(r)));
                }
                x += step;
            }
            y += rh;
        }
        scroll.end(g, ui, blocked);
    }

    private String relicHint(RelicDef r) {
        AchievementDef a = unlockedBy.get(r.id());
        if (a != null) return a.hidden() ? "Unlocked by a secret achievement." : "Achievement: " + a.name() + ". " + a.description();
        return r.unlockCost() > 0 ? "Sold in the Sanctum for " + r.unlockCost() + " Essence." : "Still locked.";
    }
}
