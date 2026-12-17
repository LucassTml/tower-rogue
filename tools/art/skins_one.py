"""First skin of every tower: odd jobs and household objects."""
from skins_kit import *

SKINS, skin = registry()
LEMON = [rgba(h) for h in ("6a3c18", "c07e1c", "f0b82c", "fcdc54", "fff8b4")]


# ---- starters and commons -------------------------------------------------------------------

@skin("archer", "Crow's Nest")
def crows_nest(c, f, k):
    # mast on a bit of deck
    c.fill(E(16, 35.4, 11.4, 2.6), "wood", "ball", bias=-0.4)
    c.fill(R(11.6, 25, 8.8, 11), "wood", "cyl", bias=0.3)
    for y in (33,):
        c.fill(R(11, y, 10, 1.8, 0.8), "sand", "cyl", ol="in", bias=0.4)
    # a crow captain
    b = BOB[f] if not k else 0
    with c.shifted(0, b):
        c.fill(E(16, 15, 8, 8), "void", "ball", bias=1)
        for s in (-1, 1):
            c.fill(P((16 + s * 6, 14), (16 + s * 11.4, 17), (16 + s * 6, 22)), "void", d=2, bias=0.8)
        if k:
            c.fill(P((13, 18), (19, 18), (16, 24)), "honey", d=2, bias=-0.6)
            c.rect(15, 18, 2, 3, rp("blood")[1])
        c.fill(P((11.6, 15.6), (20.4, 15.6), (16, 22 if not k else 18.4)), "honey", d=2, bias=0.5)
        c.rect(14, 16 + b, 1, 1, rp("honey")[1])
        c.rect(17, 16 + b, 1, 1, rp("honey")[1])
    y = 11 + b
    if f == 3 and not k:
        c.rect(10, y + 2, 4, 1, WHITE)
    else:
        c.rect(10, y, 4, 4, WHITE)
        c.rect(12, y + 1, 2, 2, BLACK)
    c.rect(18, y, 4, 4, BLACK)
    c.seg(22, y, 23, y - 1, rp("stone")[2])
    c.rect(18, y, 3, 1, rp("stone")[2])
    with c.shifted(0, b):
        hat = P((3, 10.6), (7, 4), (11.4, 5.6), (16, 1), (20.6, 5.6), (25, 4), (29, 10.6), (22, 9.6), (10, 9.6))
        c.fill(hat, "red", d=4, bias=0.2)
        c.path([(4, 9.6), (10, 8.6), (22, 8.6), (27.6, 9.6)], rp("gold")[3])
    c.stamp(14, 4 + b, [".bb.", "bkkb", ".bb."], {"b": rp("bone")[4], "k": BLACK})
    # barrel he sits in
    c.fill(P((6.6, 23), (25.4, 23), (23.4, 31.6), (8.6, 31.6)), "wood", "cyl", bias=0.5)
    for x in (11, 15, 20):
        c.seg(x, 24, x + (16 - x) * 0.12, 31, rp("wood")[1])
    c.fill(R(7.4, 28.6, 17.2, 1.6), "iron", "cyl", ol=False, bias=0.6)
    s = [0, 2.4, 0.8][k]
    c.fill(C([(4.6, 28), (8.4, 24.4), (16, 22.6 + s * 0.4), (23.6, 24.4), (27.4, 28)], 1.0), "bone", d=1.5, bias=0.8)
    c.path([(5, 28), (16, 28.6 if k == 0 else 25.5), (27, 28)], rp("sand")[4])
    if k == 0:
        c.rect(15, 24, 2, 5, rp("sand")[3])
        c.fill(P((16, 21), (18.4, 25), (13.6, 25)), "iron", "flat", bias=1)
        c.rect(14, 28, 4, 2, rp("teal")[3])
    else:
        burst(c, 16, 21, [0, 4, 2.4][k], 0.35, "white", 4, 0)


@skin("cannon", "Quack Cannon")
def quack_cannon(c, f, k):
    q = [0, 1.8, 0.8][k]
    c.fill(E(16, 35, 13.4, 3.2), "blue", "ball", bias=0.6)
    for s in (-1, 1):
        c.fill(E(16 + s * 10.4, 32, 3.8, 4.4), "wood", "ball")
        c.fill(E(16 + s * 10.4, 32, 1.4, 1.6), "iron", "ball", ol="in", bias=0.6)
    b = BOB[f] * 0.6 + q
    with c.shifted(0, b):
        c.fill(P((10.4, 12), (11, 4), (21, 4), (21.6, 12)), "iron", "cyl")
        c.fill(R(9, 2.6 - q * 0.4, 14, 3.6, 1.4), "iron", "cyl", bias=0.6)
        c.fill(E(16, 3.6 - q * 0.4, 5, 1.4), "char", "flat", ol=False, bias=-2, rim=False)
    with c.shifted(0, BOB[f] * 0.4 + q * 0.4):
        c.fill(E(16, 28, 11, 7.6), LEMON, "ball", bias=0.5)
        for s in (-1, 1):
            c.fill(P((16 + s * 7, 23.6), (16 + s * 13.4, 22 - k), (16 + s * 11.4, 29), (16 + s * 7, 30)), LEMON, d=2.4, bias=0.2)
    with c.shifted(0, b):
        c.fill(E(16, 16, 9.4, 8), LEMON, "ball", bias=0.7)
        c.fill(P((13, 10), (14.6, 6.6), (16.6, 9), (19, 7.4), (19, 10.6)), LEMON, d=1.6, bias=0.6)
    y = int(12 + b)
    for x, i in ((9, 1), (19, -1)):
        eye(c, x, y, 4, 4, shut=f == 3 and not k, angry=i, lid=LEMON)
    with c.shifted(0, b):
        if k:
            c.fill(E(16, 22, 5.6, 3.6), "ember", "ball", bias=-0.6)
            c.fill(E(16, 21, 4, 2.6), "blood", "flat", ol=False, bias=-1.6, rim=False)
        c.fill(E(16, 19, 7, 2.8) | E(16, 17.4, 3.4, 2.4), "ember", "ball", bias=-0.6)
        c.rect(14, y + 5, 1, 1, rp("ember")[0])
        c.rect(17, y + 5, 1, 1, rp("ember")[0])
    if k:
        burst(c, 16, 5, [0, 6, 4][k], 0.5)
    w = rp("ice")
    for i, x in enumerate((5, 11, 18, 24)):
        c.rect(x + WOB[(f + i) % 4], 35 + i % 2, 4, 1, w[4])


@skin("frost", "Lick at Own Risk")
def popsicle(c, f, k):
    c.fill(E(16, 35, 12.6, 3.4), "snow", "ball")
    g = 0.0 if not k else 0.7
    # lemon and cherry on the sides
    for pts, r in (([(7, 36), (4.4, 22)], "honey"), ([(25, 36), (27, 25.6)], "toxic")):
        (x0, y0), (x1, y1) = pts
        c.fill(L(x0, y0, x0 + (x1 - x0) * 0.5, (y0 + y1) / 2, 1.2), "sand", d=1.2, bias=0.4)
        c.fill(L(x0 + (x1 - x0) * 0.5, y0 - 6, x1, y1, 2.8), r, d=3, bias=0.4 + g)
        c.seg(x1 - 1, y1, x0 + (x1 - x0) * 0.5 - 1, y0 - 7, rp(r)[4])
    c.fill(R(13.6, 28, 4.8, 8, 1.4), "sand", "cyl", bias=0.2)
    body = (R(8.4, 2.6, 15.2, 28, 7) | R(8.4, 12, 15.2, 18.6, 2)) - E(24.4, 4.6, 3.4) - E(21, 2, 2.4)
    c.fill(body, "ice", "cyl", bias=0.2 + g)
    c.tint(body & S(lambda x, y: y > 22.4 + math.sin(x * 1.1) * 1.2), "blue")
    c.tint(body & S(lambda x, y: y < 11 + math.sin(x * 1.2) * 1.2), "snow")
    bite = (E(24.4, 4.6, 4.8) | E(21, 2, 3.8)) & body
    c.fill(bite, "white", "flat", ol=False, bias=0.6, rim=False)
    for x in (11, 20):
        c.rect(x, 25, 1, 4, rp("blue")[1])
    c.rect(10, 8, 1, 12, WHITE)
    c.rect(10, 22, 1, 2, WHITE)
    for x, n in ((9.6, 2 + f % 2), (17, 3 - f % 2), (22.2, 2)):
        c.fill(L(x, 30, x, 31 + n, 1, 1.2), "blue", "flat", ol="in", bias=1)
    d = rp("ice")[0]
    if k:
        pair(c, 11, 18, 14, 3, 4, col=d)
        c.fill(E(16, 21, 2.6, 2.2), [d] * 5, "flat", ol=False, rim=False)
        burst(c, 15, 5, [0, 6, 3.6][k], 0.3, "ice", 6)
    else:
        pair(c, 11, 18, 14, 3, 4, col=d, shut=f == 3)
        c.stamp(14, 20, ["kkk"], {"k": d})
    # the last person who licked it
    c.fill(C([(22, 12), (25.6, 12.4), (27.4, 16)], 2, 1.7), "pink", d=1.8, bias=0.4)
    c.path([(22, 12.6), (25.4, 13), (27, 16)], rp("pink")[1])
    for i, (x, y) in enumerate(((5, 13), (28, 11), (6, 6))):
        if (i + f) % 4 < 2:
            dots(c, [(x, y - f % 2)], WHITE)


@skin("brazier", "Dumpster Fire")
def dumpster(c, f, k):
    for x in (8, 24):
        c.fill(E(x, 36, 2.2), "char", "ball", bias=0.6)
    # open lid leaning back
    c.fill(P((3.4, 15), (28.6, 15), (27, 22), (5, 22)), "char", d=2, bias=0.2)
    vflame(c, 16, 26, 19 + k * 1.2, [23, 27, 25][k], f + k)
    y = 13 + (f in (1, 2)) - (1 if k else 0)
    dk = rgba("4a1418")
    pair(c, 11, 18, y, 3, 4, shut=f == 3 and not k, col=dk)
    if k:
        c.flat(E(16, y + 6.6, 3, 2), dk)
        c.rect(14, y + 5, 4, 1, WHITE)
    else:
        c.stamp(13, y + 5, ["k....k", ".kkkk."], {"k": dk})
    # bags, a fish that had a better life
    c.fill(E(7.4, 21, 3.6, 3.2), "char", "ball", bias=0.9)
    c.fill(P((6, 18.6), (7.4, 16.6), (8.8, 18.6)), "char", "flat", bias=1)
    c.fill(P((3.6, 23), (28.4, 23), (25.6, 35), (6.4, 35)), "green", "cyl", bias=0.3)
    g = rp("green")
    for x in (9, 13, 18, 22):
        c.seg(x, 26, x + (16 - x) * 0.12, 33, g[1])
        c.seg(x + 1, 26, x + 1 + (16 - x) * 0.12, 33, g[3])
    c.fill(R(2.6, 22, 26.8, 2.8, 0.8), "green", "hcyl", bias=0.8)
    for s in (-1, 1):
        c.fill(R(16 + s * 13 - 1.6, 26, 3.2, 3), "iron", "hcyl", bias=0.4)
    c.fill(R(12, 28, 8, 4.4, 0.6), "sand", "flat", ol="in", bias=0.6)
    c.stamp(13, 29, ["k.k.k.", "kkk.k.", "k.k.kk"], {"k": rp("sand")[0]})
    bn = rp("bone")
    c.path([(22, 22), (25, 19), (28, 17)], bn[4])
    c.stamp(22, 18, ["b.b..", ".b.b.", "..b.."], {"b": bn[3]})
    c.fill(E(27, 16.6, 2, 1.7), "bone", "ball", bias=0.4)
    c.dot(27, 16, BLACK)
    for i, (x, yy) in enumerate(((7, 9), (25, 6), (22, 3))):
        dots(c, [(x + WOB[(f + i) % 4], yy + 2 - f)], rp("ember")[2 + i % 2])


@skin("venom", "Basket Case")
def basket_case(c, f, k):
    w = WOB[f] * 0.7 if not k else 0
    d = [0, 1.4, 0.6][k]
    c.fill(E(16, 36, 12.6, 2.2), "dirt", "ball")
    # cobra
    with c.shifted(w, d):
        hood = E(16, 13, 10.6, 8.6) | P((7, 16), (25, 16), (20.6, 26), (11.4, 26))
        c.fill(hood, "leaf", d=5, bias=0.4, dither=0.12)
        c.fill(P((12, 14), (20, 14), (19, 26), (13, 26)), "toxic", "cyl", ol=False, bias=1)
        for y in (20, 22, 24):
            c.seg(12.6, y, 19.4, y, rp("toxic")[2])
        for s in (-1, 1):
            c.fill(E(16 + s * 7.4, 14, 1.8, 2.6), "honey", "flat", ol="in", bias=0.6)
            c.flat(E(16 + s * 7.4, 14, 0.8, 1.2), BLACK)
        c.fill(E(16, 10.6, 6.4, 6.6), "leaf", "ball", bias=0.6, dither=0.12)
        if k:
            c.fill(E(16, 16, 4.6, 4), "blood", "flat", bias=-1.6, rim=False)
            c.fill(E(16, 18, 2.8, 1.4), "flesh", "flat", ol=False)
        else:
            c.seg(11.6, 14.6, 20.4, 14.6, rp("leaf")[0])
    x, y = int(math.floor(w + 0.5)), int(round(d))
    pair(c, 11 + x, 18 + x, 8 + y, 3, 4, shut=f == 3 and not k, angry=True, lid="leaf")
    t = 13 + y if k else 15
    for tx in (13, 18):
        c.rect(tx + x, t, 1, 3, TEETH)
    if not k and f in (1, 2):
        c.stamp(15 + x, 15, ["r", "r", "r"], {"r": rp("red")[3]})
        c.dot(14 + x, 18, rp("red")[3])
        c.dot(16 + x, 18, rp("red")[3])
    # coil over the rim, then the basket
    c.fill(C([(8, 27), (5, 25), (4.4, 28), (6, 30)], 1.8, 1), "leaf", d=1.6, bias=0.4)
    c.fill(E(16, 30.4, 11, 6.6) & S(lambda x, y: y > 26), "sand", "ball", dither=0.1)
    br = rp("sand")
    for j, yy in enumerate((29, 31, 33)):
        for i in range(8):
            xx = 6 + i * 3 + (j % 2)
            if c.get(xx, yy) in br:
                c.rect(xx, yy, 2, 1, br[1])
    c.fill(R(4.6, 25, 22.8, 2.8, 1.2), "sand", "hcyl", bias=0.5)
    for i in range(5, 27, 3):
        c.rect(i, 26, 1, 1, br[1])
    c.fill(L(7, 27, 5 + w * 0.4, 34, 1.1), "red", d=1.2, ol="in")
    if k:
        burst(c, 16, 17, [0, 6, 3.6][k], 0.6, "toxic", 7)


# ---- uncommons ------------------------------------------------------------------------------

@skin("tesla", "Merry Crisis")
def merry_crisis(c, f, k):
    c.fill(E(16, 35.6, 12.4, 2.6), "snow", "ball")
    c.fill(R(13, 30, 6, 6), "brown", "cyl", bias=0.4)
    for y0, y1, w in ((18, 32, 12.4), (11, 24.6, 9.8), (4.4, 16.6, 7)):
        pts = [(16, y0)] + [(16 + w, y1 - 1)]
        n = 5
        for i in range(n):
            a = 16 + w - (i + 0.5) * 2 * w / n
            pts += [(a, y1 + 1.4), (a - w / n, y1 - 1)]
        c.fill(P(*pts), "green", d=5, bias=0.5, dither=0.16)
    gl = rp("gold")
    c.path([(10.4, 14), (15, 16), (21.6, 14.4)], gl[3])
    c.path([(7.6, 22), (14, 25), (24.4, 22.4)], gl[3])
    c.path([(5.6, 29), (13, 31.6), (26.6, 29.4)], gl[3])
    for i, (x, y, r) in enumerate(((10, 17, "red"), (22, 17, "ice"), (8, 25, "ice"), (24, 25, "honey"), (16, 26, "red"), (10, 31, "pink"), (21, 31, "ice"), (5.6, 31, "honey"), (27, 31.4, "red"))):
        on = (i + f) % 3 == 0 or k
        c.fill(E(x, y, 1.7), r, "ball", ol="in", bias=0.2 + (1.4 if on else 0))
    pair(c, 12, 18, 18, 3, 4, shut=f == 3 and not k)
    if k:
        c.rect(14, 23, 5, 2, BLACK)
        c.rect(15, 23, 3, 1, TEETH)
    else:
        c.stamp(14, 23, [".kkk.", "k...k"], {"k": BLACK})
    c.fill(star(16, 7, 6.4 + (0.6 if k else 0), 0.5), "honey", d=2.4, bias=0.8)
    c.rect(14, 7, 1, 2, BLACK)
    c.rect(17, 7, 1, 2, BLACK)
    # presents
    for x, r, s in ((4, "red", "honey"), (23, "blue", "pink")):
        c.fill(R(x, 32, 5.6, 5), r, "flat", bias=0.4)
        c.rect(x + 2, 32, 1, 5, rp(s)[3])
        c.rect(x + 1, 31, 3, 1, rp(s)[4])
    if k:
        for p in ([(11, 5), (6, 8), (7, 12), (2, 17)], [(21, 5), (26, 8), (25, 12), (29, 18)]) if k == 1 else ([(11, 8), (5, 6), (3, 12)], [(21, 8), (27, 5), (28, 13)]):
            bolt(c, p)
    else:
        bolt(c, [[(10, 7), (7, 5), (5, 9)], [(22, 8), (26, 10), (25, 14)], [(10, 9), (6, 11), (7, 15)], [(22, 6), (25, 4), (27, 8)]][f], w=0.4)


@skin("mortar", "Royal Flush")
def royal_flush(c, f, k):
    q = [0, 1.6, 0.6][k]
    c.fill(E(16, 36, 12.6, 2.2), "teal", "ball", bias=-0.4)
    # lid up, cistern behind
    c.fill(R(5.4, 2 + q * 0.4, 21.2, 13, 2.4), "snow", "cyl", bias=0.2)
    c.fill(E(16, 9 + q * 0.6, 9, 7.6), "pink", "ball", bias=0.6)
    c.fill(E(16, 9.6 + q * 0.6, 7, 5.8), "pink", "flat", ol=False, bias=-0.4)
    c.fill(L(27, 6, 28.6, 9 + q, 1.1), "gold", d=1.4, bias=0.6)
    c.fill(P((9, 19 + q), (23, 19 + q), (20.4, 29), (23.4, 36), (8.6, 36), (11.6, 29)), "snow", "cyl", bias=0.3)
    c.fill(E(16, 19.6 + q, 10.8, 7.4) & S(lambda x, y: y > 15 + q), "snow", "ball", bias=0.4)
    c.fill(E(16, 15.4 + q, 12, 4.8), "pink", "ball", bias=0.8)
    c.fill(E(16, 15.6 + q, 8.8, 3), "char", "flat", ol="in", bias=-2, rim=False)
    c.fill(E(16, 17 + q, 7.4, 1.8) & E(16, 15.6 + q, 8.8, 3), "toxic", "flat", ol=False, bias=-0.2 + (f % 2) * 0.6, rim=False)
    t = int(12 + q)
    for x in (10, 13, 18, 21):
        c.stamp(x, t + (0 if x in (13, 18) else 1), ["t", "t"], {"t": TEETH})
    y = int(22 + q * 0.6)
    grump(c, 10, y, -1, f == 3 and not k, "stone")
    grump(c, 18, y, 1, f == 3 and not k, "stone")
    c.rect(14, y + 5, 4, 1, BLACK)
    c.fill(C([(20.6, 27), (21, 30), (20, 33)], 1, 0.6), "toxic", d=1, ol="in", bias=0.6)
    # paper
    c.fill(R(24, 30, 5, 6, 1), "white", "cyl")
    c.rect(25, 31, 3, 2, rp("sand")[2])
    c.fill(P((24, 33), (26, 33), (25, 37.6), (22.4, 37.6)), "white", "flat", bias=0.2)
    # crown, it is royal after all
    c.fill(P((12, 5), (11.4, 1.6), (14, 3), (16, 1), (18, 3), (20.6, 1.6), (20, 5)), "gold", "flat", bias=0.6)
    c.dot(16, 4, rp("red")[3])
    if k == 1:
        burst(c, 16, 11, 8, 0.5, "toxic")
        dots(c, [(6, 8), (26, 12), (9, 3), (24, 4)], rp("ice")[3])
    elif k == 2:
        for x, yy, r in ((12, 9, 3), (20, 7, 3.4), (16, 11, 3)):
            puff(c, x, yy, r, "toxic")
    else:
        for i, x in enumerate((7, 25)):
            dots(c, [(x + WOB[(f + i) % 4], 12 - f - i)], rp("toxic")[3])


@skin("ballista", "Cupid's Overkill")
def cupids_overkill(c, f, k):
    for s in (-1, 1):
        c.fill(L(16 + s * 3, 28, 16 + s * 9, 37, 1.8), "white", d=2)
    c.fill(R(8, 33, 16, 2.6, 1), "gold", "hcyl", bias=0.2)
    s = [0, 4, 2][k]
    fl = [0, 1, 0, -1][f] if not k else 2
    # wings
    for d in (-1, 1):
        for i, (x, y, r) in enumerate(((10, 24, 2.2), (11.4, 21, 2.4), (9, 18.8, 2.6))):
            c.fill(L(16 + d * 4, 21, 16 + d * x, y - fl * (0.5 + i * 0.4), 2.6, r * 0.8), "white", d=2, ol=True, bias=0.2 - i * 0.2)
    for d in (-1, 1):
        c.fill(C([(16, 14), (16 + d * 6, 9.6 - s * 0.6), (16 + d * 10, 12.4 - s * 0.6), (16 + d * 13, 16.6 - s)], 2.1, 1.0), "pink", d=2, bias=0.6)
        c.fill(E(16 + d * 13, 16.8 - s, 1.5), "gold", "ball", ol="in", bias=0.8)
    c.path([(3, 18 - s), (16, 27 if not k else 14), (29, 18 - s)], TEETH)
    c.path([(3, 19 - s), (16, 28 if not k else 15), (29, 19 - s)], rp("pink")[2])
    c.fill(R(11.6, 13, 8.8, 20, 2.4), "red", "cyl", bias=0.5)
    c.fill(R(10.6, 12.4, 10.8, 3.4, 0.8), "gold", "hcyl", bias=0.4)
    if not k:
        c.rect(14, 9, 4, 16, OUT)
        c.rect(15, 9, 1, 16, rp("gold")[4])
        c.rect(16, 9, 1, 16, rp("gold")[2])
        c.fill(heart(16, 6.6, 5.4), "red", d=3, bias=0.9)
        c.rect(13, 4, 2, 1, WHITE)
        c.dot(13, 5, WHITE)
    else:
        burst(c, 16, 9, [0, 6, 3.4][k], 0.4, "pink", 6, math.pi / 2)
    pair(c, 12, 18, 25, 2, 3, shut=f == 3 and not k)
    c.rect(11, 28, 2, 1, rp("pink")[3])
    c.rect(19, 28, 2, 1, rp("pink")[3])
    smile(c, 15, 28, 2)
    for i, (x, y) in enumerate(((4, 9), (27, 7))):
        yy = y - (f + i * 2) % 4
        dots(c, [(x, yy), (x + 2, yy), (x, yy + 1), (x + 1, yy + 1), (x + 2, yy + 1), (x + 1, yy + 2)], rp("pink")[3])


# ---- rares ----------------------------------------------------------------------------------

@skin("beacon", "War Jukebox")
def war_jukebox(c, f, k):
    c.fill(R(5.4, 33, 21.2, 4.4, 1), "brown", "hcyl", bias=0.5)
    body = lambda d: R(5 + d, 4 + d, 22 - 2 * d, 34 - d, 11 - d) | R(5 + d, 18, 22 - 2 * d, 17)
    c.fill(body(0) & S(lambda x, y: y < 35), "brown", "cyl", bias=0.8)
    tube = [("red", "honey", "teal"), ("honey", "teal", "red"), ("teal", "red", "honey"), ("red", "honey", "teal")][f]
    for i, r in enumerate(tube):
        ring = (body(1.4 + i * 1.5) - body(2.9 + i * 1.5)) & S(lambda x, y: y < 28)
        c.fill(ring, r, "flat", ol=False, bias=1.2 - i * 0.3, rim=False)
    c.fill(body(6) & S(lambda x, y: y < 24), "void", "flat", ol="in", bias=-0.6, rim=False)
    # the record is the face
    c.fill(E(16, 17.4, 5.2, 4.8), "char", "ball", ol=False, bias=0.4)
    c.fill(R(10.6, 22.4, 10.8, 1.8), "brass", "hcyl", ol=False, bias=0.8)
    for x in (12, 18):
        c.rect(x, 15, 3, 4, WHITE if f != 3 else rp("char")[1])
        c.rect(x, 15 if f != 3 else 17, 3, 1 if f == 3 else 0, WHITE)
        if f != 3:
            c.rect(x + 1, 16, 2, 2, BLACK)
    c.stamp(14, 20, ["w..w", ".ww."], {"w": rp("red")[3]})
    # grille
    c.fill(R(8.4, 26, 15.2, 8, 2), "honey", "cyl", ol="in", bias=0.2)
    for y in (28, 30, 32):
        c.rect(10, y, 12, 1, rp("honey")[0])
    c.fill(star(16, 4.6, 4.2), "honey", d=2, bias=0.6 + (f % 2) * 0.6)
    cols = (rp("honey")[4], rp("pink")[3], rp("teal")[4])
    for i, (x, y) in enumerate(((2, 14), (27, 10), (2, 26), (27, 23))):
        if (i + f) % 2 == 0:
            note(c, x, y - f, cols[i % 3])


@skin("alchemist", "Espresso Yourself")
def espresso(c, f, k):
    c.fill(R(3, 31, 26, 3, 0.8), "wood", "hcyl", bias=0.6)
    for x in (5.6, 23.4):
        c.fill(R(x, 34, 3, 3.6), "wood", "cyl", bias=-0.2)
    c.fill(R(10, 34, 12, 2.4), "brown", "flat", bias=-0.6)
    # boiler with a brass dome
    c.fill(R(3.4, 10, 13, 21, 1.6), "copper", "cyl", bias=0.3)
    c.fill(E(9.9, 10, 6.6, 5.2) & S(lambda x, y: y < 11), "brass", "ball", bias=0.4)
    c.fill(E(9.9, 4, 1.6), "brass", "ball", bias=0.8)
    c.fill(R(2.8, 10, 14.2, 2, 0.8), "brass", "cyl", ol="in", bias=0.6)
    c.fill(E(8.4, 17, 3), "snow", "ball", ol="in", bias=0.4)
    a = -2.2 + f * 0.5
    c.seg(8.4, 17, 8.4 + 2.2 * math.cos(a), 17 + 2.2 * math.sin(a), rp("red")[2])
    for y in (23, 26):
        c.rect(6, y, 5, 1, rp("copper")[0])
    c.dot(12, 22, rp("ember")[3 if f % 2 else 2])
    # spout over the cup
    c.fill(R(15, 10.6, 11, 4.6, 1.4), "iron", "hcyl", bias=0.6)
    c.fill(R(19.4, 14.6, 4.4, 2.4), "char", "cyl", bias=0.6)
    c.fill(L(25.6, 11.6, 29, 7.6, 1.1), "brown", d=1.2, bias=0.6)
    c.rect(21, 17, 1, 4, rp("ice")[3])
    c.rect(22, 17, 1, 4, rp("blue")[2])
    # the cup, over-caffeinated
    c.fill(E(27.4, 25.6, 2.6, 3) - E(27.4, 25.6, 1, 1.3), "white", d=1, bias=-0.2)
    c.fill(R(14, 20, 13, 11, 3.4) | R(14, 20, 13, 5), "white", "cyl", bias=0.2)
    c.fill(E(20.5, 20.4, 6.6, 1.9), "white", "flat", bias=1)
    c.fill(E(20.5, 20.6, 5.4, 1.2), "blue", "flat", ol=False, bias=0.6 + f % 2, rim=False)
    if f == 3:
        c.rect(16, 25, 3, 1, BLACK)
        c.rect(22, 25, 3, 1, BLACK)
    else:
        for x in (16, 22):
            c.rect(x, 23, 3, 4, BLACK)
            c.dot(x + (f == 1), 23, WHITE)
            c.dot(x + 2, 26, rp("stone")[2])
    c.stamp(18, 28, ["ktktk"], {"k": BLACK, "t": rp("white")[3]})
    for i, (x, y, r) in enumerate(((21, 6, 1.7), (25, 4, 1.3), (18, 4.4, 1.2))):
        c.fill(E(x + WOB[(f + i) % 4] * 0.6, y - 0.6 * (f % 2), r), "ice", "ball", bias=0.6)


@skin("obelisk", "Insert Coin")
def insert_coin(c, f, k):
    c.fill(E(16, 36, 12, 2.4), "void", "ball", bias=0.3)
    c.fill(P((7, 4), (25, 4), (25.6, 15), (24.4, 22), (26.4, 26), (25.6, 36.6), (6.4, 36.6), (5.6, 26), (7.6, 22), (6.4, 15)), "purple", "cyl", bias=-0.2)
    pr = rp("pink")
    # marquee
    c.fill(R(6, 2.4, 20, 5.6, 1.4), "honey", "hcyl", bias=0.2 + (0.8 if k or f % 2 else 0))
    c.stamp(9, 4, ["k.k.k.kk.k.k", "k.kkk.k..kkk", "k.k.k.kk.k.k"], {"k": rp("red")[1]})
    # screen: the eye is in there
    c.fill(R(8.6, 9.4, 14.8, 12.4, 1.6), "char", "flat", ol="in", bias=-1, rim=False)
    c.fill(R(9.8, 10.6, 12.4, 10, 1), "teal", "flat", ol=False, bias=-1 + (1 if k else 0), rim=False)
    for y in range(11, 21, 2):
        c.rect(10, y, 12, 1, rp("teal")[0 if not k else 2])
    if f != 3 or k:
        c.fill(E(16, 15.6, 5, 3.8), "white", "flat", ol="in", bias=1, rim=False)
        c.fill(E(16 + WOB[f], 15.6, 2.6, 3), "pink" if not k else "ember", "flat", ol=False, rim=False, bias=0.6)
        c.rect(15 + WOB[f], 14, 2, 4, BLACK)
        c.dot(15 + WOB[f], 14, WHITE)
    else:
        c.rect(11, 15, 10, 1, WHITE)
        c.rect(12, 16, 8, 1, pr[2])
    # controls
    c.fill(P((6.4, 23), (25.6, 23), (27.6, 27.4), (4.4, 27.4)), "void", "hcyl", bias=1)
    c.rect(10, 22, 1, 3, rp("iron")[3])
    c.fill(E(10.6 + WOB[f] * 0.5, 21.4, 1.8), "red", "ball", bias=0.6)
    for x, r in ((16, "honey"), (19, "teal"), (22, "pink")):
        c.rect(x, 24 + (x == 19 and f % 2), 2, 2, rp(r)[3])
    # coin door
    c.fill(R(11, 29.4, 10, 6.4, 0.8), "iron", "flat", ol="in", bias=-0.4)
    for x in (13, 18):
        c.rect(x, 31, 1, 3, rp("ember")[3 if (f + x) % 2 else 2])
    c.rect(11, 36, 10, 1, rp("void")[0])
    # pixel ghosts orbiting like the crystals did
    for i, (x, y, r) in enumerate(((2, 22, "pink"), (27, 17, "teal"), (2, 9, "honey"), (27, 7, "red"))):
        yy = y + BOB[(f + i) % 4]
        c.stamp(x, yy, [".gg.", "gkkg", "gggg", "g.g."], {"g": rp(r)[3], "k": BLACK})
    if k:
        r = [0, 8, 12][k]
        pts = [(16 + r * math.cos(a * 0.35), 30 + r * 0.4 * math.sin(a * 0.35)) for a in range(18)]
        dots(c, pts, rp("purple")[4])


# ---- more commons ---------------------------------------------------------------------------

@skin("slinger", "Brief Encounter")
def brief_encounter(c, f, k):
    c.fill(E(16, 35.4, 11, 2.6), "dirt", "ball")
    # clothes poles instead of a branch
    for s in (-1, 1):
        c.fill(C([(16 + s * 2, 28), (16 + s * 8, 19), (16 + s * 10, 5)], 2, 1.7), "sand", d=2, bias=0.2)
        c.fill(E(16 + s * 10, 4.4, 2.4), "wood", "ball", bias=0.6)
    c.fill(R(11, 22, 10, 14, 3), "sand", "cyl", bias=0.1)
    for x in (13, 18):
        c.seg(x, 33, x + 1, 35, rp("sand")[1])
    # the ammunition is in yesterday's underwear
    sag = [0 + BOB[f], -5, -1.6][k]
    top = P((6, 10.4), (26, 10.4), (25.4, 13 + sag * 0.4), (19.6, 20 + sag), (12.4, 20 + sag), (6.6, 13 + sag * 0.4))
    if not k:
        c.fill(E(16, 6.6 + BOB[f], 4.8, 4.6), "stone", "ball", bias=0.8)
        pair(c, 13, 17, 4 + BOB[f], 2, 3, shut=f == 3)
    c.fill(top, "white", d=3, bias=0.1)
    for x, y in ((10, 13), (21, 13), (16, 15), (12, 16), (19, 17)):
        c.fill(E(x + 0.5, y + 0.5 + sag * 0.6, 1.1), "red", "flat", ol=False, bias=0.8)
    c.fill(R(6, 9.6, 20, 2.4), "red", "hcyl", ol="in", bias=0.5)
    for s in (-1, 1):
        c.fill(R(16 + s * 10 - 1.4, 7.6, 2.8, 5, 0.6), "teal", "cyl", bias=0.6)
    y = 24
    pair(c, 12, 18, y, 3, 4, shut=f == 3 and not k)
    if k:
        c.rect(14, 30, 4, 3, BLACK)
        c.rect(14, 30, 4, 1, TEETH)
        if k == 1:
            burst(c, 16, 4, 3.6, 0.35, "white", 4, 0)
    else:
        c.stamp(13, 30, [".kkkk.", "k....k"], {"k": BLACK})
    # flies
    for i, (x, y) in enumerate(((3, 14), (28, 18))):
        dots(c, [(x + WOB[(f + i) % 4], y - WOB[(f + 1) % 4])], BLACK)
        dots(c, [(x + 1 + WOB[(f + i) % 4], y - 1 - WOB[(f + 1) % 4])], WHITE)


@skin("spikes", "Free Hugs")
def free_hugs(c, f, k):
    ex = [0, 1.6, 0.8][k]
    b = BOB[f] * 0.5
    c.fill(E(16, 36, 10, 2), "dirt", "ball")
    with c.shifted(0, b * 0.6):
        for s in (-1, 1):
            c.fill(C([(16 + s * 7, 24), (16 + s * 12, 23.6), (16 + s * 12.4, 14 - ex)], 3, 2.6), "green", d=3, bias=0.5)
            c.seg(16 + s * 12.4, 14 - ex, 16 + s * 12.2, 22, rp("green")[4 if s < 0 else 1])
    body = R(7.6, 5 + b - ex * 0.5, 16.8, 27, 8)
    c.fill(body, "green", "cyl", bias=0.5)
    for x in (10, 14, 18, 21):
        c.seg(x, 8 + b, x, 27, rp("green")[1 if x != 10 else 4])
    # needles all around
    nd = rp("bone")[4]
    pts = [(6, 11, -1, 0), (6, 16, -1, 0), (25, 11, 1, 0), (25, 16, 1, 0), (11, 4, -1, -1), (20, 4, 1, -1), (2, 18, -1, 0), (2, 13, -1, -1), (29, 18, 1, 0), (29, 13, 1, -1), (9, 8, -1, -1), (22, 8, 1, -1)]
    for x, y, dx, dy in pts:
        n = 2 if not k else 4
        dots(c, [(x + dx * i, y + dy * i) for i in range(n) if 0 < x + dx * i < 31], nd)
    for x, y in ((9, 22), (12, 11), (16, 9), (22, 23), (20, 11), (16, 24)):
        c.rect(x, y + b, 1, 2, nd)
    y = int(14 + b)
    pair(c, 10, 18, y, 4, 4, shut=f == 3 and not k)
    if k:
        c.fill(E(16, 22, 4, 2.4), [BLACK] * 5, "flat", ol=False)
        c.stamp(13, 20, ["t.t.t.", ".....", ".t.t.t"], {"t": TEETH})
    else:
        smile(c, 14, 20, 4)
        c.rect(9, 19, 2, 1, rp("pink")[3])
        c.rect(21, 19, 2, 1, rp("pink")[3])
    # flower he is proud of
    for i in range(5):
        a = i * 2 * math.pi / 5 - math.pi / 2
        c.fill(E(21 + 2.6 * math.cos(a), 5.4 + b + 2.3 * math.sin(a), 1.8), "pink", "ball", ol=True, bias=0.6)
    c.fill(E(21, 5.4 + b, 1.5), "honey", "ball", ol="in", bias=0.8)
    c.fill(P((6, 29), (26, 29), (23.6, 37), (8.4, 37)), "brick", "cyl", bias=0.4)
    c.fill(R(4.8, 27, 22.4, 3.4, 1), "brick", "cyl", bias=0.8)
    for x in (9, 14, 19):
        c.stamp(x, 32, ["z.z", ".z."], {"z": rp("sand")[4]})


@skin("thornvine", "Al Dente")
def al_dente(c, f, k):
    w = WOB[f] * 0.7
    e = [0, 1.8, 0.8][k]
    # fork standing at the back
    c.fill(L(26.4, 30, 25, 12, 0.9), "iron", d=1.2, bias=0.6)
    c.fill(R(22, 3, 6, 8.4, 1), "iron", "cyl", bias=0.6)
    for x in (23, 26):
        c.rect(x, 2, 1, 6, OUT)
    # rearing noodles
    for p, q in (([(9, 30), (3.6, 25), (6 + w, 18), (3.4 + w, 12 - e)], 0), ([(13, 31), (9.6, 24), (12, 20)], 0), ([(21, 31), (28, 27), (24 + w, 21), (28 + w, 17 - e)], 0), ([(18, 31), (21.6, 25), (19, 20)], 0)):
        c.fill(C(p, 1.8, 1.4), "honey", d=1.8, bias=0.5)
    # the meatball
    with c.shifted(w * 0.4, BOB[f] * 0.5):
        c.fill(E(16, 12.4, 9, 8.4), "brown", "ball", dither=0.16, bias=0.6)
        for x, y in ((9, 11), (12, 18), (20, 19), (23, 11), (16, 17)):
            c.fill(E(x, y, 1), "brown", "flat", ol=False, bias=-1)
        sauce = P((7.4, 10), (9, 5.4), (16, 3), (23, 5.4), (24.6, 10), (22.6, 9.6), (21.4, 12), (20, 8.6), (17, 8), (14, 8.6), (12.4, 11), (10.6, 8.6))
        c.fill(sauce, "red", d=3, bias=0.5)
        c.fill(P((15, 5), (17, 0.6), (20.6, 2), (18, 5)), "green", d=1.6, bias=0.8)
    x0 = int(round(w * 0.4))
    y = 10 + BOB[f] // 2
    pair(c, 11 + x0, 18 + x0, y, 3, 4, shut=f == 3 and not k)
    if k:
        c.fill(E(16, 17, 4.4, 2.6), "blood", "flat", bias=-2, rim=False)
        c.stamp(12, 15, ["t.tt.tt.", "t..t..t."], {"t": TEETH})
    else:
        c.stamp(12, 15, ["k......k", ".kktktk.", "..t.t..."], {"k": BLACK, "t": TEETH})
    # plate full of it
    c.fill(E(16, 29.6, 12, 5), "honey", "ball", bias=0.2)
    hn = rp("honey")
    for x0, y0, x1 in ((6, 28, 13), (12, 30, 20), (18, 27, 25), (8, 32, 15), (19, 31, 26)):
        c.path([(x0, y0 + 1), ((x0 + x1) / 2, y0 - 1), (x1, y0 + 1)], hn[1])
        c.path([(x0, y0), ((x0 + x1) / 2, y0 - 2), (x1, y0)], hn[4])
    for x, y in ((9.4, 27), (22.6, 29)):
        c.fill(E(x, y, 2.2, 1.4), "red", "ball", ol="in", bias=0.6)
    c.fill(E(16, 31, 13.6, 6.6) & S(lambda x, y: y > 31.4), "white", "ball", bias=0.2)
    c.fill(R(2, 30.4, 28, 2.6, 1.2), "white", "cyl", bias=0.6)
    for x in range(4, 28, 4):
        c.rect(x, 31, 2, 1, rp("blue")[2])
    c.fill(R(11, 36, 10, 1.6), "white", "cyl", bias=-0.4)


@skin("lantern", "Fishy Night Light")
def fishy_night_light(c, f, k):
    sx = WOB[f]
    c.fill(E(16, 36, 13, 2), "teal", "ball", bias=-0.6)
    # tail and body of the angler, mouth to the left
    c.fill(P((24, 26), (30, 20.6), (29, 28), (30, 34), (24, 31)), "blue", d=2, bias=0.2)
    c.fill(E(16.4, 28.4, 11.4, 8.4), "blue", "ball", dither=0.14, bias=0.2)
    c.fill(P((15, 21), (20, 17.4), (23, 23)), "blue", d=2, bias=0.6)
    mo = [4.4, 5.4, 5][k]
    c.fill(E(10.4, 30.6, 7.8, mo), "blood", "flat", bias=-2, ol="in", rim=False)
    c.fill(E(10.6, 33.4, 5.4, 2), "flesh", "ball", ol=False, bias=-0.2)
    for x, n in ((4, 3), (7, 4), (10, 3), (13, 4), (16, 2)):
        c.rect(x, 27 - (1 if k else 0), 2, n - 1, TEETH)
        c.rect(x, 26 + n - (1 if k else 0), 1, 1, TEETH)
    for x in (5, 9, 13):
        c.rect(x, 33, 1, 2, TEETH)
    c.fill(E(20.6, 25.6, 2.7), "white", "ball", ol="in", bias=0.4)
    if f == 3 and not k:
        c.fill(E(20.6, 25.6, 2.7), "blue", "ball", ol="in")
        c.rect(19, 26, 4, 1, BLACK)
    else:
        c.rect(19, 25, 2, 2, BLACK)
    c.fill(P((20, 30), (25, 29), (25, 34)), "teal", d=1.6, ol="in", bias=0.2)
    # rod and lure
    c.fill(C([(19, 21), (25.6, 14), (24, 4.6), (17, 2.8), (13, 5.6)], 1.5, 0.9), "blue", d=1.6, bias=0.8)
    with c.shifted(sx * 0.6, 0):
        c.fill(E(13, 13.4, 7.4, 7.2), "honey", "ball", bias=1.4 if not k else 2.2, dither=0.12)
        c.fill(E(12.6, 13.6, 4.8, 4.8), [WHITE] * 5, "flat", ol=False, rim=False)
        c.fill(R(10.4, 5, 5.2, 2.4, 1), "teal", "cyl", bias=0.6)
    x = int(math.floor(sx * 0.6 + 0.5))
    if f == 3 and not k:
        c.rect(10 + x, 13, 2, 1, BLACK)
        c.rect(14 + x, 13, 2, 1, BLACK)
    else:
        c.rect(10 + x, 11, 2, 4, BLACK)
        c.rect(14 + x, 11, 2, 4, BLACK)
    c.rect(12 + x, 16, 2, 1 + (k > 0), BLACK)
    for i, (bx, by) in enumerate(((28, 12), (3, 22), (29, 8))):
        dots(c, [(bx, by - (f + i) % 4), (bx, by - 1 - (f + i) % 4)][:1 + i % 2], rp("ice")[4])


# ---- more uncommons -------------------------------------------------------------------------

@skin("gatling", "Wrong Number")
def wrong_number(c, f, k):
    sh = (WOB[(k * 1) % 4] if k else 0)
    c.fill(P((8, 14), (24, 14), (29, 34), (3, 34)), "red", "cyl", bias=0.4)
    c.fill(R(2.6, 32, 26.8, 4.6, 1.8), "red", "hcyl", bias=0.2)
    for x in (6, 23):
        c.fill(R(x, 36, 3.6, 1.8), "char", "flat", bias=0.6)
    # the dial is the barrel cluster
    c.fill(E(16, 23.4, 9.8, 9.4), "brass", "ball", bias=0.4)
    c.fill(E(16, 23.4, 8.6, 8.2), "bone", "ball", ol="in", bias=0.7)
    a0 = (f + k * 1.5) * math.pi / 12
    for i in range(6):
        a = a0 + i * math.pi / 3
        x, y = 16 + 5.6 * math.cos(a), 23.4 + 5.4 * math.sin(a)
        c.flat(E(x, y, 1.9), BLACK)
        c.ldot(x + 1, y + 1.4, WHITE)
        if k and i % 2 == k % 2:
            burst(c, x, y, 3.6, 0.4, "ember", 5, a)
    c.fill(E(16, 23.4, 2.6), "red", "ball", ol="in", bias=0.6)
    # handset as a heavy brow over the gunner's eyes
    for x in (11, 21):
        c.fill(E(x, 11, 4, 4), "white", "ball")
        if f == 3 and not k:
            c.fill(E(x, 11, 4, 4), "red", "ball", ol=False)
            c.rect(x - 3, 12, 6, 1, BLACK)
        else:
            c.rect(x - 1 + (0 if k else WOB[f]), 10, 3, 4, BLACK)
            c.dot(x - 1 + (0 if k else WOB[f]), 10, WHITE)
    with c.shifted(0, -1.4 * (k == 1)):
        c.fill(C([(6, 8.4), (10, 5), (16, 4.2), (22, 5), (26, 8.4)], 2.2), "red", d=2.2, bias=0.6)
        for s in (-1, 1):
            c.fill(R(16 + s * 10.6 - 3, 6.6, 6, 4.4, 1.6), "red", "cyl", bias=0.4)
            c.fill(R(16 + s * 10.6 - 2.6, 10.6, 5.2, 1.6, 0.6), "brass", "cyl", ol="in", bias=0.4)
    # cord
    for i in range(6):
        c.rect(28 + i % 2, 14 + i * 3, 2, 2, rp("char")[3])
    if k:
        for x, y in ((3, 4), (2, 7), (28, 4), (29, 1)):
            dots(c, [(x, y)], rp("honey")[4])


@skin("sawblade", "Extra Slice")
def extra_slice(c, f, k):
    c.fill(E(16, 35.6, 11.6, 2.4), "stone", "ball", bias=-0.2)
    for x in (5.4, 26.6):
        c.fill(P((x - 2.6, 35.6), (x - 1.4, 17), (x + 1.4, 17), (x + 2.6, 35.6)), "iron", "cyl", bias=-0.3)
        c.fill(E(x, 18, 2.4), "iron", "ball", bias=0.4)
    cy = 16.4 + [0, -1.2, -0.6][k]
    a0 = (f + k * 1.5) * math.pi / 16
    n = 8
    # jagged crust, one slice is sticking out
    pts = []
    for i in range(16):
        a = a0 + i * math.pi / 8
        q = 12.9 if i % 2 == 0 else 11
        pts.append((16 + q * math.cos(a), cy + q * math.sin(a)))
    c.fill(P(*pts), "sand", "ball", bias=0.1)
    c.fill(E(16, cy, 9.8), LEMON, "ball", ol="in", bias=0.5)
    for i in range(n):
        a = a0 + (i + 0.5) * 2 * math.pi / n
        c.seg(16 + 5 * math.cos(a), cy + 5 * math.sin(a), 16 + 9.4 * math.cos(a), cy + 9.4 * math.sin(a), LEMON[1])
    for i in range(n):
        a = a0 + i * 2 * math.pi / n
        if i % 2 == 0:
            c.fill(E(16 + 7.4 * math.cos(a), cy + 7.4 * math.sin(a), 1.9), "red", "ball", ol="in", bias=0.4)
        else:
            c.fill(E(16 + 7.6 * math.cos(a), cy + 7.6 * math.sin(a), 0.9), "green", "flat", ol=False, bias=0.5)
    # olive eye
    c.fill(E(16, cy, 4.9), "green", "ball", bias=0.3)
    c.fill(E(16, cy, 3.5), "white", "ball", ol="in")
    if f == 3 and not k:
        c.fill(E(16, cy, 3.5), "green", "ball", ol="in")
        c.rect(13, cy, 6, 1, BLACK)
    else:
        c.flat(E(16 + WOB[f] * 0.8, cy, 1.5, 2), BLACK)
        c.dot(15 + WOB[f] * 0.8, cy - 1, WHITE)
    c.fill(R(3.4, 29, 25, 3.4, 1), "wood", "hcyl", bias=0.4)
    for x, l in ((9, 3 + f % 2), (14, 2), (21, 4 - f % 2)):
        c.fill(L(x, 29, x, 29 + l, 1.2, 1.4), "honey", "flat", ol="in", bias=1)
    if k:
        dots(c, [(4, 6), (6, 4), (3, 9), (28, 6), (26, 3), (29, 9)] if k == 1 else [(3, 5), (29, 5)], rp("red")[3])


@skin("blunderbuss", "Swan Song")
def swan_song(c, f, k):
    q = [0, 2, 1][k]
    b = q + BOB[f] * 0.5
    c.fill(P((5, 28), (27, 28), (28.4, 37), (3.6, 37)), "wood", "cyl", bias=0.5)
    c.fill(R(3, 35, 26, 2.6, 1), "wood", "hcyl", bias=-0.2)
    c.fill(R(4, 27, 24, 2.6, 0.8), "wood", "hcyl", bias=0.9)
    c.fill(E(16, 27.4, 10.4, 1.9), "char", "flat", bias=-0.2 + f % 2 * 0.4)
    c.fill(star(16, 32.6, 2.4), "gold", "flat", ol="in", bias=1)
    c.fill(C([(25, 32), (28.6, 31), (28.6, 28)], 1, 0.9), "iron", d=1.2, bias=0.6)
    with c.shifted(0, b):
        # petals of the horn
        for i in range(10):
            a = i * 2 * math.pi / 10 + 0.31
            c.fill(E(16 + 10 * math.cos(a), 15.4 + 8.6 * math.sin(a), 3.9, 3.7), "brass", "ball", bias=0.4 if i > 4 else -0.1)
        c.fill(E(16, 15.6, 11, 9.4), "brass", "ball", ol=False, bias=0.4)
        for i in range(10):
            a = i * 2 * math.pi / 10
            c.seg(16 + 8 * math.cos(a), 15.6 + 7 * math.sin(a), 16 + 11.6 * math.cos(a), 15.6 + 10 * math.sin(a), rp("brass")[1])
        c.fill(E(16, 17.4, 7.8, 6.4), "red", "ball", ol="in", bias=-0.4)
        c.fill(E(16, 17.8, 6.6, 5.2), "char", "flat", ol=False, bias=-2, rim=False)
        c.fill(E(16, 21.6, 4, 2) & E(16, 17.8, 6.6, 5.2), "flesh", "ball", ol=False)
    for x in (11, 14, 17, 20):
        c.stamp(x, int(12 + b) + (1 if x in (11, 20) else 0), ["tt", "tt", "t."], {"t": TEETH})
    for x in (9, 20):
        yy = int(7 + b)
        if f == 3 and not k:
            c.rect(x, yy + 2, 3, 1, BLACK)
        else:
            c.rect(x, yy, 3, 4, BLACK)
            c.dot(x + 1, yy + 1, WHITE)
    if k:
        burst(c, 16, 18 + q, [0, 11, 7][k], 0.55, "ember", 9)
        for i, (x, y) in enumerate(((1, 8), (27, 6), (27, 30), (2, 27))):
            if k == 1:
                note(c, x, y, rp("iron")[4])
    else:
        for i, (x, y) in enumerate(((1, 6), (28, 4))):
            if (f + i) % 2 == 0:
                note(c, x, y - f % 2 + 1, rp("honey")[4])


@skin("cryomortar", "Brain Freeze")
def brain_freeze(c, f, k):
    q = [0, 2, 0.8][k]
    c.fill(E(16, 36, 12, 2.2), "ice", "ball", bias=-0.4)
    # slush cup
    c.fill(P((5, 14 + q), (27, 14 + q), (23.6, 37), (8.4, 37)), "white", "cyl", bias=0.2)
    c.tint(P((4, 24), (28, 24), (27, 32), (5, 32)), "blue")
    c.seg(6, 24, 26, 24, rp("blue")[1])
    c.seg(7, 32, 25, 32, rp("blue")[1])
    c.stamp(12, 34, ["r.rr.r", ".r..r."], {"r": rp("red")[3]})
    # straw behind the slush
    c.fill(L(22.4, 12 + q, 26.4, 1.6 + q, 1.5), "red", d=1.4, bias=0.6)
    for y in (3, 6):
        c.rect(24, y + q, 3, 1, WHITE)
    mound = U(E(16, 12 + q, 11.6, 5), E(11, 8 + q, 5.6, 4.6), E(19, 7.6 + q, 6, 4.8), E(15, 5 + q, 4.6, 3.6))
    c.fill(mound, "ice", d=5, bias=0.4, dither=0.2)
    c.fill(E(16, 10.8 + q, 7.6, 3.8), "blue", "flat", ol="in", bias=-2, rim=False)
    t = int(7 + q)
    for x in (10, 13, 17, 20):
        c.stamp(x, t + (0 if x in (13, 17) else 1), ["tt", "t."], {"t": TEETH})
    for x in (12, 15, 18):
        c.stamp(x, t + 5, [".t", "tt"], {"t": TEETH})
    c.fill(R(3.6, 14 + q, 24.8, 3, 1.4), "ice", "cyl", bias=0.8)
    for x, n in ((6, 4), (12, 3), (25, 5), (20, 3)):
        c.fill(L(x, 17 + q, x, 17 + q + n + (f + x) % 2, 1.1, 1.3), "ice", "flat", ol="in", bias=1)
    y = int(19 + q * 0.5)
    if f == 3 and not k:
        pair(c, 9, 19, y + 1, 4, 4, shut=True)
    else:
        # headache spirals turned eyes
        pair(c, 9, 19, y + 1, 4, 4, angry=True, lid="stone")
    c.stamp(13, y + 6, [".k.k.k", "k.k.k."], {"k": BLACK})
    if k == 1:
        burst(c, 16, 8, 8, 0.4, "ice", 8)
    elif k == 2:
        for x, yy, r in ((12, 7, 3), (19, 5, 3.6), (16, 9, 3)):
            puff(c, x, yy, r, "snow")
    else:
        dots(c, [(5 + WOB[f], 8 - f), (28, 9 + f), (9, 3 + (f + 2) % 4)], WHITE)


@skin("leech", "Sucker 3000")
def sucker(c, f, k):
    w = WOB[f]
    m = [0, 1.2, 0.6][k]
    top = [8.6, 7, 7.8][k]
    # ribbed hose rearing up behind the canister
    hose = [(9, 30), (4.6, 24), (8, 18.4), (14 + w * 0.5, 17.6), (16 + w, top + 4)]
    c.fill(C(hose, 2.8, 3.4), "stone", d=3, bias=0.5)
    for (x, y), (dx, dy) in (((5.4, 26), (-0.9, 0.4)), ((5.4, 22.6), (-1, -0.2)), ((7.8, 19.6), (-0.7, -0.7)), ((11.4, 18), (-0.2, -1)), ((15 + w * 0.6, 15.8), (-1, 0.4))):
        c.seg(x - dx * 2.6, y - dy * 2.6, x + dx * 2.6, y + dy * 2.6, rp("stone")[1])
    # canister
    for x in (9, 25):
        c.fill(E(x, 35, 3), "char", "ball", bias=0.6)
    c.fill(E(17.4, 29, 12.4, 7.2), "red", "ball", bias=0.4)
    c.fill(R(5.4, 31.6, 24, 2.2), "iron", "cyl", ol="in", bias=0.8)
    c.fill(R(20, 21, 7.4, 2.8, 1.2), "iron", "hcyl", bias=0.6)
    c.fill(E(25, 26.6, 1.5), "toxic" if f % 2 or k else "leaf", "ball", ol="in", bias=0.8)
    # nozzle, all gums
    with c.shifted(w, 0):
        c.fill(R(12, top + 5, 8, 5, 1), "iron", "cyl", bias=0.4)
        c.fill(E(16, top + 2.4, 9 + m * 0.5, 6.8 + m), "iron", "ball", bias=0.5)
        c.fill(E(16, top + 2.8, 7.2 + m * 0.5, 5.2 + m), "flesh", "flat", ol="in", bias=0.2, rim=False)
        c.fill(E(16, top + 3, 5.8 + m * 0.5, 4 + m), "blood", "flat", ol="in", bias=-2, rim=False)
        for i in range(10):
            a = i * math.pi / 5 + 0.3
            c.ldot(16 + 5 * math.cos(a), top + 3 + (3.2 + m) * math.sin(a), TEETH)
    pair(c, 13, 19, 25, 3, 4, shut=f == 3 and not k)
    c.rect(16, 30, 2, 1, BLACK)
    # somebody's sock
    if not k:
        c.fill(C([(25 + w, 14 + f), (27 + w, 16 + f), (28 + w, 15.4 + f)], 1.5), "teal", d=1.2, bias=0.8)
        c.dot(25 + w, 13 + f, rp("red")[3])
    else:
        dots(c, [(8, 6), (24, 4), (27, 12), (5, 13)] if k == 1 else [(6, 9), (26, 8)], rp("blood")[3])
        dots(c, [(4, 4), (28, 7), (5, 9)], rp("cloth")[4])


@skin("totem", "Cat Tower")
def cat_tower(c, f, k):
    plinth(c, 11, 34, "wood", 2)
    y0 = -1 if k == 1 else 0

    def cat(x, y, rx, ry, r, b=0.0):
        for s in (-1, 1):
            c.fill(P((x + s * rx * 0.3, y - ry * 0.8), (x + s * rx * 0.86, y - ry - 3), (x + s * rx, y - ry * 0.2)), r, d=2, bias=0.4 + b)
            c.fill(P((x + s * rx * 0.55, y - ry * 0.8), (x + s * rx * 0.8, y - ry - 1.2), (x + s * rx * 0.86, y - ry * 0.5)), "pink", "flat", ol=False)
        c.fill(E(x, y, rx, ry), r, "ball", bias=b, dither=0.12)

    def whiskers(y, col):
        for s in (-1, 1):
            c.seg(16 + s * 7, y, 16 + s * 10, y - 1, col)
            c.seg(16 + s * 7, y + 2, 16 + s * 10, y + 2, col)
    # tails
    c.fill(C([(24, 33), (28.4, 31), (28, 25 + WOB[f]), (26.6, 24)], 1.8, 1.2), "ember", d=1.8, bias=-0.6)
    c.fill(C([(8, 22), (3.4, 21), (4, 15 - WOB[f])], 1.6, 1.1), "char", d=1.6, bias=1)
    cat(16, 30.6, 9.8, 5.8, "ember", -0.7)
    for x in (12, 16, 20):
        c.rect(x, 25, 1, 2, rp("ember")[0])
    cat(16, 20.6, 8.6, 5.2, "char", 0.8)
    c.fill(E(16, 23, 4, 2.2), "white", "ball", ol=False)
    cat(16, 10.6 + y0, 8.4, 6, "white", 0)
    c.tint(E(21, 7 + y0, 4, 3.6), "ember")
    # bottom cat: asleep, middle one judging, top one screaming
    pair(c, 11, 18, 29, 3, 3, shut=True)
    c.stamp(14, 32, ["kppk", ".kk."], {"k": BLACK, "p": rp("pink")[3]})
    g = rp("honey")
    for x in (11, 18):
        if f == 3 and not k:
            c.rect(x, 20, 3, 1, g[3])
        else:
            c.rect(x, 18, 3, 3, g[3])
            c.rect(x + 1, 18, 1, 3, BLACK)
    c.stamp(14, 21, [".pp.", "k..k", ".kk."], {"k": BLACK, "p": rp("pink")[3]})
    for x in (10, 19):
        c.rect(x, 8 + y0, 3, 4, BLACK)
        if f == 1 and not k:
            c.rect(x, 8, 3, 2, rp("white")[2])
        c.dot(x + 1, 9 + y0, rp("toxic")[4] if not k else rp("ember")[4])
        c.dot(x + 1, 10 + y0, rp("toxic")[3] if not k else rp("ember")[3])
    c.rect(15, 11 + y0, 2, 1, rp("pink")[3])
    if k:
        c.fill(E(16, 14, 3.4, 2.4), "blood", "flat", ol=False, bias=-2, rim=False)
        c.rect(14, 12, 1, 1, TEETH)
        c.rect(17, 12, 1, 1, TEETH)
        r = [0, 6, 9][k]
        for s in (-1, 1):
            for d in (0, 3):
                dots(c, [(16 + s * (r + d - 0.6), 11.4), (16 + s * (r + d), 13), (16 + s * (r + d), 14), (16 + s * (r + d - 0.6), 15.6)], rp("ember")[3 + (d > 0) * -1])
    else:
        c.stamp(13, 13, ["k.kk.k", ".k..k."], {"k": BLACK})
        whiskers(12, rp("stone")[2])


# ---- more rares -----------------------------------------------------------------------------

@skin("railgun", "Booster Shot")
def booster_shot(c, f, k):
    c.fill(R(5, 32, 22, 5.4, 2), "iron", "hcyl", bias=0.4)
    c.fill(R(13, 28, 6, 6), "iron", "cyl", bias=0.4)
    gl = [0, 1, 2, 1][f] if not k else 3
    # needle
    tip = [0, -0, 0][k]
    c.fill(R(14.8, 1.6 + tip, 2.4, 8), "iron", "cyl", bias=1.2)
    c.fill(P((10.6, 12), (12.6, 7.6), (19.4, 7.6), (21.4, 12)), "teal", "cyl", bias=0.6)
    # glass barrel with the good stuff
    c.fill(R(7.4, 10.4, 17.2, 18, 2), "snow", "cyl", bias=-0.2)
    lv = [15, 14, 14, 15][f] if not k else [0, 20, 23][k]
    c.fill(R(9.6, lv, 12.8, 27 - lv + 0.4), "toxic", "cyl", ol=False, bias=0.2 + gl * 0.3)
    c.rect(10, lv, 12, 1, rp("toxic")[4])
    for i, (x, y) in enumerate(((12, 24), (19, 25), (16, 21), (21, 22))):
        yy = y - (f + i) % 4
        if yy > lv:
            c.dot(x, yy, rp("toxic")[4])
    for y in (13, 16, 19, 22, 25):
        c.rect(21 if y % 2 else 22, y, 4 if y % 2 else 2, 1, rp("iron")[0])
    c.rect(9, 12, 1, 14, WHITE)
    c.fill(R(5.4, 27, 21.2, 3, 1), "teal", "cyl", bias=0.6)
    # plaster
    c.fill(L(5.6, 21.6, 10.4, 17.6, 2), "sand", d=1.6, bias=0.6)
    c.dot(8, 19, rp("sand")[1])
    c.dot(7, 20, rp("sand")[1])
    if f == 3 and not k:
        pair(c, 12, 18, 18, 3, 4, shut=True)
    else:
        pair(c, 12, 18, 18, 3, 4)
    c.stamp(13, 23, ["kttttk", ".kkkk."], {"k": BLACK, "t": TEETH}) if not k else c.rect(14, 23, 4, 3, BLACK)
    for x in (7, 24):
        c.rect(x, 34, 2, 1, rp("ember")[3] if f % 2 else rp("red")[2])
    if not k:
        c.fill(E(16, 3 + f, 1.2, 1.5), "toxic", "flat", ol="in", bias=1.2) if f < 3 else None
    else:
        def beam():
            w = [0, 3, 1.4][k]
            c.fill(R(16 - w, 1, 2 * w, 12), [rp("toxic")[3]] * 5, "flat", ol=False, rim=False)
            c.fill(R(16 - w * 0.5, 1, w, 12), [WHITE] * 5, "flat", ol=False, rim=False)
        c.post.append(beam)
        burst(c, 16, 8, [0, 7, 4][k], 0.3, "toxic", 6)


@skin("prism", "Shotgun Wedding")
def shotgun_wedding(c, f, k):
    # velvet box
    c.fill(P((4.6, 30), (27.4, 30), (26, 37.4), (6, 37.4)), "crimson", "cyl", bias=0.6)
    c.fill(R(4, 28.6, 24, 3, 1), "crimson", "hcyl", bias=1)
    c.fill(heart(16, 34, 2), "gold", "flat", ol="in", bias=0.8)
    ring = E(16, 26, 8.4, 8) - E(16, 26, 5.6, 5.4)
    c.fill(ring & S(lambda x, y: y < 30), "gold", d=1.6, bias=0.5)
    b = BOB[f]
    with c.shifted(0, b):
        # brilliant cut, point down like a good threat
        tl, tr, l, r, p = (8.4, 3), (23.6, 3), (3, 10), (29, 10), (16, 25.4)
        c.fill(P(tl, tr, r, p, l), "ice", "flat", rim=False)
        c.fill(P(tl, (12, 10), l), "ice", "flat", ol=False, bias=2, rim=False)
        c.fill(P(tl, (16, 3), (12, 10)), "ice", "flat", ol=False, bias=1, rim=False)
        c.fill(P((16, 3), (20, 10), (12, 10)), "white", "flat", ol=False, bias=1.4, rim=False)
        c.fill(P((16, 3), tr, (20, 10)), "pink", "flat", ol=False, bias=1, rim=False)
        c.fill(P(tr, r, (20, 10)), "lilac", "flat", ol=False, bias=0.4, rim=False)
        c.fill(P(l, (12, 10), p), "ice", "flat", ol=False, bias=1, rim=False)
        c.fill(P((12, 10), (20, 10), p), "ice", "flat", ol=False, bias=2, rim=False)
        for i, col in enumerate(("honey", "pink", "purple")):
            c.fill(P((20 + i * 3, 10), (23 + i * 3, 10), p), col, "flat", ol=False, bias=0.8 - i * 0.3, rim=False)
        c.seg(3, 10, 28, 10, WHITE)
        for s in (-1, 1):
            c.fill(C([(16 + s * 3, 26), (16 + s * 7, 22.4), (16 + s * 8, 17.6)], 1.4, 0.9), "gold", d=1.4, bias=0.8)
    y = int(b)
    pair(c, 11, 18, 12 + y, 3, 4, shut=f == 3 and not k)
    if k:
        c.rect(14, 18 + y, 4, 2, BLACK)
        burst(c, 16, 7, [0, 7, 4][k], 0.3, "white", 8, 0)
    else:
        smile(c, 15, 17 + y, 2)
    for i, (x, yy) in enumerate(((4, 5), (27, 4), (28, 19), (4, 19))):
        if (i + f) % 4 < 2:
            sparkle(c, x, yy, [rp("ice")[4], rp("pink")[4], rp("honey")[4], WHITE][i])


@skin("stormcloud", "Cotton Candy Fury")
def cotton_candy(c, f, k):
    # striped paper cone in a bucket of sugar
    c.fill(E(16, 36, 10, 2.2), "lilac", "ball", bias=0.4)
    cone = P((10.4, 19), (21.6, 19), (17.6, 36), (14.4, 36))
    c.fill(cone, "white", "cyl", bias=0.3)
    stripes(c, cone, 6, 3, "red", 0.5)
    x = WOB[f] * 0.6
    with c.shifted(x, 0):
        cl = U(E(7.6, 15, 5.6, 5), E(11, 8.6, 6, 5.6), E(19, 7, 6.6, 5), E(24.6, 11, 5, 5), E(23.6, 17, 5, 4.4), E(15, 16, 9, 5.4))
        c.fill(cl, "pink" if k != 1 else "white", d=6, bias=0.9, dither=0.16)
        c.tint(cl & U(E(8, 20, 8, 5), E(19, 21, 9, 4.6)), "blue" if k != 1 else "pink")
        pk = rp("pink")
        for pts in (((6, 12), (9, 10), (12, 11)), ((15, 4), (19, 4), (22, 6)), ((23, 9), (26, 11), (26, 14))):
            c.path(pts, pk[4])
        for pts in (((5, 16), (8, 18), (11, 17)), ((20, 17), (23, 18), (26, 16))):
            c.path(pts, pk[1])
    ex = int(math.floor(x + 0.5))
    grump(c, 10 + ex, 10, -1, f == 3 and not k, "pink")
    grump(c, 18 + ex, 10, 1, f == 3 and not k, "pink")
    if k:
        c.rect(13 + ex, 15, 6, 3, BLACK)
        c.rect(14 + ex, 15, 4, 1, TEETH)
        bolt(c, [(8, 19), (5, 25), (9, 26), (5, 34)] if k == 1 else [(24, 18), (28, 24), (23, 26), (27, 34)], "pink", 1.3)
        bolt(c, [(24, 20), (22, 24), (26, 26)] if k == 1 else [(8, 20), (10, 24), (6, 26)], "pink", 0.8)
    else:
        c.stamp(13 + ex, 15, [".kkkk.", "k....k"], {"k": BLACK})
        for i, (rx, ry) in enumerate(((5, 22), (9, 26), (23, 24), (27, 21), (25, 30), (7, 31))):
            yy = ry + (f * 2 + i) % 4
            dots(c, [(rx, yy), (rx + i % 2, yy + 1 - i % 2)], rp(("honey", "teal", "red")[i % 3])[3])


@skin("beehive", "Disco Fever")
def disco_fever(c, f, k):
    # light-up floor
    c.fill(P((5, 31), (27, 31), (30, 37.4), (2, 37.4)), "void", "hcyl", bias=0.6)
    for j in range(2):
        for i in range(5):
            r = ("pink", "honey", "teal", "purple")[(i + j * 2 + f + k) % 4]
            c.rect(5 + i * 5 - j * 1 + (i > 2) * j, 32 + j * 3, 3, 2, rp(r)[3 if (i + j + f) % 2 else 2])
    c.fill(R(15, 1.6, 2, 5), "iron", "cyl", bias=0.6)
    c.fill(R(13, 3.4, 6, 2.6, 1), "gold", "cyl", bias=0.8)
    cy = 18 + BOB[f] * 0.4
    c.fill(E(16, cy, 12.2, 12.4), "iron", "ball", bias=0.4)
    # mirror tiles: rows of latitude, each with its own glint
    ir, tint = rp("iron"), [rp(n) for n in ("pink", "honey", "teal", "ice")]
    for y in range(int(cy - 12), int(cy + 12)):
        for x in range(4, 28):
            if c.get(x, y) not in ir:
                continue
            v = ((y + 0.5 - cy) / 12.4)
            u = (x + 0.5 - 16) / (12.2 * math.sqrt(max(0.05, 1 - v * v)))
            col, row = int((math.asin(max(-1, min(1, u))) / math.pi + 0.5) * 9 + 0.01), (y - int(cy - 12)) // 3
            if (y - int(cy - 12)) % 3 == 2:
                c.dot(x, y, ir[0 if u > 0.2 or v > 0.3 else 1])
                continue
            h = (col * 7 + row * 5 + (f + k) * 3) % 11
            if h < 4 and abs(u) < 0.94:
                c.dot(x, y, tint[h][4 if u < 0 and v < 0.2 else 3 if v < 0.5 else 2])
            elif h == 5:
                c.dot(x, y, WHITE if u < 0.4 else ir[3])
    c.fill(E(16, cy + 4, 6, 4.8), "iron", "flat", bias=-1)
    c.fill(E(16, cy + 4.2, 5, 4), "char", "flat", ol=False, bias=-2, rim=False)
    y = int(cy + 2)
    if f == 3 and not k:
        c.rect(12, y + 2, 3, 1, rp("honey")[3])
        c.rect(17, y + 2, 3, 1, rp("honey")[3])
    else:
        for x in (12, 17):
            c.rect(x, y, 3, 4, WHITE)
            c.rect(x + 1, y + 1, 2, 2, BLACK)
    bees = [((5, 6), (26, 5), (27, 27)), ((4, 8), (27, 7), (26, 25)), ((5, 10), (25, 9), (28, 24)), ((6, 8), (24, 7), (28, 26))][f]
    if k:
        bees = [((3, 8), (28, 5), (28, 14), (4, 25), (10, 4)), ((2, 4), (29, 2), (29, 10), (2, 22), (7, 2))][k - 1]
    for i, (x, yy) in enumerate(bees):
        bee(c, x, yy, (i + f) % 2)
    for i, (x, yy) in enumerate(((9, 11), (22, 14), (12, 28))):
        if (i + f) % 3 == 0:
            sparkle(c, x, yy, WHITE, 2)


@skin("vault", "This Little Piggy")
def piggy(c, f, k):
    c.fill(E(16, 36, 13.4, 2.4), "gold", "ball", dither=0.2)
    for x in (7, 21):
        c.fill(R(x, 31, 5, 6.4, 1.4), "pink", "cyl", bias=-0.2)
    b = BOB[f] * 0.6
    with c.shifted(0, b):
        for s in (-1, 1):
            c.fill(P((16 + s * 5, 9), (16 + s * 12.4, 4.6), (16 + s * 12, 13)), "pink", d=2, bias=0.2)
            c.fill(P((16 + s * 7, 9.4), (16 + s * 11, 6.8), (16 + s * 10.8, 12)), "pink", "flat", ol=False, bias=-1)
        c.fill(E(16, 20.6, 13, 13.2), "pink", "ball", bias=0.6)
        # coin slot with a coin that regrets it
        c.fill(E(16, 4.6 - (f in (1, 2)) * 0.8, 3.4, 3.4), "gold", "ball", bias=0.8)
        c.rect(15, 3 - (f in (1, 2)) + b, 2, 3, rp("gold")[1])
        c.fill(R(11, 7, 10, 2, 0.8), "char", "flat", bias=-1)
        # crack, plaster and cracks
        c.path([(21, 9), (23, 11.6), (21.6, 13), (24.4, 15)], rp("pink")[0])
        c.path([(23, 11.6), (25.6, 11)], rp("pink")[0])
    y = int(14 + b)
    for x in (9, 19):
        c.rect(x, y, 4, 5, BLACK)
        if f != 3:
            c.rect(x + 1 + (f == 1), y + 1, 2, 3, rp("purple")[3])
            c.dot(x + 1 + (f == 1), y + 1, rp("purple")[4])
        else:
            c.rect(x, y, 4, 3, rp("pink")[2])
    with c.shifted(0, b):
        c.fill(E(16, 22, 5.2, 3.6), "flesh", "ball", bias=0.8)
        for x in (13.6, 18.4):
            c.flat(E(x, 22, 1, 1.6), rp("blood")[0])
        c.fill(E(16, 28.6, 5.6, 2.6 + BOB[f] * 0.3), [BLACK] * 5, "flat", ol=False, rim=False)
        c.fill(C([(17, 29), (19.6, 31), (18.6, 34), (20 + WOB[f], 36)], 1.9, 1.4), "red", d=1.8, ol="in", bias=0.6)
    c.stamp(11, int(26 + b), ["t.tt.ttt.t", ".........."], {"t": rp("gold")[3]})
    for x, yy in ((4, 34.6), (8, 36.4), (12, 36.6), (25, 35.4), (28, 35), (22, 37)):
        c.fill(E(x, yy, 2, 1.5), "gold", "ball", ol="in", bias=0.8)
    i = ((6, 34), (26, 34), (11, 35), (8, 11))[f]
    sparkle(c, *i, WHITE)


# ---- epics ----------------------------------------------------------------------------------

@skin("dragonhead", "Spicy Rooster")
def spicy_rooster(c, f, k):
    # a bottle of hot sauce for a neck
    plinth(c, 11, 34, "brick", 2)
    c.fill(P((9.4, 22), (22.6, 22), (25, 34), (7, 34)), "white", "cyl", bias=0.2)
    for x in (9, 13, 18, 22):
        c.fill(P((x - 2.4, 26), (x + 2.4, 26), (x, 31.4)), "white", d=1.6, ol="in", bias=0.2)
    c.fill(R(7, 31, 18, 3, 1), "red", "cyl", bias=0.6)
    for x in (10, 15, 20):
        c.rect(x, 32, 2, 1, rp("honey")[4])
    j = [0, 4, 3][k]
    b = BOB[f] * 0.6 - (1 if k else 0)
    with c.shifted(0, b):
        # comb
        for x, y, r in ((9.4, 5.6, 2.8), (13.4, 3.8, 3), (18, 3.6, 3), (22.4, 5.4, 2.8)):
            c.fill(E(x, y, r, r * 1.1), "red", "ball", bias=0.6)
        for s in (-1, 1):
            c.fill(P((16 + s * 8, 13), (16 + s * 13.8, 10 + (f % 2)), (16 + s * 12, 14), (16 + s * 14, 17), (16 + s * 11, 18), (16 + s * 8, 20)), "white", d=2, bias=0.1)
        c.fill(E(16, 13, 9.6, 8.6), "white", "ball", bias=0.2, dither=0.1)
        for s in (-1, 1):
            c.fill(E(16 + s * 5.4, 12, 4.4, 4.6), "red", "ball", ol=False, bias=0.4)
        # wattles
        for s in (-1, 1):
            c.fill(E(16 + s * 3, 24 + j * 0.9, 2.4, 3.8), "red", "ball", bias=0.4)
        if k:
            c.fill(E(16, 20 + j * 0.7, 6, 5), "blood", "flat", bias=-1, rim=False)
            c.fill(E(16, 21 + j * 0.6, 4.4, 3.6), "ember", "flat", ol=False, bias=1.2, rim=False)
            c.fill(P((10, 20 + j), (22, 20 + j), (16, 25 + j)), "honey", d=2, bias=-0.6)
        c.fill(P((8.6, 17.4), (16, 11.4), (23.4, 17.4), (19.4, 20), (16, 24 if not k else 20), (12.6, 20)), "honey", d=3, bias=0.5)
        for s in (-1, 1):
            c.flat(E(16 + s * 2.4, 16, 0.9, 0.8), rp("honey")[0])
    y = int(math.floor(9 + b))
    for x, i in ((9, 1), (19, -1)):
        if f == 3 and not k:
            c.rect(x, y + 2, 4, 1, BLACK)
        else:
            c.rect(x, y, 4, 4, WHITE)
            c.rect(x + (1 if i > 0 else 1), y + 1, 2, 2, BLACK)
            c.seg(x - 1, y - 2 + (i < 0) * 2, x + 4, y - (i < 0) * 2, rp("red")[0])
    if k:
        def fire():
            w = [0, 10, 13][k]
            for q, n in ((1, 2), (0.7, 3), (0.4, 4)):
                c.flat(P((16 - 3 * q, 21), (16 + 3 * q, 21), (16 + w * q, 36), (16 + w * q * 0.5, 34), (16 + w * q * 0.2, 38), (16 - w * q * 0.3, 35), (16 - w * q * 0.6, 38), (16 - w * q, 35)), rp("ember")[n])
        c.post.append(fire)
    else:
        c.seg(10, int(18 + b), 21, int(18 + b), rp("honey")[0])
        q = f % 4
        for s in (-1, 1):
            c.post.append(lambda s=s, q=q: c.flat(E(16 + s * (4 + q * 2.4), 15 - q * 3.4 + 0.5, 0.9 + q * 0.3), rp("cloth")[4 - (q > 1)]))


@skin("timespire", "Cuckoo!")
def cuckoo(c, f, k):
    plinth(c, 10, 34, "stone", 2)
    # pine cone weights and the pendulum
    for x, y in ((8, 31 - f % 2), (24, 30 + f % 2)):
        c.rect(x, 25, 1, 5, rp("gold")[2])
        c.fill(E(x + 0.5, y + 1, 2, 3), "brown", "ball", bias=0.6)
    c.fill(R(11.6, 24, 8.8, 11, 1), "brown", "cyl", bias=0.2)
    c.seg(16, 25, 16 + WOB[f] * 2, 30, rp("gold")[3])
    c.fill(E(16 + WOB[f] * 2, 31, 2.2), "gold", "ball", ol="in", bias=0.8)
    c.fill(R(6.4, 9, 19.2, 18, 1), "wood", "cyl", bias=0.3)
    # leaves on the gable
    c.fill(P((16, 0.8), (29.4, 11.6), (27, 14), (16, 6.4), (5, 14), (2.6, 11.6)), "brown", d=3, bias=0.8)
    for x, y in ((6, 10), (10, 6.6), (22, 6.6), (26, 10)):
        c.fill(E(x, y, 2.2, 1.6), "leaf", "ball", ol="in", bias=0.5)
    # dial, same worried face
    c.fill(E(16, 18.4, 8, 7.8), "gold", "ball", bias=0.3)
    c.fill(E(16, 18.4, 6.6, 6.4), "bone", "ball", ol="in", bias=1 if not k else 1.8)
    br = rp("gold")[1]
    for a in range(4):
        c.ldot(16 + 5.4 * math.cos(a * math.pi / 2), 18.4 + 5.2 * math.sin(a * math.pi / 2), br)
    pair(c, 12, 18, 15, 2, 3, shut=f == 3 and not k)
    a = [-2.1, -1.8, -1.35, -1.0][f] - (k * 1.9)
    ir = rp("iron")[0]
    c.seg(16, 20, 16 + 4.6 * math.cos(a), 20 + 3.8 * math.sin(a), ir)
    c.seg(16, 20, 19, 22, ir)
    c.rect(15, 19, 2, 2, rp("red")[2])
    # hatch: the bird comes out to announce the rewind
    c.fill(R(12.6, 5, 6.8, 5.4, 1), "char", "flat", ol="in", bias=-2, rim=False)
    if k:
        c.fill(E(16, 6 - (k == 1), 4, 3.8), "honey", "ball", bias=0.6)
        c.fill(P((14, 6), (18, 6), (16, 10.4)), "ember", d=1.2, bias=0.2)
        c.rect(13, 4, 2, 2, BLACK)
        c.rect(17, 4, 2, 2, BLACK)
        for s in (-1, 1):
            c.fill(P((16 + s * 3, 5), (16 + s * 8, 2.4), (16 + s * 6, 8)), "honey", d=1.4, bias=0.2)
    else:
        g = rp("honey")
        if f != 3:
            c.rect(14, 7, 1, 2, g[4])
            c.rect(17, 7, 1, 2, g[4])
    n = 7
    for i in range(n):
        u = (f + k * 2) * math.pi / 14 * (-1 if k else 1) + i * 2 * math.pi / n
        x, y = 16 + 13 * math.cos(u), 25 + 3.4 * math.sin(u)
        if math.sin(u) > -0.2:
            r = rp("ghost" if not k else "honey")
            dots(c, [(x, y), (x + 1, y)], r[4])
            dots(c, [(x, y + 1)], r[3])
    if k:
        r = [0, 12, 13.6][k]
        dots(c, [(16 + r * math.cos(t * 0.3), 17 + r * math.sin(t * 0.3)) for t in range(21) if t % 4 != 3], rp("ghost")[4])


@skin("reaper", "Scare Tactics")
def scare_tactics(c, f, k):
    c.fill(E(16, 36, 13, 2.4), "dirt", "ball")
    for x, y in ((6, 34), (25, 35), (11, 36)):
        c.fill(P((x - 1.4, y + 1), (x, y - 4), (x + 1.4, y + 1)), "leaf", d=1.2, bias=0.4)
    b = BOB[f] * 0.6
    st = rp("sand")
    if k != 1:
        c.fill(L(26.4, 34, 24.4, 5, 0.9), "wood", d=1.4, bias=0.6)
        c.fill(P((25.8, 3.2), (17, 1.8), (9, 4.8), (5.2, 10.6), (12, 7.2), (19, 6.4), (25.8, 7.4)), "iron", d=2, bias=0.9)
    # post, arms out, plaid shirt
    c.fill(R(14.4, 28, 3.2, 8), "wood", "cyl", bias=0.2)
    arm = [22.6, 19, 22][k]
    c.fill(L(10, 21, 3.6, arm, 2.5, 2.2), "red", d=2.2, bias=0.2)
    c.fill(L(22, 21, 26, 22, 2.4, 2.2), "red", d=2.2, bias=0)
    for s, x, y in ((-1, 3, arm), (1, 26, 22)):
        for d in (-1, 0.4, 1.6):
            c.seg(x, y + d, x + s * 2.4 * (1 if s < 0 else 0.8), y + d * 2, st[4])
    shirt = P((10, 18), (22, 18), (23.4, 31), (8.6, 31))
    c.fill(shirt, "red", "cyl", bias=0.4)
    for x in (11, 15, 20):
        c.seg(x, 20, x, 30, rp("red")[0])
    for y in (22, 26):
        c.rect(9, y, 14, 1, rp("red")[0])
    c.fill(R(11.6, 24, 4, 4.4), "blue", "flat", ol="in", bias=0.6)
    for x in range(9, 24, 2):
        c.seg(x, 31, x + (x - 16) * 0.12, 33 + x % 3, st[3 + (x // 2) % 2])
    with c.shifted(0, b):
        c.fill(E(16, 13.4, 7.6, 7), "sand", "ball", bias=0.3, dither=0.16)
        c.fill(P((10, 18.6), (22, 18.6), (19.6, 21), (12.4, 21)), "wood", "cyl", bias=-0.2)
        # straw hat
        c.fill(P((10, 9), (11.6, 2), (20, 1.6), (22, 9)), "honey", "cyl", bias=-0.2)
        c.fill(E(16, 9, 12.6, 2.6), "honey", "hcyl", bias=0.4)
        c.fill(P((10.4, 6), (21.6, 6), (22, 8), (10.2, 8)), "red", "cyl", ol=False, bias=-0.4)
    y = int(12 + b)
    g = rp("soul")
    for x in (11, 18):
        c.rect(x, y, 4, 4, BLACK)
        if f != 3 or k:
            c.rect(x + 1, y + 1, 2, 2, g[3])
            c.dot(x + 1, y + 1, g[4])
    c.stamp(11, y + 5, ["k.k.k.k.k", ".kkkkkkk.", "k.k.k.k.k"], {"k": st[0]})
    for x0 in (9, 22):
        c.rect(x0, int(10 + b), 1, 4, st[4])
    # the crow was not impressed
    c.fill(E(5.4, arm - 5, 2.6, 2.2), "void", "ball", bias=0.8)
    c.rect(4, arm - 6, 1, 1, WHITE)
    c.rect(2, arm - 5, 2, 1, rp("honey")[3])
    if k == 1:
        c.fill(L(26, 20, 12, 30, 0.9), "wood", d=1.4, bias=0.6)
        c.fill(P((13.4, 27), (3, 22), (2.4, 30), (6, 36), (6, 30), (12, 32)), "iron", d=2, bias=1)
        dots(c, [(27 - i * 0.9, 8 + (i - 8) ** 2 * 0.06) for i in range(26)], rp("soul")[4])
        dots(c, [(27 - i * 0.9, 9 + (i - 8) ** 2 * 0.06) for i in range(26)], rp("soul")[3])
    else:
        x, yy = [(3, 30), (4, 27), (3, 25), (2, 28)][f]
        dots(c, [(x, yy), (x + 1, yy), (x, yy + 1), (x + 1, yy + 1)], rp("ghost")[4])
        dots(c, [(x, yy + 2), (x + 1, yy + 3)], rp("ghost")[3])


@skin("gravwell", "Donut Disturb")
def donut(c, f, k):
    # napkin dispenser of a stand
    c.fill(E(16, 35.6, 11.6, 2.6), "white", "ball", bias=-0.2)
    c.fill(R(13.6, 27, 4.8, 8), "white", "cyl")
    for s in (-1, 1):
        c.fill(C([(16 + s * 2, 34), (16 + s * 10, 33), (16 + s * 13, 28), (16 + s * 10.4, 22)], 1.9, 0.9), "teal", d=1.8, bias=0.4)
    cy = 15 + BOB[f] * 0.6
    c.fill(E(16, cy, 12.8, 12), "sand", "ball", bias=0.1)
    # icing with a wavy edge that turns around the hole
    ph = (f + k * 1.4) * math.pi / 8

    def ice(x, y):
        dx, dy = x - 16, (y - cy) * 1.07
        a = math.atan2(dy, dx)
        return math.hypot(dx, dy) < 10.9 + 0.9 * math.sin(a * 6 + ph * 2)
    c.fill(S(ice), "pink", "ball", ol="in", bias=0.8)
    q = [5.2, 6.8, 6][k]
    for i in range(14):
        u, d = i * 2.4 + ph, 7.4 + (i * 5 % 7) * 0.5
        if d < q + 1.6:
            continue
        x, y = 16 + d * math.cos(u), cy + d * 0.93 * math.sin(u)
        col = rp(("honey", "teal", "white", "purple", "blue")[i % 5])[4 if i % 5 != 4 else 3]
        c.ldot(x, y, col)
        c.ldot(x + math.cos(u + 1 + i), y + math.sin(u + 1 + i), col)
    c.fill(E(16, cy, q + 1.2, q * 0.95 + 1.2), "purple", "flat", ol="in", bias=-0.4 if not k else 1, rim=False)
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
        c.fill(E(16 + 12.8 * math.cos(u), cy + 12 * math.sin(u), 1.5, 1.3), "sand", "ball", bias=0.6)


# ---- legendaries ----------------------------------------------------------------------------

@skin("sunforge", "Sunny Side Up")
def sunny_side_up(c, f, k):
    # camping stove
    for x0, x1 in ((10, 5), (22, 27)):
        c.fill(L(x0, 31, x1, 37, 1.3), "iron", d=1.6)
    c.fill(R(8, 29, 16, 5.4, 1.4), "red", "cyl", bias=0.4)
    c.fill(E(16, 31.6, 1.8), "char", "ball", ol="in", bias=0.6)
    for i, x in enumerate((9, 13, 18, 22)):
        h = 3 + (i + f) % 2 + k
        c.fill(P((x - 1.2, 29), (x + 2.2, 29), (x + 0.5 + WOB[(f + i) % 4] * 0.5, 29 - h)), "blue", "flat", bias=1.4, ol="in")
    cy = 14.4 + BOB[f] * 0.5 - [0, 2, 1][k]
    # pan seen from above, handle to the lower right
    c.fill(L(24, cy + 8, 29, cy + 14, 1.7, 1.5), "brown", d=1.6, bias=0.8)
    c.fill(E(16, cy, 13.4, 12.4), "char", "ball", bias=0.6)
    c.fill(E(16, cy + 0.2, 11.8, 10.9), "char", "flat", ol="in", bias=-0.8, rim=False)
    gain = [0, 1, 0.5][k]
    ph = (f + k) * math.pi / 8

    def white(x, y):
        dx, dy = x - 16, (y - cy) * 1.08
        a = math.atan2(dy, dx)
        return math.hypot(dx, dy) < 9.8 + gain * 0.6 + 1.1 * math.sin(a * 5 + ph) + 0.6 * math.sin(a * 3 - ph)
    c.fill(S(white), "white", d=2.6, ol="in", bias=0.3)
    c.fill(S(white) - E(16, cy, 9.4, 8.8), "sand", "flat", ol=False, bias=0.6, rim=False)
    c.fill(E(16, cy, 7, 6.8), "honey", "ball", ol="in", bias=0.9 + gain * 0.6, lo=1.5)
    c.flat(E(12.8, cy - 4, 1.5, 0.9), WHITE)
    y = int(cy - 2)
    d = rgba("4a1418")
    pair(c, 11, 18, y, 3, 4, shut=f == 3 and not k, col=d)
    if k:
        c.flat(E(16, y + 6, 2.4, 1.6), d)
        c.rect(15, y + 5, 2, 1, WHITE)
        burst(c, 16, 26, [0, 8, 5][k], 0.4, "ember", 8)
        for i in range(8):
            a = i * math.pi / 4 + 0.3
            dots(c, [(16 + (12 + k) * math.cos(a), cy + (11 + k) * math.sin(a))], rp("ember")[4])
    else:
        c.stamp(13, y + 4, ["d....d", ".dddd."], {"d": d})
        for i, (x, yy) in enumerate(((7, 5), (25, 4))):
            q = (f + i * 2) % 4
            dots(c, [(x + WOB[q], yy - q + 2), (x + WOB[(q + 1) % 4], yy - q + 1)], rp("cloth")[4])
    for x, yy in ((8, 9), (24, 18), (9, 20)):
        c.dot(x, yy, rp("char")[3])


@skin("worldtree", "Fun Guy")
def fun_guy(c, f, k):
    w = WOB[f] * 0.5
    for pts in ([(13, 32), (7, 34), (2.8, 36.6)], [(19, 32), (25, 34), (29, 36.6)]):
        if k:
            pts = [pts[0], (pts[1][0], pts[1][1] - 2.4), (pts[2][0], pts[2][1] - [0, 5, 2][k])]
        c.fill(C(pts, 2.2, 0.9), "bone", d=2, bias=0.1)
    c.fill(P((10.4, 17), (21.6, 17), (21, 26), (24, 36), (8, 36), (11, 26)), "bone", "cyl", bias=0.3)
    # little ones
    for x, y, r in ((5.4, 31, 3.2), (27, 30.6, 2.8)):
        c.fill(R(x - 1.2, y, 2.4, 5), "bone", "cyl")
        c.fill(E(x, y, r, r * 0.8) & S(lambda u, v, y=y: v < y + 1), "purple", "ball", bias=0.8)
        c.dot(x - 1, y - 1, WHITE)
        c.dot(x + 1, y - 2, WHITE)
    # cap
    with c.shifted(w, 0):
        c.fill(E(16, 17.6, 11.6, 3.4), "bone", "flat", bias=-0.8)
        for x in range(7, 26, 2):
            c.seg(x + w, 18, 16 + (x - 16) * 0.8, 20, rp("bone")[1])
        cap = E(16, 15.6, 14.4, 13.8) & S(lambda x, y: y < 16.6 + 0.02 * (x - 16) ** 2)
        c.fill(cap, "red", "ball", bias=0.6, box=(16, 13.6, 14.4, 12.6))
        for i, (x, y, rx, ry) in enumerate(((10, 7.6, 2.8, 2.4), (18.6, 5, 2.6, 1.8), (24, 10.4, 2.4, 2.6), (15.6, 11.8, 2.8, 2.3), (6, 13.6, 1.8, 2), (21.4, 15.2, 2, 1.4))):
            c.fill(E(x, y, rx, ry), "white", "ball", ol="in", bias=0.1 + (0.6 if k else 0))
            if i in (0, 3):
                c.ldot(x - 1, y - 1, WHITE)
    pair(c, 12, 17, 22, 3, 4, shut=f == 3 and not k, col=BLACK)
    c.rect(10, 26, 2, 1, rp("pink")[3])
    c.rect(20, 26, 2, 1, rp("pink")[3])
    if k:
        c.flat(E(16, 30, 2.6, 2.4), BLACK)
        c.rect(15, 31, 2, 1, rp("pink")[2])
    else:
        c.stamp(13, 27, ["k....k", ".kkkk.", "..pp.."], {"k": BLACK, "p": rp("pink")[2]})
    for i, (x, y) in enumerate(((4, 21), (28, 22), (26, 20), (6, 24))):
        q = (f + i) % 4
        dots(c, [(x + WOB[q], y + q)], rp("soul")[3 + (q < 2)])


@skin("the_eye", "Snow Globe of Doom")
def snow_globe(c, f, k):
    cy = 14.4
    # wooden base with a brass plate
    c.fill(P((8, 25), (24, 25), (27.4, 37.4), (4.6, 37.4)), "brown", "cyl", bias=0.8)
    c.fill(R(3.6, 34.6, 24.8, 3, 1), "brown", "hcyl", bias=0.2)
    c.fill(R(7, 24, 18, 3, 1.2), "gold", "cyl", bias=0.5)
    c.fill(R(10.4, 29.4, 11.2, 4.4, 0.8), "gold", "flat", ol="in", bias=0.4)
    c.stamp(12, 31, ["k.k.kk.k", "kk.k.kkk"], {"k": rp("gold")[0]})
    c.fill(E(16, cy, 13, 12.6), "ice", "ball", bias=-0.6)
    c.fill(E(16, cy, 11.6, 11.2), "blue", "ball", ol=False, bias=-0.6, rim=False)
    # the eye sits in the village like a snowman nobody built
    c.fill(E(16, cy + 10.4, 10.6, 5.4) & E(16, cy, 11.4, 11), "snow", "flat", ol=False, bias=0.8, rim=False)
    for x, h in ((7, 4), (25, 5)):
        c.fill(P((x - 2, cy + 7), (x, cy + 7 - h - 1), (x + 2, cy + 7)), "green", d=1.4, ol="in", bias=0.2)
    ey = cy + 0.6 + BOB[f] * 0.4
    c.fill(E(16, ey, 7.8, 7.6), "white", "ball", ol="in", bias=0.4)
    bl = rp("blood")
    if f != 3 or k:
        for p in ([(9, -3), (11.4, -2), (12, -1)], [(9, 3), (11, 2.6)], [(23, -2), (21, -1)], [(22.6, 3.4), (21, 2.4)], [(14, 7), (14.6, 5)]):
            c.path([(x, y + ey) for x, y in p], bl[3])
        lx = 16 + (0 if k else [0, 1.4, -1.4, 0][f])
        q = [4.4, 5.2, 4.6][k]
        c.fill(E(lx, ey + 0.3, q), "teal" if not k else "ember", "ball", ol="in", bias=0.9)
        for i in range(8):
            a = i * math.pi / 4
            c.ldot(lx + q * 0.7 * math.cos(a), ey + 0.3 + q * 0.7 * math.sin(a), rp("teal" if not k else "ember")[4])
        c.flat(E(lx, ey + 0.3, 1.5 if k else 2, 3.2 if k else 2.4), BLACK)
        c.flat(E(lx - 1.8, ey - 1.6, 1.2, 1), WHITE)
    else:
        c.fill(E(16, ey, 7.8, 7.6), "snow", "ball", ol="in", bias=0.2)
        c.seg(9, ey, 23, ey, BLACK)
    # glass shine and weather
    c.path([(6, 13), (7, 9), (9.6, 5.6), (12, 4)], WHITE)
    c.path([(7, 14), (8, 10)], rp("ice")[4])
    flakes = ((8, 6), (13, 4), (20, 5), (25, 9), (6, 17), (26, 16), (22, 3), (11, 9))
    for i, (x, y) in enumerate(flakes):
        n = (f * 2 + i + k * 3) % 5
        if math.hypot(x - 16, y + n - cy) < 11:
            dots(c, [(x + WOB[(f + i) % 4], y + n)], WHITE)
    if k:
        r = [0, 13.8, 15][k]
        dots(c, [(16 + r * math.cos(t * 0.26), cy + r * 0.92 * math.sin(t * 0.26)) for t in range(24) if t % 3], rp("ember")[4])
