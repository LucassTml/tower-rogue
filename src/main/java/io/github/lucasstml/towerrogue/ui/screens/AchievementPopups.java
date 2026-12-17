package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.AchievementDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.meta.TowerMastery;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Input;
import io.github.lucasstml.towerrogue.ui.Theme;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * "Achievement unlocked" and "new skin" cards stacked in the bottom-left corner, above every screen. They never
 * take clicks, and fade away under the cursor so whatever lies below stays usable.
 */
public final class AchievementPopups {
    private static final double W = 344, H = 66, GAP = 6, SLIDE = 0.25;
    private static final int SHOWN = 3, QUEUED = 3;

    /** Exactly one of the two is set. */
    private record Entry(AchievementDef achievement, TowerMastery.Unlock skin) {
    }

    private static final class Card {
        final Entry entry;
        double t;
        double y = Double.NaN;

        Card(Entry entry) {
            this.entry = entry;
        }
    }

    private final Content content;
    private final ArrayDeque<Entry> queue = new ArrayDeque<>();
    private final List<Card> cards = new ArrayList<>();
    private int skipped;

    public AchievementPopups(Content content) {
        this.content = content;
    }

    /** Only a few cards wait in line; the rest are counted in the "+n more" label. */
    public void add(List<AchievementDef> earned) {
        for (AchievementDef a : earned) add(new Entry(a, null));
    }

    public void addSkins(List<TowerMastery.Unlock> skins) {
        for (TowerMastery.Unlock s : skins) add(new Entry(null, s));
    }

    private void add(Entry e) {
        if (cards.size() + queue.size() < SHOWN + QUEUED) queue.add(e);
        else skipped++;
    }

    /**
     * @param bottom lower edge of the stack
     * @param room   cards visible at once, 1 to {@value #SHOWN}
     */
    public void render(Graphics2D g, Input in, double time, double frameDt, double bottom, int room) {
        double life = queue.isEmpty() ? 5 : 3.5;
        while (cards.size() < Math.min(SHOWN, room) && !queue.isEmpty()) cards.add(new Card(queue.poll()));
        if (cards.isEmpty()) {
            skipped = 0;
            return;
        }
        int more = queue.size() + skipped;
        double top = bottom - cards.size() * (H + GAP) - (more > 0 ? 26 : 0);
        boolean under = in.mx >= 0 && in.mx < 16 + W && in.my >= top && in.my < bottom;
        Composite old = g.getComposite();
        if (under) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.15f));
        for (int i = 0; i < cards.size(); i++) {
            Card c = cards.get(i);
            c.t += frameDt;
            double goal = bottom - (i + 1) * (H + GAP);
            c.y = Double.isNaN(c.y) ? goal : c.y + (goal - c.y) * Math.min(1, frameDt * 12);
            double in01 = Math.max(0, Math.min(1, Math.min(c.t / SLIDE, (life - c.t) / SLIDE)));
            card(g, c.entry, Math.round(12 - (W + 24) * (1 - in01) * (1 - in01)), Math.round(c.y), time);
        }
        if (more > 0) {
            String text = "+" + more + " more";
            double w = Draw.width(g, text, Theme.bold(14)) + 20, x = room == 1 ? W + 4 - w : 12, y = room == 1 ? top + 32 : top;
            Draw.fillRound(g, x, y, w, 22, 6, Theme.alpha(Theme.BG, 0.9));
            Draw.textCentered(g, text, x + w / 2, y + 11, Theme.bold(14), Theme.GOLD);
        }
        g.setComposite(old);
        cards.removeIf(c -> c.t >= life);
    }

    private void card(Graphics2D g, Entry e, double x, double y, double time) {
        Draw.panel(g, x, y, W, H, Theme.PANEL_LIGHT, Theme.GOLD);
        if (e.skin() != null) {
            TowerDef t = e.skin().tower();
            Pix.tower(g, t, e.skin().skin(), x + 36, y + H / 2, 48, time, false);
            String name = content.skins(t.id()).name(e.skin().skin());
            Draw.text(g, Draw.ellipsize(g, name, Theme.bold(16), W - 82), x + 68, y + 28, Theme.bold(16), Theme.GOLD);
            String line = "New skin: " + t.name();
            Draw.text(g, Draw.ellipsize(g, line, Theme.font(13), W - 82), x + 68, y + 48, Theme.font(13), Theme.GOOD);
            return;
        }
        AchievementDef a = e.achievement();
        Pix.achievement(g, content, a, x + 36, y + H / 2, 48, time);
        double tw = W - 82;
        Draw.text(g, Draw.ellipsize(g, a.name(), Theme.bold(16), tw), x + 68, y + 28, Theme.bold(16), Theme.GOLD);
        String reward = Pix.unlockList(content, a);
        String line = reward.isEmpty() ? a.description() : reward;
        Draw.text(g, Draw.ellipsize(g, line, Theme.font(13), tw), x + 68, y + 48, Theme.font(13), reward.isEmpty() ? Theme.TEXT_DIM : Theme.GOOD);
    }
}
