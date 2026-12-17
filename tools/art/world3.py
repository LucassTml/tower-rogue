"""v3.3 world art: tiles for the mire, carnival, spire, pit and margin biomes.

Same seamless rules as tiles.py (shared border stream, wrapping dots). Monsters live in world3_monsters.py,
heroes in world3_heroes.py. Run: python3 world3.py [grounds] [props]
"""
import math
import random
import sys

import tiles
from pixelkit import OUT, Sculpt, hexramp, mix, ramp, rgba, save_strip
from tiles import (INK, N, SHADOW, W, Tile, cobbles, crack, crystal, deadtree, eyeball, mushroom, noise, patches, prop,
                   rock, scatter, skulls)

BIOMES = ["mire", "carnival", "spire", "pit", "margin"]


def pool(t, cx, cy, rx, ry, water):
    """Small dark puddle with a muddy lip on top and a glint."""
    for y in range(N):
        for x in range(N):
            d = ((x + 0.5 - cx) / rx) ** 2 + ((y + 0.5 - cy) / ry) ** 2
            if d <= 1:
                t.px[x, y] = water[1] if d > 0.55 or y > cy else water[2]
            elif d <= 1.35 and y < cy:
                t.px[x, y] = mix(t.px[x, y], OUT, 0.35)
    t.rect(int(cx - rx * 0.4), int(cy - ry * 0.35), 2, 1, water[3])


# ------------------------------------------------------------------------------------ mire

MUD = hexramp("2b2a20", "37352a", "3f3c2e", "474333", "5f5a40")
BOG = hexramp("141a1a", "1d2624", "28332e", "4a5a48", "6a7a5a")
REED = {"l": rgba("6e7a42"), "d": rgba("3e4a2a"), "b": rgba("5a3e2a")}


def mire_ground(v):
    t = Tile()
    r = MUD
    patches(t, "mi", v, r[1], r[2], r[3])
    wet = noise("miw", v, 5)
    for y in range(N):
        for x in range(N):
            n = wet(x, y) + (0 if 5 <= x <= 24 and 5 <= y <= 24 else 1)
            if n < 0.32:
                t.px[x, y] = BOG[1] if n < 0.28 else BOG[2]
            elif n < 0.36 and wet(x, y + 2) < 0.32 and y < 24:
                t.px[x, y] = r[0]
    weed = {"g": rgba("56663a"), "h": rgba("74844a")}

    def speck(x, y, g):
        if t.px[x % N, y % N] in (BOG[1], BOG[2]):
            t.wstamp(x, y, g.choice((["gh", ".g"], ["hg"], ["g"])), weed)
        else:
            t.wstamp(x, y, g.choice(([".l", "ll", "dl"], ["l.l", "dld"], ["l", "d"])), REED)

    scatter(t, "mi", v, 4, 2, speck, 8)
    if v == 3:
        pool(t, 15, 15, 7, 4.5, BOG)
        t.stamp(11, 12, [".gg.gg", "ghhhhg", "ghhhgg", ".gggg."], {"g": rgba("4a6030"), "h": rgba("6e8a40")})
        t.stamp(14, 11, [".p.", "pwp"], {"p": rgba("b87a8a"), "w": rgba("e8c8c0")})
    if v == 4:
        pool(t, 15, 16, 7, 4, BOG)
        t.stamp(12, 13, [".www.", "wwwww", "wkwkw", "gwgwg"], {"w": rgba("b8ac8c"), "k": INK, "g": BOG[2]})
        t.stamp(18, 12, ["o.", "..", ".o"], {"o": BOG[4]})
    if v == 5:
        pool(t, 15, 16, 7, 4, BOG)
        for ex in (12, 18):
            t.stamp(ex - 1, 13, [".gg.", "gkkg", "gkwg", ".gg."], {"g": rgba("62783e"), "k": INK, "w": W})
        t.stamp(10, 17, ["dddddddddd"], {"d": BOG[3]})
    return t


def mire_path(v):
    t = Tile()
    r = hexramp("38382a", "666650", "717058", "7a785f", "8a886c")
    cobbles(t, "mip", v, r, cells=5, joint=0.8, jitter=0.9, tint=0.4)
    scatter(t, "mip", v, 3, 2, lambda x, y, g: t.wstamp(x, y, g.choice((["l.", ".d"], ["ld"])), {"l": r[4], "d": r[0]}), 9)
    if v == 3:
        t.stamp(10, 12, [".d.d.", "d...d", ".ddd.", "..d.."], {"d": r[0]})
    return t


def mire_props():
    wood, moss = hexramp("1c1614", "33281f", "4c3b2a", "6a5438", "8c7650"), hexramp("26301e", "3a4a26", "566a32", "7a8c46", "a8b468")

    def mangrove(c):
        deadtree(c, wood)
        for x, y, h in ((7, 10, 7), (21, 12, 8), (24, 7, 5), (14, 10, 9), (5, 6, 4)):
            c.line(x, y, x, y + h, moss[2])
            c.line(x + 1, y, x + 1, y + h - 2, moss[3])
            c.dot(x, y + h + 1, moss[1])
        for x in (8, 11, 18, 21):
            c.tube([(x, 22), (x + (2 if x > 14 else -2), 27)], 1.2, 0.8, wood, tone=-0.4)

    def cattails(c):
        for x, h, lean in ((9, 18, -2), (14, 23, 0), (19, 20, 2), (23, 14, 3)):
            c.line(x, 27, x + lean, 27 - h, REED["d"])
            c.line(x - 1, 27, x - 1 + lean * 0.5, 22 - h // 3, REED["l"])
            l = c.layer()
            l.blob(x + lean, 27 - h + 3, 1.6, 3.2, hexramp("2a1a14", "4a3020", "6e4a2e", "8e6440", "b08a5a"))
            c.over(l, seam=0.6)
        for x, d in ((6, -1), (11, 1), (17, -1), (22, 1)):
            c.line(x, 27, x + d * 3, 19, moss[2])

    def stump(c):
        c.blob(15, 21, 9, 7, wood, p=3.2, clip=lambda x, y: y > 13)
        c.ellipse(15, 14.5, 8, 2.6, wood[3])
        c.ellipse(15, 14.5, 5, 1.4, wood[1])
        for x in (8, 12, 19, 22):
            c.tube([(x, 24), (x + (3 if x > 15 else -3), 27)], 1.6, 1, wood, tone=-0.3)
        mushroom(c, hexramp("1c3a30", "2c6a50", "48a070", "86d098", "d4f4c4"), ramp("bone"), 20, 17, 7, 7)
        mushroom(c, hexramp("1c3a30", "2c6a50", "48a070", "86d098", "d4f4c4"), ramp("bone"), 9, 18, 5, 5, False)

    def wisp(c):
        c.tube([(14, 27), (15, 18), (13, 9)], 1.4, 1.1, wood)
        c.tube([(13, 9), (19, 6), (21, 9)], 1, 0.8, wood)
        c.shade_box(18, 11, 6, 7, ramp("iron"), 1)
        c.rect(19, 12, 4, 5, rgba("8ae0a0"))
        c.rect(20, 13, 2, 3, rgba("e8ffd8"))
        c.line(21, 9, 21, 11, ramp("iron")[2])
        for x, y in ((7, 8), (25, 18), (9, 15)):
            c.dot(x, y, rgba("b8f4c0"))

    def boat(c):
        c.ellipse(15, 24, 13, 3.5, BOG[1])
        c.shape([(3, 18), (8, 21), (20, 21), (27, 15), (26, 23), (5, 25)], wood, dither=0.1)
        c.line(4, 19, 26, 16, wood[4])
        c.line(9, 21, 9, 24, wood[1])
        c.line(16, 21, 16, 24, wood[1])
        c.tube([(18, 20), (22, 9)], 1, 1, wood)
        c.rect(3, 24, 25, 1, BOG[3])

    def lurker(c):
        c.ellipse(15, 22, 12, 5, BOG[1])
        c.ellipse(15, 22, 10, 3.6, BOG[2])
        l = c.layer()
        l.blob(15, 21, 8, 5, hexramp("1c2a1a", "2e4426", "466232", "68863e", "94ac5a"), clip=lambda x, y: y < 22)
        for ex in (11, 19):
            l.blob(ex, 16, 3.2, 3.2, hexramp("1c2a1a", "2e4426", "466232", "68863e", "94ac5a"))
            l.eye(ex + 0.5, 16, 1.6, 2)
        c.over(l, seam=0.8)
        c.rect(5, 22, 21, 1, BOG[3])
        c.dot(25, 19, BOG[4])
        c.dot(6, 18, BOG[4])

    return [mangrove, cattails, stump, wisp, boat, lurker, lambda c: rock(c, hexramp("1e2420", "34402e", "4e5a3e", "707a52", "98a070"), w=20, h=13, top=moss, seed=5)]


# ------------------------------------------------------------------------------------ carnival

def carnival_ground(v):
    t = Tile()
    r = hexramp("33283a", "3e3142", "45374a", "4d3d51", "66536a")
    patches(t, "ca3", v, r[1], r[2], r[3])
    confetti = [rgba(h) for h in ("b89c4c", "4c8a84", "b0607a", "c8b8a0")]
    scatter(t, "ca3", v, 7, 5, lambda x, y, g: t.wrap(x, y, g.choice(confetti)), 5)
    scatter(t, "ca3s", v, 4, 3, lambda x, y, g: t.wstamp(x, y, g.choice((["s.", ".s"], ["ss"], ["l.l", ".d."])),
                                                         {"s": rgba("7a6844"), "l": r[4], "d": r[0]}), 7)
    if v == 3:
        t.stamp(9, 11, ["..w.ww..", ".wwywww.", "wwywwyw.", ".www.w..", "..w....w"], {"w": rgba("d8ccae"), "y": rgba("c8a450")})
        t.stamp(17, 17, ["rwrw", "rwrw", "rwrw"], {"r": rgba("8a3a3a"), "w": rgba("c8b896")})
    if v == 4:
        t.stamp(10, 13, ["tttttttt", "t.kk.k.t", "tttttttt"], {"t": rgba("b0905a"), "k": rgba("6a4a30")})
    if v == 5:
        t.stamp(13, 12, [".rr.", "rhrr", "rrrr", ".rr.", "..s.", ".s..", "..s."], {"r": rgba("9a3a44"), "h": rgba("d8828a"), "s": rgba("a09080")})
    return t


def carnival_path(v):
    t = Tile()
    red, cream = hexramp("4e2228", "6e3034", "7c383a", "8a4442", "a65e50"), hexramp("6e5848", "92806a", "9e8a72", "aa957c", "c0ac90")
    wear = noise("cap3", v, 5)
    for y in range(N):
        for x in range(N):
            k = (x + y) % 10
            r = red if k < 5 else cream
            c = r[3] if k % 5 == 0 else r[1] if k % 5 == 4 else r[2]
            if wear(x, y) > 0.68:
                c = mix(c, rgba("6a5440"), 0.55)
            t.px[x, y] = c
    scatter(t, "cap3", v, 3, 3, lambda x, y, g: t.wstamp(x, y, g.choice((["dd"], ["d.", ".d"])), {"d": red[0]}), 8)
    return t


def carnival_props():
    red, cream, gold, wood = hexramp("3e1820", "6e2830", "9a3a3c", "c05a4e", "dc8a6a"), hexramp("5a4a40", "8a7a68", "b4a28a", "d4c4a8", "eee2c8"), ramp("gold"), ramp("wood")

    def tent(c):
        c.shape([(4, 27), (6, 15), (15, 5), (24, 15), (26, 27)], cream, dither=0.05)
        for k in range(-2, 3):
            pts = [(15 + k * 2.6, 6), (15 + k * 2.6 + 1.3, 6), (15 + k * 5.2 + 1.8, 27), (15 + k * 5.2 - 0.8, 27)]
            l = c.layer()
            l.poly(pts, red[2 if k < 1 else 1])
            for x in range(N):
                for y in range(N):
                    if l.px[x, y][3] and c.px[x, y][3]:
                        c.px[x, y] = l.px[x, y]
        for x in range(5, 26):
            c.over_opaque(x, 15 + (x % 4 == 0), gold[3])
        c.shape([(12, 27), (15, 18), (18, 27)], hexramp("0c0610", "1a1020", "241a2c", "2e2236", "3a2c42"))
        c.line(15, 5, 15, 1, wood[2])
        c.rect(16, 1, 4, 2, red[3])

    def horse(c):
        c.rect(14, 1, 2, 27, gold[3])
        c.rect(15, 1, 1, 27, gold[1])
        l = c.layer()
        l.blob(14, 16, 8, 4.5, cream)
        l.tube([(19, 14), (22, 9)], 2.6, 2.2, cream)
        l.blob(23.5, 8, 3.6, 2.6, cream)
        l.tube([(8, 18), (5, 23)], 1.4, 1.1, cream)
        l.tube([(18, 18), (21, 24)], 1.4, 1.1, cream)
        l.tube([(7, 15), (3, 17)], 1.2, 0.7, red)
        l.rect(11, 12, 6, 6, red[2])
        l.rect(11, 12, 6, 1, gold[3])
        l.line(20, 6, 22, 5, red[3])
        l.eye(24, 7.5, 1, 1.2)
        c.over(l, seam=0.7)
        c.shade_box(9, 26, 12, 2, gold)

    def striker(c):
        c.shade_box(12, 2, 6, 24, cream, 2)
        for y in range(5, 24, 4):
            c.rect(13, y, 4, 2, red[2])
        c.blob(15, 3.5, 4, 3, gold, tone=0.5)
        c.rect(13, 13, 4, 1, gold[4])
        c.shade_box(7, 24, 16, 4, wood)
        c.tube([(21, 27), (26, 18)], 1, 1, wood)
        c.shade_box(23, 15, 6, 4, ramp("iron"))

    def balloons(c):
        c.tube([(15, 27), (15, 22)], 1.2, 1, wood)
        for x, y, col, end in ((9, 7, hexramp("3e1820", "6e2830", "9a3a3c", "c05a4e", "dc8a6a"), (14, 21)),
                               (20, 6, hexramp("10283a", "1c505a", "2e8a80", "5cc2a0", "b4efc8"), (16, 21)),
                               (15, 11, gold, (15, 21))):
            c.line(x, y + 5, *end, cream[1])
            l = c.layer()
            l.blob(x, y, 4.4, 5.2, col)
            l.dot(x, y + 5.5, col[1])
            c.over(l, seam=0.6)
        c.ellipse(15, 27, 4, 1, wood[1])

    def jack(c):
        c.shade_box(7, 17, 16, 11, red, 2)
        c.rect(7, 17, 16, 1, gold[3])
        c.stamp(10, 20, ["g.g.g.g.g", ".g.g.g.g."], {"g": gold[3]})
        c.shape([(7, 17), (3, 9), (9, 15)], red, tone=-0.6)
        for k in range(4):
            c.line(13, 16 - k * 2, 17, 15 - k * 2, ramp("iron")[3])
        l = c.layer()
        l.blob(15, 7, 5.6, 5, hexramp("6a5a60", "a898a0", "d8ccc8", "f0e8e0", "ffffff"))
        l.eye(12.5, 6, 1.4, 1.8)
        l.eye(17.5, 6, 1.4, 1.8)
        l.ellipse(15, 8.6, 1.6, 1.4, red[3])
        l.line(11, 10, 19, 10, INK)
        l.line(11, 10, 10, 9, INK)
        l.line(19, 10, 20, 9, INK)
        l.shape([(12, 3), (15, -2), (18, 3)], hexramp("10283a", "1c505a", "2e8a80", "5cc2a0", "b4efc8"))
        c.over(l, seam=0.8)

    def popcorn(c):
        c.shape([(8, 12), (22, 12), (20, 27), (10, 27)], cream, dither=0)
        for x in (11, 15, 19):
            c.poly([(x - 1, 12), (x + 1, 12), (x + 0.5, 27), (x - 1, 27)], red[2])
        for x, y in ((9, 11), (12, 9), (15, 8), (18, 9), (21, 11), (11, 12), (16, 11), (13, 6), (19, 6), (24, 24), (6, 25)):
            c.blob(x, y, 2, 1.8, hexramp("7a6040", "b49a68", "dccc9a", "f2e6c0", "fffbe8"), dither=0)
        c.blob(15, 10, 2, 1.6, gold, dither=0)

    def cannon(c):
        c.tube([(6, 20), (24, 9)], 4.4, 3.6, hexramp("101830", "1e2e5a", "34508a", "5a7cb4", "94b0dc"))
        c.ellipse(24.5, 9, 2, 3.2, INK)
        for k in (0.35, 0.7):
            c.line(6 + 18 * k - 2, 20 - 11 * k - 3, 6 + 18 * k + 2, 20 - 11 * k + 3, gold[3])
        for x in (9, 18):
            c.blob(x, 23, 4, 4, wood)
            c.dot(x, 23, gold[3])
        c.line(3, 22, 1, 19, rgba("a08060"))

    return [tent, horse, striker, balloons, jack, popcorn, cannon]


# ------------------------------------------------------------------------------------ spire

CLOUD = hexramp("514c66", "625c78", "6b6580", "766f8a", "9a94ac")


def billow(t, x, y, rad, r):
    """Puffy cloud lump: lit rim on the top-left, a thin shade at the bottom-right."""
    for j in range(-rad - 1, rad + 2):
        for i in range(-rad - 1, rad + 2):
            d = math.hypot(i, j * 1.25)
            if d > rad:
                continue
            u = (i * -0.6 + j * -0.8) / max(d, 0.1)
            c = r[3]
            if d > rad - 1.6 and u > 0.35:
                c = mix(r[3], r[4], 0.7)
            elif d > rad - 1 and u < -0.45:
                c = r[1]
            t.wrap(x + i, y + j, c)


def spire_ground(v):
    t = Tile()
    r = CLOUD
    patches(t, "sp", v, r[1], r[2], r[2], 0.32, 0.9)
    scatter(t, "sp", v, 3, 1, lambda x, y, g: billow(t, x, y, g.randrange(5, 8), r), 13)
    scatter(t, "sp2", v, 3, 2, lambda x, y, g: t.wrap(x, y, rgba("c8c0d4")), 9)
    gold = {"g": rgba("c8a454"), "y": rgba("f0dc94"), "d": rgba("8a6a3a")}
    if v == 3:
        t.stamp(10, 10, ["......y.", ".....yg.", "....yg..", "...yg...", "..yg....", ".gg.....", "d......."], gold)
        t.stamp(10, 11, ["....", "...y", "..y.", ".y..", "y..."], {"y": rgba("e8e0ec")})
    if v == 4:
        t.stamp(10, 13, ["..gggggg..", ".g......g.", "g........g", ".y......y.", "..yyyyyy.."], gold)
    if v == 5:
        for x, y in ((10, 10), (19, 14), (12, 19)):
            t.stamp(x - 1, y - 1, [".y.", "yWy", ".y."], {"y": rgba("e0d4a0"), "W": W})
    return t


def spire_path(v):
    t = Tile()
    cobbles(t, "spp", v, hexramp("8a6a3a", "958da0", "aca5b2", "bdb6be", "e0dad2"), cells=4, joint=1.0, jitter=0.5, tint=0.5)
    scatter(t, "spp", v, 2, 2, lambda x, y, g: t.wrap(x, y, rgba("d8bc6a")), 10)
    if v == 3:
        crack(t, 10, 9, 9, rgba("7a7088"), random.Random(5))
    return t


def spire_props():
    marble, gold = hexramp("4e4860", "7a7488", "a8a2ae", "d0cace", "f4f0e8"), ramp("gold")

    def column(c):
        tiles.pillar(c, marble, top=5)
        c.rect(9, 9, 12, 1, gold[3])
        c.tube([(9, 20), (15, 18), (21, 20)], 0.9, 0.9, ramp("leaf"))
        for x in (10, 13, 17, 20):
            c.dot(x, 18 + (x % 3), ramp("leaf")[4])

    def harp(c):
        c.tube([(8, 26), (8, 6), (14, 3), (22, 9), (24, 26)], 1.6, 1.4, gold)
        c.tube([(8, 26), (24, 26)], 1.6, 1.6, gold, tone=-0.4)
        for x in range(10, 23, 2):
            top = 5 + abs(x - 14) * 0.5 if x < 14 else 4 + (x - 14) * 0.6
            c.line(x, top + 2, x, 24, marble[4])
        c.blob(8, 5, 2.2, 2.2, gold, tone=0.6)

    def bell(c):
        c.shape([(5, 27), (5, 8), (15, 2), (25, 8), (25, 27), (21, 27), (21, 10), (9, 10), (9, 27)], marble)
        l = c.layer()
        l.shape([(11, 22), (12, 14), (15, 11), (18, 14), (19, 22), (21, 24), (9, 24)], gold)
        l.blob(15, 25, 1.6, 1.4, gold, tone=-0.6)
        c.over(l, seam=0.8)
        c.line(15, 10, 15, 11, gold[1])

    def angel(c):
        c.ellipse(15, 4.5, 7, 2, gold[3])
        c.ellipse(15, 4.5, 5, 1, (0, 0, 0, 0))
        l = c.layer()
        l.blob(15, 15, 8, 8, marble)
        l.rect(11, 14, 3, 3, INK)
        l.rect(17, 14, 3, 3, INK)
        l.line(12, 17, 12, 22, rgba("6a7ab0"))
        l.line(18, 17, 18, 21, rgba("6a7ab0"))
        l.rect(14, 20, 3, 1, marble[1])
        c.over(l, seam=0.6)
        c.shade_box(7, 23, 16, 5, marble, 1)
        for m in (1, -1):
            c.shape([(15 + 7 * m, 15), (15 + 13 * m, 9), (15 + 12 * m, 17), (15 + 8 * m, 21)], marble, tone=-0.6)

    def wing(c):
        c.shape([(6, 26), (5, 16), (9, 8), (16, 3), (25, 2), (21, 7), (25, 9), (20, 13), (24, 16), (18, 19), (21, 22), (13, 26)], marble)
        for k, (x, y) in enumerate(((21, 7), (20, 13), (18, 19))):
            c.line(x, y, 9 + k, 12 + k * 4, marble[1])
        c.line(7, 25, 10, 10, marble[4])
        c.shade_box(4, 25, 14, 3, marble, 1)

    def gate(c):
        for x in (6, 24):
            c.shade_box(x - 2, 6, 4, 22, gold)
            c.blob(x, 5, 2.4, 2.4, gold, tone=0.8)
        for x in (10, 14, 18):
            c.line(x, 10, x, 27, gold[2])
            c.line(x + 1, 10, x + 1, 27, gold[1])
            c.shape([(x - 1, 10), (x + 0.5, 6), (x + 2, 10)], gold)
        c.line(4, 13, 26, 13, gold[3])
        c.line(4, 22, 26, 22, gold[3])
        c.ellipse(14.5, 17.5, 3, 3, gold[3])
        c.ellipse(14.5, 17.5, 1.6, 1.6, (0, 0, 0, 0))

    def orb(c):
        c.shape([(11, 16), (19, 16), (21, 27), (9, 27)], marble)
        c.shade_box(9, 14, 12, 3, marble, 3)
        l = c.layer()
        l.blob(15, 8, 6, 6, hexramp("8a6a3a", "c8a050", "f0d070", "fff0b0", "ffffff"), tone=0.4)
        c.over(l, seam=0.5)
        for a in range(8):
            x, y = 15 + math.cos(a * math.pi / 4) * 9, 8 + math.sin(a * math.pi / 4) * 8.5
            c.dot(x, y, rgba("fff0b0"))

    return [column, harp, bell, angel, wing, gate, orb]


# ------------------------------------------------------------------------------------ pit

BRIM = {"y": rgba("a8963c"), "o": rgba("6e6228"), "e": rgba("c8501c")}


def pit_ground(v):
    t = Tile()
    r = hexramp("1c1014", "27151a", "2e191d", "361d20", "4e2a28")
    patches(t, "pi", v, r[1], r[2], r[3])
    scatter(t, "pi", v, 5, 4, lambda x, y, g: t.wstamp(x, y, g.choice((["l.", ".d"], ["ld"], [".l", "dd"])), {"l": r[4], "d": r[0]}), 6)
    scatter(t, "pie", v, 1, 1, lambda x, y, g: t.wstamp(x, y, g.choice((["e"], ["oy", ".o"])), BRIM), 9)
    if v == 3:
        g = random.Random(11)
        for sx, sy in ((7, 9), (16, 18), (19, 7)):
            crack(t, sx, sy, 8, rgba("8a2a18"), g, rgba("3a1414"))
    if v == 4:
        t.stamp(9, 12, ["..ww.ww.ww..", ".w.ww.ww.w.", "w.........w", ".w.w.w.w.w."], {"w": rgba("8a7464")})
    if v == 5:
        t.stamp(8, 14, ["oo.oo.oo.oo.oo", "o.oo.oo.oo.oo."], {"o": rgba("5a525c")})
        t.stamp(8, 14, ["l..l..l..l..l.", ".............."], {"l": rgba("8a8290")})
    return t


def pit_path(v):
    t = Tile()
    iron = hexramp("16161c", "2a2832", "3e3c46", "56525e", "7e7884")
    glow = [rgba(h) for h in ("1e0a0e", "3e1014", "6a1a16", "a8381a", "e0782a")]
    heat = noise("pip", v, 5)
    for y in range(N):
        for x in range(N):
            a, b = x % 6, y % 6
            if a < 2 or b < 2:
                c = iron[2]
                if a == 0 or b == 0:
                    c = iron[3]
                if a == 1 and b > 1 or b == 1 and a > 1:
                    c = iron[1]
                if a == 0 and b == 0:
                    c = iron[4]
            else:
                h = heat(x, y)
                k = 1 if h < 0.5 else 2 if h < 0.7 else 3 if h < 0.84 else 4
                if b == 2 or a == 2:
                    k = max(0, k - 2)
                c = glow[k]
            t.px[x, y] = c
    if v == 3:
        for x in range(13, 19):
            t.px[x, 13] = iron[1]
    return t


def pit_props():
    iron, bone, brim = ramp("iron"), ramp("bone"), hexramp("3a3010", "6e6228", "a8963c", "dccc5a", "fff4a0")

    def hook(c):
        c.shade_box(5, 3, 4, 25, ramp("wood"), 1)
        c.shade_box(5, 3, 18, 3, ramp("wood"), 2)
        for y in range(7, 19, 2):
            c.rect(20, y, 2, 1, iron[3 if y % 4 == 3 else 1])
        c.tube([(21, 19), (21, 23), (18, 24), (17, 21)], 1, 0.6, iron, tone=0.5)
        c.shape([(3, 27), (11, 27), (9, 24), (5, 24)], ramp("stone"))

    def cage(c):
        c.ellipse(15, 5, 2, 2, iron[2])
        c.blob(15, 10, 9, 5, iron, clip=lambda x, y: y < 9)
        c.shade_box(6, 24, 18, 3, iron)
        skulls(c, bone, ((15, 20, 0.9),))
        for x in (6, 10, 15, 20, 24):
            c.line(x, 8 if x in (6, 24) else 6, x, 24, iron[3] if x < 15 else iron[1])
        c.line(5, 15, 25, 15, iron[2])

    def bones(c):
        c.tube([(4, 25), (26, 22)], 1.2, 1.2, bone)
        c.tube([(6, 20), (24, 26)], 1.2, 1.2, bone, tone=-0.3)
        skulls(c, bone, ((10, 19, 1), (20, 18, 0.9), (15, 12, 1)))

    def sulfur(c):
        crystal(c, brim, ((8, 7, 12, -2), (22, 7, 14, 2), (15, 9, 22, 0)))
        c.ellipse(15, 26, 11, 2, brim[1])
        for x, y in ((5, 10), (26, 6), (12, 4)):
            c.dot(x, y, brim[4])

    def stakes(c):
        for x, h, lean in ((7, 16, -2), (12, 22, -1), (18, 19, 1), (23, 14, 2)):
            c.shape([(x - 1.5, 27), (x + 1.5, 27), (x + lean + 0.3, 27 - h)], ramp("wood"), tone=-0.2)
            c.dot(x + lean, 28 - h, rgba("a82a2a"))
            c.dot(x + lean * 0.8, 30 - h, rgba("701a22"))
        c.rect(4, 25, 22, 2, ramp("wood")[1])

    def cauldron(c):
        for x in (8, 22):
            c.tube([(x, 22), (x + (-2 if x < 15 else 2), 27)], 1.2, 1, iron)
        c.blob(15, 18, 11, 8, iron, clip=lambda x, y: y > 12)
        c.ellipse(15, 12.5, 11, 3, iron[3])
        c.ellipse(15, 12.8, 9, 2, rgba("8a1e1e"))
        c.ellipse(13, 12.4, 4, 1, rgba("c83a2a"))
        for x, y, s in ((10, 9, 1.8), (18, 7, 2.2), (14, 4, 1.4)):
            c.blob(x, y, s, s, ramp("blood"), tone=0.5)
        c.blob(19, 11.5, 2, 1.2, bone)

    def idol(c):
        b = hexramp("1a0e10", "3a1c1c", "5e2c26", "84443a", "a8644e")
        c.tube([(10, 12), (5, 8), (6, 2)], 2, 0.6, bone, tone=-0.3)
        c.tube([(20, 12), (25, 8), (24, 2)], 2, 0.6, bone, tone=-0.3)
        c.shape([(9, 9), (21, 9), (22, 24), (8, 24)], b)
        c.ellipse(12, 14, 1.6, 2, rgba("f07a2a"))
        c.ellipse(18, 14, 1.6, 2, rgba("f07a2a"))
        c.line(11, 19, 19, 19, INK)
        for x in (12, 14, 16, 18):
            c.dot(x, 20, bone[3])
        c.shade_box(6, 24, 18, 4, ramp("stone"), 1)

    return [hook, cage, bones, sulfur, stakes, cauldron, idol]


# ------------------------------------------------------------------------------------ margin

PAPER = hexramp("8e8676", "aea690", "bab29b", "c4bca5", "d6cfba")
RULE, INKC, REDINK = rgba("7d8ea8"), rgba("231e30"), rgba("a23a3c")


def margin_ground(v):
    t = Tile()
    r = PAPER
    patches(t, "ma", v, mix(r[2], r[1], 0.35), r[2], mix(r[2], r[3], 0.6), 0.3, 0.72)
    scatter(t, "ma", v, 6, 4, lambda x, y, g: t.wrap(x, y, mix(r[2], r[0], 0.35)), 5)
    for y in (4, 14, 24):
        for x in range(N):
            t.px[x, y] = mix(t.px[x, y], RULE, 0.55)
    if v == 3:
        t.stamp(10, 9, ["...k....", "..kkk.k.", ".kkkkk..", "kkkkkkk.", ".kkkk...", "..k..k..", "......k."], {"k": INKC})
        t.dot(21, 19, INKC)
    if v == 4:
        for y in range(N):
            for x in range(N):
                d = math.hypot(x + 0.5 - 15, (y + 0.5 - 16) * 1.1)
                if 5.2 < d < 6.6 and (x * 3 + y) % 7:
                    t.px[x, y] = mix(t.px[x, y], rgba("7a5838"), 0.45 if d < 6 else 0.25)
    if v == 5:
        for k in range(12):
            x = 8 + k
            t.dot(x, 17 - (k % 2) * 2, INKC)
            t.dot(x, 18 - (k % 2), INKC)
        t.line(7, 19, 21, 15, REDINK)
    return t


def margin_path(v):
    t = Tile()
    r = hexramp("5e5a60", "7e7a7c", "8a8684", "96928e", "aaa69e")
    a, b = noise("map", v, 5), noise("map2", v, 6)
    for y in range(N):
        for x in range(N):
            c = r[2] if a(x, y) > 0.4 else r[3]
            if (x + y) % 3 == 0 and a(x, y) > 0.3:
                c = r[1]
            if (x - y) % 3 == 0 and b(x, y) > 0.62:
                c = r[1] if c != r[1] else r[0]
            t.px[x, y] = c
    scatter(t, "map", v, 2, 2, lambda x, y, g: t.wstamp(x, y, ["ll", "l."], {"l": r[4]}), 10)
    return t


def margin_props():
    pencil, eraser = hexramp("5a3a14", "9a6a1c", "d0a03a", "eccc6a", "fff0b0"), hexramp("5a2a3a", "9a4a5a", "cc7a84", "eaa4a4", "fcd4cc")
    paper = hexramp("6e6858", "a49c86", "cec6b0", "e6dfca", "f8f4e6")

    def strike(c, x0, y0, x1, y1):
        for x in range(N):
            for y in range(N):
                if c.px[x, y][3] and (abs((x - x0) * (y1 - y0) - (y - y0) * (x1 - x0)) < 18 or abs((x - x0) * (y0 - y1) - (y - y1) * (x1 - x0)) < 18):
                    c.px[x, y] = REDINK

    def inked(c, mask_draw):
        """Paper-filled doodle with a wobbly ink contour."""
        l = Sculpt(N, N)
        mask_draw(l)
        for x in range(N):
            for y in range(N):
                if l.px[x, y][3]:
                    edge = any(not l.get(x + dx, y + dy)[3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                    c.dot(x, y, INKC if edge else paper[3] if (x + y) % 9 else paper[2])

    def sketch_tree(c):
        def m(l):
            for x, y, rr in ((10, 11, 5), (19, 10, 5.5), (15, 6, 5), (14, 13, 5)):
                l.ellipse(x, y, rr, rr * 0.9, INKC)
            l.rect(13, 16, 4, 11, INKC)
            l.rect(9, 26, 12, 1, INKC)
        inked(c, m)
        for k in range(3):
            c.line(11 + k * 3, 8 + k, 12 + k * 3, 10 + k, INKC)
        c.line(15, 18, 15, 25, INKC)
        strike(c, 6, 5, 24, 25)

    def sketch_house(c):
        c.rect(7, 13, 16, 14, paper[3])
        c.poly([(5, 14), (15, 4), (25, 14)], paper[3])
        for a, b in (((5, 14), (15, 4)), ((15, 4), (25, 14)), ((5, 14), (25, 14)), ((7, 14), (7, 27)), ((23, 14), (23, 27)), ((7, 27), (23, 27))):
            c.line(*a, *b, INKC)
        c.rect(13, 20, 4, 7, INKC)
        c.rect(9, 16, 3, 3, INKC)
        c.line(19, 9, 19, 5, INKC)
        c.line(21, 11, 21, 5, INKC)
        c.line(19, 5, 21, 5, INKC)
        strike(c, 6, 6, 24, 26)

    def sketch_monster(c):
        def m(l):
            l.ellipse(15, 15, 8, 9, INKC)
            l.poly([(8, 11), (5, 3), (11, 8)], INKC)
            l.poly([(22, 11), (25, 3), (19, 8)], INKC)
        inked(c, m)
        c.rect(11, 12, 2, 3, INKC)
        c.rect(17, 12, 2, 3, INKC)
        for k in range(6):
            c.dot(11 + k, 19 + k % 2, INKC)
        for x in (10, 20):
            c.line(x, 23, x - 1 + (x > 15) * 2, 27, INKC)
        strike(c, 6, 7, 24, 23)

    def crumple(c):
        c.blob(15, 17, 10, 9, paper, p=2.2)
        g = random.Random(4)
        for _ in range(7):
            x, y = g.randrange(8, 22), g.randrange(10, 24)
            c.line(x, y, x + g.randrange(-4, 5), y + g.randrange(-3, 4), paper[1])
            c.dot(x - 1, y, paper[4])
        for x in range(7, 23, 2):
            c.over_opaque(x, 14, mix(paper[2], RULE, 0.5))

    def inkpot(c):
        glass = hexramp("0e0c18", "1c1830", "2c2848", "4a4670", "8a88b0")
        c.blob(15, 21, 8, 6, glass, p=3)
        c.shade_box(11, 12, 8, 4, glass, 2)
        c.ellipse(15, 12, 4, 1.2, INKC)
        c.tube([(15, 12), (20, 2)], 0.8, 0.6, ramp("bone"))
        c.shape([(19, 6), (24, 1), (26, 0), (22, 6), (20, 9)], ramp("bone"), tone=0.5)
        c.stamp(4, 25, ["kk.k", ".kkk"], {"k": INKC})

    def pencil_stub(c):
        c.tube([(5, 22), (21, 9)], 3, 3, pencil, dither=0)
        c.line(6, 20, 20, 9, pencil[4])
        c.tube([(21, 9), (25, 6)], 3, 0.8, hexramp("5a4030", "9a7a5a", "cfb08a", "e8d0aa", "faf0d4"))
        c.dot(25, 6, INKC)
        c.tube([(3, 24), (5, 22)], 3, 3, eraser, dither=0)
        c.line(5, 25, 7, 19, ramp("iron")[3])
        c.line(6, 25, 8, 20, ramp("iron")[2])

    def eraser_block(c):
        c.shape([(5, 18), (19, 12), (26, 16), (12, 24)], eraser)
        c.shape([(5, 18), (12, 24), (12, 27), (5, 21)], eraser, tone=-0.8)
        c.shape([(12, 24), (26, 16), (26, 19), (12, 27)], eraser, tone=-0.4)
        c.line(9, 18, 19, 14, rgba("2a4a8a"))
        for x, y in ((4, 26), (8, 27), (24, 23), (27, 22)):
            c.rect(x, y, 2, 1, eraser[2])

    return [sketch_tree, sketch_house, sketch_monster, crumple, inkpot, pencil_stub, eraser_block]


# ------------------------------------------------------------------------------------ output

def edges(biome):
    """Same overlay layout as tiles.edges; the margin gets a hand-inked rim instead of a soft one."""
    setattr(tiles, biome + "_ground", globals()[biome + "_ground"])
    if biome != "margin":
        return tiles.edges(biome)
    frames = tiles.edges(biome)
    ground = margin_ground(0)
    for f in frames:
        for y in range(N):
            for x in range(N):
                p = f.px[x, y]
                if p[3] == 255 and p != ground.px[x, y]:
                    f.px[x, y] = INKC
                elif 0 < p[3] < 255:
                    f.px[x, y] = (0, 0, 0, 0)
    return frames


def grounds():
    for b in BIOMES:
        save_strip(f"tiles/{b}_ground", [globals()[b + "_ground"](v) for v in range(6)])
        save_strip(f"tiles/{b}_path", [globals()[b + "_path"](v) for v in range(4)])
        save_strip(f"tiles/{b}_edge", edges(b))


def props():
    for b in BIOMES:
        save_strip(f"tiles/{b}_props", [prop(d) for d in globals()[b + "_props"]()])


if __name__ == "__main__":
    for w in sys.argv[1:] or ["grounds", "props"]:
        globals()[w]()
