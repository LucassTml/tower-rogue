"""Shared pixel-art toolkit for Twice Cursed sprites.

Draw on a Canvas with flat colours taken from 5-step hue-shifted ramps, then call outline().
Coordinates are art pixels; every shape is hard-edged (no anti-aliasing).
"""
import math
import os
import random

from PIL import Image

OUT = (0x1B, 0x10, 0x18, 255)
ROOT = os.path.join(os.path.dirname(__file__), "..", "..", "src", "main", "resources", "sprites")

# dark -> light, hue-shifted (shadows cooler, lights warmer)
RAMPS = {
    "skin":   ["5a2f3a", "94504a", "cc8266", "eab08a", "fbdcb8"],
    "flesh":  ["4a1c2c", "8a3344", "c65a5e", "e88d80", "f9c3ae"],
    "blood":  ["3a0d18", "701a22", "a82a2a", "d8483a", "f58a62"],
    "fire":   ["5a1620", "a8321e", "e8662a", "f8a83c", "ffe68a"],
    "gold":   ["4e2a1a", "8a5220", "c88a2c", "eec04a", "fff0a0"],
    "wood":   ["2e1a1e", "543028", "80502f", "aa7642", "d2a468"],
    "leaf":   ["15282c", "24502f", "3f7a36", "74a840", "bcd868"],
    "toxic":  ["1c2c20", "34582a", "5e9230", "9ccc3e", "e0f47c"],
    "teal":   ["10283a", "1c505a", "2e8a80", "5cc2a0", "b4efc8"],
    "ice":    ["20305c", "345a94", "5494c8", "8ccce8", "dcf8fc"],
    "blue":   ["1a1e4a", "2a3a86", "3e64c0", "6a9ce8", "b0d8fa"],
    "purple": ["22143e", "43246a", "6e3c9c", "a468cc", "dca8f0"],
    "pink":   ["481a40", "84305e", "c25080", "ec86a0", "fcc6c8"],
    "stone":  ["25222e", "45424e", "6e6b74", "9c9a9c", "cfcdc4"],
    "iron":   ["1c2030", "383f54", "5f6a80", "94a0b0", "d4dee0"],
    "bone":   ["4a3a3e", "80685c", "b89c80", "e0caa4", "faf0d4"],
    "cloth":  ["2a2430", "4c4150", "766676", "a4929a", "d4c4be"],
    "dark":   ["0c0a14", "18141f", "282232", "3d3448", "584c62"],
    "dirt":   ["2c2024", "4a342e", "6c4c3a", "8c6a4c", "ae8c66"],
    "grass":  ["1e2c2c", "30462f", "476338", "628044", "84a052"],
    "snow":   ["4c5c84", "7488ac", "a0b6cc", "ccdce4", "f4f8f4"],
    "ash":    ["1e181e", "342a2e", "4e4040", "6c5a54", "90796c"],
}


def rgba(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def ramp(name):
    return [rgba(h) for h in RAMPS[name]]


class Canvas:
    def __init__(self, w, h, seed=1):
        self.w, self.h = w, h
        self.img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        self.px = self.img.load()
        self.rng = random.Random(seed)

    def get(self, x, y):
        return self.px[x, y] if 0 <= x < self.w and 0 <= y < self.h else (0, 0, 0, 0)

    def dot(self, x, y, c):
        x, y = int(round(x)), int(round(y))
        if 0 <= x < self.w and 0 <= y < self.h:
            self.px[x, y] = c

    def rect(self, x, y, w, h, c):
        for j in range(int(h)):
            for i in range(int(w)):
                self.dot(x + i, y + j, c)

    def line(self, x0, y0, x1, y1, c, width=1):
        n = int(max(abs(x1 - x0), abs(y1 - y0))) or 1
        for i in range(n + 1):
            x, y = x0 + (x1 - x0) * i / n, y0 + (y1 - y0) * i / n
            if width == 1:
                self.dot(x, y, c)
            else:
                self.rect(round(x - (width - 1) / 2), round(y - (width - 1) / 2), width, width, c)

    def mask_fill(self, inside, c):
        for y in range(self.h):
            for x in range(self.w):
                if inside(x + 0.5, y + 0.5):
                    self.px[x, y] = c

    def ellipse(self, cx, cy, rx, ry, c):
        self.mask_fill(lambda x, y: ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1, c)

    def poly(self, pts, c):
        def inside(x, y):
            hit, j = False, len(pts) - 1
            for i in range(len(pts)):
                (xi, yi), (xj, yj) = pts[i], pts[j]
                if (yi > y) != (yj > y) and x < (xj - xi) * (y - yi) / (yj - yi) + xi:
                    hit = not hit
                j = i
            return hit
        self.mask_fill(inside, c)

    def ball(self, cx, cy, rx, ry, r, lx=-0.45, ly=-0.6, dither=True):
        """Shaded ellipsoid using all five ramp steps, lit from the top-left."""
        for y in range(self.h):
            for x in range(self.w):
                nx, ny = (x + 0.5 - cx) / rx, (y + 0.5 - cy) / ry
                d = nx * nx + ny * ny
                if d > 1:
                    continue
                nz = math.sqrt(1 - d)
                l = nx * lx + ny * ly + nz * 0.66
                v = (l + 0.35) / 1.25 * 4.6
                if dither:
                    v += 0.22 if (x + y) % 2 == 0 else -0.22
                self.px[x, y] = r[max(0, min(4, int(v)))]

    def shade_box(self, x, y, w, h, r, base=2):
        """Box with a lit top/left edge and a shadowed bottom/right edge."""
        self.rect(x, y, w, h, r[base])
        self.rect(x, y, w, 1, r[min(4, base + 1)])
        self.rect(x, y, 1, h, r[min(4, base + 1)])
        self.rect(x, y + h - 1, w, 1, r[max(0, base - 1)])
        self.rect(x + w - 1, y, 1, h, r[max(0, base - 1)])

    def speckle(self, r_from, c, chance):
        """Randomly recolours pixels of colour r_from (texture)."""
        for y in range(self.h):
            for x in range(self.w):
                if self.px[x, y] == r_from and self.rng.random() < chance:
                    self.px[x, y] = c

    def eye(self, cx, cy, rx=2, ry=3, glint=True, white=False):
        """Isaac-style glossy dark eye."""
        if white:
            self.ellipse(cx, cy, rx + 1, ry + 1, (245, 240, 232, 255))
        self.ellipse(cx, cy, rx, ry, (18, 10, 18, 255))
        if glint:
            self.dot(cx - 1, cy - ry + 1, (255, 255, 255, 255))

    def outline(self, c=OUT, diagonal=False):
        """One-pixel dark outline around everything drawn so far. Leave a 1px margin."""
        src = self.img.copy().load()
        n = [(1, 0), (-1, 0), (0, 1), (0, -1)] + ([(1, 1), (1, -1), (-1, 1), (-1, -1)] if diagonal else [])
        for y in range(self.h):
            for x in range(self.w):
                if src[x, y][3] == 0:
                    for dx, dy in n:
                        a, b = x + dx, y + dy
                        if 0 <= a < self.w and 0 <= b < self.h and src[a, b][3] > 0:
                            self.px[x, y] = c
                            break

    def paste(self, other, dx=0, dy=0):
        img = other.img if isinstance(other, Canvas) else other
        self.img.alpha_composite(img, (max(0, dx), max(0, dy)), (max(0, -dx), max(0, -dy)))
        self.px = self.img.load()

    def flipped(self):
        c = Canvas(self.w, self.h)
        c.img = self.img.transpose(Image.FLIP_LEFT_RIGHT)
        c.px = c.img.load()
        return c


def save_strip(name, frames):
    """Saves frames (Canvas list) as sprites/<name>.png."""
    w, h = frames[0].w, frames[0].h
    out = Image.new("RGBA", (w * len(frames), h), (0, 0, 0, 0))
    for i, f in enumerate(frames):
        out.paste(f.img, (i * w, 0))
    path = os.path.join(ROOT, name + ".png")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    out.save(path)


def contact_sheet(names, out, zoom=4, cols=8, bg=(88, 104, 72, 255)):
    """Review image: first frames of the given sprites, enlarged."""
    ims = []
    for n in names:
        im = Image.open(os.path.join(ROOT, n + ".png")).convert("RGBA")
        ims.append(im)
    cw, ch = max(i.width for i in ims) + 4, max(i.height for i in ims) + 4
    rows = (len(ims) + cols - 1) // cols
    sheet = Image.new("RGBA", (cw * cols, ch * rows), bg)
    for k, im in enumerate(ims):
        sheet.alpha_composite(im, (k % cols * cw + 2, k // cols * ch + 2))
    sheet.resize((sheet.width * zoom, sheet.height * zoom), Image.NEAREST).save(out)


# ---------------------------------------------------------------------------------------------
# Sculpting helpers (monsters, bosses, tiles): shapes shaded with the same light as Canvas.ball
# ---------------------------------------------------------------------------------------------
def mix(a, b, t):
    """Colour a blended towards b, keeping a's alpha."""
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3)) + (a[3],)


def hexramp(*hexes):
    return [rgba(h) for h in hexes]


class Sculpt(Canvas):
    """Canvas with superellipse blobs, shaded polygons, tapered limbs and layers."""

    @staticmethod
    def level(nx, ny, tone=0.0):
        nz = math.sqrt(max(0.0, 1 - nx * nx - ny * ny))
        return (nx * -0.45 + ny * -0.6 + nz * 0.66 + 0.35) / 1.25 * 4.6 + tone

    def _tone(self, x, y, v, r, dither):
        v += dither if (x + y) % 2 == 0 else -dither
        self.px[x, y] = r[max(0, min(len(r) - 1, int(v)))]

    def blob(self, cx, cy, rx, ry, r, p=2.4, tone=0.0, dither=0.16, clip=None):
        """Shaded superellipse: p=2 is an ellipse, higher is boxier. clip(x, y) can cut it."""
        for y in range(max(0, int(cy - ry) - 1), min(self.h, int(cy + ry) + 2)):
            for x in range(max(0, int(cx - rx) - 1), min(self.w, int(cx + rx) + 2)):
                nx, ny = (x + 0.5 - cx) / rx, (y + 0.5 - cy) / ry
                if abs(nx) ** p + abs(ny) ** p > 1 or (clip and not clip(x + 0.5, y + 0.5)):
                    continue
                d = math.hypot(nx, ny)
                k = min(1.0, 0.995 / d) if d > 0 else 1
                self._tone(x, y, self.level(nx * k, ny * k, tone), r, dither)

    def shape(self, pts, r, tone=0.0, dither=0.16, round_=0.8):
        """Polygon shaded as if it bulged inside its bounding box."""
        xs, ys = [p[0] for p in pts], [p[1] for p in pts]
        cx, cy = (min(xs) + max(xs)) / 2, (min(ys) + max(ys)) / 2
        rx, ry = max(1, (max(xs) - min(xs)) / 2), max(1, (max(ys) - min(ys)) / 2)
        tmp = Canvas(self.w, self.h)
        tmp.poly(pts, OUT)
        for y in range(self.h):
            for x in range(self.w):
                if tmp.px[x, y][3]:
                    nx, ny = (x + 0.5 - cx) / rx * round_, (y + 0.5 - cy) / ry * round_
                    d = math.hypot(nx, ny)
                    k = min(1.0, 0.995 / d) if d > 0 else 1
                    self._tone(x, y, self.level(nx * k, ny * k, tone), r, dither)

    def tube(self, pts, w0, w1, r, tone=0.0, dither=0.1):
        """Tapered limb along a polyline; w0/w1 are the radii at the start and the end."""
        seg = [math.dist(a, b) or 0.001 for a, b in zip(pts, pts[1:])]
        total, m = sum(seg), max(w0, w1) + 1
        x0, x1 = min(p[0] for p in pts) - m, max(p[0] for p in pts) + m
        y0, y1 = min(p[1] for p in pts) - m, max(p[1] for p in pts) + m
        for y in range(max(0, int(y0)), min(self.h, int(y1) + 1)):
            for x in range(max(0, int(x0)), min(self.w, int(x1) + 1)):
                px, py, run, best = x + 0.5, y + 0.5, 0.0, None
                for (ax, ay), (bx, by), s in zip(pts, pts[1:], seg):
                    t = max(0, min(1, ((px - ax) * (bx - ax) + (py - ay) * (by - ay)) / (s * s)))
                    qx, qy = ax + (bx - ax) * t, ay + (by - ay) * t
                    w = w0 + (w1 - w0) * (run + s * t) / total
                    d = math.hypot(px - qx, py - qy) / max(0.3, w)
                    if d <= 1 and (best is None or d < best[0]):
                        best = (d, (px - qx) / max(0.3, w), (py - qy) / max(0.3, w))
                    run += s
                if best:
                    self._tone(x, y, self.level(best[1] * 0.99, best[2] * 0.99, tone), r, dither)

    def layer(self):
        return Sculpt(self.w, self.h)

    def over(self, other, dx=0, dy=0, seam=0.75):
        """Pastes a layer and darkens what lies right around it, so overlapping parts stay readable."""
        s = other.px
        if seam > 0:
            mark = []
            for y in range(self.h):
                for x in range(self.w):
                    sx, sy = x - dx, y - dy
                    if self.px[x, y][3] < 255:
                        continue
                    if 0 <= sx < other.w and 0 <= sy < other.h and s[sx, sy][3]:
                        continue
                    for ox, oy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                        a, b = sx + ox, sy + oy
                        if 0 <= a < other.w and 0 <= b < other.h and s[a, b][3] == 255:
                            mark.append((x, y))
                            break
            for x, y in mark:
                self.px[x, y] = mix(self.px[x, y], OUT, seam)
        self.paste(other, dx, dy)
        return self

    def stamp(self, x, y, rows, pal):
        """Hand-placed pixels: one character per pixel, looked up in pal; anything unknown is skipped."""
        for j, row in enumerate(rows):
            for i, ch in enumerate(row):
                if ch in pal:
                    self.dot(x + i, y + j, pal[ch])

    def shift(self, dx, dy):
        c = Sculpt(self.w, self.h)
        c.paste(self, dx, dy)
        return c

    def mirrored(self):
        c = Sculpt(self.w, self.h)
        c.img = self.img.transpose(Image.FLIP_LEFT_RIGHT)
        c.px = c.img.load()
        return c

    def over_opaque(self, x, y, c):
        """Dot that only lands on what is already drawn."""
        if self.get(int(round(x)), int(round(y)))[3]:
            self.dot(x, y, c)


def strip_sheet(names, out, zoom=5, cols=2, bg=(88, 104, 72, 255)):
    """Review image with every frame of the given sprites."""
    ims = [Image.open(os.path.join(ROOT, n + ".png")).convert("RGBA") for n in names]
    cw, ch = max(i.width for i in ims) + 6, max(i.height for i in ims) + 2
    sheet = Image.new("RGBA", (cw * cols, ch * ((len(ims) + cols - 1) // cols)), bg)
    for k, im in enumerate(ims):
        sheet.alpha_composite(im, (k % cols * cw + 3, k // cols * ch + 1))
    sheet.resize((sheet.width * zoom, sheet.height * zoom), Image.NEAREST).save(out)
