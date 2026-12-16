"""Power icons, 24x24, one frame.

python3 powers.py [id ...]
"""
import math
import sys

from forms import *
from pixelkit import save_strip

TEETH = rgba("f6ecd8")


def eyes(c, x0, x1, y, w=2, h=3, col=BLACK):
    for x in (x0, x1):
        c.rect(x, y, w, h, col)
        c.dot(x, y, WHITE)


def star(cx, cy, r, n=5, inner=0.45, rot=-math.pi / 2):
    pts = []
    for i in range(n * 2):
        a, d = rot + math.pi * i / n, r * (1 if i % 2 == 0 else inner)
        pts.append((cx + d * math.cos(a), cy + d * math.sin(a)))
    return P(*pts)


def spark(c, x, y, col=WHITE, q=1):
    c.dot(x, y, col)
    for i in range(1, q + 1):
        for dx, dy in ((i, 0), (-i, 0), (0, i), (0, -i)):
            c.dot(x + dx, y + dy, col)


def meteor(c):
    for r, n, pts in (("ember", 0, ((2.5, 11), (12, 1.5), (14, 5), (22, 1.5), (18.6, 9.6), (22.4, 11.6), (13.4, 21.6))),
                      ("ember", 1.2, ((4.6, 12), (12.6, 4.6), (14, 7.4), (19.6, 4.2), (16.4, 10.8), (19.4, 12.6), (12.6, 19.6))),
                      ("ember", 2, ((6, 12), (13, 7.6), (16.4, 7), (14.4, 11.6), (12, 18)))):
        c.fill(P(*pts), r, "flat", ol=n == 0, bias=n - 0.4, rim=False)
    c.fill(E(8.6, 15.4, 6.2, 6), "ash", "ball", dither=0.14, bias=0.6)
    for x, y, q in ((6, 12.4, 1.2), (12, 13, 1), (10.6, 19, 1.1)):
        c.fill(E(x, y, q), "ash", "flat", ol=False, bias=-1.5)
    c.path([(4, 17), (6, 18), (7, 20)], rp("ember")[2])
    eyes(c, 6, 10, 14)


def frostnova(c):
    for i in range(6):
        a = i * math.pi / 3 + math.pi / 6
        ux, uy = math.cos(a), math.sin(a)
        c.fill(P((12 - 2.2 * uy, 12 + 2.2 * ux), (12 + 6 * ux - 2.6 * uy, 12 + 6 * uy + 2.6 * ux), (12 + 10.3 * ux, 12 + 10.3 * uy), (12 + 6 * ux + 2.6 * uy, 12 + 6 * uy - 2.6 * ux), (12 + 2.2 * uy, 12 - 2.2 * ux)), "ice", d=2, bias=0.5)
        b = a + math.pi / 6
        c.fill(L(12, 12, 12 + 7.2 * math.cos(b), 12 + 7.2 * math.sin(b), 1.3, 0.7), "blue", "flat", ol=True, bias=1.2)
    c.fill(E(12, 12, 4.6), "ice", "ball", bias=0.8)
    c.fill(star(12, 12, 4, 6, 0.4, 0), "ice", "flat", ol=False, bias=2, rim=False)
    spark(c, 4, 5, WHITE, 0)
    spark(c, 20, 19, WHITE, 0)


def chainbolt(c):
    c.fill(P((13.6, 1.8), (19.4, 1.8), (14.4, 9.2), (19, 9.2), (7, 22.2), (10.4, 13), (5.6, 13)), "honey", d=2.4, bias=0.6)
    c.path([(14, 3), (9, 11.4), (12.4, 11.4)], WHITE)
    for x, y in ((5, 5), (19, 18)):
        c.fill(E(x, y, 3.2) - E(x, y, 1.5), "purple", "ball", bias=0.9)
    for pts in ([(8, 7), (9.6, 6.4), (11, 8)], [(16, 16), (14.6, 15.4), (13.6, 17)]):
        c.path(pts, rp("purple")[4])
    spark(c, 20, 6, rp("purple")[4])
    spark(c, 4, 19, rp("purple")[4])


def mend(c):
    h = E(7.6, 8.6, 5.4) | E(16.4, 8.6, 5.4) | P((2.8, 10.6), (21.2, 10.6), (12, 21.8))
    c.fill(h, "red", "ball", dither=0.16, bias=0.5)
    c.rect(5, 5, 2, 2, rp("red")[4])
    c.dot(5, 5, WHITE)
    c.fill(L(8.4, 16.8, 17.4, 8.2, 2.9), "bone", d=2.4, ol=True, bias=0.4)
    c.fill(E(12.9, 12.5, 2.7), "sand", "flat", ol="in", bias=0.6, rim=False)
    for x, y in ((12, 12), (14, 12), (12, 14), (14, 14), (8, 17), (9, 18), (17, 7), (18, 8)):
        c.dot(x - 0, y - 0.6, rp("bone")[1])
    for x, y in ((20, 18), (4, 18)):
        spark(c, x, y, rp("soul")[3])


def manasurge(c):
    c.fill(P((12, 1.8), (18.6, 11), (5.4, 11)) | E(12, 14.4, 7.7, 7.4), "blue", "ball", dither=0.16, bias=0.6, box=(12, 13.4, 9, 10))
    c.fill(P((9, 9), (11, 5.6), (10.4, 10)) | E(7.6, 13, 1.1, 2.2), "ice", "flat", ol=False, bias=2, rim=False)
    eyes(c, 8, 14, 13, 3, 4)
    c.stamp(10, 18, ["k..k", ".kk."], {"k": BLACK})
    for x, y, s in ((3.6, 8, 1), (20.4, 6.6, 1)):
        c.fill(P((x, y + 3.4), (x - 2, y), (x, y - 3), (x + 2, y)), "ice", d=1.6, bias=0.4)
    c.path([(2.2, 18), (3.4, 20.6), (6, 21.8)], rp("ice")[3])
    c.path([(21.4, 18), (20.4, 20.6), (18, 21.8)], rp("ice")[3])


def arrow(c, x, y, n, b=0):
    """Arrow falling down-left with its tip at (x, y)."""
    e = n * 0.62
    c.fill(L(x + 1, y - 1, x + e, y - n, 0.85), "sand", "flat", bias=b + 0.4)
    c.fill(P((x - 0.6, y + 1), (x - 0.6, y - 4.4), (x + 4.4, y - 2)), "iron", "flat", bias=1.4)
    for i in range(3):
        a = (x + e - i * 1.0, y - n + i * 1.6)
        c.fill(L(a[0] - 1.8, a[1] - 1.0, a[0] + 1.8, a[1] - 0.2, 0.6), "red", "flat", ol=False, bias=1 - (i == 1))


def arrowrain(c):
    arrow(c, 13.4, 13, 8.5)
    arrow(c, 3, 15.4, 11)
    arrow(c, 10.6, 21, 14)
    for x, y in ((3, 4), (20, 13), (22, 18)):
        c.seg(x, y, x - 1.4, y + 2.4, rp("snow")[3])


def venomcloud(c):
    cl = U(E(6.6, 13, 4.8, 4.6), E(17.6, 12.6, 4.6, 4.8), E(12, 8.4, 6.6, 6.2), E(12, 15, 7.6, 5))
    c.fill(cl, "toxic", d=5, dither=0.16, bias=0.2)
    for x in (7, 13):
        c.fill(E(x + 2, 10.6, 2.4, 2.6), [BLACK] * 5, "flat", ol=False, rim=False)
        c.dot(x + 2, 11, rp("toxic")[4])
    c.dot(11, 14, BLACK)
    c.dot(12, 14, BLACK)
    c.stamp(8, 16, ["k.k.k.k.", "kkkkkkkk"], {"k": BLACK})
    c.stamp(8, 17, [".t.t.t.t"], {"t": rp("toxic")[4]})
    for x, n in ((6, 19.6), (18, 20.4)):
        c.fill(L(x, 17, x, n, 1, 1.3), "toxic", "flat", ol="in", bias=0.8)
    for x, y, q in ((20, 4.6, 1.5), (3.6, 5.4, 1.2)):
        c.fill(E(x, y, q), "toxic", "ball", bias=0.8)


def gear(cx, cy, r, n, rot=0.0):
    return U(E(cx, cy, r), *[L(cx, cy, cx + (r + 2.2) * math.cos(rot + i * 2 * math.pi / n), cy + (r + 2.2) * math.sin(rot + i * 2 * math.pi / n), 1.5) for i in range(n)])


def overclock(c):
    c.fill(gear(11, 11.6, 7, 8, 0.39), "brass", "ball", bias=0.6)
    c.fill(E(11, 11.6, 5.2), "bone", "ball", ol="in", bias=0.9)
    for x, y in ((11, 7), (11, 15), (7, 11), (15, 11)):
        c.dot(x, y, rp("brass")[1])
    c.path([(8, 8), (10, 11), (11, 11)], BLACK)
    c.fill(P((17, 9), (22.2, 9), (19, 13.4), (22, 13.4), (13.4, 22.4), (15.6, 16.4), (12.6, 16.4)), "ember", d=2, bias=1)
    c.path([(17, 10), (14, 15), (17, 15)], WHITE)


def goldrush(c):
    c.fill(U(E(11, 14.6, 8.2, 7), P((8, 4), (14.4, 4), (13, 9), (9.4, 9))), "wood", "ball", dither=0.14, bias=0.3, box=(11, 13, 9, 10))
    c.fill(P((6.6, 2.4), (9.4, 4), (11, 2), (13, 4), (16, 2.4), (14, 7.4), (8.4, 7.4)), "wood", d=2, bias=0.5)
    c.fill(R(7.8, 7, 7, 1.8, 0.8), "red", "hcyl", ol="in", bias=0.6)
    g = rp("gold")
    c.stamp(8, 11, ["..g..", ".gggg", "g.g..", ".ggg.", "..g.g", "gggg.", "..g.."], {"g": g[4]})
    for x, y, rx in ((18, 18.6, 3.6), (20, 13.4, 2.2), (5.4, 20.4, 3.2), (13.4, 21, 3.2)):
        c.fill(E(x, y, rx, 2 if rx < 3.5 else 3.4), "gold", "ball", bias=0.8)
    c.rect(18, 17, 1, 4, g[1])
    spark(c, 19, 6, WHITE)


def earthquake(c):
    c.fill(P((1.8, 10), (9, 6.4), (11.4, 11), (8.6, 14), (11, 18), (9.6, 22), (3, 17.6)), "dirt", d=2.6, bias=0.2)
    c.fill(P((1.8, 10), (9, 6.4), (11.4, 11), (6, 12.4)), "grass", d=2, ol=False, bias=1)
    c.fill(P((22.2, 9.6), (14.4, 6.6), (13.4, 10.6), (11.6, 14), (14, 17.6), (12.6, 22), (21, 17.6)), "dirt", d=2.6, bias=-0.1)
    c.fill(P((22.2, 9.6), (14.4, 6.6), (13.4, 10.6), (17.6, 12)), "grass", d=2, ol=False, bias=0.7)
    em = rp("ember")
    c.path([(12, 8), (12, 11), (10, 14), (12, 17.6), (11, 21)], em[3])
    c.path([(11, 12), (10, 13)], em[4])
    for x, y, q in ((12, 3.4, 2), (6, 3.6, 1.5), (18.4, 3.2, 1.7)):
        c.fill(P((x - q, y), (x - q * 0.2, y - q), (x + q, y - q * 0.4), (x + q * 0.6, y + q), (x - q * 0.6, y + q)), "stone", d=1.4, bias=0.8)
    c.path([(5, 15), (7, 16)], rp("dirt")[0])
    c.path([(17, 15), (16, 17)], rp("dirt")[0])


def banish(c):
    c.fill(E(12, 16.4, 10, 5.2), "purple", "ball", bias=0.8)
    c.fill(E(12, 16.4, 7.4, 3.4), "void", "flat", ol="in", bias=-1, rim=False)
    h = U(L(12, 17, 12, 9.4, 2.4), R(8.4, 6.4, 7.4, 6, 2), L(9.2, 8, 8, 3.6, 1.15), L(11.4, 7, 11.2, 2.6, 1.15), L(13.6, 7, 14.2, 2.8, 1.15), L(15, 9, 17.6, 5.4, 1.1))
    c.fill(h, "toxic", d=2.4, bias=-0.3)
    c.fill((E(12, 17.4, 7.4, 3.4) & S(lambda x, y: y > 17)), "void", "flat", ol=False, bias=-0.4, rim=False)
    for x, y in ((8, 3), (11, 2), (14, 2), (17, 5)):
        c.dot(x, y, BLACK)
    for x, y in ((3, 8), (20, 10), (21, 5), (4, 12)):
        c.dot(x, y, rp("purple")[4])
        c.dot(x, y + 1, rp("purple")[3])
    c.path([(3, 16), (5, 13.6), (8, 12.4)], rp("pink")[4])


def reap(c):
    c.fill(C([(17.4, 22), (16, 14), (19, 5)], 1.15), "wood", d=1.6, bias=0.8)
    c.fill(R(14.6, 13.4, 3.4, 1.8), "brass", "flat", ol="in", bias=1)
    c.fill(P((21.4, 6.8), (19, 2.2), (11.6, 1.8), (5, 5.6), (2, 13.6), (7.6, 8.8), (13.4, 7.2)), "iron", d=3, bias=0.6)
    c.path([(3.4, 11), (7, 7.8), (13, 6.4), (18, 6)], rp("iron")[4])
    c.fill(E(19, 5.2, 1.8), "bone", "ball", bias=0.6)
    c.fill(E(7, 16, 3.6, 3.4) | P((3.6, 16), (9, 18), (10.6, 22)), "soul", d=3, bias=0.5)
    eyes(c, 5, 8, 15, 2, 2)


def hexx(c):
    for pts in (((8, 13), (3, 17)), ((15, 13), (20.4, 15.4)), ((9.6, 18), (8, 21.4)), ((13.6, 18), (15.6, 21.4))):
        c.fill(L(*pts[0], *pts[1], 2, 1.7), "sand", d=2, bias=-0.1)
    c.fill(E(11.6, 15.6, 4.2, 4.6), "sand", "ball", bias=-0.1)
    c.fill(E(11.6, 7.8, 6.6, 5.8), "sand", "ball", dither=0.14, bias=0.2)
    k = rp("brown")[0]
    c.stamp(7, 6, ["k.k", ".k.", "k.k"], {"k": BLACK})
    c.fill(E(14.6, 7.6, 1.9), "red", "ball", ol="in", bias=0.6)
    c.dot(14, 7, BLACK)
    c.stamp(9, 11, ["k.k.k", "kkkkk"], {"k": k})
    c.fill(P((11.8, 17.4), (9.6, 15), (10.6, 13.8), (11.8, 14.6), (13, 13.8), (14, 15)), "red", "flat", ol=False, bias=0.6)
    for x0, y0, x1, y1, r in ((14, 14, 20, 9.4, "pink"), (7, 4, 3.4, 2.8, "teal"), (9, 16.4, 3, 12.4, "honey")):
        c.seg(x0, y0, x1, y1, rp("iron")[4])
        c.fill(E(x1, y1, 1.5), r, "ball", bias=0.8)


def timestop(c):
    for y in (2, 19.4):
        c.fill(R(4.4, y, 15.2, 2.8, 1), "gold", "hcyl", bias=0.4)
    glass = P((6, 4.8), (18, 4.8), (17.4, 8.6), (13.2, 12.1), (17.4, 15.6), (18, 19.4), (6, 19.4), (6.6, 15.6), (10.8, 12.1), (6.6, 8.6))
    c.fill(glass, "snow", "cyl", bias=0.1)
    c.fill(P((7.6, 7), (16.4, 7), (12.6, 11.4), (11.4, 11.4)), "purple", d=2, ol=False, bias=1)
    c.fill(P((7.4, 19.4), (7.6, 17.6), (12, 15), (16.4, 17.6), (16.6, 19.4)), "purple", d=2, ol=False, bias=1)
    c.rect(7, 6, 1, 3, WHITE)
    c.rect(8, 16, 1, 2, WHITE)
    # frozen grains and a pause mark
    for x, y in ((12, 13), (11, 14)):
        c.dot(x, y, rp("purple")[3])
    for x in (2, 20.6):
        c.fill(R(x - 0.2, 8.8, 1.9, 6.6), "ghost", "flat", bias=1)


def inferno(c):
    r = rp("ember")

    def b(q):
        m = lambda x, y: (12 + (x - 12) * q, 21.6 + (y - 21.6) * q)
        return P(m(4, 20), m(1.8, 13), m(4, 7), m(6, 10), m(8.4, 2), m(12, 7), m(14.4, 1), m(17, 8.4), m(19.4, 5.4), m(22.2, 13), m(20, 20), m(12, 22.4))
    c.fill(b(1), [r[1]] * 5, "flat", rim=False)
    for q, n in ((0.88, 2), (0.7, 3)):
        c.flat(b(q), r[n])
    c.fill(E(12, 13.6, 5.2, 4.6) | R(9, 16, 6, 4.4, 1), "bone", "ball", ol=True, bias=0.6)
    for x in (8, 13):
        c.rect(x, 12, 3, 4, BLACK)
        c.dot(x + 1, 13, r[3])
        c.dot(x + 1, 14, r[2])
    c.rect(11.5, 16, 1, 1, BLACK)
    for x in (10, 12, 14):
        c.rect(x - 0.5, 18, 1, 2, rp("bone")[0])


def blackhole(c):
    r = rp("ember")
    c.fill(E(12, 12, 10, 4.4), r, "flat", bias=-0.4, rim=False)
    c.fill(E(12, 12, 8.2), "purple", "ball", bias=0.2)
    c.fill(E(12, 12, 6.8), [BLACK] * 5, "flat", ol="in", rim=False)
    c.path([(5.6, 9), (8, 6.2), (12, 5)], rp("purple")[4])
    front = (E(12, 12.6, 10.4, 4.6) - E(12, 11, 7.6, 3.2)) & S(lambda x, y: y > 11.4)
    c.fill(front, r, "flat", ol=True, bias=0.6, rim=False)
    c.fill((E(12, 12.8, 9.4, 3.6) - E(12, 11.6, 8, 3)) & S(lambda x, y: y > 12.4), r, "flat", ol=False, bias=1.8, rim=False)
    c.rect(9, 9, 2, 2, WHITE)
    c.rect(13, 9, 2, 2, WHITE)
    for x, y in ((3, 4), (20, 4), (21, 20), (4, 20)):
        spark(c, x, y, rp("purple")[4], 1 if x == 20 else 0)


def aegisdome(c):
    sh = P((2.6, 5), (8, 4.4), (12, 1.8), (16, 4.4), (21.4, 5), (20.6, 13.6), (17, 18.8), (12, 22.2), (7, 18.8), (3.4, 13.6))
    c.fill(sh, "gold", d=3, bias=0.4)
    inn = P((5, 7), (9, 6.4), (12, 4.6), (15, 6.4), (19, 7), (18.2, 13), (15.4, 17), (12, 19.4), (8.6, 17), (5.8, 13))
    c.fill(inn, "blue", "ball", ol="in", dither=0.16, bias=0.9)
    c.fill(inn & S(lambda x, y: x > 12), "blue", "flat", ol=False, bias=-0.2, rim=False)
    c.fill(star(12, 11.6, 5, 4, 0.36), "ice", "flat", ol="in", bias=1.8, rim=False)
    for x, y in ((4, 7), (19, 7), (12, 20)):
        c.dot(x, y, WHITE)
    c.path([(2, 16.6), (4, 20), (7, 22)], rp("ice")[4])
    c.path([(21.6, 16.6), (20, 20), (17, 22)], rp("ice")[4])


def starfall(c):
    for pts, r, b in (((10, 11, 21.6, 2), "purple", 0.4), ((13, 14, 22, 8), "blue", 0.8), ((8, 9, 14, 2), "pink", 0.6)):
        c.fill(L(*pts, 2.4, 0.5), r, "flat", bias=b)
    c.fill(star(8.8, 14.6, 8, 5, 0.5, -math.pi / 2 - 0.2), "honey", d=3, bias=0.5)
    eyes(c, 6, 10, 13)
    c.rect(8, 17, 2, 1, BLACK)
    for x, y, q in ((19.6, 17.4, 3), (4, 4, 2.4)):
        c.fill(star(x, y, q, 4, 0.4), "honey", "flat", bias=1.6)


def armageddon(c):
    c.fill(E(12, 21, 9.6, 2.2), "fire", "ball", bias=0.2)
    c.fill(P((9, 12), (15, 12), (15.6, 19), (18, 21.6), (6, 21.6), (8.4, 19)), "ember", "cyl", bias=0.1)
    c.fill(U(E(6.4, 9.4, 4.6, 4.2), E(17.6, 9.4, 4.6, 4.2), E(12, 6.8, 7, 5), E(12, 10.4, 7, 3.8)), "fire", d=5, dither=0.18, bias=0.5)
    c.fill(E(12, 14.6, 6, 1.4), "ember", "ball", ol="in", bias=0.6)
    for x in (8, 13):
        c.rect(x, 7, 3, 3, BLACK)
        c.dot(x + 1, 8, rp("ember")[4])
    c.stamp(9, 11, ["k.kk.k", "kkkkkk"], {"k": BLACK})
    c.stamp(10, 11, ["t..t"], {"t": rp("ember")[4]})
    for x, y in ((2, 16), (21, 16), (3, 4), (21, 3)):
        c.dot(x, y, rp("ember")[3])


def wish(c):
    c.fill(C([(16, 14.4), (20, 13), (21.4, 10)], 2.0, 1.2), "gold", d=2, bias=0.4)
    c.fill(E(4.6, 15.2, 3, 2.8) - E(4.6, 15.2, 1.3, 1.2), "gold", "ball", bias=0.1)
    c.fill(E(10.6, 16, 7, 4.2) & S(lambda x, y: y > 13), "gold", "ball", bias=0.4)
    c.fill(R(7.6, 19, 6.4, 2.8, 1), "gold", "hcyl", bias=0.1)
    c.fill(E(10.6, 13.2, 4, 1.9), "gold", "ball", ol="in", bias=0.7)
    c.fill(E(10.6, 10.9, 1.3), "red", "ball", ol=True, bias=0.8)
    c.fill(E(10.6, 16.6, 1.5), "teal", "ball", ol="in", bias=0.8)
    # genie smoke ending in a star
    c.fill(C([(21, 8.6), (19, 7), (20.4, 4.6), (17, 3.2)], 1.0, 1.6), "lilac", d=1.6, bias=0.5)
    c.fill(star(8, 5.4, 4.2, 5, 0.48), "honey", d=2, bias=1)
    for x, y in ((3, 9), (14, 8), (14, 2)):
        spark(c, x, y, WHITE if x == 14 else rp("honey")[4], 1 if x == 3 else 0)


POWERS = {("hex" if f is hexx else f.__name__): f for f in (
    meteor, frostnova, chainbolt, mend, manasurge, arrowrain, venomcloud, overclock, goldrush, earthquake, banish,
    reap, hexx, timestop, inferno, blackhole, aegisdome, starfall, armageddon, wish)}

if __name__ == "__main__":
    for n, fn in POWERS.items():
        if len(sys.argv) < 2 or n in sys.argv[1:]:
            c = Art(24, 24)
            fn(c)
            c.outline()
            c.erase_margin()
            save_strip("powers/" + n, [c])
