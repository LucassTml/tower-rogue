"""Enemies: 24x24, four walk frames facing right. Usage: enemies.py [id ...]

Frames: 0 and 2 are the squashed contact poses (opposite feet forward), 1 and 3 the stretched passing ones.
"""
import math
import sys

from pixelkit import OUT, Sculpt, hexramp, mix, ramp, rgba, save_strip

W, INK, GLOW = rgba("fff8ee"), rgba("120a12"), rgba("8a6aa0")
UP = (0, 1, 0, 1)            # body lift per frame
SQ = (0.5, -0.3, 0.5, -0.3)  # squash per frame

GOBLIN = hexramp("26361e", "4c6424", "7f9a30", "b4c84c", "e6ec8c")
ORC = hexramp("1a2e30", "2a5040", "437a4c", "74a85c", "b4d488")
ROT = hexramp("2a3034", "4a5c4c", "768a60", "a4b47c", "d4d8a8")
FUR = hexramp("4c5884", "7c90b4", "b0c4d4", "dce8ea", "ffffff")
PALE = hexramp("5a3c54", "947088", "cca8a8", "ecd0c0", "fff0e0")
VOID = hexramp("0e0a1c", "1c1434", "302254", "4e3880", "7c60b8")
LAVA = hexramp("7a1c1c", "c83e20", "f07a2a", "fcb848", "fff0a0")


def swing(f, amount, phase=0):
    return round(math.cos((f + phase) * math.pi / 2) * amount)


def eye(c, x, y, w=3, h=4, k=INK, glint=W):
    """Glossy dark eye, top-left corner at x, y."""
    c.rect(x, y, w, h, k)
    if w > 2 and h > 3:
        c.dot(x + w - 1, y + h - 1, GLOW)
    if glint:
        c.dot(x, y + (w > 2), glint)


def glow_eye(c, x, y, w, h, hot, rim):
    c.rect(x - 1, y - 1, w + 2, h + 2, rim)
    c.rect(x, y, w, h, hot)


def foot(c, x, y, r, w=4, h=3, tone=0):
    """Stubby foot whose sole is at y."""
    c.rect(x, y - h + 1, w, h, r[max(0, 2 + tone)])
    c.rect(x, y - h + 1, w - 1, 1, r[min(4, 3 + tone)])
    c.rect(x + w - 1, y - h + 2, 1, h - 1, r[max(0, 1 + tone)])


def feet(c, f, xa, xb, y, r, w=4, h=3, stride=2, lift=2):
    """Back foot first, then the front one, half a cycle apart."""
    foot(c, xb - swing(f, stride), y - (lift if f == 1 else 0), r, w, h, -1)
    foot(c, xa + swing(f, stride), y - (lift if f == 3 else 0), r, w, h)


def part(c, seam=0.8):
    """with part(c) as l: draws on a layer that is then pasted with a dark seam."""
    class P:
        def __enter__(self):
            self.l = c.layer()
            return self.l

        def __exit__(self, *a):
            c.over(self.l, seam=seam)
    return P()


def ear(c, pts, r, inner=None):
    c.shape(pts, r)
    if inner:
        mx, my = sum(p[0] for p in pts) / len(pts), sum(p[1] for p in pts) / len(pts)
        c.line(mx, my, (mx + pts[1][0]) / 2, (my + pts[1][1]) / 2, inner)


# ----------------------------------------------------------------------------- the Greenwood

def grunt(c, f):
    u, s = UP[f] - 1, SQ[f]
    feet(c, f, 7, 12, 21, GOBLIN)
    leather = ramp("wood")
    with part(c) as l:
        l.tube([(18, 18 - u), (20, 13 - u)], 1, 1.6, leather)                        # club
    with part(c) as l:
        l.blob(12, 16 - u, 4.5 + s, 3.4, leather)
        l.rect(9, 17 - u, 7, 1, rgba("eec04a"))
    with part(c) as l:
        l.blob(17.5, 18 - u, 1.6, 1.6, GOBLIN)
    with part(c) as l:
        ear(l, [(6, 8 - u), (2, 4 - u + (f % 2)), (3, 10 - u), (7, 13 - u)], GOBLIN, rgba("8a3344"))
        ear(l, [(18, 8 - u), (22.4, 4 - u + (f % 2)), (21, 10 - u), (17, 13 - u)], GOBLIN, rgba("8a3344"))
    with part(c, 0.6) as l:
        l.blob(12, 9.5 - u, 6.6 + s, 5.6 - s * 0.6, GOBLIN, p=2.6, tone=0.4)
        l.shape([(5, 7 - u), (7, 3 - u), (12, 2 - u), (17, 3 - u), (19, 7 - u), (12, 6 - u)], ramp("blood"))
        eye(l, 10, 8 - u, 3, 4)
        eye(l, 15, 8 - u, 2, 4)
        l.rect(11, 13 - u, 5, 1, INK)
        l.dot(12, 13 - u, W)
        l.dot(12, 12 - u, W)
    c.rect(4, 6 - u, 2, 1, ramp("blood")[2])


def runner(c, f):
    r = hexramp("33242c", "5c4444", "8c6c5c", "bc9c7c", "e8d4ac")
    dx = (2, 0, -2, 0)[f]
    y = (12, 11, 12, 13)[f]
    for x, d, t in ((6, -dx, -1.4), (15, dx, -1.4), (8, dx, 0), (17, -dx, 0)):       # gallop
        c.tube([(x, y + 2), (x + d * 0.6, y + 6), (x + d * 1.4 + 0.5, 20.6 if abs(d) else 19.6)], 1.7, 1.1, r, tone=t)
    c.tube([(6, y), (3, y - 3 + f % 2), (2.6, y - 6 + f % 2)], 2, 0.9, r)
    c.blob(10.5, y + 0.5, 7, 4, r)
    for x in range(6, 14, 2):
        c.dot(x, y - 3, r[1])
    with part(c, 0.7) as l:
        l.shape([(13, y - 4), (13.5, y - 9), (16, y - 5)], r)
        l.shape([(16, y - 5), (18, y - 9.5), (19, y - 4)], r, tone=-0.5)
        l.blob(16, y - 1.5, 4, 4, r)
        l.shape([(17, y - 3), (21.8, y - 1), (21.8, y + 1.2), (17, y + 2.6)], r, tone=0.3)
        l.rect(20, y - 1, 2, 2, INK)
        eye(l, 16, y - 4, 2, 3, glint=W)
        l.rect(17, y + 2, 4, 1, rgba("8a2430"))
        l.dot(19, y + 2, W)
        if f % 2:
            l.rect(17, y + 3, 1, 2, rgba("ec86a0"))


def brute(c, f):
    u, s = UP[f] - 1, SQ[f]
    iron, hide = ramp("iron"), ramp("wood")
    feet(c, f, 6, 13, 21, ORC, 5, 3, 1, 1)
    with part(c) as l:
        l.tube([(18, 9 - u), (19.4, 14 - u), (19, 17 - u)], 2, 2.2, ORC, tone=-0.8)
    with part(c) as l:
        l.blob(11.5, 13 - u, 8.2 + s, 6, hide, p=3)
        l.blob(11.5, 12 - u, 7 + s, 5, ORC, p=2.6)
        l.rect(5, 17 - u, 14, 2, hide[1])
        l.rect(11, 17 - u, 2, 2, rgba("eec04a"))
    with part(c, 0.7) as l:
        l.blob(13, 8 - u, 6, 5.4, ORC, p=2.6)
        l.blob(13.5, 11 - u, 6.6, 3.4, ORC, p=2.6, tone=0.4)                          # the jaw
        l.blob(13, 6 - u, 6, 4.4, iron, clip=lambda x, y: y < 6 - u)
        l.rect(7, 6 - u, 12, 1, iron[1])
        l.rect(12, 1 - u + 1, 2, 4, iron[4])
        eye(l, 11, 7 - u, 3, 2, glint=None)
        eye(l, 16, 7 - u, 2, 2, glint=None)
        l.dot(12, 7 - u, rgba("f8a83c"))
        l.dot(16, 7 - u, rgba("f8a83c"))
        l.rect(10, 11 - u, 8, 1, INK)
        l.rect(10, 9 - u, 1, 2, W)
        l.rect(17, 9 - u, 1, 2, W)
        l.dot(10, 11 - u, rgba("e0caa4"))
        l.dot(17, 11 - u, rgba("e0caa4"))
    with part(c) as l:
        l.tube([(4.5, 10 - u), (4.4, 14 - u), (4.8 + swing(f, 0.6), 17 - u)], 1.9, 2.2, ORC, tone=0.4)
        l.blob(5, 9.5 - u, 2.9, 2.4, iron)
        l.dot(4, 6 - u, W)


def shaman(c, f):
    u = UP[f] - 1
    robe, bone = ramp("purple"), ramp("bone")
    feet(c, f, 8, 12, 21, GOBLIN, 3, 2, 2, 1)
    c.line(20, 7 - u, 20, 20, ramp("wood")[3])
    c.line(19, 8 - u, 19, 20, ramp("wood")[1])
    with part(c) as l:
        l.shape([(9, 12 - u), (14, 12 - u), (17, 18.9 - u), (6, 18.9 - u)], robe)
        l.rect(6, 18 - u, 11, 1, rgba("eec04a"))
        l.rect(11, 14 - u, 1, 4, robe[1])
    with part(c) as l:
        l.blob(18.6, 14.5 - u, 1.7, 1.5, GOBLIN)
    with part(c) as l:
        g = (0, 1, 2, 1)[f]
        l.blob(19.6, 5 - u, 2.2, 2.2, ramp("toxic"), tone=0.4 + g * 0.5)
    with part(c) as l:
        ear(l, [(6, 8 - u), (2, 5 - u + f % 2), (3, 10 - u), (7, 12 - u)], GOBLIN)
        for x, h in ((6, 3), (9, 1.6), (13, 2.4)):                                    # feathers
            l.tube([(x + 1, 6 - u), (x, h - u + 1.2)], 1.2, 0.7, ramp("teal" if x != 9 else "blood"))
    with part(c, 0.6) as l:
        l.blob(11, 9 - u, 5.8, 5.2, bone, p=2.6)                                      # skull mask
        l.rect(8, 13 - u, 7, 2, bone[3])
        for x in (9, 11, 13):
            l.rect(x, 13 - u, 1, 2, bone[1])
        l.rect(9, 8 - u, 3, 3, INK)
        l.rect(14, 8 - u, 2, 3, INK)
        l.dot(10, 9 - u, rgba("e0f47c"))
        l.dot(14, 9 - u, rgba("e0f47c"))
        l.rect(12, 11 - u, 1, 1, bone[0])
        l.line(7, 6 - u, 9, 7 - u, rgba("a82a2a"))


def bat(c, f):
    r = ramp("purple")
    y = (12, 12, 11, 12)[f]
    el, tip, hem = (((6.4, 4), (3.2, 2.8), 9), ((6.4, 7), (3, 8), 15), ((7, 11), (3.2, 18), 18), ((6.4, 8), (3, 10.5), 16))[f]
    for m in (-1, 1):
        X = lambda v: 12 + m * (12 - v)
        wing = [(X(9), y - 2), (X(el[0]), el[1]), (X(tip[0]), tip[1]), (X(3.2), tip[1] + 3.5), (X(4.4), hem - 1.5),
                (X(5.4), hem + 1), (X(7), hem - 1), (X(9), y + 4)]
        c.shape(wing, hexramp("22143e", "3c2060", "5c3488", "8450ac", "b880d8"), tone=-0.5 if m > 0 else 0.1, dither=0.05)
        for q in ((el[0], el[1], tip[0], tip[1]), (9, y - 2, el[0], el[1]), (el[0], el[1] + 1, 5.2, hem), (el[0], el[1] + 1, 2.6, tip[1] + 3)):
            c.line(X(q[0]) - (m < 0), q[1], X(q[2]) - (m < 0), q[3], r[3] if m > 0 else r[2])
    with part(c, 0.9) as l:
        l.shape([(8, y - 1), (7.4, y - 7), (11.6, y - 3)], r)
        l.shape([(12.6, y - 3), (16.6, y - 7), (16, y - 1)], r)
        l.blob(12, y + 0.5, 4.6, 4.5, r, tone=0.4)
        eye(l, 10, y - 2, 2, 3)
        eye(l, 14, y - 2, 2, 3)
        l.rect(10, y + 2, 5, 1, INK)
        l.rect(10, y + 2, 1, 2, W)
        l.rect(14, y + 2, 1, 2, W)
    c.rect(10, y + 5, 1, 2, r[1])
    c.rect(13, y + 5, 1, 2, r[1])


def shieldbearer(c, f):
    u, s = UP[f] - 1, SQ[f]
    iron, cloth = ramp("iron"), hexramp("1e2448", "34447a", "5470a8", "84a4cc", "c4dcec")
    feet(c, f, 5, 10, 21, ramp("wood"))
    with part(c) as l:
        l.blob(9, 15.6 - u, 4.6 + s, 4, cloth)
    with part(c, 0.7) as l:
        l.blob(9.5, 9 - u, 6, 6, iron, p=2.6)
        l.rect(8, 8 - u, 8, 4, INK)
        l.rect(8, 8 - u, 7, 1, iron[0])
        glint = rgba("fff0a0")
        l.rect(10, 9 - u, 2, 2, glint)
        l.rect(14, 9 - u, 1, 2, glint)
        l.rect(12, 3 - u + 1, 1, 10, iron[1])
        l.rect(11, 3 - u + 1, 1, 9, iron[4])
        l.tube([(9, 3.4 - u), (5, 3 - u + 0.6), (2.8, 6 - u + f % 2)], 1.4, 1, ramp("blood"))   # plume
    with part(c, 1) as l:
        w = ramp("wood")
        l.blob(17, 14 - u, 4.9, 6.4, iron, p=2.4)
        l.blob(17, 14 - u, 3.8, 5.2, w, p=2.4, tone=0.7)
        for x in (15, 18):
            l.line(x, 10 - u, x, 18 - u, w[1])
        l.blob(17, 14 - u, 2, 2.2, ramp("gold"))
        l.dot(16, 9 - u, W)


def spiderling(c, f):
    r = hexramp("16121e", "2a2434", "463c52", "6c6078", "a498ac")
    y = 15 - UP[f]
    for k, (x, d) in enumerate(((7, -4.5), (9, -2.5), (14, 2.5), (16, 4.5))):
        lift = 1.6 if (k + f) % 2 else 0
        c.tube([(x + (1 if d < 0 else -1), y), (x + d * 0.7, y - 4.5 + lift * 0.5 + abs(d) * 0.2), (x + d, 20.6 - lift)], 0.8, 0.6, r, tone=0.8)
    c.blob(11.5, y, 5.4, 4.8, r)
    c.stamp(8, y - 5, ["b.b", ".b."], {"b": rgba("a82a2a")})
    eye(c, 10, y - 1, 3, 3)
    eye(c, 14, y - 1, 2, 3)
    c.dot(12, y - 3, W)
    c.dot(15, y - 3, W)
    c.rect(12, y + 3, 1, 2, W)
    c.rect(14, y + 3, 1, 2, W)


def broodmother(c, f):
    r = hexramp("241628", "44284a", "6c4470", "9c7098", "d4b0c4")
    u = UP[f] - 1
    for k, (x, d) in enumerate(((7, -4.6), (9, -2), (14, 2), (17, 4.4))):
        lift = 1.6 if (k + f) % 2 else 0
        c.tube([(x, 14 - u), (x + d * 0.8, 11 + abs(d) * 0.3), (x + d, 20.6 - lift)], 1.3, 0.8, r, tone=-0.4 if k % 2 else 0.3)
    with part(c, 0.8) as l:                                                          # egg sac
        l.blob(8.6, 8.6 - u, 6.4 - SQ[f] * 0.5, 6.4 + SQ[f] * 0.4, hexramp("5a3a44", "94645c", "ccaa84", "ecdcb0", "fffadc"))
        for x, y in ((5, 7), (9, 5), (11, 9), (7, 11)):
            l.ellipse(x + 0.5, y + 0.5 - u, 1.6, 1.6, rgba("b48c74"))
            l.rect(x, y - u + (f + x) % 2 * 0, 1, 1, INK)
            l.dot(x + 1, y - u, INK)
        l.line(3, 10 - u, 6, 14 - u, rgba("fffadc"))
    with part(c, 0.9) as l:
        l.blob(15.9, 14 - u, 5.3, 4.6, r, tone=0.5)
        eye(l, 15, 12 - u, 3, 4)
        eye(l, 19, 12 - u, 2, 4)
        l.dot(14, 11 - u, INK)
        l.dot(18, 10 - u, INK)
        l.dot(20, 11 - u, INK)
        l.rect(16, 18 - u, 1, 2, W)
        l.rect(19, 18 - u, 1, 2, W)


# ---------------------------------------------------------------------------- the Frostmarch

def yeti(c, f):
    u, s = UP[f] - 1, SQ[f]
    skin = hexramp("1a2c5a", "2c5084", "4c84b4", "7cb8d8", "b8e4f0")
    feet(c, f, 6, 13, 21, FUR, 5, 3, 1, 1)
    with part(c) as l:
        l.tube([(18, 10 - u), (19.6, 14 - u), (19 - swing(f, 1), 17.4 - u)], 2, 2.2, FUR, tone=-0.9)
    with part(c, 0.5) as l:
        l.blob(12, 11 - u, 8 + s, 8.2 - s * 0.5, FUR, p=2.5)
        for x, y in ((5, 17), (8, 18), (11, 19), (14, 18), (17, 17)):                 # shaggy hem
            l.shape([(x - 1.5, y - u - 1), (x + 2, y - u - 1), (x, y - u + 1.6)], FUR, tone=-0.6)
        for x, y in ((6, 12), (8, 15), (16, 16), (12, 17), (5, 8)):
            l.rect(x, y - u, 1, 2, FUR[1])
        l.blob(14, 9 - u, 5, 4.2, skin, p=2.6, tone=0.5)
        eye(l, 11, 7 - u, 2, 3)
        eye(l, 16, 7 - u, 2, 3)
        l.rect(11, 11 - u, 7, 2, INK)
        for x in (11, 14, 17):
            l.dot(x, 11 - u, W)
        l.dot(12, 12 - u, W)
        l.dot(16, 12 - u, W)
    for x0, x1 in ((7, 4), (16, 19)):
        with part(c, 0.8) as l:
            l.tube([(x0 + 0.5, 4.6 - u), (x1, 3.6 - u), (x1 + 0.3, 2.2 - u)], 1.2, 0.6, ramp("bone"))
    with part(c, 0.7) as l:
        l.tube([(5, 11 - u), (4.4, 14 - u), (5 + swing(f, 1), 17 - u)], 2, 2.3, FUR)
        l.rect(4 + swing(f, 1), 18 - u, 3, 1, skin[2])


def wraith(c, f):
    r = hexramp("20305c", "3c5890", "6c94bc", "a4d0dc", "e4fcf4")
    y = (1, 1.6, 2, 1.6)[f]
    y = int(y)
    w = [math.sin(f * math.pi / 2 + k * 1.3) * 1.3 for k in range(6)]
    with part(c) as l:
        l.tube([(17, 13 + y), (19.6, 11 + y), (20.4, 14 + y)], 1.6, 1, r, tone=-0.3)
    with part(c, 0.4) as l:
        l.shape([(4.6, 9 + y), (19, 9 + y), (19 + w[0], 15 + y), (17 + w[1], 20.8), (14.5, 17 + y), (12 + w[2], 21.4), (9.5, 17 + y),
                 (5.5 + w[3], 21), (6, 16 + y), (2.6 + w[4] * 0.5, 18), (3.4, 13 + y)], r, dither=0.3)
        l.blob(12, 8 + y, 7, 6, r, p=2.5)
        l.shape([(9, 3 + y), (13, 2 + y), (6, 1.4 + y), (3.4, 4 + y), (6, 7 + y)], r)
        l.blob(13.4, 9.5 + y, 5, 4.6, hexramp("0a0c20", "0e1230", "141a40", "1c2450", "243064"))
        for x, ww in ((11, 2), (15, 2)):
            l.rect(x, 8 + y, ww, 3, rgba("a8fff4"))
            l.dot(x, 8 + y, W)
            l.rect(x, 11 + y, 1, 1 + f % 2, rgba("5cc2c8"))
        l.rect(13, 12 + y, 2, 1, rgba("a8fff4"))
    with part(c) as l:
        l.tube([(6, 13 + y), (5, 16 + y), (8, 16.6 + y)], 1.7, 1, r, tone=0.3)


def frost_drake(c, f):
    r = hexramp("1c2c5c", "2c5c98", "4c9cc8", "8cd4e4", "dcfcf8")
    y = (12, 11, 12, 13)[f]
    wing = (((10, 11), (6, 3), (2.4, 2.6), (3, 8)), ((10, 10), (5, 5), (2, 8), (5, 12)), ((10, 12), (5, 13), (2.4, 19), (7, 18)), ((10, 12), (5, 8), (2, 12), (5, 16)))[f]
    c.shape([(a + 8, b - 0.5) for a, b in wing] + [(16, y + 3)], r, tone=-1.4)
    c.tube([(9, y + 3), (6, y + 5), (3.6, y + 4 + (f % 2)), (2.6, y + 2 + (f % 2))], 2.4, 0.8, r, tone=-0.3)
    c.shape([(1.6, y + 3), (2.6, y - 1), (5, y + 2)], ramp("ice"), tone=0.5)
    c.blob(11.5, y + 2, 5, 4.2, r)
    c.blob(13, y + 3.4, 3, 2.8, hexramp("5c84b0", "94bcd4", "c8e4e8", "f0fcf8", "ffffff"), tone=-0.5)
    c.rect(9, y + 5, 2, 2, r[1])
    c.rect(13, y + 6, 2, 2, r[2])
    with part(c, 0.8) as l:
        l.shape(list(wing) + [(12, y + 4)], r, tone=-0.5, dither=0.05)
        l.line(*wing[0], *wing[1], r[4])
        l.line(*wing[1], *wing[2], r[4])
        l.line(*wing[1], *wing[3], r[1])
    with part(c, 0.8) as l:
        l.tube([(13, y - 4), (10, y - 8)], 1.2, 0.5, ramp("bone"))
        l.tube([(16, y - 4), (15, y - 8.5)], 1.1, 0.5, ramp("bone"), tone=-0.5)
        l.blob(15, y - 1.5, 4.6, 4.2, r, tone=0.3)
        l.blob(18.6, y + 0.4, 3, 2.3, r, tone=0.3)
        eye(l, 14, y - 3, 3, 3)
        l.dot(20, y - 1, INK)
        l.rect(17, y + 1, 5, 1, r[0])
        l.dot(19, y + 2, W)
        if f == 1:
            l.dot(21, y + 2, rgba("dcf8fc"))


def ice_golem(c, f):
    u = UP[f] - 1
    r, ice = hexramp("24386c", "3c6ca8", "68a8d4", "a8dcec", "f0ffff"), ramp("ice")

    def block(l, x, y, w, h, t=0):
        l.shape([(x, y), (x + w, y), (x + w, y + h), (x, y + h)], r, tone=t, dither=0, round_=0.75)
        l.rect(x + 1, y, w - 1, 1, r[4] if t > -0.5 else r[3])
        l.rect(x, y, 1, h - 1, r[4] if t > -0.5 else r[3])

    for x, g, t in ((13, swing(f, -1), -0.8), (6, swing(f, 1), 0)):
        block(c, x + g, 18 - (1 if (f == 1 and t < 0) or (f == 3 and t == 0) else 0), 5, 4, t)
    with part(c) as l:
        block(l, 18, 11 - u, 4, 7, -1)
    with part(c, 0.9) as l:
        block(l, 5, 9 - u, 14, 9)
        l.poly([(10, 12 - u), (12, 10 - u), (14, 12 - u), (12, 16 - u)], rgba("fff0c0"))
        l.poly([(11, 12 - u), (12, 11 - u), (14, 12 - u), (12, 15 - u)], rgba("f8a83c"))
    with part(c, 0.9) as l:
        block(l, 8, 3 - u, 10, 7, 0.2)
        eye(l, 11, 5 - u, 2, 3)
        eye(l, 15, 5 - u, 2, 3)
        l.rect(12, 8 - u, 3, 1, r[0])
    for x, h, lean in ((5, 5, -1), (8, 4, 0)):                                        # shoulder shards
        with part(c, 0.7) as l:
            l.shape([(x - 2, 10 - u), (x + lean, 10 - u - h), (x + 2, 10 - u)], ice, tone=0.5, dither=0)
    with part(c) as l:
        block(l, 2, 11 - u + swing(f, 0.6), 5, 7, 0.3)
        l.line(4, 13 - u, 5, 16 - u, r[1])


# ------------------------------------------------------------------------------ Ashen Wastes

def imp(c, f):
    r = hexramp("3c0e22", "7c1c2c", "c43c30", "ee6c44", "ffb070")
    u, s = UP[f] - 1, SQ[f]
    c.tube([(8, 17 - u), (4, 18 - u), (3, 14 - u + f % 2)], 0.9, 0.7, r)
    c.shape([(1.4, 14 - u + f % 2), (3.4, 10.4 - u + f % 2), (5.4, 14 - u + f % 2)], r, tone=0.4)
    for m in (0, 1):
        c.shape([(8 + m * 7, 14 - u), (4.6 + m * 14, 10.4 - u + (f % 2) * 2), (5.6 + m * 12, 16 - u)], ramp("dark"), tone=0.6)
    feet(c, f, 8, 12, 21, r, 3, 4, 3, 2)
    c.blob(11.5, 16 - u, 3.6 + s, 3.2, r)
    with part(c, 0.8) as l:
        l.tube([(15, 16 - u), (18.6, 14 - u)], 1.1, 1.3, r)
    with part(c, 0.7) as l:
        l.tube([(8, 6 - u), (5.6, 4.4 - u), (5.6, 2.2 - u)], 1.5, 0.7, ramp("bone"))
        l.tube([(16, 6 - u), (18.6, 4.4 - u), (18.6, 2.2 - u)], 1.4, 0.7, ramp("bone"), tone=-0.4)
        l.blob(12, 9 - u, 6.4 + s, 5 - s * 0.5, r, p=2.5, tone=0.35)
        eye(l, 10, 7 - u, 3, 3, rgba("ffe68a"), None)
        eye(l, 15, 7 - u, 2, 3, rgba("ffe68a"), None)
        l.rect(11, 8 - u, 1, 2, INK)
        l.rect(15, 8 - u, 1, 2, INK)
        l.line(9, 6 - u, 12, 7 - u, r[0])
        l.line(15, 7 - u, 17, 6 - u, r[0])
        l.rect(9, 11 - u, 8, 2, INK)
        for x in (9, 11, 13, 15):
            l.dot(x, 11 - u, W)
            l.dot(x + 1, 12 - u, W)


def magma_brute(c, f):
    u, s = UP[f] - 1, SQ[f]
    r = hexramp("1c1218", "34222a", "54383a", "7c5850", "ac8470")
    hot = (LAVA[2], LAVA[3], LAVA[4], LAVA[3])[f]

    def cracks(l, *lines):
        for pts in lines:
            for a, b in zip(pts, pts[1:]):
                l.line(a[0], a[1] - u, b[0], b[1] - u, hot)

    feet(c, f, 5, 13, 21, r, 6, 4, 1, 1)
    with part(c) as l:
        l.blob(19, 13 - u, 2.8, 5, r, tone=-0.5)
    with part(c, 0.6) as l:
        l.blob(12, 11 - u, 8.4 + s, 8, r, p=2.8)
        l.blob(12, 5 - u, 4, 2.2, LAVA, tone=0.5)                                     # open crater head
        l.blob(12, 4.6 - u, 2.4, 1.2, LAVA, tone=2)
        glow_eye(l, 10, 8 - u, 2, 2, LAVA[4], INK)
        glow_eye(l, 15, 8 - u, 2, 2, LAVA[4], INK)
        l.rect(8, 12 - u, 11, 4, INK)
        l.rect(9, 13 - u, 9, 2, LAVA[2])
        l.rect(10, 13 - u, 6, 1, LAVA[4])
        for x in (9, 12, 15, 17):
            l.dot(x, 12 - u, r[3])
            l.dot(x, 15 - u, r[3])
        cracks(l, [(5, 7), (7, 9), (6, 12)], [(6, 16), (9, 17)], [(16, 17), (18, 14)])
        l.rect(11, 16 - u, 1, 1 + (f > 1) * 1, LAVA[3])
    with part(c) as l:
        l.blob(4.8, 14 - u + swing(f, 0.6), 2.9, 5, r, tone=0.4)
        cracks(l, [(4, 12), (5, 14), (4, 16)])


def warlock(c, f):
    u = UP[f] - 1
    r = hexramp("240c2c", "48184a", "782c64", "ac4c80", "e48ca8")
    g = (0, 1, 2, 1)[f]
    sway = (0, 1, 0, -1)[f]
    with part(c) as l:
        l.tube([(14, 15 - u), (19, 14 - u)], 1.7, 1.4, r, tone=0.2)
    with part(c, 0.5) as l:
        l.shape([(8, 11 - u), (16, 11 - u), (18, 21 - abs(sway) * 0.4), (14 + sway, 20.4), (11 + sway, 21.4), (5, 21)], r, dither=0.25)
        l.rect(11, 14 - u, 2, 2, rgba("eec04a"))
        l.line(12, 16 - u, 12 + sway, 20, r[0])
    with part(c, 0.8) as l:
        l.shape([(4.6, 11 - u), (6, 6 - u), (7, 3 - u), (3, 4 - u), (4, 2 - u), (11, 2.2 - u), (15, 4 - u), (17, 11 - u), (12, 15 - u)], r, tone=0.2)
        l.blob(12, 9.6 - u, 4.2, 4, hexramp("0c0610", "100814", "160a1c", "1e0e26", "281430"))
        l.rect(10, 8 - u, 2, 3, LAVA[3])
        l.rect(14, 8 - u, 1, 3, LAVA[3])
        l.dot(10, 8 - u, LAVA[4])
        l.dot(14, 8 - u, LAVA[4])
        l.rect(11, 12 - u, 3, 1, LAVA[2])
    with part(c) as l:
        l.tube([(8, 14 - u), (6, 17 - u)], 1.8, 1.4, r, tone=0.3)
    x, y = 19.6, 9 - u
    c.shape([(x - 2.4, y + 2), (x - 2, y - 1), (x - 0.5, y - 3 - g * 0.6), (x + 0.8, y - 1), (x + 1.8, y - 2), (x + 2, y + 1), (x, y + 3.4)], LAVA, tone=-0.4)
    c.blob(x - 0.2, y + 1, 1.2, 1.2, LAVA, tone=2)


def phoenix(c, f):
    r = hexramp("5a1226", "a82c22", "e8622a", "f8a83c", "ffe68a")
    y = (11, 10, 9, 10)[f]
    for k in (-1, 1, 0):                                                              # flame tail
        e = math.sin(f * 1.57 + k) * 0.8
        with part(c, 0.5) as l:
            l.tube([(11.5, y + 4), (11 + k * 2, y + 7), (10.5 + k * 3.6 + e, 20.4 - abs(k) * 1.4)], 1.6, 0.7, r, tone=0.3 - abs(k))
            l.dot(10.5 + k * 3.6 + e, 20 - abs(k) * 1.4, rgba("6a9ce8"))
    el, tip, hem = (((7, 5), (3.4, 2.6), 9), ((7, 6), (2.6, 7), 14), ((8, 10), (3.4, 16.4), 14), ((7, 8), (2.6, 11.6), 15))[f]
    for m in (-1, 1):
        X = lambda v: 12 + m * (12 - v)
        pts, n = [(X(10), y - 2), (X(el[0]), el[1]), (X(tip[0]), tip[1])], 3
        for k in range(n):                                                            # ragged feathers
            t = (k + 0.5) / n
            pts += [(X(tip[0] + 0.4 + t * 5), tip[1] + (hem - tip[1]) * t + 4), (X(tip[0] + 1.6 + t * 5), tip[1] + (hem - tip[1]) * t + 1.4)]
        with part(c, 0.8) as l:
            l.shape(pts + [(X(10), y + 4)], r, tone=-0.6 if m > 0 else 0, dither=0.05)
            l.line(X(10), y - 2, X(el[0]), el[1], r[4])
            l.line(X(el[0]), el[1], X(tip[0]), tip[1], r[4])
            l.line(X(9), y + 1, X(tip[0] + 2), (tip[1] + hem) / 2, r[1])
    with part(c, 0.85) as l:
        l.blob(12, y + 2, 3.8, 4.4, r, tone=0.1)
        l.blob(12.6, y + 3.4, 2, 2.4, r, tone=1.4)
    with part(c, 0.7) as l:
        for x, h in ((9.6, 6), (11.4, 7.4), (13.6, 6.6)):                             # crest
            l.tube([(12.4, y - 3), (x, y - h)], 1, 0.6, ramp("blood"), tone=0.8)
        l.blob(12.6, y - 2, 3.7, 3.4, r, tone=0.5)
        l.rect(11, y - 3, 2, 3, INK)
        l.rect(15, y - 3, 1, 3, INK)
        l.dot(11, y - 3, W)
        l.rect(14, y, 3, 1, rgba("e8d8b0"))
        l.rect(15, y + 1, 2, 1, rgba("a08468"))


# -------------------------------------------------------------------------------- the Hollow

def sporeling(c, f):
    u, s = UP[f] - 1, SQ[f]
    cap, stem = hexramp("3c1440", "7a2c5c", "c0506c", "ec8a80", "fcd0b0"), hexramp("6a5060", "a48c88", "d4c0a8", "f0e4c8", "fffaea")
    feet(c, f, 8, 13, 21, ramp("cloth"), 3, 2, 2, 1)
    with part(c) as l:
        l.blob(12, 15 - u, 5 + s, 4.6, stem, p=2.6, tone=0.5)
        eye(l, 10, 13 - u, 3, 4)
        eye(l, 15, 13 - u, 2, 4)
        l.rect(12, 17 - u, 3, 1, rgba("8a3344"))
        l.rect(8, 16 - u, 2, 1, rgba("f0b0a0"))
    with part(c, 0.9) as l:
        top = 10 - u
        l.blob(12, top + 1, 8.6 + s, 7 - s, cap, clip=lambda x, y: y < top + 2)
        for x, y, w in ((7, 6, 2), (12, 4, 3), (16, 7, 2), (4, 9, 1)):
            l.rect(x, y - u, w, 2 if w > 1 else 1, stem[4])
            l.rect(x, y - u + 1, w, 1, stem[3])
    for k in range(3):                                                               # spores
        x, y = (3, 21, 18)[k], (15, 14, 18)[k] - (f + k) % 4
        c.dot(x, y, rgba("e0f47c"))


def shroomer(c, f):
    u, s = UP[f] - 1, SQ[f]
    cap, stem = hexramp("2c2034", "5c3c3c", "94643c", "c89850", "f0d088"), hexramp("5c4a58", "94807c", "c8b49c", "ecdcbc", "fff8e0")
    feet(c, f, 6, 13, 21, stem, 5, 3, 1, 1)
    with part(c) as l:
        l.tube([(17, 12 - u), (20, 14 - u), (19.6 - swing(f, 1), 17 - u)], 1.6, 2.2, stem, tone=-0.7)
    with part(c) as l:
        l.blob(12, 14 - u, 6.6 + s, 5.6, stem, p=2.8)
        for x, y in ((7, 17), (10, 18), (15, 17)):
            l.rect(x, y - u, 2, 1, stem[1])
        eye(l, 11, 12 - u, 2, 3)
        eye(l, 15, 12 - u, 2, 3)
        l.line(10, 11 - u, 12, 12 - u, stem[0])
        l.line(15, 12 - u, 17, 11 - u, stem[0])
        l.rect(11, 16 - u, 6, 1, INK)
        l.dot(12, 16 - u, W)
        l.dot(15, 16 - u, W)
    with part(c, 0.9) as l:                                                          # heavy layered cap
        l.blob(12, 9 - u, 9.8, 4, cap, clip=lambda x, y: y < 11 - u)
        l.blob(11.6, 6.6 - u, 7.6, 4.8, cap, clip=lambda x, y: y < 8 - u, tone=0.2)
        for x in range(3, 21, 2):
            l.over_opaque(x, 10 - u, cap[0])
        for x, y in ((6, 5), (11, 3), (15, 6), (4, 8), (17, 8)):
            l.rect(x, y - u, 2, 1, ramp("toxic")[3])
            l.rect(x, y - u + 1, 2, 1, ramp("toxic")[1])
    with part(c) as l:
        l.tube([(6, 13 - u), (4.2, 15 - u), (4.9 + swing(f, 0.6), 17 - u)], 1.6, 2.2, stem)


def moth(c, f):
    r, fuzz = hexramp("203c48", "3c7468", "74ac7c", "b4dc98", "ecf8c4"), hexramp("5c4c5c", "988484", "d0c0ac", "f0e6d0", "ffffff")
    y = (12, 12, 11, 12)[f]
    top, low, reach = ((2.6, 19), (4.6, 20), (9, 21), (6, 20.4))[f] + ((2.4, 2.8, 4.4, 2.8)[f],)
    for m in (1, -1):
        X = lambda v: 12 + m * (12 - v)
        t = -0.8 if m > 0 else 0
        with part(c, 0.6) as l:                                                       # hind wing
            l.shape([(X(11), y + 2), (X(5.4), y + 3), (X(4.4), low - 1), (X(6), low + 1), (X(7.4), low - 2), (X(10.6), y + 5)], r, tone=t - 0.7, dither=0.05)
        with part(c, 0.8) as l:                                                       # fore wing with an eye on it
            l.shape([(X(11), y - 1), (X(7), top + 0.6), (X(reach), top), (X(reach + 0.4), y + 1), (X(5.6), y + 4.6), (X(11), y + 3)], r, tone=t, dither=0.05)
            l.line(X(10) - (m < 0), y - 1, X(reach + 1) - (m < 0), top + 1.5, r[1])
            ox, oy = X(6.2), (top + y) / 2 + 1.6
            l.blob(ox, oy, 2.2, 2.2, hexramp("3c1028", "6a1c38", "9c3040", "c04c48", "c04c48"))
            l.rect(ox - 1, oy - 1, 2, 2, rgba("fcd870"))
            l.dot(ox - (m < 0), oy, INK)
    with part(c, 0.9) as l:
        l.blob(12, y + 4.4, 2, 4, fuzz, tone=-0.6)
        l.rect(10, y + 5, 4, 1, r[1])
        l.rect(10, y + 7, 4, 1, r[1])
        for m in (-1, 1):                                                             # feathery antennae
            a, b = round(12 - (m < 0) + m * 2), y - 5
            for k, (dx, dy) in enumerate(((0, 0), (m, -1), (2 * m, -2), (3 * m, -2))):
                if b + dy > 1:
                    l.dot(a + dx, b + dy, fuzz[3])
                    l.dot(a + dx, b + dy + 1, fuzz[1])
        l.blob(12, y - 1.5, 3, 2.9, fuzz, dither=0.4, tone=0.3)
        l.rect(10, y - 3, 2, 3, INK)
        l.rect(13, y - 3, 1, 3, INK)
        l.dot(10, y - 3, W)
        l.dot(13, y - 3, W)


def snail(c, f):
    s = (0, 1, 2, 1)[f]
    body, shell = hexramp("3c3848", "6c6c64", "a0a47c", "ccd09c", "f0f4c8"), hexramp("401c30", "7c3840", "b86848", "e4a05c", "fcdc98")
    c.blob(11 + s * 0.5, 19.4, 9 + s * 0.5, 2.8, body, p=3, clip=lambda x, y: y < 21.9)
    c.tube([(15, 19), (18, 16), (17.4, 12.6)], 2.8, 3.4, body, tone=0.2)
    for x, d in ((16, 0), (19.6, 1)):
        c.tube([(x, 11), (x + 0.6, 7 + (f + d) % 2)], 0.8, 0.8, body)
        with part(c, 0.9) as l:
            l.blob(x + 0.8, 5.6 + (f + d) % 2, 1.7, 1.8, hexramp("8a7a7c", "c8b8ac", "f0e6d4", "ffffff", "ffffff"))
            l.rect(x + 0.6, 5 + (f + d) % 2, 2, 2, INK)
    c.rect(17, 14, 4, 1, body[0])
    c.dot(17, 13, rgba("ec86a0"))
    with part(c, 0.9) as l:                                                          # spiral shell
        cy = 12.6 + (f == 0) * 0.4
        l.blob(9, cy, 6.9, 6.7, shell)
        for k in range(46):
            a = k * 0.24 + 0.5
            q = 5.4 - k * 0.115
            l.dot(9 + math.cos(a) * q - 0.5, cy + math.sin(a) * q - 0.5, shell[0 if a < 6 else 1])
        l.rect(5, 7 + (f == 0), 2, 1, W)
        l.dot(4, 8 + (f == 0), W)
        l.stamp(10, 15, ["m.m", "mmm", ".m."], {"m": ramp("leaf")[3]})
    c.rect(2, 21, 4 + s, 1, rgba("d8f0b8"))


# ------------------------------------------------------------------------------ the Cemetery

def skull(l, x, y, rx, ry, r=None, jaw=0, eye_c=None):
    """Big cute skull centred on x, y, looking right."""
    r, ex, y = r or ramp("bone"), round(x - rx * 0.3), round(y)
    fx = ex + max(4, round(rx * 0.8))
    l.rect(x - rx * 0.45, y + ry - 1, rx * 1.4, 3 + jaw, r[2])
    l.rect(x - rx * 0.45, y + ry - 1, rx * 1.4, 1, r[3])
    l.blob(x, y, rx, ry, r, p=2.4)
    l.rect(ex, y - 1, 3, 4, INK)
    l.rect(fx, y - 1, 2, 4, INK)
    l.dot(ex, y - 1, r[3])
    if eye_c:
        l.dot(ex + 1, y + 1, eye_c)
        l.dot(fx, y + 1, eye_c)
    l.dot(ex + 3, y + 3, r[0])
    for k in range(int(rx * 1.4)):
        if k % 2:
            l.rect(x - rx * 0.45 + k, y + ry, 1, 2 + jaw, r[0])


def skeleton(c, f):
    u = UP[f] - 1
    r = ramp("bone")
    for x, p, t in ((13, 2, 1), (9, 0, 0)):
        d = swing(f, 2, p)
        lift = 1 if (f == 1 and p == 2) or (f == 3 and p == 0) else 0
        c.line(x, 17 - u, x + d, 20 - lift, r[2 + (t == 0)], 1)
        c.rect(x + d, 21 - lift, 3, 1, r[3 - t])
    c.rect(11, 13 - u, 2, 5, r[2])
    for k, w in ((14, 8), (16, 7)):
        c.rect(8, k - u, w, 1, r[4])
        c.dot(8 + w - 1, k - u, r[1])
    c.rect(9, 18 - u, 5, 1, r[2])
    with part(c) as l:                                                               # a femur to hit people with
        l.tube([(16, 17 - u), (20, 11 - u)], 0.9, 0.9, r)
        l.rect(19, 9 - u, 2, 2, r[4])
        l.rect(21, 10 - u, 1, 2, r[3])
        l.line(14, 14 - u, 16, 16 - u, r[3])
        l.rect(16, 15 - u, 2, 2, r[4])
    c.line(8, 14 - u, 5, 16 - u, r[2])
    c.line(5, 16 - u, 6 + swing(f, 1), 18 - u, r[3])
    with part(c, 0.8) as l:
        skull(l, 11.5, 7 - u, 6.6, 4.8, jaw=f % 2 - 1)
        l.line(7, 4 - u, 9, 6 - u, r[1])
        l.dot(9, 4 - u, r[1])


def zombie(c, f):
    u, s = UP[f] - 1, SQ[f]
    shirt = hexramp("22283c", "3c4c60", "5c7484", "88a0a0", "bcccb8")
    foot(c, 13 - swing(f, 1), 21, ROT, 4, 3, -1)
    foot(c, 6 + swing(f, 2), 21, ROT, 4, 3)
    with part(c) as l:
        l.blob(10.6, 16 - u, 4.4 + s, 3.8, shirt, p=3)
        l.shape([(7, 18 - u), (9, 18 - u), (8, 21 - u)], shirt, tone=-0.6)
        l.rect(12, 16 - u, 2, 2, ROT[2])
    for dy, t in ((0.6, -0.8), (2.4, 0.4)):                                          # arms straight ahead
        with part(c) as l:
            l.tube([(12, 14 - u + dy), (17, 13 - u + dy)], 1.5, 1.5, shirt, tone=t)
            l.tube([(17, 13 - u + dy), (20.6, 12.4 - u + dy + f % 2 * 0.6)], 1.2, 1.3, ROT, tone=t)
    with part(c, 0.7) as l:
        l.blob(10.6, 8 - u, 6.4 + s, 5.6 - s * 0.5, ROT, p=2.7, tone=0.2)
        l.shape([(5, 5 - u), (6, 2 - u), (12, 2 - u), (10, 4 - u), (7, 6 - u)], ramp("pink"), tone=-0.6)   # exposed brain
        l.line(6, 4 - u, 9, 3 - u, ramp("pink")[1])
        eye(l, 9, 7 - u, 3, 4)
        l.rect(14, 7 - u, 2, 2, INK)
        l.line(15, 9 - u, 16, 11 - u, rgba("a82a2a"))
        l.blob(16, 12 - u + f % 2 * 0.5, 1.6, 1.6, hexramp("a07078", "d8b8b0", "fff4e8", "ffffff", "ffffff"))
        l.dot(16, 12 - u, INK)
        l.rect(9, 12 - u, 4, 1, INK)
        for x in (5, 6, 7):
            l.dot(x, 9 - u, ROT[0])
        l.dot(5, 8 - u, ROT[0])
        l.dot(7, 10 - u, ROT[0])


def ghoul(c, f):
    r = hexramp("2c2444", "544c74", "8c84a0", "bcb8bc", "ece8d4")
    u = UP[f]
    d = swing(f, 2)
    with part(c) as l:                                                               # far arm
        l.tube([(13, 12 - u), (16 - d * 0.5, 15), (18 - d, 20.4)], 1.5, 1.1, r, tone=-1)
    c.tube([(5.4, 14 - u), (4.2, 17), (4.6 + d, 20.4)], 1.7, 1.2, r, tone=-0.6)
    c.tube([(6, 14 - u), (8, 18), (6 - d, 20.4)], 1.7, 1.3, r)
    c.blob(8, 12.4 - u, 6, 4.6, r)
    for k, (x, y) in enumerate(((4, 9), (6, 8), (8, 7), (10, 7))):                    # spine
        c.rect(x, y - u, 1, 2, r[4])
        c.dot(x + 1, y - u + 1, r[1])
    for x in (7, 9, 11):
        c.line(x, 13 - u, x - 1, 15 - u, r[1])
    with part(c, 0.8) as l:
        l.shape([(11, 8 - u), (7.4, 3.6 - u), (14, 5 - u)], r, tone=0.3)
        l.blob(15.4, 9 - u, 5.6, 4.8, r, p=2.5, tone=0.2)
        eye(l, 14, 6 - u, 2, 3, rgba("f0e040"), None)
        eye(l, 18, 6 - u, 2, 3, rgba("f0e040"), None)
        l.rect(15, 7 - u, 1, 2, INK)
        l.rect(19, 7 - u, 1, 2, INK)
        l.rect(12, 11 - u, 9, 2 + f % 2, rgba("5a1022"))
        for x in range(12, 21, 2):
            l.dot(x, 11 - u, W)
            l.dot(x + 1, 12 - u + f % 2, W)
        l.rect(15, 13 - u + f % 2, 2, 1 + f % 2, rgba("c65a5e"))
    with part(c) as l:
        l.tube([(11, 13 - u), (12 + d * 0.5, 16), (14 + d, 20)], 1.7, 1.2, r, tone=0.4)
        for k in (0, 2, 4):
            l.dot(13 + d + k, 21, W)
        l.rect(13 + d, 20, 4, 1, r[3])


def banshee(c, f):
    r, hair = hexramp("2c3c5c", "4c7480", "84b4a8", "c0e4c8", "f4fff0"), hexramp("2a1c48", "46346e", "685898", "9084bc", "c4bce0")
    y = (1, 0, 1, 2)[f]
    w = [math.sin(f * math.pi / 2 + k) * 1.2 for k in range(6)]
    for k, (x0, yy) in enumerate(((7, 5), (6, 7), (6, 9), (7, 11))):                   # hair streaming behind
        c.tube([(9, yy + y - 1), (x0, yy + y), (2.8, yy + 2 + k * 1.5 + y + w[k])], 1.7, 0.8, hair, tone=-0.3 * (k % 2))
    with part(c, 0.5) as l:
        l.shape([(9, 13 + y), (16, 13 + y), (17, 17 + y), (14 + w[1], 19 + y), (12, 17.6 + y), (9 + w[2], 19.9 + y), (7, 18 + y), (4 + w[3], 19.6 + y)], r, dither=0.35)
    for x, t in ((17.4, -0.4), (10, 0.4)):
        with part(c) as l:
            l.tube([(12 + (t < 0) * 2, 14 + y), (x, 16 + y), (x + 2.4, 14.6 + y)], 1.1, 1, r, tone=t)
    with part(c, 0.6) as l:
        l.blob(13, 8 + y, 6, 6, r, p=2.4, tone=0.4)
        l.shape([(6, 9 + y), (7, 3 + y), (13, 2 + y), (19, 5 + y), (13, 5 + y), (9, 8 + y), (8, 13 + y)], hair)
        l.rect(11, 6 + y, 2, 3, INK)
        l.rect(16, 6 + y, 2, 3, INK)
        l.line(11, 9 + y, 11, 11 + y, rgba("3c6478"))
        l.line(17, 9 + y, 17, 11 + y, rgba("3c6478"))
        l.ellipse(14.5, 11.5 + y, 1.9, 2.2 + (f % 2) * 0.4, INK)
        l.dot(14, 13 + y, rgba("8a3344"))
    if f % 2:
        for a, b in ((21, 8), (21, 12)):
            c.rect(a, b + y, 1, 2, r[4])


# ------------------------------------------------------------------------- the Sunken Ruins

def fishman(c, f):
    u, s = UP[f] - 1, SQ[f]
    r, fin = hexramp("142c40", "1c5464", "348c84", "74c498", "ccf0b4"), hexramp("4a1a34", "94343c", "dc6440", "f8a458", "ffe09c")
    feet(c, f, 7, 11, 21, fin, 4, 2)
    c.line(19, 5 - u, 19, 20, ramp("gold")[2])
    c.stamp(17, 2 - u, ["g.g.g", "g.g.g", "ggggg"], {"g": ramp("gold")[3]})
    with part(c) as l:
        l.blob(10, 16 - u, 4 + s, 3.8, r)
        l.blob(11.6, 16.6 - u, 2.2, 2.8, hexramp("5c7c74", "94b494", "ccdcb0", "f0f4d0", "ffffff"))
    with part(c) as l:
        l.tube([(12, 15 - u), (18, 15 - u)], 1.2, 1.4, r)
    with part(c, 0.7) as l:
        l.shape([(6, 7 - u), (2, 3.6 - u + f % 2), (3.4, 8 - u), (2, 12 - u - f % 2), (7, 11 - u)], fin)
        l.shape([(7, 5 - u), (9, 1.8 - u + 0.2), (13, 2 - u), (13, 6 - u)], fin, tone=0.3)
        l.blob(11, 9 - u, 6.6, 5, r, p=2.2, tone=0.2)
        l.rect(13, 11 - u, 5, 1, rgba("6a1c2c"))
        l.rect(17, 10 - u, 1, 1, r[0])
        for x, y in ((6, 9), (8, 11), (6, 12), (9, 6)):
            l.dot(x, y - u, r[1])
        l.blob(12.6, 7 - u, 3, 3, hexramp("8a8050", "d4c46c", "fcf4ac", "ffffe0", "ffffff"))
        l.rect(12, 6 - u, 3, 3, INK)
        l.dot(12, 6 - u, W)
        l.rect(8, 9 - u, 1, 3, r[0])


def crab(c, f):
    r = hexramp("4a1430", "942c3c", "d85440", "f49058", "ffd49c")
    u = UP[f]
    for k in range(3):
        for m in (-1, 1):
            lift = 1.4 if (k + f + (m > 0)) % 2 else 0
            c.tube([(12 + m * 5, 16 - u), (12 + m * (7.6 + k * 0.7), 15 + k - u * 0.5), (12 + m * (5.6 + k * 1.8), 20.8 - lift)], 0.9, 0.6, r, tone=-0.6)
    snap = (0, 1, 0, 1)[f]
    for m, t in ((1, -0.4), (-1, 0.3)):
        with part(c, 0.8) as l:
            l.tube([(12 + m * 6, 14 - u), (12 + m * 8.6, 11 - u), (12 + m * 7.4, 8 - u)], 1.3, 1.3, r, tone=t)
            l.blob(12 + m * 6.8, 5.8 - u + 1, 3, 3.4, r, tone=t)
            l.poly([(12 + m * 6.4, 6 - u), (12 + m * (6 - snap), 2 - u), (12 + m * (8 + snap), 2 - u)], (0, 0, 0, 0))
    with part(c, 0.8) as l:
        l.blob(12, 16 - u, 7.4, 4.2, r, p=2.6)
        l.rect(8, 19 - u, 8, 1, r[1])
        for x, y in ((6, 14), (17, 14), (12, 13)):
            l.dot(x, y - u, r[4])
        for x in (10, 14):
            l.rect(x, 9 - u, 1, 4, r[2])
        l.rect(11, 17 - u, 4, 1, INK)
        l.dot(11, 18 - u, rgba("dcf8fc"))
        l.dot(14, 18 - u, rgba("dcf8fc"))
    for x in (9, 13):
        with part(c, 0.9) as l:
            l.blob(x + 1.5, 9 - u, 2, 2.4, hexramp("a07078", "e0c8b8", "fff8ec", "ffffff", "ffffff"))
            l.rect(x + 1, 8 - u, 2, 3, INK)
            l.dot(x + 1, 8 - u, W)


def siren(c, f):
    skin, hair = hexramp("3c4468", "64849c", "9cc4bc", "d0ecd0", "f8fff0"), hexramp("401848", "84307c", "c85890", "f094a0", "ffd0bc")
    tail = hexramp("142850", "1c5c7c", "2c9c94", "74d4a4", "d8f8c0")
    u = UP[f]
    w = math.sin(f * math.pi / 2) * 1.4
    c.tube([(12, 14 - u), (13, 18), (8, 19.6), (4.6, 17.6 + w * 0.4)], 3, 1.4, tail)
    c.shape([(5.4, 18 + w * 0.4), (2, 17 + w), (2.4, 13 + w), (4.6, 15.4 + w), (7, 13.6 + w), (6.4, 17)], tail, tone=0.3)
    for x, y in ((11, 17), (13, 16), (9, 19), (13, 19)):
        c.dot(x, y, tail[1])
    c.tube([(8, 8 - u), (5.6, 12 - u), (6.4 + w * 0.4, 16 - u)], 2.6, 1.6, hair, tone=-0.5)
    with part(c, 0.6) as l:
        l.blob(12.6, 13.4 - u, 2.8, 2.8, skin)
        l.rect(11, 13 - u, 2, 2, rgba("f8a458"))
        l.rect(14, 13 - u, 1, 2, rgba("f8a458"))
    with part(c) as l:
        l.tube([(14, 13 - u), (18, 13 - u), (19.6, 10 - u)], 1, 1, skin)
    with part(c, 0.6) as l:
        l.blob(12.8, 7.8 - u, 5.4, 5, skin, p=2.5, tone=0.4)
        l.shape([(6, 12 - u), (5.4, 6 - u), (8, 3 - u), (13, 2 - u + 0.8), (18, 4 - u), (18.6, 7 - u), (14, 5 - u), (10, 6 - u), (9, 9 - u), (9, 14 - u)], hair)
        eye(l, 11, 7 - u, 3, 4, rgba("1c2c54"))
        eye(l, 16, 7 - u, 2, 4, rgba("1c2c54"))
        l.rect(14, 12 - u, 2, 1, rgba("a82a4a"))
        if f in (1, 2):
            l.rect(14, 11 - u, 2, 2, rgba("5a1030"))
        l.stamp(6, 4 - u, [".y.", "yoy", ".y."], {"y": rgba("fcd870"), "o": rgba("f0783c")})
    if f in (1, 2):                                                                   # a note of her song
        c.stamp(20, 3 + f, ["nn", "n.", "n."], {"n": rgba("ffd0bc")})


def jelly(c, f):
    r = hexramp("4c2c80", "7c54b4", "b488d8", "dcb8ec", "fceaff")
    top = (5, 4, 4, 5)[f]
    rx = (8, 7.4, 6.8, 7.6)[f]
    for k, x in enumerate((6, 9, 12, 15, 18)):
        w = math.sin(f * math.pi / 2 + k * 1.1) * 1.4
        x = 12 + (x - 12) * rx / 8
        c.tube([(x, 11), (x + w, 15), (x - w, 18), (x + w * 0.6, 20.8 - (k % 2) * 1.5)], 1.1, 0.6, r if k % 2 else ramp("pink"), tone=-0.2)
    with part(c, 0.8) as l:
        l.blob(12, top + 6, rx + 1.6, 7.6, r, p=2.3, clip=lambda x, y: y < 13)
        for x in range(2, 22):
            if x % 3 == 0:
                l.over_opaque(x, 12, (0, 0, 0, 0))
            l.over_opaque(x, 11, r[1] if x % 3 else r[0])
        l.ellipse(9, top + 2, 2.4, 1.2, W)
        l.blob(14.6, top + 2.4, 2, 1.5, ramp("pink"), tone=0.8)
        eye(l, 10, top + 3, 3, 4)
        eye(l, 15, top + 3, 2, 4)
        l.rect(12, top + 7 - (top > 4), 2, 1, r[0])


# ------------------------------------------------------------------------------- the Foundry

def cogling(c, f):
    u = UP[f] - 1
    r, iron = ramp("gold"), ramp("iron")
    feet(c, f, 7, 12, 21, iron, 4, 3)
    a0 = f * math.pi / 16
    y = 10 - u
    for k in range(8):
        a = a0 + k * math.pi / 4
        c.tube([(12, y), (12 + math.cos(a) * 8, y + math.sin(a) * 7.6)], 1.9, 1.6, r, tone=-0.5)
    c.blob(12, y, 6.8, 6.6, r)
    with part(c, 0.8) as l:
        l.blob(12.6, y, 4.6, 4.4, iron, tone=-0.6)
        l.blob(12.8, y, 3.4, 3.4, hexramp("a07078", "e0c8b8", "fff8ec", "ffffff", "ffffff"))
        eye(l, 13, y - 2, 3, 4)
    c.line(9, y - 5, 13, y - 4, r[0])                                                 # cross brow
    c.line(14, y - 4, 16, y - 5, r[0])
    c.rect(11, y + 5, 4, 1, r[0])
    for x, t in ((4, 0), (20, 0)):
        c.over_opaque(x, y, iron[4])


def steam_tank(c, f):
    iron, brass, rust = ramp("iron"), ramp("gold"), hexramp("35191e", "64302a", "984c34", "c47c50", "e8b48a")
    b = f % 2
    puff = f * 1.2
    c.blob(6 - puff * 0.5, 4.8 - puff * 0.5 + 1, 1.8 + puff * 0.2, 1.6, ramp("stone"), tone=0.8)
    with part(c) as l:
        l.shade_box(6, 5 + b, 3, 6, rust)
        l.rect(5, 5 + b, 5, 1, rust[3])
    with part(c) as l:                                                               # barrel
        l.tube([(14, 12 + b), (20, 11 + b)], 1.7, 1.7, iron)
        l.rect(20, 9 + b, 2, 5, iron[3])
        l.rect(21, 11 + b, 1, 2, INK)
    with part(c, 0.9) as l:
        l.blob(11, 12 + b, 6.8, 6.2, rust, p=2.5, tone=0.2)
        for x, y in ((6, 9), (9, 7), (14, 7), (6, 14)):
            l.dot(x, y + b, brass[4])
        glow_eye(l, 10, 10 + b, 2, 2, rgba("ffe68a"), INK)
        glow_eye(l, 14, 10 + b, 1, 2, rgba("ffe68a"), INK)
        l.line(8, 8 + b, 11, 9 + b, rust[0])
        l.rect(8, 14 + b, 7, 1, INK)
        for x in (9, 11, 13):
            l.dot(x, 14 + b, iron[4])
    with part(c, 0.9) as l:                                                          # treads
        l.blob(12, 18.4, 9.4, 3.6, ramp("dark"), p=3, tone=0.8)
        for k in range(-1, 11):
            x = 2 + k * 2 + (f % 2)
            l.over_opaque(x, 15, iron[2])
            l.over_opaque(x, 21, iron[2])
        for x in (5, 10, 15):
            l.blob(x + 1.5, 18.5, 2, 2, brass)
            l.dot(x + 1 + (f in (1, 2)), 18 + (f in (2, 3)), INK)


def drone(c, f):
    iron, red = ramp("iron"), ramp("blood")
    y = (11, 10, 11, 12)[f]
    span = (9, 3, 8, 5)[f]
    c.rect(12 - span, y - 8, span * 2, 1, iron[4])                                     # rotor
    c.rect(12 - span, y - 7, span * 2, 1, iron[2])
    c.rect(11, y - 8, 2, 4, ramp("gold")[2])
    for m in (-1, 1):
        c.tube([(12 + m * 4, y + 4), (12 + m * 5.6, y + 7), (12 + m * 4, y + 9.4)], 0.9, 0.8, iron, tone=-0.5)
    with part(c, 0.8) as l:
        for x, t in ((3.6, 0), (20, -0.8)):
            l.blob(x, y, 1.8, 2.6, ramp("gold"), tone=t)
        l.blob(12, y, 7.4, 6, iron, p=2.4)
        l.rect(5, y + 2, 14, 1, iron[1])
        l.rect(6, y + 3, 12, 1, ramp("gold")[2])
    with part(c, 0.9) as l:
        l.blob(13.4, y - 0.4, 3.9, 3.7, ramp("dark"))
        l.blob(13.6, y - 0.4, 2.7, 2.6, red, tone=0.8 + (f % 2) * 0.8)
        l.dot(12, y - 2, W)
        l.rect(14, y - 1, 1, 2, rgba("3a0d18"))
    if f % 2 == 0:
        c.dot(7, y - 3, rgba("9ccc3e"))


def saboteur(c, f):
    u, s = UP[f] - 1, SQ[f]
    fur, coat = hexramp("2c2230", "4c3c48", "786268", "a88e88", "d8c4b0"), hexramp("3c2a1c", "6c4c24", "a0782c", "d0a844", "f4dc84")
    feet(c, f, 7, 12, 21, ramp("pink"), 4, 2, 3)
    c.tube([(7, 17 - u), (3.6, 18 - u), (3, 15 - u - f % 2)], 0.8, 0.6, ramp("pink"))
    with part(c) as l:
        l.blob(10.6, 16 - u, 4.4 + s, 3.8, coat, p=2.8)
        l.line(8, 13 - u, 13, 18 - u, coat[0])
    with part(c, 0.7) as l:
        for x, t in ((6, 0), (12.6, -0.3)):
            l.blob(x, 4.8 - u, 2.8, 2.8, fur, tone=t)
            l.blob(x + 0.3, 5 - u, 1.6, 1.6, ramp("pink"))
        l.blob(10, 9 - u, 5.6, 4.8, fur, p=2.4, tone=0.3)
        l.shape([(13, 7 - u), (19.4, 10 - u), (18, 12 - u), (12, 13 - u)], fur, tone=0.5)
        l.rect(18, 9 - u, 2, 2, ramp("pink")[3])
        l.rect(5, 7 - u, 10, 1, INK)                                                  # goggles
        for x, w in ((8, 4), (13, 3)):
            l.rect(x, 6 - u, w, 4, coat[3])
            l.rect(x + 1, 7 - u, w - 1, 2, rgba("5cc2a0"))
            l.dot(x + 1, 7 - u, W)
        l.rect(16, 12 - u, 1, 2, W)
    with part(c, 1) as l:                                                            # the bomb
        l.blob(17, 17 - u, 3.8, 3.6, ramp("dark"), tone=0.8)
        l.dot(15, 15 - u, W)
        l.line(18, 13 - u, 20, 12 - u, ramp("bone")[2])
    k = (rgba("fff4a8"), rgba("f8a83c"), rgba("ffffff"), rgba("f07a2a"))[f]
    c.stamp(19, 10 - u, [".s.", "sws", ".s."], {"s": k, "w": W})
    with part(c) as l:
        l.tube([(11, 15 - u), (14, 18 - u)], 1.1, 1.2, fur)


# --------------------------------------------------------------------------------- the Abyss

def void_spawn(c, f):
    s = (1.2, -0.6, 0.4, -1)[f]
    top = 10.6 - UP[f] + s * 0.5
    for x, h, w in ((4.6, 18, 2), (9, 20, 2.2), (14, 19.4, 2.4), (18.6, 18.4, 2)):     # oozing feet
        c.tube([(x, 14), (x + swing(f, 1, int(x)) * 0.6, h)], w, w * 0.9, VOID, tone=-0.2)
    c.blob(11.8, top + 3, 8.2 + s * 0.6, 8 - s * 0.6, VOID, p=2.3, tone=0.2, dither=0.3)
    for x, y, h in ((5, 3.6, 3), (17, 4.4, 2.6)):
        c.tube([(x + 2, top - 1), (x, top - y)], 1.6, 0.5, VOID)
    wht = rgba("f0e4ff")
    t = round(top)
    for x, y, w, h in ((9, t - 1, 4, 5), (15, t, 3, 4), (6, t + 2, 2, 2), (13, t + 5, 2, 2), (7, t - 3, 2, 1), (18, t + 5, 1, 1)):
        c.rect(x, y, w, h, wht)
        if w > 2:
            c.dot(x, y, VOID[2])
            c.dot(x + w - 1, y + h - 1, rgba("b89cdc"))
            c.rect(x + 1 + (w > 3), y + 1, 2, h - 2, INK)
        elif w > 1:
            c.dot(x + 1, y + h - 1, INK)
    for k, x in enumerate((5, 16)):
        c.dot(x, 19 - (f + k * 2) % 4, rgba("a478e0"))


def eyeball(c, f):
    y = (11, 10, 11, 12)[f]
    white = hexramp("7a4c6c", "bc8c98", "e8ccc4", "fcf0e4", "ffffff")
    w = [math.sin(f * math.pi / 2 + k * 1.2) * 1.3 for k in range(3)]
    for k, (a, b) in enumerate(((4, 6), (2.6, 2), (4, 10))):                           # torn nerve
        c.tube([(7, y + 2), (5, y + 4 + (k - 1) * 1.2), (a, y + b + w[k] + 1)], 1.6, 0.7, ramp("blood"), tone=0.2 - k * 0.3)
    flap = (-5, -1, 3, 0)[f]
    with part(c, 0.7) as l:
        l.shape([(9, y - 5), (5, y - 5.6 + flap * 0.7), (2.4, y - 4 + flap), (5.6, y - 2 + flap * 0.4), (8, y - 1)], ramp("purple"), tone=0.3, dither=0)
    with part(c, 0.9) as l:
        l.blob(13, y, 7.6, 7.4, white, tone=0.2)
        for a, b, d, e in ((8, 4, 10, 2), (7, 1, 9, 1), (10, 6, 12, 5), (8, -4, 10, -3), (17, 5, 16, 4)):
            l.line(a, y + b, d, y + e, rgba("c84a52"))
        l.blob(15.4, y + 0.2, 4.2, 4.6, hexramp("1c3a24", "2c6a34", "4ca83c", "8cd84c", "d0f878"), tone=-0.2)
        l.blob(16, y + 0.2, 2.2, 3, hexramp("120a12", "120a12", "120a12", "120a12", "120a12"))
        l.rect(14, y - 3, 2, 2, W)
        l.shape([(6, y - 3), (9, y - 7), (14, y - 8), (19, y - 6), (21, y - 2), (16, y - 5), (10, y - 4)], ramp("flesh"), tone=0.2)   # lid
    if f == 2:
        c.rect(13, y + 7, 2, 2, rgba("8ccce8"))


def tentacle(c, f):
    r = hexramp("2a1048", "54207a", "8c3ca4", "c468c0", "f4a8d4")
    w = math.sin(f * math.pi / 2) * 1.8
    v = math.cos(f * math.pi / 2) * 1.4
    c.blob(12, 19.8, 9.6, 2, VOID, clip=lambda x, y: y < 21.9)
    c.rect(5, 18, 8, 1, VOID[4])
    with part(c, 0.8) as l:
        l.tube([(17.6, 19.6), (19.4, 16), (19 + v * 0.6, 13)], 1.6, 0.7, r, tone=-0.6)
    with part(c, 0.8) as l:
        l.tube([(5, 19.6), (3.6, 17), (4.6 - v * 0.6, 14)], 1.4, 0.7, r)
    pts = [(11, 20), (9 - w * 0.3, 13), (10 + w * 0.6, 7), (15 + w * 0.8, 4.4), (18.4 + w * 0.6, 7.4)]
    with part(c, 0.9) as l:
        l.tube(pts, 4.6, 1.3, r)
        for k, t in enumerate((0.12, 0.3, 0.48, 0.68, 0.86)):                          # suckers on the inside
            i = min(3, int(t * 4))
            q = t * 4 - i
            x, y = pts[i][0] + (pts[i + 1][0] - pts[i][0]) * q, pts[i][1] + (pts[i + 1][1] - pts[i][1]) * q
            z = 2.8 - t * 2.2
            l.rect(x + z * (1 if t < 0.7 else 0) - 0.5, y + (z if t > 0.6 else 0), 2, 1 + (t < 0.5), rgba("fcd8e4"))
        x = round(8 - w * 0.3)
        l.blob(x + 1.5, 13.5, 2.7, 2.9, hexramp("a07058", "e8c060", "fcf0a0", "ffffd8", "ffffff"))
        l.rect(x + 1, 12, 2, 4, INK)
        l.dot(x + 1, 12, W)


def shade(c, f):
    r = hexramp("08060e", "100c1a", "1a1428", "2a2240", "463a64")
    u = UP[f] - 1
    d = swing(f, 2)
    lean = (0, 1, 0, 1)[f]
    for x, e, t in ((13, -d, -0.4), (9, d, 0.2)):
        c.tube([(x, 14), (x + e * 0.4, 18), (x + e, 21 - (f % 2) * 0.6)], 1.7, 0.7, r, tone=t)
    c.shape([(8, 9 - u), (15, 9 - u), (14, 17 - u), (9, 17 - u)], r, tone=0.3)
    for k in range(3):                                                               # smoke trail
        c.tube([(8, 8 + k * 3 - u), (4.4, 8 + k * 3 - u + math.sin(f * 1.57 + k))], 1.2 - k * 0.2, 0.5, r)
    with part(c, 0.6) as l:
        l.tube([(15, 11 - u), (18, 13 - u), (19, 10.6 - u)], 1.2, 1, r, tone=0.8)
        for a, b in ((18, 7), (20, 8), (21, 10)):
            l.line(19, 10 - u, a, b - u, rgba("d8ccf0"))
    with part(c, 0.5) as l:
        l.shape([(6, 6 - u), (5.4, 1.4 - u), (10, 5 - u)], r, tone=1)
        l.shape([(14, 5 - u), (18.4, 1.4 - u), (17.8, 7 - u)], r, tone=0.8)
        l.blob(12, 8.4 - u, 6, 4.4, r, p=2.2, tone=0.8)
        for x, w in ((10, 3), (15, 2)):
            l.rect(x, 6 - u, w, 3, W)
            l.dot(x + w - 1, 6 - u, r[2])
            l.dot(x, 8 - u, rgba("b89cdc"))
        l.rect(9, 10 - u, 8, 1 + lean, W)
        for x in range(10, 17, 2):
            l.rect(x, 10 - u, 1, 1 + lean, r[1])
    with part(c, 0.6) as l:
        l.tube([(8, 11 - u), (5, 13 - u), (4.6 + lean, 16 - u)], 1.2, 1, r, tone=1)
        for a in (3, 5, 7):
            l.line(4 + lean, 16 - u, a + lean, 19 - u, rgba("d8ccf0"))


# ----------------------------------------------------------------------------- the Cathedral

def zealot(c, f):
    u, s = UP[f] - 1, SQ[f]
    r, sack = hexramp("38101c", "6c1c28", "a43030", "d45c44", "f49c74"), hexramp("4a3838", "846854", "bca078", "e4cc9c", "fcf0cc")
    feet(c, f, 7, 12, 21, hexramp("5a2f3a", "94504a", "cc8266", "eab08a", "fbdcb8"), 4, 2)
    c.line(19, 8 - u, 18, 18 - u, ramp("wood")[2])
    with part(c) as l:
        l.shape([(8, 12 - u), (15, 12 - u), (17, 18.9 - u), (6, 18.9 - u)], r, dither=0.1)
        l.rect(7, 15 - u, 9, 1, sack[3])
        l.rect(12, 16 - u, 1, 2, sack[3])
    with part(c) as l:
        l.tube([(14, 14 - u), (18, 14 - u)], 1.3, 1.3, r)
    g = f % 2
    c.shape([(16.6, 8 - u), (16.8, 5 - u), (18.4, 2.2 - u + (1 - g) * 0.8), (20, 4.6 - u), (21.6, 4 - u + g), (21.4, 8 - u), (19, 9.6 - u)], LAVA, tone=0)
    c.blob(19, 7 - u, 1.3, 1.6, LAVA, tone=2)
    with part(c, 0.7) as l:                                                          # sack over the head
        l.blob(10.8, 8.4 - u, 5.8 + s * 0.5, 5.6, sack, p=2.6, tone=0.2)
        l.shape([(7, 4 - u), (5.6, 2.4 - u), (9, 2 - u), (12, 2.4 - u), (13, 4 - u)], sack, tone=-0.2)
        l.rect(8, 4 - u, 6, 1, r[2])
        l.rect(9, 7 - u, 3, 3, INK)
        l.rect(14, 7 - u, 2, 3, INK)
        l.dot(10, 8 - u, rgba("f8a83c"))
        l.dot(14, 8 - u, rgba("f8a83c"))
        for x in (10, 12, 14):                                                       # stitched mouth
            l.rect(x, 11 - u, 1, 3, sack[0])
        l.rect(9, 12 - u, 7, 1, sack[0])
        l.line(6, 8 - u, 7, 11 - u, sack[1])


def acolyte(c, f):
    u, s = UP[f] - 1, SQ[f]
    skin, robe = PALE, hexramp("4c4470", "8480a4", "c0bcc8", "eceae4", "ffffff")
    feet(c, f, 8, 12, 21, ramp("cloth"), 3, 2, 1, 1)
    with part(c) as l:
        l.shape([(9, 12 - u), (15, 12 - u), (17.6, 19 - u), (6, 19 - u)], robe, dither=0.1)
        l.rect(6, 18 - u, 12, 1, ramp("blood")[2])
        l.line(10, 15 - u, 9, 17 - u, robe[1])
    with part(c) as l:                                                               # holy book
        l.rect(13, 14 - u, 6, 4, ramp("blood")[1])
        l.rect(13, 14 - u, 6, 1, robe[3])
        l.rect(16, 15 - u, 1, 3, ramp("gold")[3])
        l.rect(15, 16 - u, 3, 1, ramp("gold")[3])
        l.blob(13, 17 - u, 1.3, 1.2, skin)
    with part(c, 0.6) as l:
        l.blob(12, 8.6 - u, 6.2 + s * 0.4, 5, skin, p=2.5, tone=0.4)
        l.shape([(5.6, 8 - u), (6, 4.4 - u), (12, 3 - u), (18, 4.4 - u), (18.4, 7 - u), (12, 5.4 - u), (8, 7 - u)], ramp("wood"))
        eye(l, 10, 7 - u, 3, 4)
        eye(l, 15, 7 - u, 2, 4)
        l.rect(11, 11 - u, 1, 1 + (f > 1), rgba("a82a2a"))
        l.rect(16, 11 - u, 1, 1 + (f % 3 > 0), rgba("a82a2a"))
        l.rect(13, 12 - u, 2, 1, rgba("8a3344"))
    c.rect(10, 3 - u + 1, 3, 2, ramp("bone")[4])                                       # candle on the head
    c.rect(10, 4 - u, 1, 2, ramp("bone")[3])
    c.dot(11 + (f % 2) * 1, 3 - u, rgba("ffe68a"))
    c.dot(11, 3 - u, rgba("f8a83c"))
    c.dot(11, 2 - u, rgba("ffe68a"))


def gargoyle(c, f):
    r = hexramp("26263a", "484a60", "747888", "a6a8ac", "dadad0")
    y = (12, 11, 11, 12)[f]
    el, tip = (((7, 4), (2.6, 2.6)), ((6, 6), (2.4, 8)), ((7, 12), (2.8, 17)), ((6, 8), (2.4, 12)))[f]
    for m in (1, -1):
        X = lambda v: 12 + m * (12 - v)
        with part(c, 0.7) as l:
            l.shape([(X(10), y - 1), (X(el[0]), el[1]), (X(tip[0]), tip[1]), (X(tip[0] + 0.6), tip[1] + 4), (X(5.4), (tip[1] + y) / 2 + 3),
                     (X(7), (tip[1] + 2 * y) / 3 + 5), (X(10), y + 4)], r, tone=-1.2 if m > 0 else -0.7, dither=0.05)
            l.line(X(10), y - 1, X(el[0]), el[1], r[3])
            l.line(X(el[0]), el[1], X(tip[0]), tip[1], r[3])
            l.line(X(el[0]), el[1], X(5.6), (tip[1] + y) / 2 + 2, r[1])
    for x, d in ((9, 0), (14, 1)):
        c.tube([(x, y + 4), (x - 0.6, y + 7.4 + (f + d) % 2 * 0.5)], 1.5, 1.3, r, tone=-0.3 * d)
        c.rect(x - 2, y + 8, 4, 1, r[3])
    with part(c) as l:
        l.blob(12, y + 3.2, 4, 3.6, r)
        l.line(10, y + 4, 13, y + 5, r[1])
    with part(c, 0.8) as l:
        l.tube([(9, y - 4), (7, y - 6), (7.6, y - 8.4)], 1.3, 0.6, r, tone=0.4)
        l.tube([(15, y - 4), (17, y - 6), (16.4, y - 8.4)], 1.3, 0.6, r, tone=-0.2)
        l.blob(12, y - 1.6, 4.9, 4, r, p=2.6, tone=0.3)
        for x, w in ((10, 2), (14, 2)):
            l.rect(x, y - 3, w, 2, rgba("ff6a3d"))
            l.dot(x, y - 3, rgba("ffe68a"))
        l.line(8, y - 4, 11, y - 3, r[0])
        l.line(14, y - 3, 16, y - 4, r[0])
        l.rect(9, y, 7, 2, INK)
        for x in (9, 12, 15):
            l.dot(x, y + (x == 12), W)
        l.line(7, y - 2, 8, y + 1, r[1])


def paladin(c, f):
    u, s = UP[f] - 1, SQ[f]
    st, gold, cloth = hexramp("2c3048", "5c6884", "9ca8bc", "d4dce0", "ffffff"), ramp("gold"), hexramp("22304c", "34507c", "5080b0", "84b4d4", "c4e4ec")
    feet(c, f, 6, 12, 21, st, 5, 3, 2, 1)
    halo = rgba("ffe68a")
    c.rect(8, 2 - u, 8, 1, halo)                                                     # halo
    c.rect(7, 3 - u, 1, 1, halo)
    c.rect(16, 3 - u, 1, 1, halo)
    with part(c) as l:
        l.shape([(4.4, 12 - u), (8, 11 - u), (7, 18 - u), (2.4 + s, 18.6 - u)], cloth, tone=-0.3)   # cape
    with part(c) as l:
        l.blob(11.4, 15 - u, 5.4 + s, 4.6, st, p=2.8)
        l.rect(10, 12 - u, 4, 7, cloth[2])
        l.rect(11, 14 - u, 2, 4, gold[3])
        l.rect(10, 15 - u, 4, 1, gold[3])
    with part(c, 0.8) as l:
        l.blob(11.6, 8 - u, 5.8, 4.8, st, p=3, tone=0.2)
        l.rect(6, 10 - u, 12, 2, st[2])
        l.rect(7, 12 - u, 10, 1, st[1])
        l.rect(9, 7 - u, 8, 2, INK)
        l.rect(13, 4 - u, 2, 8, gold[3])
        l.rect(14, 4 - u, 1, 8, gold[2])
        l.dot(10, 7 - u, rgba("8ccce8"))
        l.dot(16, 7 - u, rgba("8ccce8"))
        for x in (9, 11, 16):
            l.dot(x, 10 - u, INK)
    with part(c, 1) as l:                                                            # hammer
        l.line(18, 8 - u, 18, 20 - u, ramp("wood")[3])
        l.shade_box(16, 5 - u, 6, 5, st, 3)
        l.rect(16, 7 - u, 6, 1, gold[3])
    with part(c) as l:
        l.blob(17.6, 15 - u, 2, 1.8, st)
        l.blob(6.6, 13 - u, 2.8, 2.4, gold)


# --------------------------------------------------------------------------------- the Heart

def nightmare(c, f):
    r, fire = hexramp("0e0816", "1c1228", "30203e", "4c385c", "786088"), hexramp("3c1078", "7c2cc0", "c44ce0", "f48cf0", "ffe0ff")
    dx = (2, 0, -2, 0)[f]
    y = (12, 11, 12, 13)[f]
    w = [math.sin(f * math.pi / 2 + k * 1.4) * 1.4 for k in range(5)]
    c.tube([(6, y), (3.4, y - 1 + w[0] * 0.5), (2.6, y + 4 + w[1] * 0.5)], 1.7, 0.7, fire)
    for x, d, t in ((7, -dx, -0.8), (14, dx, -0.8), (8.6, dx, 0.2), (16, -dx, 0.2)):
        c.tube([(x, y + 2), (x + d * 0.5 + 0.6, y + 5), (x + d * 1.3, 20 if abs(d) else 19)], 1.5, 0.9, r, tone=t)
        c.rect(x + d * 1.3 - 1, 20.4 if abs(d) else 19.4, 3, 1, fire[2])
    c.blob(11, y + 0.6, 6.4, 3.8, r)
    for x in (8, 10, 12):
        c.line(x, y, x - 1, y + 2, r[4])
    with part(c, 0.6) as l:
        l.tube([(13, y), (15, y - 5)], 2.8, 2.2, r)
        for k, (a, b) in enumerate(((11, 0), (11, -3), (12, -6), (14, -8))):            # burning mane
            l.tube([(14, y + b + 1.4), (a - 2, y + b - 1 + w[k + 1] * 0.5)], 1.6, 0.6, fire, tone=0.2)
        l.shape([(14, y - 5), (14.6, y - 9), (17, y - 5.6)], r, tone=0.6)
        l.shape([(13.6, y - 6), (18, y - 6.6), (21.8, y - 1.6), (20.6, y + 0.8), (17, y - 0.6), (14, y - 1)], r, tone=0.6)
        l.rect(16, y - 5, 3, 2, rgba("fff4ff"))
        l.dot(18, y - 4, fire[2])
        l.dot(21, y - 2, fire[2])
        l.rect(18, y - 1, 3, 1, W)
        l.dot(19, y - 1, r[0])


def weeper(c, f):
    u, s = UP[f] - 1, SQ[f]
    r, tear = hexramp("6a3c54", "a87484", "dcb0a8", "f8dccc", "fff6ec"), (rgba("5494c8"), rgba("8ccce8"), rgba("dcf8fc"))
    c.blob(12, 20.4, 9.6, 1.8, hexramp("2a3a86", "3e64c0", "5494c8", "8ccce8", "dcf8fc"), clip=lambda x, y: y < 21.9)
    feet(c, f, 7, 13, 20, r, 3, 2, 1, 1)
    with part(c, 0.6) as l:
        l.blob(11.6, 16.6 - u, 3.8, 3.2, r, tone=-0.4)
    with part(c, 0.7) as l:
        l.blob(12, 9 - u, 8 + s * 0.8, 7 - s * 0.4, r, p=2.4, tone=0.3)
        l.line(12, 3 - u, 13, 4 - u, r[1])                                            # three sad hairs
        for x in (9, 12, 15):
            l.dot(x, 2 - u, ramp("wood")[1])
            l.dot(x + 1, 3 - u, ramp("wood")[1])
        eye(l, 9, 7 - u, 4, 4, glint=None)
        eye(l, 15, 7 - u, 3, 4, glint=None)
        l.rect(10, 7 - u, 1, 2, W)
        l.rect(15, 7 - u, 1, 2, W)
        l.line(8, 6 - u, 11, 4 - u, r[0])
        l.line(16, 4 - u, 18, 6 - u, r[0])
        l.rect(12, 13 - u, 4, 2, rgba("5a1030"))
        l.rect(12, 14 - u, 4, 1, rgba("c65a5e"))
    for x, w in ((9, 3), (16, 2)):                                                    # streams
        for yy in range(11 - u, 20):
            c.rect(x, yy, w, 1, tear[1])
            c.dot(x, yy, tear[2] if (yy + f) % 4 < 2 else tear[1])
            c.dot(x + w - 1, yy, tear[0])
    c.dot((4, 3, 5, 4)[f], 18 - f % 2, tear[2])
    c.dot((20, 21, 19, 20)[f], 17 + f % 2, tear[2])


def clot(c, f):
    r = hexramp("2c0818", "5c1020", "981c28", "d03c34", "f88868")
    lift = (0, 2, 4, 1)[f]                                                             # it hops
    rx, ry = ((9, 5.6), (6.8, 8), (7.6, 7), (7.4, 7.4))[f]
    cy = 21.4 - lift - ry
    if lift > 1:
        c.tube([(9, 19), (9, 20.4)], 0.9, 0.9, r)
        c.dot(14, 21, r[2])
    c.blob(12, cy, rx, ry, r, p=2.3, dither=0.3)
    for x, d, w in ((6, 0.5, 1.4), (17, 0.3, 1.2), (12, 0.95, 1.6)):                   # drips
        c.tube([(x, cy), (x, min(20.6, cy + ry * d + 2))], w, w * 0.8, r, tone=-0.4)
    for x, y, q in ((6.4, -2, 1.8), (17, 1.6, 1.6)):
        with part(c, 0.4) as l:
            l.blob(x, cy + y, q, q, r, tone=0.8)
    t = round(cy)
    eye(c, 9, t - 2, 3, 4)
    eye(c, 15, t - 2, 2, 4)
    c.rect(10, t + 3 - (f == 0), 6, 1 + (f == 2), rgba("1c0410"))
    c.dot(11, t + 3 - (f == 0), W)
    c.dot(14, t + 3 - (f == 0), W)
    c.rect(8, round(cy - ry * 0.7), 2, 1, rgba("ffd8c0"))


def parasite(c, f):
    r = hexramp("5a1c3c", "9c4058", "dc7c74", "f8b494", "ffe4c4")
    y = (11, 10, 11, 12)[f]
    w = [math.sin(f * math.pi / 2 + k * 1.1) for k in range(4)]
    up = f % 2 == 0
    for x, t in ((12, -0.5), (9, 0.4)):                                                # fly wings
        c.shape([(x, y - 2), (x - 5.4, y - (8.4 if up else 4.6)), (x - 1.4, y - (8.8 if up else 7)), (x + 2, y - 3)], hexramp("6c7ca0", "98b0c4", "c4dce0", "e4f8f4", "ffffff"), tone=t, dither=0)
    c.tube([(13, y), (8.6, y + 2.4 + w[0] * 0.6), (5, y + 5.6 + w[1]), (6, y + 8.4 + w[2] * 0.6), (9.4, y + 8 + w[3] * 0.5)], 3.6, 1, r)
    for k, (a, b) in enumerate(((10, 1), (8, 3), (6, 5), (6, 8))):
        c.over_opaque(a, y + b + w[0] * 0.4, r[1])
        c.over_opaque(a + 1, y + b + 2 + w[0] * 0.4, r[1])
    with part(c, 0.7) as l:
        l.blob(14.6, y + 0.5, 5.2, 5, r, tone=0.3)
        l.blob(17.4, y + 2, 3.8, 3.7, hexramp("3c0818", "5c1024", "7c1c30", "9c2c3c", "9c2c3c"))   # lamprey mouth
        l.ellipse(17.6, y + 2.1, 1.9, 1.9, INK)
        for a in range(8):
            l.dot(17 + math.cos(a * math.pi / 4) * 2.6, y + 1.6 + math.sin(a * math.pi / 4) * 2.5, W)
        eye(l, 12, y - 3, 3, 3)
        l.dot(17, y - 3, INK)
        l.dot(18, y - 3, INK)


BATCHES = [
    ["grunt", "runner", "brute", "shaman", "bat", "shieldbearer", "spiderling", "broodmother"],
    ["yeti", "wraith", "frost_drake", "ice_golem", "imp", "magma_brute", "warlock", "phoenix"],
    ["sporeling", "shroomer", "moth", "snail", "skeleton", "zombie", "ghoul", "banshee", "fishman", "crab", "siren", "jelly"],
    ["cogling", "steam_tank", "drone", "saboteur", "void_spawn", "eyeball", "tentacle", "shade"],
    ["zealot", "acolyte", "gargoyle", "paladin", "nightmare", "weeper", "clot", "parasite"],
]


def render(draw, size=24):
    frames = []
    for f in range(4):
        c = Sculpt(size, size)
        draw(c, f)
        for y in range(size):                     # keep room for the outline and a clear 1px margin
            for x in range(size):
                if min(x, y) < 2 or max(x, y) > size - 3:
                    c.px[x, y] = (0, 0, 0, 0)
        c.outline()
        frames.append(c)
    return frames


if __name__ == "__main__":
    for name in sys.argv[1:] or [n for b in BATCHES for n in b]:
        save_strip("enemies/" + name, render(globals()[name]))
