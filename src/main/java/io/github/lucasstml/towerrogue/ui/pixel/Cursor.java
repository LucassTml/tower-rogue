package io.github.lucasstml.towerrogue.ui.pixel;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;

/** Pixel-art mouse pointer. Not installed by default: {@code canvas.setCursor(Cursor.game())}. */
public final class Cursor {
    private Cursor() {
    }

    /** The bone-white arrow at twice its art size, or the system pointer when custom cursors are unavailable. */
    public static java.awt.Cursor game() {
        Sprites.Sprite s = Sprites.get("ui/cursor");
        try {
            Toolkit kit = Toolkit.getDefaultToolkit();
            Dimension d = kit.getBestCursorSize(s.fw() * 2, s.fh() * 2);
            if (d.width < s.fw() || d.height < s.fh()) return java.awt.Cursor.getDefaultCursor();
            int k = Math.max(1, Math.min(2, Math.min(d.width / s.fw(), d.height / s.fh())));
            BufferedImage img = new BufferedImage(d.width, d.height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(s.frame(0), 0, 0, s.fw() * k, s.fh() * k, null);
            g.dispose();
            return kit.createCustomCursor(img, new Point(k, k), "towerrogue");
        } catch (RuntimeException | java.awt.AWTError e) {
            return java.awt.Cursor.getDefaultCursor();
        }
    }
}
