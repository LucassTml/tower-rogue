package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.SkinDef;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.core.Stats;
import io.github.lucasstml.towerrogue.meta.Profile;
import io.github.lucasstml.towerrogue.meta.TowerMastery;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Art;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Icons;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;
import io.github.lucasstml.towerrogue.ui.pixel.Sprites;
import io.github.lucasstml.towerrogue.ui.pixel.Strip;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

/** One tower's mastery and wardrobe, opened from the Collection: level, XP and the four looks to wear. */
final class TowerSkinsView {
    private static final double LEFT = 330, CARD = 204, GAP = 12, CARD_H = 372;
    private static final int SCALE = 5;

    private final App app;
    private final Content content;
    private final Profile profile;
    /** Unlocked towers, in the order of the collection wall. */
    private final List<TowerDef> towers;
    private int index;
    private boolean closed;

    TowerSkinsView(App app, List<TowerDef> towers, TowerDef first) {
        this.app = app;
        this.content = app.content;
        this.profile = app.profile;
        this.towers = towers;
        this.index = Math.max(0, towers.indexOf(first));
    }

    TowerDef tower() {
        return towers.get(index);
    }

    /** True once the player went back to the wall of towers. */
    boolean closed() {
        return closed;
    }

    void render(Graphics2D g, Ui ui, double x, double y, double w, double h) {
        TowerDef d = tower();
        Draw.panel(g, x, y, w, h);
        mastery(g, d, x + 24, y, LEFT - 48);
        double by = y + h - 56;
        if (ui.button("<", x + 24, by, 48, 36, towers.size() > 1, Ui.Style.GHOST)) index = Math.floorMod(index - 1, towers.size());
        if (ui.button("All towers", x + 80, by, LEFT - 160, 36, true, Ui.Style.NORMAL)) closed = true;
        if (ui.button(">", x + LEFT - 72, by, 48, 36, towers.size() > 1, Ui.Style.GHOST)) index = (index + 1) % towers.size();

        double rx = x + LEFT + 14;
        Draw.text(g, "Skins", rx, y + 36, Theme.bold(18), Theme.TEXT);
        Draw.textRight(g, "Looks only: every skin fights the same.", x + w - 22, y + 36, Theme.font(13), Theme.TEXT_FAINT);
        for (int s = 0; s <= SkinDef.COUNT; s++) card(g, ui, d, s, rx + s * (CARD + GAP), y + 54);
        double ty = y + 54 + CARD_H + 40;
        Draw.text(g, "How towers earn XP", rx, ty, Theme.bold(15), Theme.TEXT);
        Widgets.text(g, "Every battle fought to the end counts, won or lost: waves the tower stood through, its share of the damage, kills, upgrades "
                + "and specializations. Towers that never attack earn more for standing.", rx, ty + 24, w - LEFT - 40, Theme.font(14), Theme.TEXT_DIM, 19, y + h - 12);
    }

    // ================================================================== left column

    private void mastery(Graphics2D g, TowerDef d, double x, double y, double w) {
        long xp = TowerMastery.xp(profile, d.id());
        int level = TowerMastery.level(xp);
        double cx = x + w / 2;
        Widgets.fitted(g, d.name(), cx, y + 36, w, 22, Theme.TEXT);
        Draw.textCentered(g, d.rarity().label + " tower", cx, y + 60, Theme.font(13), Theme.rgb(d.rarity().color));

        badge(g, level, cx, y + 124, 34);
        Draw.textCentered(g, level == TowerMastery.MAX_LEVEL ? "Highest mastery" : "Mastery level " + level, cx, y + 180, Theme.bold(16), Theme.TEXT);
        bar(g, x, y + 200, w, 18, xp, 0);
        String progress = level == TowerMastery.MAX_LEVEL ? MetaUi.exact(xp) + " XP"
                : MetaUi.exact(xp - TowerMastery.xpFor(level)) + " / " + MetaUi.exact(TowerMastery.xpFor(level + 1) - TowerMastery.xpFor(level)) + " XP";
        Draw.textCentered(g, progress, cx, y + 234, Theme.font(13), Theme.TEXT_DIM);

        double ty = y + 272;
        if (level < TowerMastery.MAX_LEVEL) {
            int skin = TowerMastery.nextSkin(level);
            boolean now = TowerMastery.skinLevel(skin) == level + 1;
            Draw.text(g, now ? "Next level" : "Next skin", x, ty, Theme.bold(14), Theme.TEXT);
            ty += 22;
            ty += Widgets.text(g, "Level " + TowerMastery.skinLevel(skin) + ": " + content.skins(d.id()).name(skin), x, ty, w,
                    Theme.font(14), skin == SkinDef.COUNT ? Theme.GOLD : Theme.GOOD, 18, y + 360);
            Draw.text(g, MetaUi.exact(TowerMastery.xpFor(TowerMastery.skinLevel(skin)) - xp) + " XP to go", x, ty, Theme.font(13), Theme.TEXT_FAINT);
        } else {
            Widgets.text(g, "Every skin is yours. The tower has nothing left to prove.", x, ty, w, Theme.font(14), Theme.GOLD, 18, y + 360);
        }
        Stats s = profile.stats;
        Draw.text(g, "Your record", x, y + 380, Theme.bold(14), Theme.TEXT);
        fact(g, x, y + 403, w, "Built", s.get("built." + d.id()));
        fact(g, x, y + 424, w, "Waves held", s.get("waves.tower." + d.id()));
        fact(g, x, y + 445, w, "Damage dealt", s.get("damage.tower." + d.id()));
        fact(g, x, y + 466, w, "Kills", s.get("kills.tower." + d.id()));
    }

    private static void fact(Graphics2D g, double x, double y, double w, String label, long value) {
        Draw.text(g, label, x, y, Theme.font(14), Theme.TEXT_DIM);
        Draw.textRight(g, MetaUi.exact(value), x + w, y, Theme.bold(14), Theme.TEXT);
    }

    /** Round level medal; gold at the highest level. */
    static void badge(Graphics2D g, int level, double cx, double cy, double r) {
        boolean top = level == TowerMastery.MAX_LEVEL;
        Draw.circle(g, cx, cy, r, Theme.INK);
        Draw.circle(g, cx, cy, r - 2, top ? Theme.GOLD : Theme.BORDER_LIGHT);
        Draw.circle(g, cx, cy, r - (r > 20 ? 6 : 4), Theme.PANEL);
        Draw.textCentered(g, String.valueOf(level), cx, cy, r > 20 ? Theme.title((int) r) : Theme.bold(12), top ? Theme.GOLD : Theme.TEXT);
    }

    /** XP bar of the current level; {@code gained} of it is drawn brighter. */
    static void bar(Graphics2D g, double x, double y, double w, double h, long xp, long gained) {
        double to = TowerMastery.progress(xp);
        double from = TowerMastery.level(xp - gained) < TowerMastery.level(xp) ? 0 : TowerMastery.progress(xp - gained);
        boolean top = TowerMastery.level(xp) == TowerMastery.MAX_LEVEL;
        Pix.box(g, x, y, w, h, Theme.INK);
        Pix.box(g, x + 2, y + 2, w - 4, h - 4, new Color(0, 0, 0, 120));
        Pix.box(g, x + 2, y + 2, (w - 4) * to, h - 4, top ? Theme.GOLD : new Color(0x9085E9));
        if (gained > 0 && !top && to > from) Pix.box(g, x + 2 + (w - 4) * from, y + 2, (w - 4) * (to - from), h - 4, Theme.GOOD);
    }

    // ================================================================== skins

    private void card(Graphics2D g, Ui ui, TowerDef d, int skin, double x, double y) {
        boolean open = TowerMastery.hasSkin(profile, d.id(), skin), worn = open && Art.skin(d) == skin;
        boolean hover = ui.hover(x, y, CARD, CARD_H);
        Color rim = worn ? Theme.GOOD : skin == SkinDef.COUNT ? Theme.GOLD : Theme.BORDER_LIGHT;
        Draw.fillRound(g, x, y, CARD, CARD_H, 8, worn || hover && open ? Theme.PANEL_LIGHT : Theme.WELL);
        Draw.fillRound(g, x + 10, y + 10, CARD - 20, 236, 6, open ? new Color(0, 0, 0, 120) : MetaUi.LOCKED);
        Draw.strokeRound(g, x + 1, y + 1, CARD - 2, CARD_H - 2, 8, open || skin == SkinDef.COUNT ? rim : Theme.BORDER, 2);
        preview(g, d, skin, x + CARD / 2, y + 236, ui.time() + skin * 0.6, !open);

        double cx = x + CARD / 2;
        List<String> name = Draw.wrap(g, content.skins(d.id()).name(skin), Theme.bold(15), CARD - 20);
        double ty = y + 270 + (name.size() == 1 ? 8 : 0);
        for (int i = 0; i < Math.min(2, name.size()); i++) {
            Draw.textCentered(g, name.get(i), cx, ty + i * 18, Theme.bold(15), !open ? Theme.TEXT_DIM : skin == SkinDef.COUNT ? Theme.GOLD : Theme.TEXT);
        }
        double by = y + CARD_H - 52;
        if (!open) {
            String need = "Level " + TowerMastery.skinLevel(skin);
            double tw = Draw.width(g, need, Theme.bold(15));
            Icons.lock(g, cx - tw / 2 - 6, by + 18, 18, Theme.TEXT_DIM);
            Draw.textLeftMid(g, need, cx - tw / 2 + 10, by + 18, Theme.bold(15), Theme.TEXT_DIM);
        } else if (worn) {
            Draw.textCentered(g, "Equipped", cx, by + 18, Theme.bold(15), Theme.GOOD);
        } else if (ui.button("Equip", x + 22, by, CARD - 44, 36, true, Ui.Style.PRIMARY) || ui.clicked(x, y, CARD, CARD_H)) {
            TowerMastery.equip(profile, d.id(), skin);
            app.saveProfile();
        }
    }

    /** The tower standing at {@code foot}, firing a shot now and then. */
    private static void preview(Graphics2D g, TowerDef d, int skin, double cx, double foot, double time, boolean dark) {
        Strip s = Art.towerStrip(d, skin), shot = dark ? null : Art.towerFireStrip(d, skin);
        int frame = s.frameAt(time, 5), feet = s.bottom;
        double cycle = time % 2.2;
        if (shot != null && cycle < 0.22) {
            s = shot;
            frame = cycle < 0.12 ? 0 : 1;
        }
        double cy = foot - 10 - (feet - s.fh / 2.0) * SCALE;
        if (!dark) Draw.fillRound(g, cx - 56, foot - 18, 112, 14, 7, new Color(0, 0, 0, 110));
        if (dark) Sprites.draw(g, s.image(frame, Pix.SHADOW, 1), cx, cy, SCALE, false);
        else Art.draw(g, s, frame, cx, cy, SCALE, false);
    }
}
