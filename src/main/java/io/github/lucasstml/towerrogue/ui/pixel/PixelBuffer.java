package io.github.lucasstml.towerrogue.ui.pixel;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;

/**
 * Software canvas for the battlefield. Everything is written straight into an RGB array, which
 * keeps tints, flips and translucent pixel shapes cheap even with hundreds of entities; the
 * finished picture reaches the screen as a single image.
 *
 * <p>Positions are virtual pixels and snap to the 2-pixel grid of the art. Alpha goes from 0 to 256.
 */
public final class PixelBuffer {
    public static final int DOT = Sprites.SCALE;

    public final int w, h;
    /** Extra rows above y = 0, so tall sprites on the first row keep their heads. */
    public final int head;
    private final BufferedImage image;
    private final int[] data;

    public PixelBuffer(int w, int h) {
        this(w, h, 0);
    }

    public PixelBuffer(int w, int h, int head) {
        this.w = w;
        this.h = h;
        this.head = head;
        this.image = new BufferedImage(w, h + head, BufferedImage.TYPE_INT_RGB);
        this.data = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
    }

    public BufferedImage image() {
        return image;
    }

    public Graphics2D graphics() {
        return image.createGraphics();
    }

    public void copyFrom(PixelBuffer o) {
        System.arraycopy(o.data, 0, data, 0, data.length);
    }

    /** {@code a} blended towards {@code b} by {@code t}/256. */
    public static int mix(int a, int b, int t) {
        int rb = a & 0xFF00FF, g = a & 0xFF00;
        rb += (((b & 0xFF00FF) - rb) * t) >> 8;
        g += (((b & 0xFF00) - g) * t) >> 8;
        return (rb & 0xFF00FF) | (g & 0xFF00);
    }

    public static int snap(double v) {
        return (int) Math.floor(v / DOT + 0.5) * DOT;
    }

    /** Solid or translucent rectangle in exact virtual pixels. */
    public void rect(int x, int y, int rw, int rh, int rgb, int alpha) {
        int x0 = Math.max(0, x), y0 = Math.max(0, y + head), x1 = Math.min(w, x + rw), y1 = Math.min(h + head, y + rh + head);
        if (alpha <= 0) return;
        for (int yy = y0; yy < y1; yy++) {
            int i = yy * w + x0, end = yy * w + x1;
            if (alpha >= 256) while (i < end) data[i++] = rgb;
            else for (; i < end; i++) data[i] = mix(data[i], rgb, alpha);
        }
    }

    /** Square of {@code size} art pixels centred on a point. */
    public void dot(double x, double y, int size, int rgb, int alpha) {
        int s = size * DOT;
        rect(snap(x - s / 2.0), snap(y - s / 2.0), s, s, rgb, alpha);
    }

    /** One art pixel at art coordinates. */
    private void art(int ax, int ay, int rgb, int alpha) {
        rect(ax * DOT, ay * DOT, DOT, DOT, rgb, alpha);
    }

    /** Straight line, {@code size} art pixels thick; its pixels never overlap, so translucent lines stay even. */
    public void line(double x1, double y1, double x2, double y2, int size, int rgb, int alpha) {
        boolean flat = Math.abs(x2 - x1) >= Math.abs(y2 - y1);
        double span = flat ? x2 - x1 : y2 - y1;
        int n = (int) (Math.abs(span) / DOT), s = size * DOT, last = Integer.MIN_VALUE;
        for (int i = 0; i <= n; i++) {
            double t = n == 0 ? 0 : i / (double) n;
            int x = snap(x1 + (x2 - x1) * t - (flat ? 0 : s / 2.0)), y = snap(y1 + (y2 - y1) * t - (flat ? s / 2.0 : 0));
            if ((flat ? x : y) == last) continue;
            last = flat ? x : y;
            rect(x, y, flat ? DOT : s, flat ? s : DOT, rgb, alpha);
        }
    }

    /** Pixel circle outline, {@code thick} art pixels wide. With {@code dash} > 0 only every other group of pixels is drawn. */
    public void ring(double cx, double cy, double r, int thick, int rgb, int alpha, int dash, double phase) {
        double R = r / DOT, in = Math.max(0, R - thick);
        int acx = (int) Math.floor(cx / DOT), acy = (int) Math.floor(cy / DOT), m = (int) Math.ceil(R);
        for (int y = -m; y <= m; y++) {
            double o2 = R * R - y * y, i2 = in * in - y * y;
            if (o2 < 0) continue;
            int xo = (int) Math.floor(Math.sqrt(o2)), xi = i2 > 0 ? (int) Math.floor(Math.sqrt(i2)) + 1 : 0;
            for (int x = xi; x <= xo; x++) {
                if (dash == 0 || on(x, y, dash, phase, R)) art(acx + x, acy + y, rgb, alpha);
                if (x != 0 && (dash == 0 || on(-x, y, dash, phase, R))) art(acx - x, acy + y, rgb, alpha);
            }
        }
    }

    private static boolean on(int x, int y, int dash, double phase, double r) {
        double len = (Math.atan2(y, x) + phase) * r;
        return Math.floorMod((int) Math.floor(len / dash), 2) == 0;
    }

    public void ring(double cx, double cy, double r, int thick, int rgb, int alpha) {
        ring(cx, cy, r, thick, rgb, alpha, 0, 0);
    }

    /** Filled pixel ellipse. {@code dither} draws a checkerboard, which reads as a lighter veil. */
    public void ellipse(double cx, double cy, double rx, double ry, int rgb, int alpha, boolean dither) {
        double ax = rx / DOT, ay = ry / DOT;
        int acx = (int) Math.floor(cx / DOT), acy = (int) Math.floor(cy / DOT), m = (int) Math.floor(ay);
        for (int y = -m; y <= m; y++) {
            int span = (int) Math.floor(ax * Math.sqrt(Math.max(0, 1 - (y * y) / (ay * ay))));
            if (!dither) rect((acx - span) * DOT, (acy + y) * DOT, (span * 2 + 1) * DOT, DOT, rgb, alpha);
            else for (int x = -span; x <= span; x++) if (((acx + x + acy + y) & 1) == 0) art(acx + x, acy + y, rgb, alpha);
        }
    }

    public void disc(double cx, double cy, double r, int rgb, int alpha) {
        ellipse(cx, cy, r, r, rgb, alpha, false);
    }

    /**
     * Draws a frame with its top-left corner at (x, y), in virtual pixels.
     *
     * @param tint  colour blended over the sprite by {@code tintA}/256
     * @param alpha 256 = opaque
     */
    public void blit(Strip s, int frame, int x, int y, int scale, boolean flip, int tint, int tintA, int alpha) {
        int[] src = s.px[Math.floorMod(frame, s.frames)];
        int fw = s.fw;
        if (scale == 2 && alpha >= 256 && y + s.top * 2 >= -head && y + s.bottom * 2 <= h && x >= 0 && x + fw * 2 <= w) {
            blitDouble(s, src, x, y, flip, tint, tintA);
            return;
        }
        for (int sy = s.top; sy < s.bottom; sy++) {
            int dy = y + sy * scale + head;
            int ya = Math.max(0, dy), yb = Math.min(h + head, dy + scale);
            if (ya >= yb) continue;
            for (int sx = s.left; sx < s.right; sx++) {
                int c = src[sy * fw + sx], a = c >>> 24;
                if (a == 0) continue;
                int dx = x + (flip ? fw - 1 - sx : sx) * scale;
                int xa = Math.max(0, dx), xb = Math.min(w, dx + scale);
                if (xa >= xb) continue;
                c &= 0xFFFFFF;
                if (tintA > 0) c = mix(c, tint, tintA);
                int k = a == 255 ? alpha : (a * alpha) >> 8;
                for (int yy = ya; yy < yb; yy++) {
                    int row = yy * w;
                    if (k >= 256) for (int xx = xa; xx < xb; xx++) data[row + xx] = c;
                    else for (int xx = xa; xx < xb; xx++) data[row + xx] = mix(data[row + xx], c, k);
                }
            }
        }
    }

    /** The common case, fully on the canvas and opaque: every art pixel becomes a 2x2 block. */
    private void blitDouble(Strip s, int[] src, int x, int y, boolean flip, int tint, int tintA) {
        int fw = s.fw, step = flip ? -1 : 1;
        for (int sy = s.top; sy < s.bottom; sy++) {
            int di = (y + sy * 2 + head) * w + x + (flip ? fw - 1 - s.left : s.left) * 2, si = sy * fw + s.left;
            for (int sx = s.left; sx < s.right; sx++, si++, di += step * 2) {
                int c = src[si], a = c >>> 24;
                if (a == 0) continue;
                if (tintA > 0) c = mix(c, tint, tintA);
                if (a == 255) {
                    c &= 0xFFFFFF;
                    data[di] = c;
                    data[di + 1] = c;
                    data[di + w] = c;
                    data[di + w + 1] = c;
                } else {
                    data[di] = mix(data[di], c, a);
                    data[di + 1] = mix(data[di + 1], c, a);
                    data[di + w] = mix(data[di + w], c, a);
                    data[di + w + 1] = mix(data[di + w + 1], c, a);
                }
            }
        }
    }

    /** Draws a frame rotated in steps of 22.5 degrees around its centre, nearest neighbour on the art grid. */
    public void blitRotated(Strip s, int frame, double cx, double cy, double angle, int scale) {
        double a = Math.round(angle / (Math.PI / 8)) * (Math.PI / 8), cos = Math.cos(a), sin = Math.sin(a);
        int m = (int) Math.ceil(Math.hypot(s.fw, s.fh) / 2), ox = snap(cx), oy = snap(cy), f = Math.floorMod(frame, s.frames);
        for (int y = -m; y <= m; y++) {
            for (int x = -m; x <= m; x++) {
                int sx = (int) Math.floor(x * cos + y * sin + s.fw / 2.0), sy = (int) Math.floor(-x * sin + y * cos + s.fh / 2.0);
                int c = s.argb(f, sx, sy);
                if ((c >>> 24) > 0) rect(ox + x * scale, oy + y * scale, scale, scale, c & 0xFFFFFF, (c >>> 24) == 255 ? 256 : c >>> 24);
            }
        }
    }

    /** Clockwise arc starting at the top that covers {@code part} (0..1) of a circle: a countdown. */
    public void arc(double cx, double cy, double r, int thick, double part, int rgb, int alpha) {
        int n = (int) (r * Math.PI * 2 / DOT);
        for (int i = 0; i < n * part; i++) {
            double a = -Math.PI / 2 + i * Math.PI * 2 / n;
            dot(cx + Math.cos(a) * r, cy + Math.sin(a) * r, thick, rgb, alpha);
        }
    }

    /** Moves one row (counted from the top of the picture) a little closer to another picture. */
    public void fadeRowTo(PixelBuffer o, int row, int amount) {
        for (int i = row * w, end = i + w; i < end; i++) {
            if (data[i] == o.data[i]) continue;
            int m = mix(data[i], o.data[i], amount);
            data[i] = m == data[i] ? o.data[i] : m;
        }
    }

    /** Blends the whole picture towards a colour. */
    public void veil(int rgb, int alpha) {
        rect(0, -head, w, h + head, rgb, alpha);
    }

    /** Drains the colour out of the picture ({@code amount} 0..256). */
    public void desaturate(int amount) {
        if (amount <= 0) return;
        for (int i = 0; i < data.length; i++) {
            int c = data[i], y = ((c >> 16 & 255) * 77 + (c >> 8 & 255) * 150 + (c & 255) * 29) >> 8;
            data[i] = mix(c, y * 0x010101, amount);
        }
    }
}
