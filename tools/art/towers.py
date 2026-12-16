"""Tower sprites: 32x40 idle strips (4 frames) plus <id>_fire strips (2 frames).

python3 towers.py [id ...]
Every function draws one frame: f is the idle frame, k is 0 (idle) or 1..2 (attack frames).
"""
import math
import sys

from forms import *
from pixelkit import save_strip

TEETH = rgba("f6ecd8")
BOB = (0, 0, 1, 1)
WOB = (0, 1, 0, -1)


# ---- parts ----------------------------------------------------------------------------------

def eye(c, x, y, w=3, h=4, shut=False, look=0, col=BLACK, angry=0, lid="ash"):
    """Glossy dark eye with its top-left pixel at (x, y). angry: 1 / -1 cuts the inner top corner."""
    if shut:
        c.rect(x, y + h // 2, w, 1, col)
        return
    c.rect(x, y, w, h, col)
    if w > 2 and h > 3 and not angry:
        for a, b in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
            px = c.old.get((x + a, y + b)) if hasattr(c, "old") else None
            if px:
                c.dot(x + a, y + b, px)
    c.dot(x + (0 if w < 3 or angry else 1) + look, y + 1 if h > 2 else y, WHITE)
    if angry:
        r = rp(lid)[1]
        for i in range(w):
            c.dot(x + i, y - 1 + (i if angry > 0 else w - 1 - i) // 2, r)


def pair(c, x0, x1, y, w=3, h=4, **k):
    if k.pop("angry", False):
        eye(c, x0, y, w, h, angry=1, **k)
        eye(c, x1, y, w, h, angry=-1, **k)
    else:
        eye(c, x0, y, w, h, **k)
        eye(c, x1, y, w, h, **k)


def drum(c, cx, y0, y1, rx, r, ry=2.6, top=True, bias=0.0):
    """Upright cylinder with an elliptic top."""
    c.fill(R(cx - rx, y0, 2 * rx, y1 - y0) | E(cx, y1, rx, ry) | E(cx, y0, rx, ry), r, "cyl", bias=bias)
    if top:
        c.fill(E(cx, y0, rx - 0.6, ry - 0.5), r, "flat", ol=False, bias=bias + 1)


def plinth(c, rx=11, y=33, r="stone", h=3):
    """Round stone foot with a few mortar lines."""
    drum(c, 16, y, y + h, rx, r)
    d = rp(r)[1]
    for x in (-0.55, 0.05, 0.6):
        c.rect(int(16 + x * rx), y + 3, 1, h - 1, d)


def vflame(c, x, y, w, h, f, r="ember", ol=True):
    """Layered fire with three licking tongues, base centred at (x, y)."""
    r = rp(r)
    a, b = WOB[f % 4] * w * 0.08, WOB[(f + 1) % 4] * w * 0.08

    def body(q):
        ww, hh = w * q, h * q
        return U(E(x, y - hh * 0.3, ww / 2, hh * 0.33), P((x - ww * 0.28, y - hh * 0.4), (x + a * 2, y - hh), (x + ww * 0.3, y - hh * 0.4)),
                 P((x - ww / 2, y - hh * 0.3), (x - ww * 0.42 + b, y - hh * 0.78), (x - ww * 0.04, y - hh * 0.45)),
                 P((x + ww / 2, y - hh * 0.3), (x + ww * 0.44 + b, y - hh * 0.7), (x + ww * 0.04, y - hh * 0.45)))
    m = c.fill(body(1), [r[1]] * 5, "flat", ol=ol, rim=False)
    for q, n in ((0.84, 2), (0.62, 3), (0.38, 4)):
        c.flat(body(q) & S(lambda u, v: (int(u), int(v)) in m), r[n])


def burst(c, x, y, r, r2=None, ramp_="ember", n=8, rot=0.2):
    """Muzzle flash star, drawn after the outline."""
    rr = rp(ramp_)

    def go():
        for q, col in ((1, rr[2]), (0.72, rr[3]), (0.45, rr[4])):
            pts = []
            for i in range(n * 2):
                a = rot + math.pi * i / n
                d = r * q * (1 if i % 2 == 0 else (r2 or 0.5))
                pts.append((x + d * math.cos(a), y + d * math.sin(a)))
            c.flat(P(*pts), col)
    c.post.append(go)


def bolt(c, pts, col="purple", w=1):
    """Lightning, drawn after the outline."""
    r = rp(col)

    def go():
        for a, b in zip(pts, pts[1:]):
            c.fill(L(*a, *b, 0.9 * w), [r[3]] * 5, "flat", ol=False, rim=False)
        c.path(pts, WHITE)
    c.post.append(go)


def dots(c, pts, col):
    def go():
        for x, y in pts:
            c.dot(x, y, col)
    c.post.append(go)


def grump(c, x, y, side, shut=False, lid="iron"):
    """White eye glaring under a slanted lid; side is -1 for the left one."""
    c.rect(x, y, 4, 4, TEETH)
    c.rect(x + (1 if side < 0 else 1), y + 1, 2, 3, BLACK)
    n = 4 if shut else 1
    c.rect(x, y, 4, n, rp(lid)[1])
    if not shut:
        c.rect(x + (2 if side < 0 else 0), y + 1, 2, 1, rp(lid)[1])
    for i in range(-1, 5):
        j = i if side < 0 else 3 - i
        c.dot(x + i, y - 1 + (1 if j >= 2 else 0), BLACK)
    c.rect(x, y + 4, 4, 1, rp(lid)[1])


def puff(c, x, y, r, ramp_="cloth"):
    c.fill(E(x, y, r), ramp_, "ball", bias=0.6)


# ---- starters and commons -------------------------------------------------------------------

def archer(c, f, k):
    plinth(c, 10, 33)
    c.fill(P((9, 20), (23, 20), (24, 34), (8, 34)), "wood", "cyl")
    for x in (11, 14, 18, 21):
        c.seg(x, 23, x + (x - 16) * 0.04, 33, rp("wood")[1])
    c.rect(9, 27, 14, 1, rp("wood")[0])
    c.rect(9, 28, 13, 1, rp("wood")[3])
    c.fill(R(14, 30, 4, 4) | E(16, 30, 2), "char", "flat", bias=-1)
    # dark lookout with a hooded archer
    c.fill(R(9, 11, 14, 7), "char", "flat", bias=-1)
    for x in (11, 18):
        if f == 3 and not k:
            c.rect(x, 14, 3, 1, rp("honey")[1])
        else:
            c.rect(x, 13, 3, 3, rp("honey")[4])
            c.rect(x + 1, 13, 1, 2, BLACK)
    c.fill(R(6, 17.6, 20, 4, 0.6), "wood", "hcyl", bias=0.5)
    for x in (9, 14, 19, 24):
        c.rect(x, 18, 1, 3, rp("wood")[1])
    c.fill(P((16, 2), (28, 12), (25, 13), (16, 11), (7, 13), (4, 12)), "red", d=4)
    for x0, y0, x1, y1 in ((12, 7, 11, 11), (16, 4, 16, 10), (20, 7, 21, 11)):
        c.seg(x0, y0, x1, y1, rp("red")[1])
    # bow on the parapet
    s = [0, 2.4, 0.8][k]
    c.fill(C([(5, 24), (8.4, 20), (16, 18 + s * 0.4), (23.6, 20), (27, 24)], 1.0), "brown", d=1.5, bias=1.2)
    c.path([(5, 24), (16, 24.6 if k == 0 else 21.5), (27, 24)], TEETH)
    if k == 0:
        c.fill(P((16, 15.6), (18.4, 20), (13.6, 20)), "iron", "flat", bias=1)
        c.rect(15, 20, 2, 5, rp("sand")[3])
        c.rect(14, 24, 4, 2, rp("red")[3])
    else:
        burst(c, 16, 14, [0, 4, 2.4][k], 0.35, "white", 4, 0)


def cannon(c, f, k):
    b = [0, 2.4, 1.2][k]
    for s in (-1, 1):
        c.fill(E(16 + s * 9.6, 31.6, 4.4, 5.6), "wood", "ball")
        c.fill(E(16 + s * 9.6, 31.6, 1.6, 2), "iron", "ball", ol="in", bias=0.5)
    c.fill(R(8, 31, 16, 6, 1), "wood", "hcyl")
    c.rect(9, 34, 14, 1, rp("wood")[1])
    br = BOB[f] * 0.5 + b
    with c.shifted(0, br):
        c.fill(E(16, 23, 10.6, 9.4), "iron", "ball", dither=0.14)
        c.fill(P((10, 18), (9, 7), (23, 7), (22, 18)), "iron", "cyl")
        c.fill(P((9.6, 15), (22.4, 15), (22.4, 17.6), (9.6, 17.6)), "brass", "cyl", ol="in", bias=0.3)
        c.fill(R(7, 4.6, 18, 4, 1.6), "iron", "cyl", bias=0.6)
        c.fill(E(16, 5, 7, 2.2), "char", "flat", ol=False, bias=-2, rim=False)
    y = int(20 + br)
    grump(c, 10, y, -1, f == 3 and not k)
    grump(c, 18, y, 1, f == 3 and not k)
    if k:
        c.rect(13, y + 6, 6, 3, BLACK)
        c.rect(14, y + 6, 4, 1, TEETH)
        burst(c, 16, 6, [0, 6.4, 4][k], 0.5)
    else:
        c.stamp(12, y + 6, [".kkkkkk.", "kttkttkk", "kkkkkkkk"], {"k": BLACK, "t": TEETH})
    for x, yy in ((8, 25), (23, 25), (16, 13)):
        c.dot(x, yy + br, rp("iron")[4])


def shard(c, x, y0, y1, w, r="ice", lean=0.0, bias=0.0):
    """Faceted crystal standing on (x, y1): lit left facet, dark right facet."""
    r = rp(r)
    t = (x + lean, y0)
    sh = y0 + w * 1.1
    L_, R_ = (x - w + lean * 0.8, sh), (x + w + lean * 0.8, sh)
    a, b, m = (x - w * 0.8, y1), (x + w * 0.8, y1), (x + w * 0.2 + lean * 0.8, sh + w * 0.5)
    c.fill(P(t, R_, b, a, L_), [r[2]] * 5, "flat", rim=False)
    g = lambda q, n: c.fill(q & P(t, R_, b, a, L_), [r[max(0, min(4, int(n + bias)))]] * 5, "flat", ol=False, rim=False)
    g(P(t, m, (x + w * 0.1, y1), a, L_), 3)
    g(P(t, m, L_), 4)
    g(P(t, R_, m), 2)
    g(P(R_, b, (x + w * 0.1, y1), m), 1)


def frost(c, f, k):
    c.fill(E(16, 34.6, 12, 3.6), "snow", "ball")
    g = 0.0 if not k else 1.0
    shard(c, 7.4, 22, 35, 3, lean=-1.6, bias=g)
    shard(c, 24.8, 19, 35, 3.2, lean=1.6, bias=g)
    shard(c, 16, 2.4, 36, 7, bias=g)
    shard(c, 10.8, 27, 37, 2.6, lean=-0.6, bias=g)
    shard(c, 21.8, 28, 37, 2.4, lean=0.6, bias=g)
    d = rp("ice")[0]
    if k:
        pair(c, 11, 18, 16, 3, 4, col=d)
        c.fill(E(16, 23.4, 2.4, 2.4), [d] * 5, "flat", ol=False, rim=False)
        burst(c, 16, 5, [0, 6, 3.6][k], 0.3, "ice", 6)
    else:
        pair(c, 11, 18, 17, 3, 4, col=d, shut=f == 3)
        c.stamp(14, 23, ["kkk"], {"k": d})
    for i, (x, y) in enumerate(((5, 14), (27, 9), (23, 4), (8, 8))):
        if (i + f) % 4 < 2:
            dots(c, [(x, y - f % 2)], WHITE)
    for x in (6, 13, 19, 26):
        c.fill(E(x, 36, 3, 1.6), "snow", "ball", ol=False, bias=0.8)


def brazier(c, f, k):
    for x0, x1 in ((9, 6), (23, 26), (16, 16)):
        c.fill(L(x0, 29, x1, 37, 1.3), "iron", d=1.6)
    h = [23, 29, 26][k]
    vflame(c, 16, 26, 19 + k * 1.2, h, f + k)
    y = 14 + (f in (1, 2)) - (1 if k else 0)
    pair(c, 11, 18, y, 3, 4, shut=f == 3 and not k, col=rgba("4a1418"))
    if k:
        c.flat(E(16, y + 7, 3, 2.4), rgba("4a1418"))
        c.rect(14, y + 5, 4, 1, WHITE)
    else:
        c.stamp(13, y + 5, ["k....k", ".kkkk."], {"k": rgba("4a1418")})
    c.fill(P((4, 23), (28, 23), (24, 30.6), (8, 30.6)), "iron", d=4, bias=0.4)
    c.fill(R(3, 22, 26, 3, 1), "brass", "hcyl", bias=0.4)
    for x in (9, 16, 22):
        c.rect(x, 27, 1, 2, rp("iron")[0])
        c.dot(x, 26, rp("ember")[3])
    for i, (x, yy) in enumerate(((7, 9), (25, 6), (22, 3))):
        dots(c, [(x + WOB[(f + i) % 4], yy + 2 - f)], rp("ember")[2 + i % 2])


def venom(c, f, k):
    b = BOB[f] * 0.6
    c.fill(E(16, 35, 13, 3), "dirt", "ball")
    for x, y, q in ((6, 31, 4), (26, 31.6, 3.8)):
        c.fill(E(x, y, q, q + 0.6), "toxic", "ball", dither=0.14)
        c.fill(E(x + 0.3, y + 0.6, 1.2, 1.5), "green", "flat", ol=False, bias=-1)
    with c.shifted(0, b):
        for pts in ([(8, 18), (4, 13), (5.4, 7)], [(24, 18), (28, 13), (26.4, 7)], [(16, 10), (17, 6), (15, 3)]):
            c.fill(C(pts, 2, 0.8), "leaf", d=2)
            c.fill(E(*pts[-1], 1.9), "pink", "ball", bias=0.6)
        c.fill(E(16, 22, 11.6, 12), "leaf", "ball", dither=0.16, bias=0.3)
        for x, y, q in ((9.4, 15.4, 1.6), (22.8, 16.6, 1.3), (16.4, 12.4, 1.3), (25, 22.6, 1.0)):
            c.fill(E(x, y, q), "toxic", "ball", ol="in", bias=0.6)
    y = int(16 + b)
    pair(c, 10, 18, y, 4, 4, shut=f == 3 and not k)
    m = [4.4, 6.0, 5.2][k]
    c.fill(E(16, 26 + b, 7.4, m), "blood", "flat", bias=-2, rim=False)
    c.fill(E(16, 28.2 + b, 5, m * 0.5), "flesh", "ball", ol=False)
    for x in (10, 13, 17, 20):
        c.stamp(x, int(22.6 + b) - (1 if k else 0), ["ttt", ".t."], {"t": TEETH})
    for x, n in ((12.5, 4 + f % 3), (19.5, 6 - f % 3)):
        c.fill(L(x, 29 + b, x, 30 + b + n, 1.0, 1.3), "toxic", "flat", ol="in", bias=0.8)
    if k:
        burst(c, 16, 26 + b, [0, 6, 3.6][k], 0.6, "toxic", 7)


def slinger(c, f, k):
    c.fill(E(16, 35, 10, 3), "dirt", "ball")
    for x, y, q in ((6.6, 34.4, 2.4), (25, 34.8, 2.6), (22, 36, 1.8)):
        c.fill(E(x, y, q, q * 0.8), "stone", "ball", bias=0.4)
    c.fill(C([(16, 24), (9, 18), (7, 7)], 3.4, 2.4), "wood", d=3)
    c.fill(C([(16, 24), (23, 18), (25, 7)], 3.4, 2.4), "wood", d=3)
    c.fill(R(11.4, 20, 9.2, 16, 3), "wood", "cyl")
    c.fill(C([(11, 22), (13, 20), (16, 22), (19, 20), (21, 22)], 1.6), "wood", d=2, ol=False)
    c.seg(12, 33, 14, 30, rp("wood")[1])
    pair(c, 12, 18, 23, 3, 4, shut=f == 3 and not k)
    if k:
        c.rect(14, 29, 4, 3, BLACK)
    else:
        c.stamp(13, 29, ["k....k", ".kkkk."], {"k": BLACK})
    sag = [15 + BOB[f], 4, 9][k]
    red = rp("red")
    for a in (0, 1):
        c.path([(7, 7 + a), (12, (7 + sag) / 2 + a + 1), (16, sag + a), (20, (7 + sag) / 2 + a + 1), (25, 7 + a)], red[3 - a * 2])
    for x in (7, 25):
        c.fill(R(x - 2.6, 6, 5.2, 3), "red", "hcyl", ol="in")
    c.fill(E(16, sag + 0.6, 3.4, 2), "brown", "ball")
    if not k:
        c.fill(E(16, sag - 2.4, 3.8, 3.6), "stone", "ball", bias=0.6)
    elif k == 1:
        burst(c, 16, 4, 3.4, 0.35, "white", 4, 0)
    c.fill(P((20, 25), (26, 22), (24, 27)), "leaf", d=2, bias=0.6)


def spikes(c, f, k):
    n = 11
    ex = [0, 3, 1.6][k] + [0, 0.4, 0.8, 0.4][f]
    for i in range(n):
        a = math.pi * (1.04 - 1.08 * i / (n - 1)) * -1
        ux, uy = math.cos(a), math.sin(a)
        q = 12.2 + ex + (1.4 if i % 2 else 0)
        c.fill(P((16 + 9 * ux - 2.2 * uy, 27 + 8 * uy + 2.2 * ux), (16 + q * ux, 27 + q * 1.3 * uy), (16 + 9 * ux + 2.2 * uy, 27 + 8 * uy - 2.2 * ux)), "iron", d=1.8, bias=1)
    c.fill(E(16, 27.4, 11, 9.4) & S(lambda x, y: y < 36), "stone", "ball", dither=0.14, bias=-0.1)
    for x, y in ((9, 21.6), (16, 19.4), (22.6, 21.6)):
        c.fill(P((x - 1.6, y + 1), (x, y - 4 - ex * 0.5), (x + 1.6, y + 1)), "iron", d=1.4, bias=1.2)
    pair(c, 9, 19, 24, 4, 4, shut=f == 3 and not k)
    if k:
        c.fill(E(16, 31.4, 5, 2.8), [BLACK] * 5, "flat", ol=False)
        c.stamp(12, 29, ["t.t.t.t", ".t.t.t."], {"t": rp("iron")[4]})
    else:
        c.stamp(10, 30, ["k..........k", "ktktktktktkk", ".kktktktkkk."], {"k": BLACK, "t": TEETH})
    for x in (9, 23):
        c.fill(E(x, 36, 3.4, 1.8), "char", "ball", bias=0.6)


def thornvine(c, f, k):
    w = WOB[f] * 0.8
    e = [0, 1.6, 0.8][k]
    c.fill(E(16, 35, 12.5, 3.2), "dirt", "ball")
    v = [[(12, 34), (4.6, 29), (6 + w, 20), (3.6 - e * 0.4 + w, 14 - e)], [(20, 34), (27.6, 30), (25.6 + w, 22), (28 + e * 0.2 + w, 16 - e)], [(14, 35), (19.6, 29), (12.6, 23), (16, 16)]]
    for p in v:
        c.fill(C(p, 2.5, 1.5 if p is v[2] else 0.7), "green", d=2.6)
    th = rp("bone")[4]
    for x, y, dx in ((4, 28, -1), (8, 23, 1), (4, 18, -1), (28, 28, 1), (24, 24, -1), (28, 20, 1), (19, 28, 1), (12, 25, -1)):
        c.rect(x, y, 1, 2, th)
        c.dot(x + dx, y, th)
    for x0, y0, x1, y1 in ((9, 33, 3, 36), (22, 33, 29, 36)):
        c.fill(C([(16, 34), (x0, y0), (x1, y1)], 1.8, 0.7), "green", d=2, bias=0.3)
    # rose head
    for x, y in ((8, 14), (24, 14), (11, 6.6), (21, 6.6), (16, 20)):
        c.fill(E(x, y, 4.6, 4), "red", "ball")
    c.fill(E(16, 12.4, 8, 7.2), "red", "ball", dither=0.14, bias=0.5)
    pair(c, 11, 18, 9, 3, 4, shut=f == 3 and not k)
    if k:
        c.fill(E(16, 16, 4.4, 2.8), "blood", "flat", bias=-2, rim=False)
        c.stamp(12, 14, ["t.tt.tt.", "t..t..t."], {"t": TEETH})
    else:
        c.stamp(12, 14, ["k......k", ".kktktk.", "..t.t..."], {"k": BLACK, "t": TEETH})


def lantern(c, f, k):
    c.fill(E(16, 35.4, 12.6, 2.8), "dirt", "ball")
    c.fill(R(3, 25.6, 11, 11, 4.4) | R(3, 30, 11, 6.6), "stone", "cyl", bias=0.2)
    c.stamp(6, 28, ["..d..", "ddddd", "..d..", "..d..", "..d.."], {"d": rp("stone")[1]})
    c.fill(C([(22.6, 36), (22, 22), (23.4, 10), (19, 4), (13, 5.4)], 1.5, 1.1), "iron", d=1.6, bias=0.3)
    sx = WOB[f]
    with c.shifted(sx * 0.6, -1):
        c.rect(13 + sx * 0.6, 5, 1, 3, rp("iron")[4])
        c.fill(P((13.4, 7.4), (20, 12), (6.8, 12)), "iron", d=2, bias=0.6)
        c.fill(R(7.6, 12, 11.6, 10.6), "honey", "flat", bias=1.3 if not k else 2, rim=False)
        c.fill(E(13.4, 17.6, 4, 4.2) | P((10.6, 15.4), (13 + sx, 12.2), (16.2, 15.4)), [WHITE] * 5, "flat", ol=False, rim=False)
        c.rect(11 + sx * 0.6, 15, 2, 3, BLACK)
        c.rect(15 + sx * 0.6, 15, 2, 3, BLACK)
        c.rect(13 + sx * 0.6, 19 if f != 3 else 18, 1, 1 + (f == 3), BLACK)
        c.rect(7.6 + sx * 0.6, 11, 1, 11, rp("iron")[2])
        c.rect(18.6 + sx * 0.6, 11, 1, 11, rp("iron")[1])
        c.fill(R(6.4, 22, 14, 2.4), "iron", "hcyl", bias=0.6)
    for x, y in ((25, 32), (27, 34)):
        c.fill(E(x, y, 1.6, 1.4), "bone", "ball", bias=0.5)


# ---- uncommons ------------------------------------------------------------------------------

def tesla(c, f, k):
    plinth(c, 11, 33)
    c.fill(P((11, 14), (21, 14), (22.6, 33), (9.4, 33)), "char", "cyl", bias=0.5)
    for i, y in enumerate((15, 19, 23, 27, 30.6)):
        c.fill(R(8.6 - i * 0.5, y, 14.8 + i, 2.8, 1.3), "copper", "cyl", bias=0.5)
    c.fill(R(7, 12.4, 18, 2.4, 1), "iron", "cyl", bias=0.4)
    c.fill(E(16, 8.6, 7, 6.6), "purple", "ball", dither=0.16, bias=0.5 + (0.8 if k else 0))
    pair(c, 12, 18, 7, 3, 4, shut=f == 3 and not k)
    if k:
        c.rect(14, 12, 4, 2, BLACK)
    if k:
        for p in ([(9, 6), (5, 9), (7, 13), (2, 17)], [(23, 6), (27, 8), (25, 13), (29, 18)], [(16, 2), (12, 1)]) if k == 1 else ([(9, 9), (4, 6), (3, 11)], [(23, 9), (28, 5), (28, 12)]):
            bolt(c, p)
    else:
        a = [[(8, 7), (5, 5), (4, 9)], [(24, 11), (27, 13), (26, 17)], [(7, 11), (4, 14), (6, 18)], [(24, 6), (27, 4), (28, 8)]][f]
        bolt(c, a, w=0.4)


def pot(c, f, k, r, band, maw):
    """Squat mortar with the bore as a toothed mouth."""
    q = [0, 2, 0.8][k]
    c.fill(P((7, 15 + q), (25, 15 + q), (27, 34), (5, 34)), r, "cyl", bias=0.3)
    c.fill(R(4.6, 29, 22.8, 4, 1), band, "cyl", bias=0.3)
    c.fill(E(16, 12 + q, 12, 6.2) | R(4, 12 + q, 24, 4) | E(16, 16 + q, 12, 3), r, "cyl", bias=0.5)
    c.fill(E(16, 12 + q, 12, 5.8), r, "flat", ol=False, bias=1)
    c.fill(E(16, 12.4 + q, 9, 4.2), maw, "flat", ol="in", bias=-2, rim=False)
    t = int(9 + q)
    for x in (9, 13, 17, 21):
        c.stamp(x, t + (0 if x in (13, 17) else 1), ["tt", "t."], {"t": TEETH})
    for x in (11, 15, 19):
        c.stamp(x, int(14 + q), [".t", "tt"], {"t": TEETH})
    return int(21 + q * 0.5)


def mortar(c, f, k):
    for x in (6, 26, 16):
        c.fill(E(x, 35.6, 6, 2.6), "sand", "ball", bias=-0.3)
    y = pot(c, f, k, "moss", "brass", "char")
    grump(c, 10, y, -1, f == 3 and not k, "moss")
    grump(c, 18, y, 1, f == 3 and not k, "moss")
    c.rect(14, y + 5, 4, 1, BLACK)
    for x in (4.5, 11, 20.8, 27.4):
        c.fill(E(x, 36, 3.8, 2), "sand", "ball", bias=0.1)
    if k == 1:
        burst(c, 16, 8, 8, 0.5)
    elif k == 2:
        for x, yy, q in ((12, 7, 3), (19, 5, 3.6), (16, 9, 3)):
            puff(c, x, yy, q)


def cryomortar(c, f, k):
    c.fill(E(16, 35.4, 13, 3), "snow", "ball")
    y = pot(c, f, k, "blue", "ice", "ice")
    for x, n in ((6, 5), (9, 3), (12, 4), (19.4, 3), (22.6, 5), (26, 4)):
        yy = 17 + [0, 2, 0.8][k]
        c.fill(P((x - 1.6, yy), (x + 1.6, yy), (x, yy + n)), "ice", d=1.2, ol="in", bias=1.2)
    c.fill(U(E(8, 33, 4, 2.4), E(16, 35, 6, 2.6), E(25, 33.4, 4, 2.6)), "snow", d=2.4, bias=0.6)
    pair(c, 9, 19, y + 1, 4, 4, shut=f == 3 and not k)
    c.rect(15, y + 5, 2, 1, BLACK)
    if k == 1:
        burst(c, 16, 8, 8, 0.4, "ice", 8)
    elif k == 2:
        for x, yy, q in ((12, 7, 3), (19, 5, 3.6), (16, 9, 3)):
            puff(c, x, yy, q, "snow")
    else:
        dots(c, [(12 + WOB[f], 7 - f), (19 - WOB[f], 5 + f), (16, 4 + (f + 2) % 4)], WHITE)


def ballista(c, f, k):
    for s in (-1, 1):
        c.fill(L(16 + s * 3, 28, 16 + s * 9, 37, 1.8), "wood", d=2)
    c.fill(R(8, 33, 16, 2.6, 1), "wood", "hcyl", bias=-0.4)
    s = [0, 4, 2][k]
    for d in (-1, 1):
        c.fill(C([(16, 14), (16 + d * 7, 11.6 - s * 0.6), (16 + d * 13, 17.6 - s)], 2.2, 1.0), "brown", d=2, bias=1)
        c.fill(E(16 + d * 13, 17.6 - s, 1.5), "brass", "ball", ol="in", bias=0.6)
    c.path([(3, 18 - s), (16, 27 if not k else 14), (29, 18 - s)], TEETH)
    c.path([(3, 19 - s), (16, 28 if not k else 15), (29, 19 - s)], rp("bone")[1])
    c.fill(R(12, 12, 8, 20, 1), "wood", "cyl", bias=0.2)
    c.rect(15, 13, 2, 11, rp("wood")[0])
    c.fill(R(10.6, 12.4, 10.8, 3.4, 0.8), "iron", "hcyl", bias=0.3)
    if not k:
        c.rect(14, 9, 4, 17, OUT)
        c.rect(15, 9, 1, 17, rp("sand")[4])
        c.rect(16, 9, 1, 17, rp("sand")[2])
        c.fill(P((16, 2), (20.4, 10.4), (16, 8.8), (11.6, 10.4)), "iron", d=2.4, bias=1.2)
    else:
        burst(c, 16, 9, [0, 5, 3][k], 0.3, "white", 6, math.pi / 2)
    pair(c, 12, 18, 26, 2, 3, shut=f == 3 and not k)
    c.rect(14, 30, 4, 1, BLACK)


def gatling(c, f, k):
    for x0, x1 in ((13, 6), (19, 26), (16, 16)):
        c.fill(L(x0, 28, x1, 37, 1.4), "iron", d=1.8)
    c.fill(R(22, 19, 6.6, 8, 1), "brass", "cyl")
    for y in (21, 23, 25):
        c.rect(23, y, 5, 1, rp("brass")[1])
    c.fill(E(16, 20.4, 11, 11), "iron", "ball", dither=0.12)
    c.fill(E(16, 20.4, 8.6, 8.6), "char", "flat", ol="in", rim=False)
    a0 = (f + k * 1.5) * math.pi / 12
    for i in range(6):
        a = a0 + i * math.pi / 3
        x, y = 16 + 5.6 * math.cos(a), 20.4 + 5.6 * math.sin(a)
        c.fill(E(x, y, 2.5), "iron", "ball", ol="in", bias=1)
        c.flat(E(x, y, 1.2), BLACK)
        if k and i % 2 == k % 2:
            burst(c, x, y, 3.6, 0.4, "ember", 5, a)
    c.fill(E(16, 20.4, 2.4), "brass", "ball", ol="in", bias=0.6)
    # goggling gunner eyes on top
    for x in (11, 21):
        c.fill(E(x, 8.8, 4, 4), "white", "ball")
        if f == 3 and not k:
            c.fill(E(x, 8.8, 4, 4), "iron", "ball", ol=False)
            c.rect(x - 3, 9, 6, 1, BLACK)
        else:
            c.rect(x - 1 + (0 if k else WOB[f]), 8, 3, 4, BLACK)
            c.dot(x - 1 + (0 if k else WOB[f]), 8, WHITE)
    c.seg(7, 4, 14, 7, rp("iron")[1])
    c.seg(25, 4, 18, 7, rp("iron")[1])


def sawblade(c, f, k):
    plinth(c, 11, 34, "stone", 2)
    for x in (5.4, 26.6):
        c.fill(P((x - 2.6, 35), (x - 1.4, 17), (x + 1.4, 17), (x + 2.6, 35)), "wood", "cyl")
        c.fill(E(x, 18, 2.4), "iron", "ball", bias=0.4)
    dy = [0, -1.6, -0.8][k]
    a0 = (f + k * 1.5) * math.pi / 24
    cy = 17 + dy
    n = 12
    pts = []
    for i in range(n):
        a = a0 + i * 2 * math.pi / n
        pts += [(16 + 12.8 * math.cos(a), cy + 12.8 * math.sin(a)), (16 + 9.6 * math.cos(a + 0.12), cy + 9.6 * math.sin(a + 0.12))]
    c.fill(P(*pts), "iron", "ball", dither=0.1, bias=0.8)
    c.fill(E(16, cy, 8.4), "iron", "ball", ol=False, bias=0.2)
    for i in range(4):
        a = a0 + i * math.pi / 2 + 0.4
        c.flat(E(16 + 6.6 * math.cos(a), cy + 6.6 * math.sin(a), 0.8), rp("iron")[0])
    c.fill(E(16, cy, 5), "red", "ball", bias=0.3)
    c.fill(E(16, cy, 3.6), "white", "ball", ol="in")
    if f == 3 and not k:
        c.fill(E(16, cy, 3.6), "red", "ball", ol="in")
        c.rect(13, cy, 6, 1, BLACK)
    else:
        c.flat(E(16 + WOB[f] * 0.8, cy, 1.5, 2), BLACK)
        c.dot(15 + WOB[f] * 0.8, cy - 1, WHITE)
    if k:
        dots(c, [(4, 6), (6, 4), (3, 9), (28, 6), (26, 3), (29, 9)] if k == 1 else [(3, 5), (29, 5)], rp("ember")[3])
    c.fill(R(3.4, 29, 25, 3.2, 1), "wood", "hcyl", bias=0.3)


def blunderbuss(c, f, k):
    c.fill(P((10, 37), (12, 26), (20, 26), (22, 37)), "wood", "cyl")
    c.fill(R(7, 34, 18, 3.4, 1.4), "wood", "hcyl", bias=0.3)
    q = [0, 2, 1][k]
    with c.shifted(0, q + BOB[f] * 0.5):
        c.fill(L(24, 24, 28, 30, 1.6), "iron", d=1.8)
        c.fill(E(16, 18, 12.6, 11.6), "brass", "ball", dither=0.14, bias=0.2)
        c.fill(E(16, 19.6, 9.6, 8), "brass", "ball", ol="in", bias=-1)
        c.fill(E(16, 20, 8.6, 7), "char", "flat", ol=False, bias=-2, rim=False)
        c.fill(E(16, 25, 5, 2.4) & E(16, 20, 8.6, 7), "flesh", "ball", ol=False)
        for x in (9, 12, 18, 21):
            c.stamp(x, int(13.6 + q + BOB[f] * 0.5) + (1 if x in (9, 21) else 0), ["ttt", "ttt", ".t."], {"t": TEETH})
        c.stamp(11, int(24 + q), ["t", "t"], {"t": rp("gold")[3]})
        c.stamp(20, int(24 + q), ["t", "t"], {"t": TEETH})
        for s in (-1, 1):
            c.fill(E(16 + s * 5, 6.6, 3.4, 3.4), "brass", "ball", bias=0.4)
            if f == 3 and not k:
                c.rect(16 + s * 5 - 2, 7 + q, 4, 1, BLACK)
            else:
                c.flat(E(16 + s * 5, 6.8, 2, 2.2), BLACK)
                c.ldot(16 + s * 5 - 1, 5.4, WHITE)
    if k:
        burst(c, 16, 21, [0, 11, 7][k], 0.55, "ember", 9)
        if k == 1:
            dots(c, [(3, 12), (4, 12), (28, 11), (27, 33), (28, 32), (5, 32), (16, 5)], rp("iron")[4])


def leech(c, f, k):
    w = WOB[f]
    c.fill(E(16, 35, 12.5, 3), "blood", "ball", bias=-0.6)
    for s in (-1, 1):
        c.fill(C([(16 + s * 6, 34), (16 + s * 12, 30), (16 + s * 11, 23)], 3.6, 0.9), "crimson", d=3, bias=0.4)
    top = [8.6, 7, 7.8][k]
    c.fill(C([(17, 33), (21, 27), (12 - w * 0.4, 21), (16 + w, top + 3)], 5.6, 6), "flesh", d=5, bias=-0.3)
    for x0, y0, x1 in ((14, 31, 23), (14, 27, 23), (9, 23, 18), (8, 19, 18)):
        c.path([(x0, y0), ((x0 + x1) / 2, y0 + 1.6), (x1, y0)], rp("flesh")[1])
    c.fill(E(16, 34, 8, 3.6), "crimson", "ball", bias=0.6)
    m = [0, 1.2, 0.6][k]
    c.fill(E(16 + w, top + 2.4, 8.6 + m * 0.5, 6.6 + m), "flesh", "ball", bias=0.2)
    c.fill(E(16 + w, top + 2.8, 6.4 + m * 0.5, 4.6 + m), "blood", "flat", ol="in", bias=-2, rim=False)
    for i in range(10):
        a = i * math.pi / 5 + 0.3
        c.ldot(16 + w + 5.2 * math.cos(a), top + 2.8 + (3.6 + m) * math.sin(a), TEETH)
        if i % 2:
            c.ldot(16 + w + 3.4 * math.cos(a), top + 2.8 + (2.4 + m) * math.sin(a), rp("flesh")[3])
    for x in (12, 19):
        eye(c, int(x - w * 0.4), 17, 2, 3, shut=f == 3)
    if k:
        dots(c, [(8, 6), (24, 5), (26, 12), (6, 13)] if k == 1 else [(6, 9), (26, 8)], rp("blood")[3])


def totem(c, f, k):
    plinth(c, 9, 34, "stone", 2)
    y0 = -1 if k == 1 else 0
    # feathers
    for s in (-1, 1):
        for i, r in enumerate(("red", "honey", "teal")):
            a = 0.5 + i * 0.42
            c.fill(L(16 + s * 4, 8, 16 + s * 11.6 * math.sin(a), 10 - 8.4 * math.cos(a) + BOB[f] * 0.5, 1.6, 1.0), r, d=1.4, bias=0.3)
    c.fill(R(9, 22, 14, 13, 2), "copper", "cyl")
    c.fill(P((9, 25), (2.6, 22), (3.6, 28), (9, 30)) | P((23, 25), (29.4, 22), (28.4, 28), (23, 30)), "wood", d=2, bias=0.4)
    c.fill(R(8, 7 + y0, 16, 15 - y0, 3), "wood", "cyl", bias=0.4)
    c.fill(R(8, 7 + y0, 16, 3.4, 1.4), "red", "cyl", ol="in", bias=0.2)
    # lower face, asleep
    pair(c, 11, 18, 25, 3, 3, shut=True)
    c.stamp(12, 30, ["kkkkkkkk", "ktktktkk"], {"k": BLACK, "t": TEETH})
    # upper face, painted
    c.rect(9, 17 + y0, 2, 1, WHITE)
    c.rect(21, 17 + y0, 2, 1, WHITE)
    g = rp("ember")
    for x in (10, 18):
        c.rect(x, 12 + y0, 4, 4, BLACK)
        if f != 3 or k:
            c.rect(x + 1, 13 + y0, 2, 2, g[4 if k else 3])
    c.fill(P((16, 12 + y0), (17.6, 17 + y0), (14.4, 17 + y0)), "copper", "flat", ol=False, bias=1)
    if k:
        c.fill(E(16, 19.6, 3.6, 2.8), [BLACK] * 5, "flat", ol=False, rim=False)
        c.rect(14, 18 + y0, 4, 1, TEETH)
        r = [0, 6, 9][k]
        for s in (-1, 1):
            for d in (0, 3):
                dots(c, [(16 + s * (r + d - 0.6), 17.4), (16 + s * (r + d), 19), (16 + s * (r + d), 20), (16 + s * (r + d - 0.6), 21.6)], g[3 + (d > 0) * -1])
    else:
        c.stamp(12, 18, ["kkkkkkkk", "ttkttktt", "kkkkkkkk"], {"k": BLACK, "t": TEETH})


# ---- rares ----------------------------------------------------------------------------------

def beacon(c, f, k):
    plinth(c, 11, 34, "stone", 2)
    c.fill(P((10, 17), (22, 17), (24, 34), (8, 34)), "stone", "cyl", bias=0.4)
    for y in (22, 27, 31):
        c.rect(9, y, 14, 1, rp("stone")[1])
    for x, y in ((12, 19), (19, 19), (15, 24), (11, 29), (20, 29)):
        c.rect(x, y, 1, 3, rp("stone")[1])
    w = WOB[f]
    ban = P((10, 18), (22, 18), (22, 32 + w * 0.6), (16, 29.4), (10, 32 - w * 0.6))
    c.fill(ban, "red", "cyl", bias=0.5)
    c.rect(10, 18, 12, 1, rp("gold")[3])
    g = rp("gold")
    c.stamp(12, 20, ["...g....", ".g.g.g..", "..ggg...", "ggkgkgg.", "..ggg...", ".g.g.g..", "...g...."], {"g": g[3], "k": BLACK})
    for s in (-1, 1):
        c.fill(C([(16 + s * 7, 16), (16 + s * 11, 14.4), (16 + s * 12, 8.4)], 1.9, 0.7), "gold", d=2, bias=0.4)
    vflame(c, 16, 15, 11, 12.6, f)
    c.fill(P((6, 12.4), (26, 12.4), (23, 18), (9, 18)), "gold", d=3, bias=0.2)
    c.fill(R(5, 11.6, 22, 2.4, 1), "gold", "hcyl", bias=0.8, ol="in")
    for i, (x, y) in enumerate(((7, 4), (25, 5), (4, 22), (28, 24))):
        if (f + i) % 2:
            dots(c, [(x, y), (x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)], g[4])


def alchemist(c, f, k):
    c.fill(R(3, 30, 26, 3, 0.8), "wood", "hcyl", bias=0.6)
    for x in (5.6, 23.4):
        c.fill(R(x, 33, 3, 4.6), "wood", "cyl", bias=-0.2)
    c.fill(R(10, 33, 12, 3), "brown", "flat", bias=-0.6)
    # copper still and pipe
    c.fill(C([(8, 18), (8.4, 8), (14, 4), (19, 9)], 1.5), "copper", d=1.8, bias=0.4)
    c.fill(E(7.6, 25, 4.6, 5.2), "copper", "ball", dither=0.12)
    c.fill(R(5.6, 18, 4, 2.6), "brass", "cyl")
    # the mana flask, rather pleased with itself
    c.fill(R(16.6, 9, 6, 8), "snow", "cyl", bias=-0.4)
    c.fill(R(15.6, 8, 8, 2.4, 1), "wood", "hcyl", bias=0.6)
    c.fill(E(19.6, 22, 8.6, 8), "snow", "ball", bias=-0.3)
    q = [0, -0.6, 0, 0.6][f]
    liq = E(19.6, 22, 7.2, 6.8) & S(lambda x, y: y > 18.6 + q * (x - 19.6) / 7)
    c.fill(liq, "blue", "ball", ol=False, bias=0.9, rim=False)
    c.rect(14, 18 + (q < 0), 11, 1, rp("ice")[3])
    pair(c, 15, 21, 20, 3, 4, shut=f == 3)
    c.stamp(17, 25, ["k...k", ".kkk."], {"k": BLACK})
    c.rect(13, 16, 1, 3, WHITE)
    c.rect(14, 15, 1, 1, WHITE)
    for i, (x, y) in enumerate(((18, 16), (21, 14), (19, 11))):
        c.dot(x, y - (f + i) % 3, rp("ice")[4])
    for i, (x, y, r) in enumerate(((19, 5, 1.6), (22, 3.4, 1.1))):
        c.fill(E(x + WOB[(f + i) % 4] * 0.6, y - 0.6 * (f % 2), r), "ice", "ball", bias=0.6)


def obelisk(c, f, k):
    c.fill(E(16, 35.4, 12, 3), "void", "ball", bias=0.3)
    c.fill(R(7.6, 30.6, 16.8, 4.4, 1), "stone", "hcyl", bias=-0.4)
    b = BOB[f] - (1 if k else 0)
    with c.shifted(0, b):
        c.fill(P((16, 2), (21.4, 7.6), (24, 28), (8, 28), (10.6, 7.6)), "void", d=3, bias=1)
        c.fill(P((16, 2), (21.4, 7.6), (24, 28), (16.6, 28), (16, 8.4)), "void", "flat", ol=False, bias=0.2)
        c.fill(P((16, 2), (21.4, 7.6), (16, 8.6), (10.6, 7.6)), "purple", "flat", ol=False, bias=-0.2)
        c.seg(16, 8.6, 16, 27.6, rp("void")[4])
        e = rp("purple")[4 if k or f in (1, 2) else 3]
    y = int(b)
    for x, yy, rows in ((11, 22, ["r.r", ".r.", "rrr"]), (18, 22, ["rr.", "..r", "rr."]), (11, 27, ["rrr"]), (18, 27, ["r.r"]), (14, 5, [".rr.", "...."])):
        c.stamp(x, yy + y, rows, {"r": e})
    # the eye
    c.fill(E(16, 15.4 + b, 5.4, 3.6 if f != 3 or k else 1), "pink", "flat", ol="in", bias=2 if not k else 2, rim=False)
    if f != 3 or k:
        c.flat(E(16 + WOB[f], 15.4 + b, 1.8, 3), BLACK)
        c.dot(15 + WOB[f], 14 + b, WHITE)
    for i, (x, yy, r) in enumerate(((4.4, 25, 2), (27.6, 22, 2.2), (5.4, 12, 1.4), (27, 9.4, 1.5))):
        yy += BOB[(f + i) % 4] * 1.5
        c.fill(P((x - r, yy), (x, yy - r * 1.3), (x + r, yy), (x, yy + r * 1.3)), "purple", d=1.5, bias=0.3)
    if k:
        r = [0, 8, 12][k]
        pts = [(16 + r * math.cos(a * 0.35), 30 + r * 0.4 * math.sin(a * 0.35)) for a in range(18)]
        dots(c, pts, e)


def railgun(c, f, k):
    c.fill(R(5, 31, 22, 6.4, 2), "iron", "hcyl", bias=0.2)
    c.fill(R(8, 24, 16, 8, 2), "iron", "cyl", bias=0.2)
    glow = [2, 3, 4, 3][f] if not k else 4
    c.fill(R(13.4, 4, 5.2, 22), "blue", "flat", bias=-1)
    for i, y in enumerate(range(5, 24, 3)):
        c.rect(14, y, 4, 2, rp("ice")[max(1, glow - (i + f) % 3)])
    for s in (-1, 1):
        x = 16 + s * 6
        c.fill(P((x - 2.4, 25), (x - 2, 2.6 + (s > 0)), (x + 2, 2.6 + (s < 0)), (x + 2.4, 25)), "snow", "cyl", bias=-0.3)
        for y in (9, 18):
            c.fill(R(x - 3, y, 6, 2.2, 0.6), "brass", "cyl", ol="in", bias=0.4)
    # lens
    c.fill(E(16, 27.4, 5.4, 5.2), "iron", "ball", bias=0.6)
    c.fill(E(16, 27.4, 3.8, 3.7), "ice", "ball", ol="in", bias=0.6)
    if f == 3 and not k:
        c.rect(13, 27, 7, 1, rp("ice")[4])
    else:
        c.flat(E(16, 27.6, 1.7, 1.9), WHITE if k else BLACK)
        c.dot(14, 25, WHITE)
    for x in (7, 24):
        c.rect(x, 34, 2, 1, rp("ember")[3] if f % 2 else rp("red")[2])
    if k:
        def beam():
            w = [0, 3, 1.4][k]
            c.fill(R(16 - w, 1, 2 * w, 25), [rp("ice")[3]] * 5, "flat", ol=False, rim=False)
            c.fill(R(16 - w * 0.5, 1, w, 25), [WHITE] * 5, "flat", ol=False, rim=False)
        c.post.append(beam)
        burst(c, 16, 5, [0, 7, 4][k], 0.3, "ice", 6)


def prism(c, f, k):
    plinth(c, 10, 33)
    for s in (-1, 1):
        c.fill(C([(16 + s * 5, 34), (16 + s * 10, 29), (16 + s * 7.4, 23.6)], 2.2, 0.8), "gold", d=2, bias=0.2)
    b = BOB[f]
    with c.shifted(0, b):
        a, l, r, m = (16, 2.6), (3.6, 23), (28.4, 23), (17.6, 27)
        c.fill(P(a, r, m, l), "lilac", "flat", rim=False)
        for tri, col in (((a, (3.6, 23), (9, 21)), "ice"), ((a, (9, 21), (13.4, 24.4)), "lilac"), ((a, (13.4, 24.4), (17.6, 27)), "pink")):
            c.fill(P(*tri), col, "flat", ol=False, bias=1.2, rim=False)
        c.fill(P(l, m, (13, 23), (9, 20)), "blue", "flat", ol=False, bias=1, rim=False)
        for i, col in enumerate(("red", "honey", "toxic", "teal", "blue", "purple")):
            c.fill(P(a, (17.6 + i * 1.8, 27 - i * 0.67), (19.4 + i * 1.8, 26.33 - i * 0.67)), col, "flat", ol=False, bias=0.6, rim=False)
        c.seg(16, 3, 17.4, 26, WHITE)
        c.seg(13, 9, 7, 19, WHITE)
    y = int(b)
    pair(c, 11, 17, 15 + y, 3, 4, shut=f == 3 and not k)
    if k:
        c.rect(14, 20 + y, 3, 2, BLACK)
        burst(c, 16, 5, [0, 6, 4][k], 0.3, "white", 8, 0)
    else:
        c.rect(14, 20 + y, 3, 1, BLACK)
    for i, (x, yy) in enumerate(((5, 10), (26, 8), (28, 15), (4, 17))):
        if (i + f) % 4 < 2:
            dots(c, [(x, yy)], [rp("ice")[4], rp("pink")[4], rp("honey")[4], WHITE][i])


def stormcloud(c, f, k):
    plinth(c, 9, 34, "stone", 2)
    c.fill(P((14, 22), (18, 22), (20, 34), (12, 34)), "copper", "cyl", bias=0.2)
    for y in (25, 29):
        c.fill(R(11.4, y, 9.2, 2, 0.8), "brass", "cyl", ol="in", bias=0.4)
    x = WOB[f] * 0.6
    with c.shifted(x, 0):
        cl = U(E(8, 14, 5.6, 5), E(13, 9, 6.4, 6), E(20.4, 8.6, 5.6, 5.4), E(24.4, 14, 5, 4.8), E(16, 15.4, 9, 5))
        c.fill(cl, "snow" if k == 1 else "stone", d=6, bias=0.3, dither=0.16)
        c.fill(cl & U(E(10, 17.4, 5, 2.6), E(18, 18.6, 7, 2.6), E(25, 16.6, 4, 2.6)), "blue", d=3, ol=False, bias=-0.6)
    ex = int(math.floor(x + 0.5))
    grump(c, 10 + ex, 10, -1, f == 3 and not k, "stone")
    grump(c, 18 + ex, 10, 1, f == 3 and not k, "stone")
    if k:
        c.rect(13 + ex, 15, 6, 3, BLACK)
        c.rect(14 + ex, 15, 4, 1, TEETH)
        bolt(c, [(8, 19), (5, 25), (9, 26), (5, 34)] if k == 1 else [(24, 18), (28, 24), (23, 26), (27, 34)], "honey", 1.3)
        bolt(c, [(16, 20), (14, 23), (18, 25), (16, 29)], "honey", 0.8)
    else:
        c.stamp(13 + ex, 15, [".kkkk.", "k....k"], {"k": BLACK})
        for i, (rx, ry) in enumerate(((6, 21), (10, 24), (22, 23), (26, 20), (25, 28), (7, 29))):
            yy = ry + (f * 2 + i) % 4
            dots(c, [(rx, yy), (rx, yy + 1)], rp("ice")[3])


def beehive(c, f, k):
    c.fill(R(6, 33, 20, 3, 0.8), "wood", "hcyl", bias=0.5)
    for x in (7.4, 21.6):
        c.fill(R(x, 35.6, 3, 2.4), "wood", "cyl", bias=-0.4)
    q = [0, 0.8, 0.4][k]
    for y, rx in ((30, 11), (25.4, 11.6 + q), (20.6, 11 + q), (16, 9.2), (11.8, 6.8), (8.2, 3.8)):
        c.fill(E(16, y, rx, 3.6), "honey", "ball", ol="in" if y < 30 else True, bias=0.1)
    c.fill(E(16, 5, 1.8, 1.6), "wood", "ball")
    # doorway with somebody home
    c.fill(E(16, 23, 6, 5.2), "wood", "flat", bias=-1)
    c.fill(E(16, 23.4, 5, 4.4), "char", "flat", ol=False, bias=-2, rim=False)
    if f == 3 and not k:
        c.rect(12, 23, 3, 1, rp("honey")[3])
        c.rect(17, 23, 3, 1, rp("honey")[3])
    else:
        for x in (12, 17):
            c.rect(x, 21, 3, 4, WHITE)
            c.rect(x + 1, 22, 2, 2, BLACK)
    # honey drips
    for x, y, n in ((7.4, 27, 2 + f % 2), (24, 26.6, 4 - f % 2), (19.6, 30.4, 2.6)):
        c.fill(L(x, y, x, y + n, 1.1, 1.4), "honey", "flat", ol="in", bias=1.2)
    # bees
    bees = [((5, 12), (26, 8), (27, 19)), ((4, 14), (27, 10), (26, 17)), ((5, 16), (25, 12), (28, 16)), ((6, 14), (24, 10), (28, 18))][f]
    if k:
        bees = [((3, 8), (28, 5), (28, 14), (4, 20), (10, 4)), ((2, 4), (29, 2), (29, 10), (2, 17), (7, 2))][k - 1]
    for i, (x, y) in enumerate(bees):
        c.stamp(max(1, min(27, x - 1)), max(2, y - 1), [["ww..", "okok", "okok"], [".w..", "okok", "okok"]][(i + f) % 2], {"w": WHITE, "o": rp("honey")[3], "k": BLACK})


def vault(c, f, k):
    # spilled hoard
    c.fill(E(16, 35.4, 13.4, 3), "gold", "ball", dither=0.2)
    c.fill(R(4, 8, 24, 27, 3), "iron", "cyl", bias=0.1)
    c.fill(R(6, 34, 5, 3, 1), "iron", "flat")
    c.fill(R(21, 34, 5, 3, 1), "iron", "flat")
    c.fill(R(6.6, 10.6, 18.8, 21.4, 2), "brass", "flat", ol="in", bias=0.4)
    c.fill(R(8, 12, 16, 18.6, 1.4), "iron", "ball", ol="in", bias=0.3)
    for x in (6, 25):
        for y in (12, 20, 29):
            c.dot(x, y, rp("brass")[4])
    # the curse: eyes and a tongue
    for x in (10, 18):
        c.rect(x, 14, 4, 5, BLACK)
        if f != 3:
            c.rect(x + 1 + (f == 1), 15, 2, 3, rp("purple")[3])
            c.dot(x + 1 + (f == 1), 15, rp("purple")[4])
    c.fill(E(16, 25, 7, 3.6 + BOB[f] * 0.5), [BLACK] * 5, "flat", ol=False, rim=False)
    c.fill(C([(16, 25), (19, 28), (18, 33), (20 + WOB[f], 36)], 2.2, 1.6), "pink", d=2, ol="in", bias=0.2)
    c.stamp(10, 22, ["ttt.tt.ttt.t", ".t..tt..t..."], {"t": rp("gold")[3]})
    # dial on top
    c.fill(R(13, 4, 6, 5, 1), "brass", "cyl", bias=0.2)
    a = f * math.pi / 8
    for i in range(4):
        u = a + i * math.pi / 2
        c.fill(L(16, 5.6, 16 + 3.4 * math.cos(u), 5.6 + 2.9 * math.sin(u), 0.8), "gold", "flat", ol=False, bias=1)
    c.fill(E(16, 5.6, 1.5), "red", "ball", ol="in", bias=0.6)
    g = rp("gold")
    for x, y in ((4, 34), (8, 36), (12, 36), (25, 35), (28, 34.6), (22, 37)):
        c.fill(E(x, y, 2, 1.5), "gold", "ball", ol="in", bias=0.8)
    i = ((6, 33), (26, 33), (11, 35), (24, 11))[f]
    dots(c, [i, (i[0] + 1, i[1]), (i[0] - 1, i[1]), (i[0], i[1] - 1), (i[0], i[1] + 1)], WHITE)


# ---- epics ----------------------------------------------------------------------------------

def dragonhead(c, f, k):
    plinth(c, 11, 34, "stone", 2)
    c.fill(P((10, 22), (22, 22), (25, 34), (7, 34)), "crimson", "cyl", bias=0.3)
    c.fill(P((13, 24), (19, 24), (20, 34), (12, 34)), "sand", "cyl", ol="in")
    for y in (26, 29, 32):
        c.rect(12, y, 8, 1, rp("sand")[1])
    c.fill(R(7, 31, 18, 3, 1), "gold", "cyl", bias=0.3)
    j = [0, 4, 3][k]
    b = BOB[f] * 0.6 - (1 if k else 0)
    with c.shifted(0, b):
        for s in (-1, 1):
            c.fill(C([(16 + s * 6, 10), (16 + s * 11, 8.6), (16 + s * 12, 3.4)], 2.4, 0.7), "bone", d=2)
            c.fill(P((16 + s * 8, 14), (16 + s * 13.6, 13), (16 + s * 11.4, 16), (16 + s * 13, 19.4), (16 + s * 8, 19)), "crimson", d=2, bias=0.4)
        if k:
            c.fill(E(16, 22 + j, 7.4, 4), "red", "ball", bias=-0.4)
            c.fill(E(16, 20 + j * 0.6, 6, 4.6), "ember", "flat", ol="in", bias=1, rim=False)
        c.fill(E(16, 13, 9.6, 8.4), "red", "ball", dither=0.14)
        c.fill(P((13.6, 2.6), (16, 5), (18.4, 2.6), (19, 8), (16, 10), (13, 8)), "honey", d=2, bias=0.2)
        c.fill(E(16, 19, 8.4, 5) & S(lambda x, y: k == 0 or y < 21), "red", "ball", bias=0.3)
        for s in (-1, 1):
            c.flat(E(16 + s * 3, 17.4, 1.2, 0.9), rp("red")[0])
            c.seg(16 + s * 3, 8.4, 16 + s * 7.4, 6.8, rp("red")[0])
    y = int(math.floor(10 + b))
    for x in (9, 19):
        if f == 3 and not k:
            c.rect(x, y + 1, 4, 1, BLACK)
        else:
            c.rect(x, y, 4, 4, rp("honey")[4])
            c.rect(x + (2 if x == 9 else 1), y, 1, 4, BLACK)
            c.rect(x, y - 1, 4, 1, rp("red")[0])
    ty = int(math.floor(21 + b))
    if k:
        c.stamp(10, ty - 1, ["tt.t....t.tt", ".t........t."], {"t": TEETH})

        def fire():
            w = [0, 10, 13][k]
            for q, n in ((1, 2), (0.7, 3), (0.4, 4)):
                c.flat(P((16 - 3 * q, 22), (16 + 3 * q, 22), (16 + w * q, 36), (16 + w * q * 0.5, 34), (16 + w * q * 0.2, 38), (16 - w * q * 0.3, 35), (16 - w * q * 0.6, 38), (16 - w * q, 35)), rp("ember")[n])
        c.post.append(fire)
    else:
        c.rect(10, ty, 12, 1, rp("red")[0])
        c.stamp(10, ty + 1, [".t.t....t.t."], {"t": TEETH})
        for s in (-1, 1):
            for i in range(2):
                q = (f + i * 2) % 4
                sm = [(16 + s * (7.6 + q * 1.5), 21.6 - q * 2.6), 1.0 + q * 0.3]
                c.post.append(lambda sm=sm, q=q: c.flat(E(*sm[0], sm[1]), rp("cloth")[4 - (q > 1)]))


def timespire(c, f, k):
    plinth(c, 11, 34, "stone", 2)
    c.fill(P((9, 20), (23, 20), (25, 34), (7, 34)), "teal", "cyl")
    for x in (10, 15, 20):
        c.fill(R(x, 26, 2.4, 6.4) | E(x + 1.2, 26, 1.2), "teal", "flat", ol=False, bias=-1.4)
    c.fill(R(6.4, 32, 19.2, 2.4, 0.8), "gold", "cyl", bias=0.3)
    c.fill(P((16, 1.6), (22, 9), (10, 9)), "teal", d=3, bias=0.5)
    c.fill(E(16, 2.8, 1.2, 1.4), "gold", "ball", ol="in", bias=1)
    for s in (-1, 1):
        c.fill(P((16 + s * 9, 10), (16 + s * 11.4, 16), (16 + s * 7, 16)), "teal", d=2, bias=0.4)
    c.fill(E(16, 16.6, 10, 9.6), "gold", "ball", bias=0.2)
    c.fill(E(16, 16.6, 7.9, 7.6), "bone", "ball", ol="in", bias=0.9 if not k else 1.8)
    br = rp("gold")[1]
    for i in range(12):
        a = i * math.pi / 6
        if i % 3 == 0:
            c.ldot(16 + 6.6 * math.cos(a), 16.6 + 6.4 * math.sin(a), br)
            c.ldot(16 + 5.6 * math.cos(a), 16.6 + 5.4 * math.sin(a), br)
    pair(c, 12, 18, 13, 2, 3, shut=f == 3 and not k)
    a = [-2.1, -1.8, -1.35, -1.0][f] - (k * 1.9)
    ir = rp("iron")[0]
    c.seg(16, 18, 16 + 5.4 * math.cos(a), 18 + 4.4 * math.sin(a), ir)
    c.seg(16, 18, 19.6, 20.4, ir)
    c.rect(15, 17, 2, 2, rp("red")[2])
    # rewinding sand ring
    n = 7
    for i in range(n):
        u = (f + k * 2) * math.pi / 14 * (-1 if k else 1) + i * 2 * math.pi / n
        x, y = 16 + 13 * math.cos(u), 24 + 3.4 * math.sin(u)
        if math.sin(u) > -0.2:
            r = rp("ghost" if not k else "honey")
            dots(c, [(x, y), (x + 1, y)], r[4])
            dots(c, [(x, y + 1)], r[3])
    if k:
        r = [0, 12, 13.6][k]
        dots(c, [(16 + r * math.cos(t * 0.3), 16.6 + r * math.sin(t * 0.3)) for t in range(21) if t % 4 != 3], rp("ghost")[4])


def reaper(c, f, k):
    c.fill(E(16, 36, 13, 2.4), "dirt", "ball")
    c.fill(R(5.6, 31.4, 20.8, 4.6, 1), "stone", "hcyl", bias=-0.3)
    c.stamp(9, 33, ["d.dd.ddd.dd.d"], {"d": rp("stone")[0]})
    b = BOB[f] * 0.6
    # scythe
    if k != 1:
        c.fill(L(26, 34, 24, 5, 0.9), "wood", d=1.4, bias=0.6)
        bl = P((25.4, 3.2), (17, 1.8), (9, 4.8), (5.2, 10.6), (12, 7.2), (19, 6.4), (25.4, 7.4))
        c.fill(bl, "iron", d=2, bias=0.9)
    c.fill(P((10.6, 16), (21.4, 16), (25, 32), (7, 32)), "robe", d=5, bias=0.2)
    for x0, x1 in ((12, 10), (16, 16), (20, 22)):
        c.seg(x0, 22, x1, 31, rp("robe")[0])
    with c.shifted(0, b):
        c.fill(E(16, 14.6, 8.6, 7.4) | P((8.6, 12), (16.6, 5.2), (23.4, 12)), "robe", d=4, bias=0.5, dither=0.1)
        c.fill(E(16, 15.8, 6, 5), [BLACK] * 5, "flat", ol="in", rim=False)
        c.fill(E(16, 17.2, 4, 3.2), "bone", "ball", ol=False, bias=-0.4)
    y = int(14 + b)
    c.rect(12, y, 3, 4, BLACK)
    c.rect(17, y, 3, 4, BLACK)
    if f != 3 or k:
        g = rp("soul")
        for x in (13, 17):
            c.rect(x, y + 1, 2, 2, g[3])
            c.dot(x, y + 1, g[4])
    c.rect(14, y + 5, 4, 1, BLACK)
    c.stamp(14, y + 4, ["..", "tktk"], {"t": TEETH, "k": BLACK})
    if k != 1:
        c.fill(E(24.6, 22, 1.9, 1.7), "bone", "ball", bias=0.3)
    c.fill(E(8.6, 23, 1.9, 1.7), "bone", "ball", bias=0.3)
    if k == 1:
        c.fill(L(26, 20, 12, 30, 0.9), "wood", d=1.4, bias=0.6)
        c.fill(P((13.4, 27), (3, 22), (2.4, 30), (6, 36), (6, 30), (12, 32)), "iron", d=2, bias=1)
        dots(c, [(27 - i * 0.9, 8 + (i - 8) ** 2 * 0.06) for i in range(26)], rp("soul")[4])
        dots(c, [(27 - i * 0.9, 9 + (i - 8) ** 2 * 0.06) for i in range(26)], rp("soul")[3])
    else:
        # a soul drifts by
        x, yy = [(4, 26), (5, 23), (4, 20), (3, 17)][f]
        dots(c, [(x, yy), (x + 1, yy), (x, yy + 1), (x + 1, yy + 1)], rp("ghost")[4])
        dots(c, [(x, yy + 2), (x + 1, yy + 3)], rp("ghost")[3])


def gravwell(c, f, k):
    c.fill(E(16, 35, 12, 3.4), "stone", "ball", bias=-0.5)
    for s in (-1, 1):
        c.fill(C([(16 + s * 8, 35), (16 + s * 13, 28), (16 + s * 10.4, 20.6)], 2.8, 0.9), "stone", d=2.4, bias=0.2)
        c.fill(E(16 + s * 10.6, 20.4, 1.3), "purple", "ball", ol="in", bias=1)
    c.fill(C([(16, 36), (16, 32), (16, 29)], 3, 1.2), "stone", d=2.4)
    cy = 15 + BOB[f] * 0.6
    R0 = 12.6
    pr = rp("purple")

    def swirl(x, y):
        dx, dy = x - 16, (y - cy) * 1.1
        d = math.hypot(dx, dy)
        return d, (math.atan2(dy, dx) + d * 0.42 - (f + k * 1.4) * math.pi / 4) % math.pi
    c.fill(E(16, cy, R0, R0 * 0.92), "void", "flat", bias=0, rim=False)
    c.flat(S(lambda x, y: swirl(x, y)[0] < R0 and swirl(x, y)[1] < 1.75), pr[1])
    c.flat(S(lambda x, y: swirl(x, y)[0] < R0 * 0.95 and swirl(x, y)[1] < 1.15), pr[2])
    c.flat(S(lambda x, y: swirl(x, y)[0] < R0 * 0.86 and swirl(x, y)[1] < 0.62), pr[3])
    c.flat(S(lambda x, y: 4 < swirl(x, y)[0] < R0 * 0.66 and swirl(x, y)[1] < 0.3), rp("pink")[4])
    q = [5.4, 7, 6.2][k]
    c.flat(E(16, cy, q + 1, q * 0.95 + 1), pr[4] if k else pr[3])
    c.flat(E(16, cy, q, q * 0.95), BLACK)
    y = int(cy - 2)
    if f == 3 and not k:
        c.rect(12, y + 2, 3, 1, WHITE)
        c.rect(17, y + 2, 3, 1, WHITE)
    else:
        for x in (12, 17):
            c.rect(x, y, 3, 3, WHITE)
            c.dot(x + 1, y + 1, BLACK)
    for i in range(3):
        u = f * math.pi / 8 + i * 2.1 + k * 0.5
        c.fill(E(16 + 12.6 * math.cos(u), cy + 11.6 * math.sin(u), 1.7, 1.5), "stone", "ball", bias=0.8)


# ---- legendaries ----------------------------------------------------------------------------

def sunforge(c, f, k):
    # anvil altar
    c.fill(P((6, 37.4), (8, 33), (24, 33), (26, 37.4)), "gold", "cyl", bias=-0.2)
    c.fill(P((11, 33), (12.4, 28), (19.6, 28), (21, 33)), "gold", "cyl", bias=-0.6)
    c.fill(P((4, 25), (28, 25), (24, 29.6), (9, 29.6)), "gold", d=2.4, bias=0.3)
    c.rect(8, 35, 16, 1, rp("ember")[2])
    for x in (10, 14, 18, 22):
        c.dot(x, 35, rp("ember")[4])
    cy = 13.4 + BOB[f] * 0.6
    a0 = (f + k * 1.5) * math.pi / 32
    gain = [0, 1.2, 0.6][k]
    for i in range(16):
        a = a0 + i * math.pi / 8
        q = (13.4 if i % 2 == 0 else 11) + (gain if i % 2 else 0)
        ux, uy = math.cos(a), math.sin(a)
        q = min(q, 11.6 / max(0.01, abs(uy)))
        c.fill(P((16 + 6 * ux - 2.1 * uy, cy + 6 * uy + 2.1 * ux), (16 + q * ux, cy + q * uy), (16 + 6 * ux + 2.1 * uy, cy + 6 * uy - 2.1 * ux)), "ember", "flat", bias=0 if i % 2 else 1.2, rim=False)
    c.fill(E(16, cy, 7.9), "honey", "ball", dither=0.16, bias=0.8 + gain * 0.6, lo=1.5)
    c.fill(E(16, cy, 7.9) - E(16, cy, 7.1), "gold", "ball", ol=False, bias=0.2)
    y = int(cy - 3)
    pair(c, 11, 18, y, 3, 4, shut=f == 3 and not k, col=rgba("4a1418"))
    d = rgba("8a3a1c")
    c.seg(10, y - 2, 13, y - 1, d)
    c.seg(21, y - 2, 18, y - 1, d)
    if k:
        c.flat(E(16, y + 7, 2.6, 2), rgba("4a1418"))
        c.rect(15, y + 7, 2, 1, WHITE)
        burst(c, 16, 26, [0, 8, 5][k], 0.4, "ember", 8)
    else:
        c.stamp(13, y + 5, ["d....d", ".dddd."], {"d": rgba("4a1418")})
    c.dot(10, y + 4, rp("ember")[1])
    c.dot(21, y + 4, rp("ember")[1])
    for i, (x, yy) in enumerate(((4, 22), (27, 21), (6, 31), (26, 32))):
        q = (f + i) % 4
        dots(c, [(x, yy - q)], rp("ember")[4 - q // 2])


def worldtree(c, f, k):
    w = WOB[f] * 0.5
    for pts in ([(13, 31), (7, 33), (2.8, 36.6)], [(19, 31), (25, 33), (29, 36.6)], [(15, 32), (12, 36), (9, 37)], [(17, 32), (20, 36), (23, 37)]):
        if k:
            pts = [pts[0], (pts[1][0], pts[1][1] - 2.4), (pts[2][0], pts[2][1] - [0, 5, 2][k])]
        c.fill(C(pts, 2.6, 1), "brown", d=2, bias=0.5)
    c.fill(P((11, 18), (21, 18), (20.4, 27), (23, 35), (9, 35), (11.6, 27)), "brown", "cyl", bias=0.5)
    # canopy from back to front
    for x, y, rx, ry, b in ((7, 15, 5.2, 4.8, -0.5), (25, 15, 5, 4.8, -0.7), (10, 8.4, 6, 5.4, 0), (22, 8.4, 6, 5.4, -0.3), (16, 7, 7.4, 4.8, 0.4), (12, 15.4, 6, 4.6, 0.2), (20.6, 15.6, 6, 4.6, -0.1)):
        c.fill(E(x + w * (1 if y < 12 else 0.4), y, rx, ry), "leaf", "ball", ol="in", dither=0.2, bias=b)
    for x, y in ((8, 7), (13, 4), (20, 6), (6, 13), (11, 13), (19, 14), (25, 12)):
        c.stamp(int(x + w), y, ["l.", ".l"], {"l": rp("leaf")[4]})
    # golden fruit
    for i, (x, y) in enumerate(((7, 18), (25.4, 18), (16, 11.4), (23, 5.6), (10.6, 9.4))):
        c.fill(E(x + w, y, 1.7), "gold", "ball", ol="in", bias=0.6 + (0.8 if (i + f) % 4 == 0 or k else 0))
    # old face
    pair(c, 12, 17, 22, 3, 4, shut=f == 3 and not k, col=BLACK)
    br = rp("brown")
    c.seg(11, 21, 14, 20, br[0])
    c.seg(20, 21, 17, 20, br[0])
    if k:
        c.flat(E(16, 30, 2.6, 2.4), BLACK)
    else:
        c.stamp(13, 27, ["bbbbbb", "bkkkkb", ".bbbb."], {"b": br[4], "k": BLACK})
    for i, (x, y) in enumerate(((4, 24), (28, 26), (26, 22), (5, 29))):
        q = (f + i) % 4
        dots(c, [(x + WOB[q], y + q)], rp("soul")[3 + (q < 2)])


def the_eye(c, f, k):
    # fleshy root with a gold collar
    c.fill(E(16, 36, 12.6, 2.4), "blood", "ball", bias=-0.4)
    for s in (-1, 1):
        c.fill(C([(16 + s * 2, 30), (16 + s * 8, 32), (16 + s * 12, 36.4)], 2.6, 1), "flesh", d=2, bias=-0.3)
    c.fill(P((12, 24), (20, 24), (21.6, 36), (10.4, 36)), "flesh", "cyl", bias=-0.1)
    for p in ([(13, 27), (14, 30), (12.6, 34)], [(18.6, 27), (17.6, 31), (19.4, 35)]):
        c.path(p, rp("blood")[2])
    c.fill(R(9.4, 26, 13.2, 3, 1.2), "gold", "cyl", bias=0.5)
    cy = 14.2 + BOB[f] * 0.5
    # halo of gold spikes
    for i in range(9):
        a = math.pi + i * math.pi / 8
        ux, uy = math.cos(a), math.sin(a)
        c.fill(P((16 + 10 * ux - 1.7 * uy, cy + 9 * uy + 1.7 * ux), (16 + 13.4 * ux, cy + 12.2 * uy), (16 + 10 * ux + 1.7 * uy, cy + 9 * uy - 1.7 * ux)), "gold", "flat", bias=1 if i < 5 else 0)
    c.fill(E(16, cy, 11.4, 11), "flesh", "ball", bias=0)
    op = [10.2, 10.2, 10.2, 2.6][f] if not k else 10.2
    ball = E(16, cy + 0.2, 9.8, min(9.4, op))
    c.fill(ball, "white", "ball", ol="in", bias=0.5, box=(16, cy, 10.4, 10), dither=0.14)
    m = ball
    bl = rp("blood")
    for p in ([(6.4, 11), (9, 11.6), (10, 13)], [(7, 18), (9.4, 17), (10.6, 17.6)], [(25.4, 10), (22.6, 11), (22, 12.6)], [(25, 18.6), (23, 18), (21.6, 19)], [(12, 5.4), (12.6, 7.6)], [(20, 23), (19, 21)], [(11.4, 22.6), (12.8, 20.8)]):
        if f != 3 or k:
            c.path([(x, y + cy - 14.2) for x, y in p], bl[3])
    if f != 3 or k:
        lx = 16 + (0 if k else [0, 1.6, -1.6, 0][f])
        q = [5.4, 6.2, 5.6][k]
        c.fill(E(lx, cy + 0.4, q), "crimson" if not k else "ember", "ball", ol="in", bias=0.9)
        for i in range(10):
            a = i * math.pi / 5
            c.ldot(lx + q * 0.7 * math.cos(a), cy + 0.4 + q * 0.7 * math.sin(a), rp("ember")[3 if not k else 4])
        c.flat(E(lx, cy + 0.4, 1.7 if k else 2.4, 3.8 if k else 2.9), BLACK)
        c.flat(E(lx - 2.2, cy - 2.2, 1.5, 1.3), WHITE)
        c.ldot(lx + 2, cy + 2.6, WHITE)
    else:
        c.seg(7, cy, 25, cy, BLACK)
    # a tear
    if k == 0:
        c.fill(E(23.6, 21 + f * 1.6, 1.2, 1.7), "blood", "flat", ol="in", bias=1)
    if k:
        r = [0, 13.6, 15][k]
        dots(c, [(16 + r * math.cos(t * 0.26), cy + r * 0.92 * math.sin(t * 0.26)) for t in range(24) if t % 3], rp("ember")[4])


TOWERS = {t.__name__: t for t in (
    archer, cannon, frost, brazier, venom, tesla, mortar, ballista, beacon, alchemist, obelisk,
    slinger, spikes, thornvine, lantern, gatling, sawblade, blunderbuss, cryomortar, leech, totem,
    railgun, prism, stormcloud, beehive, vault, dragonhead, timespire, reaper, gravwell, sunforge, worldtree, the_eye)}
NO_FIRE = {"beacon", "alchemist", "vault"}


def frame(fn, f, k):
    c = Art(32, 40)
    c.post = []
    fn(c, f, k)
    c.outline()
    for p in c.post:
        p()
    c.erase_margin()
    return c


def build(name, fn):
    save_strip("towers/" + name, [frame(fn, f, 0) for f in range(4)])
    if name not in NO_FIRE:
        save_strip("towers/" + name + "_fire", [frame(fn, 0, k) for k in (1, 2)])


if __name__ == "__main__":
    for n, fn in TOWERS.items():
        if len(sys.argv) < 2 or n in sys.argv[1:]:
            build(n, fn)
