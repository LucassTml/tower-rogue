"""Enemies of v3.2: carriers, warded ones, their weakness icons. Usage: enemies2.py [id ...]

Same frame rhythm as enemies.py: 0 and 2 are contact poses, 1 and 3 passing ones.
"""
import math
import sys

from enemies import GOBLIN, INK, SQ, UP, W, eye, feet, foot, part, render, swing
from pixelkit import Sculpt, hexramp, ramp, rgba, save_strip

PEEK = rgba("ffe68a")
PAINT = hexramp("6a4450", "a87c70", "dcb496", "f4dcbc", "fff6e4")
SCARF = hexramp("3a0d1c", "701a2a", "a82a34", "d4504a", "f09878")
CLAY = hexramp("4a2028", "7c3c30", "ac6440", "d0925c", "ecc48c")
WING = hexramp("6c7ca0", "98b0c4", "c4dce0", "e4f8f4", "ffffff")
WAX = hexramp("8a5a58", "c49470", "e8c890", "f8e8b8", "fffce4")
RUST = hexramp("34181e", "642c24", "98482a", "c4703a", "e4a468")
VERDI = hexramp("143c38", "20685a", "3c9c7c", "78cca0", "c4f0cc")


def peek(c, x, y, gap=2, k=PEEK):
    """A pair of one-pixel eyes looking out of something dark."""
    c.dot(x, y, k)
    c.dot(x + gap, y, k)


def shear(c, tilt, base=21):
    """Leans the whole drawing sideways around its foot."""
    out = Sculpt(c.w, c.h)
    for y in range(c.h):
        dx = round(tilt * (base - y) / 9)
        for x in range(c.w):
            if c.px[x, y][3] and 0 <= x + dx < c.w:
                out.px[x + dx, y] = c.px[x, y]
    return out


# ------------------------------------------------------------------------------- carriers

def doll(c, f, rx, by, hr, body, seam, face):
    """Nesting doll on a rocking base. by: body radius, hr: head radius, seam: rows of darkness at the waist."""
    l = c.layer()
    base, up = 21.9, f % 2
    cy = base - by
    hy = cy - by * 0.62 - hr * 0.62
    l.blob(12, cy, rx, by, body, p=2.5, tone=0.1)
    l.rect(12 - rx * 0.7, 21, round(rx * 1.4), 1, body[0])
    cut = round(cy - by * 0.2)
    # apron with a painted flower, below the seam
    ax = round(12 - rx * 0.12)
    l.blob(ax + 1, cy + by * 0.62, rx * 0.52, by * 0.5, PAINT, tone=-0.2, clip=lambda x, y: y > cut + 1)
    with part(l, 0.75) as h:
        h.shape([(12 - rx * 0.75, cy - by * 0.3), (12 - hr * 0.6, hy), (12 + hr * 0.7, hy), (12 + rx * 0.75, cy - by * 0.3), (12, cy - by * 0.02)], SCARF, tone=-0.2)
        h.blob(12, hy, hr, hr * 0.96, SCARF, p=2.2, tone=-0.3)
        h.blob(12.8, hy + hr * 0.16, hr * 0.74, hr * 0.74, PAINT, p=2.3, tone=0.7, dither=0.05)
    face(l, round(hy), ax, round(cy + by * 0.62))
    out = c.layer()
    for y in range(24):
        for x in range(24):
            p = l.px[x, y]
            if p[3]:
                ny = y - up if y < cut else y
                if 0 <= ny:
                    out.px[x, ny] = p
    edge = [x for x in range(24) if l.px[x, cut][3]]
    for x in edge:                                                             # the gap, with a jagged lip
        for y in range(cut - up, cut + seam):
            out.dot(x, y, INK)
        if x % 3 == 0 and x not in (edge[0], edge[-1]):
            out.dot(x, cut + seam - 1, body[3])
        elif x % 4 == 1:
            out.dot(x, cut - up, SCARF[1])
    c.paste(shear(out, (-1, 0, 1, 0)[f]))
    return cut - up


def nest_big(c, f):
    body = hexramp("2c1838", "54285a", "86407c", "b86c9c", "e4a8c0")

    def face(l, y, ax, ay):
        brow = rgba("6a4450")
        for x in (10, 14):
            l.rect(x, y, 2, 3, INK)
            l.dot(x, y, W)
        for x, v in ((9, -1), (10, -2), (15, -2), (16, -1)):                    # brows up in the middle
            l.dot(x, y + v, brow)
        l.rect(12, y + 4, 2, 1, SCARF[1])
        l.dot(9, y + 3, rgba("ec86a0"))
        l.dot(16, y + 3, rgba("ec86a0"))
        l.stamp(ax - 1, ay - 1, [".r.r.", "rrgrr", ".rrr.", "..l.."], {"r": SCARF[2], "g": PEEK, "l": rgba("3f7a36")})

    cut = doll(c, f, 8.2, 6.5, 5.6, body, 2, face)
    y = cut + f % 2
    peek(c, 8, y)
    peek(c, 14, y)


def nest_mid(c, f):
    body = hexramp("10283a", "1c505a", "2e8a80", "5cc2a0", "b4efc8")

    def face(l, y, ax, ay):
        l.rect(10, y, 2, 2, INK)
        l.rect(14, y, 2, 2, INK)
        l.dot(10, y, W)
        l.dot(14, y, W)
        l.dot(10, y - 1, rgba("a87c70"))
        l.dot(15, y - 1, rgba("a87c70"))
        l.rect(12, y + 3, 2, 1, SCARF[1])
        l.stamp(ax, ay - 1, ["r.r", ".g.", "r.r"], {"r": SCARF[2], "g": rgba("c88a2c")})

    cut = doll(c, f, 6.4, 5.2, 4.7, body, 1, face)
    peek(c, 11 + (f == 2), cut)


def nest_small(c, f):
    body = hexramp("4e2a1a", "8a5220", "c88a2c", "eec04a", "fff0a0")

    def face(l, y, ax, ay):
        l.rect(11, y, 2, 2, INK)
        l.rect(14, y, 1, 2, INK)
        l.dot(11, y, W)
        l.dot(11, y - 1, rgba("a87c70"))
        l.dot(14, y - 1, rgba("a87c70"))
        l.dot(13, y + 2, SCARF[0])
        l.dot(11, y + 2 + f % 2, rgba("6a9ce8"))                                # a tear

    doll(c, f, 4.8, 4.1, 3.9, body, 1, face)


def war_wagon(c, f):
    b = (0, 1, 0, 0)[f]                                                        # it bumps along
    wood, iron = ramp("wood"), ramp("iron")
    pale = hexramp("3c2424", "6c4030", "a06c3c", "c8985c", "e8c890")
    c.line(4, 11 - b, 4, 2, wood[3])                                           # war banner
    c.stamp(5, 2, ["rrrrr", "rwrrd" if f % 2 else "rwrr.", "rrrd." if f % 2 else "rrrdd", "rdd.."], {"r": SCARF[3], "d": SCARF[2], "w": W})

    def crate(l, x, y, w, h, eyes):
        l.shade_box(x, y, w, h, pale, 2)
        l.rect(x + 1, y + 2, w - 2, 3, INK)
        peek(l, x + eyes, y + 3, 2)
        l.rect(x + 1, y + h - 2, w - 2, 1, pale[1])
        l.dot(x, y, iron[3])
        l.dot(x + w - 1, y, iron[3])

    g, lid = GOBLIN, 2 + (f == 1)
    with part(c, 0.9) as l:                                                    # someone lifts the top lid
        l.stamp(11, 3 - b + (b and 1), ["33......32", "1344443321", ".4wk4wk31.", ".3kk3kk21.", ".333332221"],
                {"1": g[1], "2": g[2], "3": g[3], "4": g[4], "k": INK, "w": W})
        l.rect(12, lid, 9, 1, pale[4])
    with part(c, 0.9) as l:
        crate(l, 11, 9 - b, 10, 6, 4 + (f == 3))
    with part(c, 0.9) as l:
        crate(l, 3, 9 - b, 8, 6, 2 + (f == 2))
    with part(c, 0.9) as l:                                                    # the cart bed
        l.shade_box(2, 14 - b, 20, 4, wood, 2)
        for x in (6, 12, 18):
            l.rect(x, 14 - b, 1, 4, iron[2])
            l.dot(x, 14 - b, iron[4])
        for x in (9, 15):
            l.rect(x, 15 - b, 1, 2, wood[1])
    for cx in (7, 17):
        with part(c, 0.9) as l:
            l.ellipse(cx, 18, 4, 4, iron[1])
            l.ellipse(cx, 18, 3, 3, pale[1])
            a = f * math.pi / 8
            for k in range(4):
                q = a + k * math.pi / 4
                for s in (-2, -1, 1, 2):
                    if k % 2 == 0:
                        l.dot(cx - 0.5 + math.cos(q) * s, 17.5 + math.sin(q) * s, pale[4])
            l.rect(cx - 1, 17, 2, 2, iron[3])
            l.dot(cx - 2, 14, iron[3])
            l.dot(cx - 3, 15, iron[3])


def coffin(c, f):
    u, t = UP[f] - 1, (-1, 0, 1, 0)[f]
    wood, bone = hexramp("1e121c", "3c2428", "60382e", "8a5a3a", "b8875a"), ramp("bone")
    feet(c, f, 6, 12, 21, bone, 4, 3, 2, 2)
    b = c.layer()
    hexa = lambda dx, g=0: [(8 + dx + g, 2 + g), (15 + dx - g, 2 + g), (20 + dx - g, 8), (16 + dx - g, 18 - g), (7 + dx + g, 18 - g), (3 + dx + g, 8)]
    b.shape(hexa(1), wood, tone=-0.6)                                          # the box
    b.poly(hexa(1, 1.2), INK)
    peek(b, 16, 7, 2, rgba("e0f47c"))                                          # the tenant
    with part(b, 1) as l:                                                      # the lid, ajar
        l.shape([(6, 2), (12.6, 2), (15.8, 8), (12.6, 17.6), (5.4, 17.6), (2, 8)], wood, tone=0.6, dither=0.1)
        l.line(6, 3, 3, 8, wood[4])
        l.line(3, 9, 5, 16, wood[3])
        for y in (6, 11, 15):
            l.line(5, y, 7, y, wood[1])
        l.line(12, 12, 11, 16, wood[1])
        l.rect(8, 5, 2, 8, ramp("gold")[2])
        l.rect(6, 7, 6, 2, ramp("gold")[2])
        l.rect(8, 5, 1, 8, ramp("gold")[4])
        l.rect(6, 7, 6, 1, ramp("gold")[3])
    c.over(shear(b.shift(0, -u), t * 0.7), seam=0.8)
    with part(c, 1) as l:                                                      # a hand feels its way out
        hy = 14 - u + (0, -1, 0, 1)[f]
        l.line(14, 15 - u, 17, hy + 1, bone[3], 2)
        l.line(14, 16 - u, 17, hy + 2, bone[1])
        l.stamp(17, hy - 3, [["4....", "4.4..", "3.4.4", "33333", ".332."], ["..4..", "4.4..", "3.3.4", "33333", ".332."]][f % 2],
                {"4": bone[4], "3": bone[3], "2": bone[2]})


def fish(l, x, y, r, left=False):
    """Fish outline stretched under skin."""
    rows = [".hhh..h", "hhhhhhs", "hhhhhs.", ".sss..s"]
    if left:
        rows = [q[::-1] for q in rows]
    l.stamp(x, y, rows, {"h": r[2], "s": r[1]})
    l.dot(x + (5 if left else 1), y + 1, INK)


def bloat_toad(c, f):
    s = (0.5, -0.5, 0.5, -0.5)[f]
    up = f % 2
    r = hexramp("26301c", "4a5a24", "748a30", "a8b84c", "dce484")
    belly = hexramp("7c6c48", "b09c64", "dccc8c", "f4ecb8", "fffce0")
    for x, d in ((4, 0), (20, 0)):                                             # hind legs
        c.blob(x, 17.6, 2.9, 3.6, r, tone=-0.6 if x > 12 else 0)
    foot(c, 3 + swing(f, 1), 21, r, 5, 2, 0)
    foot(c, 16 - swing(f, 1), 21, r, 5, 2, -1)
    c.blob(12, 13.4 - up * 0.5, 9.4 + s, 8 - s, r, p=2.3)
    with part(c, 0.5) as l:
        l.blob(12.4, 14.8 - up * 0.5, 7.8 + s, 6.2 - s, belly, p=2.3, tone=0.3)
        k = hexramp("4c6858", "5c7c6c", "8cac90", "c4dcb4", "ffffff")
        fish(l, 6 + (f == 2), 13 - up, k)
        fish(l, 12 - (f == 2), 16 - up, k, True)
        l.stamp(14, 12 - up, [".hh", "hh.", ".hh"], {"h": k[2]})
        l.line(7, 11 - up, 9, 10 - up, belly[4])
    with part(c, 0.8) as l:                                                    # flat head, sealed lips
        l.blob(12.6, 7.4 - up, 8, 3.6, r, p=2.5, tone=0.5)
        l.rect(6, 9 - up, 14, 1, r[0])
        l.dot(5, 8 - up, r[0])
        l.dot(20, 8 - up, r[0])
        for x, y in ((7, 6), (12, 5), (10, 7)):
            l.dot(x, y - up, r[1])
            l.dot(x, y - up - 1, r[4])
    for x in (8.4, 17):
        with part(c, 0.8) as l:
            l.blob(x, 4.8 - up, 2.7, 2.7, r, tone=0.6)
            l.rect(round(x) - 1, 4 - up, 3, 2, rgba("f8a83c"))
            l.rect(round(x), 4 - up, 2, 2, INK)
            l.dot(round(x), 4 - up, W)
    c.stamp(19, 9 - up, ["bb.", ".bb", "bb."] if f != 1 else [".bb", "bb.", ".bb"], {"b": rgba("5cc2a0")})    # supper's tail


def hive_golem(c, f):
    u, s = UP[f] - 1, SQ[f]
    feet(c, f, 6, 13, 21, CLAY, 5, 4, 1, 1)
    flap = f % 2

    def wing(l, x, y, d):
        """Veined insect wing rooted at x, y; beats on the passing frames."""
        rows = ["..443.", ".43432", "433432", ".3322."] if flap else [".4443.", "433432", ".33322"]
        rows = rows if d > 0 else [q[::-1] for q in rows]
        l.stamp(x if d > 0 else x - 5, y - len(rows) + 1 - flap, rows, {"4": WING[4], "3": WING[3], "2": WING[1]})

    def hole(l, x, y, w, h, eyes=False):
        l.rect(x, y, w, h, INK)
        l.rect(x, y + h, w, 1, CLAY[4])
        l.rect(x, y - 1, w, 1, CLAY[1])
        if eyes:
            peek(l, x, y + h // 2, w - 1)

    with part(c) as l:
        l.tube([(18, 11 - u), (20, 14 - u), (19.4, 17.4 - u)], 1.9, 2.3, CLAY, tone=-0.8)
    with part(c, 0.7) as l:
        l.blob(11.8, 13 - u, 7.6 + s, 6.6, CLAY, p=2.6)
        hole(l, 7, 11 - u, 3, 3, True)
        hole(l, 13, 13 - u, 4, 3, True)
        hole(l, 9, 16 - u, 3, 2)
        l.rect(11, 18 - u, 1, 1, rgba("f8a83c"))
        l.rect(10, 18 - u, 1, 2, rgba("eec04a"))                               # honey
        l.dot(12, 11 - u, CLAY[1])
        l.dot(6, 15 - u, CLAY[1])
    with part(c, 0.8) as l:
        l.blob(12.8, 6 - u + 0.4, 5.2, 4.2, CLAY, p=2.7, tone=0.3)
        for y in (4, 7):
            l.line(9, y - u, 16, y - u, CLAY[2])
        eye(l, 12, 5 - u, 2, 3)
        eye(l, 16, 5 - u, 2, 3)
        l.rect(13, 9 - u, 3, 1, CLAY[0])
        l.rect(9, 3 - u + 1, 2, 2, INK)
    with part(c) as l:
        l.tube([(5, 10 - u), (3.9, 14 - u), (4.4 + swing(f, 0.6), 17.4 - u)], 1.9, 2.4, CLAY, tone=0.4)
        l.rect(3, 13 - u, 2, 2, INK)
    with part(c, 0.6) as l:
        wing(l, 8, 5 - u, -1)
        wing(l, 16, 12 - u, 1)
        l.rect(15, 12 - u, 2, 1, INK)
    x, y = ((19, 4), (20, 3), (21, 5), (20, 6))[f]                             # one got out
    c.rect(x - 1, y, 2, 1, rgba("eec04a"))
    c.dot(x, y, INK)
    c.dot(x - 1, y - 1, W)


def void_womb(c, f):
    y = (0, -1, 0, 1)[f]
    s = (0.4, 0, -0.4, 0)[f]
    skin = hexramp("3c1040", "742860", "b04c84", "e088a8", "fcc8cc")
    deep = hexramp("080614", "0e0a24", "161038", "20184c", "2c2260")
    for x, n, t in ((7, 20, 0), (12, 21, 1), (16, 19.4, 2)):                    # torn cords
        c.tube([(x, 15 + y), (x + math.sin(f * math.pi / 2 + t) * 1.2, 18 + y), (x + math.sin(f * math.pi / 2 + t + 1) * 1.6, n)], 1.1, 0.7, skin, tone=-0.4)
    c.tube([(12, 6 + y), (12.6, 4 + y), (11 + s, 2.4)], 1.7, 1.2, skin)
    c.blob(12, 11 + y, 9 + s, 7.6 - s, skin, p=2.2, tone=0.3)
    c.blob(12.4, 11.6 + y, 7.2 + s, 5.9 - s, deep, p=2.2)
    for pts in (((6, 7), (7, 9)), ((15, 6), (16, 8), (18, 8)), ((6, 16), (7, 15)), ((18, 15), (16, 16), (15, 15))):
        for a, b in zip(pts, pts[1:]):                                         # veins
            c.line(a[0], a[1] + y, b[0], b[1] + y, skin[2])
    for k, (x, v) in enumerate(((7, 12), (12, 16), (18, 11), (13, 7))):
        c.dot(x, v + y, W if (k + f) % 3 else rgba("6e5cc0"))
    c.dot(10, 8 + y, W)
    if f % 2:
        for d in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            c.dot(10 + d[0], 8 + d[1] + y, rgba("6e5cc0"))
    c.rect(9, 11 + y, 4, 3, rgba("f0e4ff"))                                    # the ones inside
    c.rect(9 + (0, 1, 2, 1)[f], 11 + y, 2, 3, INK)
    if f != 1:
        peek(c, 15, 13 + y, 2, rgba("a8fff4"))
    peek(c, 14, 10 + y, 2, rgba("ec86a0"))
    if f != 3:
        peek(c, 8, 16 + y, 2, PEEK)
    c.rect(5, 7 + y, 1, 3, skin[4])
    c.rect(6, 6 + y, 2, 1, skin[4])


# --------------------------------------------------------------------------------- warded

def rubble_knight(c, f):
    u = UP[f] - 1
    r, iron = hexramp("2a2630", "4c464e", "78706e", "a69c8e", "d8d0b8"), hexramp("1c2030", "3c4860", "6880a0", "a4b8cc", "ecf4f8")

    def rock(l, x, y, rx, ry, t=0.0, cracks=()):
        l.blob(x, y, rx, ry, r, p=3, tone=t, dither=0.25)
        for a, b, d, e in cracks:
            l.line(a, b - u, d, e - u, r[0])

    for x, g, t, lift in ((15.4, swing(f, -1), -0.9, f == 1), (8, swing(f, 1), 0, f == 3)):
        with part(c) as l:
            l.blob(x + g, 19.4 - lift, 3.2, 2.5, r, p=3, tone=t)
    with part(c) as l:
        rock(l, 19.2, 13 - u, 2.8, 3, -0.7)
    with part(c, 0.9) as l:
        rock(l, 12, 13.4 - u, 7, 5, 0, ((6, 11, 8, 13), (8, 13, 7, 15), (17, 15, 15, 17)))
    with part(c, 1) as l:                                                      # an old bomb stuck in the gap
        l.ellipse(12.5, 15.5 - u, 2.5, 2.5, rgba("30364c"))
        l.dot(11, 14 - u, rgba("b4c4d8"))
        l.dot(12, 14 - u, rgba("6c7c98"))
        l.line(14, 13 - u, 15, 12 - u, ramp("wood")[4])
        l.dot(16, 12 - u, rgba("f8a83c") if f % 2 else rgba("fff0a0"))
    with part(c, 0.9) as l:
        rock(l, 5, 9.4 - u, 3.2, 2.8, 0.5)
    with part(c, 0.9) as l:                                                    # helmet, hit once too often
        l.blob(12.8, 6.4 - u, 5.6, 5, iron, p=2.7, tone=0.2, dither=0.08)
        l.rect(10, 6 - u, 8, 2, INK)
        l.rect(11, 6 - u, 2, 2, PEEK)
        l.rect(16, 6 - u, 1, 2, PEEK)
        for x in (12, 14, 16):
            l.rect(x, 9 - u, 1, 2, iron[0])
        l.stamp(8, 2 - u + 1, ["dd.", "ddh", ".hh"], {"d": iron[0], "h": iron[4]})
        l.rect(14, 2 - u + 1, 1, 3, iron[4])
    with part(c, 0.9) as l:
        rock(l, 4.8 + swing(f, 0.6), 15.4 - u, 3, 3.3, 0.5)
        l.line(4, 14 - u, 5, 16 - u, r[1])


def wax_widow(c, f):
    u = UP[f] - 1
    lace = hexramp("120c1a", "221830", "3c2c4c", "5c4870", "8a74a0")
    w = [math.sin(f * math.pi / 2 + k * 1.4) * 0.8 for k in range(5)]
    gown = hexramp("6c4450", "a87860", "d4ac7c", "ecd49c", "fcf0c4")
    c.blob(12, 20.8, 8.6, 1.5, gown, p=2.6, tone=-0.4)                         # puddle she leaves
    with part(c, 0.6) as l:                                                    # gown of old drips
        l.shape([(10, 11 - u), (14, 11 - u), (14.6, 15 - u), (18 + w[0], 20.4), (6 + w[1], 20.4), (9.4, 15 - u)], gown, round_=0.9)
        for x, h in ((8, 19), (11, 18), (14, 19), (16, 20)):
            l.line(x * 0.6 + 4.8, 16 - u, x, h, gown[1])
            l.dot(x, h, gown[4])
    with part(c, 0.8) as l:                                                    # mourning shawl
        l.shape([(8, 11 - u), (16, 11 - u), (18.4, 15 - u), (15, 14.4 - u), (12, 16 - u), (9, 14.4 - u), (5.6, 15 - u)], lace, tone=0.2)
        for x in (7, 10, 14, 17):
            l.dot(x, 14 - u, lace[4])
        l.rect(12, 13 - u, 1, 1, rgba("d8483a"))
    with part(c, 0.8) as l:                                                    # folded hands
        l.blob(13.4, 16 - u, 1.8, 1.3, WAX, tone=0.6)
    with part(c, 0.6) as l:                                                    # candle head
        l.blob(12, 8 - u, 5.4, 4.6, WAX, p=3.2, tone=0.5, dither=0.1)
        l.rect(8, 4 - u, 8, 1, rgba("f8b86c"))
        l.rect(9, 5 - u, 7, 1, rgba("fcd890"))
        for x, h in ((7, 11), (8, 8), (16, 10)):
            l.rect(x, 5 - u, 1, h - 5, WAX[4] if x < 12 else WAX[2])
            l.dot(x, h - u, WAX[3])
        eye(l, 10, 7 - u, 3, 3)
        eye(l, 15, 7 - u, 2, 3)
        l.rect(12, 11 - u, 3, 1, lace[0])
        l.dot(11, 10 - u + (f > 1), rgba("fffce4"))
    bx = (0, 1, 1, 0)[f]                                                       # wick hair, still smouldering
    with part(c, 0) as l:
        l.rect(8, 3 - u, 8, 1, lace[1])
        l.rect(9, 3 - u, 2, 1, lace[3])
        for k in range(9):                                                     # plaits down both sides
            l.dot(6 if k < 6 else 5, 4 - u + k, lace[3 if k % 2 else 1])
            l.dot(7, 4 - u + k, lace[1 if k % 2 else 2])
            if k < 7:
                l.dot(17, 4 - u + k, lace[0 if k % 2 else 2])
        l.line(11, 2 - u + 1, 12 + bx, 2, lace[3])
    c.dot(12 + bx, 2, rgba("f8732c"))
    c.dot(13 + bx, 2, rgba("ffe68a") if f % 2 else rgba("d8483a"))


def pane(l, pts, fill, edge=None, dark=None):
    """Sheet of glass: see-through fill, light upper-left edges, cool lower-right ones."""
    l.poly(pts, fill)
    n = len(pts)
    for i in range(n):
        (x0, y0), (x1, y1) = pts[i], pts[(i + 1) % n]
        lit = (x1 - x0) * 0.6 - (y1 - y0) * 0.8 > 0
        col = edge if lit else dark
        if col:
            k = lambda v, hi: v - (1 if v >= hi else 0)
            hx, hy = max(p[0] for p in pts), max(p[1] for p in pts)
            l.line(k(x0, hx), k(y0, hy), k(x1, hx), k(y1, hy), col)


def glass_knight(c, f):
    u = UP[f] - 1
    a, b, d = rgba("c4f4f0", 105), rgba("84c4e0", 120), rgba("5c94c8", 135)
    lit, cool, hot = rgba("f4ffff"), rgba("78b0d0", 235), rgba("fcc8ec", 220)
    for x, g, lift, t in ((13, swing(f, -2), f == 1, d), (7, swing(f, 2), f == 3, a)):      # greaves, rimed white
        x, y = x + g, 17 - lift
        pane(c, [(x, y), (x + 4, y), (x + 5, 22 - lift), (x, 22 - lift)], t, lit, cool)
        c.rect(x, 20 - lift, 4, 1, rgba("ffffff"))
        c.dot(x + 1, 19 - lift, rgba("dcf8fc"))
        c.dot(x + 3, 18 - lift, rgba("dcf8fc"))
        c.rect(x, 21 - lift, 5, 1, rgba("a0d4f0"))
    with part(c, 0) as l:                                                      # sword held upright
        pane(l, [(18, 14 - u), (18, 5 - u), (19.5, 2 - u + 1), (21, 5 - u), (21, 14 - u)], a, lit, cool)
        l.rect(17, 14 - u, 5, 1, cool)
        l.rect(19, 15 - u, 1, 3, cool)
    with part(c, 0) as l:                                                      # cuirass in facets
        pane(l, [(6, 11 - u), (12, 10 - u), (12, 18 - u), (8, 18 - u)], a, lit, None)
        pane(l, [(12, 10 - u), (18, 11 - u), (16, 18 - u), (12, 18 - u)], d, None, cool)
        l.line(12, 11 - u, 12, 17 - u, lit)
        l.line(9, 15 - u, 11, 13 - u, rgba("e4ffff", 190))
        l.dot(14, 16 - u, hot)
    with part(c, 0) as l:                                                      # helm
        pane(l, [(6, 6 - u), (9, 3 - u), (12, 2 - u + 1), (12, 11 - u), (8, 11 - u)], a, lit, None)
        pane(l, [(12, 2 - u + 1), (16, 4 - u), (18, 7 - u), (16, 11 - u), (12, 11 - u)], b, lit, cool)
        l.line(12, 3 - u, 12, 10 - u, rgba("ffffff", 230))
        l.rect(10, 6 - u, 7, 2, rgba("28486c", 230))                           # visor slit
        l.dot(11, 6 - u, W)
        l.dot(15, 6 - u, W)
        l.dot(14, 9 - u, hot)
        l.dot(16, 9 - u, rgba("fff4b0", 230))
    with part(c, 0) as l:                                                      # pauldron and arm
        pane(l, [(3, 12 - u), (6, 9 - u + 1), (9, 12 - u), (7, 15 - u), (4, 15 - u)], b, lit, cool)
        pane(l, [(3, 15 - u), (7, 15 - u), (6, 19 - u), (3, 19 - u)], a, lit, cool)
    x, y = ((8, 4), (19, 6), (5, 11), (14, 12))[f]                             # travelling glint
    y -= u
    for q in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)):
        if c.get(x + q[0], y + q[1])[3]:
            c.dot(x + q[0], y + q[1], W)


def hollow_saint(c, f):
    y = (1, 0, 1, 2)[f]
    robe, gold = hexramp("6c5878", "a08ca4", "d0c0c4", "f0e8dc", "ffffff"), ramp("gold")
    vio = hexramp("120a22", "2c1650", "54308c", "8c58c8", "d0a0f8")
    w = [math.sin(f * math.pi / 2 + k * 1.5) for k in range(5)]
    with part(c, 0.6) as l:
        l.shape([(8, 9 + y), (16, 9 + y), (18 + w[0], 18.6), (16, 20.4 + w[1] * 0.6), (13.4, 19), (11, 20.8 - w[1] * 0.6), (8.6, 19), (6, 20.4 + w[2] * 0.6), (5 + w[3] * 0.6, 17)], robe)
        for x, t in ((8, 13), (15, 14)):
            l.line(x, t + y, x - (1 if x < 12 else -1), 18, robe[1])
        l.rect(11, 10 + y, 3, 9, vio[2])                                       # stole with a sigil
        l.rect(11, 10 + y, 1, 9, gold[3])
        l.rect(13, 10 + y, 1, 9, gold[2])
        l.dot(12, 14 + y, vio[4])
        l.dot(12, 16 + y, vio[4] if f % 2 else vio[3])
        l.dot(12, 12 + y, vio[3] if f % 2 else vio[4])
    for m in (-1, 1):                                                          # sleeves raised, nobody in them
        with part(c, 0.8) as l:
            q = round(w[4] * 0.5) if m > 0 else -round(w[4] * 0.5)
            X = lambda v: 12 + m * v
            l.shape([(X(3), 8.4 + y), (X(8.4), 8 + y + q), (X(9.4), 13 + y + q), (X(6), 14.6 + y + q), (X(3.4), 12 + y)], robe, tone=0.4 if m < 0 else -0.4)
            for k in range(5):
                l.dot(X(8.6) - (m < 0) + (0 if m > 0 else 1), 8 + y + q + k, gold[3])
            l.rect(X(8.6) - (1 if m > 0 else 0), 9 + y + q, 1, 3, vio[1])
    with part(c, 0.9) as l:                                                    # open collar, the neck is missing
        l.stamp(7, 6 + y, ["..vvvvvv..", ".4Vkkkkv3.", "44kkkkkk33", "4gkkkkkkg2", ".4gkkkkg2.", "..4gkkg2..", "...4gg2..."],
                {"4": robe[4], "3": robe[3], "2": robe[2], "v": vio[2], "V": vio[3], "k": vio[0], "g": gold[3]})
    hy = (2, 2, 2, 3)[f]                                                       # the halo waits above
    l = c.layer()
    l.ellipse(12, hy + 1.5, 5.4, 1.6, gold[3])
    l.rect(8, hy, 8, 1, gold[4])
    l.rect(8, hy + 1, 8, 1, (0, 0, 0, 0))
    c.paste(l)


def rust_idol(c, f):
    up, t = f % 2, (-1, 0, 1, 0)[f]
    r, v = RUST, VERDI
    l = c.layer()
    for x in (5, 14):                                                          # stubs for feet
        l.shade_box(x, 19, 5, 3, r, 1)
    l.blob(12, 16, 8, 4.6, r, p=4, tone=-0.3, dither=0.3)                      # squat body, arms on the belly
    with part(l, 0.9) as q:
        q.shape([(3, 12), (6, 12), (7, 16), (11, 16), (11, 19), (4, 19)], r, tone=0.4)
    with part(l, 0.9) as q:
        q.shape([(21, 12), (18, 12), (17, 16), (13, 16), (13, 19), (20, 19)], r, tone=-0.4)
    with part(l, 0.9) as q:                                                    # slab of a face
        q.blob(12, 8.4, 8.6, 5.8, r, p=5, tone=0.4, dither=0.3)
        q.rect(5, 4, 14, 1, r[4])
        q.rect(5, 6, 15, 1, r[1])
        for x, n in ((7, 4), (14, 4)):
            q.rect(x, 7, n, 3, INK)
            q.rect(x + 1, 8, 2, 1, rgba("c8f060"))
        q.rect(11, 7, 2, 4, r[3])
        q.rect(7, 11, 11, 2, INK)
        for x in (8, 10, 12, 14, 16):
            q.rect(x, 11, 1, 2, r[4])
        q.speckle(r[3], r[1], 0.08)
    for x, y, h in ((5, 3, 6), (6, 3, 3), (9, 3, 2), (17, 3, 4), (18, 3, 8), (19, 5, 4), (12, 11, 5), (13, 12, 3)):      # verdigris runs
        for k in range(h):
            l.over_opaque(x, y + k, v[3 if k < h - 2 else 2])
        l.over_opaque(x, y + h, v[1])
    for x, y in ((5, 17), (16, 18), (17, 17), (8, 20), (15, 20)):
        l.over_opaque(x, y, v[2])
    l.rect(15, 15, 2, 2, INK)                                                  # eaten through
    l.dot(16, 14, v[4])
    l.dot(6, 14, INK)
    c.paste(shear(l.shift(0, -up), t * 0.6))
    c.dot((20, 20, 4, 4)[f], (19, 20, 19, 20)[f], rgba("9ccc3e"))


# ------------------------------------------------------------------------------- ui icons

ICONS = {
    "ward_explosion": (12, {"a": "2a3048", "b": "4c5878", "c": "8494b4", "w": "ffffff", "t": "d2a468", "y": "ffe68a", "o": "f8a83c", "r": "e8662a"}, """
        .......o.y
        ......t.yo
        .....t.o..
        ..bbbb....
        .bcccbb...
        bcwwcbba..
        bcwcbbba..
        bccbbbaa..
        .bbbbaa...
        ..aaaa....
    """),
    "ward_fire": (12, {"a": "a8321e", "b": "e8662a", "c": "f8a83c", "d": "ffe68a", "w": "fffbe0"}, """
        ...b......
        ...bb.....
        ...bcb.b..
        b.bccb.bb.
        bbbccbbcb.
        bccccccca.
        bccdddcca.
        bcdwwddca.
        .acdwdca..
        ..aaaaa...
    """),
    "ward_frost": (12, {"a": "5494c8", "b": "8ccce8", "w": "f4ffff"}, """
        ...w..b...
        ....wb....
        w..bwa..a.
        bw..w..ba.
        ..wwwbb...
        ..wwwbb...
        ba..b..ba.
        w..bba..a.
        ....ba....
        ...b..a...
    """),
    "ward_arcane": (12, {"a": "6e3c9c", "b": "a468cc", "c": "dca8f0", "w": "ffffff"}, """
        ....b.....
        ....cb..c.
        ...ccb....
        ..cwwcb...
        cccwwwcbba
        .bccwccba.
        ...bcba...
        ....ba....
        .c..ba....
        ....a.....
    """),
    "ward_poison": (12, {"a": "34582a", "b": "5e9230", "c": "9ccc3e", "d": "e0f47c", "k": "121a10"}, """
        ....d.....
        ....cc....
        ...dcb....
        ..dccbb...
        ..dcccb...
        .dcccccb..
        .ckkckkb..
        .ckkckkb..
        .bcccbba..
        ..bkbka...
    """),
    "skull_warning": (16, {"a": "701a22", "b": "d8483a", "o": "f58a62", "1": "80685c", "2": "b89c80", "3": "e0caa4", "4": "faf0d4", "k": "1b1018", "e": "ff5a3c", "y": "ffe68a"}, """
        b............b
        bb..333322..bb
        .b.34444332.b.
        ..3444444332..
        .b344444433 2b
        ..kk444433kk..
        ..3kkk44kkk2..
        ..3keyk3kye2..
        ..33kk33kk22..
        .b.3333k3322b.
        .b..33kk322.b.
        bb..4.4.3.3.bb
        b...4.4.3.3..b
        .....3.3.2....
    """),
}


def icon(name):
    size, pal, art = ICONS[name]
    pal = {k: rgba(v) for k, v in pal.items()}
    rows = [r.strip().replace(" ", "") for r in art.strip().splitlines()]
    c = Sculpt(size, size)
    c.stamp((size - max(map(len, rows)) + 1) // 2, (size - len(rows)) // 2, rows, pal)
    c.outline()
    return c


CARRIERS = ["nest_big", "nest_mid", "nest_small", "war_wagon", "coffin", "bloat_toad", "hive_golem", "void_womb"]
WARDED = ["rubble_knight", "wax_widow", "glass_knight", "hollow_saint", "rust_idol"]

if __name__ == "__main__":
    for name in sys.argv[1:] or CARRIERS + WARDED + list(ICONS):
        if name in ICONS:
            save_strip("ui/" + name, [icon(name)])
        else:
            save_strip("enemies/" + name, render(globals()[name]))
