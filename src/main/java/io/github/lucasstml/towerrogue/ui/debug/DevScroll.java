package io.github.lucasstml.towerrogue.ui.debug;

import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;

/** Wheel-scrolled, clipped area for the dev panel's long lists. */
final class DevScroll {
    private double offset, height, max, y, x, w;
    private Shape clip;

    void reset() {
        offset = 0;
    }

    /** @return the y where the content starts */
    double begin(Graphics2D g, Ui ui, double x, double y, double w, double h, double content) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.height = h;
        max = Math.max(0, content - h);
        if (ui.hover(x, y, w, h)) offset += ui.in.wheel * 48;
        offset = Math.max(0, Math.min(max, offset));
        clip = g.getClip();
        g.clipRect((int) x, (int) y, (int) w, (int) h);
        return Math.round(y - offset);
    }

    void end(Graphics2D g) {
        g.setClip(clip);
        if (max <= 0) return;
        double bar = Math.max(30, height * height / (height + max)), by = y + offset / max * (height - bar);
        g.setColor(new Color(0, 0, 0, 90));
        g.fillRect((int) (x + w - 6), (int) y, 5, (int) height);
        g.setColor(Theme.BORDER_LIGHT);
        g.fillRect((int) (x + w - 6), (int) by, 5, (int) bar);
    }

    boolean visible(double top, double h) {
        return top + h > y && top < y + height;
    }
}
