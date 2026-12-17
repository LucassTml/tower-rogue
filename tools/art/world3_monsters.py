"""v3.3 monsters of the mire, carnival, spire, pit and margin: enemies 24x24 and bosses 48x48, four frames facing right.

Transformed bosses are drawn around the parts of the form they grow out of (hag_head, top_hat, helm, wheel, mask...).
Usage: world3_monsters.py [id ...]
"""
import math
import sys

from bosses import GOLD, IRON, BONE, WOOD, RED, MARBLE, GUM, spike, stray_eye, teeth_ring, the_author, walk, wave, flame
from enemies import INK, LAVA, SQ, UP, W, eye, feet, part, render, swing
from pixelkit import hexramp, ramp, rgba, save_strip

MUD = hexramp("1e1a14", "3a3024", "5a4a34", "7a6648", "a08a64")
BOG = hexramp("0e1412", "1a2420", "28362e", "4a5a48", "6a7a5a")
FROG = hexramp("1e2618", "3a4a24", "5e7034", "8a9c4c", "c4cc80")
HAG = hexramp("1c2a1e", "345038", "547a48", "86a45c", "c0d088")
MOSS = hexramp("1a1e16", "2e3826", "4a5634", "6e7a46", "9aa064")
LEECH = hexramp("140e16", "2a1a2a", "46283e", "6a3c54", "9a6478")
BLOOD = ramp("blood")
SKIN = ramp("skin")
CREAM = hexramp("5a4a40", "8a7a68", "c4b294", "e4d6b8", "fbf2dc")
FACE = hexramp("8a7a8a", "c4b8c0", "e8e0e0", "f8f4f0", "ffffff")
CIRC = hexramp("3a1430", "6e2440", "a83c48", "d86a54", "f8a878")
TEAL = ramp("teal")
WING = hexramp("6c7ca0", "98b0c4", "c4dce0", "e4f8f4", "ffffff")
HALO = rgba("f8e08a")
DEVIL = hexramp("2a0810", "5a1418", "8c2420", "c04a30", "e88a5a")
SOOT = hexramp("0c0a0e", "1a1418", "2c2228", "443840", "64545c")
PAPER = hexramp("7c7466", "aea690", "d4ccb4", "ece4cc", "fbf6e6")
INKR = hexramp("08060e", "141022", "241c3a", "3a3058", "605488")
REDINK = rgba("b03a3a")
SHADOWY = hexramp("0a0610", "1c0c18", "34121e", "561c26", "84303a")


def notes(c, x, y, col, f):
    """Two rising music notes."""
    for k in range(2):
        yy = y - (f + k * 2) % 4
        c.rect(x + k * 3, yy, 1, 3, col)
        c.dot(x + k * 3 - 1, yy + 2, col)


def text_rows(c, x0, x1, ys, col, seed=0):
    for k, y in enumerate(ys):
        x = x0 + (2 if k == 0 else 0)
        while x < x1:
            w = 2 + (x * 7 + k * 3 + seed) % 4
            c.rect(x, y, min(w, x1 - x), 1, col)
            x += w + 1


# =========================================================================== enemies: mire

def leech(c, f):
    h = (0, 2, 0, -1)[f]
    c.tube([(3, 18.5), (7, 17 - h * 0.5), (11, 16 - h), (15, 17 - h * 0.5), (18, 17)], 3.2, 4.2, LEECH)
    for x in (7, 10, 13, 16):
        for y in range(10, 22):
            c.over_opaque(x, y, LEECH[1])
    for x in range(2, 21):
        for y in range(21, 10, -1):
            if c.get(x, y)[3]:
                c.dot(x, y, BLOOD[1])
                break
    with part(c, 0.8) as l:
        l.blob(18.5, 17, 3.2, 3.4, LEECH, tone=0.4)
        l.ellipse(20.4, 17.5, 1.1, 2, INK)
        for y in (16, 19):
            l.dot(21, y, W)
        eye(l, 16, 14, 2, 2)
    c.dot(20, 21, BLOOD[3])


def bog_frog(c, f):
    hop = (0, 3, 0, 1)[f]
    y0 = 21 - hop
    belly = hexramp("6a5a38", "9c8a5a", "c8b884", "e8dcac", "fff4d4")
    if f == 1:
        c.tube([(7, y0 - 4), (3, y0), (2, y0 + 2)], 2, 1, FROG, tone=-0.5)
    else:
        c.blob(6.5, y0 - 3, 3.8, 3, FROG, tone=-0.4)
        c.rect(3, y0, 6, 1, FROG[1])
    c.blob(12, y0 - 6, 8, 5.4, FROG, p=2.3)
    c.blob(14, y0 - 3.6, 5, 2.6, belly, tone=0.2, clip=lambda x, y: y > y0 - 6)
    for x, y in ((8, y0 - 9), (11, y0 - 8), (6, y0 - 6)):
        c.dot(x, y, FROG[4])
        c.dot(x + 1, y + 1, FROG[1])
    for x in (10.5, 16.5):
        with part(c, 0.8) as l:
            l.blob(x, y0 - 11, 2.8, 2.8, FROG, tone=0.6)
            eye(l, round(x) - 1, y0 - 12, 2, 3)
    c.line(13, y0 - 6, 20, y0 - 7, FROG[0])
    c.tube([(17, y0 - 4), (19, y0)], 1.4, 1.2, FROG, tone=0.2)
    c.rect(18, y0, 3, 1, FROG[3])


def mosquito(c, f):
    b = (0, 1, 0, -1)[f]
    up = f % 2
    for dx, t in ((-1, -0.5), (2, 0.4)):
        c.shape([(10 + dx, 9 + b), (4 + dx * 2, 2 + up * 4), (13 + dx, 7 + b)], WING, tone=t)
    for x0, x1 in ((9, 6), (11, 11), (13, 15)):
        c.line(x0, 12 + b, x1, 19, INK)
        c.line(x1, 19, x1 + (1 if x1 > 10 else -1), 21, INK)
    c.tube([(10, 12 + b), (4, 16 + b)], 2.4, 1.4, BLOOD, tone=0.2)
    for x in (6, 8):
        c.over_opaque(x, 14 + b, BLOOD[0])
    c.blob(11.5, 11 + b, 3, 2.6, hexramp("1a1418", "3a3030", "5c4c44", "84705c", "b09c80"))
    c.blob(15, 10 + b, 2.4, 2.4, hexramp("1a1418", "3a3030", "5c4c44", "84705c", "b09c80"), tone=0.4)
    c.rect(15, 9 + b, 2, 2, rgba("c83a3a"))
    c.dot(15, 9 + b, W)
    c.line(17, 11 + b, 21, 14 + b, INK)


def bog_lurker(c, f):
    b = (0, 1, 0, 1)[f]
    c.ellipse(12, 20.5, 10, 1.6, BOG[1])
    c.blob(12, 16 + b, 9, 7.4, MUD, p=2.2, clip=lambda x, y: y < 21)
    for x, y in ((6, 13), (16, 17), (9, 18)):
        c.dot(x, y + b, MUD[4])
    for x in (8, 15):
        c.rect(x, 10 + b, 3, 3, rgba("d8c048"))
        c.rect(x + 1, 11 + b, 1, 2, INK)
    c.line(6, 16 + b, 18, 16 + b, INK)
    for x in (8, 11, 15):
        c.dot(x, 17 + b, W)
    for x0, x1, top in ((10, 9, 4), (13, 14, 3), (12, 11, 6)):
        c.line(x0, 9 + b, x1, top + b, MOSS[3])
    c.dot(4, 20, BOG[4])
    c.rect(2, 20, 20, 1, BOG[3])


# =========================================================================== enemies: carnival

def clown(c, f):
    u, s = UP[f] - 1, SQ[f]
    suit = hexramp("1e2a4a", "2e4a7a", "4a72a8", "7ca2cc", "bcd4ec")
    feet(c, f, 7, 12, 21, CIRC, 5, 3, 2, 2)
    with part(c) as l:
        l.blob(12, 16.5 - u, 5 + s, 4, suit)
        for x, y in ((10, 15), (14, 17), (12, 19), (9, 18)):
            l.over_opaque(x, y - u, rgba("eec04a"))
    with part(c, 0.6) as l:
        l.blob(12, 12.5 - u, 6, 1.6, FACE, tone=0.3)
    with part(c, 0.8) as l:
        for x in (7, 17):
            l.blob(x, 9 - u, 2.4, 2.2, ramp("fire"), tone=0.2)
        l.blob(12, 9 - u, 4.4, 3.8, FACE)
        eye(l, 9, 7 - u, 2, 3)
        eye(l, 13, 7 - u, 2, 3)
        l.line(9, 11 - u, 15, 11 - u, CIRC[1])
        l.dot(9, 10 - u, CIRC[1])
        l.dot(15, 10 - u, CIRC[1])
        l.blob(14.5, 9.6 - u, 1.4, 1.3, CIRC, tone=0.8)
    for k, col in enumerate((rgba("d84a3a"), rgba("eec04a"), rgba("5cc2a0"))):
        a = (f + k * 4 / 3) * math.pi / 2
        c.rect(round(12 + math.cos(a) * 6), round(3.5 + math.sin(a) * 1.4), 2, 2, col)


def balloon(c, f, r=CIRC, rx=6.5, cy=9, small=False):
    b = (0, 1, 0, -1)[f]
    c.line(12, cy + rx * 1.15 + b, 11 + f % 2, 21, CREAM[3])
    c.blob(12, cy + b, rx, rx * 1.15, r)
    c.shape([(11, cy + rx * 1.12 + b), (13, cy + rx * 1.12 + b), (12, cy + rx * 1.12 + 2 + b)], r, tone=-0.5)
    c.blob(10, cy - rx * 0.5 + b, 1.2, 1.6, FACE, tone=1)
    e = 1 if small else 2
    c.rect(10 - e, round(cy - 1) + b, e, e, INK)
    c.rect(14, round(cy - 1) + b, e, e, INK)
    for x in range(10 - e, 15 + e):
        c.dot(x, round(cy + 2 + (abs(x - 12) < 2)) + b, INK)


def balloon_small(c, f):
    balloon(c, f, hexramp("10283a", "1c505a", "2e8a80", "5cc2a0", "b4efc8"), 4.2, 11, True)


def strongman(c, f):
    u, s = UP[f] - 1, SQ[f]
    feet(c, f, 6, 13, 21, ramp("wood"), 5, 3, 1, 1)
    for x0, x1 in ((7, 5), (17, 19)):
        c.tube([(x0, 12 - u), (x1, 5 - u)], 1.8, 1.5, SKIN, tone=0.2)
    c.line(3, 4 - u, 21, 4 - u, IRON[3])
    for x in (4, 20):
        c.blob(x, 4 - u, 1.8, 2.4, IRON)
    with part(c) as l:
        l.blob(12, 14 - u, 7 + s, 6, SKIN)
        l.shape([(6, 14 - u), (18, 14 - u), (17, 20 - u), (7, 20 - u)], CIRC)
        for x in range(7, 18, 2):
            l.over_opaque(x, 16 - u, CREAM[3])
            l.over_opaque(x + 1, 17 - u, CREAM[3])
        for x in (9, 12, 15):
            l.dot(x, 11 - u, rgba("a82a34"))
            l.rect(x, 12 - u, 2, 2, GOLD[3])
    with part(c, 0.7) as l:
        l.blob(12.5, 7 - u, 3.6, 3.4, SKIN, tone=0.3)
        eye(l, 11, 6 - u, 1, 2)
        eye(l, 14, 6 - u, 1, 2)
        l.line(10, 9 - u, 16, 9 - u, WOOD[0])
        l.dot(9, 8 - u, WOOD[0])
        l.dot(17, 8 - u, WOOD[0])


def mime(c, f):
    u, s = UP[f] - 1, SQ[f]
    feet(c, f, 7, 12, 21, hexramp("0c0a10", "1a161e", "2c2630", "403a44", "5a5460"))
    with part(c) as l:
        l.blob(11.5, 15.5 - u, 4.6 + s, 4.6, FACE)
        for y in range(11, 21, 2):
            for x in range(4, 20):
                l.over_opaque(x, y - u, INK)
    for y in (8, 13):
        c.tube([(13, 14 - u), (18, y - u)], 1, 1, FACE)
        c.blob(18.5, y - u, 1.8, 2, FACE, tone=0.6)
    with part(c, 0.8) as l:
        l.blob(11, 8 - u, 4.2, 4, FACE, tone=0.2)
        l.blob(10, 4.4 - u, 4.2, 1.8, hexramp("0c0a10", "1a161e", "2c2630", "403a44", "5a5460"))
        l.rect(8, 7 - u, 2, 2, INK)
        l.rect(12, 7 - u, 2, 2, INK)
        l.dot(8, 10 - u, rgba("6a9ce8"))
        l.line(10, 11 - u, 12, 11 - u, CIRC[2])


# =========================================================================== enemies: spire

def angel(c, f):
    b, flap = (0, 1, 0, -1)[f], (0, 2, 4, 2)[f]
    c.shape([(9, 10 + b), (2, 3 + flap), (3, 9 + flap // 2), (6, 14 + b)], WING, tone=-0.4)
    c.shape([(10, 9 + b), (5, 2 + flap // 2), (13, 6 + b)], WING, tone=0.4)
    c.shape([(9, 9 + b), (14, 9 + b), (15, 20 + b), (8, 20 + b)], MARBLE, tone=0.2)
    c.blob(11.5, 6.5 + b, 3.4, 3.2, SKIN, tone=0.3)
    c.rect(11, 6 + b, 1, 2, INK)
    c.rect(13, 6 + b, 1, 2, INK)
    for x in range(9, 15):
        c.dot(x, 2 + b, HALO)
    with part(c, 0.9) as l:
        l.shape([(15, 7 + b), (21, 7 + b), (21, 15 + b), (18, 19 + b), (15, 15 + b)], GOLD, tone=0.2)
        l.line(18, 9 + b, 18, 16 + b, MARBLE[4])
        l.line(16, 11 + b, 20, 11 + b, MARBLE[4])


def chorister(c, f):
    u = UP[f] - 1
    sway = swing(f, 1)
    c.shape([(8, 10 - u), (16, 10 - u), (18 + sway, 21), (6 + sway, 21)], RED, dither=0.1)
    with part(c, 0.7) as l:
        l.shape([(7, 10 - u), (17, 10 - u), (16, 15 - u), (8, 15 - u)], MARBLE, tone=0.6)
    with part(c, 0.8) as l:
        l.blob(12, 7 - u, 4, 3.8, SKIN, tone=0.3)
        l.blob(12, 4.6 - u, 4.2, 2.2, WOOD, clip=lambda x, y: y < 6 - u)
        eye(l, 10, 6 - u, 1, 2)
        eye(l, 13, 6 - u, 1, 2)
        l.ellipse(12.5, 9.6 - u, 1.2, 1.5 if f % 2 else 1.1, INK)
    c.shade_box(13, 12 - u, 6, 4, RED, 3)
    c.line(16, 12 - u, 16, 15 - u, CREAM[4])
    notes(c, 18, 8, CREAM[4], f)


def cherub(c, f):
    b, flap = (0, 1, 0, -1)[f], (0, 2, 3, 1)[f]
    c.shape([(8, 11 + b), (3, 5 + flap), (6, 14 + b)], WING, tone=0.2)
    c.blob(11, 14 + b, 5.4, 4.6, SKIN, tone=0.2)
    c.blob(13, 8 + b, 4.6, 4.2, SKIN, tone=0.4)
    for x, y in ((10, 4), (13, 3), (16, 4), (9, 6)):
        c.rect(x, y + b, 2, 2, GOLD[3])
    eye(c, 12, 7 + b, 2, 2)
    eye(c, 15, 7 + b, 2, 2)
    for x in (11, 17):
        c.dot(x, 10 + b, ramp("pink")[3])
    c.dot(14, 11 + b, SKIN[1])
    c.blob(17, 15 + b, 1.6, 1.5, SKIN, tone=0.6)
    c.line(7, 18 + b, 5, 20, SKIN[2])
    c.shape([(8, 15 + b), (14, 15 + b), (12, 18 + b), (9, 18 + b)], MARBLE, tone=0.6)


def virtue(c, f):
    u, s = UP[f] - 1, SQ[f]
    feet(c, f, 6, 13, 21, GOLD, 5, 3, 1, 1)
    c.line(19, 3 - u, 19, 19 - u, MARBLE[4])
    c.line(20, 3 - u, 20, 19 - u, MARBLE[2])
    c.rect(17, 13 - u, 5, 1, GOLD[3])
    with part(c) as l:
        l.blob(12, 14 - u, 7 + s, 6.4, GOLD, p=2.6)
        l.shape([(7, 12 - u), (17, 12 - u), (12, 20 - u)], MARBLE, tone=0.3)
    with part(c, 0.8) as l:
        l.blob(12, 7 - u, 5, 4.6, GOLD, tone=0.2)
        l.rect(8, 7 - u, 8, 2, INK)
        l.dot(10, 7 - u, W)
        l.dot(14, 7 - u, W)
        l.line(12, 3 - u, 12, 10 - u, GOLD[1])
    for x in range(8, 17):
        c.dot(x, 2 - u if x in (8, 16) else 1 - u + 1, HALO)
    c.blob(18.5, 16 - u, 1.8, 1.8, GOLD, tone=0.5)


# =========================================================================== enemies: pit

def snatcher(c, f):
    u = UP[f] - 1
    feet(c, f, 7, 11, 21, DEVIL, 3, 3, 2, 2)
    c.tube([(6, 16 - u), (3, 17 - u), (2, 13 - u)], 0.8, 0.6, DEVIL)
    c.blob(5, 12 - u, 3.6, 4.4, CREAM, tone=-0.3)
    c.line(5, 8 - u, 7, 10 - u, WOOD[1])
    with part(c) as l:
        l.blob(10, 15.5 - u, 4, 4, DEVIL)
    reach = (0, 1, 0, 1)[f]
    c.tube([(12, 14 - u), (17, 12 - u + reach), (20, 14 - u + reach)], 1.2, 0.8, DEVIL, tone=0.3)
    for k in range(3):
        c.dot(21, 13 + k - u + reach, BONE[4])
    with part(c, 0.8) as l:
        for x0, x1 in ((8, 6), (14, 16)):
            l.shape([(x0, 7 - u), (x1, 2 - u), (x0 + 2, 6 - u)], BONE, tone=0.2)
        l.blob(11.5, 9 - u, 4.2, 3.6, DEVIL, tone=0.4)
        l.rect(10, 8 - u, 2, 2, rgba("fcc048"))
        l.rect(13, 8 - u, 2, 2, rgba("fcc048"))
        l.dot(11, 8 - u, INK)
        l.dot(14, 8 - u, INK)
        l.line(10, 11 - u, 15, 11 - u, INK)
        l.dot(11, 12 - u, W)
        l.dot(14, 12 - u, W)


def chain(c, pts, r=IRON):
    k = 0
    for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
        n = int(max(abs(x1 - x0), abs(y1 - y0))) or 1
        for i in range(n):
            c.dot(x0 + (x1 - x0) * i / n, y0 + (y1 - y0) * i / n, r[3] if k % 2 else r[1])
            k += 1


def chain_devil(c, f):
    u, s = UP[f] - 1, SQ[f]
    feet(c, f, 7, 12, 21, SOOT)
    with part(c) as l:
        l.blob(12, 14.5 - u, 6 + s, 5.4, DEVIL)
        chain(l, [(6, 11 - u), (18, 17 - u)])
        chain(l, [(6, 17 - u), (18, 12 - u)])
    with part(c, 0.8) as l:
        for x0, x1 in ((9, 6), (15, 18)):
            l.shape([(x0, 6 - u), (x1, 2 - u), (x0 + (1 if x0 < 12 else -1) * 2.5, 5 - u)], BONE, tone=0.2)
        l.blob(12, 8 - u, 4.6, 4, DEVIL, tone=0.3)
        l.rect(10, 7 - u, 2, 2, rgba("fcc048"))
        l.rect(14, 7 - u, 2, 2, rgba("fcc048"))
        l.line(10, 10 - u, 15, 10 - u, INK)
    chain(c, [(6, 16 - u), (3, 19), (2, 21)])


def hellhound(c, f):
    r = SOOT
    dx, y = (2, 0, -2, 0)[f], (12, 11, 12, 13)[f]
    for x, d, t in ((6, -dx, -1.4), (14, dx, -1.4), (8, dx, 0), (16, -dx, 0)):
        c.tube([(x, y + 2), (x + d * 0.6, y + 6), (x + d * 1.4 + 0.5, 20.6 if abs(d) else 19.6)], 1.7, 1.1, r, tone=t)
    c.tube([(5, y), (3, y - 3), (2.5, y - 5)], 1.4, 0.8, r)
    c.blob(10, y + 0.5, 7, 4, r)
    for k, x in enumerate((6, 9, 12)):
        flame(c, x, y - 2, 3, 4 + k % 2, f, LAVA, k=k)
    with part(c, 0.7) as l:
        l.blob(16, y - 1.5, 4, 3.8, r, tone=0.3)
        l.shape([(14, y - 4), (15, y - 9), (17, y - 5)], r)
        l.shape([(17, y - 3), (21.4, y - 1), (21.4, y + 1.4), (17, y + 2.6)], r, tone=0.3)
        l.rect(16, y - 3, 2, 2, LAVA[3])
        l.rect(18, y + 2, 3, 1, LAVA[1])
        l.dot(19, y + 2, W)


def cinder_bat(c, f):
    b = (0, 1, 0, -1)[f]
    up = (0, 3, 6, 3)[f]
    for s in (-1, 1):
        c.shape([(12 + s * 2, 10 + b), (12 + s * 10, 4 + up), (12 + s * 8, 13 + up // 2), (12 + s * 5, 12 + b), (12 + s * 3, 15 + b)], SOOT, tone=-0.2 if s < 0 else 0.3)
        c.line(12 + s * 3, 11 + b, 12 + s * 9, 6 + up, LAVA[1])
    c.blob(12, 12 + b, 4, 4.4, SOOT, tone=0.3)
    for x, y in ((11, 14), (13, 11), (10, 12)):
        c.dot(x, y + b, LAVA[2])
    c.dot(12, 13 + b, LAVA[4])
    c.shape([(9, 9 + b), (9, 5 + b), (11, 8 + b)], SOOT)
    c.shape([(15, 9 + b), (15, 5 + b), (13, 8 + b)], SOOT)
    c.rect(10, 10 + b, 1, 2, LAVA[3])
    c.rect(13, 10 + b, 1, 2, LAVA[3])


# =========================================================================== enemies: margin

def ink_blot(c, f):
    s = SQ[f]
    c.blob(12, 15.5 + s, 8 + s * 2, 5.6 - s, INKR, p=2)
    for x, y, q in ((3.5, 19.5, 1.6), (20.5, 18.5, 1.4), (6, 10, 1), (19, 9 + f % 2, 0.9)):
        c.blob(x, y, q, q, INKR, tone=0.4)
    c.line(9, 21, 9, 21, INKR[2])
    for x in (8, 14):
        c.rect(x, 12 + round(s), 3, 3, W)
        c.rect(x + 1, 13 + round(s), 2, 2, INK)
    c.line(9, 17 + round(s), 15, 18 + round(s), PAPER[2])


def crossed_out(c, f):
    u = UP[f] - 1
    for x0, x1 in ((10, 8 + swing(f, 2)), (14, 15 - swing(f, 2))):
        c.line(x0, 15 - u, x1, 21, INK)
    c.line(8, 11 - u, 5, 14 - u + f % 2, INK)
    c.line(16, 11 - u, 19, 14 - u - f % 2, INK)
    c.blob(12, 12.5 - u, 4, 3.5, PAPER, tone=0.5)
    c.blob(12, 6.5 - u, 4.4, 4, PAPER, tone=0.5)
    for x in range(7, 18):
        for y in range(1, 17):
            if c.get(x, y - u)[3] and c.get(x, y - u) != INK and not all(c.get(x + dx, y - u + dy)[3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                c.dot(x, y - u, INK)
    c.rect(10, 6 - u, 1, 2, INK)
    c.rect(13, 6 - u, 1, 2, INK)
    c.line(10, 9 - u, 13, 9 - u, INK)
    c.line(4, 3 - u, 20, 18 - u, REDINK)
    c.line(5, 3 - u, 21, 18 - u, REDINK)
    c.line(20, 3 - u, 4, 18 - u, REDINK)


def footnote(c, f):
    u = UP[f] - 1
    feet(c, f, 9, 12, 21, PAPER, 2, 2, 1, 1)
    c.shape([(8, 9 - u), (16, 9 - u), (16, 19 - u), (8, 19 - u)], PAPER, tone=0.4, dither=0)
    text_rows(c, 9, 15, (15 - u, 17 - u), PAPER[0])
    eye(c, 10, 11 - u, 1, 2)
    eye(c, 13, 11 - u, 1, 2)
    c.stamp(16, 5 - u, [".k.", "kk.", ".k.", ".k.", "kkk"], {"k": INKR[1]})


def paragraph(c, f):
    u, s = UP[f] - 1, SQ[f]
    feet(c, f, 7, 13, 21, PAPER, 4, 3, 1, 1)
    c.blob(12, 11.5 - u, 8.4 + s, 8, PAPER, p=6, tone=0.3, dither=0.05)
    text_rows(c, 6, 19, [y - u for y in (12, 14, 16, 18)], INKR[2], f // 2)
    eye(c, 8, 6 - u, 3, 4)
    eye(c, 14, 6 - u, 3, 4)
    c.stamp(18, 15 - u, ["k", ".", "k"], {"k": INKR[1]})


def erratum(c, f):
    b, up = (0, 1, 0, -1)[f], (0, 3, 5, 3)[f]
    for s, t in ((-1, -0.4), (1, 0.4)):
        c.shape([(12, 11 + b), (12 + s * 8, 3 + up), (12 + s * 9, 10 + up // 2), (12 + s * 3, 14 + b)], PAPER, tone=t, dither=0)
    c.shape([(6, 19 + b), (12, 5 + b), (18, 19 + b), (15, 19 + b), (12, 11 + b), (9, 19 + b)], hexramp("3a0d18", "701a22", "a83030", "d85a4a", "f89878"), tone=0.2)
    c.rect(11, 6 + b, 3, 3, W)
    c.rect(12, 7 + b, 2, 2, INK)
    for k in range(3):
        c.rect(1 + k * 3 + f % 2, 21 - k % 2, 2, 1, REDINK)


def gatekeeper(c, f):
    u, s = UP[f] - 1, SQ[f]
    feet(c, f, 6, 13, 21, IRON, 5, 3, 1, 1)
    c.tube([(5, 16 - u), (4, 6 - u)], 1, 1, GOLD, tone=0.3)
    c.ellipse(4, 4.5 - u, 2.4, 2.4, GOLD[3])
    c.ellipse(4, 4.5 - u, 1, 1, (0, 0, 0, 0))
    c.rect(5, 13 - u, 3, 1, GOLD[2])
    with part(c) as l:
        l.blob(12, 14 - u, 7.4 + s, 6.6, IRON, p=3)
        l.rect(6, 17 - u, 13, 1, GOLD[2])
    with part(c, 0.8) as l:
        l.blob(12, 6.5 - u, 5.4, 4.6, IRON, p=2.6, tone=0.3)
        l.ellipse(12, 2.8 - u, 3, 2.6, IRON[3])
        l.ellipse(12, 2.8 - u, 1.6, 1.4, (0, 0, 0, 0))
        l.rect(9, 5 - u, 2, 2, INK)
        l.rect(13, 5 - u, 2, 2, INK)
        l.dot(9, 5 - u, LAVA[3])
        l.dot(13, 5 - u, LAVA[3])
        l.rect(11, 8 - u, 2, 3, INK)
    with part(c, 0.9) as l:
        l.shape([(15, 10 - u), (21, 10 - u), (21, 17 - u), (18, 20 - u), (15, 17 - u)], hexramp("1a1416", "3a2c2e", "5a4644", "7c6460", "a08a80"), tone=0.3)
        l.ellipse(18, 13.5 - u, 1, 1.2, GOLD[3])


# =========================================================================== bosses: mire

def hag_head(c, f, ox=0, oy=0, u=0):
    """The hag's hat, hair, face and nose; the Bog Maw wears it too."""
    y = oy - u
    with part(c, 0.9) as l:
        for k, x in enumerate(range(18 + ox, 34 + ox, 3)):
            l.tube([(x, 14 + y), (x - 1 + k % 2, 24 + y + k % 3 * 2)], 1.2, 0.7, MOSS, tone=-0.3)
        l.blob(26 + ox, 18 + y, 7.6, 7, HAG, tone=0.2)
        l.tube([(32 + ox, 18 + y), (38 + ox, 21 + y), (40 + ox, 25 + y)], 2, 0.9, HAG, tone=0.3)
        l.dot(37 + ox, 20 + y, HAG[4])
        l.rect(22 + ox, 16 + y, 3, 3, rgba("e8d048"))
        l.rect(23 + ox, 17 + y, 2, 2, INK)
        l.rect(29 + ox, 16 + y, 2, 2, rgba("e8d048"))
        l.dot(29 + ox, 17 + y, INK)
        l.line(23 + ox, 22 + y, 31 + ox, 22 + y, INK)
        l.dot(28 + ox, 23 + y, BONE[4])
        l.line(20 + ox, 14 + y, 24 + ox, 15 + y, HAG[0])
    with part(c, 0.9) as l:
        l.shape([(14 + ox, 12 + y), (38 + ox, 12 + y), (31 + ox, 9 + y), (28 + ox, 3 + y), (22 + ox, 2 + y), (19 + ox, 6 + y + wave(f) * 0.6), (21 + ox, 9 + y)],
                MOSS, tone=-0.2)
        l.rect(20 + ox, 9 + y, 12, 2, rgba("6e4a2e"))
        l.blob(31 + ox, 9 + y, 2, 1.6, FROG, tone=0.5)
        l.dot(31 + ox, 8 + y, INK)


def bog_hag(c, f):
    u = UP[f] - 1
    c.ellipse(24, 44, 20, 2.4, BOG[1])
    c.rect(6, 44, 36, 1, BOG[3])
    c.tube([(42, 44), (42, 14)], 1.2, 1.2, WOOD, tone=-0.2)
    c.shade_box(39, 8, 6, 7, IRON, 1)
    c.rect(40, 9, 4, 5, rgba("8ae0a0"))
    c.rect(41, 10, 2, 3, rgba("e8ffd8"))
    with part(c) as l:
        l.blob(12, 31 - u, 5.4, 6.4, CREAM, tone=-0.4)
        l.tube([(12, 25 - u), (10, 21 - u), (12, 19 - u)], 1.4, 1.1, LEECH, tone=0.4)
    with part(c) as l:
        l.shape([(16, 22 - u), (33, 22 - u), (38, 44), (34, 42), (30, 44), (25, 42), (20, 44), (15, 42), (11, 44)], MOSS, dither=0.15)
        for x, y in ((18, 30), (29, 34), (23, 38)):
            l.dot(x, y - u, MOSS[4])
    hag_head(c, f, 0, 0, u)
    c.blob(40, 27 - u, 2.4, 2.4, HAG, tone=0.4)


def bog_maw(c, f):
    b = (0, 1, 0, 1)[f]
    o = (4, 5, 6, 5)[f]
    c.ellipse(24, 44.6, 22, 2, BOG[1])
    c.blob(24, 35 + b, 21, 12, MUD, p=2.2, clip=lambda x, y: y < 45)
    for x, y in ((8, 30), (14, 40), (36, 30), (40, 40), (30, 42)):
        c.dot(x, y + b, MUD[4])
        c.dot(x + 1, y + 1 + b, MUD[1])
    with part(c, 0.9) as l:
        l.ellipse(28, 37 + b, 12, o, INK)
        l.ellipse(28, 38 + b + o * 0.4, 7, max(1, o - 3), GUM[2])
        teeth_ring(l, 28, 37 + b, 12, o, 14, 3, 0.2, BONE, 0.6)
    for x in (9, 43):
        with part(c, 0.8) as l:
            stray_eye(l, x, 30 + b, 3, "d8c048", 0.3)
    hag_head(c, f, -6, 6, -b)
    for x0, x1, top in ((40, 41, 20), (43, 44, 24), (7, 6, 22)):
        c.line(x0, 30 + b, x1, top + b, MOSS[3])
    c.rect(3, 44, 42, 1, BOG[3])


# =========================================================================== bosses: carnival

def top_hat(c, x, y, w=12, h=10, tilt=0):
    c.shade_box(x - w / 2 - 3, y, w + 6, 2, hexramp("0c0a10", "1a161e", "2c2630", "403a44", "5a5460"))
    c.shape([(x - w / 2, y), (x - w / 2 + tilt, y - h), (x + w / 2 + tilt, y - h), (x + w / 2, y)], hexramp("0c0a10", "1a161e", "2c2630", "403a44", "5a5460"), tone=0.4)
    c.rect(x - w / 2 + 1 + tilt * 0.2, y - 3, w - 1, 2, RED[2])


def moustache(c, x, y, w=7):
    for s in (-1, 1):
        c.tube([(x, y), (x + s * w * 0.6, y + 1), (x + s * w, y - 1.6)], 1.6, 0.6, WOOD, tone=-0.5)


def ringmaster(c, f):
    u, s = UP[f] - 1, SQ[f]
    walk(c, f, 14, 24, 44, hexramp("0c0a10", "1a161e", "2c2630", "403a44", "5a5460"), 9, 5, 2)
    c.shade_box(15, 34 - u, 6, 8, FACE)
    c.shade_box(25, 34 - u, 6, 8, FACE, 1)
    whip = [(34, 30 - u), (40, 24), (44, 26 + wave(f) * 2), (44, 34 + wave(f, 1) * 3)]
    for a, b2 in zip(whip, whip[1:]):
        c.line(*a, *b2, WOOD[1])
    with part(c) as l:
        l.shape([(14, 22 - u), (34, 22 - u), (36, 38 - u), (30, 36 - u), (24, 40 - u), (18, 36 - u), (11, 38 - u)], RED, dither=0.1)
        l.shape([(21, 22 - u), (27, 22 - u), (24, 33 - u)], CREAM, tone=0.4)
        for y in (26, 30, 34):
            l.rect(19, y - u, 2, 2, GOLD[3])
            l.rect(28, y - u, 2, 2, GOLD[3])
        l.blob(34, 30 - u, 2.4, 2.4, FACE, tone=0.4)
        l.blob(13, 31 - u, 2.4, 2.4, FACE, tone=0.2)
    with part(c, 0.8) as l:
        l.blob(24, 16 - u, 7 + s * 0.3, 6.4, SKIN, tone=0.2)
        eye(l, 20, 13 - u, 3, 4)
        eye(l, 26, 13 - u, 3, 4)
        moustache(l, 24, 19 - u)
        l.line(22, 21 - u, 27, 21 - u, SKIN[0])
    top_hat(c, 24, 10 - u)


def big_top(c, f):
    u = UP[f] - 1
    walk(c, f, 12, 26, 44, hexramp("0c0a10", "1a161e", "2c2630", "403a44", "5a5460"), 10, 5, 2)
    with part(c, 0.9) as l:
        l.shape([(5, 40 - u), (8, 24 - u), (24, 9 - u), (40, 24 - u), (43, 40 - u)], CREAM, dither=0.05)
        for k in range(-3, 4):
            stripe = [(24 + k * 2.4, 10 - u), (24 + k * 2.4 + 1.2, 10 - u), (24 + k * 6.6 + 1.6, 40 - u), (24 + k * 6.6 - 1.2, 40 - u)]
            m = l.layer()
            m.poly(stripe, RED[2 if k < 1 else 1])
            for x in range(48):
                for y in range(48):
                    if m.px[x, y][3] and l.px[x, y][3]:
                        l.px[x, y] = m.px[x, y]
        for x in range(6, 43):
            l.over_opaque(x, 24 - u + (x % 5 == 0), GOLD[3])
        l.rect(6, 39 - u, 37, 2, GOLD[2])
    o = (3, 4, 5, 4)[f]
    with part(c, 0.9) as l:
        l.shape([(18, 40 - u), (24, 27 - u), (30, 40 - u)], hexramp("0c0610", "1a1020", "241a2c", "2e2236", "3a2c42"))
        for x in range(19, 30, 2):
            l.shape([(x, 40 - u), (x + 1, 40 - u - o), (x + 2, 40 - u)], BONE, tone=0.5)
    for x in (18, 30):
        c.ellipse(x, 21 - u, 2.6, 3, FACE[3])
        c.rect(x, 20 - u, 2, 3, INK)
    moustache(c, 24, 25 - u, 9)
    top_hat(c, 24, 10 - u, 10, 8, 1)
    c.line(24, 2 - u, 24, 2 - u, RED[3])


def the_grin(c, f):
    b = round(wave(f, 0, 1.6))
    for k, x in enumerate(range(10, 40, 5)):
        sway = wave(f, k, 1.2)
        col = RED if k % 2 else CREAM
        c.shape([(x, 30 + b), (x + 3, 30 + b), (x + 2.5 + sway, 40 + b + k % 3 * 2), (x + 0.5 + sway, 42 + b + k % 2 * 2)], col, tone=-0.3)
    with part(c, 0.9) as l:
        def inside(x, y):
            return ((x - 24) / 18) ** 2 + ((y - 13 - b) / 14) ** 2 <= 1 and y > 15 + b
        l.mask_fill(lambda x, y: ((x - 24) / 20.5) ** 2 + ((y - 13 - b) / 16.5) ** 2 <= 1 and y > 13 + b, FACE[2])
        l.mask_fill(inside, INK)
        l.mask_fill(lambda x, y: inside(x, y) and y < 18 + b, GUM[1])
        l.blob(29, 24 + b, 6, 2.6, GUM, tone=0.4, clip=inside)
        for x in range(9, 40, 3):
            l.shape([(x - 1.2, 16 + b), (x + 1.4, 16 + b), (x + 0.1, 20 + b)], BONE, tone=0.6)
            yy = 13 + b + 14 * math.sqrt(max(0, 1 - ((x + 1.5 - 24) / 18) ** 2))
            l.shape([(x + 0.3, yy), (x + 2.7, yy), (x + 1.5, yy - 3.4)], BONE, tone=0.3)
        for x in range(5, 44):
            l.over_opaque(x, 14 + b, FACE[4])
    for x, q in ((15, 3), (33, 3.4)):
        with part(c, 0.8) as l:
            stray_eye(l, x, 11 + b - (x > 24), q, "c83a3a", 0.3 * swing(f, 1))
    top_hat(c, 25, 8 + b, 10, 6, 2)


# =========================================================================== bosses: spire

def helm(c, x, y, f, r=GOLD):
    """The archon's helm: shut visor with light inside and a halo; the Ophan keeps it at its hub."""
    for k in range(-6, 7):
        c.dot(x + k, y - 9 + (abs(k) > 4), HALO)
    with part(c, 0.9) as l:
        l.blob(x, y, 6, 6.4, r, p=2.4, tone=0.3)
        l.rect(x - 4, y - 1, 9, 2, INK)
        l.rect(x - 1, y - 4, 2, 9, INK)
        if f != 3:
            l.dot(x - 3, y - 1, W)
            l.dot(x + 3, y - 1, W)
        l.shape([(x - 1, y - 6), (x + 1, y - 9), (x + 2, y - 6)], RED, tone=0.3)


def wings(c, cx, cy, f, span=20, r=WING, n=1):
    up = wave(f, 0, 3)
    for s in (-1, 1):
        for k in range(n):
            t = -0.3 - k * 0.4
            c.shape([(cx + s * 3, cy + k * 4), (cx + s * span * 0.6, cy - 12 - up + k * 6), (cx + s * span, cy - 10 - up + k * 8),
                     (cx + s * span * 0.9, cy + 2 + k * 6), (cx + s * span * 0.5, cy + 8 + k * 4)], r, tone=t + (0.5 if s < 0 else 0))
            c.line(cx + s * span * 0.6, cy - 10 - up + k * 6, cx + s * span * 0.55, cy + 6 + k * 4, r[1])


def archon(c, f):
    u = UP[f] - 1
    wings(c, 22, 22 - u, f, 21)
    walk(c, f, 13, 23, 44, GOLD, 9, 5, 2)
    c.line(10, 6 - u, 10, 40 - u, WOOD[3])
    c.shape([(8, 6 - u), (10, 1), (12, 6 - u)], IRON, tone=0.6)
    with part(c) as l:
        l.blob(21, 30 - u, 9, 10, MARBLE, p=2.4)
        l.shape([(14, 22 - u), (28, 22 - u), (21, 38 - u)], GOLD, tone=0.2)
        l.blob(11, 28 - u, 2.4, 2.4, GOLD, tone=0.4)
    helm(c, 21, 15 - u, f)
    with part(c, 0.9) as l:
        l.shape([(30, 16 - u), (43, 16 - u), (43, 34 - u), (36.5, 41 - u), (30, 34 - u)], GOLD, tone=0.2)
        l.shape([(32, 18 - u), (41, 18 - u), (41, 33 - u), (36.5, 38 - u), (32, 33 - u)], MARBLE, tone=0.4)
        for a in range(8):
            l.line(36.5, 27 - u, 36.5 + math.cos(a * math.pi / 4) * 4, 27 - u + math.sin(a * math.pi / 4) * 4, GOLD[3])
        l.blob(36.5, 27 - u, 2, 2, GOLD, tone=0.8)


def wheel(c, cx, cy, f, rx=17, ry=17, r=GOLD, eyes=6):
    """Two crossed rings studded with eyes that turn with the frames."""
    for tilt, n in ((0.35, eyes), (-0.35, eyes - 1)):
        with part(c, 0.8) as l:
            for a in range(120):
                t = a / 120 * math.tau
                x, y = math.cos(t) * rx, math.sin(t) * ry * 0.45
                px, py = cx + x * math.cos(tilt) - y * math.sin(tilt), cy + x * math.sin(tilt) + y * math.cos(tilt)
                l.rect(round(px) - 1, round(py) - 1, 2, 2, r[3] if math.sin(t) < 0 else r[1])
            for k in range(n):
                t = (k / n + f / 16) * math.tau
                x, y = math.cos(t) * rx, math.sin(t) * ry * 0.45
                stray_eye(l, cx + x * math.cos(tilt) - y * math.sin(tilt), cy + x * math.sin(tilt) + y * math.cos(tilt), 1.8, "6a9ce8", 0.3)


def ophan(c, f):
    b = round(wave(f, 0, 1.4))
    wings(c, 24, 22 + b, f, 22, WING, 2)
    wheel(c, 24, 22 + b, f)
    helm(c, 24, 23 + b, f)


def the_radiance(c, f):
    b = round(wave(f, 0, 1.2))
    for a in range(12):
        t = a / 12 * math.tau + f * math.pi / 24
        q = 21 if (a + f) % 2 else 18
        c.shape([(24 + math.cos(t - 0.12) * 9, 24 + b + math.sin(t - 0.12) * 9), (24 + math.cos(t) * q, 24 + b + math.sin(t) * q),
                 (24 + math.cos(t + 0.12) * 9, 24 + b + math.sin(t + 0.12) * 9)], hexramp("8a6a3a", "c8a050", "f0d070", "fff0b0", "ffffff"), tone=0.6)
    wings(c, 24, 26 + b, f, 22, WING, 3)
    wheel(c, 24, 24 + b, f, 18, 18, GOLD, 7)
    with part(c, 0.7) as l:
        l.blob(24, 24 + b, 10, 10, hexramp("c8a050", "f0d070", "fff0b0", "fffbe0", "ffffff"), tone=0.4)
        stray_eye(l, 24, 24 + b, 4, "e8a030", 0.3 * swing(f, 1))
        for x, y in ((18, 19), (30, 20), (19, 30), (29, 29)):
            stray_eye(l, x, y + b, 1.6, "e8a030", 0.3)
    for x in (19, 29):
        c.line(x, 14 + b, x + 1, 17 + b, W)


# =========================================================================== bosses: pit

def mask(c, x, y, f):
    """The jailer's iron mask with a burning look; the Hellmouth wears it as a keystone."""
    with part(c, 0.9) as l:
        l.blob(x, y, 6, 6.6, IRON, p=2.6, tone=0.2)
        for k in (-3, 3):
            l.rect(x + k - 1, y - 2, 3, 2, INK)
            if f != 3:
                l.rect(x + k, y - 2, 1, 2, LAVA[3])
        for k in range(-3, 4, 2):
            l.rect(x + k, y + 3, 1, 2, INK)
        l.dot(x - 4, y - 5, IRON[4])
        l.dot(x + 4, y + 5, IRON[0])


def keys(c, x, y):
    c.ellipse(x, y, 3, 3, GOLD[3])
    c.ellipse(x, y, 1.8, 1.8, (0, 0, 0, 0))
    for k, (dx, dy) in enumerate(((-2, 3), (0, 4), (2, 3))):
        c.line(x + dx, y + 2, x + dx * 1.6, y + dy + 3, GOLD[2 + k % 2])
        c.dot(x + dx * 1.6 + 1, y + dy + 3, GOLD[3])


def jailer(c, f):
    u, s = UP[f] - 1, SQ[f]
    walk(c, f, 12, 25, 44, SOOT, 10, 5, 2)
    chain(c, [(37, 32 - u), (42, 38), (44, 44), (34, 45), (28, 45)])
    with part(c) as l:
        l.blob(23, 30 - u, 12 + s, 11, hexramp("1a1014", "34202a", "54363c", "7c5650", "a8806c"), p=2.4)
        chain(l, [(12, 24 - u), (34, 36 - u)])
        chain(l, [(12, 32 - u), (32, 22 - u)])
        l.rect(12, 37 - u, 22, 2, WOOD[1])
    keys(c, 17, 38 - u)
    c.blob(37, 32 - u, 3, 3, SKIN, tone=-0.3)
    with part(c, 0.9) as l:
        l.blob(23, 16 - u, 10, 9, SOOT, p=2.2, tone=0.2)
        l.shape([(17, 6 - u), (23, 1), (29, 6 - u)], SOOT, tone=0.4)
    mask(c, 24, 18 - u, f)


def hellmouth(c, f):
    o = (0, 1, 2, 1)[f]
    walk(c, f, 9, 29, 45, ramp("stone"), 10, 4, 1)
    with part(c, 0.9) as l:
        l.shape([(5, 42), (5, 16), (10, 8), (17, 4), (31, 4), (38, 8), (43, 16), (43, 42)], hexramp("1a1416", "3a2c2e", "5a4644", "7c6460", "a08a80"), dither=0.15)
        for y in range(10, 42, 5):
            l.line(5, y, 10, y + 1, hexramp("1a1416")[0])
            l.line(38, y + 2, 43, y + 1, hexramp("1a1416")[0])
    with part(c, 0.9) as l:
        l.blob(24, 30, 13, 14 + o * 0.5, SHADOWY, p=2.2, clip=lambda x, y: y < 43)
        teeth_ring(l, 24, 30, 13, 14 + o * 0.5, 16, 4, 0.1, BONE, 0.6)
        l.rect(18, 28, 3, 2, LAVA[3])
        l.rect(27, 28, 3, 2, LAVA[3])
    mask(c, 24, 9, f)
    for x in (7, 41):
        chain(c, [(x, 12), (x + (2 if x < 24 else -2), 26 + o), (x, 34)])
    keys(c, 41, 34 + o)


def the_adversary(c, f):
    u, b = UP[f] - 1, round(wave(f, 0, 1))
    for s in (-1, 1):
        chain(c, [(24 + s * 6, 26 - u), (24 + s * 16, 20 + b), (24 + s * 21, 30 - b), (24 + s * 18, 42)])
    walk(c, f, 13, 25, 45, SHADOWY, 9, 4, 2)
    with part(c) as l:
        l.shape([(14, 18 - u), (34, 18 - u), (38, 42), (30, 40), (24, 43), (18, 40), (10, 42)], SHADOWY, dither=0.15)
        l.blob(24, 30 - u, 5, 7, INK)
        teeth_ring(l, 24, 30 - u, 5, 7, 8, 2.5, 0.4, BONE, 0.6)
        for x, y in ((16, 24), (32, 26), (19, 36), (31, 35)):
            l.rect(x, y - u, 2, 1, LAVA[3])
    for s in (-1, 1):
        c.tube([(24 + s * 9, 21 - u), (24 + s * 14, 30 - u), (24 + s * 13, 38 - u)], 2, 1.2, SHADOWY, tone=0.2)
        for k in range(3):
            c.line(24 + s * (12 + k), 38 - u, 24 + s * (11 + k * 1.4), 42 - u, BONE[3])
    with part(c, 0.9) as l:
        for s in (-1, 1):
            l.tube([(24 + s * 4, 9 - u), (24 + s * 10, 4 - u), (24 + s * 9, 1)], 1.8, 0.6, BONE, tone=-0.2)
        l.blob(24, 13 - u, 6.4, 6.4, SHADOWY, tone=0.6)
        l.shape([(20, 13 - u), (28, 13 - u), (24, 18 - u)], INK)
        for x in (21, 27):
            l.rect(x - 1, 11 - u, 3, 2, LAVA[3])
            l.dot(x, 11 - u, LAVA[4])
        l.rect(23, 7 - u, 2, 2, LAVA[2])
        l.line(18, 9 - u, 21, 15 - u, IRON[2])


# =========================================================================== bosses: margin

def sheet(c, pts, tone=0.3, rows=4, red=False):
    with part(c, 0.8) as l:
        l.shape(pts, PAPER, tone=tone, dither=0)
        xs, ys = [p[0] for p in pts], [p[1] for p in pts]
        x0, x1, y0, y1 = min(xs) + 2, max(xs) - 2, min(ys) + 3, max(ys) - 2
        text_rows(l, round(x0), round(x1), [round(y0 + k * (y1 - y0) / rows) for k in range(rows)], INKR[2])
        for y in range(48):
            for x in range(48):
                if l.px[x, y][3] and l.px[x, y] == INKR[2] and not l.get(x, y - 3)[3]:
                    l.px[x, y] = PAPER[2]
        if red:
            l.line(x0, y0, x1, y1, REDINK)
            l.line(x0, y1, x1, y0, REDINK)


def the_draft(c, f):
    u = UP[f] - 1
    walk(c, f, 13, 25, 45, PAPER, 9, 4, 2)
    sheet(c, [(7, 20 - u), (22, 16 - u), (25, 40 - u), (9, 42 - u)], 0, 5, True)
    sheet(c, [(24, 18 - u), (40, 20 - u), (39, 42 - u), (23, 40 - u)], -0.2, 5)
    sheet(c, [(13, 8 - u), (33, 6 - u), (35, 26 - u), (14, 28 - u)], 0.5, 4, f % 2 == 0)
    with part(c, 0.9) as l:
        stray_eye(l, 24, 17 - u, 4.4, "b03a3a", 0.35)
    c.line(19, 24 - u, 29, 25 - u, INK)
    for k in range(4):
        c.line(20 + k * 2, 24 - u, 21 + k * 2, 26 - u, BONE[4])
    c.tube([(40, 30 - u), (45, 22 - u)], 1.2, 1.2, hexramp("5a3a14", "9a6a1c", "d0a03a", "eccc6a", "fff0b0"))
    c.dot(45, 21 - u, INK)
    for x, y in ((8, 44), (38, 45), (30, 44)):
        c.rect(x, y, 2, 1, INKR[2])


def the_reader(c, f):
    b = round(wave(f, 0, 1))
    with part(c, 0.9) as l:
        for s in (-1, 1):
            l.shape([(24, 26 + b), (24 + s * 4, 6 + b), (24 + s * 22, 4 + b - s * 0), (24 + s * 22, 30 + b), (24 + s * 4, 32 + b)], PAPER, tone=0.3 - (s > 0) * 0.5, dither=0)
            for k in range(5):
                y = 10 + k * 4 + b
                l.line(24 + s * 7, y, 24 + s * 19, y, INKR[2])
        l.line(24, 6 + b, 24, 32 + b, INKR[1])
        for k, (x, y) in enumerate(((10, 12), (38, 10), (14, 24), (35, 24), (24, 4))):
            stray_eye(l, x, y + b, 2.6 if k < 4 else 2, "b03a3a", 0.35 * swing(f + k, 1))
    the_author(c, f)
    for x in (20, 25):
        c.rect(x, 23, 2, 3, rgba("b03a3a"))


# =========================================================================== output

ENEMIES = ["leech", "bog_frog", "mosquito", "bog_lurker", "clown", "balloon", "balloon_small", "strongman", "mime",
           "angel", "chorister", "cherub", "virtue", "snatcher", "chain_devil", "hellhound", "cinder_bat",
           "ink_blot", "crossed_out", "footnote", "paragraph", "erratum", "gatekeeper"]
BOSSES = ["bog_hag", "bog_maw", "ringmaster", "big_top", "the_grin", "archon", "ophan", "the_radiance",
          "jailer", "hellmouth", "the_adversary", "the_draft", "the_reader"]

if __name__ == "__main__":
    for name in sys.argv[1:] or ENEMIES + BOSSES:
        if name in BOSSES:
            save_strip("bosses/" + name, render(globals()[name], 48))
        else:
            save_strip("enemies/" + name, render(globals()[name]))
