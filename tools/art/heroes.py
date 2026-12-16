"""Hero sprites: 32x32 idle strips (4 frames) and 64x64 portraits from the same drawing code.

python3 heroes.py [id ...]
"""
import math
import sys

from forms import *
from pixelkit import save_strip

TEETH = rgba("f6ecd8")


# ---- shared anatomy -------------------------------------------------------------------------

def eye(c, f, x, y, rx=2.0, ry=2.5, col=BLACK, glint=WHITE, sheen="4a2a52", blink=True):
    """Glossy Isaac eye, a closed lid on frame 3."""
    if blink and f == 3:
        if c.s == 1:
            c.seg(x - rx, y + 1, x + rx - 1, y + 1, BLACK)
        return
    c.flat(E(x, y, rx, ry), col)
    if c.s == 1:
        c.ldot(x - 1, y - ry + 1.01, glint)
    else:
        c.flat(E(x, y + ry * 0.45, rx * 0.62, ry * 0.36), rgba(sheen))
        c.flat(E(x, y + ry * 0.22, rx * 0.62, ry * 0.36), col)
        c.flat(E(x - rx * 0.35, y - ry * 0.42, rx * 0.36, ry * 0.3), glint)
        c.ldot(x + rx * 0.45, y + ry * 0.3, glint)


def eyes(c, f, y=15.5, gap=4, **k):
    if getattr(c, "noeyes", False):
        return
    eye(c, f, 16 - gap, y, **k)
    eye(c, f, 16 + gap, y, **k)


def smile(c, x, y, w, up=1.0, col=BLACK):
    """Curved mouth line; negative up is a frown."""
    n = max(4, int(w * c.s * 2))
    for i in range(n + 1):
        t = i / n * 2 - 1
        c.ldot(x + t * w / 2, y + up * (1 - t * t), col)


def feet(c, r, y=28.4, gap=3):
    for s in (-1, 1):
        c.fill(E(16 + s * gap, y, 2.4, 1.7), r, "ball")


def hand(c, x, y, r, q=1.7):
    c.fill(E(x, y, q, q), r, "ball")


def flame(c, x, y, w, h, f, r="ember", ol=True):
    """Candle / hand flame with its base at (x, y)."""
    k = [0, 0.5, -0.4, 0.3][f] * w / 3
    shp = E(x, y - h * 0.28, w / 2, h * 0.32) | P((x - w / 2, y - h * 0.35), (x + k, y - h), (x + w / 2, y - h * 0.35))
    r = rp(r)
    c.fill(shp, [r[2]] * 5, "flat", ol=ol, rim=False)
    c.flat((E(x, y - h * 0.24, w * 0.32, h * 0.24) | P((x - w * 0.3, y - h * 0.3), (x + k * 0.6, y - h * 0.7), (x + w * 0.3, y - h * 0.3))) & shp, r[3])
    c.flat(E(x, y - h * 0.18, w * 0.17, h * 0.14) & shp, r[4])


def star(c, x, y, col, big=False):
    c.ldot(x, y, col)
    if big or c.s > 1:
        e = 1 / c.s
        for dx, dy in ((e, 0), (-e, 0), (0, e), (0, -e)):
            c.ldot(x + dx, y + dy, rgba("a484e0"))


# ---- heroes ---------------------------------------------------------------------------------

def warden(c, f, hy, P_):
    c.fill(P((9, 19), (23, 19), (26, 29), (6, 29)), "leaf", d=3)
    feet(c, "brown")
    c.fill(R(11, 19, 10, 9, 2), "brown", "cyl")
    c.fill(R(11, 24, 10, 1.6), "dirt", "flat", ol=False)
    c.fill(R(15, 24, 2, 2), "gold", "flat", ol=False, bias=1)
    with c.shifted(0, hy):
        hood = E(16, 13, 11, 9) | C([(13, 7), (18, 3.8), (23, 4.2)], 4.4, 1.0)
        c.fill(hood, "green", d=5, dither=0.12)
        face = E(16, 15.2, 8.3, 6)
        c.fill(face, "skin", "ball", ol="in", dither=0.15)
        c.lift(face - E(16, 17, 9, 6.2), -1)
        c.fill(P((10, 9.8), (17, 9.2), (21, 11), (16.5, 11.2), (14, 13), (12.5, 11.4), (9.5, 12.5)), "copper", d=2, ol=False)
        eyes(c, f, 15.6)
        smile(c, 16, 18.6, 3.5, 0.9, rgba("5a2f3a"))
        if P_:
            c.seg(10, 11.9, 13, 12.2, rgba("78362a"))
            c.seg(19, 12.2, 22, 11.9, rgba("78362a"))
            c.lift(E(16, 17, 1.0, 0.6), -1)
            for x in (9.6, 10.6, 21.6, 22.6):
                c.ldot(x, 18.4, rgba("cc6a58"))
        c.fill(E(16, 21.4, 1.8, 1.5), "gold", "ball")
    # round shield
    c.fill(E(6.7, 23.3, 4.7, 5.0), "iron", "ball")
    c.fill(E(6.7, 23.3, 3.3, 3.6), "wood", "ball", ol="in")
    c.seg(6.2, 20.4, 6.2, 26.4, rp("wood")[0])
    c.fill(E(6.7, 23.3, 1.4, 1.5), "iron", "ball", ol="in", bias=0.8)
    # lantern
    ly = [0, 0, 1, 1][f]
    with c.shifted(0, ly):
        c.fill(E(25, 17.6, 2.2, 2.2) - E(25, 17.8, 1.2, 1.2), "iron", "flat", bias=1)
        c.fill(P((25, 18), (28.6, 20.6), (21.4, 20.6)), "brass", d=1.5, bias=0.6)
        c.fill(R(22, 20.6, 6, 6.2), "ember", "flat", ol=True, bias=1, rim=False)
        c.flat(E(25, 24, 1.7, 2.2), rp("ember")[4])
        c.seg(22, 20.6, 22, 26, rp("brass")[2])
        c.seg(27.6, 20.6, 27.6, 26, rp("brass")[1])
        c.fill(R(21.4, 26.4, 7.2, 1.6), "brass", "hcyl", ol=False, bias=0.3)


def pyra(c, f, hy, P_):
    w = [0, 0.8, 0, -0.8][f]
    with c.shifted(0, hy):
        hair = U(E(16, 13.5, 11, 8.5), C([(8, 12), (4.6, 7.5), (5.5 + w, 3.2)], 3.4, 0.5), C([(11, 8), (10, 4.6), (12 + w, 2.0)], 3.4, 0.5),
                 C([(17, 8), (18.2, 4.4), (17 + w, 1.8)], 3.8, 0.5), C([(22, 9), (24.4, 6), (23 + w, 2.6)], 3.2, 0.5),
                 C([(25, 13), (28, 11), (27.6 + w, 7)], 2.8, 0.5), C([(6, 16), (3.4, 18), (3 - w * 0.5, 21)], 2.4, 0.5),
                 C([(26, 16), (28.2, 18), (28.4 + w * 0.5, 20.6)], 2.4, 0.5))
        c.fill(hair, "fire", d=6, hi=1.4)
        inner = U(E(16, 11, 8.5, 6.5), C([(11, 8), (10.6, 6), (12 + w, 4)], 2, 0.4), C([(17, 8), (18, 6), (17.2 + w, 3.6)], 2.2, 0.4),
                  C([(22, 10), (23.8, 7), (23 + w, 5)], 1.6, 0.4), C([(8, 12), (6, 9), (6 + w, 6)], 1.6, 0.4))
        c.fill(inner & hair, "ember", d=5, ol=False, bias=0.2, hi=1.4)
    feet(c, "char")
    c.fill(P((12, 19), (20, 19), (23.5, 28), (8.5, 28)), "red", d=3)
    c.fill(P((14, 20), (18, 20), (20, 28), (12, 28)), "char", "flat", ol="in", bias=-0.3)
    for i in range(4):
        c.ldot(9.5 + i * 4.1, 27.2, rp("ember")[3])
    with c.shifted(0, hy):
        face = E(16, 15, 8.8, 7)
        c.fill(face, "skin", "ball", dither=0.15)
        c.fill(P((6.5, 14), (8, 8), (15, 6), (23, 7.6), (25.5, 14), (22.6, 11.4), (21, 13.4), (18.6, 10), (16, 12.2), (13.6, 10), (11, 13.2), (9.4, 11.2)), "fire", d=2.5, ol="in", bias=0.4)
        c.lift(E(9.6, 18.6, 1.8, 1.3) | E(22, 13.6, 1.6, 1.0) | E(16.8, 13.8, 1.2, 0.8), -2)
        eyes(c, f, 15.8)
        if P_:
            c.flat(P((12.8, 18.8), (19.4, 18.8), (18, 21), (14.4, 21)), BLACK)
            c.flat(P((13.4, 18.8), (18.9, 18.8), (18.4, 19.7), (13.9, 19.7)), TEETH)
            c.flat(E(16.2, 20.8, 1.2, 0.5), rp("red")[3])
            c.seg(9.4, 12.2, 13, 13, rp("fire")[0])
            c.seg(22.6, 12.2, 19, 13, rp("fire")[0])
        else:
            c.stamp(14, int(18 + hy), ["kkkk", "tkkt"], {"k": BLACK, "t": TEETH})
    hand(c, 7.6, 23.4, "skin")
    hand(c, 24.6, 23.6, "skin")
    flame(c, 25, 22.4, 4.4, 6.4, f)


def isolde(c, f, hy, P_):
    with c.shifted(0, hy):
        hair = U(E(16, 13, 11, 9), P((5, 13), (27, 13), (28, 24), (25.5, 28), (23, 25.5), (9, 25.5), (6.5, 28), (4, 24)))
        c.fill(hair, "snow", d=5, bias=-0.2)
        for x0, x1 in ((7.2, 6.4), (24.4, 25.4)):
            c.seg(x0, 16, x1, 25, rp("snow")[1])
    feet(c, "blue")
    c.fill(P((12, 19), (20, 19), (23, 28.6), (9, 28.6)), "blue", d=3)
    c.fill(P((15, 21), (17, 21), (18.4, 28.6), (13.6, 28.6)), "ice", "flat", ol=False, bias=0.4)
    for x, y in ((10.6, 21.4), (13.2, 22.6), (16, 23), (18.8, 22.6), (21.4, 21.4)):
        c.fill(E(x, y, 1.8, 1.5), "white", "ball", ol=False)
    with c.shifted(0, hy):
        face = E(16, 14.8, 8.6, 7)
        c.fill(face, "frostskin", "ball", dither=0.15, bias=0.3)
        c.fill(P((6.6, 17), (7, 8), (16, 5.6), (25, 8), (25.4, 17), (22.6, 12.4), (16, 9.2), (9.4, 12.4)), "snow", d=2.4, ol="in", bias=0.3)
        eyes(c, f, 15.6, col=rgba("14143a"), sheen="3e64c0")
        for s in (-1, 1):
            c.seg(16 + s * 6.4, 12.6, 16 + s * 6.4 + s, 12.6, rgba("20305c"))
            c.lift(E(16 + s * 6.4, 18.4, 1.3, 0.8), -1)
        smile(c, 16, 19.6, 2.4, -0.6, rgba("34406c"))
        # ice crown
        for pts in (((7, 9), (5, 4.4), (10.4, 7)), ((21.6, 7), (27, 4.4), (25, 9)), ((10, 7.4), (10, 2.6), (14, 6.6)), ((18, 6.6), (22, 2.6), (22, 7.4)), ((12.8, 7.2), (16, 1.9), (19.2, 7.2))):
            c.fill(P(*pts), "ice", d=1.6, bias=0.4)
        c.fill(P((7, 8), (16, 5.8), (25, 8), (25, 10), (16, 8), (7, 10)), "ice", "flat", bias=0.8)
        c.fill(E(16, 6.9, 1.4, 1.6), "blue", "ball", ol="in", bias=0.8)
    # ice staff
    y = [0, 0, -1, -1][f]
    c.fill(L(25.6, 17, 25.6, 28.6, 0.6), "snow", "flat", bias=-0.4)
    with c.shifted(0, y):
        c.fill(P((25.6, 13.6), (28.6, 18), (25.6, 22.4), (22.6, 18)), "ice", d=2.2, bias=0.5)
        c.seg(24.8, 16.4, 24.8, 18.4, WHITE)
    hand(c, 25, 25.4, "frostskin", 1.6)
    hand(c, 7.6, 24.6, "frostskin", 1.6)


def cog(c, f, hy, P_):
    feet(c, "brown")
    c.fill(R(9, 19, 14, 9.4, 3), "teal", "cyl", bias=0.4)
    c.fill(R(12, 21, 8, 7.4, 1), "wood", "cyl", ol="in", bias=0.2)
    c.fill(R(14, 24, 4, 2.4), "brown", "flat", ol="in")
    with c.shifted(0, hy):
        for s in (-1, 1):
            c.fill(E(16 + s * 10, 15.4, 2, 2.4), "skin", "ball")
        c.fill(E(16, 14, 10, 8), "skin", "ball", dither=0.15)
        c.fill(E(16, 13, 10.4, 9) & S(lambda x, y: y < 10.6 + abs(x - 16) * 0.12), "brown", d=4, bias=0.3)
        c.fill(R(15, 3.4, 2, 7), "brown", "flat", ol=False, bias=-0.8)
        c.fill(R(5.4, 11.6, 21.2, 2.6), "char", "hcyl", bias=0.4)
        for s in (-1, 1):
            x = 16 + s * 4.6
            c.fill(E(x, 13, 4.4, 4.4), "brass", "ball", bias=0.3)
            c.fill(E(x, 13, 2.9, 2.9), "teal", "ball", ol="in", bias=0.2, hi=1.2)
            if f == 3:
                c.fill(E(x, 13, 2.9, 2.9) & S(lambda u, v: v < 13.6), "skin", "flat", ol=False, bias=-0.6)
            else:
                c.flat(E(x + 0.4, 13.6, 1.2, 1.6), BLACK)
            c.seg(x - 1.6, 12.2, x - 1.0, 11.4, WHITE)
        # moustache
        m = C([(16, 18), (11.6, 18), (7.4, 20.4), (5.2, 17.8)], 2.5, 0.7) | C([(16, 18), (20.4, 18), (24.6, 20.4), (26.8, 17.8)], 2.5, 0.7)
        c.fill(m, "copper", d=3, bias=0.6)
        c.seg(16, 17.4, 16, 19.6, rp("copper")[0])
        c.fill(E(16, 16.4, 2.1, 1.6), "flesh", "ball", ol="in", bias=0.6)
    # wrench
    dy = [0, 0, -1, -1][f]
    x = 26.2
    with c.shifted(0, dy - 0.6):
        c.fill(L(x, 28, x, 22, 1.15), "iron", "cyl", bias=0.4)
        c.fill(E(x, 21.2, 3.1, 3.1) - R(x - 1.05, 17.6, 2.1, 3.6), "iron", "ball", bias=0.9)
    hand(c, x - 0.6, 25.6 + dy, "ash", 1.9)
    hand(c, 7.4, 25, "ash", 1.9)


def morrow(c, f, hy, P_):
    feet(c, "char")
    c.fill(P((11.5, 18), (20.5, 18), (25, 28.8), (7, 28.8)), "robe", d=4, bias=0.2)
    c.seg(16, 22, 16, 28, rp("robe")[0])
    for y in (23, 25.4):
        c.ldot(17.2, y, rp("brass")[3])
    with c.shifted(0, hy):
        c.fill(E(16, 14, 9.6, 7.6), "robe", "ball")
        c.fill(E(15.4, 14.4, 8, 6.4), "bone", "ball", dither=0.12)
        beak = C([(15, 15.5), (19, 18.6), (24.6, 22.6)], 4.2, 0.9)
        c.fill(beak, "bone", d=3.6, bias=0.1)
        c.path([(14.6, 19.6), (18.4, 21), (23.4, 23)], rp("bone")[1])
        for i in range(3):
            c.ldot(16.6 + i * 2.0, 17.4 + i * 1.5, rp("bone")[0])
        for x in (11, 20):
            c.fill(E(x, 13.4, 3.1, 3.1), "iron", "ball", ol="in", bias=0.3)
            c.fill(E(x, 13.4, 2.1, 2.1), "toxic", "ball", ol="in", bias=0.6 if f != 3 else -1.4)
            c.ldot(x - 1, 12.4, WHITE)
        c.fill(E(16, 8.8, 13, 2.7), "robe", "ball", bias=0.3)
        c.fill(P((10, 8.4), (10.8, 3), (13, 2), (20, 2), (21.4, 3.4), (22, 8.4)) | E(16, 8.4, 6, 1.2), "robe", "cyl", bias=0.4)
        c.fill(P((10.1, 6), (21.8, 6), (22, 8.4), (10, 8.4)), "toxic", "cyl", ol=False, bias=-0.5)
        c.fill(R(17.6, 5.8, 2.6, 2.6), "brass", "flat", ol="in", bias=0.8)
    # bubbling flask
    b = [0, 1, 2, 3][f]
    c.fill(R(5.2, 18.4, 2.4, 3), "white", "cyl", bias=-0.8)
    c.fill(E(6.4, 24, 3.6, 3.4), "white", "ball", bias=-0.6)
    c.fill(E(6.4, 24.4, 2.8, 2.5) & S(lambda x, y: y > 23.2), "toxic", "ball", ol=False, bias=0.8)
    c.ldot(5 + b % 2 * 2, 24.8 - b % 2, rp("toxic")[4])
    c.ldot(4.8, 22.2, WHITE)
    hand(c, 9, 25.4, "char", 1.7)


def spade(c, x, y, col, P_):
    if P_:
        c.flat(P((x, y - 1.5), (x + 1.4, y + 0.4), (x - 1.4, y + 0.4)) | E(x - 0.7, y + 0.5, 0.75) | E(x + 0.7, y + 0.5, 0.75) | R(x - 0.2, y, 0.5, 1.9), col)
    else:
        c.ldot(x, y, col)
        c.ldot(x, y + 1, col)


def die(c, x, y, q, r="white", pips=((-1, -1), (1, 1), (1, -1), (-1, 1)), pip=BLACK):
    c.fill(R(x - q, y - q, 2 * q, 2 * q, 0.8), r, "flat")
    for px, py in pips:
        if c.s > 1:
            c.flat(E(x + px * q * 0.45, y + py * q * 0.45, 0.5), pip)
        else:
            c.ldot(x + px * 1.0 - 0.01, y + py * 1.0 - 0.01, pip)


def jack(c, f, hy, P_):
    feet(c, "char")
    c.fill(R(10, 19, 12, 9.4, 3), "red", "cyl")
    c.fill(P((13, 19), (19, 19), (16, 25)), "white", "flat", ol="in", bias=-0.2)
    c.fill(P((12.6, 20.4), (16, 22), (12.6, 24)) | P((19.4, 20.4), (16, 22), (19.4, 24)), "purple", "flat", bias=0.6)
    with c.shifted(0, hy):
        for s in (-1, 1):
            c.fill(U(C([(16 + s * 8, 12), (16 + s * 11, 13.6), (16 + s * 12.4, 12.4)], 2.6, 0.7), C([(16 + s * 8, 15), (16 + s * 10.6, 17), (16 + s * 12, 16.8)], 2.4, 0.7)), "copper", d=3, bias=0.5)
        c.fill(E(16, 14.8, 9, 7.2), "pale", "ball", dither=0.15)
        eyes(c, f, 14.4, ry=2.3)
        spade(c, 22.2, 17, rp("red")[2], P_)
        g = P((9.6, 16.4), (12.4, 17.8), (19.6, 17.8), (22.4, 16.4), (21, 19.8), (18, 21.2), (14, 21.2), (11, 19.8)) if P_ else None
        if P_:
            c.fill(g, [BLACK] * 5, "flat", ol=False, rim=False)
            c.flat(P((10.2, 17.3), (12.4, 18.3), (19.6, 18.3), (21.8, 17.3), (20.6, 19.4), (17.8, 20.6), (14.2, 20.6), (11.4, 19.4)), TEETH)
            for x in (12.4, 14.2, 16, 17.8, 19.6):
                c.seg(x, 17.8, x, 20.8, rgba("8c7088"))
            c.flat(R(17.9, 18.3, 1.4, 1.6), rp("gold")[3])
        else:
            c.stamp(11, int(17 + hy), ["k........k", "kttktktktk", ".kttktktk.", "..kkkkkk.."], {"k": BLACK, "t": TEETH})
        # crooked top hat
        c.fill(P((6, 9.8), (26, 6.4), (26.6, 8.6), (6.6, 12)), "robe", d=1.6, bias=0.4)
        c.fill(P((9.2, 9.4), (8, 2.8), (20, 1.8), (22, 7.6)), "robe", d=4, bias=0.5)
        c.fill(P((9, 7.4), (21.4, 5.4), (22, 7.6), (9.4, 9.6)), "red", "flat", ol=False, bias=0.4)
        c.fill(P((19.2, 2.6), (24.2, 4), (22.4, 9), (17.6, 7.8)), "white", "flat", bias=-0.2)
        spade(c, 20.8, 5.2, rp("red")[2], P_)
    a = [0, -1, -2, -1][f]
    # card fan
    for i, (x, k) in enumerate(((3.4, -1.4), (5.6, 0), (7.8, 1.4))):
        c.fill(P((x + k * 0.7, 18.6 + abs(k) * 0.5), (x + 3 + k * 0.7, 18.6 + abs(k) * 0.4), (8.6, 25), (6, 25)), "white", "flat", bias=-0.2)
        c.ldot(x + 1.2 + k * 0.5, 20.4, (rp("red")[2], BLACK, rp("red")[2])[i])
    hand(c, 7.6, 25, "pale")
    with c.shifted(0, a):
        die(c, 25.4, 22.4, 2.6)
    hand(c, 24, 26.6, "pale")


def mortis(c, f, hy, P_):
    c.fill(P((11, 18), (21, 18), (26, 29), (6, 29)), "robe", d=4, bias=0.4)
    c.fill(P((15, 21), (17, 21), (18.5, 29), (13.5, 29)), "purple", "flat", ol="in")
    with c.shifted(0, hy):
        c.fill(E(16, 14.6, 11, 8.4) | P((6, 12), (26, 12), (25, 22), (7, 22)), "robe", d=5, bias=0.3)
        c.fill(E(16, 15, 9.2, 7.6), "purple", "ball", bias=-1.2, ol="in")
        skull = E(16, 13.6, 8, 6.4) | R(11.4, 17, 9.2, 4.4, 1.2)
        c.fill(skull, "bone", "ball", dither=0.15, box=(16, 14, 9, 8), bias=0.3)
        for s in (-1, 1):
            c.flat(E(16 + s * 3.8, 14.4, 2.6, 2.8), BLACK)
            if f != 3:
                c.flat(E(16 + s * 3.8, 14.8, 1.0, 1.3), rp("soul")[2])
                c.ldot(16 + s * 3.8 - 0.3, 14.4, rp("soul")[4])
        if P_:
            c.flat(P((16, 16), (17, 18), (15, 18)), BLACK)
            for x in (12.8, 14.4, 16, 17.6, 19.2):
                c.seg(x, 19, x, 20.8, rp("bone")[0])
            c.seg(11.8, 19, 20.2, 19, rp("bone")[0])
            c.path([(20.4, 8.6), (19.6, 10), (20.8, 11), (20.2, 12)], rp("bone")[0])
        else:
            c.stamp(13, int(17 + hy), ["..kk...", ".......", "k.k.k.k", "k.k.k.k"], {"k": rp("bone")[0]})
            c.stamp(20, int(8 + hy), ["k.", ".k"], {"k": rp("bone")[1]})
        # candle on the skull
        c.fill(R(13.6, 4.6, 4.8, 4.4) | E(16, 8.6, 4.4, 1.5) | L(12.6, 9, 12.6, 10.6, 0.9) | L(18.8, 9, 18.8, 9.8, 0.9), "bone", "cyl", bias=0.8, ol="in")
        flame(c, 16, 5.4, 3.6, 4.4 if not P_ else 4.2, f, "soul")
    hand(c, 8, 25.4, "bone", 1.8)
    hand(c, 24, 25.4, "bone", 1.8)
    # little grimoire
    c.fill(P((21.6, 20.6), (27.6, 20), (28, 25.4), (22, 26)), "crimson", d=2, bias=0.4)
    c.seg(22.2, 25.2, 27.6, 24.6, TEETH)
    c.flat(E(25, 22.6, 1.0, 1.0), rp("soul")[3])


def sylva(c, f, hy, P_):
    with c.shifted(0, hy):
        for s in (-1, 1):
            m = lambda *q: [(16 + s * (x - 16), y) for x, y in q]
            c.fill(U(C(m((20, 8), (23, 6), (24.6, 2.4)), 1.35, 0.6), C(m((22.6, 6.2), (26, 5.6), (27.8, 3)), 1.1, 0.5), C(m((21, 7), (20.4, 4.4), (20.8, 2.4)), 1.0, 0.5)), "wood", d=1.6, bias=0.7)
        c.fill(E(16, 14, 10.6, 8.6) | P((5.6, 14), (26.4, 14), (27, 24), (24, 27), (21, 24), (11, 24), (8, 27), (5, 24)), "copper", d=5, bias=-0.4)
    feet(c, "brown")
    c.fill(P((12, 19), (20, 19), (23, 27.6), (9, 27.6)), "leaf", d=3)
    for i in range(4):
        c.fill(P((9 + i * 3.6, 24.6), (12.6 + i * 3.6, 24.6), (10.8 + i * 3.6, 28.6)), "leaf", d=1.5, ol="in", bias=[0.6, 0][i % 2])
    with c.shifted(0, hy):
        for s in (-1, 1):
            c.fill(P((16 + s * 7, 13), (16 + s * 13, 11.2), (16 + s * 8, 17)), "skin", d=2)
        c.fill(E(16, 15, 8.6, 7), "skin", "ball", dither=0.15)
        c.fill(P((6.8, 16), (7, 9), (13, 5.6), (22, 6.4), (25.2, 11), (25.2, 16), (22.6, 12.4), (18, 8.8), (14, 11.6), (9.8, 12.2)), "copper", d=2.6, ol="in", bias=0.1)
        eyes(c, f, 15.6, sheen="3f7a36")
        for x in (9.6, 11, 20.8, 22.2):
            c.ldot(x, 18.5, rgba("94504a"))
        c.ldot(10.2, 19.4, rgba("94504a")) if P_ else None
        c.ldot(21.6, 19.4, rgba("94504a")) if P_ else None
        smile(c, 16.4, 18.8, 3, 0.8, rgba("5a2f3a"))
        for x, y, b in ((11, 7.6, 0.4), (14, 6.2, 1), (17.4, 6.0, 0.4), (20.6, 7.2, 1)):
            c.fill(E(x, y, 1.9, 1.2), "leaf", "ball", ol="in", bias=b)
        c.fill(E(22.6, 8.6, 1.5, 1.5), "pink", "ball", ol="in", bias=1)
    # bow
    bx = 24.2
    d = [0, 0, -0.8, 0][f]
    c.seg(bx, 17.4, bx + d, 23, rgba("f6ecd8"))
    c.seg(bx + d, 23, bx, 28.4, rgba("f6ecd8"))
    c.fill(C([(bx, 17), (bx + 3.6, 20), (bx + 3.8, 23), (bx + 3.6, 26), (bx, 28.8)], 0.95), "wood", d=1.4, bias=1)
    hand(c, bx + 2.2, 23.2, "skin", 1.6)
    hand(c, 8.4, 24, "skin", 1.6)


def midas(c, f, hy, P_):
    feet(c, "gold")
    c.fill(P((10, 18), (22, 18), (26, 28.6), (6, 28.6)), "purple", d=4)
    c.fill(R(6.4, 26.6, 19.4, 2), "white", "flat", ol="in", bias=-0.2)
    for x in (8.4, 12.2, 16, 19.8, 23.6):
        c.ldot(x, 27.2, BLACK)
    with c.shifted(0, hy):
        c.fill(E(16, 14, 9.8, 7.8), "dirt", "ball", dither=0.15, bias=0.5)
        c.tint(E(16, 14, 9.8, 7.8) & U(E(8, 11, 4, 3), E(22.6, 17.6, 3.6, 3), P((20, 9), (23, 7), (26, 12), (22, 12.4))), "gold")
        eyes(c, f, 14.6)
        # curly golden beard
        beard = U(*[E(x, y, 2.9, 2.7) for x, y in ((8, 18.6), (11, 20.6), (13.6, 22.6), (16, 23.6), (18.4, 22.6), (21, 20.6), (24, 18.6))], P((8, 18), (24, 18), (20, 24), (12, 24)))
        c.fill(beard, "gold", d=3, bias=0.3)
        for x, y in ((9.6, 19.6), (12.4, 21.8), (16, 23), (19.6, 21.8), (22.4, 19.6)):
            c.path([(x - 1, y), (x, y + 0.9), (x + 1, y)], rp("gold")[1])
        if P_:
            c.flat(P((12.6, 17.6), (19.4, 17.6), (18, 20), (14, 20)), BLACK)
            c.flat(R(13.4, 17.6, 5.2, 1.0), TEETH)
            c.flat(R(17, 17.6, 1.3, 1.0), rp("gold")[4])
            c.fill(E(16, 16.2, 1.6, 1.0), "dirt", "ball", ol=False, bias=1)
            c.seg(9.6, 11.2, 13.4, 12, rp("gold")[1])
            c.seg(22.4, 11.2, 18.6, 12, rp("gold")[1])
        else:
            c.stamp(13, int(18 + hy), ["tttgtt", ".kkkk."], {"t": TEETH, "g": rp("gold")[3], "k": BLACK})
        crown = P((7, 10), (5.4, 2.6), (10, 6), (12.4, 2.2), (16, 5.4), (19.6, 2.2), (22, 6), (26.6, 2.6), (25, 10)) | E(16, 9.6, 9, 1.4)
        c.fill(crown, "gold", "cyl", bias=0.2)
        c.seg(7.6, 8.1, 24.4, 8.1, rp("gold")[1])
        c.fill(E(16, 7.4, 1.5, 1.6), "red", "ball", ol="in", bias=0.8)
        for s in (-1, 1):
            c.fill(E(16 + s * 5.8, 7.4, 1.0, 1.2), "teal", "ball", ol="in", bias=1)
    # tossed coin
    cy = 22.6 + [0, -2.4, -3, -1][f]
    rx = [2.9, 1.4, 2.9, 1.4][f]
    c.fill(E(25.4, cy, rx, 2.9), "gold", "ball", bias=0.8)
    if rx > 2:
        c.seg(25.2, cy - 1.4, 25.2, cy + 1.2, rp("gold")[1])
    hand(c, 24.6, 26.8, "gold", 1.8)
    hand(c, 7.6, 25.4, "dirt", 1.8)


def nyx(c, f, hy, P_):
    w = [0, 0.7, 0, -0.7][f]
    with c.shifted(0, hy):
        hair = U(E(16, 13, 11.2, 9.2), C([(8, 12), (4, 9), (3.2 + w, 4.6)], 3.2, 0.6), C([(12, 7), (9, 4), (10.4 + w, 2)], 3.2, 0.6),
                 C([(20, 7), (22, 4.4), (20 + w, 2.0)], 3.2, 0.6), C([(24, 12), (28, 9), (28 + w, 5)], 3.0, 0.6),
                 C([(7, 16), (4.6, 21), (6.4, 25), (3.8 - w, 27.6)], 3.4, 0.7), C([(25, 16), (27.4, 21), (25.6, 25), (28.2 - w, 27.6)], 3.4, 0.7))
        c.fill(hair, "void", d=5, bias=0.4)
        for x, y, b in ((6, 10, 0), (9, 5.4, 1), (14, 4.6, 0), (20.6, 5, 0), (25.4, 8.6, 1), (5.6, 19.4, 0), (26.4, 18, 0), (5.4, 23.6, 1 if P_ else 0), (26.8, 23, 0)):
            if (x * 7 + y * 3 + f) % 4 > 1 or P_:
                star(c, x, y, WHITE, b)
            else:
                c.ldot(x, y, rp("purple")[3])
    feet(c, "void")
    c.fill(P((12, 18), (20, 18), (23.6, 28.4), (8.4, 28.4)), "purple", d=3)
    for x, y in ((11.6, 26), (14, 23.4), (18.4, 25), (20.6, 27)):
        c.ldot(x, y, rp("gold")[4])
    c.fill(R(10.6, 19.4, 10.8, 2, 1), "void", "hcyl", ol=False, bias=0.5)
    with c.shifted(0, hy):
        c.fill(E(16, 14.8, 8.8, 7.2), "lilac", "ball", dither=0.15)
        c.fill((E(16, 12.4, 10, 7.6) & S(lambda x, y: y < 19)) - E(16.6, 17, 8.4, 8.2) - P((15, 5), (18.6, 13), (12, 13)), "void", d=2.4, ol="in", bias=0.9)
        if f == 3:
            eyes(c, f, 15.4)
        else:
            for s in (-1, 1):
                x = 16 + s * 4.2
                c.flat(E(x, 15.2, 3.0, 3.2), BLACK)
                c.flat(E(x + 0.2, 16.4, 1.6, 1.1), rp("purple")[1])
                c.ldot(x - 1.2, 13.6, WHITE)
                c.ldot(x + 0.8, 15.8, rp("purple")[4])
                if P_:
                    star(c, x + 0.9, 14.4, WHITE)
                    c.ldot(x - 0.8, 16.6, WHITE)
        smile(c, 16, 19.6, 2.6, 0.6, rgba("382858"))
        g = rp("gold")
        if P_:
            c.flat(E(16, 10.6, 1.5) - E(16.9, 10.2, 1.3), g[3])
        else:
            c.stamp(15, int(10 + hy), ["g", "gg"], {"g": g[3]})
    # void orb
    y = 22 + [0, -1, -1, 0][f]
    c.fill(E(25, y, 2.9, 2.9), "purple", "ball", bias=0.6)
    c.flat(E(25.2, y + 0.2, 1.3, 1.3), BLACK)
    hand(c, 23, 26.6, "lilac", 1.5)
    hand(c, 8.6, 24.6, "lilac", 1.5)


# ---- corrupted variants: same person, remapped ramps, broken features ------------------------

def eyeball(c, x, y, r, iris="red", look=(0, 0), ry=None):
    """Wet white eyeball with a small iris."""
    c.fill(E(x, y, r, ry or r), "white", "ball", bias=0.3)
    c.flat(E(x + look[0], y + look[1], r * 0.55, r * 0.6), rp(iris)[2])
    c.flat(E(x + look[0], y + look[1], r * 0.28, r * 0.36), BLACK)
    if c.s > 1:
        c.ldot(x - r * 0.3 + look[0], y - r * 0.3 + look[1], WHITE)
        c.seg(x + r * 0.6, y + r * 0.5, x + r * 0.85, y, rp("blood")[3])


def shine(c, f, x, y, rx, ry, r="soul"):
    """Glowing eye."""
    if f == 3:
        c.seg(x - rx, y + 0.5, x + rx - 0.1, y + 0.5, rp(r)[2])
        return
    c.flat(E(x, y, rx, ry), rp(r)[2])
    c.flat(E(x, y, rx * 0.7, ry * 0.7), rp(r)[3])
    c.flat(E(x - 0.2, y - 0.2, rx * 0.4, ry * 0.4), rp(r)[4])


def drip(c, f, x, y, n, r, w=0.7):
    n += [0, 0.6, 1.2, 0.6][f]
    c.fill(L(x, y, x, y + n, w, w * 1.15), r, "flat", ol="in", bias=0.8, rim=False)


def warden_alt(c, f, hy, P_):
    with c.shifted(0, hy):
        for s in (-1, 1):
            m = [(16 + s * 6, 8), (16 + s * 9.6, 5.6), (16 + s * 11, 2.2)]
            c.fill(C(m, 1.2, 0.5) | C([m[1], (16 + s * 12.6, 5.6)], 0.8, 0.5), "bone", d=1.5, bias=-0.4)
    warden(c, f, hy, P_)
    with c.shifted(0, hy):
        shine(c, f, 12, 15, 2.9, 2.9)
        for x, y, q in ((19, 13.6, 1.3), (21.6, 15.8, 1.3), (18.6, 16.8, 1.0)):
            shine(c, f, x, y, q, q)
        g = rp("soul")[3]
        c.path([(11, 18.6), (12.6, 19.6), (14, 18.6), (15.6, 19.8), (17.2, 18.6), (18.8, 19.6), (20.6, 18.4)], g)
    c.path([(3, 20.6), (5, 22), (4.2, 24)], BLACK)
    eyeball(c, 7, 23.4, 2.3, "toxic", ([0, 0.4, 0.4, 0][f], 0))


def pyra_alt(c, f, hy, P_):
    pyra(c, f, hy, P_)
    with c.shifted(0, hy):
        for pts in ([(8, 14), (9.6, 15.6), (9, 17.6), (11, 19.6)], [(16, 12.4), (16.8, 14), (15.8, 15.4), (16.6, 17)], [(24, 14.6), (22.8, 17.4), (21, 18.4), (21, 20)]):
            c.path(pts, FIRE[3] if P_ else FIRE[2])
            c.ldot(*pts[1], FIRE[4])
        c.flat(E(12, 15.6, 2.5, 2.9), BLACK)
        shine(c, f, 12, 16, 1.5, 1.7, FIRE)
        c.flat(E(20.2, 15.4, 1.8, 0.9 if f != 3 else 0.4), FIRE[4])
        c.flat(P((11.6, 18.6), (20.6, 18.6), (18.4, 21.4), (13.8, 21.4)), FIRE[2])
        c.flat(P((13, 19.2), (19.2, 19.2), (17.8, 20.8), (14.6, 20.8)), FIRE[4])
        for x in (13.2, 15.2, 17.2, 19.0):
            c.seg(x, 18.6, x, 20.2 if P_ else 19, rgba("221820"))


def isolde_alt(c, f, hy, P_):
    isolde(c, f, hy, P_)
    with c.shifted(0, hy):
        c.flat(E(12, 15.4, 2.6, 2.8 if f != 3 else 0.7), WHITE)
        c.flat(E(12, 15.6, 0.8, 1.0 if f != 3 else 0.4), rp("red")[2])
        for x, n in ((10.6, 2.6), (13.2, 3.8)):
            c.fill(P((x - 0.9, 17.4), (x + 0.9, 17.4), (x, 18.6 + n)), "red", "flat", ol="in", bias=0.6)
        # the right half is locked in a block of ice
        ice = P((17, 5.6), (22.6, 3.4), (28, 8), (29, 16), (26, 22.6), (19, 23), (16.4, 17), (18.4, 11.6))
        c.fill(ice, ICE, d=3, hi=1.6, bias=0.3)
        c.flat(E(21.4, 15.6, 2.2, 2.6), ICE[1])
        c.flat(E(21.4, 15.8, 1.2, 1.5), ICE[0])
        c.path([(18.4, 11.6), (22, 9.6), (28, 8)], ICE[4])
        c.path([(22, 9.6), (25, 13.6), (26, 22)], ICE[1])
        c.seg(20, 7.6, 22.4, 5.8, WHITE)
        c.seg(26.4, 12, 26.8, 15.4, WHITE)


def cog_alt(c, f, hy, P_):
    cog(c, f, hy, P_)
    with c.shifted(0, hy):
        # popped lens: the eye hangs on a spring
        z = [0, 0.8, 1.2, 0.4][f]
        c.flat(E(11.4, 13, 3, 3), BLACK)
        pts = [(11.4, 13)]
        for i in range(1, 6):
            pts.append((11.4 - i * 0.7 + (1.2 if i % 2 else -1.2), 13 + i * (1.5 + z * 0.15)))
        c.path(pts, rp("iron")[4])
        eyeball(c, 7.4, 22 + z, 2.5, "brass", (0, 0.3))
        c.fill(E(20.6, 13, 3.2, 3.2), "red", "ball", ol="in", bias=0.8 if f != 3 else -0.6)
        c.flat(E(20.6, 13, 1.1, 1.1), rp("ember")[4])
        # riveted jaw
        c.fill(P((8.6, 16.8), (23.4, 16.8), (22.6, 22.2), (19.6, 24), (12.4, 24), (9.4, 22.2)), "iron", d=3, bias=0.5)
        c.flat(P((10.6, 18.6), (21.6, 18.6), (20.4, 22), (11.8, 22)), BLACK)
        for i in range(5):
            x = 11 + i * 2.1
            c.flat(P((x, 18.6), (x + 1.9, 18.6), (x + 0.95, 20.6)), rp("iron")[4])
            c.flat(P((x + 0.5, 22), (x + 2.4, 22), (x + 1.45, 20.2)), rp("iron")[3])
        for x in (9.8, 22.2):
            c.ldot(x, 17.8, rp("iron")[0])
        # gear through the skull
        a0 = f * math.pi / 12
        gear = U(E(23, 5.8, 3.0), *[L(23, 5.8, 23 + 4.1 * math.cos(a0 + k * math.pi / 3), 5.8 + 4.1 * math.sin(a0 + k * math.pi / 3), 0.8) for k in range(6)])
        c.fill(gear, "brass", d=2, bias=0.5)
        c.flat(E(23, 5.8, 1.1), BLACK)


def morrow_alt(c, f, hy, P_):
    morrow(c, f, hy, P_)
    with c.shifted(0, hy):
        # the beak was never a mask
        c.fill(C([(14, 18.4), (18, 21.6), (22, 25)], 3.4, 0.9), "blood", d=3, bias=0.6)
        c.fill(C([(15, 15), (20, 16.6), (27, 18)], 4, 0.8), "flesh", d=3.4, bias=0.2)
        c.flat(P((13.6, 18.6), (19, 19.2), (25, 19.6), (21.6, 22.8), (18, 21.4)), BLACK)
        for i in range(5):
            x, y = 14.6 + i * 2.1, 18.3 + i * 0.28
            c.flat(P((x, y), (x + 1.5, y + 0.2), (x + 0.6, y + 2)), TEETH)
        for i in range(3):
            c.flat(P((16 + i * 2, 20.9 + i * 0.9), (17.5 + i * 2, 21.4 + i * 0.9), (17.2 + i * 2, 19.6 + i * 0.9)), TEETH)
        drip(c, f, 20, 22.4, 2.6, "toxic")
        # hat eye and boils
        c.fill(E(15, 5.2, 4, 3), "flesh", "ball", bias=-0.4)
        if f != 3:
            eyeball(c, 15, 5.2, 2.3, "toxic", (0.3, 0))
        else:
            c.seg(12.6, 5.6, 17, 5.6, BLACK)
        for x, y, q in ((5.4, 8.6, 1.7), (8, 8, 1.2), (24.6, 8.4, 1.9), (21.4, 3.6, 1.3)):
            c.fill(E(x, y, q), "toxic", "ball", ol="in", bias=0.8)
    for x, y in ((28, 13), (3.6, 14)):
        c.ldot(x + [0, 1, 0, -1][f], y - [0, 0, 1, 1][f], BLACK)


def jack_alt(c, f, hy, P_):
    jack(c, f, hy, P_)
    with c.shifted(0, hy):
        if P_:
            for d in (-1, 1):
                c.fill(L(12 - 1.6 * d, 12.8, 12 + 1.6 * d, 16, 0.45), [BLACK] * 5, "flat", ol=False)
        else:
            c.stamp(10, int(13 + hy), ["k..k", ".kk.", ".kk.", "k..k"], {"k": BLACK})
        c.fill(E(20.2, 14.2, 3, 3), "honey", "ball", bias=0.8, ol="in")
        c.flat(E(20.2, 14.2, 0.8, 2.4) if f != 3 else R(17.6, 14, 5, 0.8), BLACK)
        # porcelain crack and tongue
        c.path([(14.6, 9.6), (15.8, 11.8), (14.8, 13.4), (16.2, 15.4)], BLACK)
        c.path([(12, 16.6), (12, 19.6)], rp("blood")[2])
        z = [0, 0.5, 1, 0.5][f]
        c.fill(C([(17, 19.6), (18.4, 22.6), (16.6 + z, 25.6), (19 + z, 28)], 1.9, 1.1), "pink", d=2, bias=0.5)
        c.path([(17.2, 20), (18, 22.6), (17 + z, 25)], rp("pink")[1])
        for x, k in ((5.4, 12.6), (26.8, 11.8)):
            c.fill(E(x, k + [0, 0.5, 0, 0.5][f], 1.6), "gold", "ball", bias=0.7)
            c.ldot(x, k + 0.8, BLACK)


def mortis_alt(c, f, hy, P_):
    mortis(c, f, hy, P_)
    with c.shifted(0, hy):
        for x, y, n in ((8.6, 8, 3.4), (23.4, 7.6, 2.4)):
            c.fill(R(x - 1.5, y - n + 1, 3, n + 1.6, 0.6) | E(x, y + 2.2, 2.4, 1), "bone", "cyl", bias=0.8, ol="in")
            flame(c, x, y - n + 1.4, 2.8, 3.4, (f + int(x)) % 4, "soul")
        # one living eye, one burning socket
        eyeball(c, 20, 14.6, 2.9, "purple", ([0, -0.6, 0.6, 0][f], 0.2))
        c.flat(E(12, 14.6, 3, 3), BLACK)
        flame(c, 12, 16.8, 4, 6.4, f, "soul", ol=False)
        # broken jaw
        c.flat(P((14.6, 19), (21, 19), (21, 21.8), (18, 20.6), (16, 22)), BLACK)
        c.fill(P((15.6, 21.6), (21.4, 20.6), (21.6, 23.4), (17, 24.4)), "bone", d=2, bias=0.2)
        for x in (17.2, 19.2):
            c.seg(x, 21, x, 22.6, rp("bone")[0])
        c.path([(13, 9.4), (11, 10.4), (11.8, 11.6), (9, 12.4)], BLACK)


def sylva_alt(c, f, hy, P_):
    sylva(c, f, hy, P_)
    with c.shifted(0, hy):
        # four mismatched eyes
        for x, y, q in ((11.4, 15.6, 2.6), (20.6, 15.4, 2.1), (15.8, 12.2, 1.6), (16.6, 17.2, 1.2)):
            c.flat(E(x, y, q), BLACK)
            if not (f == 3 and q > 2):
                c.flat(E(x, y + 0.2, q * 0.6), rp("red")[3])
                c.ldot(x - 0.4, y - 0.4, rp("ember")[4])
        for x, n in ((10.6, 2.6), (21, 2)):
            drip(c, f, x, 18.4, n, "blood", 0.55)
        c.path([(13, 20.2), (14.2, 19.4), (15.2, 20.4), (16.4, 19.4), (17.6, 20.4), (18.8, 19.4)], BLACK)
        # an eye hangs from the antler
        z = [0, 0.4, 0, -0.4][f]
        c.seg(5, 5, 4.4 + z, 9.4, rp("blood")[2])
        eyeball(c, 4.6 + z, 11, 2.1, "red")
        # bracket fungus
        for x, y in ((24.6, 12.6), (25.4, 16)):
            c.fill(E(x, y, 2.4, 1.2), "sand", "ball", bias=0.8)


def midas_alt(c, f, hy, P_):
    midas(c, f, hy, P_)
    with c.shifted(0, hy):
        for s in (-1, 1):
            x = 16 + s * 4.2
            c.flat(E(x, 14.2, 2.8, 3), BLACK)
            c.ldot(x - 0.5, 14, rp("red")[3]) if f != 3 else None
            drip(c, f, x - 0.6, 16.4, 3.4, "gold", 0.8)
            if P_:
                drip(c, (f + 1) % 4, x + 1.2, 16.2, 1.6, "gold", 0.65)
        # screaming mouth
        c.fill(E(16, 20.4, 3, 2.8), [BLACK] * 5, "flat", ol="in", rim=False)
        drip(c, f, 15.4, 18.4, 2, "gold", 0.55)
        # the crown ruby woke up
        c.fill(E(16, 6.8, 3.2, 2.6), "gold", "ball", bias=-0.6)
        if f != 3:
            eyeball(c, 16, 6.8, 2.1, "red", (0, 0.2))
        else:
            c.seg(14, 7, 18, 7, BLACK)
        # flesh under the gilding
        c.path([(8.4, 12), (9.8, 13.6), (8.8, 15.4), (10, 17)], rp("flesh")[0])
        c.path([(23, 11.4), (22.6, 13.6), (24, 15.6)], rp("flesh")[0])
        for x, n in ((6.6, 3), (25.4, 4)):
            drip(c, f, x, 10, n, "gold", 1.0)
    for x, n in ((10, 3), (16, 3.6), (22, 2.6)):
        drip(c, f, x, 24 + hy, n, "gold", 1.1)


def nyx_alt(c, f, hy, P_):
    w = [0, 0.8, 0, -0.8][f]
    with c.shifted(0, hy):
        for s in (-1, 1):
            m = lambda *q: [(16 + s * (x - 16), y) for x, y in q]
            c.fill(C(m((22, 8), (27, 6.4), (27.4, 2.8 + w), (24.6, 2.6)), 2.6, 0.7), "purple", d=2.6, bias=0.2)
            c.fill(C(m((24, 14), (28, 17), (26.4, 21.6), (28 + w, 25), (25.4, 27)), 2.8, 0.7), "purple", d=2.6, bias=0.2)
            for x, y in m((27.6, 17.4), (26.8, 20.6), (27.6, 23.6), (26, 6.2)):
                c.ldot(x, y, rp("pink")[4])
    nyx(c, f, hy, P_)
    with c.shifted(0, hy):
        for s in (-1, 1):
            m = lambda *q: [(16 + s * (x - 16), y) for x, y in q]
            c.fill(C(m((23, 9), (27.4, 8), (28, 4 + w), (25, 3.4)), 2.2, 0.7), "purple", d=2.4, bias=0.4)
            for x, y in m((25.6, 8.4), (27.8, 6)):
                c.ldot(x, y, rp("pink")[4])
            x = 16 + s * 4.2
            c.flat(E(x, 15.8, 2.9, 2.8 if f != 3 else 0.6), WHITE)
            if f != 3:
                c.flat(E(x, 16, 0.8, 1.0), BLACK)
                c.ldot(x - s * 1.4, 14.2, rp("pink")[3])
        for x, y, q in ((16, 10.8, 1.7), (12.4, 11.4, 1.2), (19.6, 11.4, 1.2)):
            c.flat(E(x, y, q), rp("pink")[3])
            c.flat(E(x, y, q * 0.5), BLACK)
        c.flat(P((13.4, 19.2), (18.6, 19.2), (17.4, 21.6), (14.6, 21.6)), BLACK)
        for x in (13.8, 15.4, 17):
            c.flat(P((x, 19.2), (x + 1.4, 19.2), (x + 0.7, 20.6)), WHITE)


FIRE, ICE = rp("ember"), rp("ice")

ALT_RAMPS = {
    "warden": {"skin": "char", "copper": "char", "green": "moss", "leaf": "robe", "ember": "soul", "wood": "ash", "brown": "robe"},
    "pyra": {"fire": "blue", "ember": "ghost", "skin": "char", "red": "void"},
    "isolde": {"ice": "crimson", "frostskin": "ice", "blue": "crimson", "snow": "cloth"},
    "cog": {"skin": "cloth", "copper": "char", "teal": "red", "brown": "iron", "wood": "char", "flesh": "red"},
    "morrow": {"robe": "moss", "bone": "flesh", "toxic": "blood"},
    "jack": {"pale": "white", "red": "toxic", "robe": "crimson", "copper": "teal", "purple": "red"},
    "mortis": {"bone": "ash", "robe": "crimson", "soul": "ember", "purple": "char"},
    "sylva": {"skin": "mossy", "copper": "char", "leaf": "crimson", "wood": "bone", "pink": "flesh"},
    "midas": {"dirt": "gold", "purple": "char", "white": "cloth"},
    "nyx": {"lilac": "void", "void": "teal", "purple": "pink", "pink": "gold"},
}
BASE = "warden pyra isolde cog morrow jack mortis sylva midas nyx".split()


def build(name):
    fn = globals()[name]
    alt = name.endswith("_alt")
    REMAP.clear()
    REMAP.update(ALT_RAMPS[name[:-4]] if alt else {})
    frames = []
    for f in range(4):
        c = Art(32, 32)
        c.noeyes = alt
        fn(c, f, [0, 1, 1, 0][f], False)
        c.outline()
        c.erase_margin()
        frames.append(c)
    save_strip("heroes/" + name, frames)
    c = Art(64, 64, 2.45, 32 - 16 * 2.45, 32 - 13.5 * 2.45)
    c.noeyes = alt
    fn(c, 0, 0, True)
    c.outline()
    save_strip("heroes/" + name + "_portrait", [c])


if __name__ == "__main__":
    for n in BASE + [b + "_alt" for b in BASE]:
        if len(sys.argv) < 2 or n in sys.argv[1:]:
            build(n)
