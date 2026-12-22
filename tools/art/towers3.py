"""v3.3 towers: idle strips (4 frames, 32x40), fire strips (2 frames), projectiles (12x12) and battle effects (sprites/fx).

python3 towers3.py [id ...]      towers, fire strips and projectiles (all when no id is given)
python3 towers3.py fx            effect sprites
python3 towers3.py sheet out.png [id ...]   review sheet: idle frames and fire frames
Same conventions as towers.py: f is the idle frame (3 blinks), k is 0 (idle) or 1..2 (attack frames).
"""
import math
import os
import sys

from PIL import Image

from forms import *
from pixelkit import ROOT, save_strip
from towers import BOB, TEETH, WOB, bolt, burst, dots, drum, eye, frame, grump, pair, plinth, puff, vflame

GLOB = (14, 10, 16, 255)


def rot(px, py, a, pts):
    """Points given relative to the pivot, rotated by a (positive swings the bottom to the left)."""
    ca, sa = math.cos(a), math.sin(a)
    return [(px + x * ca - y * sa, py + x * sa + y * ca) for x, y in pts]


def mouth(c, x, y, w, h, tongue=True):
    """Open dark mouth with a top row of teeth."""
    c.fill(E(x, y, w, h), [BLACK] * 5, "flat", ol=False, rim=False)
    c.rect(int(x - w * 0.6), int(y - h + 1), max(1, int(w * 1.2)), 1, TEETH)
    if tongue and h > 1.6:
        c.fill(E(x + 0.4, y + h * 0.45, w * 0.55, h * 0.42), "pink", "flat", ol=False, rim=False, bias=0.5)


def arcs(c, x, y, r, col, side=(-1, 1), span=0.9):
    """Sound / pull rings, drawn after the outline."""
    pts = []
    for s in side:
        for i in range(-4, 5):
            a = (0 if s > 0 else math.pi) + i * span / 4
            pts.append((x + r * math.cos(a), y + r * math.sin(a)))
    dots(c, pts, col)


# ---- batch 1 --------------------------------------------------------------------------------

def bellringer(c, f, k):
    plinth(c, 12, 34, "stone", 2)
    for x in (5, 23):
        c.fill(R(x, 12, 4, 23, 1), "stone", "cyl", bias=0.1)
        for y in (17, 23, 29):
            c.rect(x + 1, y, 2, 1, rp("stone")[1])
    c.fill(P((16, 0.6), (29.6, 11), (2.4, 11)), "brick", d=3, bias=0.2)
    for x in (9, 16, 23):
        c.seg(16, 2, x, 10.6, rp("brick")[1])
    c.fill(R(4, 10.6, 24, 2.6, 0.8), "wood", "hcyl", bias=0.4)
    a = [0, 0.1, 0, -0.1][f] if not k else [0, 0.42, -0.3][k]
    body = rot(16, 13, a, [(-3.4, 0), (3.4, 0), (5, 3), (5.6, 11), (8.6, 17), (-8.6, 17), (-5.6, 11), (-5, 3)])
    c.fill(P(*body) | E(*rot(16, 13, a, [(0, 1.6)])[0], 4.4, 2.6), "brass", "cyl", bias=0.3)
    c.fill(P(*rot(16, 13, a, [(-8.4, 14.6), (8.4, 14.6), (8.8, 17), (-8.8, 17)])), "gold", "flat", ol="in", bias=0.6)
    cx, cy = rot(16, 13, a, [(0, 8)])[0]
    sh = f == 3 and not k
    if k:
        for x in (cx - 5, cx + 2):
            eye(c, round(x), round(cy - 2), 3, 3, angry=1 if x < cx else -1, lid="brass")
    else:
        pair(c, round(cx - 4.6), round(cx + 1.6), round(cy - 2), 3, 4, shut=sh)
    mx, my = rot(16, 13, a, [(0, 17.2)])[0]
    c.fill(E(mx, my, 6.6, 1.6 + (k > 0) * 1.2), [BLACK] * 5, "flat", ol=False, rim=False)
    tx, ty = rot(16, 13, a * 0.3, [(0, 19.6 + (k > 0))])[0]
    c.fill(L(mx, my, tx, ty, 1.2, 1.7), "pink", "ball", bias=0.4)
    c.ldot(cx - 6, cy - 4, rp("gold")[4])
    if k:
        for i, r in enumerate((8.6, 11.6)):
            arcs(c, mx, my - 3, r + k, rp("honey")[4 - i], span=0.8)


def catapult(c, f, k):
    for x in (7, 25):
        c.fill(E(x, 33.6, 4, 4), "wood", "ball")
        c.fill(E(x, 33.6, 1.4), "iron", "ball", ol="in", bias=0.6)
    c.fill(R(3, 27, 26, 4, 1), "wood", "hcyl", bias=0.2)
    c.rect(5, 29, 22, 1, rp("wood")[1])
    for x in (10, 23):
        c.fill(L(x, 28, 18, 14, 1.4), "wood", "cyl", bias=0.2)
    c.fill(R(14, 22, 9, 4.4, 1), "sand", "hcyl", bias=0.2)
    for x in (16, 19):
        c.rect(x, 22, 1, 5, rp("sand")[1])
    end = [(9.5, 18), (19, 10), (29, 11)][k]  # idle boulder kept inside the 32px frame (face was cut off)
    wob = BOB[f] * 0.5 if not k else 0
    end = (end[0], end[1] + wob)
    c.fill(L(19, 25, end[0], end[1], 1.5, 1.2), "wood", "cyl", bias=0.5)
    c.fill(E(end[0], end[1] + 0.6, 4, 2.4), "brown", "ball", bias=0.2)
    c.fill(E(18, 14, 1.8), "iron", "ball", bias=0.4)
    if k == 2:
        dots(c, [(24, 3), (26, 5), (22, 2)], rp("stone")[3])
        return
    bx, by = (end[0] + 0.6, end[1] - 4.6) if k == 0 else (19, 6)
    c.fill(E(bx, by, 6 - (k > 0), 5.4 - (k > 0)), "stone", "ball", dither=0.16)
    for dx, dy in ((-3.4, -2.6), (3, 2.2), (4, -1.8)):
        c.ldot(bx + dx, by + dy, rp("stone")[1])
    if k:
        burst(c, 19, 9, 4, 0.4, "white", 4, 0.8)
        return
    pair(c, round(bx - 4), round(bx + 1), round(by - 2), 3, 3, shut=f == 3)
    c.stamp(round(bx - 3), round(by + 2), [".kkkk.", "kttttk", ".kkkk."], {"k": BLACK, "t": TEETH})


def scarecrow(c, f, k):
    c.fill(E(16, 36, 10, 2.4), "dirt", "ball", bias=-0.3)
    c.fill(R(14.6, 14, 2.8, 22), "wood", "cyl", bias=0.2)
    up = 0 if not k else [0, -3, -4][k]
    for s in (-1, 1):
        c.fill(L(16, 18, 16 + s * 11, 18 + up, 1.6), "wood", "cyl", bias=0.3)
        c.fill(L(16 + s * 6, 18 + up * 0.5, 16 + s * 11, 18 + up, 2.4, 2.6), "red", d=2, bias=0.1)
        hx = 16 + s * 13
        for d in (-1.6, 0, 1.6):
            c.fill(L(hx - s * 1.2, 18 + up, hx + s * 1.4, 18 + up + d * 1.2, 0.7), "honey", "flat", bias=0.6, ol=False)
    c.fill(P((10, 16), (22, 16), (23.4, 29), (8.6, 29)), "red", d=3, bias=0)
    for y in (19, 23, 27):
        c.rect(10, y, 12, 1, rp("red")[1])
    for x in (13, 18):
        c.seg(x, 16.6, x + (x - 16) * 0.1, 28.4, rp("red")[1])
    c.fill(R(17.4, 21, 4, 4), "blue", "flat", ol="in", bias=0.5)
    c.stamp(9, 29, ["y.y.yy.y.y.yy"], {"y": rp("honey")[3]})
    hy = 9.6 + (BOB[f] * 0.5 if not k else -1)
    lean = WOB[f] * 0.4 if not k else 0
    c.fill(E(16 + lean, hy, 7, 6.4), "sand", "ball", dither=0.12)
    c.fill(P((8 + lean, hy - 3), (24 + lean, hy - 3), (19 + lean, hy - 7), (16 + lean, hy - 12), (13 + lean, hy - 7)), "brown", d=2.4, bias=0.2)
    c.fill(R(6 + lean, hy - 3.8, 20, 1.8, 0.8), "brown", "hcyl", bias=0.6)
    c.rect(round(18 + lean), round(hy - 7), 2, 2, rp("teal")[3])
    ex, ey = round(11.6 + lean), round(hy - 1)
    for x in (ex, ex + 6):
        if f == 3 and not k:
            c.stamp(x, ey + 1, ["k.k", ".k.", "k.k"], {"k": BLACK})
        else:
            c.fill(E(x + 1.5, ey + 1.5, 1.9), [BLACK] * 5, "flat", ol=False, rim=False)
            c.dot(x + 1, ey + 1, WHITE if not k else rp("honey")[4])
    if k:
        c.fill(E(16 + lean, hy + 3.4, 3.4, 2 + k * 0.4), [BLACK] * 5, "flat", ol=False, rim=False)
        for i in range(-2, 3):
            c.dot(16 + lean + i * 1.4, hy + 3.4 - (2 + k * 0.4) + 0.2, rp("sand")[3])
        for x in (5, 16, 27):
            y0 = 2 + (k == 2) * 3
            dots(c, [(x - 1, y0), (x, y0 + 1), (x + 1, y0), (x - 1, y0 + 2), (x, y0 + 3), (x + 1, y0 + 2)], rp("honey")[4])
    else:
        c.rect(round(12.6 + lean), round(hy + 3), 7, 1, BLACK)
        for i in range(4):
            c.rect(round(13 + lean + i * 2), round(hy + 2), 1, 3, BLACK)
    # crow on the right arm
    if not k:
        cw = [0, -1, 0, 0][f]
        c.fill(E(26, 14 + cw, 2.6, 2.2) | E(24.6, 12 + cw, 1.8), "void", "ball", bias=0.5)
        c.dot(23, 12 + cw, rp("honey")[3])
        c.dot(22, 12 + cw, rp("honey")[3])
        c.dot(24, 11 + cw, WHITE)
    else:
        y = [0, 6, 2][k]
        c.fill(P((24, y + 2), (29.6, y), (27, y + 3), (29.6, y + 5), (24, y + 3)), "void", d=1.4, bias=0.4)
        c.dot(23, y + 2, rp("honey")[3])


def owl_nest(c, f, k):
    c.fill(P((9, 22), (23, 22), (25, 35), (28, 36.6), (4, 36.6), (7, 35)), "wood", "cyl", bias=-0.2)
    for x in (11, 15, 19):
        c.seg(x, 24, x + (x - 15) * 0.15, 35, rp("wood")[1])
    c.fill(E(16, 29, 2.4, 3), "char", "flat", ol="in", bias=-1)
    if f != 1:
        dots(c, [(15, 29), (17, 29)], rp("honey")[4])
    wing = 0 if not k else [0, 7, 4][k]
    for s in (-1, 1):
        if wing:
            c.fill(P((16 + s * 5, 10), (16 + s * (9 + wing), 6), (16 + s * (7 + wing), 10), (16 + s * (9 + wing), 13), (16 + s * (6 + wing), 16),
                     (16 + s * (7 + wing * 0.7), 19), (16 + s * 5, 21)), "brown", d=2, bias=0.1)
        else:
            c.fill(P((16 + s * 5, 10), (16 + s * 9, 13), (16 + s * 10, 20), (16 + s * 5, 21)), "brown", d=2.4, bias=0.1)
        for i in range(3):
            c.ldot(16 + s * (7 + wing * 0.7 + i), 15 + i * 1.6, rp("brown")[1])
    c.fill(E(16, 14, 8, 8.4), "brown", "ball", dither=0.12, bias=0.2)
    c.fill(E(16, 17.6, 4.6, 4.4), "sand", "ball", ol="in", bias=0.6)
    for x, y in ((14, 16), (17, 17), (15, 19), (18, 19.6)):
        c.ldot(x, y, rp("sand")[2])
    for s in (-1, 1):
        c.fill(P((16 + s * 3, 7.6), (16 + s * 7.4, 2.6), (16 + s * 7.6, 9)), "brown", d=1.6, bias=0.4)
    # twig nest
    c.fill(E(16, 22.6, 12.4, 3.4), "brown", "ball", bias=-0.4)
    br = rp("wood")
    for x0, y0, x1, y1 in ((4, 22, 11, 24), (8, 25, 15, 21), (14, 24, 22, 22), (19, 21, 28, 24), (23, 25, 27, 21), (9, 20, 5, 24)):
        c.seg(x0, y0, x1, y1, br[3 if (x0 + y0) % 2 else 1])
    look = [0, 1, 0, -1][f] if not k else 0
    for x in (12, 20):
        c.fill(E(x, 12, 3.6), "honey" if not k else "ember", "ball", ol=True, bias=0.8)
        if f == 3 and not k:
            c.fill(R(x - 3.6, 9, 7.2, 3.4), "brown", "flat", ol=False, bias=0)
            c.rect(x - 3, 12, 7, 1, BLACK)
        else:
            c.fill(E(x + look, 12.2, 2.2 if not k else 1.4, 2.4), [BLACK] * 5, "flat", ol=False, rim=False)
            c.dot(x - 1 + look, 11, WHITE)
    c.fill(P((14.6, 14), (17.4, 14), (16, 17.4)), "honey", "flat", bias=0.4)
    if k:
        burst(c, 16, 6, [0, 4.6, 3][k], 0.35, "honey", 4, 0.78)


def tar_pit(c, f, k):
    c.fill(E(16, 33, 14, 4.4), "stone", "ball", bias=-0.3, dither=0.14)
    c.fill(E(16, 32.6, 12, 3.4), "dark", "flat", ol="in", bias=1)
    c.flat(E(11, 31.6, 3, 0.8), rp("dark")[4])
    up = BOB[f] * 0.5 if not k else [0, -1, 0][k]
    c.fill(E(16, 19 + up, 8, 8) | R(8, 19 + up, 16, 13.6 - up), "dark", "ball", bias=1.3, dither=0.1)
    c.fill(E(16, 32.4, 10, 1.6), "dark", "flat", ol=False, bias=1.4)
    for x, n in ((8.6, 3 + f % 2), (23.4, 5 - f % 2), (12.4, 2)):
        c.fill(L(x, 24 + up, x, 24 + up + n, 1.2, 1.5), "dark", "flat", ol="in", bias=2)
    c.flat(E(12.6, 14 + up, 2.2, 1.4), rp("dark")[4])
    c.dot(11, 15 + up, WHITE)
    ey = round(16 + up)
    if f == 3 and not k:
        for x in (10, 18):
            c.rect(x, ey + 2, 4, 1, WHITE)
    else:
        for x in (10, 18):
            c.rect(x, ey, 4, 5, WHITE)
            c.rect(x + 1 + (x > 16 and not k), ey + 1 + (k > 0), 2, 3, BLACK)
    if k:
        mouth(c, 16, 24.4 + up, 3.6, 2.4)
        gy = [0, 2, 0][k]
        c.fill(E(16, gy + 1, 2.8, 2.4) | P((14, gy + 2), (18, gy + 2), (16, gy + 5)), "dark", "ball", bias=1.4)
        dots(c, [(13, gy + 7), (19, gy + 8), (16, gy + 9)], rp("dark")[3])
    else:
        c.stamp(12, round(23 + up), ["k......k", ".kkkkkk.", "..p..p.."], {"k": BLACK, "p": rp("pink")[3]})
    bb = [((7, 32), (24, 32)), ((8, 33), (25, 32)), ((6, 32), (23, 33)), ((9, 33), (26, 33))][f]
    for x, y in bb:
        c.fill(E(x, y, 1.4, 1.1), "dark", "ball", bias=1.8)


def mirror(c, f, k):
    plinth(c, 10, 34, "stone", 2)
    c.fill(R(10, 27, 12, 7, 1), "stone", "cyl", bias=0.2)
    c.fill(R(8.6, 26, 14.8, 2.4, 0.8), "stone", "hcyl", bias=0.6)
    c.fill(R(14, 23, 4, 4), "brass", "cyl", bias=0.2)
    c.fill(E(16, 13.6, 9.2, 11.4), "brass", "ball", bias=0.3)
    for i in range(10):
        a = i * math.pi / 5
        c.ldot(16 + 8.4 * math.cos(a), 13.6 + 10.6 * math.sin(a), rp("brass")[4])
    glass = E(16, 13.6, 7, 9.2)
    c.fill(glass, "ghost", "ball", ol="in", bias=0.2, dither=0.1)
    sx = [0, 3, 6, 9][f] if not k else 4
    c.flat(glass & S(lambda x, y: 0 <= (x + y * 0.6) - (12 + sx) < 1.6 or 0 <= (x + y * 0.6) - (15 + sx) < 0.8), rp("ghost")[4])
    # the one in the mirror
    if f == 3:
        c.rect(11, 12, 3, 1, rp("ghost")[0])
        c.rect(18, 12, 3, 1, rp("ghost")[0])
    else:
        for x in (11, 18):
            c.rect(x, 10, 3, 4, rp("ghost")[0])
            c.dot(x + 2, 11, rp("ghost")[4])
    c.stamp(13, 16, ["k....k", ".kkkk."], {"k": rp("ghost")[0]})
    # crest with an eye on top
    c.fill(P((12, 3.6), (16, -0.4), (20, 3.6), (16, 5.4)), "purple", d=1.6, bias=0.6)
    c.rect(15, 2, 2, 2, BLACK)
    c.dot(15, 2, WHITE)
    for s in (-1, 1):
        c.fill(C([(16 + s * 7, 21), (16 + s * 10.6, 24), (16 + s * 11, 30)], 1.6, 1), "purple", d=1.4, bias=0.2)
    sp = ((7, 6), (25, 9), (24, 21), (8, 19))[f]
    dots(c, [sp, (sp[0] + 1, sp[1]), (sp[0] - 1, sp[1]), (sp[0], sp[1] - 1), (sp[0], sp[1] + 1)], WHITE)


# ---- batch 2 --------------------------------------------------------------------------------

def mine_cart(c, f, k):
    c.fill(R(2, 35, 28, 2), "wood", "hcyl", bias=-0.2)
    for x in (4, 10, 16, 22, 27):
        c.rect(x, 34, 2, 4, rp("wood")[1])
    c.rect(2, 34, 28, 1, rp("iron")[3])
    dx = 0 if not k else [0, -2, -1][k]
    rock = WOB[f] * 0.25 if not k else 0
    for x in (9.6, 22.4):
        c.fill(E(x + dx, 32.4, 3.4), "iron", "ball", bias=-0.2)
        c.fill(E(x + dx, 32.4, 1.2), "brass", "ball", ol="in", bias=0.5)
    with c.shifted(dx, rock):
        # load: dynamite and coal
        for i, x in enumerate((10, 13, 16, 19, 22)):
            c.fill(R(x - 1.2, 12 + (i % 2) * 2, 2.6, 8), "red", "cyl", bias=0.3)
        for x, y in ((8, 18), (24, 17), (12, 18.6), (20, 18.4)):
            c.fill(E(x, y, 2.6, 2), "char", "ball", bias=1)
        c.fill(P((4, 19), (28, 19), (25.6, 32), (6.4, 32)), "iron", "cyl", bias=0.1)
        c.fill(R(3.4, 18, 25.2, 2.6, 1), "wood", "hcyl", bias=0.4)
        for x in (5, 26):
            for y in (22, 26, 30):
                c.dot(x + (x > 16) * -0.4 * (y - 19) / 4 + (x < 16) * 0.4 * (y - 19) / 4, y, rp("iron")[4])
        grump(c, 9, 22, -1, f == 3 and not k, "iron")
        grump(c, 19, 22, 1, f == 3 and not k, "iron")
        if k:
            c.fill(E(16, 29.4, 4, 1.8), [BLACK] * 5, "flat", ol=False, rim=False)
            c.rect(13, 28, 7, 1, TEETH)
        else:
            c.stamp(12, 28, ["kkkkkkkk", "ktktktkk"], {"k": BLACK, "t": TEETH})
        c.path([(16, 12), (17, 9), (19, 8)], rp("sand")[2])
        sp = rp("fire")
        if k:
            burst(c, 19 + dx, 7, [0, 5, 3.4][k], 0.4, "fire", 6)
        else:
            dots(c, [(19, 7), (20 + f % 2, 6), (18, 6 - f % 2), (21, 8 - (f == 2))], sp[4])
            c.dot(19, 8, sp[3])


def piggy_bank(c, f, k):
    c.fill(E(16, 36, 12, 2), "dirt", "ball", bias=-0.4)
    b = BOB[f] * 0.5
    for x in (8, 13, 19, 24):
        c.fill(R(x - 1.8, 30, 3.6, 6, 1), "pink", "cyl", bias=-0.2)
        c.rect(x - 1, 35, 2, 1, rp("pink")[0])
    c.fill(C([(27, 22), (30, 20), (28.6, 18), (29.6, 16)], 0.8), "pink", d=1, bias=0.2)
    with c.shifted(0, b):
        for s in (-1, 1):
            c.fill(P((16 + s * 4, 14), (16 + s * 9.6, 9.6), (16 + s * 8.6, 16)), "pink", d=1.6, bias=0.4)
        c.fill(E(16, 22, 12, 10), "pink", "ball", dither=0.12, bias=0.2)
        c.fill(R(13, 12.4, 6, 1.6), "flesh", "flat", ol=True, bias=-2)
        c.fill(E(16, 25.4, 4.6, 3.4), "pink", "ball", ol=True, bias=0.6)
        c.fill(E(14.4, 25.6, 0.9, 1.3), [BLACK] * 5, "flat", ol=False, rim=False)
        c.fill(E(17.6, 25.6, 0.9, 1.3), [BLACK] * 5, "flat", ol=False, rim=False)
        if f == 3:
            c.rect(9, 20, 4, 1, BLACK)
            c.rect(19, 20, 4, 1, BLACK)
        else:
            pair(c, 9, 19, 18, 4, 4)
        for x in (7, 24):
            c.rect(x, 23, 2, 1, rp("pink")[4])
        c.rect(14, 29, 4, 1, BLACK)
        c.dot(17, 30, rp("pink")[4])
        # a plaster on the bum
        c.fill(P((21, 28), (26, 26), (26.6, 27.8), (21.6, 29.8)), "sand", "flat", bias=1)
        c.dot(23, 28, rp("sand")[1])
        c.dot(24, 27, rp("sand")[1])
    cy = [9.6, 8.6, 9.6, 10.4][f] + b
    c.fill(E(16, cy, 2.6, 2.8) - R(12, 12.4 + b, 8, 4), "gold", "ball", bias=0.6)
    c.ldot(16, cy - 1, rp("gold")[1])


def snowman(c, f, k):
    c.fill(E(16, 36, 12, 2), "snow", "ball", bias=-0.6)
    c.fill(E(16, 30, 10.4, 7), "snow", "ball", dither=0.1)
    up = 0 if not k else [0, -6, -4][k]
    for s in (-1, 1):
        ax, ay = 16 + s * 13, 15 + up + WOB[(f + (s > 0)) % 4] * 0.5
        c.fill(L(16 + s * 6, 20, ax, ay, 0.8), "wood", "flat", ol=True, bias=0.4)
        c.fill(L(ax, ay, ax + s * 1.6, ay - 2.4, 0.6), "wood", "flat", ol=True, bias=0.4)
        c.fill(L(ax - s * 2, ay + 1.6 - up * 0.1, ax - s * 2.6, ay - 1.4, 0.6), "wood", "flat", ol=True, bias=0.4)
    c.fill(E(16, 20.6, 7.6, 6), "snow", "ball", dither=0.1)
    for y in (19, 22.4):
        c.fill(E(16, y, 1.2), "char", "ball", bias=1)
    hb = BOB[f] * 0.5 if not k else -1
    with c.shifted(0, hb):
        c.fill(E(16, 10.6, 6.8, 5.8), "snow", "ball", dither=0.1, bias=0.2)
        c.fill(R(8.6, 14.6, 14.8, 2.8, 1.2), "red", "hcyl", bias=0.3)
        c.fill(P((19, 16), (22.6, 16), (23.6, 23 + WOB[f] * 0.5), (20.4, 23)), "red", d=1.4, bias=0)
        for x in (10, 13, 16, 19, 22):
            c.ldot(x, 15.4, rp("red")[1])
        c.rect(20, 19, 3, 1, rp("red")[1])
        c.fill(P((10, 6.6), (22, 5.6), (21.4, 0.8), (11, 1.6)), "iron", "cyl", bias=0.1)
        c.fill(R(8.6, 5.4, 15, 2.2, 1), "iron", "hcyl", bias=0.5)
        if f == 3 and not k:
            c.rect(11, 10, 3, 1, BLACK)
            c.rect(18, 10, 3, 1, BLACK)
        else:
            c.fill(E(12.6, 9.6, 1.7, 1.9), "char", "ball", bias=0.6)
            c.fill(E(19.4, 9.6, 1.7, 1.9), "char", "ball", bias=0.6)
            c.dot(12, 8 + hb, WHITE)
            c.dot(19, 8 + hb, WHITE)
        c.fill(P((15.4, 10.6), (16.4, 12.6), (23, 11.8)), "fire", "flat", ol=True, bias=0.8)
        if k:
            c.fill(E(16, 13.4, 1.8, 1.4), [BLACK] * 5, "flat", ol=False, rim=False)
        else:
            dots(c, [(13, 13 + hb), (14, 14 + hb), (16, 14 + hb), (18, 14 + hb), (19, 13 + hb)], BLACK)
            c.fill(L(17, 14.4, 17, 15.6 + f % 2, 0.6), "ice", "flat", ol=False, bias=2)
    if k:
        for i, (x, y) in enumerate(((19, 8), (24, 5), (28, 3), (26, 8))):
            r = 1.2 + i * 0.4 + (k == 2) * 0.6
            puff(c, x + (k == 2) * 1, y + (i == 3) * 2, r, "ice")


def hydra(c, f, k):
    c.fill(E(16, 34, 13.6, 3.6), "teal", "ball", bias=-0.2)
    c.flat(E(11, 33.4, 3, 0.8), rp("teal")[4])
    heads = ((-1, 7, 15), (1, 25, 15), (0, 16, 8))
    lunge = 0 if not k else [0, 1, 0.6][k]
    for i, (s, hx, hy) in enumerate(heads):
        sw = WOB[(f + i) % 4] * 0.8 if not k else 0
        hx2, hy2 = hx + s * lunge * 1.6 + sw, hy - lunge * 2 + (i == 2) * -lunge
        c.fill(C([(16 + s * 3, 30), (16 + s * 5 + sw * 0.4, 24), (hx2 - s * 1, hy2 + 5), (hx2, hy2 + 2)], 2.6, 2), "green", d=2, bias=0.2)
    c.fill(E(16, 30, 10, 6), "green", "ball", dither=0.12, bias=0.1)
    c.fill(E(16, 31.6, 6, 3.4), "sand", "ball", ol="in", bias=0.4)
    for y in (30, 32):
        c.rect(12, y, 8, 1, rp("sand")[2])
    for i, (s, hx, hy) in enumerate(heads):
        sw = WOB[(f + i) % 4] * 0.8 if not k else 0
        hx2, hy2 = hx + s * lunge * 1.6 + sw, hy - lunge * 2 + (i == 2) * -lunge
        for t in (-1, 1):
            c.fill(P((hx2 + t * 2.4, hy2 - 2), (hx2 + t * 4, hy2 - 6), (hx2 + t * 1, hy2 - 3)), "bone", "flat", bias=0.6)
        c.fill(E(hx2, hy2, 5, 4.2), "green", "ball", bias=0.4)
        ex = round(hx2 - 4)
        if f == 3 and not k:
            c.rect(ex, round(hy2 - 1), 3, 1, BLACK)
            c.rect(ex + 5, round(hy2 - 1), 3, 1, BLACK)
        else:
            for x in (ex, ex + 5):
                c.rect(x, round(hy2 - 3), 3, 3, rp("honey")[4])
                c.rect(x + 1, round(hy2 - 3), 1, 3, BLACK)
        if k:
            c.fill(E(hx2, hy2 + 2, 3.4, 2), [BLACK] * 5, "flat", ol=False, rim=False)
            dots(c, [(hx2 - 2, hy2 + 1), (hx2, hy2 + 1), (hx2 + 2, hy2 + 1), (hx2 - 1, hy2 + 3), (hx2 + 1, hy2 + 3)], TEETH)
        else:
            c.rect(round(hx2 - 3), round(hy2 + 1), 7, 1, BLACK)
            for t in (-2, 0, 2):
                c.dot(hx2 + t, hy2 + 2, TEETH)
    if k:
        dots(c, [(16, 1 + k), (15, 3 + k), (17, 4 + k)], rp("toxic")[4])
    else:
        c.fill(L(17, 9 + BOB[f] * 0, 17, 10.6 + f % 3, 0.6), "toxic", "flat", ol=False, bias=2)


def necro_totem(c, f, k):
    c.fill(E(16, 35.6, 12.4, 2.6), "dirt", "ball", bias=-0.3)
    for x, y in ((5, 33), (26, 32.6)):
        c.fill(R(x - 1.2, y - 3, 2.4, 3.4), "bone", "cyl", bias=0.4)
        vflame(c, x, y - 3, 2.6, 4 + (f + x) % 2, f, "soul", ol=False)
    c.fill(R(14, 6, 4, 30), "wood", "cyl", bias=-0.2)
    for s in (-1, 1):
        c.fill(C([(16, 19), (16 + s * 7, 16), (16 + s * 10, 19), (16 + s * 11, 23)], 1.1, 0.8), "bone", d=1.2, bias=0.4)
        c.fill(E(16 + s * 11, 24, 1.2, 1.6), "bone", "ball", bias=0.4)
    jaw = 0 if not k else 1.6
    g = rp("soul")
    for i, (y, r) in enumerate(((28, 5.6), (19.6, 5.4), (11, 6))):
        if i == 2:
            vflame(c, 16, y - 4, 9 + k * 2, 8 + k * 3, f + k, "soul")
        j = jaw if i == 2 or (k and i == 1) else WOB[(f + i) % 4] * 0.3 + 0.3
        c.fill(R(16 - r * 0.6, y + 1, r * 1.2, 3 + j, 1), "bone", "cyl", bias=0.2)
        c.fill(E(16, y - 1, r, r * 0.82), "bone", "ball", bias=0.4, dither=0.1)
        for x in (round(16 - r * 0.55 - 1), round(16 + r * 0.55 - 1)):
            c.rect(x, round(y - 2), 3, 3, BLACK)
            if f != 3 or k or i < 2:
                c.rect(x + 1, round(y - 1), 1, 1, g[4 if k else 3])
        c.dot(15, y + 1, BLACK)
        c.dot(16, y + 1, BLACK)
        c.rect(round(16 - r * 0.5), round(y + 2.6 + j), round(r), 1, BLACK)
        for t in range(3):
            c.dot(round(16 - r * 0.4) + t * 2, round(y + 2.6), TEETH)
    if k:
        for i in range(5):
            a = i * 2 * math.pi / 5 + k
            dots(c, [(16 + (9 + k * 2) * math.cos(a), 12 + (7 + k) * math.sin(a))], g[4])


def storm_rod(c, f, k):
    plinth(c, 9, 34, "stone", 2)
    c.fill(R(14.6, 5, 2.8, 30), "copper", "cyl", bias=0.2)
    c.fill(P((14.6, 6), (16, 0.6), (17.4, 6)), "copper", "flat", bias=1)
    for y in (27, 29.4, 31.8):
        c.fill(R(11.6, y, 8.8, 1.8, 0.8), "copper", "hcyl", bias=0.6)
    for y in (6.6, 9):
        c.fill(R(13, y, 6, 1.6, 0.6), "copper", "hcyl", bias=0.6)
    # the jar with somebody inside
    c.fill(R(9.6, 12.4, 12.8, 2, 0.8), "brass", "hcyl", bias=0.4)
    c.fill(R(9.6, 24, 12.8, 2, 0.8), "brass", "hcyl", bias=0.2)
    glass = R(10.4, 14.2, 11.2, 9.8, 2)
    c.fill(glass, "blue", "flat", ol=True, bias=0.6 + (k > 0) * 1.2)
    c.fill(E(16, 19.6, 4.4, 3.8), "ghost", "ball", ol=False, bias=0.6 + (k > 0))
    if f == 3 and not k:
        c.rect(13, 19, 2, 1, BLACK)
        c.rect(17, 19, 2, 1, BLACK)
    else:
        c.rect(13, 18 - (k > 0), 2, 3, BLACK)
        c.rect(17, 18 - (k > 0), 2, 3, BLACK)
        c.dot(13, 18 - (k > 0), WHITE)
        c.dot(17, 18 - (k > 0), WHITE)
    if k:
        c.rect(15, 21, 2, 2, BLACK)
    else:
        c.rect(15, 21, 2, 1, BLACK)
    c.flat(R(11, 15, 1, 6), rp("blue")[4])
    c.flat(R(12, 15, 1, 2), rp("blue")[4])
    sp = rp("blue")
    if k:
        bolt(c, [(16, 1), (11, 4), (13, 7), (4, 9), (2, 14)][: 3 + k], "blue")
        bolt(c, [(16, 1), (21, 3), (19, 6), (28, 8), (30, 13)][: 3 + k], "blue")
        burst(c, 16, 1.6, 3, 0.4, "blue", 4, 0)
    else:
        q = ((12, 3), (20, 2), (19, 5), (13, 6))[f]
        dots(c, [q, (q[0] + 1, q[1] - 1)], sp[4])


# ---- batch 3 --------------------------------------------------------------------------------

def clay_forge(c, f, k):
    c.fill(E(16, 36, 13, 2), "dirt", "ball", bias=-0.4)
    c.fill(R(20, 3, 5.6, 14, 1), "brick", "cyl", bias=0.1)
    c.fill(R(19.4, 2.4, 6.8, 2.2, 0.8), "brick", "hcyl", bias=0.5)
    c.fill(E(16, 22, 12, 11) & R(0, 0, 32, 23) | R(4, 22, 24, 14, 1), "brick", "ball", dither=0.1, bias=0.2)
    br = rp("brick")[1]
    for y in (16, 21, 26, 31):
        c.rect(5 if y > 20 else 7, y, 22 if y > 20 else 18, 1, br)
        for x in range(7 + (y // 5) % 2 * 3, 26, 6):
            c.rect(x, y + 1, 1, 4, br)
    # glaring vents and a hot mouth
    hot = rp("ember")
    for x, sd in ((9, 1), (19, -1)):
        c.fill(R(x, 17, 4, 3), [BLACK] * 5, "flat", ol=False, rim=False)
        if f == 3 and not k:
            continue
        c.rect(x + 1, 18, 2, 2, hot[3 + (k > 0)])
        c.dot(x + (0 if sd > 0 else 3), 17, br)
    m = 4.2 + (k > 0) * 1.4
    c.fill(E(16, 29.4, 6.6, m) & R(0, 0, 32, 34), [BLACK] * 5, "flat", ol=False, rim=False)
    c.fill(E(16, 32, 4.6, 2.4 + (k > 0)) & R(0, 0, 32, 34), "ember", "flat", ol=False, bias=0.5 + f % 2 * 0.6)
    c.flat(R(9, 33.4, 14, 1), br)
    for x in (11, 14, 17, 20):
        c.rect(x, round(29.4 - m) + 1, 2, 2, rp("sand")[4])
    if k:
        burst(c, 16, 30, [0, 5, 3.6][k], 0.4, "ember", 6)
        gx, gy = 16 + (k == 2) * 8, 26 - (k == 2) * 2
        c.fill(E(gx, gy, 3.6, 3.2) | R(gx - 3, gy, 6, 3.4, 1), "copper", "ball", bias=0.5)
        c.rect(round(gx - 2), round(gy - 1), 1, 2, BLACK)
        c.rect(round(gx + 1), round(gy - 1), 1, 2, BLACK)
    else:
        c.fill(E(4.6, 31.4, 2.6, 2.2) | E(7.6, 33, 2, 1.8), "copper", "ball", bias=0.4)
        c.dot(3, 31, BLACK)
        c.dot(5, 31, BLACK)
    q = (BOB[f] if not k else -1)
    puff(c, 23 + q * 0.5, 2 - q, 2.2, "cloth")


def acid_geyser(c, f, k):
    c.fill(P((2, 36.6), (30, 36.6), (22.6, 19), (9.4, 19)), "moss", d=4, dither=0.14)
    c.fill(E(16, 19.4, 7, 2.4), "moss", "ball", ol=True, bias=0.6)
    c.fill(E(16, 19.6, 5.4, 1.6), "toxic", "flat", ol=False, bias=1 + f % 2 * 0.6)
    for x, y in ((6, 33), (24, 31), (11, 28), (21, 25.6)):
        c.fill(E(x, y, 1.6, 1.2), "mossy", "ball", ol="in", bias=0.4)
    for x0, y0, x1 in ((10, 23, 8), (22, 22, 24)):
        c.seg(x0, y0, x1, y0 + 6, rp("moss")[1])
    if f == 3 and not k:
        c.rect(10, 26, 4, 1, BLACK)
        c.rect(18, 26, 4, 1, BLACK)
    else:
        for x in (10, 18):
            c.rect(x, 24, 4, 4, BLACK)
            c.dot(x + 1, 25, WHITE)
            c.rect(x, 24, 4, 1, rp("moss")[1])
    c.fill(E(16, 31, 3.6, 2 + (k > 0)), [BLACK] * 5, "flat", ol=False, rim=False)
    c.fill(L(17.4, 31.6, 17.6, 34 + f % 2, 0.8, 1.1), "toxic", "flat", ol=False, bias=1.4)
    t = rp("toxic")
    if k:
        h = [0, 18, 14][k]
        c.fill(L(16, 19, 16, 19 - h, 3.2 + (k == 1), 2.4), "toxic", "cyl", bias=0.6)
        for x, y in ((10, 3), (22, 2), (8, 9), (24, 8), (13, 1)):
            c.fill(E(x + (k == 2) * (x - 16) * 0.3, y + (k == 2) * 3, 1.4), "toxic", "ball", bias=0.8)
        c.flat(R(15, 19 - h, 1, h - 2), t[4])
    else:
        for i in range(3):
            y = 17 - ((f + i * 2) % 6) * 2
            c.fill(E(15 + (i - 1) * 2, y, 1 + (i == 1) * 0.4), "toxic", "ball", bias=0.8)


def black_cat(c, f, k):
    c.fill(R(5, 30, 22, 6, 2.6), "purple", "hcyl", bias=0.2)
    for x in (5, 26):
        c.fill(E(x, 35, 1.4, 2), "gold", "ball", bias=0.4)
    c.rect(8, 33, 16, 1, rp("purple")[1])
    tw = WOB[f] if not k else 2
    c.fill(C([(21, 30), (27, 28), (28, 21), (25 + tw, 16), (23 + tw, 17)], 1.6, 1.1), "robe", d=1.4, bias=0.5)
    arch = 0 if not k else -2
    c.fill(E(16, 25 + arch * 0.5, 7.6, 7) | R(9, 25, 14, 6.4, 2), "robe", "ball", dither=0.1, bias=0.5)
    for x in (11, 18):
        c.fill(R(x, 27, 3, 4, 1.4), "robe", "cyl", bias=0.6)
        c.rect(x, 30, 1, 1, rp("robe")[1])
    hy = 14 + (BOB[f] * 0.5 if not k else 1)
    flat_ears = k > 0
    for sd in (-1, 1):
        tip = (16 + sd * (9.6 if flat_ears else 6.6), hy - (2.6 if flat_ears else 7.4))
        c.fill(P((16 + sd * 1.6, hy - 4), tip, (16 + sd * 7.4, hy + 0.4)), "robe", d=1.4, bias=0.5)
        c.fill(P((16 + sd * 3.2, hy - 3.6), (tip[0] - sd * 1.2, tip[1] + 2), (16 + sd * 5.8, hy - 0.6)), "pink", "flat", ol=False, bias=0.2)
    c.fill(E(16, hy, 7.6, 6), "robe", "ball", bias=0.6)
    c.fill(R(10, hy + 5, 12, 1.8, 0.8), "red", "hcyl", bias=0.4)
    c.fill(E(16, hy + 7.4, 1.4), "gold", "ball", bias=0.6)
    y = round(hy - 3)
    for x in (10, 18):
        if f == 3 and not k:
            c.stamp(x, y + 2, ["h..h", ".hh."], {"h": rp("honey")[3]})
            continue
        c.rect(x, y, 4, 4, rp("honey")[4 if k else 3])
        c.rect(x, y, 4, 1, rp("honey")[2])
        c.rect(x + 1 + (k > 0) * 0, y, 1 if k else 2, 4, BLACK)
        c.dot(x + 3, y + 1, WHITE)
    c.dot(15, y + 5, rp("pink")[3])
    c.dot(16, y + 5, rp("pink")[3])
    if k:
        c.fill(E(16, y + 7.4, 2.4, 1.6), [BLACK] * 5, "flat", ol=False, rim=False)
        c.dot(14, y + 6, TEETH)
        c.dot(17, y + 6, TEETH)
        for i in range(3):
            x0 = 23 + i * 2 + (k == 2) * 1
            dots(c, [(x0 + j, 4 + i + j * 1.4) for j in range(4)], WHITE)
    else:
        c.stamp(13, y + 6, ["k..k..k", ".kk.kk."], {"k": BLACK})
        c.dot(17, y + 8, TEETH)
    for sd in (-1, 1):
        for j in (0, 2):
            c.post.append(lambda sd=sd, j=j: c.seg(16 + sd * 6, hy + 1 + j * 0.6, 16 + sd * 10, hy + j, rp("cloth")[4]))


def wishing_well(c, f, k):
    for x in (5, 25):
        c.fill(R(x, 6, 2.4, 22), "wood", "cyl", bias=0.2)
    c.fill(P((16, 0.6), (30, 9), (27.6, 10.4), (16, 4), (4.4, 10.4), (2, 9)), "red", d=2, bias=0.2)
    c.fill(P((16, 3), (27, 9.4), (5, 9.4)), "red", d=3, bias=0.4)
    for x in (9, 13, 19, 23):
        c.seg(16, 3.4, x, 9, rp("red")[1])
    c.fill(R(5, 10, 22, 2, 0.8), "wood", "hcyl", bias=0.3)
    sw = WOB[f] * 0.6
    c.seg(19, 12, 19 + sw, 17, rp("sand")[2])
    c.fill(P((16.6 + sw, 17), (21.4 + sw, 17), (20.8 + sw, 21), (17.2 + sw, 21)), "wood", "cyl", bias=0.3)
    c.rect(16.6 + sw, 18, 5, 1, rp("iron")[2])
    drum(c, 16, 25, 33, 12, "stone", ry=3.4, top=False)
    c.fill(E(16, 25, 10.4, 2.6), "char", "flat", ol="in", bias=-1)
    for x in range(5, 28, 4):
        c.rect(x, 28 + (x // 4) % 2 * 2, 1, 3, rp("stone")[1])
    c.rect(5, 30, 22, 1, rp("stone")[1])
    if f == 3:
        c.rect(12, 25, 2, 1, rp("honey")[2])
        c.rect(18, 25, 2, 1, rp("honey")[2])
    else:
        for x in (12, 18):
            c.rect(x, 24, 2, 2, rp("honey")[4])
            c.dot(x + 1, 24, BLACK)
    for x, y in ((7, 23), (24, 23.4), (21, 35.4), (9, 35.6)):
        c.fill(E(x, y, 1.6, 1.2), "gold", "ball", bias=0.8)
    sp = ((7, 21), (24, 21), (20, 33), (10, 33))[f]
    dots(c, [sp, (sp[0] + 1, sp[1]), (sp[0] - 1, sp[1]), (sp[0], sp[1] - 1), (sp[0], sp[1] + 1)], WHITE)


def bone_organ(c, f, k):
    c.fill(E(16, 36, 13, 2), "dirt", "ball", bias=-0.4)
    lit = k > 0
    for i, (x, h) in enumerate(((6, 12), (9.6, 7), (13, 3), (16.6, 1), (20, 4), (23.4, 8), (27, 13))):
        top = h + (lit and i % 2 == k % 2) * -1
        c.fill(R(x - 1.6, top + 1, 3.2, 24 - top), "bone", "cyl", bias=0.2)
        c.fill(E(x - 0.8, top + 0.6, 1.4, 1.2) | E(x + 0.8, top + 0.6, 1.4, 1.2), "bone", "ball", bias=0.5)
        c.rect(round(x - 1), top + 4, 2, 1, BLACK)
    c.fill(R(3, 20, 26, 15, 2), "crimson", "cyl", bias=-0.2)
    c.fill(R(3, 19, 26, 2.6, 1), "wood", "hcyl", bias=0.3)
    # skull face with a keyboard grin
    c.fill(E(16, 25, 7.6, 5.4) | R(10, 26, 12, 5, 1), "bone", "ball", bias=0.5)
    if f == 3 and not k:
        c.rect(11, 24, 3, 1, BLACK)
        c.rect(18, 24, 3, 1, BLACK)
    else:
        for x in (11, 18):
            c.rect(x, 22, 3, 4, BLACK)
            c.dot(x + 1, 23, rp("purple")[4] if lit else WHITE)
    c.dot(15, 27, BLACK)
    c.dot(16, 27, BLACK)
    jaw = 1 if lit else 0
    c.fill(R(6, 30 + jaw, 20, 3.4, 0.8), "white", "flat", ol=True, bias=0.4)
    for x in range(8, 25, 2):
        c.rect(x, 30 + jaw, 1, 2, BLACK)
    c.fill(R(5, 33.4, 22, 1.6), "wood", "hcyl", bias=0)
    if lit:
        c.fill(R(10, 28.4, 12, 1.6 + jaw), [BLACK] * 5, "flat", ol=False, rim=False)
        from_ = [(5, 9), (27, 7), (12, 2), (22, 1)]
        for i, (x, y) in enumerate(from_):
            yy = y - (k == 2) * 2
            dots(c, [(x + 1, yy), (x + 2, yy), (x + 1, yy + 1), (x + 1, yy + 2), (x, yy + 3), (x + 1, yy + 3)], rp("purple")[4] if i % 2 else rp("bone")[4])
    else:
        x, y = ((25, 5), (26, 3), (27, 1), (28, 4))[f]
        dots(c, [(x + 1, y), (x + 1, y + 1), (x, y + 2), (x + 1, y + 2)], rp("bone")[4])


def tentacle_pit(c, f, k):
    c.fill(E(16, 32, 14, 5), "dirt", "ball", bias=-0.2, dither=0.12)
    c.fill(E(16, 31.6, 10.6, 3.4), "void", "flat", ol="in", bias=-1)
    w = WOB[f]
    arms = [((9, 31), (4 + w * 0.5, 22), (7, 12 + w), 1), ((23, 31), (28 - w * 0.5, 20), (25, 9 - w), -1)]
    if k:
        arms = [((9, 31), (3, 24), (4, 16), 1), ((23, 31), (27, 18), (28, [0, 5, 9][k]), -1)]
    for (rx, ry), (mx, my), (tx, ty), sd in arms:
        pts = [(rx, ry), (mx, my), (tx, ty), (tx + sd * 3, ty - 1.6), (tx + sd * 3.6, ty + 1.4), (tx + sd * 2, ty + 2)]
        c.fill(C(pts, 3, 0.8), "purple", d=1.8, bias=0.3)
        for t in (0.2, 0.45, 0.7):
            x, y = rx + (mx - rx) * t * 2 if t < 0.5 else mx + (tx - mx) * (t - 0.5) * 2, ry + (my - ry) * t * 2 if t < 0.5 else my + (ty - my) * (t - 0.5) * 2
            c.fill(E(x + sd * 1.4, y, 0.9, 0.8), "pink", "flat", ol=False, bias=1)
    # the one in the hole
    up = BOB[f] * 0.5 if not k else -1
    c.fill(E(16, 26 + up, 6, 5.4) | R(10, 26 + up, 12, 6 - up), "purple", "ball", bias=0.4)
    c.fill(E(16, 25.6 + up, 4, 3.4), "white", "ball", ol="in", bias=0.6)
    if f == 3 and not k:
        c.fill(R(12, 22 + up, 8, 3.6), "purple", "flat", ol=False, bias=0.6)
        c.rect(12, round(25.6 + up), 8, 1, BLACK)
    else:
        lx = [0, 1, 0, -1][f] if not k else 1
        c.fill(E(16.4 + lx, 26 + up, 2, 2.2), "red", "flat", ol=False, bias=1)
        c.fill(E(16.4 + lx, 26 + up, 1, 1.4), [BLACK] * 5, "flat", ol=False, rim=False)
        c.dot(15 + lx, 25 + up, WHITE)
        for x0, y0, x1, y1 in ((12.4, 25, 14, 26), (19.6, 24, 18.6, 25.4)):
            c.seg(x0, y0 + up, x1, y1 + up, rp("red")[3])
    c.fill(E(16, 33.6, 10, 1.4), "dirt", "flat", ol=False, bias=0.4)
    for x in (4, 27):
        c.fill(E(x, 33, 1.8, 1.4), "stone", "ball", bias=0.2)
    if k:
        burst(c, 28, [0, 5, 9][k], 3.4, 0.4, "pink", 4, 0.6)


def moon_altar(c, f, k):
    c.fill(R(3, 33, 26, 4, 1), "stone", "hcyl", bias=0)
    c.fill(R(7, 23, 18, 11, 1), "stone", "cyl", bias=0.2)
    c.fill(R(5, 21, 22, 3, 1), "stone", "hcyl", bias=0.5)
    g = rp("ghost")
    for x, y in ((11, 26), (16, 27), (21, 26)):
        c.stamp(x - 1, y, [".g.", "g.g", ".g."], {"g": g[3] if not k else g[4]})
    c.fill(R(10, 31, 12, 1), "stone", "flat", ol=False, bias=-2)
    b = BOB[f] if not k else -1
    moon = E(15, 11 + b, 8, 8) - E(20.6, 8.6 + b, 6.6, 6.8)
    c.fill(moon, "white" if not k else "ghost", "ball", box=(15, 11 + b, 8, 8), bias=0.7, dither=0.1)
    for x, y in ((10, 14), (12.6, 6.6), (9.6, 9)):
        c.ldot(x, y + b, rp("white")[1])
    ey = round(10 + b)
    if f == 3 and not k:
        c.rect(11, ey + 1, 3, 1, BLACK)
    else:
        c.rect(11, ey, 3, 3, BLACK)
        c.dot(11, ey, WHITE)
    c.stamp(10, ey + 5, ["k..", ".kk"], {"k": BLACK})
    c.dot(9, ey + 3, rp("pink")[3])
    stars = ((25, 15), (5, 4), (26, 3), (4, 18))
    for i, (x, y) in enumerate(stars):
        on = (f + i) % 4 < 3 or k
        if on:
            dots(c, [(x, y), (x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)] if (f + i) % 2 or k else [(x, y)], g[4] if k else rp("honey")[4])
    if k:
        for i in range(8):
            a = i * math.pi / 4 + k * 0.2
            r = 11 + k
            dots(c, [(16 + r * math.cos(a), 11 + r * math.sin(a))], g[4])


def dragon_egg(c, f, k):
    c.fill(E(16, 33, 13.6, 4.4), "brown", "ball", bias=-0.2)
    for i in range(7):
        x = 4 + i * 4
        c.seg(x, 30 + i % 2 * 3, x + 5, 35 - i % 2 * 3, rp("wood")[3 if i % 2 else 2])
    for x in (8, 23):
        c.fill(E(x, 31.4, 2, 1.4), "ember", "ball", bias=0.8 + (f + x) % 2 * 0.6)
    a = [0, 0.06, 0, -0.06][f]
    dx = a * 20
    with c.shifted(dx, 0):
        egg = E(16, 19, 9.6, 12.6) & R(0, 0, 32, 30) | E(16, 21, 9.4, 10)
        c.fill(egg, "lilac", "ball", dither=0.12, bias=0.3)
        for x, y, r in ((11, 12, 1.6), (20, 15, 2.2), (13, 22, 2), (21.4, 25, 1.4), (17, 8.6, 1.2), (9.6, 18, 1.2)):
            c.fill(E(x, y, r, r * 0.8), "crimson", "ball", ol=False, bias=0.6)
        # the crack and who lives behind it
        c.path([(9, 17), (12, 15), (14, 18), (17, 14), (20, 17), (23, 15)], BLACK)
        c.fill(P((13, 17.4), (14, 18.6), (17, 15.4), (19.4, 17.6), (16, 19.6)), [BLACK] * 5, "flat", ol=False, rim=False)
        if f != 3:
            look = [0, -1, 0, 1][f]
            c.rect(15 + look, 16, 3, 2, rp("honey")[4])
            c.rect(16 + look, 16, 1, 2, BLACK)
    for i in range(2):
        y = (8 - f * 2 - i * 4) % 8
        dots(c, [(10 + i * 12 + dx, 6 + y * 0.5)], rp("cloth")[4])


# ---- projectiles (12x12, pointing right) ----------------------------------------------------

def p_bellringer(c, f):
    for r, col in ((4.4, rp("honey")[4]), (2.6, rp("honey")[3])):
        for i in range(-3, 4):
            a = i * 0.32
            c.dot(4 + (r + f * 0.6) * math.cos(a), 6 + (r + f * 0.6) * math.sin(a) * 1.2, col)


def p_catapult(c, f):
    c.fill(E(6, 6, 4.2, 3.9), "stone", "ball", dither=0.14)
    c.rect(5, 5, 1, 2, BLACK)
    c.rect(8, 5, 1, 2, BLACK)
    c.dot(5 + f, 3, rp("stone")[1])
    c.rect(6, 8, 2, 1, BLACK)


def p_scarecrow(c, f):
    c.fill(E(5.6, 6.4, 3, 2.2) | E(8, 5, 1.8), "robe", "ball", bias=0.6)
    c.fill(P((5, 5), (2 + f, 1.6 + f * 3), (7, 5)), "robe", "flat", bias=1.2)
    c.fill(P((9.4, 4.6), (11.4, 5.4), (9.4, 6)), "honey", "flat", ol=False, bias=1)
    c.dot(8, 4, WHITE)


def p_owl_nest(c, f):
    c.fill(P((1.6, 6), (5, 4.2), (10.6, 5.6), (5, 7.8)), "brown", "flat", bias=0.6)
    c.seg(1, 6, 10, 6, rp("sand")[4])
    for x in (3, 5, 7):
        c.dot(x, 5 if (x + f) % 2 else 7, rp("brown")[1])


def p_tar_pit(c, f):
    c.fill(E(7, 6, 3.4, 3) | P((1.4 + f, 5.6), (6, 3.6), (6, 8.4)), "dark", "ball", bias=1.4)
    c.dot(7, 4, rp("dark")[4])
    c.dot(3 - f, 9, rp("dark")[3])


def p_mine_cart(c, f):
    c.fill(R(2, 4.4, 7, 3.2, 0.6), "red", "hcyl", bias=0.3)
    c.rect(4, 4, 1, 4, rp("red")[1])
    c.path([(9, 6), (10, 4)], rp("sand")[3])
    c.dot(10 + f, 3, rp("fire")[4])
    c.dot(11 - f, 2 + f, rp("fire")[3])


def p_snowman(c, f):
    c.fill(E(6.4, 6, 3.6), "snow", "ball", dither=0.1, bias=0.3)
    c.dot(2 - f, 4, rp("ice")[3])
    c.dot(1 + f, 8, rp("ice")[4])
    c.dot(6, 6, rp("snow")[1])


def p_hydra(c, f):
    c.fill(E(7, 6, 3.2, 2.8 - f * 0.4) | P((1 + f, 6), (6, 4), (6, 8)), "toxic", "ball", bias=0.6)
    c.rect(7, 5, 2, 1, BLACK)
    c.dot(6, 4, WHITE)


def p_necro_totem(c, f):
    c.fill(P((1 + f, 6), (5, 3.4), (5, 8.6)), "soul", "flat", ol=False, bias=1)
    c.fill(E(7, 5.6, 3, 2.8) | R(5.6, 6, 3, 3), "bone", "ball", bias=0.6)
    c.dot(6, 5, rp("soul")[4])
    c.dot(8, 5, rp("soul")[4])
    c.dot(7, 8, BLACK)


def p_storm_rod(c, f):
    c.fill(E(7, 6, 2.6), "blue", "ball", ol=False, bias=1.6)
    pts = [(1, 6 - f), (3, 7), (5, 5), (7, 6), (10, 4 + f)]
    c.path(pts, WHITE)
    c.dot(7, 6, WHITE)


def p_clay_forge(c, f):
    c.fill(E(6.4, 6.4, 3.6, 3), "copper", "ball", bias=0.4)
    c.dot(6, 6, BLACK)
    c.dot(8, 6, BLACK)
    c.dot(2 - f, 4 + f, rp("copper")[3])


def p_acid_geyser(c, f):
    c.fill(E(7, 6, 3, 3) | P((1.6 + f, 6), (6.4, 3.2), (6.4, 8.8)), "toxic", "ball", bias=0.6)
    c.dot(7, 5, rp("toxic")[4])
    c.dot(3, 9 - f, rp("toxic")[3])


def p_black_cat(c, f):
    c.fill(E(6, 6, 3.6, 3.2), "robe", "ball", dither=0.2, bias=0.6)
    for x, y in ((3, 3), (9, 4), (3, 8), (8, 9)):
        c.dot(x + f * (1 if x < 6 else -1) * 0, y, rp("robe")[3])
    c.dot(5 + f, 6, rp("toxic")[3])
    c.dot(8, 7 - f, rp("toxic")[4])


def p_bone_organ(c, f):
    c.fill(E(4.6, 8, 2.2, 1.7), "purple", "flat", bias=1.4)
    c.fill(R(6, 2, 1.2, 6), "purple", "flat", ol=True, bias=1.4)
    c.fill(P((6.6, 2), (10, 3.6 + f), (10, 5 + f), (6.6, 3.6)), "purple", "flat", bias=1.4)


def p_tentacle_pit(c, f):
    c.fill(C([(1, 7), (5, 6 + f), (9, 5), (10, 7)], 2, 0.8), "purple", d=1.4, bias=0.4)
    c.dot(4, 7 + f, rp("pink")[3])
    c.dot(7, 6, rp("pink")[3])


def p_moon_altar(c, f):
    c.fill(E(6, 6, 4, 4) - E(4 - f * 0.4, 5, 3.4, 3.6), "ghost", "ball", bias=1)
    c.dot(2, 3 + f * 5, rp("ghost")[4])


def p_dragon_egg(c, f):
    r = rp("ember")
    c.fill(E(7.4, 6, 3, 2.8) | P((1, 6 - f), (7, 3.2), (7, 8.8)), [r[1]] * 5, "flat")
    c.flat(E(7.6, 6, 2.2, 2) | P((3, 6), (7, 4.4), (7, 7.6)), r[3])
    c.flat(E(8, 6, 1.2, 1), r[4])


# ---- battle effects (sprites/fx) ------------------------------------------------------------

def fx_skeleton(c, f):
    """Allied skeleton walking right, raised by the necro totem."""
    st = (1, -1, -1, 1)[f]
    b = (0, -1, 0, -1)[f]
    c.fill(L(10, 16, 10 - st * 2.4, 21.6, 1) | L(13, 16, 13 + st * 2.4, 21.6, 1), "bone", "flat", bias=0.6)
    c.fill(R(8, 21, 3, 1.6) | R(12 + st * 2.4 - 1, 21, 3, 1.6), "bone", "flat", bias=0.6)
    c.fill(R(9.4, 11 + b, 4.4, 6), "bone", "cyl", bias=0.2)
    for y in (12, 14):
        c.rect(9, y + b, 5, 1, rp("bone")[1])
    c.fill(L(13, 12 + b, 17, 14 + b + st, 0.9), "bone", "flat", bias=0.6)
    c.fill(L(17, 14 + b + st, 20, 9 + b + st, 1.2, 1.6), "bone", "ball", bias=0.4)
    with c.shifted(0, b):
        c.fill(E(12, 6.6, 6.4, 5.4), "bone", "ball", bias=0.5, dither=0.1)
        c.fill(R(10, 10, 6.6, 2.4, 0.8), "bone", "cyl", bias=0.2)
    for x in (10, 15):
        c.rect(x, 5 + b, 3, 3, BLACK)
        c.dot(x + 1, 6 + b, rp("soul")[4 - f % 2])
    c.dot(14, 9 + b, BLACK)
    c.rect(10, 11 + b, 7, 1, BLACK)
    for x in (11, 13, 15):
        c.dot(x, 10 + b, BLACK)


def fx_clay_golem(c, f):
    """Clay golem standing in the road, arms out to block."""
    w = (0, 1, 0, -1)[f]
    c.fill(E(12, 22, 9, 1.6), "dirt", "flat", ol=False, bias=-1)
    for x in (8, 15):
        c.fill(R(x, 17, 3.6, 5, 1), "copper", "cyl", bias=0)
    for sd in (-1, 1):
        c.fill(L(12 + sd * 5, 11, 12 + sd * 9.6, 9 - w * sd * 0.6, 2, 2.4), "copper", d=1.6, bias=0.2)
    c.fill(E(12, 12.4 + abs(w) * 0.3, 7.4, 7) | R(5, 12, 14, 7, 2), "copper", "ball", dither=0.12, bias=0.3)
    for x, y in ((8, 16), (15, 15), (11, 18)):
        c.dot(x, y, rp("copper")[1])
    c.seg(6, 13, 8, 15, rp("copper")[1])
    for x in (8, 13):
        c.rect(x, 10, 3, 3, BLACK)
    c.dot(9, 10, WHITE)
    c.dot(14, 10, WHITE)
    c.stamp(9, 14, ["kkkkkk", ".k..k."], {"k": BLACK})
    c.fill(E(12, 5.6, 2, 1.4), "copper", "ball", bias=0.6)


def fx_tar(c, f):
    """Tar spilled on a road tile (overlay, four variants)."""
    blobs = [((15, 15, 10, 7), (8, 20, 5, 4), (22, 10, 4, 3)), ((14, 16, 9, 8), (22, 20, 6, 4), (9, 9, 3, 3)),
             ((16, 14, 11, 6), (10, 19, 6, 4), (23, 21, 3, 2.6)), ((15, 16, 8, 9), (21, 11, 5, 4), (7, 13, 4, 3))][f]
    sh = U(*[E(*b) for b in blobs])
    c.fill(sh, "dark", "soft", d=2, bias=0.8)
    x, y = blobs[0][0] - 3, blobs[0][1] - 2
    c.flat(E(x, y, 2.6, 1), rp("dark")[4])
    c.dot(x + 4, y + 6, rp("dark")[4])


def fx_tar_fire(c, f):
    """Burning tar (overlay, animated)."""
    fx_tar(c, 0)
    for i, (x, y, h) in enumerate(((10, 19, 9), (17, 15, 12), (22, 19, 8), (14, 21, 7))):
        vflame(c, x, y, 5 + (i % 2), h + (f + i) % 3, f + i, "ember", ol=True)


def fx_dragon(c, f):
    """The hatched dragon, flying right."""
    up = (0, -1, 0, 1)[f]
    wing = (-7, -3, 2, -3)[f]
    c.fill(C([(9, 18 + up), (5, 21), (2, 18), (1.6, 14)], 2, 0.8), "lilac", d=1.4, bias=0.2)
    c.fill(P((1, 13), (3, 15), (1.4, 16)), "crimson", "flat", bias=0.6)
    t = 2 + (0, 3, 10, 3)[f] + up
    c.fill(P((10, 16 + up), (5, t + 1), (9, t + 2.4), (12, t), (15, t + 3), (19, t + 1), (19, 16 + up)), "crimson", d=2, bias=0.2)
    c.seg(19, 15 + up, 12, t + 1, rp("crimson")[1])
    c.fill(E(14, 18 + up, 7, 5), "lilac", "ball", dither=0.1, bias=0.3)
    c.fill(E(14.6, 20.4 + up, 4.4, 2.4), "sand", "ball", ol="in", bias=0.6)
    for x in (11, 16):
        c.fill(R(x, 21 + up, 2.4, 3.6, 1), "lilac", "cyl", bias=0)
    c.fill(E(23, 13 + up, 5.6, 4.8) | E(27.4, 15 + up, 3.2, 2.4), "lilac", "ball", bias=0.4)
    for hx in (20, 23):
        c.fill(P((hx, 10 + up), (hx - 1.6, 5 + up), (hx + 2, 9 + up)), "bone", "flat", bias=0.6)
    c.rect(22, 11 + up, 3, 3, BLACK)
    c.dot(23, 11 + up, WHITE)
    c.dot(28, 14 + up, BLACK)
    c.rect(25, 17 + up, 4, 1, BLACK)
    c.dot(26, 18 + up, TEETH)
    if f % 2:
        dots(c, [(30, 15 + up), (30, 17 + up)], rp("ember")[4])


def fx_fence(c, f):
    """Lightning fence segment, horizontal and tileable (ends sit at y = 6)."""
    rng = [(0, 6), (5, 3 + f % 2), (9, 8 - f % 2), (14, 4 + (f % 3)), (19, 9 - f % 2), (24, 3 + f % 2), (30, 6)]
    if f % 2:
        rng = [(0, 6), (4, 9), (10, 3), (15, 8), (20, 4), (26, 8 + (f == 3)), (30, 6)]
    g = rp("blue")
    for (x0, y0), (x1, y1) in zip(rng, rng[1:]):
        c.fill(L(x0, y0, x1, y1, 1.6), [g[3]] * 5, "flat", ol=False, rim=False)
    for x in range(0, 30, 3):
        c.dot(x + f % 3, 6 + ((x + f) % 5) - 2, g[2])
    c.path(rng, WHITE)


def fx_mine_cart(c, f):
    """The cart rolling along the road (side view, facing right)."""
    j = (0, -1, 0, 0)[f]
    for i in range(3):
        c.fill(R(6 + i * 4, 4 + j + (i % 2), 3, 7), "red", "cyl", bias=0.3)
    c.fill(P((2, 9 + j), (22, 9 + j), (20, 19 + j), (4, 19 + j)), "iron", "cyl", bias=0.1)
    c.fill(R(1.6, 8 + j, 20.8, 2, 0.8), "wood", "hcyl", bias=0.4)
    grump(c, 13, 11 + j, 1, False, "iron")
    c.stamp(12, 16 + j, ["kkkkkk", "ktktkt"], {"k": BLACK, "t": TEETH})
    for x in (7, 17):
        c.fill(E(x, 20, 3), "iron", "ball", bias=-0.1)
        a = f * math.pi / 4
        c.seg(x - 2 * math.cos(a), 20 - 2 * math.sin(a), x + 2 * math.cos(a), 20 + 2 * math.sin(a), rp("brass")[3])
    c.path([(8, 4 + j), (7, 2 + j)], rp("sand")[3])
    dots(c, [(6 + f % 2, 1 + j), (7, 1), (5, 2 - f % 2)], rp("fire")[4])


TOWERS3 = {t.__name__: t for t in (bellringer, catapult, scarecrow, owl_nest, tar_pit, mirror,
                                       mine_cart, piggy_bank, snowman, hydra, necro_totem, storm_rod,
                                       clay_forge, acid_geyser, black_cat, wishing_well, bone_organ, tentacle_pit, moon_altar, dragon_egg)}
NO_FIRE3 = {"mirror", "piggy_bank", "wishing_well", "dragon_egg"}
PROJ3 = {n[2:]: fn for n, fn in globals().items() if n.startswith("p_")}
FX = {"skeleton": (24, 24, 4, fx_skeleton, True), "clay_golem": (24, 24, 4, fx_clay_golem, True), "tar": (30, 30, 4, fx_tar, False),
      "tar_fire": (30, 30, 4, fx_tar_fire, False), "dragon": (32, 32, 4, fx_dragon, True), "fence": (30, 12, 4, fx_fence, False),
      "mine_cart": (24, 24, 4, fx_mine_cart, True)}


def build(name):
    fn = TOWERS3[name]
    save_strip("towers/" + name, [frame(fn, f, 0) for f in range(4)])
    if name not in NO_FIRE3:
        save_strip("towers/" + name + "_fire", [frame(fn, 0, k) for k in (1, 2)])
    if name in PROJ3:
        frames = []
        for f in (0, 1):
            c = Art(12, 12)
            PROJ3[name](c, f)
            c.outline()
            frames.append(c)
        save_strip("projectiles/" + name, frames)


def build_fx():
    for name, (w, h, n, fn, ol) in FX.items():
        frames = []
        for f in range(n):
            c = Art(w, h)
            c.post = []
            fn(c, f)
            if ol:
                c.outline()
            for p in c.post:
                p()
            frames.append(c)
        save_strip("fx/" + name, frames)


def sheet(out, names, zoom=4):
    """One row per tower: four idle frames, then the fire frames."""
    load = lambda p: Image.open(os.path.join(ROOT, p + ".png")).convert("RGBA")
    im = Image.new("RGBA", (34 * 6 + 8, 42 * len(names)), (88, 104, 72, 255))
    for i, n in enumerate(names):
        idle = load("towers/" + n)
        cells = [idle.crop((f * 32, 0, f * 32 + 32, 40)) for f in range(4)]
        if n not in NO_FIRE3:
            fire = load("towers/" + n + "_fire")
            cells += [fire.crop((f * 32, 0, f * 32 + 32, 40)) for f in (0, 1)]
        for j, cell in enumerate(cells):
            im.alpha_composite(cell, (2 + j * 34 + (6 if j > 3 else 0), 1 + i * 42))
    im.resize((im.width * zoom, im.height * zoom), Image.NEAREST).save(out)


if __name__ == "__main__":
    args = sys.argv[1:]
    if args[:1] == ["sheet"]:
        sheet(args[1], args[2:] or list(TOWERS3))
    elif args[:1] == ["fx"]:
        build_fx()
    else:
        for n in TOWERS3:
            if not args or n in args:
                build(n)
