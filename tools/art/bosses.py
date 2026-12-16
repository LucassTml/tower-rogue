"""Bosses: 48x48, four frames facing right. Transformed forms reuse the parts and colours of the first one.
Usage: bosses.py [id ...]"""
import math
import sys

from enemies import GLOW, INK, LAVA, ORC, W, eye, glow_eye, part, render, swing
from pixelkit import OUT, hexramp, mix, ramp, rgba, save_strip

UP = (0, 1, 0, 1)
SQ = (0.6, -0.4, 0.6, -0.4)

RED = hexramp("3a0d1e", "701a2a", "a82c34", "dc5444", "f89c70")
IRON, GOLD, WOOD, BONE = ramp("iron"), ramp("gold"), ramp("wood"), ramp("bone")
SNOW = hexramp("6078a0", "98b0cc", "c8dae4", "ecf6f4", "ffffff")
DEEP = hexramp("10243c", "184c5c", "2c7c78", "64b898", "bcecc0")
DROWN = hexramp("2c3c5c", "50748c", "84aca8", "bcd8c4", "ecf8e4")
SEAWEED = hexramp("0c1c24", "16383c", "24584c", "3c8060", "74b07c")
ASH = hexramp("1c1218", "34242a", "54403e", "7c6458", "ac9480")
SPORE = hexramp("3c1440", "742a54", "b44a5c", "e48878", "fcccaa")
STEM = hexramp("5c4454", "947884", "c8b09c", "ecdcbc", "fff8e4")
ROTTEN = hexramp("26301e", "4a5a24", "7c8c34", "b8c454", "ecf09c")


def wave(f, k=0.0, amount=1.0):
    return math.sin(f * math.pi / 2 + k) * amount


def spike(c, x, y, tx, ty, w, r, tone=0.2):
    """Triangle from a base of width w around x, y to the tip."""
    d = math.hypot(tx - x, ty - y) or 1
    nx, ny = -(ty - y) / d * w / 2, (tx - x) / d * w / 2
    c.shape([(x - nx, y - ny), (tx, ty), (x + nx, y + ny)], r, tone=tone, dither=0.05)


def boot(c, x, y, r, w=10, h=6, tone=0.0):
    with part(c, 0.8) as l:
        l.blob(x + w / 2, y - h / 2 + 1, w / 2, h / 2 + 1, r, p=3.2, tone=tone, clip=lambda a, b: b < y + 1)
        l.rect(x + 1, y, w - 2, 1, r[0])


def walk(c, f, xa, xb, y, r, w=10, h=6, stride=3):
    boot(c, xb - swing(f, stride), y - (2 if f == 1 else 0), r, w, h, -0.8)
    boot(c, xa + swing(f, stride), y - (2 if f == 3 else 0), r, w, h, 0.2)


def rivets(c, pts, r):
    for x, y in pts:
        c.dot(x, y, r[4])
        c.dot(x + 1, y + 1, r[0])


def polyline(c, pts, col):
    for a, b in zip(pts, pts[1:]):
        c.line(*a, *b, col)


def flame(c, x, y, w, h, f, r=LAVA, tone=0.0, k=0):
    """Licking flame standing on x, y."""
    a, b, d = wave(f, k), wave(f, k + 2), wave(f, k + 4)
    c.shape([(x - w / 2, y), (x - w / 2 - 0.6, y - h * 0.4), (x - w * 0.3 + a, y - h * 0.72), (x - w * 0.14, y - h * 0.5), (x + a * 0.8, y - h),
             (x + w * 0.2, y - h * 0.55), (x + w * 0.36 + b * 0.6, y - h * 0.78 + d), (x + w / 2 + 0.6, y - h * 0.35), (x + w / 2, y)], r, tone=tone - 0.6, dither=0.1)
    c.shape([(x - w * 0.26, y), (x - w * 0.2, y - h * 0.3), (x + a * 0.5, y - h * 0.6), (x + w * 0.22, y - h * 0.26), (x + w * 0.26, y)], r, tone=tone + 1.6, dither=0)


# ----------------------------------------------------------------------- first forms, acts 1-3

def pauldron(c, x, y, rx, ry, tone=0.0, side=-1):
    with part(c, 0.9) as l:
        for k, (dx, dy) in enumerate(((-0.75, -1.15), (0.05, -1.6), (0.8, -1.1))):
            spike(l, x + dx * rx * 0.6, y - ry * 0.55, x + dx * rx * 1.05, y + dy * ry, 3.4, BONE, tone=0.3 + tone)
        l.blob(x, y, rx, ry, IRON, p=2.4, tone=tone)
        l.rect(x - rx + 1, y + ry * 0.45, rx * 2 - 2, 1, GOLD[2 if tone >= 0 else 1])


def axe(c, x, y, r=IRON, wood=WOOD, edge=None):
    """Two-handed axe, handle top at x, y."""
    c.rect(x, y, 2, 35, wood[2])
    c.rect(x, y, 1, 35, wood[3])
    for k in range(3):
        c.rect(x, y + 18 + k * 4, 2, 1, wood[0])
    for m in (-1, 1):
        with part(c, 0.7) as l:
            l.shape([(x + 1, y + 3), (x + 1 + m * 3, y + 2), (x + 1 + m * 5.4, y - 2.4), (x + 1 + m * 6.4, y + 5), (x + 1 + m * 5.4, y + 12), (x + 1 + m * 3, y + 8), (x + 1, y + 7)],
                    r, tone=0.5 if m < 0 else -0.3, dither=0)
            l.line(x + 0.6 + m * 5, y - 1, x + 0.6 + m * 5.6, y + 5, r[4])
            l.line(x + 0.6 + m * 5.6, y + 5, x + 0.6 + m * 5, y + 10, r[4])
    spike(c, x + 1, y + 2, x + 1, y - 3.5, 3, r)


def warlord(c, f):
    u, s = UP[f] - 1, SQ[f]
    w = wave(f)
    c.shape([(8, 20 - u), (20, 16 - u), (30, 20 - u), (27, 43), (20, 41 + w), (13, 44.5), (7, 41 - w), (2.6, 43)], RED, tone=-0.5)   # cape
    for x in (8, 14, 21):
        c.line(x + 2, 26, x, 41, RED[0])
    walk(c, f, 11, 24, 45, WOOD)
    with part(c) as l:
        l.tube([(33, 24 - u), (39, 29 - u), (38, 34 - u)], 4, 3.6, ORC, tone=-0.9)
    with part(c) as l:
        l.blob(22, 31 - u, 13 + s, 10.6, ORC, p=2.6)
        l.shape([(10, 24 - u), (14, 23 - u), (33, 36 - u), (31, 39 - u)], WOOD, tone=0.2)
        l.shape([(9, 36 - u), (35, 36 - u), (34, 41.6 - u), (10, 41.6 - u)], WOOD, tone=-0.4)
        for x in range(11, 34, 4):
            l.rect(x, 39 - u, 2, 3, IRON[3 if x < 22 else 2])
        l.line(18, 27 - u, 23, 30 - u, ORC[1])
        l.blob(22, 37.6 - u, 3.8, 3.4, BONE, tone=0.3)                                  # skull buckle
        l.rect(20, 37 - u, 1, 2, INK)
        l.rect(23, 37 - u, 1, 2, INK)
    with part(c, 0.9) as l:
        axe(l, 39, 8 - u)
    with part(c) as l:
        l.blob(39.5, 32 - u, 3.6, 3, ORC, tone=-0.2)
        l.rect(38, 31 - u, 1, 3, ORC[1])
        l.rect(40, 31 - u, 1, 3, ORC[1])
    with part(c, 0.8) as l:                                                          # head
        for x0, pts in ((16, [(17, 11), (10, 9.6), (8.6, 3.4)]), (34, [(31, 11), (36.4, 8), (35.6, 2.6)])):
            l.tube([(a, b - u + 1) for a, b in pts], 2.9, 0.8, BONE, tone=0.2 if x0 < 20 else -0.4)
            l.rect(pts[1][0], pts[1][1] - u + 1, 2, 2, BONE[1])
        l.blob(24.6, 16 - u, 9, 8.2, ORC, p=2.5, tone=0.2)
        l.blob(25.6, 21 - u, 9.2, 4.8, ORC, p=2.7, tone=0.4)
        l.blob(24, 12 - u, 9.2, 7.6, IRON, p=2.4, clip=lambda x, y: y < 13 - u)
        l.rect(15, 12 - u, 18, 2, GOLD[2])
        l.rect(15, 12 - u, 12, 1, GOLD[3])
        l.rect(25, 5 - u, 2, 12, IRON[4])
        l.rect(27, 6 - u, 1, 11, IRON[1])
        for x, ww in ((19, 5), (29, 4)):
            l.rect(x, 14 - u, ww, 3, INK)
            l.rect(x + 2, 15 - u, 2, 2, rgba("f8a83c"))
            l.dot(x + 2, 15 - u, rgba("fff0a0"))
        l.line(18, 13 - u, 23, 14 - u, ORC[0])
        l.line(19, 17 - u, 18, 20 - u, RED[2])                                         # war paint
        l.line(21, 17 - u, 20, 20 - u, RED[2])
        l.rect(19, 21 - u, 13, 2, INK)
        for x in (21, 24, 27, 30):
            l.dot(x, 21 - u, W)
            l.dot(x - 1, 22 - u, BONE[3])
        spike(l, 19.5, 23.4 - u, 18, 16.6 - u, 3.4, BONE, 0.8)
        spike(l, 32, 23.4 - u, 34, 16.6 - u, 3.2, BONE, 0.4)
    with part(c) as l:
        l.tube([(9, 25 - u), (6.6, 31 - u), (8 + swing(f, 1), 36 - u)], 4, 4, ORC, tone=0.3)
        l.rect(4, 31 - u, 7, 2, IRON[2])
        l.rect(4, 31 - u, 4, 1, IRON[4])
        for k in (0, 3, 6):
            l.rect(5 + swing(f, 1) + k, 37 - u, 1, 3, ORC[1])
    pauldron(c, 9.5, 23 - u, 6.8, 4.8, 0.2)


def mushroom_king(c, f):
    u, s = UP[f] - 1, SQ[f]
    w = wave(f)
    for x, t in ((30, -0.8), (21, -0.3), (12, 0.2)):                                   # root toes
        d = swing(f, 1, x)
        c.tube([(x, 38), (x + 1 + d, 43.6)], 4, 2.6, STEM, tone=t)
    with part(c) as l:
        l.blob(22, 34 - u, 14.6 + s, 9.4, STEM, p=2.6)
        l.shape([(7, 30 - u), (14, 26 - u), (13, 43 - u), (5.6, 42 - u)], RED, tone=0.2)    # royal mantle
        l.shape([(38, 30 - u), (31, 26 - u), (32, 43 - u), (39, 42 - u)], RED, tone=-0.8)
        for y in range(27, 43, 3):
            l.rect(13, y - u, 2, 2, W)
            l.dot(14, y - u + 1, INK)
            l.rect(31, y - u, 2, 2, STEM[3])
            l.dot(31, y - u + 1, INK)
    with part(c, 0.6) as l:                                                          # face
        l.blob(23.4, 27 - u, 10.6, 8.4, STEM, p=2.5, tone=0.5)
        for x in (18, 28):
            l.rect(x, 24 - u, 4 if x < 20 else 3, 5, INK)
            l.rect(x, 24 - u, 4 if x < 20 else 3, 2, STEM[1])                             # bored royal eyelids
            l.dot(x, 26 - u, W)
            l.rect(x, 29 - u, 4 if x < 20 else 3, 1, SPORE[1])
        l.blob(25, 29.6 - u, 2.4, 2, SPORE, tone=0.6)
        for k, x in enumerate((15, 17, 19, 21, 23, 25, 27, 29, 31)):                      # mycelium beard
            h = (4, 6, 8, 9, 10, 9, 8, 6, 4)[k]
            l.tube([(x + 0.5, 32 - u), (x + 0.5 + wave(f, k * 0.7, 0.6), 32 - u + h)], 1.3, 0.7, STEM, tone=0.9 if k % 2 else 0)
        l.rect(21, 32 - u, 7, 1, rgba("5a1030"))
    with part(c, 0.95) as l:                                                         # cap
        l.blob(23, 19 - u, 21 + s, 14, SPORE, p=2.2, clip=lambda x, y: y < 21 - u)
        for x in range(1, 46):
            l.over_opaque(x, 20 - u, SPORE[0] if x % 3 == 0 else SPORE[1])
            if x % 3:
                l.over_opaque(x, 19 - u, STEM[2])
        for x, y, a, b in ((9, 15, 3.4, 2.4), (16, 9.6, 2.6, 2), (33, 10, 3.2, 2.4), (38, 16, 2.6, 1.8), (24, 15.6, 4, 2.2)):
            l.blob(x, y - u, a, b, STEM, tone=0.8)
        for x, y in ((29, 17), (13, 13), (40, 13), (5, 17)):
            l.rect(x, y - u, 2, 1, ROTTEN[3])
            l.rect(x, y - u + 1, 2, 1, ROTTEN[1])
        for k, x in enumerate((8, 36)):                                                # slime drips
            l.tube([(x, 20 - u), (x, 23 - u + (f + k) % 4)], 1.1, 1.1, ROTTEN, tone=0.6)
    with part(c, 0.95) as l:                                                         # crown
        l.shape([(16, 9 - u), (15, 2.6 - u), (19, 5.4 - u), (22.6, 1 - u), (26, 5.4 - u), (30, 2.6 - u), (29, 9 - u)], GOLD, dither=0.05)
        l.rect(16, 8 - u, 13, 2, GOLD[2])
        l.rect(16, 8 - u, 9, 1, GOLD[4])
        for x, k in ((18, "d8483a"), (22, "5cc2a0"), (26, "d8483a")):
            l.rect(x, 8 - u, 2, 2, rgba(k))
    with part(c) as l:                                                               # sceptre
        l.tube([(41, 43 - u), (42, 26 - u)], 1, 1, GOLD)
        l.tube([(36, 34 - u), (41, 34 - u)], 2.4, 2.2, STEM, tone=-0.3)
        l.blob(42, 24 - u, 3.4, 3, SPORE, clip=lambda x, y: y < 25 - u)
        l.dot(41, 22 - u, W)


def gravekeeper(c, f):
    u = UP[f] - 1
    coat, skin, hat = hexramp("141a26", "263240", "40525c", "687c7c", "a0ac9c"), hexramp("3a3c50", "6c7484", "a4aca4", "d4d4bc", "f8f4dc"), hexramp("120e18", "221c2c", "3a3244", "5c5064", "8c8090")
    with part(c) as l:                                                               # coffin on his back
        l.shape([(6, 12 - u), (12, 9 - u), (17, 14 - u), (19, 36 - u), (10, 40 - u), (3, 22 - u)], WOOD, dither=0.1)
        polyline(l, [(7, 14 - u), (12, 11 - u), (15, 15 - u), (17, 34 - u), (11, 37 - u), (5, 22 - u), (7, 14 - u)], WOOD[1])
        l.line(10, 17 - u, 12, 28 - u, GOLD[2])
        l.line(8, 21 - u, 13, 20 - u, GOLD[2])
        l.rect(2, 25 - u, 4, 2, skin[2])                                                # somebody disagrees
        for k in range(3):
            l.dot(2 + k, 27 - u + (f + k) % 2, skin[1])
    walk(c, f, 14, 25, 45, hat, 9, 5, 4)
    with part(c) as l:                                                               # shovel
        l.line(40, 10 - u, 37, 41, WOOD[3], 1)
        l.line(41, 10 - u, 38, 41, WOOD[1], 1)
        l.shape([(36.6, 12 - u), (37.6, 3 - u + 0.4), (41, 1 - u), (44.6, 4 - u), (44, 12 - u), (40, 14 - u)], IRON, tone=0.2, dither=0)
        l.line(40, 5 - u, 40, 11 - u, IRON[1])
        l.rect(38, 11 - u, 5, 2, ramp("dirt")[2])
    with part(c) as l:
        sw = wave(f, 0, 1.2)
        l.shape([(16, 23 - u), (32, 23 - u), (34, 33 - u), (36 + sw, 42), (30, 39.6), (26 + sw, 43), (21, 40), (16 + sw, 43), (11, 40), (12, 31 - u)], coat, dither=0.1)
        l.line(24, 26 - u, 25, 40, coat[0])
        for y in (28, 32, 36):
            l.rect(26, y - u, 1, 1, GOLD[3])
        l.rect(13, 34 - u, 21, 2, coat[0])
        l.line(16, 27 - u, 14, 38, coat[1])
        l.rect(29, 37, 4, 3, coat[1])
        l.line(29, 37, 32, 37, coat[3])
    with part(c) as l:
        l.tube([(30, 26 - u), (37, 29 - u), (39, 25 - u)], 2.8, 2.2, coat, tone=-0.3)
        l.blob(39.6, 23.6 - u, 2.4, 2.2, skin)
    with part(c, 0.8) as l:                                                          # long gaunt face
        l.blob(27, 17 - u, 8, 7, skin, p=2.5, tone=0.3)
        l.shape([(21, 19 - u), (35, 19 - u), (33, 27.6 - u), (24, 27.6 - u)], skin, tone=0.1)
        l.shape([(29, 17 - u), (36, 22 - u), (30, 22 - u)], skin, tone=0.4)               # hooked nose
        l.rect(23, 16 - u, 4, 5, INK)
        l.rect(31, 16 - u, 3, 4, INK)
        g = rgba("c8f478")
        l.rect(24, 17 - u, 2, 2, g)
        l.dot(32, 17 - u, g)
        l.dot(24, 17 - u, W)
        l.rect(25, 24 - u, 8, 1, INK)
        for x in (26, 28, 30, 32):
            l.rect(x, 23 - u, 1, 3, skin[0])
        l.line(20, 21 - u, 22, 24 - u, skin[1])
    with part(c, 0.95) as l:                                                         # crushed top hat
        l.blob(26, 13 - u, 12.6, 2.8, hat, tone=0.5)
        l.shape([(18, 12 - u), (17, 3.4 - u), (21, 1.4 - u), (30, 2.4 - u), (34, 4 - u), (33, 12 - u)], hat, tone=0.4)
        l.rect(18, 9 - u, 15, 2, RED[2])
        l.rect(18, 9 - u, 8, 1, RED[3])
        l.line(28, 4 - u, 31, 7 - u, hat[0])
        l.rect(21, 7 - u, 1, 4, BONE[4])
        l.rect(20, 8 - u, 3, 1, BONE[3])
    with part(c) as l:                                                               # lantern
        d = swing(f, 1)
        l.tube([(15, 26 - u), (10, 32 - u), (12, 36 - u)], 2.8, 2.2, coat, tone=0.4)
        l.blob(12, 37 - u, 2, 1.8, skin)
        x, y = 8 + d, 38 - u
        l.line(12, 37 - u, x + 3, y, IRON[1])
        l.rect(x, y, 7, 7, IRON[1])
        l.rect(x + 1, y + 1, 5, 5, rgba("c8f478"))
        l.rect(x + 2, y + 2, 3, 3 + f % 2, rgba("f8ffd8"))
        l.rect(x + 3, y + 1, 1, 5, IRON[2])
        l.rect(x, y, 7, 1, IRON[3])


def dragon_wing(l, root, el, tip, hem, r, tone=0.0, torn=False):
    """Membrane wing: root, elbow, tip, and points along the trailing edge."""
    pts = [root, el, tip]
    for k, h in enumerate(hem):
        pts.append(h)
        if k < len(hem) - 1:
            n = hem[k + 1]
            pts.append(((h[0] + n[0]) / 2 + (root[0] - h[0]) * 0.1, (h[1] + n[1]) / 2 - (h[1] - el[1]) * (0.35 if torn else 0.18)))
    l.shape(pts, r, tone=tone, dither=0.08)
    for h in [tip] + list(hem[:-1]):
        l.line(*el, *h, r[1])
    l.line(*root, *el, r[4], 2)
    l.line(*el, *tip, r[4], 1)


def frost_wyrm(c, f):
    r = hexramp("14204c", "24508c", "3c8cc0", "78c8e0", "d4f8f8")
    belly = SNOW
    y = (0, -1, 0, 1)[f]
    pose = (((20, 13), (12, 3), [(5, 12), (9, 19), (16, 24)]), ((17, 15), (4, 8), [(3, 18), (9, 24), (16, 26)]),
            ((17, 25), (5, 34), [(9, 39), (15, 38), (20, 33)]), ((17, 19), (3, 18), [(4, 27), (10, 30), (17, 29)]))[f]
    (el, tip, hem) = pose
    with part(c, 0.8) as l:                                                          # far wing
        o = 15
        dragon_wing(l, (30, 23 + y), (el[0] + o, el[1] + y - 1), (tip[0] + o + 2, max(2.5, tip[1] + y - 1)), [(a + o + 2, b + y - 1) for a, b in hem], r, -1.3)
    t = [wave(f, k * 0.9, 1.4) for k in range(4)]
    with part(c, 0.8) as l:                                                          # coiled tail
        l.tube([(24, 29 + y), (17, 36 + y), (9, 36 + y + t[0]), (5, 41 + t[1]), (11, 43.6 + t[2] * 0.4), (17, 42 + t[3] * 0.4)], 6, 1, r)
        for a, b in ((19, 31), (14, 32), (9, 33), (5, 37)):
            spike(l, a, b + y + 1 + t[0] * 0.4, a - 2.6, b + y - 3 + t[0] * 0.4, 2.6, ramp("ice"), 0.6)
        spike(l, 17, 42 + t[3] * 0.4, 22, 40 + t[3], 4, ramp("ice"), 0.8)
    with part(c, 0.7) as l:
        l.blob(27, 28 + y, 9, 8, r)
        l.blob(30, 31 + y, 5.6, 5.4, belly, tone=-0.6)
        for k in range(3):
            l.rect(26 + k, 29 + y + k * 2, 8 - k, 1, belly[1])
        for x in (25, 32):                                                            # tucked claws
            l.tube([(x, 34 + y), (x + 1, 38 + y)], 2, 1.6, r, tone=0.2)
            for k in (-1, 1, 3):
                l.dot(x + k, 40 + y, W)
                l.dot(x + k, 39 + y, BONE[3])
    with part(c, 0.8) as l:
        l.tube([(28, 25 + y), (31, 18 + y)], 5.4, 4.6, r, tone=0.1)
    with part(c, 0.9) as l:                                                          # head
        for x, dx, yy in ((25, -8, 9), (30, -7, 6)):
            l.tube([(x + 3, yy + y + 2), (x - 1, yy + y - 1), (x + dx, yy + y - 2)], 1.9, 0.6, ramp("ice"), tone=0.6 if x < 28 else -0.2)
        l.blob(32, 14 + y, 8, 7, r, p=2.4, tone=0.3)
        l.shape([(34, 9 + y), (44, 13 + y), (45.4, 17 + y), (40, 19 + y), (32, 18 + y)], r, tone=0.5)
        l.shape([(30, 18 + y), (43, 20 + y), (41, 23 + y + f % 2), (32, 23 + y)], r, tone=-0.4)
        l.rect(33, 18 + y, 10, 2, rgba("14204c"))
        for x in (34, 37, 40, 43):
            spike(l, x, 18 + y, x + 0.4, 21.4 + y, 2, SNOW, 1)
        l.rect(35, 21 + y, 1, 1, W)
        l.rect(39, 21 + y, 1, 1, W)
        l.rect(43, 14 + y, 1, 1, r[0])
        eye(l, 31, 10 + y, 5, 5, rgba("0c1030"), None)
        l.rect(32, 11 + y, 2, 2, W)
        l.rect(34, 13 + y, 1, 1, rgba("8cf0ff"))
        l.line(29, 8 + y, 35, 10 + y, r[0])
        for a, b in ((25, 14), (25, 18), (27, 21)):                                     # frill
            spike(l, a + 1.6, b + y, a - 4, b + y + 1.4, 3, ramp("ice"), 0.3)
    with part(c, 0.85) as l:
        dragon_wing(l, (25, 24 + y), (el[0], max(3, el[1] + y)), (tip[0], max(2.5, tip[1] + y)), [(a, b + y) for a, b in hem], r, 0.1)
        spike(l, el[0], max(3, el[1] + y), el[0] - 1, max(3, el[1] + y) - 3, 2.4, BONE, 0.5)
    if f in (1, 2):                                                                  # breath
        for a, b in ((45, 20), (44, 23), (45, 25 + f)):
            c.dot(a, b + y, SNOW[3])


def drowned_queen(c, f):
    u = UP[f] - 1
    sea = hexramp("2a1048", "54286c", "84448c", "bc74a4", "ecb4c4")
    w = [wave(f, k * 1.1, 1.6) for k in range(6)]
    for k, (x0, x1, x2, t) in enumerate(((17, 6, 3, 0), (33, 42, 45, -0.8), (20, 12, 10, 0.2), (31, 37, 37, -0.5), (25, 24, 27, 0))):   # skirt of tentacles
        with part(c, 0.8) as l:
            pts = [(x0, 30 - u), (x1, 38), (x1 + w[k] * 0.5, 42.4), (x2 + w[k] * 0.4, 43.6 - (k < 2) * 3)]
            l.tube(pts, 5, 1.3, sea, tone=t)
            l.rect(x1 + 1, 38, 2, 1, sea[4])
            l.rect(x1 + 1 + w[k] * 0.3, 41, 1, 1, sea[4])
    hair = SEAWEED
    with part(c, 0.8) as l:                                                          # hair at the back
        l.tube([(17, 14 - u), (10, 22 - u), (9 + w[0] * 0.5, 32 - u), (6 + w[1] * 0.6, 37 - u)], 5.6, 1.8, hair, tone=0.3)
        l.tube([(31, 14 - u), (36, 22 - u), (35 + w[2] * 0.4, 30 - u)], 4, 1.4, hair, tone=-0.6)
    with part(c, 0.8) as l:
        l.shape([(15, 26 - u), (34, 26 - u), (37, 37 - u), (25, 34 - u), (12, 38 - u)], DEEP, dither=0.2)
        l.blob(25, 28 - u, 7, 6, DEEP, tone=0.2)
        for k, x in enumerate((15, 19, 23, 27, 31, 34)):                                # shell hem
            l.blob(x, 35 - u + (k in (0, 5)) * 1.6, 2, 1.5, BONE, tone=0.2)
        l.rect(20, 25 - u, 10, 2, GOLD[2])
        l.rect(24, 25 - u, 3, 3, rgba("f4f4f8"))
        l.dot(26, 27 - u, rgba("a8a8c0"))
    with part(c) as l:                                                               # trident arm
        l.rect(41, 13 - u, 1, 27, GOLD[3])
        l.rect(42, 13 - u, 1, 27, GOLD[1])
        l.stamp(37, 4 - u, ["g...g...g", "g...g...d", "g...g...d", "g...g...d", "gg..g..gd", ".ggggggd.", "...ggd...", "....g...."], {"g": GOLD[3], "d": GOLD[1]})
        l.tube([(31, 27 - u), (37, 29 - u), (41, 26 - u)], 2, 1.8, DROWN, tone=-0.2)
    with part(c, 0.8) as l:                                                          # bloated pale face
        l.blob(25, 16.6 - u, 9.4, 8.4, DROWN, p=2.5, tone=0.4)
        eye(l, 28, 15 - u, 4, 5, rgba("101c30"))
        l.dot(29, 16 - u, W)
        l.rect(20, 15 - u, 5, 5, rgba("101c30"))
        l.rect(21, 16 - u, 2, 2, W)
        l.rect(24, 22 - u, 6, 1 + (f % 2), rgba("3c1c48"))
        l.dot(25, 22 - u, W)
        for x, h in ((21, 3), (24, 1), (30, 4)):                                        # sea water from the eyes
            l.rect(x, 20 - u, 1, h, rgba("64b898"))
        l.blob(17.6, 21 - u, 1.5, 1.5, BONE)                                             # barnacles
        l.dot(17, 21 - u, INK)
        l.blob(32.4, 20 - u, 1.4, 1.4, BONE)
        l.dot(32, 20 - u, INK)
    with part(c, 0.8) as l:                                                          # hair in front
        l.shape([(15, 22 - u), (14, 12 - u), (19, 7 - u), (28, 7 - u), (34, 11 - u), (35, 17 - u), (30, 13 - u), (24, 11 - u), (20, 14 - u), (19, 24 - u), (17, 28 - u)], hair, tone=0.4)
        for a, b, d, e in ((17, 11, 16, 22), (21, 9, 18, 14), (26, 9, 32, 12)):
            l.line(a, b - u, d, e - u, hair[4])
    coral = hexramp("5c1838", "a0304c", "dc5c58", "f89878", "ffd4b0")
    coral_crown(c, 25, 9 - u, coral)
    with part(c) as l:                                                               # near hand
        l.tube([(18, 28 - u), (13, 31 - u), (15 + swing(f, 1), 27 - u)], 2, 1.8, DROWN, tone=0.3)
        l.blob(15 + swing(f, 1), 24.6 - u, 2.6, 2.6, hexramp("7a7a98", "a8a8c0", "d4d8e0", "f0f4f4", "ffffff"), tone=0.6)


def coral_crown(c, x, y, r, s=1.0):
    with part(c, 0.95) as l:
        for dx, dy, b in ((-7, -5, -1), (-3.4, -8, 1), (0.6, -6, 0), (4, -8, -1), (7.4, -5, 1)):
            l.tube([(x + dx * 0.8 * s, y), (x + dx * s, y + dy * s)], 1.2, 0.9, r, tone=0.3)
            if b:
                l.tube([(x + dx * 0.9 * s, y + dy * 0.5 * s), (x + (dx + b * 2) * s, y + dy * 0.8 * s)], 0.8, 0.7, r, tone=0.3)
        l.blob(x, y, 8.4 * s, 1.8, r)
        for k in (-5, 0, 5):
            l.dot(x + k * s, y - 0.5, W)


def colossus(c, f):
    u, s = UP[f] - 1, SQ[f]
    hot = (LAVA[2], LAVA[3], LAVA[4], LAVA[3])[f]

    def slab(l, pts, tone=0.0, cracks=()):
        l.shape(pts, ASH, tone=tone, dither=0.18)
        for q in cracks:
            polyline(l, q, LAVA[1])
            polyline(l, [(a, b - 1) for a, b in q], hot)

    for x, g, t in ((27, swing(f, -2), -0.8), (11, swing(f, 2), 0)):
        lift = 2 if (f == 1 and t) or (f == 3 and not t) else 0
        with part(c, 0.9) as l:
            slab(l, [(x + g, 35 - lift), (x + 10 + g, 35 - lift), (x + 11 + g, 45.9 - lift), (x - 1 + g, 45.9 - lift)], t, ([(x + 3 + g, 38 - lift), (x + 5 + g, 42 - lift), (x + 4 + g, 44 - lift)],))
    with part(c, 0.9) as l:                                                          # far arm
        slab(l, [(34, 17 - u), (42, 19 - u), (43, 28 - u), (36, 29 - u)], -1)
        slab(l, [(35, 28 - u), (44, 27 - u), (45.6, 39 - u), (36, 41 - u)], -0.8, ([(39, 31 - u), (41, 35 - u), (39, 38 - u)],))
    with part(c, 0.85) as l:                                                         # torso
        slab(l, [(8, 16 - u), (17, 11 - u), (32, 11 - u), (39, 17 - u), (37, 30 - u), (31, 39 - u), (14, 39 - u), (9, 29 - u)], 0.1)
        l.blob(23.6, 27 - u, 8 + s, 8, hexramp("2c0c14", "701c1c", "c83e20", "f88c30", "ffe48c"), tone=(0, 0.4, 0.9, 0.4)[f])   # furnace chest
        l.blob(23.6, 27 - u, 4, 4, LAVA, tone=2)
        for k, yy in enumerate((20, 25, 30)):                                           # stone ribs
            l.shape([(14, yy - u), (20, yy + 1 - u), (22, yy + 3 - u), (14, yy + 3 - u)], ASH, tone=0.4, dither=0)
            l.shape([(34, yy - u), (28, yy + 1 - u), (26, yy + 3 - u), (34, yy + 3 - u)], ASH, tone=-0.2, dither=0)
        for q in ([(11, 18 - u), (14, 20 - u), (12, 24 - u)], [(35, 19 - u), (33, 22 - u)], [(17, 37 - u), (20, 36 - u)]):
            polyline(l, q, hot)
    for x, h, t in ((11, 10, 0.3), (15, 6, 0), (36, 9, -0.6)):                           # chimneys on the shoulders
        with part(c, 0.9) as l:
            l.shape([(x - 3, 18 - u), (x - 2, 17 - h - u), (x + 2, 17 - h - u), (x + 3, 18 - u)], ASH, tone=t, dither=0.05)
            l.rect(x - 2, 17 - h - u, 4, 1, LAVA[3])
            l.rect(x - 2, 18 - h - u, 4, 1, LAVA[1])
    with part(c, 0.95) as l:                                                         # head sunk between the shoulders
        slab(l, [(17, 8 - u), (20, 3 - u), (30, 2.6 - u), (34, 8 - u), (34, 16 - u), (29, 19 - u), (19, 18 - u)], 0.4)
        l.shape([(17, 9 - u), (35, 9 - u), (34, 12 - u), (18, 11 - u)], ASH, tone=-0.8, dither=0)   # heavy brow
        for x, ww in ((21, 4), (29, 3)):
            l.rect(x, 11 - u, ww, 3, INK)
            l.rect(x + 1, 11 - u, 2, 2, LAVA[4])
            l.dot(x + 1, 12 - u, LAVA[3])
        l.rect(21, 15 - u, 11, 2, INK)
        for x in range(21, 32, 2):
            l.dot(x, 15 - u, hot)
            l.dot(x + 1, 16 - u, LAVA[1])
        polyline(l, [(25, 3 - u), (26, 6 - u), (24, 8 - u)], hot)
    with part(c, 0.9) as l:                                                          # near arm, knuckles on the floor
        d = swing(f, 1)
        slab(l, [(4, 18 - u), (12, 17 - u), (13, 28 - u), (4, 29 - u)], 0.3)
        slab(l, [(3, 28 - u), (13, 27 - u), (14 + d, 40 - u), (3 + d, 41 - u)], 0.4, ([(7, 30 - u), (6, 34 - u), (9, 37 - u)],))
        for k in (0, 4, 8):
            l.rect(3 + d + k, 39 - u, 1, 3, ASH[0])
    for k, (x, y0) in enumerate(((11, 5), (36, 6))):                                   # embers
        c.dot(x + wave(f, k), y0 - u - (f + k * 2) % 4 + 1, LAVA[3])


def forge_titan(c, f):
    u = UP[f] - 1
    rust, dark = hexramp("35191e", "64302a", "984c34", "c47c50", "e8b48a"), ramp("dark")

    def plate(l, x, y, w, h, r=IRON, t=0.0):
        l.shape([(x, y), (x + w, y), (x + w, y + h), (x, y + h)], r, tone=t, dither=0.05, round_=0.72)
        l.rect(x, y, w, 1, r[4 if t > -0.4 else 3])
        l.rect(x, y + h - 1, w, 1, r[1 if t > -0.4 else 0])
        rivets(l, [(x + 1, y + 2), (x + w - 3, y + 2)], r)

    for x, g, t in ((26, swing(f, -3), -0.9), (12, swing(f, 3), 0)):
        lift = 2 if (f == 1 and t) or (f == 3 and not t) else 0
        with part(c, 0.9) as l:
            l.rect(x + 3 + g / 2, 34, 4, 8, dark[2])
            l.rect(x + 3 + g / 2, 34, 1, 8, dark[4])
            plate(l, x - 1 + g, 39 - lift, 11, 7, IRON, t)
    for x, h, t in ((11, 7, 0), (16, 10, 0.2)):                                          # stacks with smoke
        for k in range(2):
            q = (f + k * 2) % 4
            c.blob(x - q * 0.6 - k, 12 - h - u - q * 0.7 + 1, 1.8 + q * 0.3, 1.5 + q * 0.2, ramp("stone"), tone=0.3)
        with part(c, 0.9) as l:
            plate(l, x - 2, 13 - h - u, 5, h + 4, rust, t)
            l.rect(x - 3, 13 - h - u, 7, 2, rust[3])
    with part(c, 0.9) as l:                                                          # far arm: a hammer
        l.tube([(36, 19 - u), (40, 24 - u), (40, 31 - u)], 2.4, 2.4, dark, tone=0.8)
        plate(l, 34, 30 - u + swing(f, 1), 11, 9, IRON, -0.5)
        l.rect(34, 36 - u + swing(f, 1), 11, 1, GOLD[2])
    with part(c, 0.9) as l:                                                          # boiler torso
        l.blob(23.6, 25 - u, 14.4, 12.4, IRON, p=3)
        l.rect(10, 15 - u, 27, 2, GOLD[2])
        l.rect(10, 15 - u, 14, 1, GOLD[4])
        l.rect(11, 36 - u, 25, 1, GOLD[1])
        rivets(l, [(12, 19 - u), (12, 24 - u), (12, 29 - u), (34, 19 - u), (34, 24 - u), (34, 29 - u)], IRON)
        l.blob(24, 27.4 - u, 9, 7.4, dark, p=3)                                          # furnace door
        l.rect(17, 22 - u, 14, 11, INK)
    flame(c, 24, 33 - u, 13, 12 + f % 2, f)
    with part(c, 0) as l:
        for x in (18, 22, 26, 30):
            l.rect(x, 22 - u, 1, 11, dark[2])
            l.rect(x, 22 - u, 1, 4, dark[4])
        l.rect(16, 21 - u, 16, 1, IRON[3])
        l.rect(16, 33 - u, 16, 1, IRON[1])
    with part(c, 0.95) as l:                                                         # helmet head with an anvil jaw
        l.blob(26, 10 - u, 9, 7.6, IRON, p=2.8, tone=0.3)
        l.rect(18, 8 - u, 17, 4, INK)
        for x, ww in ((21, 4), (29, 3)):
            l.rect(x, 9 - u, ww, 2, LAVA[3])
            l.rect(x + 1, 9 - u, 2, 1, LAVA[4])
        l.shape([(16, 13 - u), (38, 13 - u), (36, 17 - u), (32, 20 - u), (20, 20 - u), (17, 17 - u)], IRON, tone=-0.1, dither=0)
        l.rect(17, 13 - u, 20, 1, IRON[4])
        for x in range(20, 34, 3):
            l.rect(x, 15 - u, 1, 4, IRON[0])
        l.shape([(22, 3 - u), (24, 1 - u), (29, 1 - u), (31, 3 - u), (31, 7 - u), (22, 7 - u)], GOLD, dither=0)
        rivets(l, [(19, 5 - u), (33, 5 - u)], IRON)
    with part(c, 0.9) as l:                                                          # near arm: tongs
        d = swing(f, 1)
        l.blob(8.4, 19 - u, 6, 5, IRON, p=2.6, tone=0.3)
        l.rect(3, 21 - u, 11, 1, GOLD[3])
        l.tube([(7.6, 24 - u), (7 + d, 33 - u)], 2.6, 2.6, dark, tone=1)
        l.rect(5, 27 - u, 6, 1, GOLD[3])
        l.rect(5 + d, 31 - u, 6, 1, GOLD[2])
        l.tube([(6 + d, 34 - u), (3.4 + d, 38 - u), (5.6 + d, 42 - u)], 1.7, 1.3, IRON, tone=0.5)
        l.tube([(9 + d, 34 - u), (11.6 + d, 38 - u), (9.4 + d, 42 - u)], 1.7, 1.3, IRON)


# --------------------------------------------------------------- what becomes of them, acts 1-3

def warlord_wraith(c, f):
    """The armour lies in pieces; the rage inside it does not."""
    g = hexramp("12304c", "1e6474", "3caca0", "8ce8bc", "e8ffe4")
    b = (0, -1, 0, 1)[f]
    w = [wave(f, k * 1.2, 1.5) for k in range(5)]
    for x, y, t in ((6, 41, 0), (33, 41, -0.6)):                                         # empty boots
        boot(c, x, 45, WOOD, 9, 6, t)
        c.rect(x + 2, 40, 5, 1, INK)
    with part(c, 0.8) as l:                                                          # burst breastplate
        l.shape([(11, 45), (10, 37), (15, 34), (19, 39), (22, 35), (27, 40), (31, 34), (36, 37), (35, 45)], IRON, tone=-0.1, dither=0.05)
        l.rect(12, 43, 23, 2, WOOD[2])
        l.rect(22, 42, 4, 3, GOLD[3])
        l.line(17, 39, 15, 43, IRON[0])
        l.line(29, 39, 31, 42, IRON[0])
    with part(c, 0.5) as l:                                                          # ghost rising out of it
        l.tube([(23 + w[0] * 0.3, 42), (21 - w[1], 35), (23, 27 + b)], 3, 11, g, dither=0.3)
        l.blob(23, 25 + b, 13, 8, g, p=2.4, dither=0.25)
        for k, x in enumerate((15, 22, 29)):
            l.tube([(x, 31 + b), (x - 2 + w[k], 36 + b), (x + w[k + 1], 40 + b)], 2, 0.6, g, tone=-0.3)
        l.line(17, 21 + b, 22, 24 + b, g[1])
        l.line(30, 21 + b, 25, 24 + b, g[1])
        l.line(23, 25 + b, 23, 30 + b, g[1])
    with part(c, 0.7) as l:                                                          # ghost axe, raised
        axe(l, 40, 7 - b, g, g)
    for yy in range(36, 46):
        for x in range(38, 45):
            if (x + yy + f) % 2 or yy > 41:
                c.dot(x, yy, (0, 0, 0, 0))
    with part(c, 0.7) as l:
        l.tube([(34, 23 + b), (40, 27 + b), (41, 22 + b)], 3.6, 2.8, g, tone=-0.4)
    with part(c, 0.7) as l:                                                          # clawing hand
        l.tube([(11, 22 + b), (6, 26 + b), (6, 32 + b + w[2] * 0.5)], 3.8, 2.8, g, tone=0.3)
        for k in (0, 2, 5):
            l.tube([(4 + k, 33 + b + w[2] * 0.5), (3.4 + k * 1.2, 37 + b + w[2] * 0.5)], 1, 0.5, g, tone=0.6)
    for x, y, sx in ((10, 17, 0.2), (36, 16, -0.6)):                                   # pauldrons thrown up
        pauldron(c, x, y + b + w[3] * 0.5, 5.4, 3.6, sx)
    with part(c, 0.8) as l:
        l.blob(24.6, 15 + b, 8, 7.4, g, p=2.5, tone=0.5)
        l.blob(25.4, 19.6 + b, 8, 4.6 + f % 2 * 0.6, g, p=2.6, tone=0.5)
        l.rect(19, 18 + b, 13, 4 + f % 2, rgba("08182c"))
        spike(l, 19.6, 23 + b, 18.4, 16 + b, 3, g, 1.4)
        spike(l, 31.6, 23 + b, 33, 16 + b, 3, g, 1)
        for x in (22, 25, 28):
            l.rect(x, 18 + b, 1, 2, g[4])
        for x, ww in ((19, 5), (28, 4)):
            l.rect(x, 12 + b, ww, 4, rgba("08182c"))
            l.rect(x + 1, 13 + b, 2, 2, W)
            l.rect(x + 1, 16 + b, 1, 2, rgba("08182c"))
    with part(c, 0.9) as l:                                                          # cracked helmet, tilted and floating
        o = round(b * 1.5 - w[0] * 0.4)
        l.tube([(15, 8 + o), (9.6, 7.6 + o), (8, 3.4 + o)], 2.2, 0.8, BONE)
        l.tube([(30, 6 + o), (35, 4.4 + o)], 2.4, 1.6, BONE, tone=-0.3)                  # snapped horn
        l.blob(22.6, 9 + o, 8.6, 6.6, IRON, p=2.4, clip=lambda x, y: y < 11 + o - (x - 22) * 0.15)
        for x in range(13, 33):
            yy = 10 + o - (x - 22) * 0.15
            l.over_opaque(x, yy, GOLD[3 if x < 24 else 2])
        polyline(l, [(25, 3 + o), (23, 5 + o), (26, 7 + o), (24, 9 + o)], INK)
    for k in range(4):
        c.dot((14, 33, 29, 19)[k], 40 - (f * 2 + k * 3) % 9, g[4])


def rot_bloom(c, f):
    """The king's cap has split open into a flower with teeth. The crown never fell off."""
    s = (0, 1, 2, 1)[f]
    w = [wave(f, k * 1.1) for k in range(6)]
    for pts, t in (([(20, 40), (11, 39), (5, 43.6)], 0), ([(28, 40), (37, 39), (43, 43.6)], -0.8), ([(22, 41), (17, 44)], 0.2), ([(27, 41), (33, 44.4)], -0.5)):
        with part(c, 0.8) as l:
            l.tube(pts, 3.6, 1.2, STEM, tone=t)
    with part(c, 0.8) as l:                                                          # stem: the king's slack face
        l.shape([(16, 26), (32, 26), (34, 42), (29, 45), (19, 45), (14, 42)], STEM, tone=0.2)
        l.rect(18, 33, 4, 4, INK)
        l.rect(27, 33, 3, 4, INK)
        for x in (18, 27):
            l.line(x, 33, x + 2, 35, STEM[1])
            l.rect(x + 1, 37, 1, 3 + f % 2, ROTTEN[3])
        l.blob(24.6, 41, 3, 2 + f % 2 * 0.5, hexramp("120a12", "120a12", "2a1020", "2a1020", "3c1c2c"))
        l.rect(24, 42, 1, 3, ROTTEN[3])
        for x, y in ((16, 30), (31, 39), (16, 40), (30, 30)):
            l.blob(x, y, 1.8, 1.5, ROTTEN)
            l.dot(x, y - 1, ROTTEN[4])
    c0 = (24, 19)
    for k, (a, ln, t) in enumerate(((-2.62, 24, 0.3), (-0.52, 24, -0.6), (-1.95, 18, 0.2), (-1.2, 18, -0.3), (2.95, 22, 0.1), (0.2, 22, -0.9))):   # petals
        a += w[k] * 0.06
        ln += (1 if k % 2 else -0.6) * w[k]
        tip = (c0[0] + math.cos(a) * ln, c0[1] + math.sin(a) * ln * 0.95)
        n = (-math.sin(a), math.cos(a))
        mid = (c0[0] + math.cos(a) * ln * 0.62, c0[1] + math.sin(a) * ln * 0.6)
        with part(c, 0.9) as l:
            l.shape([(c0[0] + n[0] * 4, c0[1] + n[1] * 4), (mid[0] + n[0] * 7, mid[1] + n[1] * 6.4), (tip[0] + n[0] * 2.4, tip[1] + n[1] * 2), (tip[0] - n[0] * 2.4, tip[1] - n[1] * 2),
                     (mid[0] - n[0] * 7, mid[1] - n[1] * 6.4), (c0[0] - n[0] * 4, c0[1] - n[1] * 4)], SPORE, tone=t)
            l.line(*c0, *mid, SPORE[1])
            l.blob(mid[0] + math.cos(a) * 3 + n[0] * 2, mid[1] + math.sin(a) * 3 + n[1] * 2, 1.9, 1.5, STEM, tone=0.8)
            l.blob(mid[0] + math.cos(a) * 1 - n[0] * 3, mid[1] + math.sin(a) * 1 - n[1] * 3, 1.3, 1.1, ROTTEN, tone=0.8)
    with part(c, 0.95) as l:                                                         # the maw
        l.blob(24, 20, 9.4 + s * 0.3, 8 + s * 0.3, SPORE, tone=-0.8, p=2.2)
        l.blob(24, 20.4, 7.8 + s * 0.3, 6.6 + s * 0.3, hexramp("1a0614", "2c0a1c", "4c1028", "701c34", "701c34"), p=2.2, tone=-0.4)
        l.blob(24, 24, 4.6, 2.8, ROTTEN, tone=0.2)
        for k in range(12):
            a = k * math.pi / 6 + 0.2
            rx, ry = 7.6 + s * 0.3, 6.4 + s * 0.3
            x, y = 24 + math.cos(a) * rx, 20.4 + math.sin(a) * ry
            spike(l, x, y, 24 + math.cos(a) * (rx - 4.4), 20.4 + math.sin(a) * (ry - 3.8), 3, BONE, 0.7)
    with part(c, 0.95) as l:                                                         # crown, askew
        l.shape([(27, 10), (25.6, 3.6), (30, 6), (34, 2.4), (36, 7), (41, 5.6), (38.6, 12.6)], GOLD, dither=0.05)
        l.line(27, 9, 38, 12, GOLD[4])
        l.line(27, 10, 38, 13, GOLD[1])
        l.dot(30, 9, rgba("d8483a"))
        l.dot(35, 10, rgba("5cc2a0"))
    for k in range(5):                                                               # spores drifting up
        c.dot((5, 43, 12, 36, 20)[k] + w[k], (34, 30, 12, 34, 5)[k] - (f + k) % 4, ROTTEN[4])


def bone_colossus(c, f):
    """Everyone he ever buried, wearing his hat."""
    u = UP[f] - 1
    hat, coat = hexramp("120e18", "221c2c", "3a3244", "5c5064", "8c8090"), hexramp("141a26", "263240", "40525c", "687c7c", "a0ac9c")
    soul = rgba("c8f478")

    def small_skull(l, x, y, s=1.0, t=0.0):
        l.blob(x, y, 3.2 * s, 2.8 * s, BONE, tone=t)
        l.rect(x - 2, y + 2 * s, 4, 2, BONE[2 if t < 0 else 3])
        l.rect(round(x) - 2, round(y) - 1, 1 + (s > 0.9), 2, INK)
        l.rect(round(x) + 1, round(y) - 1, 1, 2, INK)
        l.dot(round(x) - 1, round(y) + 3 * s, BONE[0])

    for x, g, t in ((28, swing(f, -2), -0.9), (13, swing(f, 2), 0)):
        lift = 2 if (f == 1 and t) or (f == 3 and not t) else 0
        with part(c, 0.9) as l:
            l.tube([(x + 3, 33), (x + 3 + g, 41 - lift)], 2, 1.8, BONE, tone=t)
            l.blob(x + 3 + g * 0.5, 37 - lift * 0.5, 2.6, 2.2, BONE, tone=t)
            for k in (0, 3, 6):
                l.tube([(x + k * 0.8 + g, 42 - lift), (x - 1 + k * 1.3 + g, 44.6 - lift)], 1.5, 1.2, BONE, tone=t + 0.2)
    with part(c, 0.9) as l:                                                          # far arm
        l.tube([(35, 20 - u), (41, 26 - u), (41, 35 - u)], 2.6, 2.2, BONE, tone=-0.7)
        l.blob(41, 26 - u, 3, 2.8, BONE, tone=-0.6)
        for k in (-3, 0, 3):
            l.tube([(41 + k * 0.7, 37 - u), (41.4 + k, 42 - u)], 1.3, 0.8, BONE, tone=-0.3)
    with part(c, 0.85) as l:                                                         # coat scraps and ribcage
        l.shape([(9, 17 - u), (38, 17 - u), (40, 33 - u), (36, 30 - u), (34, 37 - u), (30, 32 - u), (18, 32 - u), (14, 38 - u), (12, 31 - u), (8, 35 - u)], coat, tone=-0.6)
        l.blob(24, 26 - u, 11.6, 9.6, hexramp("0c0a14", "0c0a14", "14121e", "1c1828", "241e34"), p=2.6)
        l.rect(23, 17 - u, 3, 19, BONE[1])
        for k in range(8):
            l.rect(22, 17 - u + k * 2.4, 5, 1, BONE[3])
        for k in range(4):
            y = 19 + k * 4 - u
            for m in (-1, 1):
                l.tube([(24.5 + m * 2, y), (24.5 + m * (9.6 - k * 0.6), y + 1), (24.5 + m * (10 - k), y + 3.4), (24.5 + m * 5, y + 3.6)], 1.2, 0.8, BONE, tone=0.2 if m < 0 else -0.7)
        l.blob(24, 25 - u, 2.6 + (f % 2) * 0.6, 2.6 + (f % 2) * 0.6, hexramp("4c8030", "7cb840", "c8f478", "f0ffc0", "ffffff"), tone=0.6)
    for x, y, q, t in ((19, 35, 0.9, 0), (28, 35, 1, -0.5), (39, 18, 1, -0.6), (34, 15.6, 0.9, -0.4)):
        with part(c, 0.9) as l:
            small_skull(l, x, y - u, q, t)
    with part(c, 0.9) as l:                                                          # the big skull
        l.rect(20, 18 - u, 14, 5 + f % 2, BONE[2])
        l.rect(20, 18 - u, 14, 1, BONE[3])
        l.blob(25.4, 12.6 - u, 10, 7.6, BONE, p=2.5, tone=0.3)
        for x, ww in ((20, 6), (30, 4)):
            l.rect(x, 11 - u, ww, 6, INK)
            l.dot(x, 11 - u, BONE[2])
            l.rect(x + 2, 13 - u, 2, 3, soul)
            l.dot(x + 2, 13 - u, W)
        l.rect(27, 17 - u, 2, 2, INK)
        for x in range(21, 34, 2):
            l.rect(x, 19 - u, 1, 3 + f % 2, BONE[0])
        l.rect(20, 20 - u, 14, 1, BONE[0])
        polyline(l, [(18, 12 - u), (17, 15 - u), (19, 17 - u)], BONE[1])
    with part(c, 0.95) as l:                                                         # that hat again
        l.blob(24, 8 - u, 10.6, 2.2, hat, tone=0.5)
        l.shape([(18, 7 - u), (17, 1.6 - u), (29, 1 - u), (31, 7 - u)], hat, tone=0.4)
        l.rect(18, 5 - u, 13, 2, RED[2])
        l.rect(18, 5 - u, 6, 1, RED[3])
    with part(c, 0.9) as l:                                                          # near arm ending in a fist of skulls
        d = swing(f, 1)
        l.tube([(10, 20 - u), (6, 27 - u), (7 + d, 35 - u)], 2.8, 2.4, BONE, tone=0.2)
        l.blob(6, 27 - u, 3, 2.8, BONE, tone=0.3)
    for x, y in ((4.6, 39), (11, 39.6), (8, 36.6)):
        with part(c, 0.9) as l:
            small_skull(l, x + swing(f, 1), y - u, 1, 0.1)
    with part(c, 0.9) as l:
        small_skull(l, 9.6, 18 - u, 1.15, 0.3)


def wyrm_lich(c, f):
    u = UP[f] - 1
    r, skin, soul = hexramp("2c2c48", "5c6480", "98a4ac", "d0d4c4", "f8f8e8"), hexramp("14204c", "24508c", "3c8cc0", "78c8e0", "d4f8f8"), rgba("70f0ff")
    w = [wave(f, k) for k in range(4)]
    for m, (rx, t) in enumerate(((30, -1.2), (21, -0.2))):                               # bare wing fingers with rags
        with part(c, 0.8) as l:
            el = (rx - 9, 7 - u + m)
            for tip in ((rx - 18, 5), (rx - 18, 14), (rx - 12, 20)):
                l.shape([el, (tip[0] + 2, tip[1] - u + 3), (tip[0] + 5, tip[1] - u + 9 + w[m]), (rx - 5, 17 - u)], skin, tone=t - 0.7, dither=0.3)
            for x, y in ((rx - 15, 12), (rx - 12, 17), (rx - 10, 12)):                  # holes
                l.ellipse(x, y - u, 1.5, 1.3, (0, 0, 0, 0))
            for tip in ((rx - 18, 5), (rx - 18, 14), (rx - 12, 21)):
                l.tube([el, (tip[0], tip[1] - u + w[m] * 0.5)], 1.2, 0.6, r, tone=t + 0.4)
            l.tube([(rx - 2, 24 - u), el], 1.8, 1.5, r, tone=t + 0.4)
    with part(c, 0.8) as l:                                                          # vertebrae tail
        for k in range(8):
            x, y = 17 - k * 1.9, 31 + k * 1.5 + w[k % 4] * 0.5 * (k / 7)
            l.blob(x, y - u * (1 - k / 8), 2.7 - k * 0.2, 2.4 - k * 0.18, r, tone=0.2)
            l.dot(x, y - 2.6 + k * 0.2, r[4])
    for x, g, t in ((31, swing(f, -2), -1), (17, swing(f, 2), -0.8), (34, swing(f, 2), 0.2), (21, swing(f, -2), 0.2)):   # legs
        lift = 2 if (f == 1 and g == 0 and t < 0) or (f == 3 and g == 0 and t > 0) else 0
        with part(c, 0.8) as l:
            l.tube([(x, 32 - u), (x - 2, 37 - lift), (x + g, 42 - lift)], 1.9, 1.4, r, tone=t)
            for k in (-1, 1, 3):
                l.tube([(x + g + k * 0.6, 43 - lift), (x + g + k * 1.2 + 0.5, 44.6 - lift)], 1, 0.7, r, tone=t + 0.4)
    with part(c, 0.8) as l:                                                          # ribs around a caged soul
        l.blob(25, 30 - u, 8.6, 6.4, hexramp("0c0e20", "0c0e20", "141832", "1c2444", "243058"), p=2.4)
        l.blob(26, 30.6 - u, 2.6 + f % 2 * 0.6, 2.6 + f % 2 * 0.6, hexramp("2060a0", "38b0e0", "70f0ff", "d0ffff", "ffffff"), tone=0.6)
        l.tube([(14, 27 - u), (22, 23.6 - u), (33, 25 - u)], 2.2, 2.2, r, tone=0.3)
        for k, x in enumerate((17, 21, 25, 29, 33)):
            l.tube([(x, 26 - u), (x - 1, 31 - u), (x + 1.6, 35.4 - u)], 1.1, 0.8, r, tone=0.2 - k * 0.15)
            spike(l, x - 1, 24 - u, x - 2.6, 19.6 - u, 2.4, r, 0.5)
    with part(c, 0.8) as l:
        for k in range(4):
            l.blob(33 + k * 0.6, 25 - k * 3 - u, 3, 2.4, r, tone=0.1)
    with part(c, 0.9) as l:                                                          # skull, same jaw as the living wyrm
        for dx, yy, t in ((-9, 7, 0.4), (-6, 3.4, 0)):
            l.tube([(31, 9 - u), (28, 7 - u), (31 + dx - 1, yy - u)], 1.9, 0.6, ramp("ice"), tone=t)
        l.blob(33, 13 - u, 7.4, 6.4, r, p=2.4, tone=0.4)
        l.shape([(35, 9 - u), (44, 13 - u), (45.4, 17 - u), (40, 19 - u), (33, 18 - u)], r, tone=0.6)
        l.shape([(31, 19 - u), (43, 21 - u), (41, 24 - u + f % 2), (32, 23 - u)], r, tone=-0.3)
        l.rect(33, 18 - u, 11, 2, INK)
        for x in (34, 37, 40, 43):
            spike(l, x, 18 - u, x + 0.4, 21.4 - u, 2, SNOW, 1)
        for x in (35, 38, 41):
            l.dot(x, 20 - u, W)
        l.rect(42, 14 - u, 2, 1, INK)
        l.blob(34, 12.4 - u, 2.9, 3, hexramp("120a12", "120a12", "120a12", "120a12", "120a12"))
        l.rect(33, 11 - u, 3, 3, soul)
        l.rect(34, 11 - u, 1, 2, W)
        polyline(l, [(38, 10 - u), (37, 12 - u), (39, 14 - u)], r[1])
        for a, b in ((27, 14), (28, 18)):
            spike(l, a + 1.6, b - u, a - 3, b - u + 2, 2.6, r, 0.3)
    for k in range(3):                                                               # cold fire from the socket
        c.dot(33 - (f + k) % 3, 9 - u - k * 2 - f % 2, soul)
    c.rect(32, 8 - u, 2, 2, soul)


def kraken(c, f):
    u = (0, 1, 2, 1)[f]
    r = hexramp("2a1048", "54286c", "84448c", "bc74a4", "ecb4c4")
    coral = hexramp("5c1838", "a0304c", "dc5c58", "f89878", "ffd4b0")
    w = [wave(f, k * 1.3, 1.8) for k in range(8)]

    def arm(pts, a, b, t, dots=True):
        with part(c, 0.85) as l:
            l.tube(pts, a, b, r, tone=t)
            if dots:
                for p, q in zip(pts, pts[1:]):
                    for z in (0.3, 0.7):
                        l.over_opaque(p[0] + (q[0] - p[0]) * z + 1, p[1] + (q[1] - p[1]) * z + 1, r[4] if t > -0.5 else r[3])

    arm([(34, 30), (42, 25 + w[0] * 0.5), (43, 16 + w[1] * 0.5), (38.6 + w[2] * 0.5, 12)], 3.6, 1.1, -0.8)
    arm([(13, 30), (5, 26 + w[3] * 0.5), (4, 17 + w[4] * 0.5), (8.6 + w[5] * 0.5, 13)], 3.6, 1.1, 0)
    arm([(31, 34), (40, 37), (44, 42 + w[1] * 0.4)], 3.8, 1.4, -1)
    with part(c, 0.8) as l:                                                          # mantle
        l.blob(23.6, 20 - u * 0.5, 14, 11.6 + u * 0.4, r, p=2.2, tone=-0.3)
        l.blob(24.4, 29, 13, 8, r, p=2.5, tone=0.2)
        for x, y, q in ((14, 13, 1.8), (18, 9, 1.4), (31, 10, 1.8), (12, 18, 1.2), (34, 16, 1.4), (27, 7, 1.2)):
            l.ellipse(x, y - u * 0.5, q, q * 0.8, r[1 if x > 24 else 2])
        for x in (19, 24, 29):
            l.line(x, 13 - u * 0.5, 24 + (x - 24) * 1.6, 17 - u * 0.5, r[1 if x > 20 else 2])
    for x, q, ww in ((17.6, 5.4, 4), (31.6, 4.6, 3)):                                    # plate eyes
        with part(c, 0.95) as l:
            l.blob(x, 24, q, q, hexramp("6c3c1c", "c08024", "f0c83c", "fcf088", "ffffe0"), tone=0.2)
            l.rect(x - 2.6 + 1, 23, ww + 1, 3, INK)                                        # goat pupils
            l.rect(x - 1.6, 22, ww - 1, 5, INK)
            l.rect(x - 1.6, 22, 1, 2, W)
            l.blob(x, 19.6, q + 0.6, 2, r, tone=0.2)
    with part(c, 0.9) as l:                                                          # beak
        l.shape([(21, 29), (29, 29), (28, 33), (25, 37 + f % 2), (22, 33)], hexramp("1a1420", "3c3038", "6c5850", "a8906c", "e4d0a0"))
        l.line(22, 33, 28, 33, INK)
    arm([(16, 34), (8, 37 + w[2] * 0.3), (3.6, 43)], 4, 1.4, 0.2)
    arm([(20, 36), (16, 41), (10 + w[6] * 0.5, 44)], 3.8, 1.4, 0.3)
    arm([(30, 36), (33, 41), (38 + w[7] * 0.4, 44)], 3.6, 1.4, -0.5)
    arm([(25, 38), (25, 42), (21 + w[0] * 0.5, 44)], 3.4, 1.6, 0)
    coral_crown(c, 23.6, 10 - round(u * 0.5), coral, 0.8)
    c.rect(38 + w[2] * 0.5, 4, 1, 7, GOLD[3])                                          # it kept the trident, as a fork
    c.rect(35 + w[2] * 0.5, 5, 7, 1, GOLD[3])
    for k in (35, 38, 41):
        c.rect(k + w[2] * 0.5, 2, 1, 4, GOLD[3 if k < 40 else 2])
    c.rect(38 + w[2] * 0.5, 11, 1, 6, GOLD[2])


def colossus_core(c, f):
    """Just the furnace, running on two lava legs, dragging bits of its old body along."""
    u = (0, 3, 0, 3)[f]
    b = (1, 0, 1, 0)[f]
    hot = hexramp("7a1c1c", "d0401e", "f88a2c", "ffd058", "fffcd0")
    for x, d, t in ((29, -swing(f, 6), -1), (19, swing(f, 6), 0)):                        # legs
        lift = 3 if (f == 1 and t) or (f == 3 and not t) else 0
        with part(c, 0.8) as l:
            l.tube([(x, 33 - u), (x + d * 0.3 + 2, 38 - u * 0.5 - lift), (x + d, 42.6 - lift)], 2.8, 2, LAVA, tone=t - 0.4)
            l.blob(x + d + 1.6, 43.4 - lift, 4, 2.4, ASH, tone=t + 0.4)
    for x, y, q, k in ((7, 20, 3.4, 0), (41, 30, 3, 1), (8, 33, 2.4, 2), (40, 12, 3.4, 3), (13, 8, 2.6, 4)):   # orbiting rubble
        with part(c, 0.9) as l:
            y += wave(f, k * 1.4, 1.6)
            l.shape([(x - q, y - q * 0.3), (x - q * 0.2, y - q), (x + q, y - q * 0.4), (x + q * 0.7, y + q), (x - q * 0.7, y + q * 0.8)], ASH, tone=0.4)
            l.dot(x, y, LAVA[3])
            l.dot(x + 1, y + 1, LAVA[2])
    for k, (x, h) in enumerate(((16, 9), (23, 13), (30, 9))):
        flame(c, x, 15 - u, 10, h, f, LAVA, -0.6, k)
    with part(c, 0.8) as l:
        l.blob(24, 24 - u + b, 14.4 + b * 0.8, 13 - b * 0.8, hot, p=2.2, dither=0.3)
    with part(c, 0.95) as l:                                                         # broken shell still clinging on
        y = -u + b
        l.shape([(9, 22 + y), (11, 14 + y), (17, 10 + y), (20, 13 + y), (17, 17 + y), (18, 21 + y), (13, 24 + y), (14, 29 + y), (10, 29 + y)], ASH, tone=0.3)
        l.shape([(31, 11 + y), (36, 15 + y), (39, 22 + y), (37, 30 + y), (34, 27 + y), (35, 22 + y), (32, 18 + y)], ASH, tone=-0.4)
        l.shape([(14, 33 + y), (20, 31 + y), (25, 34 + y), (31, 32 + y), (33, 34 + y), (28, 38 + y), (19, 38 + y)], ASH, tone=-0.2)
        polyline(l, [(12, 20 + y), (14, 17 + y), (17, 15 + y)], LAVA[2])
    y = -u + b
    for x, ww in ((20, 5), (29, 4)):                                                   # wide, panicked eyes
        c.rect(x, 18 + y, ww, 7, INK)
        c.dot(x, 18 + y, hot[4])
        c.dot(x + ww - 1, 18 + y, hot[3])
        c.rect(x + 1, 19 + y, 2, 2, W)
        c.dot(x + ww - 2, 23 + y, LAVA[2])
    c.blob(27, 29 + y, 3.6, 2.4 + (f % 2) * 0.8, hexramp("3a0d18", "3a0d18", "5a1620", "5a1620", "7a1c1c"))
    c.rect(25, 27 + y, 5, 1, hot[4])
    for k in range(5):
        c.dot(6 - (f + k) % 3 + k * 3, (26, 14, 38, 30, 5)[k] + (f * k) % 3, LAVA[3])


def cinder_god(c, f):
    """Furnace prayers answered: an iron mask, a halo of coals and a body made of fire."""
    b = (0, -1, 0, 1)[f]
    iron = hexramp("1c1218", "3c2428", "6c4038", "a86c48", "ecb878")
    w = [wave(f, k * 1.1, 1.3) for k in range(8)]
    for m, t in ((1, -0.9), (-1, 0)):                                                   # wings of fire
        X = lambda v: 24 + m * v
        rise = (-3, 0, 3, 0)[f]
        with part(c, 0.7) as l:
            tips = [(20, 6 + rise), (21.4, 13 + rise), (20, 20 + rise * 0.6), (17, 27 + rise * 0.3), (13, 32)]
            pts = [(X(5), 18 + b), (X(12), 9 + rise * 0.8)]
            for k, (a, y) in enumerate(tips):
                pts += [(X(a), y + w[k] * 0.4), (X(a - 5), y + 4.4)]
            l.shape(pts + [(X(6), 28 + b)], LAVA, tone=t - 1, dither=0)
            for k, (a, y) in enumerate(tips[:4]):
                l.line(X(7), 20 + b + k * 2, X(a - 4), y + 1, LAVA[4 if m < 0 else 3])
                l.line(X(7), 21 + b + k * 2, X(a - 3), y + 2, LAVA[3 if m < 0 else 2])
                l.line(X(8), 21 + b + k * 2, X(a - 5), y + 3, LAVA[1])
    for k in range(10):                                                              # halo of coals
        a = k * math.pi / 5 + f * math.pi / 20
        x, y = 24.5 + math.cos(a) * 12.6, 13.5 + b + math.sin(a) * 10.6
        with part(c, 0.6) as l:
            l.blob(x, y, 1.9, 1.9, LAVA if k % 2 else iron, tone=0.6)
    with part(c, 0.7) as l:                                                          # robe of flame
        l.shape([(15, 20 + b), (34, 20 + b), (36, 30 + b), (33 + w[0], 37), (30, 34 + b), (28 + w[1], 43), (25, 38 + b), (22 + w[2], 45), (20, 37 + b), (16 + w[3], 41), (16, 34 + b), (11 + w[4], 37), (13, 28 + b)],
                LAVA, tone=-1.1, dither=0.15)
        l.shape([(20, 22 + b), (29, 22 + b), (30, 30 + b), (26 + w[1], 37 + b), (23, 33 + b), (20 + w[2], 36 + b)], LAVA, tone=0.8, dither=0.1)
    with part(c, 0.9) as l:                                                          # iron collar with a furnace grate
        l.blob(24.5, 23 + b, 10.6, 4, iron, p=2.6, tone=0.3)
        for x in range(18, 32, 3):
            l.rect(x, 22 + b, 2, 3, INK)
            l.rect(x, 23 + b, 2, 1, LAVA[3])
    with part(c, 0.95) as l:                                                         # mask
        for x, h, t in ((17, 8, 0.4), (21, 11, 0.5), (25, 12.4, 0.3), (29, 11, 0), (33, 8, -0.3)):
            spike(l, x, 8 + b, x + (x - 25) * 0.35, max(2, 8 + b - h * 0.72), 4, GOLD, t)
        l.shape([(15, 7 + b), (34.6, 7 + b), (35, 15 + b), (31, 22 + b), (26, 25 + b), (21, 23 + b), (16, 16 + b)], GOLD, tone=-0.3)
        l.rect(15, 7 + b, 20, 2, iron[2])
        l.rect(15, 7 + b, 12, 1, iron[4])
        for x, ww in ((19, 5), (28, 4)):
            l.rect(x, 12 + b, ww, 3, INK)
            l.rect(x + 1, 12 + b, ww - 2, 2, rgba("fffbd8"))
            l.rect(x + 1, 15 + b, 1, 3 + (f % 2), LAVA[2])
            l.rect(x + 2, 15 + b, 1, 1, LAVA[3])
        l.line(18, 11 + b, 23, 12 + b, GOLD[0])
        l.line(28, 12 + b, 32, 11 + b, GOLD[0])
        l.rect(26, 12 + b, 1, 6, GOLD[4])
        l.rect(27, 12 + b, 1, 6, GOLD[1])
        l.rect(22, 20 + b, 8, 2, INK)
        for x in (23, 25, 27, 29):
            l.dot(x, 20 + b, LAVA[4])
            l.dot(x, 21 + b, LAVA[2])
    for k in range(6):
        c.dot((9, 39, 14, 35, 20, 30)[k], (44, 42, 43, 38, 44, 41)[k] - (f * 2 + k) % 6, LAVA[4 if k % 2 else 3])


def titan_engine(c, f):
    """The boiler got up and left the armour behind."""
    u = UP[f]
    dark, rust = ramp("dark"), hexramp("35191e", "64302a", "984c34", "c47c50", "e8b48a")
    for k, (x0, kx, ky, x1, t) in enumerate(((31, 41, 25, 43, -0.9), (17, 7, 25, 5, -0.7), (29, 37, 30, 37, 0), (19, 11, 30, 12, 0.3))):   # piston legs
        lift = 2.4 if (k + f) % 2 else 0
        with part(c, 0.85) as l:
            l.tube([(x0, 28 - u), (kx, ky - u - lift)], 2, 2, IRON, tone=t)
            l.tube([(kx, ky - u - lift), (x1, 41 - lift)], 1.4, 1.2, GOLD, tone=t)
            l.blob(kx, ky - u - lift, 2.7, 2.6, IRON, tone=t + 0.2)
            l.dot(kx - 1, ky - u - lift - 1, W if t > -0.5 else IRON[3])
            l.shape([(x1 - 3, 45), (x1 - 1.6, 41 - lift), (x1 + 1.6, 41 - lift), (x1 + 3, 45 - lift)], IRON, tone=t, dither=0)
    for x, h, t in ((13, 12, 0.2), (18, 15, 0.3), (31, 13, -0.6)):                        # exhausts spitting fire
        if (f + x) % 2:
            flame(c, x, 18 - h - u + 3, 4.4, 6, f)
        with part(c, 0.9) as l:
            l.shape([(x - 2, 18 - u), (x - 2, 20 - h - u), (x + 2, 20 - h - u), (x + 2, 18 - u)], rust, tone=t, dither=0)
            l.rect(x - 3, 20 - h - u, 6, 2, rust[3 if t > 0 else 2])
            l.rect(x - 3, 21 - h - u, 6, 1, rust[1])
    with part(c, 0.9) as l:                                                          # bare engine block
        l.blob(24, 25 - u, 13.4, 11, dark, p=3, tone=0.9)
        l.rect(12, 18 - u, 24, 2, GOLD[2])
        l.rect(12, 18 - u, 12, 1, GOLD[4])
        l.rect(13, 32 - u, 22, 2, GOLD[1])
        rivets(l, [(13, 22 - u), (13, 29 - u), (33, 22 - u), (33, 29 - u)], IRON)
    with part(c, 0.9) as l:                                                          # the turning core
        l.blob(24, 25.6 - u, 8.6, 8.2, GOLD, tone=-0.2)
        l.blob(24, 25.6 - u, 7, 6.6, hexramp("2c0c14", "701c1c", "c83e20", "f88c30", "f88c30"), tone=(-0.2, 0.3, 0.7, 0.3)[f])
        for k in range(6):
            a = k * math.pi / 3 + f * math.pi / 12
            for q in (0, 0.16, 0.32):
                l.line(24 + math.cos(a) * 2, 25 - u + math.sin(a) * 2, 23.5 + math.cos(a + q) * 6, 25 - u + math.sin(a + q) * 5.6, IRON[3 if q == 0 else 1])
        l.blob(24, 25.6 - u, 2.6, 2.6, LAVA, tone=2)
    with part(c, 0.95) as l:                                                         # gauges for eyes, on stalks
        l.tube([(22, 17 - u), (21, 13 - u)], 1.2, 1.2, IRON)
        l.tube([(29, 17 - u), (31, 14 - u)], 1.2, 1.2, IRON, tone=-0.5)
        for x, y, q, a in ((21.6, 10, 5, 2.4), (32, 11, 4.2, 0.6)):
            l.blob(x, y - u, q, q, GOLD, tone=0.2)
            l.blob(x, y - u, q - 1.3, q - 1.3, hexramp("a07058", "dcc8a8", "fcf4dc", "ffffff", "ffffff"))
            l.over_opaque(x + q - 3, y - u - 1, rgba("d8483a"))
            l.over_opaque(x + q - 3, y - u, rgba("d8483a"))
            a += (f % 2) * 0.5
            l.line(x - 0.5, y - u - 0.5, x - 0.5 + math.cos(a) * (q - 2), y - u - 0.5 + math.sin(a) * (q - 2), INK)
            l.rect(x - 1, y - u - 1, 2, 2, INK)
    with part(c, 0.9) as l:                                                          # the titan's old jaw, dangling by one bolt
        d = f % 2
        l.shape([(14, 35 - u + d), (33, 35 - u), (31, 39 - u), (28, 42 - u), (19, 42 - u + d), (16, 39 - u + d)], IRON, dither=0)
        for x in range(18, 31, 3):
            l.rect(x, 36 - u + d, 1, 4, IRON[0])
        l.rect(14, 35 - u + d, 10, 1, IRON[4])
    for k in range(3):
        c.dot((20, 25, 29)[k], 43 + (f + k) % 3, LAVA[3])


# ------------------------------------------------------------------------------- acts 4 and 5

MAW = hexramp("0e0a1c", "221640", "3e2868", "644494", "9c78c8")
GUM = hexramp("3a0c24", "74203c", "b03c54", "e07070", "fcb09c")
VOIDR = hexramp("08060e", "140e24", "281c44", "443068", "7c5ca8")
STAR = rgba("e8dcff")
HEART = hexramp("2c0818", "5c1226", "9c2436", "d04848", "f89078")
MARBLE = hexramp("4c4468", "8480a0", "c0bcc8", "ece4dc", "ffffff")


def teeth_ring(l, x, y, rx, ry, n, size, a0=0.0, r=BONE, tone=0.6):
    for k in range(n):
        a = a0 + k * 2 * math.pi / n
        spike(l, x + math.cos(a) * rx, y + math.sin(a) * ry, x + math.cos(a) * (rx - size), y + math.sin(a) * (ry - size), max(1.8, size * 0.75), r, tone)


def stray_eye(l, x, y, q, iris="8cd84c", look=0.35):
    l.blob(x, y, q, q, hexramp("7a4c6c", "bc8c98", "e8ccc4", "fcf0e4", "ffffff"))
    if q > 2:
        l.ellipse(x + q * look, y, q * 0.55, q * 0.6, rgba(iris))
    l.ellipse(x + q * look, y, max(0.8, q * 0.3), max(0.9, q * 0.42), INK)


def abyss_maw(c, f):
    s = (0, 1, 2, 1)[f]
    for k, (x, t) in enumerate(((35, -0.9), (27, -0.5), (17, 0), (9, 0.2))):             # too many little legs
        d = swing(f, 2, k * 1.5 if k % 2 else k)
        lift = 1.6 if (k + f) % 2 else 0
        with part(c, 0.8) as l:
            l.tube([(x, 36), (x + d * 0.4, 41 - lift), (x + d, 43.6 - lift)], 3, 2.2, MAW, tone=t)
            for q in (0, 2):
                l.dot(x + d + q, 45 - lift, W)
    for x, y, tx, ty in ((8, 14, 3, 6), (15, 7, 12, 1.6), (23, 6, 23, 1.6), (6, 22, 1.8, 18)):   # back spines
        spike(c, x + 2, y + 4, tx, ty, 6, MAW, 0.4)
    with part(c, 0.85) as l:
        l.blob(22, 24, 19.4 - s * 0.3, 17 + s * 0.4, MAW, p=2.3, dither=0.3)
        for x, y in ((7, 30), (11, 34), (15, 38), (5, 25), (12, 12)):
            l.rect(x, y, 2, 1, MAW[1])
            l.rect(x, y - 1, 2, 1, MAW[4])
    with part(c, 0.9) as l:                                                          # the mouth takes up most of it
        l.blob(29, 25.4, 15.4, 14 + s * 0.5, GUM, p=2.3, tone=0.2)
        l.blob(29.6, 25.4, 13, 11.8 + s * 0.5, hexramp("1c0414", "34081e", "5c1430", "8c2440", "8c2440"), p=2.3, tone=-0.2)
        teeth_ring(l, 29.4, 25.4, 13, 11.8 + s * 0.5, 16, 4.6, 0.1)
        l.blob(30, 25.6, 7.6, 6.6 + s * 0.3, hexramp("12030e", "1c0414", "34081e", "5c1430", "5c1430"), tone=-0.2)
        teeth_ring(l, 30, 25.6, 7.4, 6.4 + s * 0.3, 11, 2.8, f * 0.14, BONE, -0.2)
        l.ellipse(30.4, 25.6, 3.4, 3 + s * 0.2, rgba("050208"))
        l.dot(30, 25, MAW[4])                                                           # something looks back
        l.dot(32, 25, MAW[4])
    for k, (x, y, q) in enumerate(((11, 18, 4.2), (17, 9.4, 3.2), (6, 26, 2.4), (10, 27.6, 1.6), (25, 7.4, 2))):
        with part(c, 0.9) as l:
            if (f + k) % 6 == 5:
                l.blob(x, y, q, q * 0.8, MAW, tone=0.6)
                l.rect(x - q + 1, y, q * 2 - 2, 1, INK)
            else:
                stray_eye(l, x, y, q, "c080ff" if k % 2 else "f0c050")
    for x, y0 in ((24, 39), (33, 39)):                                                # drool
        c.rect(x, y0, 1, 2 + (f + x) % 3, rgba("b8e0d8"))


def maw_unbound(c, f):
    """Inside out: the gums are the skin now, the ribs are on the outside, and it found a longer tongue."""
    w = [wave(f, k * 1.0, 1.4) for k in range(8)]
    s = (0, 1, 2, 1)[f]
    with part(c, 0.85) as l:                                                          # worm body
        l.tube([(25, 22), (14, 27 + w[0] * 0.4), (10, 36), (18, 41), (29, 41 + w[1] * 0.2), (36, 38 + w[2] * 0.5), (43, 41 + w[3] * 0.5)], 10.4, 2, GUM, dither=0.25)
    for k, (x, y, a) in enumerate(((19, 33, 2.4), (13, 36, 2.8), (14, 41, 2.0), (21, 42, 1.6), (28, 43, 1.5), (35, 40, 1.4))):   # ribs like legs
        with part(c, 0.8) as l:
            l.tube([(x, y - 5), (x - 4 + k * 0.9, y - 1), (x - 3 + k * 0.8 + w[k] * 0.8, min(44.6, y + 4))], 1.3, 0.7, BONE, tone=0.1 - k * 0.12)
    for x, y in ((8, 29), (6, 36), (14, 28), (24, 39)):
        with part(c, 0.7) as l:
            l.blob(x, y, 1.9, 1.7, hexramp("7a3a34", "b86a48", "e0a860", "f4dc90", "fffbd0"), tone=0.4)
    for k in range(9):                                                               # teeth turned outwards like a mane
        a = math.pi * (0.42 + k * 0.145)
        x, y = 27 + math.cos(a) * 14, 19 - math.sin(a) * 11.6
        spike(c, x, y, 27 + math.cos(a) * 22, 19 - math.sin(a) * 17.4, 5, BONE, 0.5 - k * 0.04)
    for k, (a, t) in enumerate(((2.75, 0), (2.3, -0.2))):
        spike(c, 27 + math.cos(a) * 13, 19 + math.sin(a) * 11, 27 + math.cos(a) * 20, 19 + math.sin(a) * 17, 5, BONE, t)
    with part(c, 0.9) as l:
        l.blob(28, 19, 15.4, 13.4 + s * 0.4, GUM, p=2.3, dither=0.25)
        for a in (2.2, 2.7, 3.3, 3.9, 4.5):                                            # vein lines
            l.line(28 + math.cos(a) * 14, 19 + math.sin(a) * 12, 28 + math.cos(a) * 10.6, 19 + math.sin(a) * 9, GUM[1])
        l.blob(31, 19.6, 10.8, 9.8 + s * 0.4, hexramp("0e0a1c", "160f2c", "221640", "3e2868", "3e2868"), p=2.2, tone=-0.2)
        teeth_ring(l, 31, 19.6, 10.8, 9.8 + s * 0.4, 13, 3.6, 0.2 + f * 0.1)
        for x, y in ((28, 17), (34, 15), (27, 22), (36, 20)):                            # eyes are inside now
            stray_eye(l, x, y, 1.9 if y != 17 else 2.6, "f0c050", 0.2)
    with part(c, 0.9) as l:                                                          # tongue
        pts = [(32, 23), (37, 28), (36 + w[4], 34), (41 + w[5], 37 - abs(w[5]) * 0.5), (43, 32 + w[6])]
        l.tube(pts, 3, 1.4, hexramp("481a40", "84305e", "c25080", "ec86a0", "fcc6c8"), tone=0.3)
        polyline(l, pts[:3], ramp("pink")[1])
    for k, (x, y, q) in enumerate(((17, 12, 2.6), (19, 24, 2))):
        with part(c, 0.9) as l:
            stray_eye(l, x, y, q, "c080ff")


def void_king(c, f):
    b = (2, 1, 1, 2)[f]
    w = [wave(f, k * 1.1, 1.6) for k in range(8)]
    with part(c, 0.4) as l:                                                          # cloak of night
        l.shape([(16, 18 + b), (33, 18 + b), (38, 28 + b), (42 + w[0], 41), (37, 38), (34 + w[1], 45), (29, 39), (24 + w[2], 45.6), (20, 39), (14 + w[3], 45), (12, 38), (5 + w[4], 42), (10, 28 + b)], VOIDR, tone=-0.1, dither=0.35)
        for k, (x, y) in enumerate(((13, 33), (18, 27), (22, 35), (28, 30), (34, 33), (31, 38), (16, 39), (37, 39), (25, 25), (11, 38))):
            if l.get(x, y)[3]:
                l.dot(x, y, STAR if (k + f) % 4 else rgba("a478e0"))
                if k % 4 == 0 and (k + f) % 4:
                    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                        l.over_opaque(x + dx, y + dy, VOIDR[4])
        l.line(24, 22 + b, 23, 38, VOIDR[0])
    with part(c, 0.9) as l:                                                          # torn ermine collar
        for k, x in enumerate((12, 16, 20, 24, 28, 32, 36)):
            l.blob(x, 20.6 + b - (abs(x - 24) > 9) * 1.4, 3, 2.8, MARBLE, tone=0.2 - k * 0.14)
            l.rect(x, 21 + b, 1, 2, INK)
        l.blob(25, 23.4 + b, 2.2, 2.2, hexramp("22143e", "6e3c9c", "a468cc", "dca8f0", "ffffff"), tone=0.6)
    with part(c, 0.9) as l:                                                          # faceless head
        l.blob(25, 13.6 + b, 8.8, 7.8, VOIDR, p=2.4, tone=0.5, dither=0.25)
        for x, ww, h in ((20, 4, 5), (28, 3, 5)):
            l.rect(x, 11 + b, ww, h, W)
            l.rect(x, 11 + b, ww, 1, rgba("c8b0f0"))
            l.rect(x + ww - 1, 11 + b + h - 1, 1, 1, rgba("c8b0f0"))
        l.rect(21 + (f > 1), 13 + b, 2, 2, VOIDR[1])
        l.rect(29, 13 + b, 1, 2, VOIDR[1])
        polyline(l, [(20, 18 + b), (23, 19 + b), (27, 19 + b), (31, 17 + b)], W)          # a thin smile
        l.rect(24, 12 + b, 2, 1, VOIDR[4])
    with part(c, 1) as l:                                                            # paper party crown, ironically
        o = b - (f in (1, 2))
        l.shape([(17, 8 + o), (15.4, 2.4 + o), (19.6, 5.4 + o), (24.6, 1.6 + o), (29, 5.4 + o), (33.4, 2.4 + o), (33, 9 + o)], GOLD, dither=0, tone=0.1)
        l.line(17, 7 + o, 32, 7 + o, GOLD[4])
        l.line(17, 8 + o, 32, 8 + o, GOLD[1])
        for x, k in ((19, "c43c30"), (24, "6ac0e8"), (29, "9ccc3e")):
            l.rect(x, 6 + o, 2, 1, rgba(k))
    for m, x, y, t in ((1, 40, 27, -0.1), (-1, 7, 29, 0.6)):                              # floating hands
        y += round(wave(f, m, 1.4))
        with part(c, 0.9) as l:
            l.blob(x, y, 3.4, 3, VOIDR, tone=t + 0.6)
            for k in range(3):
                l.tube([(x - 2 + k * 2, y - 1), (x - 3.2 + k * 3, y - 5)], 1.1, 0.7, VOIDR, tone=t + 1)
            l.tube([(x - m * 2, y + 1), (x - m * 4.4, y - 1)], 1, 0.7, VOIDR, tone=t + 1)
        if m > 0:                                                                     # holding a small captured star
            for r0, col in ((2, rgba("6e3c9c")), (1, rgba("e8b0ff"))):
                c.ellipse(x, y - 9, r0 + (f % 2) * 0.6, r0 + (f % 2) * 0.6, col)
            c.dot(x, y - 10, W)


def archbishop(c, f):
    u = UP[f] - 1
    robe, skin = RED, hexramp("4c3c4c", "8c7474", "c8ac98", "ecd8bc", "fff6e0")
    w = wave(f)
    with part(c, 0.8) as l:                                                          # wide robe
        l.shape([(16, 22 - u), (33, 22 - u), (37, 33 - u), (41, 45.6), (6, 45.6), (11, 33 - u)], MARBLE, dither=0.15)
        l.rect(7, 43, 34, 2, GOLD[2])
        l.rect(7, 43, 16, 1, GOLD[4])
        for x0, x1 in ((14, 11), (19, 18), (32, 35)):
            l.line(x0, 32, x1, 42, MARBLE[1])
        l.shape([(21, 24 - u), (29, 24 - u), (30, 45 - 2), (20, 45 - 2)], robe, tone=0.1)                # stole
        l.rect(20, 27, 1, 16, GOLD[3])
        l.rect(29, 27, 1, 16, GOLD[2])
        l.rect(24, 30, 2, 9, GOLD[3])
        l.rect(22, 32, 6, 2, GOLD[3])
        for x in (15, 23, 31):
            l.rect(x + (f % 2), 45, 4, 1, RED[1])
    with part(c, 0.8) as l:                                                          # mozzetta
        l.shape([(13, 24 - u), (19, 20 - u), (31, 20 - u), (36, 24 - u), (38, 31 - u), (25, 34 - u), (10, 31 - u)], robe, dither=0.1)
        l.line(11, 31 - u, 24, 33 - u, GOLD[3])
        l.line(25, 33 - u, 37, 31 - u, GOLD[2])
    with part(c, 1) as l:                                                            # crozier with an eye in the curl
        l.rect(41, 14 - u, 2, 31 + u, GOLD[2])
        l.rect(41, 14 - u, 1, 31 + u, GOLD[4])
        l.tube([(42, 15 - u), (44, 10 - u), (41, 5 - u), (36, 5.4 - u), (35, 9.6 - u), (38, 11.6 - u)], 1.4, 1, GOLD, tone=0.2)
        stray_eye(l, 39.4, 8.6 - u, 2, "d8483a", 0.1)
    with part(c, 0.9) as l:
        l.tube([(34, 26 - u), (39, 29 - u), (41, 27 - u)], 2.8, 2.4, MARBLE, tone=-0.5)
        l.blob(42, 27 - u, 2.4, 2, skin, tone=-0.2)
    with part(c, 0.8) as l:                                                          # swinging censer
        l.tube([(15, 26 - u), (9, 30 - u), (9, 33 - u)], 3, 2.6, MARBLE, tone=0.3)
        l.blob(9, 34 - u, 2.2, 1.8, skin)
        x = 8 + w * 2
        l.line(9, 35 - u, x, 39 - u, GOLD[1])
        l.blob(x, 40.6 - u, 3, 2.6, GOLD)
        l.rect(x - 1, 40 - u, 3, 1, LAVA[2])
        for k in range(3):
            l.dot(x - 2 - k + w, 37 - u - k * 2 - f % 2, MARBLE[2])
    with part(c, 0.9) as l:                                                          # old, kind, wrong face
        l.blob(25.4, 18 + 2 - u, 8, 6.4, skin, p=2.5, tone=0.4)
        l.rect(20, 16 + 2 - u, 4, 4, INK)
        l.rect(28, 16 + 2 - u, 3, 4, INK)
        l.dot(21, 17 + 2 - u, GOLD[4])
        l.dot(29, 17 + 2 - u, GOLD[4])
        for x, h in ((20, 4), (22, 2), (28, 3), (30, 4)):                                # gold tears
            l.rect(x, 20 + 2 - u, 1, h, GOLD[3])
        l.rect(22, 23 + 2 - u, 7, 1, RED[0])
        for x in (23, 25, 27):
            l.dot(x, 23 + 2 - u, W)
        l.line(18, 19 + 2 - u, 19, 21 + 2 - u, skin[1])
    with part(c, 0.95) as l:                                                         # mitre, taller than it needs to be
        l.shape([(15.6, 16.6 - u), (14.6, 9 - u), (19, 5 - u), (25.4, 0.8 - u), (32, 5 - u), (36, 9 - u), (35, 16.6 - u)], MARBLE, tone=0.1, dither=0.1)
        l.line(25, 2 - u, 18, 6 - u, GOLD[4])
        l.line(18, 6 - u, 15, 9 - u, GOLD[3])
        l.line(26, 2 - u, 33, 6 - u, GOLD[2])
        l.line(33, 6 - u, 35, 9 - u, GOLD[2])
        l.rect(16, 12 + 2 - u, 19, 3, GOLD[2])
        l.rect(16, 12 + 2 - u, 11, 1, GOLD[4])
        l.rect(24, 3 - u, 3, 11, GOLD[3])
        l.rect(26, 3 - u, 1, 11, GOLD[2])
        l.blob(25.4, 7.4 + 2 - u, 3, 2.6, hexramp("fff8e8", "fff8e8", "fff8e8", "ffffff", "ffffff"))  # its eye is open
        l.rect(25, 6 + 2 - u, 2, 3, RED[2])
        l.dot(25, 7 + 2 - u, INK)
        for x in (18, 22, 28, 32):
            l.rect(x, 13 + 2 - u, 1, 1, RED[2])


def seraph(c, f):
    """Be not afraid."""
    b = (0, -1, 0, 1)[f]
    fl = (-3, 0, 3, 0)[f]
    plume = hexramp("6c4c74", "b08c9c", "e8ccb8", "fcf0d8", "ffffff")

    def wing(x0, y0, ang, ln, width, t, m, eyes):
        with part(c, 0.85) as l:
            tips = []
            for k in range(5):
                a = ang + (k - 1) * 0.2
                q = ln * (1, 1.02, 0.94, 0.8, 0.62)[k]
                tips.append((x0 + m * math.cos(a) * q, y0 + math.sin(a) * q))
            for k in (4, 3, 2, 1, 0):
                l.tube([(x0, y0), tips[k]], width, 1.5, plume, tone=t - k * 0.3, dither=0.05)
                l.line(x0 + (tips[k][0] - x0) * 0.4, y0 + (tips[k][1] - y0) * 0.4 + 1, tips[k][0], tips[k][1] + 1, plume[1])
                l.dot(*tips[k], GOLD[3])
            for q, size in eyes:
                a = ang + 0.12
                ex, ey = x0 + m * math.cos(a) * ln * q, y0 + math.sin(a) * ln * q
                stray_eye(l, ex, ey, size, "5494c8", 0.2)

    r = fl * 0.05
    for m, t in ((1, -1), (-1, 0)):
        x = 24.5 + m * 4
        wing(x, 30 + b, 0.95 - r, 17, 3.4, t - 0.4, m, ((0.6, 1.5),))
        wing(x, 22 + b, 0.1 + r * 1.6, 19, 3.8, t - 0.2, m, ((0.55, 1.9),))
        wing(x, 16 + b, -0.82 + r * 2, 19, 3.8, t, m, ((0.6, 2.1),))
    for k in range(14):                                                              # burning wheel behind the face
        a = k * math.pi / 7 + f * math.pi / 28
        x, y = 24.5 + math.cos(a) * 11.4, 22 + b + math.sin(a) * 11.4
        l = c
        l.rect(round(x) - 1, round(y) - 1, 2, 2, GOLD[4 if k % 2 else 3])
    with part(c, 0.9) as l:                                                          # body: robe ending in a flame
        l.shape([(18, 27 + b), (31, 27 + b), (30, 36 + b), (27, 41 + b), (24.5, 45.8), (22, 41 + b), (19, 36 + b)], LAVA, tone=-0.6, dither=0.1)
        l.shape([(21, 28 + b), (28, 28 + b), (25, 40 + b)], LAVA, tone=0.8, dither=0)
    with part(c, 0.95) as l:                                                         # porcelain face split by one huge eye
        l.blob(24.6, 21 + b, 8.6, 9.2, plume, p=2.3, tone=0.4)
        l.blob(25, 20 + b, 6.4, 4.8, hexramp("7a4c6c", "bc8c98", "e8ccc4", "fcf0e4", "ffffff"), tone=0.4)
        for x in range(18, 33, 2):                                                     # lashes
            l.over_opaque(x, 14.4 + b + abs(x - 25) * 0.3, GOLD[1])
        l.line(19, 20 + b, 21, 19 + b, rgba("d05058"))
        l.line(29, 22 + b, 31, 21 + b, rgba("d05058"))
        l.blob(26, 20 + b, 3.9, 4.2, hexramp("1a3a7a", "2c6cb4", "4ca4dc", "9ce0f4", "e0ffff"), tone=-0.2)
        l.ellipse(26.3, 20 + b, 1.6, 2.8, INK)
        l.rect(24, 17 + b, 2, 2, W)
        l.rect(22, 26 + b, 6, 1, rgba("a06070"))                                        # sealed lips
        for x in (23, 25, 27):
            l.rect(x, 25 + b, 1, 3, GOLD[2])
        polyline(l, [(19, 24 + b), (20, 26 + b), (19, 28 + b)], plume[1])
    for x, h in ((19, 3), (22, 5), (25, 6), (28, 5), (31, 3)):                             # crown of fire
        c.line(x, 11 + b, x + (x - 25) * 0.2, 11 + b - h, GOLD[3])
        c.dot(x + (x - 25) * 0.2, 11 + b - h, W)


def vessels(c, w, beat, r=HEART, y=0):
    """Arteries on top of a heart."""
    for pts, a, b, rr, t in (([(28, 16), (31, 9), (37, 7), (40, 10)], 3.6, 3, ramp("blue"), 0), ([(20, 15), (18, 8), (12, 6), (8, 9)], 3.8, 3, r, 0.4),
                             ([(24, 14), (25, 5 - beat * 0.3)], 4, 3.4, r, 0.2)):
        with part(c, 0.9) as l:
            l.tube([(p, q + y) for p, q in pts], a, b, rr, tone=t)
    for x, yy, q, e in ((8, 10, 2.2, 1.6), (40, 11, 2.2, 1.6), (25, 4 - beat * 0.3, 2.6, 1.4)):
        c.ellipse(x, yy + y, q, e, rgba("1c0410"))


def heart_body(c, x, y, rx, ry, r, tone=0.0, seam=0.9, dither=0.22):
    with part(c, seam) as l:
        l.shape([(x - rx, y - ry * 0.3), (x - rx * 0.86, y - ry * 0.75), (x - rx * 0.4, y - ry), (x + rx * 0.1, y - ry * 0.82), (x + rx * 0.55, y - ry * 0.96), (x + rx * 0.93, y - ry * 0.6),
                 (x + rx, y - ry * 0.05), (x + rx * 0.7, y + ry * 0.5), (x + rx * 0.15, y + ry), (x - rx * 0.25, y + ry * 0.94), (x - rx * 0.75, y + ry * 0.5)], r, tone=tone, dither=dither, round_=0.86)


def veins(c, lines, r=HEART):
    for q in lines:
        polyline(c, q, r[0])
        polyline(c, [(a, b - 1) for a, b in q], r[3])


def heart_of_dread(c, f):
    beat = (0, 3, 1, 0)[f]                                                            # lub, DUB
    w = [wave(f, k) for k in range(4)]
    for k, (x0, x1, t) in enumerate(((18, 9, 0), (31, 39, -0.8), (25, 27, -0.4))):         # root veins it walks on
        with part(c, 0.8) as l:
            l.tube([(x0, 37), (x1 + swing(f, 1, k), 41), (x1 + swing(f, 2, k) + (2 if x1 > x0 else -2), 44.4)], 2.4, 1, HEART, tone=t)
    vessels(c, w, beat)
    rx, ry = 15.4 + beat * 0.6, 14.6 + beat * 0.5
    heart_body(c, 24, 26, rx, ry, HEART, 0.2)
    veins(c, ([(12, 20), (15, 23), (14, 28), (17, 32)], [(15, 23), (19, 22)], [(36, 22), (34, 27), (36, 31)], [(34, 27), (31, 30), (30, 35)], [(22, 38), (24, 35), (28, 36)]))
    with part(c, 0.9) as l:                                                          # one lidded eye
        l.blob(25.6, 22.6, 7.6, 6 + (beat > 1) * 0.8, hexramp("7a4c5c", "bc8c88", "e8ccb4", "fcf0dc", "ffffff"), p=2.2)
        l.line(20, 24, 22, 23, rgba("c84a52"))
        l.line(29, 26, 31, 25, rgba("c84a52"))
        l.blob(27.4, 22.6, 3.9, 4.4, hexramp("5c2c10", "a05c1c", "e0a030", "fce070", "fffcc0"), tone=-0.2)
        l.ellipse(27.8, 22.6, 1.5 + (beat > 1) * 0.5, 3, INK)
        l.rect(25, 19, 2, 2, W)
        l.shape([(16.4, 22), (18, 16.6), (26, 14.6), (33, 17), (34.6, 22), (30, 18.6), (22, 18.2)], HEART, tone=0.4)
    with part(c, 0.9) as l:                                                          # stitched grin
        l.shape([(17, 30), (33, 29), (30, 34 + beat * 0.3), (21, 34.4 + beat * 0.3)], hexramp("1c0410", "1c0410", "2c0818", "2c0818", "3c0c1c"), dither=0)
        for x in range(18, 32, 3):
            spike(l, x + 1, 30, x + 1, 33, 2.6, BONE, 0.6)
    for x in (16, 33):
        c.rect(x, 28, 1, 4, BONE[3])
    for k, (x, y0) in enumerate(((14, 35), (34, 35))):
        c.rect(x, y0 + (f + k * 2) % 4, 2, 3, HEART[3])
    if beat > 1:
        for x, y in ((4, 20), (5, 32), (44, 24), (42, 34)):
            c.rect(x, y, 1, 3, HEART[3])


def dread_twin(c, f):
    """The heart tore itself in two. One half laughs, the other does not, and they are still attached."""
    bl, br = (0, 2, 0, 1)[f], (1, 0, 2, 0)[f]
    sad = hexramp("141a44", "2c3074", "504ca0", "8478c8", "c8b8ec")
    for x0, x1, t, r in ((11, 6, 0, HEART), (17, 18, -0.2, HEART), (32, 31, 0, sad), (38, 42, -0.6, sad)):
        with part(c, 0.8) as l:
            l.tube([(x0, 36), (x1 + swing(f, 1, x0 % 3), 41), (x1 + swing(f, 2, x0 % 3), 44.4)], 2.2, 1.1, r, tone=t)
    for pts, r, t in (([(16, 14), (14, 7), (8, 5)], HEART, 0.3), ([(20, 15), (21, 6)], HEART, 0), ([(33, 18), (34, 10)], sad, 0.2), ([(37, 18), (40, 11), (44, 11)], sad, -0.4)):
        with part(c, 0.9) as l:
            l.tube(pts, 3, 2.4, r, tone=t)
        c.ellipse(pts[-1][0], pts[-1][1], 1.6, 1.4, rgba("14040e"))
    heart_body(c, 34.6, 29 - 0.5 * br, 10 + br * 0.4, 12.4 + br * 0.4, sad, 0.1)
    heart_body(c, 15, 25.6 - 0.5 * bl, 12 + bl * 0.4, 13.6 + bl * 0.4, HEART, 0.3)
    veins(c, ([(5, 22), (8, 26), (7, 31)], [(10, 35), (13, 33), (17, 35)]))
    veins(c, ([(42, 26), (40, 30), (42, 33)], [(33, 39), (36, 37)]), sad)
    for k in range(4):                                                               # strands still joining them
        y = 20 + k * 5
        c.line(24, y, 28, y + 1 + (f + k) % 2, HEART[3 if k % 2 else 2])
        c.line(24, y + 1, 28, y + 2 + (f + k) % 2, HEART[1])
    with part(c, 0.8) as l:                                                          # the older one: grinning
        for x, ww in ((9, 5), (18, 4)):
            l.rect(x, 18, ww, 6, INK)
            l.rect(x + 1, 19, 2, 2, W)
            l.dot(x + ww - 2, 22, rgba("f8a83c"))
        l.line(8, 16, 13, 17, HEART[0])
        l.line(18, 17, 22, 15, HEART[0])
        l.shape([(7, 26), (24, 26), (21, 32 + bl * 0.5), (11, 32 + bl * 0.5)], hexramp("1c0410", "1c0410", "2c0818", "2c0818", "3c0c1c"), dither=0)
        for x in range(8, 23, 3):
            l.rect(x, 26, 2, 2, W)
            l.rect(x + 1, 30, 2, 1, BONE[3])
    with part(c, 0.8) as l:                                                          # the younger: weeping
        for x, ww in ((30, 4), (38, 3)):
            l.rect(x, 24, ww, 5, INK)
            l.rect(x, 25, 1, 2, W)
            for y in range(29, 38):
                l.dot(x + 1, y, rgba("dcf8fc") if (y + f) % 4 < 2 else rgba("8ccce8"))
                l.dot(x + 2, y, rgba("6a9ce8"))
        l.line(29, 24, 33, 21, sad[0])
        l.line(38, 21, 41, 24, sad[0])
        l.rect(34, 33, 4, 1, INK)
        l.rect(33, 34, 1, 1, INK)
        l.rect(38, 34, 1, 1, INK)
    for x, y in ((24, 18), (26, 24), (25, 30)):                                        # failed stitches
        c.line(x - 2, y, x + 1, y - 2, BONE[4])


def dread_true(c, f):
    """No more rehearsals: the heart opens, and the whole thing was an eyelid."""
    b = (0, -1, 0, 1)[f]
    fl = (-4, 0, 4, 1)[f]
    beat = (0, 1, 2, 1)[f]
    dark = hexramp("14040e", "2c0818", "54102a", "8c2038", "cc4850")
    for m, t in ((1, -0.8), (-1, 0.1)):                                                 # wings made of veins
        X = lambda v: 24 + m * v
        with part(c, 0.8) as l:
            tips = [(20.6, 3 + max(0, fl) * 1.6), (21.8, 14 + fl * 0.9), (20.4, 24 + fl * 0.6), (15, 31 + fl * 0.3)]
            el = (11.4, 5 + b + fl * 0.5)
            pts = [(X(7), 18 + b), (X(el[0]), el[1])]
            for k, (a, y) in enumerate(tips):
                y = max(2.5, y)
                pts.append((X(a), y))
                if k < 3:
                    pts.append((X(a - 2.8), y + 6.4))
            l.shape(pts + [(X(8), 30 + b)], dark, tone=t - 0.2, dither=0)
            for a, y in tips:
                l.line(X(el[0]), el[1], X(a), max(2.5, y), dark[4])
                l.line(X(el[0]), el[1] + 1, X(a - 1), max(2.5, y) + 1, dark[1])
            l.line(X(7), 18 + b, X(el[0]), el[1], dark[4], 2)
            stray_eye(l, X(16.6), 12 + fl * 0.7, 2, "f0c050", 0.2)
            stray_eye(l, X(16.4), 20 + fl * 0.5, 1.6, "f0c050", 0.2)
    for k, (x, ln) in enumerate(((16, 8), (20, 10), (24, 12), (28, 10), (32, 8))):          # trailing arteries
        w = wave(f, k * 1.1, 1.8)
        with part(c, 0.7) as l:
            l.tube([(x, 33 + b), (x + w, 37 + b), (x - w, min(45, 33 + b + ln))], 1.9, 0.7, HEART if k % 2 else ramp("blue"), tone=-0.2)
    heart_body(c, 24, 21 + b, 12.8, 15, HEART, 0)
    with part(c, 0.9) as l:                                                          # torn open chest, ribs for lashes
        l.blob(24.6, 21 + b, 11, 9.4 + beat * 0.5, hexramp("14040e", "14040e", "2c0818", "2c0818", "54102a"), p=2.1)
        for k in range(7):
            a = math.pi * (1.12 + k * 0.127)
            spike(l, 24.6 + math.cos(a) * 11.4, 21 + b + math.sin(a) * 9.6, 24.6 + math.cos(a) * 15, 21 + b + math.sin(a) * (14.6 + beat * 0.4), 2.8, BONE, 0.6 - k * 0.1)
            a = math.pi * (0.14 + k * 0.12)
            spike(l, 24.6 + math.cos(a) * 11, 21 + b + math.sin(a) * 9.4, 24.6 + math.cos(a) * 13.6, 21 + b + math.sin(a) * 13, 2.2, BONE, 0)
    with part(c, 0.9) as l:
        l.blob(24.6, 21 + b, 9.8, 7.8 + beat * 0.5, hexramp("7a3c54", "c08488", "ecccb8", "fcf0e0", "ffffff"), p=2.1, tone=0.1)
        for x0, y0, x1, y1 in ((15, 20, 18, 19), (16, 25, 19, 23), (33, 18, 30, 19), (33, 25, 30, 23), (20, 28, 22, 26)):
            l.line(x0, y0 + b, x1, y1 + b, rgba("c83c48"))
        l.blob(25.6, 21 + b, 6.2, 6.6 + beat * 0.2, hexramp("3a0d18", "701a22", "c83028", "f88030", "ffe070"), tone=0.2)
        l.blob(25.6, 21 + b, 4, 4.4, hexramp("f8c850", "f8c850", "fce080", "ffffc0", "ffffff"))
        l.ellipse(25.8, 21 + b, 2.6 + (f == 2) * 0.6, 3.6, INK)                              # the pupil holds a small shape
        l.rect(25, 20 + b, 2, 1, W)
        l.rect(25, 21 + b, 2, 2, rgba("b0a0a8"))
        l.rect(20, 16 + b, 3, 2, W)
        l.dot(31, 25 + b, W)


def the_author(c, f):
    """A tired little person with a pen much too big for them."""
    b = (0, 0, 1, 0)[f]
    skin, paper = hexramp("5c4454", "a08488", "dcc0b4", "f8e8dc", "ffffff"), hexramp("7c6c70", "b8a890", "e4d4b0", "f8ecd0", "fffaf0")
    plume = hexramp("1a1e3a", "343c64", "6470a0", "a8b4d0", "f0f4ff")
    d = (0, 1, 2, 1)[f]
    c.blob(21, 43.4, 18, 2.6, hexramp("0c0810", "0c0810", "16101e", "221a30", "3a3050"), clip=lambda x, y: y < 46)    # spilled ink
    c.rect(7, 42, 5, 1, rgba("584c78"))
    for k, (x, y) in enumerate(((6, 15), (12, 5), (39, 34))):                             # drafts in the air
        y += round(wave(f, k * 1.6, 1.4))
        with part(c, 0.8) as l:
            l.shape([(x - 3, y - 3), (x + 2, y - 4), (x + 4, y + 3), (x - 1, y + 4)], paper, tone=0.5, dither=0)
            for q in (-1, 1):
                l.line(x - 1, y + q, x + 2, y + q - 1, INK)
            if k == 1:
                l.line(x - 2, y - 2, x + 3, y + 2, rgba("c83c30"))
    with part(c, 0.9) as l:                                                          # tiny gown
        l.shape([(15, 31 + b), (23, 31 + b), (26, 42), (11, 42)], hexramp("221c30", "3c3450", "5c5274", "8c80a0", "c4b8cc"), dither=0.1)
        l.rect(18, 32 + b, 2, 9, hexramp("221c30")[0])
        for y in (34, 37):
            l.dot(21, y + b, GOLD[3])
        l.rect(13, 42, 4, 2, skin[2])
        l.rect(20, 42, 4, 2, skin[1])
    with part(c, 0.9) as l:                                                          # the quill: bigger than everyone
        spine = [(24 + d * 0.4, 42), (28 + d * 0.3, 32), (34, 19), (41 - d * 0.3, 4)]
        l.shape([(27, 33), (25, 25), (27, 18), (31, 9), (37, 3.6), (43, 2.4), (44.6, 7), (43, 15), (38, 24), (31, 32)], plume, tone=0.3, dither=0.15)
        for x, y, a, q in ((25, 24, 30, 27), (28, 16, 33, 20), (33, 8, 37, 12), (44, 12, 38, 14), (40, 21, 34, 22)):   # splits in the vane
            l.line(x, y, a, q, plume[1])
        l.dot(26, 22, (0, 0, 0, 0))
        l.dot(43, 13, (0, 0, 0, 0))
        polyline(l, spine[1:], BONE[4])
        l.tube(spine[:2], 1, 1.3, BONE, tone=0.4)
        l.line(24 + d * 0.4, 42, 25 + d * 0.4, 39, INK)
        l.rect(24 + d * 0.4, 42, 1, 2, INK)
        for k in range(4):
            l.rect(38 + k % 2 * 2, 5 + k * 2, 2, 1, plume[4])
    with part(c, 0.9) as l:                                                          # sleeve and hand on the pen
        l.tube([(22, 34 + b), (26, 36 + b)], 1.8, 1.6, hexramp("221c30", "3c3450", "5c5274", "8c80a0", "c4b8cc"))
        l.blob(27.4 + d * 0.3, 35.4 + b, 1.8, 1.7, skin)
    with part(c, 0.9) as l:                                                          # large pale head
        l.blob(18.6, 24 + b, 8.6, 7.6, skin, p=2.4, tone=0.4)
        for x, ww in ((15, 4), (22, 3)):                                               # ink where the eyes should be
            l.rect(x, 22 + b, ww, 5, INK)
            l.rect(x + 1, 27 + b, 1, 2 + (f + x) % 3, INK)
            l.rect(x + ww - 1, 27 + b, 1, 1, INK)
        l.dot(16, 23 + b, W)
        l.dot(22, 23 + b, W)
        l.rect(18, 30 + b, 4, 1, skin[0])
        l.dot(22, 29 + b, skin[0])
        l.line(13, 18 + b, 16, 17 + b, skin[1])
        for a, e in ((13, 15), (17, 14), (20, 15), (23, 16)):                             # unbrushed hair
            l.line(a + 1, 18 + b, a, e + b, WOOD[0])
            l.line(a + 2, 18 + b, a + 2, e + 1 + b, WOOD[1])
    for k in range(3):                                                               # words crawling away
        c.rect((8 + f) % 12 + k * 11, 40 - k % 2 * 2 + 3, 2, 1, rgba("a898c8"))


BATCHES = [
    ["warlord", "mushroom_king", "gravekeeper", "frost_wyrm", "drowned_queen", "colossus", "forge_titan"],
    ["warlord_wraith", "rot_bloom", "bone_colossus", "wyrm_lich", "kraken", "colossus_core", "cinder_god", "titan_engine"],
    ["abyss_maw", "maw_unbound", "void_king", "archbishop", "seraph", "heart_of_dread", "dread_twin", "dread_true", "the_author"],
]


if __name__ == "__main__":
    for name in sys.argv[1:] or [n for b in BATCHES for n in b]:
        save_strip("bosses/" + name, render(globals()[name], 48))
