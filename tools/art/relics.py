"""Relic icons, 24x24 (sprites/relics/<id>.png). One small function per relic, built from shared parts.

The list comes from data/relics.json: relics without a drawing get a generic trinket in their own colour and are reported.
Run: python3 tools/art/relics.py [sheet.png [first [count]]]
"""
import json
import math
import os
import re
import sys

from pixelkit import OUT, RAMPS, ROOT, Canvas, contact_sheet, ramp, rgba, save_strip

DATA = os.path.join(ROOT, "..", "data", "relics.json")
WHITE = (255, 255, 255, 255)
ART = {}


def relic(*ids):
    def add(f):
        for i in ids:
            ART[i] = f
        return f
    return add


# ---------------------------------------------------------------- parts

def mix(a, b, t):
    return tuple(int(a[i] * (1 - t) + b[i] * t) for i in range(3)) + (255,)


def tone(h):
    """Five-step ramp around a hex colour, shadows cooler and lights warmer."""
    c = rgba(h)
    return [mix(c, (30, 12, 44), 0.72), mix(c, (40, 16, 50), 0.42), c, mix(c, (255, 240, 200), 0.36), mix(c, (255, 250, 230), 0.72)]


def r_(name):
    return name if isinstance(name, list) else tone(name) if name.startswith("#") else ramp(name)


def bevel(c, inside, name, base=2, soft=True):
    """Fills a mask with one ramp: lit on top-left edges, shadowed on bottom-right ones."""
    r = r_(name)
    m = {(x, y) for y in range(c.h) for x in range(c.w) if inside(x + 0.5, y + 0.5)}
    for x, y in m:
        lit = ((x - 1, y) not in m) + ((x, y - 1) not in m)
        dark = ((x + 1, y) not in m) + ((x, y + 1) not in m)
        k = base
        if dark:
            k = base - 1
        elif lit == 2:
            k = base + 2
        elif lit == 1:
            k = base + 1
        elif soft and ((x + 2, y) not in m or (x, y + 2) not in m) and (x + y) % 2:
            k = base - 1
        c.px[x, y] = r[max(0, min(4, k))]


def poly(c, pts, name, base=2):
    def inside(x, y):
        hit, j = False, len(pts) - 1
        for i in range(len(pts)):
            (xi, yi), (xj, yj) = pts[i], pts[j]
            if (yi > y) != (yj > y) and x < (xj - xi) * (y - yi) / (yj - yi) + xi:
                hit = not hit
            j = i
        return hit
    bevel(c, inside, name, base)


def box(c, x, y, w, h, name, base=2):
    bevel(c, lambda a, b: x <= a < x + w and y <= b < y + h, name, base)


def oval(c, cx, cy, rx, ry, name, base=2):
    bevel(c, lambda x, y: ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1, name, base)


def ball(c, cx, cy, rx, ry, name):
    c.ball(cx, cy, rx, ry, r_(name))


def ring(c, cx, cy, rx, ry, t, name, base=2):
    def inside(x, y):
        return ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1 and ((x - cx) / (rx - t)) ** 2 + ((y - cy) / (ry - t)) ** 2 > 1
    bevel(c, inside, name, base)


def stick(c, x0, y0, x1, y1, w, name, base=2):
    """Thick rounded stroke with bevelled edges."""
    dx, dy = x1 - x0, y1 - y0
    n = dx * dx + dy * dy or 1

    def inside(x, y):
        t = max(0, min(1, ((x - x0) * dx + (y - y0) * dy) / n))
        return math.hypot(x - x0 - t * dx, y - y0 - t * dy) <= w / 2
    bevel(c, inside, name, base)


def art(c, x, y, text, *names):
    """Bitmap text: 0-4 first ramp, a-e second, A-E third, '#' ink, 'w' white."""
    rr = [r_(n) for n in names]
    keys = {ch: rr[k][i] for k, s in enumerate(("01234", "abcde", "ABCDE")) if k < len(rr) for i, ch in enumerate(s)}
    keys.update({"#": OUT, "w": WHITE})
    for j, row in enumerate(text.split()):
        for i, ch in enumerate(row):
            if ch != ".":
                c.dot(x + i, y + j, keys[ch])


def dots(c, color, *pts):
    for x, y in pts:
        c.dot(x, y, color)


def face(c, cx, cy, gap=3, mood="flat", size=1):
    """Glossy Isaac-like eyes and a tiny mouth."""
    for s in (-1, 1):
        x = cx + s * gap - (size if s > 0 else 0)
        c.rect(x, cy, size + 1, size + 2, OUT)
        c.dot(x, cy, WHITE)
    y = cy + size + 3
    if mood == "flat":
        c.rect(cx - 1, y, 2, 1, OUT)
    elif mood == "sad":
        dots(c, OUT, (cx - 2, y + 1), (cx - 1, y), (cx, y), (cx + 1, y + 1))
    elif mood == "happy":
        dots(c, OUT, (cx - 2, y - 1), (cx - 1, y), (cx, y), (cx + 1, y - 1))
    elif mood == "open":
        c.rect(cx - 1, y - 1, 2, 2, OUT)
    elif mood == "angry":
        dots(c, OUT, (cx - gap - 1, cy - 2), (cx - gap, cy - 1), (cx + gap, cy - 2), (cx + gap - 1, cy - 1), (cx - 1, y), (cx, y))


def gem(c, cx, cy, rx, ry, name, flat=0.35):
    """Faceted stone; the girdle sits at `flat` of the height."""
    r = r_(name)
    top, mid, bot = cy - ry, cy - ry + 2 * ry * flat, cy + ry
    poly(c, [(cx - rx * 0.55, top), (cx + rx * 0.55, top), (cx + rx, mid), (cx, bot), (cx - rx, mid)], name)
    c.poly([(cx - rx * 0.55, top + 1), (cx - rx * 0.1, top + 1), (cx - rx * 0.4, mid), (cx - rx + 1, mid)], r[4])
    c.poly([(cx - rx * 0.4, mid), (cx + rx * 0.3, mid), (cx, bot - 1)], r[3])
    c.poly([(cx + rx * 0.3, mid), (cx + rx - 1, mid), (cx + 0.5, bot - 1)], r[1])
    c.line(cx - rx + 1, mid, cx + rx - 2, mid, r[4])


def jar(c, glass="ice", lid="iron", fill=None, level=10, x=5, y=3, w=14, h=19):
    """Glass jar; `fill` is the content ramp from row `level` down."""
    g = r_(glass)
    c.rect(x, y + 5, w, h - 6, mix(g[1], (20, 18, 34), 0.45))
    c.rect(x + 1, y + 4, w - 2, h - 4, mix(g[1], (20, 18, 34), 0.45))
    if fill:
        f = r_(fill)
        c.rect(x + 1, level, w - 2, y + h - 1 - level, f[2])
        c.rect(x + 1, level, w - 2, 1, f[3])
        c.rect(x + w - 3, level + 1, 2, y + h - 2 - level, f[1])
        c.rect(x + 1, y + h - 3, w - 2, 2, f[1])
    for yy in range(y + 4, y + h):
        c.dot(x if y + 4 < yy < y + h - 1 else x + 1, yy, g[3])
        c.dot(x + w - 1 if y + 4 < yy < y + h - 1 else x + w - 2, yy, g[2])
    c.rect(x + 1, y + h - 1, w - 2, 1, g[2])
    box(c, x + 1, y, w - 2, 4, lid)


def shine(c, x=7, y=9, n=5):
    c.rect(x, y, 1, n, (255, 255, 255, 255))
    c.dot(x, y + n + 1, WHITE)


def book(c, cover, pages="bone", spine=None, x=4, y=2, w=16, h=20):
    r, p = r_(cover), r_(pages)
    box(c, x, y, w, h, cover)
    c.rect(x + 2, y + h - 4, w - 2, 3, p[3])
    c.rect(x + 2, y + h - 3, w - 2, 1, p[2])
    c.rect(x + 1, y + h - 1, w - 1, 1, r[1])
    c.rect(x, y + 1, 3, h - 2, r[1])
    c.rect(x + 1, y + 1, 1, h - 2, r[2])
    if spine:
        for yy in (y + 4, y + h - 8):
            c.rect(x, yy, 3, 1, r_(spine)[3])


def paper(c, name="bone", x=5, y=2, w=14, h=20, torn=False, curl=True):
    r = r_(name)
    box(c, x, y, w, h, name, 3)
    if curl:
        c.poly([(x + w - 4, y), (x + w, y + 4), (x + w, y)], (0, 0, 0, 0))
        c.poly([(x + w - 4, y), (x + w, y + 4), (x + w - 4, y + 4)], r[1])
    if torn:
        for i in range(0, w, 3):
            c.rect(x + i, y + h - 1, 1, 1, (0, 0, 0, 0))
            c.rect(x + i + 1, y + h - 1, 1, 1, r[2])


def text(c, x, y, ws, col=None, gap=2):
    """Fake handwriting: one line per width in `ws`."""
    for i, w in enumerate(ws):
        for k in range(w):
            if (k * 7 + i * 5) % 6 != 4:
                c.dot(x + k, y + i * gap, col or ramp("cloth")[1])


def tooth(c, name, cx=12, cy=12, s=1.0):
    r = r_(name)

    def inside(x, y):
        u, v = (x - cx) / s, (y - cy) / s
        crown = (u / 8) ** 2 + ((v + 3.5) / 6) ** 2 <= 1 and not (abs(u) < 1.6 and v < -7.6)
        roots = -1 < v < 9.5 and (abs(u - 4.2 + v * 0.12) < 2.8 - v * 0.17 or abs(u + 4.2 - v * 0.12) < 2.8 - v * 0.17)
        return crown or roots
    bevel(c, inside, name, 3)
    c.ellipse(cx - 3.4 * s, cy - 5 * s, 1.6 * s, 1.8 * s, r[4])


def heart(c, name, cx=12, cy=12, s=1.0):
    def inside(x, y):
        u, v = abs((x - cx) / s), (y - cy) / s
        return (u - 4.2) ** 2 + (v + 3.2) ** 2 <= 23 or (v > -3 and u + (v + 2.4) * 0.92 < 9.3 and v < 9)
    bevel(c, inside, name)
    c.ellipse(cx - 4.6 * s, cy - 4.4 * s, 1.9 * s, 1.6 * s, r_(name)[4])


def gear(c, cx, cy, ro, ri, teeth, name, hole=2.2):
    def inside(x, y):
        d, a = math.hypot(x - cx, y - cy), math.atan2(y - cy, x - cx)
        return hole < d <= (ro if math.cos(a * teeth) > 0.1 else ri)
    bevel(c, inside, name)


def coin(c, cx, cy, r, name="gold", face_=None):
    rr = r_(name)
    oval(c, cx, cy, r, r, name, 2)
    c.ellipse(cx, cy, r - 1.6, r - 1.6, rr[3])
    c.ellipse(cx + 0.5, cy + 0.5, r - 2, r - 2, rr[2])


def flame(c, cx, base, w, h, name="fire", lean=0.0):
    r = r_(name)
    for f, k in ((1, 2), (0.7, 3), (0.4, 4)):
        for y in range(int(round(h * f))):
            u = y / (h * f)
            half = w * f / 2 * math.sin(min(1.0, u * 0.9 + 0.28) * math.pi) ** 0.8
            x = cx + lean * u * u + math.sin(u * 5) * 0.6
            for i in range(int(round(x - half)), int(round(x + half))):
                c.dot(i, base - y, r[k])


def sparkle(c, x, y, col=WHITE, big=False):
    dots(c, col, (x, y), (x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1))
    if big:
        dots(c, col, (x - 2, y), (x + 2, y), (x, y - 2), (x, y + 2))


def crown(c, name, x=3, y=6, w=18, h=13, stones=("blood", "blue", "blood")):
    n = 3
    pts = [(x, y + h)]
    for i in range(n):
        a = x + w * i / n
        pts += [(a + (0 if i else 0), y + (3 if i != 1 else 0)), (a + w / n / 2, y + h * 0.55)] if i == 0 else \
               [(a + 0.0, y + h * 0.55), (a + w / n / 2, y - 1), (a + w / n, y + h * 0.55)] if i == 1 else [(a + w / n / 2, y + h * 0.55), (a + w / n, y + 3)]
    pts.append((x + w, y + h))
    poly(c, pts, name)
    r = r_(name)
    c.rect(x + 1, y + h - 4, w - 2, 1, r[4])
    c.rect(x + 1, y + h - 1, w - 2, 1, r[1])
    for i, s in enumerate(stones):
        cx = x + w * (i + 0.5) / len(stones)
        c.rect(cx - 1, y + h - 3, 2, 2, r_(s)[3])
        c.dot(cx, y + h - 2, r_(s)[1])


# ---------------------------------------------------------------- common

@relic("whetstone")
def _(c):
    poly(c, [(2, 15), (14, 9), (22, 13), (22, 18), (10, 23), (2, 20)], "stone")
    c.poly([(3, 15), (14, 10), (21, 13), (10, 18)], ramp("stone")[3])
    poly(c, [(4, 13), (17, 2), (20, 1), (20, 4), (8, 15)], "iron", 3)
    stick(c, 4, 14, 7, 17, 2.4, "wood")
    sparkle(c, 12, 14, ramp("fire")[4])
    dots(c, ramp("fire")[3], (15, 13), (16, 11), (10, 17), (14, 16))


@relic("frozen_core")
def _(c):
    ball(c, 12, 12, 9, 9, "ice")
    ball(c, 12, 12, 4.5, 4.5, "blue")
    i = ramp("ice")
    for a in range(6):
        x, y = 12 + 10 * math.cos(a * math.pi / 3 + 0.5), 12 + 10 * math.sin(a * math.pi / 3 + 0.5)
        poly(c, [(x, y), (12 + 7 * math.cos(a * math.pi / 3 + 0.9), 12 + 7 * math.sin(a * math.pi / 3 + 0.9)),
                 (12 + 7 * math.cos(a * math.pi / 3 + 0.1), 12 + 7 * math.sin(a * math.pi / 3 + 0.1))], "ice", 3)
    for a in range(3):
        dx, dy = 3 * math.cos(a * math.pi / 3 + 0.5), 3 * math.sin(a * math.pi / 3 + 0.5)
        c.line(11.5 - dx, 11.5 - dy, 11.5 + dx, 11.5 + dy, i[4])


@relic("mana_crystal")
def _(c):
    gem(c, 12, 11, 5.5, 10.5, "blue", 0.28)
    gem(c, 5.5, 16, 3.4, 6.2, "blue", 0.28)
    gem(c, 18.5, 17, 3.2, 5, "blue", 0.28)
    oval(c, 12, 21, 9, 2.2, "stone", 1)


@relic("soul_jar")
def _(c):
    jar(c, "purple", "wood", None)
    p = ramp("purple")
    c.ellipse(12, 14, 4.5, 4.5, p[4])
    c.poly([(8, 14), (16, 14), (16, 20), (14, 18), (12, 20), (10, 18), (8, 20)], p[4])
    c.rect(15, 13, 1, 6, p[3])
    face(c, 12, 12, 3, "open")
    shine(c, 7, 8, 3)


@relic("golden_idol")
def _(c):
    box(c, 5, 19, 14, 4, "stone", 2)
    poly(c, [(7, 19), (8, 13), (16, 13), (17, 19)], "gold")
    oval(c, 12, 8.5, 7, 6.8, "gold")
    box(c, 3, 8, 3, 4, "gold")
    box(c, 18, 8, 3, 4, "gold")
    c.rect(7, 4, 10, 1, ramp("gold")[4])
    for x in (8, 13):
        c.rect(x, 7, 3, 3, OUT)
        c.dot(x, 7, ramp("leaf")[4])
        c.dot(x + 1, 8, ramp("leaf")[3])
    c.rect(9, 11, 6, 2, OUT)
    dots(c, ramp("gold")[4], (10, 11), (12, 11), (14, 11), (9, 12), (11, 12), (13, 12))
    c.line(9, 16, 14, 16, ramp("gold")[1])


@relic("field_medic")
def _(c):
    stick(c, 8, 6, 8, 3, 2, "wood")
    ring(c, 12, 7, 5, 5, 2, "wood")
    box(c, 2, 8, 20, 14, "bone", 3)
    c.rect(2, 11, 20, 1, ramp("bone")[1])
    c.rect(10, 12, 4, 9, ramp("leaf")[2])
    c.rect(7, 14, 10, 4, ramp("leaf")[2])
    c.rect(10, 12, 1, 9, ramp("leaf")[3])
    c.rect(7, 14, 10, 1, ramp("leaf")[3])
    box(c, 5, 10, 2, 3, "gold")
    box(c, 17, 10, 2, 3, "gold")


@relic("lens")
def _(c):
    stick(c, 15, 15, 20, 20, 4, "wood")
    c.ellipse(9.5, 9.5, 7, 7, ramp("ice")[2])
    c.ellipse(8.5, 8.5, 5, 5, ramp("ice")[3])
    ring(c, 9.5, 9.5, 8.5, 8.5, 2, "gold")
    c.ellipse(10.5, 10.5, 2.6, 2.6, ramp("blue")[1])
    c.ellipse(10.5, 10.5, 1.2, 1.2, OUT)
    c.line(5, 8, 8, 5, WHITE)
    c.dot(5, 10, WHITE)


@relic("supply_cache")
def _(c):
    w = ramp("wood")
    box(c, 2, 7, 20, 15, "wood")
    for y in (11, 15, 18):
        c.rect(3, y, 18, 1, w[1])
    poly(c, [(2, 8), (5, 3), (19, 3), (22, 8)], "wood", 3)
    box(c, 4, 7, 3, 15, "iron")
    box(c, 17, 7, 3, 15, "iron")
    c.rect(10, 11, 4, 6, ramp("blue")[2])
    c.dot(10, 11, w[2]), c.dot(13, 11, w[2])
    c.rect(11, 9, 2, 2, ramp("blue")[3])
    c.rect(11, 12, 1, 3, ramp("blue")[4])


@relic("heartstone")
def _(c):
    heart(c, "stone", 12, 12, 1.12)
    heart(c, "blood", 12, 11.5, 0.62)
    s = ramp("stone")
    for a, b in (((4, 8), (6, 11)), ((19, 7), (17, 10)), ((8, 18), (10, 17))):
        c.line(*a, *b, s[0])


@relic("milk_tooth")
def _(c):
    tooth(c, "bone", 12, 12.5, 1.0)
    face(c, 12, 8, 3, "happy")
    dots(c, ramp("pink")[3], (6, 11), (7, 11), (16, 11), (17, 11))


@relic("soggy_matchbox")
def _(c):
    poly(c, [(2, 12), (14, 8), (22, 12), (22, 17), (10, 22), (2, 18)], "fire", 2)
    c.poly([(3, 12), (14, 9), (21, 12), (10, 16)], ramp("gold")[3])
    c.poly([(6, 12), (13, 10), (17, 12), (10, 14)], ramp("blood")[2])
    c.poly([(11, 17), (21, 13), (21, 16), (11, 20)], ramp("wood")[0])
    for x, y in ((6, 9), (12, 6), (17, 8)):
        c.line(x, y, x + 2, y - 6, ramp("bone")[3])
        c.rect(x + 1, y - 7, 2, 2, ramp("blood")[2])
    b = ramp("blue")
    for x, y in ((3, 20), (7, 22), (18, 20)):
        c.rect(x, y, 2, 2, b[3])
        c.dot(x, y - 1, b[4])


@relic("expired_milk")
def _(c):
    b = ramp("bone")
    poly(c, [(5, 8), (12, 2), (19, 8)], "leaf", 2)
    box(c, 7, 1, 10, 3, "leaf", 3)
    box(c, 5, 8, 14, 14, "#dfe6c0", 3)
    c.rect(5, 11, 14, 5, ramp("leaf")[2])
    art(c, 9, 12, "#.#.#.# .#...#.", "bone")
    c.rect(14, 8, 5, 14, (0, 0, 0, 0)) if False else None
    for x, y in ((6, 17), (9, 18), (16, 19)):
        c.rect(x, y, 2, 2, ramp("toxic")[2])
        c.dot(x, y, ramp("toxic")[3])
    c.rect(15, 5, 2, 5, ramp("toxic")[3])
    c.rect(15, 10, 2, 2, ramp("toxic")[2])


@relic("snow_globe")
def _(c):
    i = ramp("ice")
    ball(c, 12, 10, 9, 9, "blue")
    c.ellipse(12, 10, 8, 8, i[1])
    c.poly([(5, 14), (9, 13), (14, 14), (19, 13), (18, 16), (12, 18), (6, 16)], ramp("snow")[4])
    poly(c, [(8, 14), (11, 6), (14, 14)], "leaf")
    box(c, 13, 11, 4, 4, "blood")
    c.rect(13, 10, 4, 1, ramp("snow")[4])
    dots(c, WHITE, (6, 8), (9, 4), (14, 5), (17, 8), (8, 11), (15, 8), (12, 3))
    c.line(17, 3, 14, 7, i[4])
    c.line(14, 7, 17, 9, i[4])
    c.line(17, 9, 20, 8, i[4])
    poly(c, [(5, 17), (19, 17), (21, 22), (3, 22)], "wood")
    c.rect(9, 19, 6, 2, ramp("gold")[3])


@relic("pocket_lint")
def _(c):
    for x, y, rx, ry in ((7, 14, 5, 5), (16, 14, 5.5, 5), (12, 9, 6, 5.5), (12, 16, 7, 5)):
        ball(c, x, y, rx, ry, "#b9b2a6")
    r = tone("#b9b2a6")
    for a, b in (((3, 9), (5, 7)), ((20, 8), (21, 6)), ((10, 3), (9, 2)), ((2, 18), (3, 20)), ((20, 19), (22, 19)), ((15, 2), (16, 4))):
        c.line(*a, *b, r[3])
    c.line(15, 18, 18, 16, ramp("blue")[3])
    c.line(6, 17, 8, 18, ramp("blood")[3])
    face(c, 12, 11, 3, "happy")


@relic("coupon_book")
def _(c):
    for i, n in enumerate(("leaf", "blue", "#e8b45a")):
        box(c, 2 + i * 1, 4 + i * 4, 19, 10, n, 3 if i == 2 else 2)
    g = tone("#e8b45a")
    for y in range(13, 21, 2):
        c.dot(4, y, OUT)
        c.dot(22, y, g[1])
    c.line(16, 13, 16, 21, g[1])
    art(c, 7, 14, "##..# #...# ...#. ..#.. .#... #..##", "gold")
    c.line(3, 20, 21, 12, ramp("blood")[2], 2)


@relic("colander_helmet")
def _(c):
    bevel(c, lambda x, y: y < 16 and ((x - 12) / 9.4) ** 2 + ((y - 15) / 12) ** 2 <= 1, "iron")
    box(c, 1, 15, 22, 3, "iron", 3)
    for y, xs in ((7, (9, 12, 15)), (10, (6, 9, 12, 15, 18)), (13, (5, 8, 11, 14, 17))):
        for x in xs:
            c.dot(x, y, OUT)
            c.dot(x, y + 1, ramp("iron")[4])
    stick(c, 4, 17, 8, 22, 1.8, "wood")
    stick(c, 20, 17, 16, 22, 1.8, "wood")


@relic("paper_crown")
def _(c):
    crown(c, "#f2dc8a", 2, 5, 20, 15, ("pink", "teal", "pink"))
    r = tone("#f2dc8a")
    c.line(8, 13, 9, 20, r[1])
    c.line(16, 12, 15, 20, r[1])
    c.rect(17, 14, 5, 3, ramp("ice")[4])
    c.rect(17, 14, 5, 1, WHITE)


@relic("chewed_pencil")
def _(c):
    stick(c, 6, 18, 16, 8, 5.5, "gold")
    c.line(5, 16, 14, 7, ramp("gold")[4])
    c.line(9, 19, 18, 10, ramp("gold")[1])
    poly(c, [(2, 22), (4, 15), (9, 20)], "bone", 3)
    c.rect(2, 20, 2, 2, OUT)
    stick(c, 17, 7, 18, 6, 5.5, "iron", 3)
    stick(c, 20, 4, 20.5, 3.5, 4.5, "pink", 3)
    for x, y in ((11, 9), (12, 16), (15, 13), (8, 13), (14, 8)):
        c.rect(x, y, 2, 1, ramp("wood")[1])
        c.dot(x, y + 1, ramp("wood")[3])


@relic("pickled_egg")
def _(c):
    jar(c, "leaf", "gold", "#9aa83e", 8)
    ball(c, 12, 14.5, 4.6, 5.8, "bone")
    face(c, 12, 13, 2, "sad")
    dots(c, ramp("toxic")[4], (7, 12), (17, 10), (16, 19), (8, 19))
    shine(c, 6, 9, 4)


@relic("rude_doorbell")
def _(c):
    box(c, 5, 1, 14, 22, "wood")
    for x, y in ((7, 3), (16, 3), (7, 20), (16, 20)):
        c.dot(x, y, ramp("gold")[3])
    ball(c, 12, 13, 5.5, 5.5, "gold")
    ball(c, 12, 14, 2.6, 2.6, "blood")
    dots(c, OUT, (8, 9), (9, 10), (15, 9), (14, 10), (9, 11), (14, 11))
    y = ramp("gold")[4]
    for a, b in (((2, 8), (1, 6)), ((2, 13), (0, 13)), ((21, 8), (22, 6)), ((21, 13), (23, 13)), ((2, 17), (1, 19)), ((21, 17), (22, 19))):
        c.line(*a, *b, y)


@relic("training_dummy")
def _(c):
    stick(c, 12, 14, 12, 22, 2.6, "wood")
    box(c, 6, 21, 12, 2, "wood")
    stick(c, 3, 12, 21, 12, 2.6, "wood")
    oval(c, 12, 15, 5, 4.6, "#c99a6a")
    oval(c, 12, 6.2, 5.5, 5.4, "#d8b07a")
    c.ellipse(12, 15, 3, 2.8, WHITE)
    c.ellipse(12, 15, 1.8, 1.7, ramp("blood")[3])
    dots(c, OUT, (9, 5), (10, 6), (9, 6), (10, 5), (9, 7), (10, 4), (13, 4), (14, 5), (14, 6), (13, 7), (14, 4), (13, 5))
    c.rect(10, 9, 4, 1, OUT)
    for y in (3, 8):
        c.dot(16, y, ramp("gold")[4])
    c.line(5, 14, 3, 16, ramp("gold")[3])
    c.line(19, 14, 21, 16, ramp("gold")[3])


@relic("butterfly_net")
def _(c):
    stick(c, 3, 21, 12, 12, 2.4, "wood")
    n = ramp("snow")
    poly(c, [(9, 6), (16, 13), (22, 18), (21, 21), (15, 19)], "#c8e0b8", 3)
    for k in range(4):
        c.line(11 + k * 2, 9 + k * 3, 14 + k * 2, 9 + k * 3, n[1])
    ring(c, 13, 8.5, 7.4, 6.6, 1.8, "gold")
    c.poly([(10, 7), (12, 9), (9, 11), (7, 9)], ramp("pink")[3])
    c.poly([(13, 9), (16, 6), (17, 9), (15, 11)], ramp("pink")[2])
    c.line(12, 7, 13, 11, OUT)


@relic("worry_stone")
def _(c):
    ball(c, 12, 13, 10, 8, "#7c8aa5")
    r = tone("#7c8aa5")
    c.ellipse(12, 11.5, 5, 3, r[1])
    c.ellipse(12, 12.5, 4.4, 2.2, r[2])
    face(c, 12, 14, 4, "sad")
    c.line(6, 12, 8, 11, OUT)
    c.line(15, 11, 17, 12, OUT)


@relic("used_bandage")
def _(c):
    stick(c, 6, 18, 18, 6, 8, "#e0b890")
    r = tone("#e0b890")
    c.poly([(9, 10), (14, 15), (16, 13), (11, 8)], (0, 0, 0, 0)) if False else None
    poly(c, [(7.5, 12), (12, 7.5), (16.5, 12), (12, 16.5)], "bone", 3)
    c.ellipse(12.5, 12, 2.6, 2.2, ramp("blood")[2])
    dots(c, ramp("blood")[3], (11, 11), (12, 11), (14, 14))
    for x, y in ((5, 16), (7, 19), (17, 4), (19, 7), (5, 19), (19, 5), (15, 5), (8, 17)):
        c.dot(x, y, r[1])


@relic("rusty_nail")
def _(c):
    stick(c, 8, 8, 18, 18, 3.4, "#a8653a")
    poly(c, [(17, 20), (20, 17), (23, 23)], "#a8653a", 2)
    stick(c, 4.5, 10.5, 10.5, 4.5, 3.6, "iron")
    r = ramp("fire")
    dots(c, r[2], (6, 9), (8, 6), (11, 10), (14, 14), (16, 16), (12, 12), (18, 19))
    dots(c, tone("#a8653a")[0], (10, 11), (13, 13), (15, 17))
    dots(c, ramp("blood")[3], (19, 13), (19, 14), (20, 14))


@relic("static_sock")
def _(c):
    poly(c, [(7, 2), (15, 2), (15, 12), (20, 16), (21, 20), (17, 22), (12, 21), (7, 15)], "#8f9bff")
    box(c, 6, 1, 10, 4, "bone", 3)
    for y in (7, 10):
        c.rect(8, y, 7, 1, ramp("pink")[3])
    c.poly([(16, 14), (20, 16), (21, 20), (18, 21)], ramp("pink")[2])
    y = ramp("gold")
    for p in (((3, 8), (5, 10), (3, 11), (5, 14)), ((19, 4), (17, 7), (20, 8), (18, 11)), ((4, 18), (6, 19), (5, 21), (8, 22))):
        for a, b in zip(p, p[1:]):
            c.line(*a, *b, y[4])


@relic("garden_gnome")
def _(c):
    poly(c, [(12, 0.5), (17, 9), (7, 9)], "blood", 3)
    poly(c, [(6, 22), (7, 13), (17, 13), (18, 22)], "blue")
    oval(c, 12, 10.5, 5, 3.6, "skin", 3)
    poly(c, [(7, 12), (17, 12), (15, 18), (12, 20), (9, 18)], "snow", 3)
    c.rect(11, 11, 2, 2, ramp("flesh")[3])
    dots(c, OUT, (8, 9), (9, 10), (15, 9), (14, 10), (9, 11), (14, 11), (11, 15), (12, 15), (10, 16), (13, 16))
    box(c, 6, 21, 5, 2, "wood", 1)
    box(c, 13, 21, 5, 2, "wood", 1)


@relic("spare_fuse")
def _(c):
    c.rect(7, 6, 10, 12, mix(ramp("ice")[2], (20, 20, 40), 0.35))
    c.rect(7, 6, 2, 12, ramp("ice")[3])
    c.rect(16, 6, 1, 12, ramp("ice")[1])
    for a, b in (((12, 6), (10, 9)), ((10, 9), (14, 12)), ((14, 12), (11, 15)), ((11, 15), (12, 18))):
        c.line(*a, *b, ramp("gold")[4])
    box(c, 6, 1, 12, 6, "gold")
    box(c, 6, 17, 12, 6, "gold")
    c.rect(8, 8, 1, 5, WHITE)


@relic("tip_jar")
def _(c):
    jar(c, "teal", "#9ad0c0", None)
    c.rect(6, 3, 12, 4, (0, 0, 0, 0))
    c.rect(6, 7, 12, 1, ramp("teal")[4])
    for x, y in ((8, 18), (13, 19), (16, 17), (10, 15), (14, 14)):
        oval(c, x, y, 2.8, 2.2, "gold", 3)
    coin(c, 12, 4, 3.4)
    c.rect(7, 10, 10, 4, ramp("bone")[3])
    art(c, 8, 11, "###.#.## .#..#.## .#..#.#.", "bone")


@relic("swallowed_coin")
def _(c):
    oval(c, 12, 13, 10, 9.5, "flesh")
    c.ellipse(12, 13.5, 7, 6.5, ramp("flesh")[1])
    stick(c, 12, 1, 14, 5, 4, "flesh")
    coin(c, 12, 14, 5)
    c.rect(11, 11, 2, 6, ramp("gold")[4])
    dots(c, ramp("flesh")[4], (5, 9), (6, 8), (7, 7))
    for x, y in ((6, 18), (18, 11), (17, 18)):
        c.dot(x, y, ramp("toxic")[3])
    dots(c, ramp("toxic")[2], (8, 20), (15, 20), (9, 8))


# ---------------------------------------------------------------- uncommon

@relic("ember_heart")
def _(c):
    heart(c, "dark", 12, 13.5, 1.0)
    f = ramp("fire")
    flame(c, 12, 7, 8, 6)
    for a, b in (((6, 10), (9, 13)), ((9, 13), (8, 17)), ((9, 13), (13, 12)), ((13, 12), (16, 9)), ((13, 12), (14, 17)), ((14, 17), (12, 20)), ((16, 14), (18, 12))):
        c.line(*a, *b, f[3])
    dots(c, f[4], (9, 13), (13, 12), (14, 17), (8, 14))
    dots(c, f[2], (5, 10), (7, 17), (17, 9), (15, 18), (10, 16))


@relic("cold_snap")
def _(c):
    # A snowflake broken clean in two.
    i = ramp("ice")
    for a in range(6):
        t = a * math.pi / 3 + math.pi / 6
        ox, oy = (-1.5, 1) if 1 <= a <= 3 else (1.5, -1)
        x, y = 12 + ox, 12 + oy
        dx, dy = math.cos(t), math.sin(t)
        stick(c, x, y, x + dx * 8.6, y + dy * 8.6, 2.6, "ice", 3)
        for k in (-0.9, 0.9):
            c.line(x + dx * 4.6, y + dy * 4.6, x + dx * 4.6 + 3.4 * math.cos(t + k), y + dy * 4.6 + 3.4 * math.sin(t + k), i[2], 2)
    c.ellipse(12, 12, 3, 3, i[4])
    for a, b in (((5, 1), (10, 8)), ((10, 8), (12, 12)), ((12, 12), (13, 16)), ((13, 16), (19, 22))):
        c.line(*a, *b, OUT)
    dots(c, WHITE, (9, 5), (15, 19), (20, 10))


@relic("clockwork")
def _(c):
    gear(c, 9.5, 13.5, 8.6, 6.6, 9, "iron", 2.2)
    gear(c, 18, 6, 5, 3.5, 7, "gold", 1.2)
    ring(c, 9.5, 13.5, 4.2, 4.2, 1.1, "iron", 1)


@relic("architect")
def _(c):
    w = ramp("blue")
    poly(c, [(1, 14), (22, 12), (22, 22), (2, 22)], "blue", 2)
    for x in (6, 11, 16):
        c.line(x, 14, x, 21, w[3])
    c.line(2, 18, 21, 17, w[3])
    stick(c, 12, 5, 5, 18, 2.4, "gold")
    stick(c, 12, 5, 18, 17, 2.4, "iron", 3)
    oval(c, 12, 4, 3, 3, "gold", 3)
    c.rect(11, 0, 2, 2, ramp("gold")[3])
    dots(c, OUT, (12, 4), (4, 20), (19, 19))


@relic("banker")
def _(c):
    book(c, "leaf", "bone", "gold")
    g = ramp("gold")
    oval(c, 13, 9, 4.4, 4.4, "gold", 3)
    art(c, 11, 6, ".1.. 1111 1... .11. ...1 1111 ..1.", "gold")
    c.line(17, 21, 17, 23, ramp("blood")[3], 2)


@relic("aegis")
def _(c):
    b = ramp("blue")
    poly(c, [(3, 4), (12, 1.5), (14, 6), (11, 10), (14, 14), (10, 21), (5, 15)], "blue")
    poly(c, [(17, 3), (21, 5), (20, 13), (14, 20), (17, 14), (14, 10)], "blue", 1)
    c.line(5, 5, 11, 3, b[4])
    poly(c, [(7, 7), (10, 6), (10, 10), (8, 14), (6, 11)], "gold", 3)
    dots(c, WHITE, (5, 6), (5, 7), (19, 6))
    sparkle(c, 18, 20, b[4])


@relic("capacitor")
def _(c):
    stick(c, 8, 16, 8, 22, 1.4, "iron", 3)
    stick(c, 15, 16, 15, 20, 1.4, "iron", 3)
    box(c, 5, 5, 14, 13, "purple")
    oval(c, 12, 5, 7, 3.2, "iron", 3)
    c.line(10, 4, 14, 6, ramp("iron")[1])
    c.line(14, 4, 10, 6, ramp("iron")[1])
    c.rect(6, 8, 2, 9, ramp("purple")[4])
    c.rect(16, 8, 2, 9, ramp("dark")[3])
    art(c, 9, 9, "...4. ..44. .443. 44444 ..44. .44.. .4...", "gold")


@relic("hawk_feather")
def _(c):
    r, w = tone("#c8a468"), ramp("wood")

    def vane(x, y):
        t = ((x - 4) + (20 - y)) / 31
        return 0.12 < t < 1 and abs((x - 4) - (20 - y)) < 8.4 * math.sin(min(1, t * 1.05) * math.pi) ** 0.7
    bevel(c, vane, r)
    for y in range(24):
        for x in range(24):
            t = (x - 4) + (20 - y)
            if c.get(x, y)[3] and t % 8 < 3 and abs((x - 4) - (20 - y)) > 1:
                c.dot(x, y, w[1] if (x - 4) > (20 - y) else w[2])
    c.line(1, 22, 20, 3, ramp("bone")[4])
    for p in ((13, 18), (14, 18), (13, 17), (6, 10), (7, 9), (7, 10)):
        c.dot(*p, (0, 0, 0, 0))


@relic("itemised_curse")
def _(c):
    paper(c, "bone", 5, 1, 14, 21, True)
    p = ramp("purple")
    c.ellipse(12, 6, 3.6, 3.2, p[2])
    c.rect(10, 8, 4, 2, p[2])
    dots(c, ramp("bone")[4], (10, 6), (13, 6), (11, 9), (12, 9))
    c.dot(10, 5, p[1])
    for y in (12, 14, 16):
        c.rect(7, y, 6, 1, ramp("cloth")[2])
        c.rect(15, y, 2, 1, p[2])
    c.rect(7, 18, 10, 1, ramp("blood")[2])
    c.rect(13, 19, 4, 1, ramp("blood")[3])
    for x, y in ((2, 8), (21, 12), (2, 17)):
        sparkle(c, x, y, p[3])


@relic("jar_of_wasps")
def _(c):
    jar(c, "gold", "iron", None)
    for x, y in ((10, 11), (14, 16), (8, 18), (15, 10)):
        c.rect(x - 1, y, 4, 2, ramp("gold")[3])
        dots(c, OUT, (x, y), (x, y + 1), (x + 2, y), (x + 2, y + 1))
        dots(c, WHITE, (x, y - 1), (x + 1, y - 1))
    for x, y in ((8, 4), (12, 5), (15, 4)):
        c.dot(x, y, OUT)
    c.rect(20, 5, 3, 2, ramp("gold")[3])
    dots(c, OUT, (21, 5), (21, 6))
    dots(c, WHITE, (20, 4), (21, 4))
    c.dot(2, 8, ramp("gold")[3]), c.dot(1, 8, OUT), c.dot(2, 7, WHITE)


@relic("haunted_abacus")
def _(c):
    box(c, 2, 2, 20, 20, "wood")
    c.rect(4, 4, 16, 16, ramp("dark")[1])
    for y, xs, n in ((6, (5, 7, 13), "blood"), (10, (9, 14, 17), "teal"), (14, (5, 11, 13), "gold"), (18, (7, 9, 17), "purple")):
        c.rect(4, y, 16, 1, ramp("iron")[2])
        for x in xs:
            c.rect(x, y - 1, 2, 3, ramp(n)[2])
            c.dot(x, y - 1, ramp(n)[4])
    t = ramp("teal")[4]
    c.ellipse(16, 7, 4, 4, t)
    c.poly([(12, 7), (20, 7), (20, 13), (18, 11), (16, 13), (14, 11), (12, 13)], t)
    c.rect(19, 6, 1, 5, ramp("teal")[3])
    face(c, 16, 5, 2, "open")


@relic("fire_drill")
def _(c):
    book(c, "blood", "bone", "bone")
    flame(c, 13, 12, 8, 10)
    for x in range(8, 19):
        c.rect(x, 14, 1, 2, ramp("gold")[3] if x // 2 % 2 else OUT)


@relic("double_espresso")
def _(c):
    b = ramp("bone")
    oval(c, 11, 20.5, 10, 2.4, "bone", 2)
    ring(c, 18, 13, 4, 3.6, 1.8, "bone", 3)
    poly(c, [(3, 8), (18, 8), (16, 19), (6, 19)], "bone", 3)
    c.ellipse(10.5, 8.5, 7, 2.2, ramp("wood")[0])
    c.ellipse(10, 8.8, 5, 1.3, ramp("wood")[2])
    for x in (7, 11, 14):
        dots(c, ramp("snow")[3], (x, 4), (x + 1, 3), (x, 2), (x, 5))
    for s in (7, 12):
        c.rect(s, 12, 3, 4, OUT)
        c.dot(s, 12, WHITE)
        c.dot(s + 1, 13, ramp("blood")[3])
    c.rect(10, 17, 2, 1, OUT)


@relic("banana_peel")
def _(c):
    g = tone("#f2d84a")
    poly(c, [(11, 8), (14, 8), (15, 15), (12, 21), (9, 22), (10, 15)], "#f2d84a", 3)
    poly(c, [(11, 8), (13, 10), (8, 14), (5, 20), (1, 20), (3, 14)], "#f2d84a")
    poly(c, [(13, 8), (18, 11), (22, 17), (21, 21), (17, 19), (14, 13)], "#f2d84a")
    c.poly([(10, 10), (6, 13), (3, 18), (5, 13)], g[4])
    c.poly([(15, 11), (19, 15), (20, 19), (18, 16)], g[4])
    poly(c, [(11, 8), (10, 2), (13, 1), (14, 8)], "wood")
    dots(c, ramp("wood")[2], (12, 13), (12, 16), (11, 18), (19, 13), (4, 16))


@relic("grave_dirt")
def _(c):
    box(c, 8, 2, 8, 14, "stone")
    bevel(c, lambda x, y: ((x - 12) / 5) ** 2 + ((y - 6) / 5) ** 2 <= 1 and y < 7, "stone", 3)
    c.rect(11, 5, 2, 6, ramp("stone")[0])
    c.rect(10, 6, 4, 2, ramp("stone")[0])
    poly(c, [(1, 22), (4, 16), (9, 13), (15, 13), (20, 16), (23, 22)], "dirt")
    d = ramp("dirt")
    dots(c, d[4], (6, 17), (11, 15), (16, 17), (9, 19), (18, 20), (4, 20))
    dots(c, d[0], (8, 16), (13, 19), (19, 18), (6, 20))
    stick(c, 12, 17, 15, 19, 1.8, "bone", 3)
    c.line(5, 13, 5, 15, ramp("leaf")[3])
    dots(c, ramp("leaf")[3], (4, 13), (6, 12))


@relic("hot_sauce")
def _(c):
    box(c, 10, 1, 4, 3, "leaf", 2)
    box(c, 10, 4, 4, 5, "blood", 3)
    poly(c, [(10, 8), (14, 8), (18, 12), (18, 23), (6, 23), (6, 12)], "blood", 3)
    c.rect(6, 13, 12, 7, ramp("bone")[4])
    c.rect(6, 19, 12, 1, ramp("bone")[2])
    flame(c, 12, 18, 6, 6)
    c.rect(8, 10, 1, 2, ramp("blood")[4])
    for x, y in ((3, 8), (20, 6), (21, 11)):
        c.dot(x, y, ramp("fire")[3])
        c.dot(x, y - 1, ramp("fire")[4])


@relic("bounty_poster")
def _(c):
    paper(c, "#d8b880", 4, 2, 16, 20, True, False)
    w = ramp("wood")
    art(c, 6, 4, ".1..1..1.. 111111111. .1..1..1..", "blood")
    c.rect(6, 4, 11, 2, w[0])
    dots(c, tone("#d8b880")[2], (8, 4), (11, 5), (14, 4))
    c.rect(7, 8, 10, 8, tone("#d8b880")[1])
    c.ellipse(12, 12, 3.4, 3.6, ramp("toxic")[2])
    dots(c, ramp("toxic")[2], (8, 10), (15, 10))
    dots(c, OUT, (10, 11), (13, 11), (10, 12), (13, 12), (11, 14), (12, 14))
    c.rect(7, 18, 3, 2, ramp("gold")[3])
    c.rect(11, 18, 6, 1, w[0])
    c.rect(11, 2, 2, 2, ramp("blood")[3])
    c.dot(18, 20, (0, 0, 0, 0))


@relic("copper_wire")
def _(c):
    for k, (x, y) in enumerate(((13, 14), (11.5, 11.5), (10, 9))):
        ring(c, x, y, 8, 6.6, 2, "#d07a3a", 2 + k // 2)
    r = tone("#d07a3a")
    c.line(17, 18, 21, 21, r[3], 2)
    dots(c, r[0], (20, 19), (19, 21))
    c.line(5, 5, 3, 2, r[3], 2)
    y = ramp("gold")[4]
    for a, b in (((19, 5), (17, 7)), ((17, 7), (20, 8)), ((20, 8), (18, 11)), ((2, 17), (5, 18)), ((5, 18), (3, 21))):
        c.line(*a, *b, y)


@relic("eviction_notice")
def _(c):
    box(c, 2, 1, 20, 22, "wood", 1)
    for x in (8, 14):
        c.rect(x, 2, 1, 20, ramp("wood")[0])
    paper(c, "#e8e0c8", 5, 3, 14, 15, True, False)
    c.rect(7, 5, 10, 3, ramp("blood")[2])
    dots(c, ramp("bone")[4], (8, 6), (10, 6), (11, 6), (13, 6), (15, 6))
    text(c, 7, 10, (10, 8, 10))
    c.rect(11, 2, 2, 2, ramp("iron")[3])
    ball(c, 19, 19, 2, 2, "gold")


@relic("doormat")
def _(c):
    poly(c, [(4, 7), (20, 7), (22, 19), (2, 19)], "#a08a5a")
    r = tone("#a08a5a")
    for x in range(3, 22, 2):
        c.rect(x, 19, 1, 2, r[3])
        if x > 4 and x < 20:
            c.rect(x, 5, 1, 2, r[3])
    c.line(5, 9, 19, 9, r[1])
    c.line(4, 17, 20, 17, r[1])
    art(c, 7, 11, "##..#.#.### #.#.#.#.#.. ##...#..##. #.#..#..#.. ##...#..###", "bone")
    c.poly([(15, 2), (19, 2), (19, 5), (22, 6), (22, 8), (15, 8)], (0, 0, 0, 0))


@relic("ice_pick")
def _(c):
    stick(c, 4, 20, 10, 14, 5, "wood")
    stick(c, 10.5, 13.5, 11.5, 12.5, 5, "iron")
    poly(c, [(11, 11), (21, 1), (22, 2), (13, 13)], "ice", 3)
    c.line(5, 18, 8, 15, ramp("wood")[4])
    gem(c, 17.5, 18, 4, 4.5, "ice", 0.4)
    c.line(17, 14, 18, 20, ramp("blue")[2])
    dots(c, ramp("ice")[4], (12, 20), (22, 12), (13, 17))


@relic("compost")
def _(c):
    ball(c, 12, 15, 10, 8, "dirt")
    r = ramp("leaf")
    for x, y, a in ((5, 10, 1), (17, 10, -1), (7, 19, 1), (17, 19, 1)):
        c.line(x, y, x + 3, y + a, r[3])
        c.dot(x + 1, y - 1, r[4])
    c.ellipse(5, 17, 2, 1.6, ramp("fire")[2])
    c.poly([(18, 14), (22, 16), (19, 18)], ramp("blood")[3])
    c.line(12, 7, 12, 3, r[2])
    poly(c, [(12, 4), (8, 1), (7, 4)], "leaf", 3)
    poly(c, [(12, 4), (17, 0), (17, 4)], "leaf", 3)
    face(c, 12, 12, 4, "happy", 1)
    dots(c, ramp("pink")[3], (6, 15), (17, 15))


@relic("cracked_mirror")
def _(c):
    stick(c, 12, 16, 12, 22, 3.6, "gold")
    c.ellipse(12, 9, 6.4, 7, ramp("ice")[2])
    c.poly([(7, 7), (11, 3), (14, 3), (7, 12)], ramp("ice")[4])
    ring(c, 12, 9, 8.4, 8.6, 2.2, "gold")
    for a, b in (((14, 2), (12, 8)), ((12, 8), (17, 12)), ((12, 8), (8, 14)), ((12, 8), (7, 6)), ((15, 11), (13, 15))):
        c.line(*a, *b, OUT)
    dots(c, ramp("gold")[4], (12, 0), (4, 9))
    c.rect(13, 10, 2, 2, ramp("blood")[3])


# ---------------------------------------------------------------- rare

@relic("executioner")
def _(c):
    stick(c, 5, 21, 17, 5, 2.8, "wood")
    poly(c, [(11, 5), (17, 1), (22, 6), (22, 13), (17, 12), (13, 10)], "iron")
    c.line(22, 6, 22, 12, ramp("iron")[4])
    poly(c, [(11, 5), (8, 3), (7, 7), (12, 9)], "iron", 1)
    b = ramp("blood")
    for x, y, h in ((18, 12, 4), (20, 12, 6), (21, 13, 2)):
        c.rect(x, y, 1, h, b[2])
    c.rect(17, 10, 5, 2, b[2])
    c.rect(18, 9, 3, 1, b[3])
    c.line(5, 19, 8, 22, ramp("blood")[1])


@relic("giant_slayer")
def _(c):
    # Tiny sword stuck in a giant's toe.
    poly(c, [(1, 22), (2, 13), (8, 10), (17, 11), (22, 16), (22, 22)], "skin")
    poly(c, [(12, 13), (19, 13), (21, 18), (13, 18)], "bone", 3)
    c.line(5, 14, 8, 13, ramp("skin")[1])
    c.line(5, 16, 8, 15, ramp("skin")[1])
    stick(c, 9, 12, 13, 3, 2.4, "iron", 3)
    stick(c, 10, 4, 16, 6, 1.8, "gold", 3)
    stick(c, 14, 3, 15, 1, 1.8, "wood")
    c.ellipse(9, 13, 2.4, 1.4, ramp("blood")[2])
    c.rect(8, 14, 1, 4, ramp("blood")[2])
    c.dot(10, 15, ramp("blood")[3])


@relic("guillotine")
def _(c):
    box(c, 3, 1, 18, 3, "wood")
    box(c, 3, 3, 3, 19, "wood")
    box(c, 18, 3, 3, 19, "wood")
    box(c, 1, 20, 22, 3, "wood", 1)
    poly(c, [(6, 6), (18, 6), (18, 10), (6, 15)], "iron", 3)
    c.line(6, 14, 17, 10, WHITE)
    c.rect(11, 4, 2, 2, ramp("gold")[3])
    box(c, 6, 16, 12, 4, "wood", 3)
    c.ellipse(12, 17.5, 2.4, 2, OUT)
    c.line(8, 13, 11, 12, ramp("blood")[3])


@relic("hourglass")
def _(c):
    i = mix(ramp("ice")[2], (30, 20, 40), 0.4)
    c.poly([(6, 4), (18, 4), (17, 9), (13, 12), (17, 15), (18, 20), (6, 20), (7, 15), (11, 12), (7, 9)], i)
    g = tone("#f2d98a")
    c.poly([(8, 7), (16, 7), (15, 10), (12, 12), (9, 10)], g[2])
    c.poly([(12, 14), (17, 20), (7, 20)], g[2])
    c.line(12, 11, 12, 16, g[3])
    c.line(8, 7, 15, 7, g[4])
    c.line(7, 5, 8, 9, WHITE)
    c.line(7, 16, 7, 18, WHITE)
    box(c, 4, 1, 16, 3, "wood")
    box(c, 4, 20, 16, 3, "wood")
    for x in (4, 19):
        c.rect(x, 4, 1, 16, ramp("wood")[3 if x == 4 else 1])


@relic("inferno_core")
def _(c):
    f = ramp("fire")
    for a in range(8):
        t = a * math.pi / 4 + 0.2
        c.poly([(12 + 11 * math.cos(t), 12.5 + 11 * math.sin(t)), (12 + 7 * math.cos(t + 0.4), 12.5 + 7 * math.sin(t + 0.4)),
                (12 + 7 * math.cos(t - 0.4), 12.5 + 7 * math.sin(t - 0.4))], f[2])
    ball(c, 12, 12.5, 8, 8, "dark")
    for a, b in (((5, 10), (9, 12)), ((9, 12), (11, 8)), ((11, 8), (15, 6)), ((9, 12), (10, 17)), ((10, 17), (14, 19)), ((11, 8), (15, 12)), ((15, 12), (19, 11)), ((15, 12), (15, 16))):
        c.line(*a, *b, f[3])
    c.ellipse(12, 12, 2.6, 2.6, f[4])


@relic("borrowed_shell")
def _(c):
    ball(c, 12, 12, 9, 8.5, "#c0a080")
    r = tone("#c0a080")
    for t in range(0, 150):
        a = t * 0.085
        rr = 8 - t * 0.052
        c.dot(12.5 + rr * math.cos(a) - 0.5, 11.5 + rr * 0.9 * math.sin(a), r[0] if t % 3 else r[1])
    poly(c, [(2, 16), (9, 17), (10, 22), (2, 22)], "fire", 3)
    poly(c, [(14, 18), (21, 16), (22, 22), (14, 22)], "fire", 3)
    for x in (4, 7):
        c.rect(x, 13, 1, 4, ramp("fire")[2])
        c.rect(x - 1, 11, 2, 2, OUT)
        c.dot(x - 1, 11, WHITE)
    c.line(17, 19, 22, 19, OUT)


@relic("gold_tooth")
def _(c):
    tooth(c, "gold", 12, 12.5, 1.0)
    c.rect(5, 7, 1, 4, ramp("gold")[4])
    c.rect(11, 8, 4, 5, ramp("gold")[2])
    sparkle(c, 18, 4, WHITE, True)
    sparkle(c, 4, 17, ramp("gold")[4])
    c.poly([(5, 20), (10, 16), (9, 22)], ramp("flesh")[2])
    c.poly([(14, 17), (19, 20), (15, 22)], ramp("flesh")[2])


@relic("glass_spine")
def _(c):
    for k in range(5):
        x = 12 + round(2 * math.sin(k * 1.25 - 0.6))
        y = 3 + k * 4
        c.rect(x - 8, y, 16, 1, ramp("teal")[3])
        for s in (-9, 7):
            c.rect(x + s, y - 1, 2, 3, ramp("teal")[4 if s < 0 else 2])
        box(c, x - 4, y - 1, 8, 3, "ice", 3)
        c.rect(x - 2, y + 2, 4, 1, ramp("blue")[2])
        c.dot(x - 3, y, WHITE)
    c.line(13, 10, 15, 12, OUT)
    c.dot(12, 11, OUT)


@relic("birthday_candle")
def _(c):
    poly(c, [(3, 23), (4, 17), (20, 17), (21, 23)], "#8a5436")
    c.poly([(4, 16), (20, 16), (20, 19), (18, 19), (17, 21), (15, 19), (12, 19), (11, 21), (9, 21), (8, 19), (4, 19)], ramp("pink")[4])
    c.rect(4, 19, 2, 1, ramp("pink")[3])
    box(c, 10, 8, 5, 9, "snow", 3)
    for y in range(9):
        x = 10 + (y * 2) % 5
        c.rect(x, 8 + y, min(2, 15 - x), 1, ramp("pink")[2])
    c.rect(12, 6, 1, 2, OUT)
    flame(c, 12.5, 6, 5, 6)
    dots(c, ramp("blue")[3], (6, 21), (18, 20))
    dots(c, ramp("gold")[4], (8, 22), (15, 22))


@relic("keys_to_nowhere")
def _(c):
    stick(c, 8, 10, 4, 20, 2, "#c0703a", 3)
    c.line(5, 20, 8, 21, tone("#c0703a")[3], 2)
    c.line(6, 17, 8, 18, tone("#c0703a")[2])
    stick(c, 16, 10, 20, 19, 2, "purple", 3)
    c.line(18, 20, 16, 21, ramp("purple")[3], 2)
    c.line(17, 16, 15, 17, ramp("purple")[2], 2)
    box(c, 11, 9, 2, 14, "gold", 3)
    box(c, 13, 20, 4, 2, "gold", 3)
    box(c, 13, 16, 3, 2, "gold", 3)
    for x, y, n in ((8.5, 9, "#c0703a"), (15.5, 9, "purple"), (12, 9.5, "gold")):
        ring(c, x, y, 3.6, 3.6, 1.7, n, 3)
    ring(c, 12, 5, 5, 4.4, 1.5, "iron", 3)
    c.dot(12, 9, OUT)


@relic("crypt_lease")
def _(c):
    poly(c, [(2, 10), (12, 2), (22, 10)], "stone", 3)
    box(c, 3, 10, 18, 12, "stone")
    c.poly([(9, 22), (9, 15), (12, 12), (15, 15), (15, 22)], OUT)
    c.rect(1, 21, 22, 2, ramp("stone")[1])
    box(c, 4, 12, 3, 9, "stone", 3)
    box(c, 17, 12, 3, 9, "stone", 3)
    c.rect(11, 17, 1, 1, ramp("toxic")[4]), c.dot(13, 17, ramp("toxic")[4])
    c.rect(11, 5, 2, 4, ramp("stone")[0])
    c.rect(10, 6, 4, 1, ramp("stone")[0])
    paper(c, "bone", 14, 13, 9, 9, False, False)
    c.rect(16, 15, 5, 1, ramp("blood")[2])
    c.rect(16, 17, 4, 1, ramp("cloth")[1])
    c.rect(16, 19, 5, 1, ramp("cloth")[1])


@relic("frostbitten_finger")
def _(c):
    stick(c, 7, 18, 15, 6, 7, "ice")
    stick(c, 4.5, 21, 7, 17.6, 7, "skin")
    i = ramp("ice")
    poly(c, [(14, 2), (19, 4), (17, 8), (13, 6)], "blue", 3)
    c.line(9, 12, 13, 14, i[1])
    c.line(8, 14, 11, 16, i[1])
    c.ellipse(4.5, 21, 2, 1.6, ramp("blood")[2])
    c.dot(4, 21, ramp("bone")[4])
    for x, y, h in ((18, 9, 4), (16, 12, 5), (14, 15, 3)):
        c.rect(x, y, 1, h, i[4])
        c.dot(x, y + h, i[3])
    dots(c, WHITE, (11, 9), (12, 8), (10, 11), (21, 2), (4, 10))


# ---------------------------------------------------------------- epic

@relic("chain_letter")
def _(c):
    box(c, 2, 5, 20, 14, "#e8d0a0", 3)
    r = tone("#e8d0a0")
    c.line(3, 6, 11, 13, r[1])
    c.line(20, 6, 12, 13, r[1])
    c.line(3, 17, 8, 12, r[2])
    c.line(20, 17, 15, 12, r[2])
    for k in range(6):
        x = 1.6 + k * 4.2
        if k % 2:
            stick(c, x - 1.6, 15 - k * 0.3, x + 1.6, 15 - k * 0.3, 2, "iron", 3)
        else:
            ring(c, x, 15 - k * 0.3, 2.9, 2.2, 1.2, "iron")
    oval(c, 12, 12, 3.4, 3.4, "blood", 3)
    dots(c, ramp("blood")[0], (11, 11), (13, 11), (11, 13), (12, 13), (12, 12))


@relic("everything_bagel")
def _(c):
    ring(c, 12, 12.5, 10, 9, 5.8, "#d0a060")
    r = tone("#d0a060")
    c.line(5, 7, 9, 5, r[4])
    for n, pts in (("fire", ((6, 10), (16, 5), (18, 15))), ("toxic", ((9, 6), (5, 15), (17, 9))), ("ice", ((12, 4), (19, 12), (8, 18))),
                   ("purple", ((14, 19), (4, 12), (14, 7))), ("bone", ((10, 20), (20, 10), (7, 8), (16, 18)))):
        for k, (x, y) in enumerate(pts):
            c.dot(x, y, ramp(n)[3])
            c.dot(x + (k % 2), y + 1 - (k % 2), ramp(n)[2])


@relic("crown_of_receipts")
def _(c):
    crown(c, "bone", 2, 5, 20, 16, ())
    for x, y, n in ((4, 11, 4), (11, 8, 5), (18, 11, 4)):
        for k in range(n):
            c.rect(x, y + k * 2, 3 - k % 2, 1, ramp("cloth")[1])
    c.rect(3, 18, 18, 1, ramp("blood")[3])
    stick(c, 3, 6, 4, 8, 2.4, "bone", 3)
    stick(c, 12, 2, 13, 4, 2.4, "bone", 3)
    stick(c, 21, 6, 20, 8, 2.4, "bone", 3)
    for x in range(3, 22, 2):
        c.dot(x, 20, ramp("bone")[1])
    poly(c, [(15, 19), (20, 19), (21, 23), (14, 23)], "bone", 3)
    c.rect(16, 21, 3, 1, ramp("cloth")[1])
    coin(c, 8, 19, 2.6)


@relic("arguing_stopwatches")
def _(c):
    for x, y, n, m in ((8, 10, "gold", 1), (16, 16, "iron", -1)):
        c.rect(x - 1, y - 9, 2, 3, r_(n)[3])
        oval(c, x, y, 7, 7, n)
        c.ellipse(x, y, 5, 5, ramp("bone")[4])
        c.rect(x - 3, y - 2, 2, 3, OUT)
        c.rect(x + 1, y - 2, 2, 3, OUT)
        c.dot(x - 3, y - 1, WHITE)
        c.dot(x + 1, y - 1, WHITE)
        dots(c, OUT, (x - 4, y - 3), (x + 3, y - 3))
        c.rect(x - 1, y + 2, 2, 2 if m > 0 else 1, ramp("blood")[2])
    r = ramp("blood")[4]
    for a, b in (((17, 5), (19, 2)), ((19, 7), (22, 5)), ((5, 19), (3, 22)), ((3, 17), (1, 18))):
        c.line(*a, *b, r)


@relic("confetti_cannon")
def _(c):
    stick(c, 6, 18, 13, 11, 8, "#f070a0")
    r = tone("#f070a0")
    c.line(6, 13, 10, 18, ramp("gold")[3], 2)
    c.line(10, 9, 15, 14, ramp("bone")[4], 2)
    ball(c, 6, 19, 3.4, 3.4, "wood")
    for k, (x, y) in enumerate(((15, 8), (18, 5), (14, 4), (20, 9), (17, 1), (21, 3), (11, 3), (21, 14), (17, 11), (12, 6), (22, 7), (18, 16))):
        n = ("gold", "teal", "pink", "blue", "toxic")[k % 5]
        c.dot(x, y, ramp(n)[3])
        c.dot(x + (k % 2), y + 1 - (k % 2), ramp(n)[4])


@relic("black_market_kidney")
def _(c):
    poly(c, [(1, 11), (23, 11), (20, 23), (4, 23)], "blue", 2)
    for x, y in ((3, 11), (8, 10), (14, 11), (19, 10), (6, 15), (11, 16), (16, 15), (8, 19), (14, 20)):
        box(c, x, y, 4, 3, "ice", 3)

    def kidney(x, y):
        bean = ((x - 12) / 8.6) ** 2 + ((y - 8) / 6.4) ** 2 <= 1
        return bean and ((x - 12) / 3.2) ** 2 + ((y - 14.2) / 4) ** 2 > 1
    bevel(c, kidney, "#c04a52")
    r = tone("#c04a52")
    c.ellipse(7.5, 5.5, 2, 1.6, r[4])
    c.line(11, 10, 10, 13, ramp("blood")[3], 2)
    c.line(13, 10, 14, 13, ramp("blue")[3], 2)
    c.rect(9, 5, 1, 2, OUT), c.rect(14, 5, 1, 2, OUT)
    c.rect(11, 8, 2, 1, OUT)


@relic("friendly_mold")
def _(c):
    poly(c, [(2, 8), (6, 3), (18, 3), (22, 8), (20, 11), (20, 21), (4, 21), (4, 11)], "wood", 3)
    box(c, 6, 6, 12, 13, "bone", 2)
    for x, y, rx, ry in ((9, 10, 4.4, 4), (15, 13, 4, 4.4), (10, 16, 4, 3.2), (15, 8, 2.6, 2.2)):
        c.ellipse(x, y, rx, ry, ramp("toxic")[1])
        c.ellipse(x - 0.5, y - 0.5, rx - 1, ry - 1, ramp("leaf")[3])
    for x, y in ((6, 8), (18, 10), (12, 5), (19, 17), (5, 16), (14, 19)):
        c.dot(x, y, ramp("toxic")[4])
        c.dot(x, y + 1, ramp("toxic")[2])
    face(c, 12, 10, 3, "happy")


@relic("evil_moustache")
def _(c):
    n = "#6a4a44"
    stick(c, 11, 11, 5, 15, 4.6, n)
    stick(c, 13, 11, 19, 15, 4.6, n)
    stick(c, 9, 12, 11, 12, 6, n)
    stick(c, 15, 12, 13, 12, 6, n)
    for s in (-1, 1):
        stick(c, 12 + s * 7, 15, 12 + s * 9.6, 11.5, 2.8, n)
        stick(c, 12 + s * 9.6, 11.5, 12 + s * 8.4, 8, 2, n, 3)
        stick(c, 12 + s * 8.4, 8, 12 + s * 6.4, 9, 1.6, n, 3)
    r = tone(n)
    for a, b in (((10, 10), (5, 14)), ((9, 13), (6, 15)), ((13, 10), (18, 14)), ((14, 13), (17, 15))):
        c.line(*a, *b, r[4])
    c.rect(11, 10, 2, 6, r[0])
    sparkle(c, 12, 4, ramp("purple")[4])
    dots(c, ramp("purple")[3], (7, 5), (17, 5), (4, 20), (19, 20))


# ---------------------------------------------------------------- legendary

@relic("full_dentures")
def _(c):
    bevel(c, lambda x, y: ((x - 12) / 10.5) ** 2 + ((y - 10) / 8.5) ** 2 <= 1 and y < 9.5, "pink", 2)
    bevel(c, lambda x, y: ((x - 12) / 10.5) ** 2 + ((y - 14) / 8.5) ** 2 <= 1 and y > 15.5, "pink", 2)
    c.rect(4, 8, 16, 9, OUT)
    for k in range(5):
        x = 3 + k * 3.7
        h = 4 if k in (0, 4) else 5
        box(c, x, 7, 3.4, h, "bone", 3)
        box(c, x, 18 - h, 3.4, h, "bone", 3)
    c.rect(3 + 11, 7, 3, 5, ramp("gold")[3])
    c.dot(14, 7, WHITE)
    dots(c, ramp("pink")[4], (6, 4), (7, 3), (8, 3))
    sparkle(c, 4, 13, WHITE)
    c.rect(20, 11, 2, 2, ramp("toxic")[3])
    c.dot(21, 13, ramp("toxic")[3])


@relic("forbidden_snack")
def _(c):
    t = tone("#70e0a0")
    poly(c, [(4, 4), (20, 3), (21, 21), (3, 22)], "#3a7a5a")
    for x in range(3, 22, 2):
        c.dot(x, 3 if x > 11 else 4, (0, 0, 0, 0))
        c.dot(x, 21, (0, 0, 0, 0))
    c.rect(5, 6, 14, 2, t[3])
    c.ellipse(12, 13, 5.6, 4.6, t[3])
    c.ellipse(12, 13, 3.4, 3.4, t[2])
    c.ellipse(12, 13, 2.2, 2.8, OUT)
    c.rect(12, 10, 1, 6, ramp("toxic")[4])
    for x, y in ((5, 2), (2, 8), (21, 7), (18, 1), (12, 1)):
        c.dot(x, y, t[4])
    c.poly([(16, 2), (21, 2), (21, 8), (18, 6)], (0, 0, 0, 0))
    c.line(15, 3, 17, 6, t[4])
    c.line(17, 6, 20, 8, t[4])
    c.rect(8, 19, 8, 1, t[1])


@relic("angry_sun")
def _(c):
    g = ramp("fire")
    for a in range(10):
        t = a * math.pi / 5
        l = 11.4 if a % 2 else 10
        c.poly([(12 + l * math.cos(t), 12 + l * math.sin(t)), (12 + 7 * math.cos(t + 0.34), 12 + 7 * math.sin(t + 0.34)),
                (12 + 7 * math.cos(t - 0.34), 12 + 7 * math.sin(t - 0.34))], g[2] if a % 2 else g[3])
    ball(c, 12, 12, 7.4, 7.4, "#f8b030")
    face(c, 12, 10, 3, "flat", 1)
    dots(c, OUT, (7, 7), (8, 8), (9, 9), (16, 7), (15, 8), (14, 9), (9, 16), (10, 15), (13, 15), (14, 16))
    c.rect(11, 15, 2, 1, WHITE)
    c.rect(11, 14, 2, 1, OUT)
    dots(c, ramp("blood")[3], (6, 13), (7, 13), (16, 13), (17, 13))


# ---------------------------------------------------------------- boss

@relic("cursed_crown")
def _(c):
    crown(c, "purple", 2, 4, 20, 14, ("toxic", "blood", "toxic"))
    c.ellipse(12, 14.5, 3.4, 2.4, ramp("bone")[4])
    c.ellipse(12, 14.5, 1.4, 2, ramp("blood")[2])
    c.dot(12, 14, OUT), c.dot(12, 15, OUT)
    for x, h in ((4, 3), (8, 5), (15, 2), (19, 4)):
        c.rect(x, 18, 2, h, ramp("purple")[0])
        c.dot(x, 18 + h, ramp("purple")[1])
    for x in (3, 12, 20):
        c.dot(x, 3 if x != 12 else 1, ramp("toxic")[4])


@relic("cloning_vat")
def _(c):
    t = ramp("teal")
    box(c, 4, 1, 16, 4, "iron")
    box(c, 3, 18, 18, 5, "iron")
    c.rect(5, 5, 14, 13, t[1])
    c.rect(6, 5, 12, 13, t[2])
    c.rect(5, 5, 1, 13, t[4])
    c.rect(18, 5, 1, 13, t[3])
    for x in (9, 14.5):
        c.ellipse(x, 9.5, 2.5, 2.6, ramp("skin")[4])
        c.ellipse(x, 13.5, 1.8, 2.4, ramp("skin")[3])
        dots(c, OUT, (x - 1, 9), (x + 1, 9), (x - 1, 10), (x + 1, 10))
    for x, y in ((7, 15), (12, 6), (12, 16), (17, 7), (16, 16)):
        c.dot(x, y, t[4])
    dots(c, ramp("leaf")[3], (6, 20), (8, 20))
    c.dot(17, 20, ramp("blood")[3])
    c.rect(11, 20, 3, 1, ramp("gold")[3])


@relic("glass_throne")
def _(c):
    poly(c, [(5, 15), (5, 4), (8, 1), (10, 4), (12, 0.5), (14, 4), (16, 1), (19, 4), (19, 15)], "ice", 2)
    c.poly([(8, 6), (16, 6), (16, 14), (8, 14)], ramp("teal")[3])
    c.line(8, 13, 13, 6, WHITE)
    c.line(11, 13, 15, 8, ramp("ice")[4])
    box(c, 3, 13, 18, 4, "ice", 3)
    box(c, 3, 9, 3, 13, "ice", 2)
    box(c, 18, 9, 3, 13, "ice", 2)
    c.rect(7, 17, 10, 2, ramp("blue")[1])
    c.rect(7, 12, 10, 2, ramp("blood")[2])
    c.rect(7, 12, 10, 1, ramp("blood")[3])
    for a, b in (((17, 2), (15, 6)), ((15, 6), (17, 9))):
        c.line(*a, *b, OUT)


@relic("heart_slightly_used")
def _(c):
    heart(c, "flesh", 12, 13.5, 0.98)
    stick(c, 9, 6, 8, 2, 3, "blood", 3)
    stick(c, 13, 6, 16, 2, 3, "blue", 2)
    k = OUT
    for a, b in (((5, 10), (10, 14)), ((14, 16), (17, 13))):
        c.line(*a, *b, k)
    for x, y in ((6, 10), (8, 11), (9, 13), (14, 15), (16, 13)):
        c.line(x, y - 1, x, y + 1, k)
    c.poly([(12, 10), (19, 8), (20, 12), (13, 13)], ramp("bone")[3])
    c.line(13, 12, 19, 11, ramp("bone")[2])
    c.line(14, 11, 18, 10, ramp("blood")[2])
    c.rect(10, 22, 1, 1, ramp("blood")[2])


# ---------------------------------------------------------------- fallback, list, output

def generic(c, colour):
    """Placeholder trinket for relics added after this file was written: a stone amulet in the relic's colour."""
    for x, y in ((5, 2), (6, 5), (18, 2), (17, 5), (8, 7), (15, 7)):
        c.rect(x, y, 2, 2, ramp("gold")[2])
    ring(c, 12, 14, 8.4, 8.4, 2.2, "gold")
    ball(c, 12, 14, 6.2, 6.2, colour)


def load():
    with open(DATA, encoding="utf-8") as f:
        raw = f.read()
    out, quoted, i = [], False, 0
    while i < len(raw):
        if raw[i] == '"' and raw[i - 1] != "\\":
            quoted = not quoted
        if not quoted and raw.startswith("//", i):
            while i < len(raw) and raw[i] != "\n":
                i += 1
            continue
        out.append(raw[i])
        i += 1
    return json.loads(re.sub(r",(\s*[\]}])", r"\1", "".join(out)))


def main():
    """Writes only the relics drawn in this file; relics2.py owns the others. A missing PNG gets the generic trinket."""
    relics = load()
    mine, missing = [], []
    for k, d in enumerate(relics):
        name = "relics/" + d["id"]
        c = Canvas(24, 24, seed=k + 1)
        if d["id"] in ART:
            ART[d["id"]](c)
            mine.append(name)
        elif os.path.exists(os.path.join(ROOT, name + ".png")):
            continue
        else:
            missing.append(d["id"])
            generic(c, d.get("color", "#b0a090"))
        c.outline()
        save_strip(name, [c])
    print(len(mine), "relics drawn; generic icon written for:", " ".join(missing) or "none")
    unused = set(ART) - {d["id"] for d in relics}
    if unused:
        print("drawn but not in relics.json:", unused)
    if len(sys.argv) > 1:
        first = int(sys.argv[2]) if len(sys.argv) > 2 else 0
        count = int(sys.argv[3]) if len(sys.argv) > 3 else len(mine)
        contact_sheet(mine[first:first + count], sys.argv[1], 5, 10, (49, 36, 31, 255))


if __name__ == "__main__":
    main()
