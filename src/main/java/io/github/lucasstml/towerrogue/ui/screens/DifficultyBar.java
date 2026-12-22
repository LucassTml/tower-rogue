package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.Balance;
import io.github.lucasstml.towerrogue.meta.Profile;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/** Difficulty picker of the hero screen: the level, what it changes, and how the next one opens. */
public final class DifficultyBar {
    private DifficultyBar() {
    }

    /** Colour of a difficulty level, from calm to alarming. */
    public static Color color(int level) {
        return switch (level) {
            case 0 -> Theme.TEXT;
            case 1 -> new Color(0xE0B050);
            case 2 -> new Color(0xE07840);
            default -> Theme.BOSS;
        };
    }

    /** Name of a level as the player reads it. */
    public static String name(App app, int level) {
        return app.content.balance().level(level).name();
    }

    /** Draws the picker in a 720 x 92 area and returns the level chosen now. */
    public static int render(Graphics2D g, Ui ui, App app, double x, double y, int level) {
        Balance b = app.content.balance();
        Profile p = app.profile;
        int open = Math.min(p.maxDifficulty, b.maxDifficulty());
        level = Math.max(0, Math.min(level, open));
        Draw.text(g, "Difficulty", x, y + 32, Theme.bold(15), Theme.TEXT);
        double bx = x + 92;
        if (ui.button("<", bx, y + 12, 28, 32, level > 0)) level--;
        Draw.textCentered(g, b.level(level).name(), bx + 76, y + 28, Theme.bold(16), color(level));
        if (ui.button(">", bx + 124, y + 12, 28, 32, level < open)) level++;
        Balance.DifficultyLevel d = b.level(level);
        String text = String.join("  ", d.rules());
        if (level == open && open < b.maxDifficulty()) {
            text = "Win a run on " + d.name() + " to open " + b.level(open + 1).name() + "." + "  " + text;
        }
        Draw.text(g, Draw.ellipsize(g, text, Theme.font(13), 690), x, y + 70, Theme.font(13), Theme.TEXT_DIM);
        if (ui.hover(x - 8, y + 8, 260, 42) || ui.hover(x - 8, y + 52, 690, 32)) ui.tooltip(d.name(), color(level), lines(app, level));
        return level;
    }

    /** Everything a level changes, plus its Essence bonus and how the next level opens. */
    public static List<String> lines(App app, int level) {
        Balance b = app.content.balance();
        Balance.DifficultyLevel d = b.level(level);
        List<String> out = new ArrayList<>(d.rules());
        if (d.essence() > 0) out.add("Essence earned: +" + Math.round(d.essence() * 100) + "%");
        if (level < b.maxDifficulty()) {
            String next = b.level(level + 1).name();
            out.add(level < app.profile.maxDifficulty ? next + " is open." : "Win a run on " + d.name() + " to open " + next + ".");
        }
        return out;
    }
}
