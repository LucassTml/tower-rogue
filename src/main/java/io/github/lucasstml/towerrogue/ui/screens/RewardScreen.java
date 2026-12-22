package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.run.Blueprint;
import io.github.lucasstml.towerrogue.run.RewardOption;
import io.github.lucasstml.towerrogue.run.RunController;
import io.github.lucasstml.towerrogue.run.RunState;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Icons;
import io.github.lucasstml.towerrogue.ui.Screen;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Post-battle / treasure rewards: gold, a "pick 1" blueprint draft and relics. */
public final class RewardScreen implements Screen {
    /** Width available for a row of cards. */
    private static final double ROOM = 1232;

    private final App app;
    private final RunController run;
    private double time;
    /** Reward group -> the option clicked last; nothing is taken until the player confirms or continues. */
    private final Map<Integer, Integer> chosen = new LinkedHashMap<>();

    public RewardScreen(App app) {
        this.app = app;
        this.run = app.run();
    }

    @Override
    public void update(double dt) {
        time += dt;
    }

    @Override
    public void render(Graphics2D g, Ui ui, double frameDt) {
        RunState s = run.state();
        Widgets.background(g, time, Theme.GOLD);
        Widgets.runHud(g, ui, app, null);

        List<Integer> draft = new ArrayList<>(), relics = new ArrayList<>();
        for (int i = 0; i < s.rewards.size(); i++) {
            (s.rewards.get(i).group == RewardOption.GROUP_DRAFT ? draft : relics).add(i);
        }
        boolean treasure = draft.isEmpty();
        Draw.shadowText(g, treasure ? "Treasure!" : "Victory!", 640, 86, Theme.title(40), Theme.GOLD);
        Icons.coin(g, 590, 124, 22);
        Draw.textLeftMid(g, "+" + s.lastGoldReward + " gold", 608, 124, Theme.bold(18), Theme.GOLD);

        double y = 150;
        if (!draft.isEmpty()) {
            boolean resolved = run.groupResolved(RewardOption.GROUP_DRAFT);
            Draw.textCentered(g, resolved ? "Blueprint taken" : "Choose one blueprint", 640, y + 6, Theme.bold(16), Theme.TEXT_DIM);
            int n = draft.size();
            double gap = n > 4 ? 14 : 22, w = Math.min(224, (ROOM - (n - 1) * gap) / n), h = relics.isEmpty() ? 380 : relics.size() > 3 ? 276 : 290;
            double x0 = 640 - (draft.size() * w + (draft.size() - 1) * gap) / 2;
            for (int k = 0; k < draft.size(); k++) {
                int idx = draft.get(k);
                RewardOption o = s.rewards.get(idx);
                double x = x0 + k * (w + gap);
                boolean dim = resolved && !o.taken;
                if (drawOption(g, ui, o, x, y + 24, w, h, dim) && !resolved && ui.clicked(x, y + 24, w, h)) choose(o.group, idx);
                mark(g, o, idx, x, y + 24, w, h, 16);
            }
            y += h + 50;
        }
        if (!relics.isEmpty()) {
            boolean resolved = run.groupResolved(RewardOption.GROUP_RELIC);
            String label = relics.size() > 1 ? "Choose one relic" : "Relic";
            Draw.textCentered(g, resolved ? "Relic taken" : label, 640, y + 6, Theme.bold(16), Theme.TEXT_DIM);
            // Below a draft, relics use a compact horizontal card so everything fits above the button.
            boolean compact = !treasure;
            int n = relics.size();
            double gap = n > 3 ? 14 : 22;
            double w = Math.min(compact ? 330 : 220, (ROOM - (n - 1) * gap) / n), h = !compact ? 290 : n > 3 ? 136 : 110;
            double x0 = 640 - (relics.size() * w + (relics.size() - 1) * gap) / 2;
            for (int k = 0; k < relics.size(); k++) {
                int idx = relics.get(k);
                RewardOption o = s.rewards.get(idx);
                double x = x0 + k * (w + gap);
                boolean dim = resolved && !o.taken;
                boolean hover = compact && o.kind == RewardOption.Kind.RELIC
                        ? Widgets.relicCardWide(g, ui, app, app.content.relic(o.id), x, y + 24, w, h, dim)
                        : compact && o.kind == RewardOption.Kind.POWER
                        ? Widgets.powerCardWide(g, ui, app.content.power(o.id), x, y + 24, w, h, dim)
                        : drawOption(g, ui, o, x, y + 24, w, h, dim);
                if (hover && !resolved && ui.clicked(x, y + 24, w, h)) choose(o.group, idx);
                mark(g, o, idx, x, y + 24, w, h, 12);
            }
        }

        boolean anyLeft = false;
        for (RewardOption o : s.rewards) if (!o.taken && !run.groupResolved(o.group) && !chosen.containsKey(o.group)) anyLeft = true;
        boolean picked = !chosen.isEmpty();
        String label = picked && anyLeft ? "Take chosen & continue" : picked ? "Confirm & continue" : anyLeft ? "Skip remaining & continue" : "Continue";
        if (ui.button(label, 640 - 140, 664, 280, 44, true, anyLeft && !picked ? Ui.Style.NORMAL : Ui.Style.PRIMARY)
                || ((picked || !anyLeft) && ui.in.keyPressed(KeyEvent.VK_ENTER))) {
            for (int idx : chosen.values()) run.takeReward(idx);
            chosen.clear();
            run.continueFromRewards();
            app.showRunPhase();
        }
    }

    private void choose(int group, int index) {
        chosen.put(group, index);
    }

    /** Gold frame and "CHOSEN" under the option picked so far, "TAKEN" under one already taken. */
    private void mark(Graphics2D g, RewardOption o, int idx, double x, double y, double w, double h, double below) {
        if (o.taken) {
            Draw.textCentered(g, "TAKEN", x + w / 2, y + h + below, Theme.bold(14), Theme.GOOD);
        } else if (Integer.valueOf(idx).equals(chosen.get(o.group))) {
            Draw.strokeRound(g, x - 4, y - 4, w + 8, h + 8, 12, Theme.GOLD, 3);
            Draw.textCentered(g, "CHOSEN", x + w / 2, y + h + below, Theme.bold(14), Theme.GOLD);
        }
    }

    /** @return true when hovered */
    private boolean drawOption(Graphics2D g, Ui ui, RewardOption o, double x, double y, double w, double h, boolean dim) {
        return switch (o.kind) {
            case NEW_TOWER -> Widgets.towerCard(g, ui, app, app.content.tower(o.id), 0, "NEW BLUEPRINT", x, y, w, h, dim);
            case UPGRADE_TOWER -> {
                TowerDef def = app.content.tower(o.id);
                yield Widgets.towerCard(g, ui, app, def, o.amount, "UPGRADE →" + Blueprint.tierName(o.amount), x, y, w, h, dim);
            }
            case RELIC -> {
                boolean hover = Widgets.relicCard(g, ui, app, app.content.relic(o.id), null, x, y, w, h, dim);
                yield hover;
            }
            case POWER -> {
                yield Widgets.powerCard(g, ui, app.content.power(o.id), null, x, y, w, h, dim);
            }
            case GOLD -> {
                boolean hover = !dim && ui.hover(x, y, w, h);
                Draw.panel(g, x, y + (hover ? -6 : 0), w, h, hover ? Theme.PANEL_LIGHT : Theme.PANEL, Theme.GOLD);
                Icons.coin(g, x + w / 2, y + 80, 60);
                Draw.textCentered(g, "+" + o.amount + " gold", x + w / 2, y + 150, Theme.bold(18), Theme.GOLD);
                yield hover;
            }
        };
    }
}
