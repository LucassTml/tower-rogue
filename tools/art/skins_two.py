"""Second skin of every tower: creatures, food and bad ideas."""
from skins_kit import *

SKINS, skin = registry()


# ---- starters and commons -------------------------------------------------------------------

@skin("archer", "Haunted Birdhouse")
def birdhouse(c, f, k):
    c.fill(E(16, 35.6, 10.6, 2.6), "dirt", "ball")
    c.fill(R(13.4, 25, 5.2, 11), "ash", "cyl", bias=0.6)
    c.seg(15, 28, 16, 35, rp("ash")[0])
    c.fill(C([(18, 30), (23, 28.6), (25, 24.6)], 1.2, 0.6), "ash", d=1.2, bias=0.6)
    for x, y in ((8, 35), (23, 36)):
        c.fill(E(x, y, 2, 1.6), "bone", "ball", bias=0.4)
        c.dot(x - 1, y, BLACK)
        c.dot(x + 0.6, y, BLACK)
    # crooked house
    c.fill(P((7.4, 10), (24.6, 10), (23.6, 27), (8.4, 27)), "lilac", "cyl", bias=-0.6)
    for x in (10, 13, 19, 22):
        c.seg(x, 11, x + (16 - x) * 0.06, 26, rp("lilac")[0])
    c.fill(E(16, 16.6, 5.8, 5.4), "lilac", "ball", ol="in", bias=0.4)
    c.fill(E(16, 16.8, 4.7, 4.3), "char", "flat", ol="in", bias=-2, rim=False)
    g = rp("soul")
    for x in (12, 17):
        if f == 3 and not k:
            c.rect(x, 17, 3, 1, g[2])
        else:
            c.rect(x, 15, 3, 3, g[4])
            c.rect(x + 1, 15, 1, 2, BLACK)
    c.fill(P((15, 18), (17, 18), (16, 20.4)), "honey", "flat", ol=False, bias=0.4)
    # roof with a hole and a web
    c.fill(P((14.6, 1.6), (29, 11.4), (26.8, 14.4), (15, 6.4), (5.6, 14.6), (3, 12)), "void", d=3, bias=1.2)
    for x0, y0, x1, y1 in ((11, 6, 8, 11), (19, 6, 22, 10), (24, 9, 26, 12)):
        c.seg(x0, y0, x1, y1, rp("void")[0])
    w = rp("cloth")[4]
    c.path([(23, 13), (21, 16), (19.4, 12)], w)
    c.path([(23.4, 12), (23.6, 18)], w)
    # the previous tenant
    b = BOB[f]
    c.stamp(21, 2 - b + 1, [".ggg.", "gkgkg", "ggggg", "ggggg", "g.g.g"], {"g": rp("ghost")[4], "k": BLACK})
    c.dot(25, 5 - b, rp("ghost")[3])
    s = [0, 2.4, 0.8][k]
    c.fill(C([(4.6, 27), (8.4, 23), (16, 21 + s * 0.4), (23.6, 23), (27.4, 27)], 1.0), "bone", d=1.5, bias=0.5)
    c.path([(5, 27), (16, 27.6 if k == 0 else 24.5), (27, 27)], g[3])
    if k == 0:
        c.rect(15, 22, 2, 6, rp("bone")[3])
        c.fill(P((16, 18.8), (18.4, 23), (13.6, 23)), "iron", "flat", bias=1)
        c.rect(14, 27, 4, 2, rp("purple")[3])
    else:
        burst(c, 16, 18, [0, 4.4, 2.6][k], 0.35, "soul", 4, 0)


@skin("cannon", "Chef's Kiss")
def chefs_kiss(c, f, k):
    q = [0, 2, 0.8][k]
    for x in (6, 22):
        c.fill(R(x, 34, 4, 3.6, 1), "brass", "cyl", bias=0.2)
    c.fill(R(4, 14, 24, 21.4, 3), "iron", "cyl", bias=0.1)
    c.fill(R(3, 12.6 + q * 0.3, 26, 3.4, 1), "iron", "hcyl", bias=0.8)
    # the hat doubles as a chimney
    with c.shifted(0, q):
        hat = U(R(9.6, 5, 12.8, 8), E(10, 5.6, 4.4, 3.8), E(22, 5.6, 4.4, 3.8), E(16, 4.6, 6, 3.4))
        c.fill(hat, "white", d=3.4, bias=0.2)
        for x in (12, 16, 20):
            c.seg(x, 7, x, 10, rp("white")[1])
        c.fill(E(16, 3.6, 4.4, 1.4), "char", "flat", ol="in", bias=-1.6, rim=False)
        c.fill(R(8.6, 9.6, 14.8, 3.2, 0.6), "white", "cyl", ol="in", bias=0.5)
    y = int(17 + q * 0.3)
    grump(c, 9, y, -1, f == 3 and not k)
    grump(c, 19, y, 1, f == 3 and not k)
    c.fill(E(16, y + 4, 1.8, 1.6), "flesh", "ball", bias=0.8)
    # oven door is the mouth
    c.fill(R(7, 25, 18, 9, 1.4), "iron", "flat", ol="in", bias=-0.6)
    fire = rp("ember")
    c.fill(R(8.6, 26.4, 14.8, 6, 1), "char", "flat", ol=False, bias=-2, rim=False)
    for i, x in enumerate((9, 12, 15, 18, 21)):
        h = 2 + (i + f) % 3 + (1 if k else 0)
        c.rect(x, 32 - h, 2, h, fire[2])
        c.rect(x, 32 - h + 1, 1, h - 1, fire[3 + (h > 3)])
    for x in (9, 13, 17, 21):
        c.rect(x, 26, 2, 2, TEETH)
    # moustache
    for s in (-1, 1):
        c.fill(C([(16, 23.4), (16 + s * 4, 25.4), (16 + s * 8, 23.4), (16 + s * 9.4, 21.4)], 2, 0.8), "ember", d=1.8, bias=-0.6)
    for x in (6, 25):
        c.dot(x, 30, rp("red")[3])
        c.dot(x, 32, rp("honey")[3])
    if k:
        burst(c, 16, 4, [0, 6.4, 4][k], 0.5)
    else:
        yy = 4 - f
        dots(c, [(16 + WOB[f], max(1, yy)), (17 + WOB[f], max(1, yy - 1))], rp("cloth")[4])


@skin("frost", "Snow Problem")
def snow_problem(c, f, k):
    c.fill(E(16, 35.4, 12.6, 3), "snow", "ball")
    g = 0.0 if not k else 1.0
    shard(c, 5.4, 25, 35, 2.4, lean=-1, bias=g)
    shard(c, 26.6, 23, 35, 2.6, lean=1, bias=g)
    for s in (-1, 1):
        h = 18 - (4 if k == 1 else BOB[f]) if s > 0 else 20 - BOB[f]
        c.fill(L(16 + s * 8, 25, 16 + s * 13, h, 0.8), "brown", d=1, bias=0.6)
        c.seg(16 + s * 12, h + 2, 16 + s * 14, h + 3, rp("brown")[3])
    c.fill(E(16, 28.4, 9.6, 8), "snow", "ball", bias=0.2, dither=0.12)
    b = BOB[f] * 0.5
    with c.shifted(0, b):
        # crown of ice, or just very stiff hair
        for x, y0, w, l in ((10.6, 4.4, 2.2, -1.6), (21.4, 4, 2.2, 1.6), (16, 1.6, 3, 0)):
            shard(c, x, y0, 13, w, lean=l, bias=g)
        c.fill(E(16, 15.6, 8.4, 7.4), "snow", "ball", bias=0.5, dither=0.12)
        c.fill(R(8.4, 20.6, 15.2, 3.6, 1.6), "red", "cyl", bias=0.5)
        c.fill(P((18, 23), (22.6, 23), (23, 31), (19, 31)), "red", "cyl", bias=0.2)
        for y in (25, 28):
            c.rect(19, y, 4, 1, rp("white")[3])
    y = int(13 + b)
    pair(c, 11, 18, y, 3, 4, shut=f == 3 and not k)
    with c.shifted(0, b):
        c.fill(P((14.6, 16.4), (17.6, 16.6), (14.4, 21.4)), "ember", d=1.6, bias=0.4)
    if k:
        c.rect(17, y + 6, 4, 2, BLACK)
        burst(c, 16, 5, [0, 6, 3.6][k], 0.3, "ice", 6)
    else:
        dots(c, [(11, y + 6), (12, y + 7), (18, y + 7), (20, y + 6)], BLACK)
    for x, yy in ((13, 27), (13, 31)):
        c.rect(x, yy, 2, 2, BLACK)
        c.dot(x, yy, rp("stone")[3])
    for i, (x, yy) in enumerate(((4, 14), (28, 11), (26, 5), (6, 7))):
        if (i + f) % 4 < 2:
            dots(c, [(x, yy - f % 2)], WHITE)


@skin("brazier", "Happy Burnday")
def happy_burnday(c, f, k):
    c.fill(E(16, 36, 13.4, 2), "white", "ball", bias=-0.2)
    vflame(c, 16, 25, 17 + k * 1.2, [22, 27, 24][k], f + k)
    y = 14 + (f in (1, 2)) - (1 if k else 0)
    dk = rgba("4a1418")
    pair(c, 11, 18, y, 3, 4, shut=f == 3 and not k, col=dk)
    if k:
        c.flat(E(16, y + 6.6, 3, 2), dk)
        c.rect(14, y + 5, 4, 1, WHITE)
    else:
        c.stamp(13, y + 5, ["k....k", ".kkkk."], {"k": dk})
    # candles
    for i, (x, h) in enumerate(((5.4, 14), (26.6, 13))):
        c.fill(R(x - 1.4, h, 2.8, 12), "teal" if i else "blue", "cyl", bias=0.6)
        for yy in range(h + 1, 25, 3):
            c.rect(int(x - 1), yy, 3, 1, WHITE)
        t = WOB[(f + i) % 4] * 0.5
        c.fill(E(x, h - 2.4, 1.6, 2) | P((x - 1.2, h - 3), (x + t, h - 6), (x + 1.2, h - 3)), "ember", "flat", bias=1)
        c.dot(x - 0.5, h - 2, WHITE)
    c.fill(R(4, 24, 24, 12, 2), "sand", "cyl", bias=0.2)
    c.fill(R(4, 29.4, 24, 2), "red", "cyl", ol=False, bias=0.2)
    c.fill(R(3.4, 22.6, 25.2, 4, 1.8), "pink", "cyl", bias=0.8)
    for x, n in ((6, 4), (10, 2.4), (14, 5), (18.6, 3), (22.4, 5), (26, 3)):
        c.fill(L(x, 26, x, 26 + n, 1.6, 1.5), "pink", "flat", ol="in", bias=1)
    c.fill(R(4, 24, 24, 2.4, 1), "pink", "cyl", ol=False, bias=0.9)
    for x, y0, r in ((6, 24, "honey"), (11, 25, "teal"), (20, 24, "blue"), (25, 25, "honey"), (15, 24, "white")):
        c.rect(x, y0, 2, 1, rp(r)[4])
    for x in (6, 12, 18, 24):
        c.fill(E(x + 1, 35, 2, 1.5), "white", "ball", ol="in", bias=0.2)
    for i, (x, yy) in enumerate(((8, 6), (24, 5), (21, 2))):
        dots(c, [(x + WOB[(f + i) % 4], max(1, yy + 2 - f))], rp("ember")[2 + i % 2])


@skin("venom", "Do Not Lick")
def do_not_lick(c, f, k):
    b = BOB[f] * 0.6
    c.fill(E(16, 35.8, 13.4, 2.4), "toxic", "ball", bias=-0.4)
    drum(c, 16, 21, 34, 10.6, "honey", 2.6, bias=0.5)
    for y in (21.4, 33):
        c.fill(R(5.6, y, 20.8, 2.2, 0.8), "iron", "cyl", ol="in", bias=0.4)
    # trefoil on the drum
    c.fill(E(16, 28.4, 4.6), "honey", "flat", ol="in", bias=1.8)
    for i in range(3):
        a = -math.pi / 2 + i * 2 * math.pi / 3
        c.flat(P((16, 28.4), (16 + 4.6 * math.cos(a - 0.5), 28.4 + 4.4 * math.sin(a - 0.5)), (16 + 4.6 * math.cos(a + 0.5), 28.4 + 4.4 * math.sin(a + 0.5))), BLACK)
    c.rect(15, 28, 2, 1, rp("honey")[4])
    # tenant
    with c.shifted(0, b):
        for pts in ([(9, 16), (4.6, 13), (5, 9)], [(23, 16), (27.4, 13), (27, 9)]):
            c.fill(C(pts, 1.6, 0.9), "toxic", d=1.6)
            c.fill(E(*pts[-1], 2.4), "white", "ball", bias=0.4)
            c.rect(pts[-1][0] - (0 if f != 1 else 1), pts[-1][1] - 0.6 + b, 2, 2, BLACK)
        body = U(E(16, 13.6, 8.6, 9), R(7, 13, 18, 9.4, 3))
        c.fill(body, "toxic", d=6, bias=0.3, dither=0.12)
        for x, y, q in ((10, 8, 1.6), (21, 7.4, 1.2), (23, 18, 1.2)):
            c.fill(E(x, y, q), "soul", "ball", ol="in", bias=0.5)
        # drum lid worn as a hat
        c.fill(E(16, 4.6, 6.6, 2) | R(9.4, 3.4, 13.2, 1.6), "iron", "hcyl", bias=0.6)
    y = int(10 + b)
    pair(c, 11, 18, y, 3, 4, shut=f == 3 and not k)
    m = [2.8, 4.2, 3.4][k]
    c.fill(E(16, 18 + b, 6, m), "blood", "flat", bias=-2, rim=False)
    c.fill(E(16, 19.4 + b, 3.8, m * 0.45), "flesh", "ball", ol=False)
    for x in (11, 14, 17, 20):
        c.stamp(x, int(15.8 + b) - (1 if k else 0) + (x in (11, 20)), ["tt", "t."], {"t": TEETH})
    for x, n in ((8, 2 + f % 2), (23.4, 4 - f % 2)):
        c.fill(L(x, 22, x, 23 + n, 1.3, 1.5), "toxic", "flat", ol="in", bias=0.9)
    if k:
        burst(c, 16, 18 + b, [0, 6, 3.6][k], 0.6, "toxic", 7)
    else:
        for i, x in enumerate((3, 28)):
            dots(c, [(x, 24 - (f * 2 + i) % 4)], rp("toxic")[4])


# ---- uncommons ------------------------------------------------------------------------------

@skin("tesla", "Bad Idea")
def bad_idea(c, f, k):
    plinth(c, 10, 34, "char", 2)
    c.fill(P((11, 20), (21, 20), (22, 34), (10, 34)), "copper", "cyl", bias=0.2)
    for i, y in enumerate((21, 24.4, 27.8, 31.2)):
        c.fill(L(9.4, y + 1.6, 22.6, y + 0.6, 1.3), "copper", "hcyl", bias=0.6)
    glow = f in (1, 2) or k
    bulb = U(E(16, 11.4, 10.6, 10), P((8, 16), (24, 16), (20.6, 22), (11.4, 22)))
    c.fill(bulb, "ice", "ball", bias=-0.2 + (0.6 if glow else 0), box=(16, 11.4, 10.8, 10.4))
    c.fill(E(16, 11.6, 9, 8.4), "honey" if glow else "ice", "flat", ol=False, bias=1.4 if glow else 0.4, rim=False)
    # the idea
    br = U(E(11.6, 10.4, 4, 4), E(20.4, 10.4, 4, 4), E(13.6, 7.6, 3.6, 3), E(18.6, 7.6, 3.6, 3), E(16, 12, 6.6, 4.4))
    c.fill(br, "pink", d=3.4, bias=0.5 + (0.5 if k else 0))
    d = rp("pink")[1]
    c.path([(16, 5), (15.4, 7), (16, 9)], d)
    c.path([(10, 8), (12, 8.6), (12.6, 7)], d)
    c.path([(22, 8), (20, 8.6), (19.6, 7)], d)
    c.path([(8.4, 11), (10, 11)], d)
    c.path([(22.4, 11), (24, 11)], d)
    c.fill(P((14, 15.6), (18, 15.6), (17, 22), (15, 22)), "pink", d=1.4, ol="in", bias=-0.2)
    pair(c, 12, 18, 10, 3, 4, shut=f == 3 and not k)
    if k:
        c.rect(14, 15, 4, 2, BLACK)
    c.path([(7.6, 12), (8, 8), (10.4, 4.6)], WHITE)
    if k:
        for p in ([(7, 6), (3, 9), (6, 13), (2, 17)], [(25, 6), (29, 8), (26, 13), (29, 18)], [(16, 2), (12, 1)]) if k == 1 else ([(7, 9), (3, 6), (3, 11)], [(25, 9), (29, 5), (28, 12)]):
            bolt(c, p)
    else:
        bolt(c, [[(6, 7), (3, 5), (2, 9)], [(26, 11), (29, 13), (27, 17)], [(6, 13), (3, 16), (6, 20)], [(25, 5), (28, 3), (29, 7)]][f], w=0.4)


@skin("mortar", "Mount Grumpy")
def mount_grumpy(c, f, k):
    q = [0, 1.6, 0.6][k]
    c.fill(E(16, 36, 13.6, 2.2), "sand", "ball")
    c.fill(P((9.6, 13 + q), (22.4, 13 + q), (25, 22), (30, 36), (2, 36), (7, 22)), "brown", d=7, bias=0.2, dither=0.18)
    for pts in ([(7, 24), (9, 28), (6, 33)], [(25, 20), (23.4, 25)], [(21, 33), (24, 30)]):
        c.path(pts, rp("brown")[1])
    c.fill(E(16, 11.6 + q, 9.2, 4.4), "brown", "ball", bias=1)
    c.fill(E(16, 11.6 + q, 7.4, 3.2), "ember", "flat", ol="in", bias=f % 2 * 0.8, rim=False)
    c.fill(E(16, 12.6 + q, 4.8, 1.6), "ember", "flat", ol=False, bias=1.6, rim=False)
    t = int(8 + q)
    for x in (10, 13, 17, 20):
        c.stamp(x, t + (0 if x in (13, 17) else 1), ["tt", "t."], {"t": TEETH})
    # lava finding its way around the face
    for pts, w in (([(9.6, 14 + q), (7.4, 20), (8, 26), (5.6, 32 + f % 2)], 1.7), ([(22.6, 14 + q), (24.4, 18), (24.6, 22 + f % 2)], 1.5), ([(16, 15 + q), (16.4, 18)], 1.5)):
        c.fill(C(pts, w, w * 0.9), "ember", d=1.6, ol="in", bias=0.8)
    y = int(21 + q * 0.5)
    grump(c, 10, y, -1, f == 3 and not k, "brown")
    grump(c, 18, y, 1, f == 3 and not k, "brown")
    c.stamp(13, y + 6, [".kkkk.", "k....k"], {"k": BLACK})
    # last palm on the island
    c.fill(C([(26, 36), (27, 32), (26, 28.6)], 1.1, 0.8), "wood", d=1.1, bias=0.4)
    for dx, dy in ((-3.4, 0.6), (3, 0.8), (-2, -2), (2, -2)):
        c.fill(L(26, 28, 26 + dx, 28 + dy, 1.2, 0.6), "leaf", d=1, bias=0.5)
    if k == 1:
        burst(c, 16, 8, 8, 0.5)
        dots(c, [(5, 6), (27, 5), (24, 2), (8, 2)], rp("ember")[3])
    elif k == 2:
        for x, yy, r in ((12, 7, 3), (19, 5, 3.6), (16, 9, 3)):
            puff(c, x, yy, r, "ash")
    else:
        for i, (x, yy, r) in enumerate(((14, 4.6, 1.7), (19, 3, 1.3))):
            c.fill(E(x + WOB[(f + i) % 4] * 0.8, yy - (f % 2) * 0.6, r), "ash", "ball", bias=1)


@skin("ballista", "Something Fishy")
def something_fishy(c, f, k):
    c.fill(E(16, 36.4, 12, 1.8), "teal", "ball", bias=-0.2)
    for s in (-1, 1):
        c.fill(L(16 + s * 3, 28, 16 + s * 9, 36, 1.8), "cloth", d=2, bias=0.2)
    s = [0, 4, 2][k]
    # rib bones for limbs
    for d in (-1, 1):
        c.fill(C([(16, 16), (16 + d * 7, 12.4 - s * 0.6), (16 + d * 13, 18.6 - s)], 2.2, 1.0), "bone", d=2, bias=0.4)
        c.fill(E(16 + d * 13, 18.6 - s, 1.7), "bone", "ball", ol="in", bias=0.6)
    net = rp("sand")
    c.path([(3, 19 - s), (16, 29 if not k else 15), (29, 19 - s)], net[4])
    c.path([(3, 20 - s), (16, 30 if not k else 16), (29, 20 - s)], net[1])
    c.fill(R(10.6, 17, 10.8, 16, 3), "teal", "cyl", bias=-0.2)
    c.seg(13, 19, 13, 32, rp("teal")[1])
    c.seg(19, 19, 19, 32, rp("teal")[1])
    if not k:
        # swordfish, loaded against its will
        w = WOB[f] * 0.5
        c.fill(P((16 + w, 28), (11, 33), (16 + w, 31), (21, 33)), "blue", d=1.6, bias=0.2)
        c.fill(U(E(16, 18.6, 4.6, 9.4), P((12, 18), (8.4, 23.4), (12.6, 22)), P((20, 18), (23.6, 23.4), (19.4, 22))), "blue", "cyl", bias=0.5)
        c.fill(E(16, 20.6, 2.6, 7), "snow", "cyl", ol=False, bias=0)
        c.fill(P((16, 0.8), (17.8, 11), (14.2, 11)), "iron", "cyl", bias=1)
        pair(c, 12, 18, 13, 2, 3, shut=f == 3)
        c.rect(15, 18, 2, 1, BLACK)
        c.fill(R(9.6, 25, 12.8, 2.4, 0.8), "sand", "hcyl", bias=0.6)
        for x in range(10, 22, 2):
            c.dot(x, 26, net[1])
    else:
        burst(c, 16, 9, [0, 6, 3.6][k], 0.4, "ice", 7, math.pi / 2)
        dots(c, [(8, 8), (25, 6), (10, 3), (22, 12)] if k == 1 else [(6, 12), (26, 11)], rp("ice")[4])
        pair(c, 12, 18, 22, 2, 3)
        c.rect(14, 26, 4, 2, BLACK)
    c.fill(R(8, 32, 16, 2.8, 1), "cloth", "hcyl", bias=0.4)
    # barnacles
    for x, y in ((9, 31.4), (22.6, 30.6), (11, 34.6)):
        c.fill(E(x, y, 1.8, 1.5), "pale", "ball", bias=0.2)
        c.dot(x - 0.4, y - 0.4, BLACK)


# ---- rares ----------------------------------------------------------------------------------

@skin("beacon", "Lonely Lighthouse")
def lonely_lighthouse(c, f, k):
    c.fill(E(16, 36, 13.6, 2), "blue", "ball", bias=0.5)
    for x, y, r in ((7.4, 34.6, 3.8), (24.4, 34.4, 4), (16, 35.6, 5)):
        c.fill(E(x, y, r, r * 0.7), "stone", "ball")
    tower = P((10.6, 13), (21.4, 13), (24, 35), (8, 35))
    c.fill(tower, "white", "cyl", bias=0.1)
    stripes(c, tower, 11, 5.4, "red", 0, 4)
    c.fill(R(14, 31, 4, 4.4, 0) | E(16, 31, 2), "char", "flat", ol="in", bias=-1)
    # lamp
    c.fill(R(10.6, 5, 10.8, 8), "honey", "flat", bias=1 + (f % 2) * 0.6, rim=False)
    c.fill(E(16, 8.6, 3, 3.2), [WHITE] * 5, "flat", ol=False, rim=False)
    for x in (12, 19):
        c.rect(x, 5, 1, 8, rp("iron")[1])
    c.fill(P((16, 0.8), (23.4, 6), (8.6, 6)), "red", d=2.4, bias=0.4)
    c.fill(R(7.4, 12, 17.2, 2.8, 0.8), "iron", "hcyl", bias=0.5)
    # beam sweeping around
    hn = rp("honey")[4]
    side = (-1, 0, 1, 0)[f]

    def beam():
        for s in ((side,) if side else (-1, 1)):
            n = 8
            for i in range(n):
                for j in range(-1 - i // 3, 2 + i // 3):
                    if (i + j) % 2 == 0:
                        x, y = 16 + s * (7 + i), 8 + j
                        if c.get(x, y)[3] == 0 or i > 2:
                            c.dot(x, y, hn)
    c.post.append(beam)
    pair(c, 11, 18, 19, 3, 4, shut=f == 3)
    c.stamp(14, 25, [".kk.", "k..k"], {"k": BLACK})
    if f in (1, 2):
        c.rect(12, 23 + f, 1, 2, rp("ice")[3])
    # only friend
    y = 30 + f % 2
    c.stamp(25, y - 1, [".ww", "wkw", "oww", ".o."], {"w": WHITE, "k": BLACK, "o": rp("ember")[2]})
    for i, x in enumerate((4, 10, 19, 26)):
        c.rect(x + WOB[(f + i) % 4], 37, 3, 1, rp("ice")[4])


@skin("alchemist", "Toil and Trouble")
def toil_and_trouble(c, f, k):
    for x0, x1 in ((7, 27), (27, 7)):
        c.fill(L(x0, 37, x1, 34.6, 1.4), "wood", d=1.4, bias=0.2)
    for i, x in enumerate((9, 13, 17, 21)):
        h = 3 + (i + f) % 2 * 1.4
        c.fill(P((x - 1.8, 35.4), (x + 2.6, 35.4), (x + 0.6, 35 - h)), "ember", "flat", bias=0.6 + (i + f) % 2, ol="in")
    for s in (-1, 1):
        c.fill(L(16 + s * 7, 30, 16 + s * 8.4, 35, 1.3), "char", d=1.2, bias=0.6)
    # ladle behind the brew
    c.fill(L(8 + WOB[f] * 0.8, 15, 5.4 + WOB[f], 4, 0.9), "wood", d=1, bias=0.8)
    c.fill(E(16, 24.4, 12.4, 9.4), "char", "ball", bias=0.6, dither=0.12)
    c.fill(E(16, 15.6, 11.6, 3.6), "char", "ball", bias=1)
    c.fill(E(16, 15.4, 9.6, 2.4), "blue", "flat", ol="in", bias=0.6, rim=False)
    for i, (x, r) in enumerate(((10, 2.4), (14.6, 3), (20, 2.4), (23, 1.6))):
        c.fill(E(x, 14.4 - ((f + i) % 4) * 0.5, r, r * 0.9), "blue", "ball", ol="in", bias=1.2)
        c.ldot(x - 1, 13 - ((f + i) % 4) * 0.5, WHITE)
    for x, n in ((6.6, 4 + f % 2), (25, 3)):
        c.fill(L(x, 17, x, 17 + n, 1.2, 1.4), "blue", "flat", ol="in", bias=1.2)
    for x in (10, 18):
        if f == 3:
            c.rect(x, 24, 4, 1, rp("ice")[3])
        else:
            c.rect(x, 21, 4, 5, rp("ice")[4])
            c.rect(x + 1 + (f == 1), 22, 2, 3, BLACK)
            c.dot(x + 1 + (f == 1), 22, WHITE)
    c.stamp(12, 28, ["t.....t", "ttktktt", ".ttttt."], {"t": rp("ice")[3], "k": BLACK})
    # the hat floats, the witch did not
    b = BOB[f] * 0.8
    with c.shifted(2, b):
        c.fill(P((13, 10), (14, 5), (18.4, 1.4), (21, 3.6), (18.6, 4.8), (21.4, 10)), "purple", d=2.4, bias=0)
        c.fill(E(17, 10, 8.4, 1.9), "purple", "hcyl", bias=0)
        c.fill(P((13.2, 7.4), (20.6, 7.4), (21.2, 9.2), (12.8, 9.2)), "honey", "cyl", ol=False, bias=0.2)
    for i, (x, yy) in enumerate(((28, 12), (3, 10), (29, 17))):
        q = (f + i) % 4
        dots(c, [(x, yy - q), (x + 1, yy - q), (x, yy + 1 - q), (x + 1, yy + 1 - q)][:4 - q], rp("ice")[3])


@skin("obelisk", "Mummy's Boy")
def mummys_boy(c, f, k):
    c.fill(E(16, 36, 12, 2.4), "sand", "ball")
    for x, y in ((6, 34.6), (26, 35)):
        c.fill(E(x, y, 2.6, 1.8), "sand", "ball", bias=0.4)
    b = BOB[f] * 0.5 - (1 if k else 0)
    e = rp("purple")[4 if k or f in (1, 2) else 3]
    with c.shifted(0, b):
        box = P((12, 3), (20, 3), (24.4, 9), (26, 18), (23, 35), (9, 35), (6, 18), (7.6, 9))
        c.fill(box, "blue", d=5, bias=0.2)
        for side in (-1, 1):
            lap = P((16 + side * 4, 4), (16 + side * 8, 9), (16 + side * 9, 21), (16 + side * 4, 21))
            c.fill(lap, "honey", "flat", ol="in", bias=0.6 if side < 0 else -0.2)
            stripes(c, lap, 4, 1.8, "purple", 0.0, 1)
        c.fill(P((10, 9), (12.4, 3.6), (19.6, 3.6), (22, 9)), "honey", d=2.4, ol="in", bias=0.6)
        c.fill(E(16, 14, 6, 6.8), "bone", "ball", ol="in", bias=0.6)
        c.seg(11, 18.6, 20, 17.6, rp("bone")[1])
        c.seg(12, 9.6, 21, 10.4, rp("bone")[1])
        c.fill(E(16, 4.6, 1.8, 2.2), "purple", "ball", ol="in", bias=1)
        # crossed arms holding nothing useful
        for side in (-1, 1):
            c.fill(L(16 + side * 6.4, 27, 16 - side * 4, 22.4, 1.5), "bone", "flat", ol="in", bias=0.6 - (side > 0))
    y = int(math.floor(b))
    for x, yy, rows in ((11, 29, ["r.r", "rrr"]), (18, 29, [".r.", "rr."]), (14, 32, ["r.rr", "rr.r"])):
        c.stamp(x, yy + y, rows, {"r": e})
    # one eye is enough
    with c.shifted(0, b):
        if f != 3 or k:
            c.fill(E(16, 13.6, 4.8, 3.4), "white", "flat", ol="in", bias=1.4, rim=False)
            c.fill(E(16 + WOB[f], 13.6, 2.6, 2.9), "purple", "flat", ol=False, bias=0.6, rim=False)
            c.flat(E(16 + WOB[f], 13.6, 1.3, 2.4), BLACK)
            c.ldot(15 + WOB[f], 11.6, WHITE)
        else:
            c.seg(12, 14, 20, 14, BLACK)
    # floating ankhs
    for i, (x, yy) in enumerate(((3, 24), (28, 10), (3, 9))):
        yy += BOB[(f + i) % 4]
        c.stamp(x - 1, yy, [".p.", "p.p", ".p.", "ppp", ".p."], {"p": rp("purple")[3 + (i + f) % 2]})
    if k:
        r = [0, 8, 12][k]
        dots(c, [(16 + r * math.cos(a * 0.35), 30 + r * 0.4 * math.sin(a * 0.35)) for a in range(18)], e)


# ---- more commons ---------------------------------------------------------------------------

@skin("slinger", "Oh Deer")
def oh_deer(c, f, k):
    c.fill(E(16, 35.6, 11, 2.6), "leaf", "ball", bias=-0.4)
    for s in (-1, 1):
        c.fill(C([(16 + s * 4, 20), (16 + s * 10, 16), (16 + s * 10, 5)], 2, 1.3), "bone", d=2, bias=0.1)
        c.fill(C([(16 + s * 9.4, 15), (16 + s * 13.4, 13), (16 + s * 13.6, 8.6)], 1.5, 0.8), "bone", d=1.5, bias=0.1)
        c.fill(C([(16 + s * 7, 17), (16 + s * 5, 14), (16 + s * 5.4, 11.4)], 1.2, 0.8), "bone", d=1.2, bias=0.1)
        c.fill(P((16 + s * 6, 22), (16 + s * 13.4, 19.6), (16 + s * 11, 25), (16 + s * 7, 26)), "wood", d=2, bias=0.4)
        c.fill(P((16 + s * 8, 22.4), (16 + s * 12, 21), (16 + s * 10.4, 24)), "pink", "flat", ol=False, bias=0)
    c.fill(R(10, 27, 12, 9.4, 3), "wood", "cyl", bias=-0.2)
    c.fill(E(16, 24.4, 8, 7.6), "wood", "ball", bias=0.5, dither=0.1)
    for x, y in ((11, 19), (14, 18), (19, 19)):
        c.rect(x, y, 2, 1, rp("sand")[4])
    c.fill(E(16, 30.4, 5.8, 4.4), "sand", "ball", ol="in", bias=0.4)
    c.fill(E(16, 28.4, 2.8, 2.2), "red", "ball", ol="in", bias=0.8 + (0.6 if f % 2 else 0))
    c.dot(15, 27, WHITE)
    pair(c, 10, 19, 22, 3, 4, shut=f == 3 and not k)
    if k:
        c.rect(14, 32, 4, 2, BLACK)
    else:
        smile(c, 14, 32, 4, up=False)
    # sling between the antlers
    sag = [13 + BOB[f], 3, 8][k]
    red = rp("red")
    for a in (0, 1):
        c.path([(6, 5 + a), (11, (5 + sag) / 2 + a + 1), (16, sag + a), (21, (5 + sag) / 2 + a + 1), (26, 5 + a)], red[3 - a * 2])
    c.fill(E(16, sag + 0.6, 3.4, 1.9), "brown", "ball")
    if not k:
        c.fill(E(16, sag - 2.6, 3.9, 3.7), "stone", "ball", bias=0.6)
    elif k == 1:
        burst(c, 16, 4, 3.4, 0.35, "white", 4, 0)
    for s in (-1, 1):
        c.fill(R(16 + s * 10 - 1.8, 4, 3.6, 2.6, 0.6), "red", "hcyl", ol="in", bias=0.4)


@skin("spikes", "Huff and Puff")
def huff_and_puff(c, f, k):
    ex = [0, 1.4, 0.8][k] + [0, 0.5, 0.9, 0.5][f]
    c.fill(E(16, 36.2, 12.4, 2), "sand", "ball")
    for x, h in ((4, 8), (28, 7)):
        c.fill(C([(x, 36), (x + WOB[f] * 0.5 - 0.6, 36 - h * 0.6), (x + WOB[f], 36 - h)], 1.2, 0.7), "green", d=1.2, bias=0.6)
    cy, rx, ry = 22.4, 9.6 + ex * 0.4, 9.4 + ex * 0.4
    n = 14
    for i in range(n):
        a = i * 2 * math.pi / n + 0.1
        ux, uy = math.cos(a), math.sin(a)
        c.fill(P((16 + (rx - 2) * ux - 1.8 * uy, cy + (ry - 2) * uy + 1.8 * ux), (16 + min(14.6, rx + 4.4 + ex) * ux, cy + min(13.4, ry + 4 + ex) * uy), (16 + (rx - 2) * ux + 1.8 * uy, cy + (ry - 2) * uy - 1.8 * ux)), "bone", "flat", bias=1.6 if uy < 0.2 else 0.2)
    # fins flapping
    for s in (-1, 1):
        fl = WOB[f] * 1.2
        c.fill(P((16 + s * 8, 24), (16 + s * 14, 23 + fl), (16 + s * 13, 28.6 + fl), (16 + s * 8, 28)), "ember", d=1.8, bias=0.2)
    c.fill(E(16, cy, rx, ry), "honey", "ball", dither=0.1, bias=0.3)
    belly = E(16, cy + 6.4, rx * 0.86, ry * 0.62) & E(16, cy, rx - 0.6, ry - 0.6)
    c.tint(belly, "white")
    for x, y in ((10, 15), (14, 13.6), (19, 13.8), (23, 16), (16.4, 16.4)):
        c.fill(E(x, y, 1.1), "brown", "flat", ol=False, bias=0.4)
    for x, y in ((9, 28), (16, 31), (23, 28), (12.4, 30), (20, 30)):
        c.rect(x, y, 1, 2, rp("white")[1])
    for x in (10.6, 21.4):
        c.fill(E(x, 20.4, 3.3, 3.3), "white", "ball", ol="in", bias=0.6)
        if f == 3 and not k:
            c.fill(E(x, 20.4, 3.4, 3.4), "honey", "ball", ol="in", bias=0)
            c.rect(x - 2, 21, 5, 1, BLACK)
        else:
            c.flat(E(x + (0.6 if x < 16 else -0.6), 20.8, 1.9, 2.2), BLACK)
            c.dot(x - 1 + (x < 16), 19, WHITE)
    if k:
        c.fill(E(16, 26, 3.6, 3.2), "flesh", "ball", ol="in", bias=0.5)
        c.fill(E(16, 26, 2.2, 2), [BLACK] * 5, "flat", ol=False)
    else:
        c.fill(E(16, 25.4, 2.8, 2), "flesh", "ball", ol="in", bias=0.5)
        c.rect(14, 25, 4, 1, BLACK)
        dots(c, [(19, 9 - f * 2 + 2), (21, 7 - f)] if f < 3 else [(20, 4)], rp("ice")[4])


@skin("thornvine", "Eight Arms, No Hugs")
def eight_arms(c, f, k):
    w = WOB[f] * 0.8
    e = [0, 1.6, 0.8][k]
    c.fill(E(16, 36, 13, 2.2), "teal", "ball", bias=-0.4)
    arms = [[(12, 24), (5, 25), (3.4 + w, 18), (6 + w, 13 - e)], [(20, 24), (27, 25), (28.4 + w, 19), (25.6 + w, 14 - e)],
            [(11, 25), (6, 30), (3, 34), (6, 35.6)], [(21, 25), (26, 30), (29, 34), (26, 35.6)],
            [(14, 26), (11, 32), (8.4, 35), (12, 36)], [(18, 26), (21, 32), (23.6, 35), (20, 36)]]
    pk = rp("pink")
    for i, p in enumerate(arms):
        c.fill(C(p, 2.8, 1), "purple", d=2.6, bias=0.3 - (i > 3) * 0.3)
    for x, y in ((6, 24), (4, 21), (4, 17), (26, 24), (28, 21), (27, 17), (7, 30), (5, 33), (25, 30), (27, 33), (12, 31), (20, 31)):
        c.rect(x, y, 2, 1, pk[4])
        c.rect(x, y + 1, 2, 1, pk[2])
    c.fill(R(10, 17, 12, 10, 4), "purple", "cyl", bias=0.2)
    b = BOB[f] * 0.5
    with c.shifted(0, b):
        c.fill(U(E(16, 11.4, 10, 9.6), E(16, 17, 8.4, 5)), "purple", "ball", bias=0.5, dither=0.12, box=(16, 12, 10.4, 10.6))
        for x, y, r in ((10, 6.6, 1.5), (20.6, 5.4, 1.3), (23, 9, 1.1), (14.4, 4.4, 0.9)):
            c.fill(E(x, y, r), "pink", "flat", ol=False, bias=0.4)
    y = int(11 + b)
    grump(c, 10, y, -1, f == 3 and not k, "purple")
    grump(c, 18, y, 1, f == 3 and not k, "purple")
    if k:
        c.fill(E(16, 19, 3.8, 2.8), "blood", "flat", bias=-2, rim=False)
        c.fill(P((13.6, 17), (18.4, 17), (16, 20)), "honey", "flat", ol=False)
    else:
        c.fill(P((13.6, 17.4), (18.4, 17.4), (16, 20.6)), "honey", d=1.4, ol="in", bias=0.2)
    # sign of the times
    c.fill(R(23.6, 8 - e + w * 0.2, 6, 5, 0.6), "wood", "flat", bias=0.8)
    yy = int(9 - e + w * 0.2)
    c.stamp(25, yy, ["r.r", ".r.", "r.r"], {"r": rp("red")[2]})


@skin("lantern", "Pumpkin Spite")
def pumpkin_spite(c, f, k):
    c.fill(E(16, 35.8, 12.8, 2.6), "dirt", "ball")
    # leaning coffin
    c.fill(P((4, 24), (9, 23), (12, 27), (11.4, 36), (5, 36.4), (2.4, 28)), "wood", d=2.6, bias=0.2)
    c.seg(6.6, 27, 8.4, 33, rp("gold")[3])
    c.seg(5, 29, 9.6, 28.4, rp("gold")[3])
    # dead tree
    c.fill(C([(23, 36), (21.6, 27), (25, 17), (22, 7), (13, 4.4)], 2.4, 0.9), "ash", d=2.2, bias=0.5)
    c.fill(C([(24.6, 16), (28, 12), (28, 7)], 1.2, 0.6), "ash", d=1.2, bias=0.5)
    c.fill(C([(23, 10), (25.6, 6), (24.6, 3)], 1, 0.6), "ash", d=1.1, bias=0.5)
    c.fill(L(22, 33, 18, 36, 1.6, 0.8), "ash", d=1.4, bias=0.4)
    c.fill(L(23.6, 33, 28, 36, 1.6, 0.8), "ash", d=1.4, bias=0.2)
    sx = WOB[f] * 0.6
    with c.shifted(sx, 0):
        c.rect(12.6 + sx, 5, 1, 4, rp("iron")[3])
        c.fill(C([(13, 11), (13.4, 9), (15, 8)], 1.4, 0.9), "green", d=1.2, bias=0.4)
        for x, rx, bi in ((7.6, 4, -0.2), (18.4, 4, -0.6), (10.2, 4.2, 0.2), (15.8, 4.2, 0), (13, 4, 0.5)):
            c.fill(E(x, 17.2, rx, 6.6), "ember", "ball", ol="in" if x != 7.6 and x != 18.4 else True, bias=bi - 0.4)
    x = int(math.floor(sx + 0.5))
    pal = {"d": rgba("2c0e14"), "g": rp("honey")[4] if not k else WHITE}
    if f == 3 and not k:
        c.stamp(7 + x, 13, ["d...d..d...d", ".ddd....ddd."], pal)
    else:
        c.stamp(7 + x, 12, ["d..........d", "ddd......ddd", "dggd....dggd", ".dgd....dgd.", "..d......d.."], pal)
    c.stamp(7 + x, 17, [".....dd.....", "d..........d", "dddgddddgddd", ".dggggggggd.", "..dddggddd.."] if not k else
            ["............", "dddddddddddd", "dggdggggdggd", "dggggggggggd", ".dddggggddd."], pal)
    if k:
        for i in range(10):
            a = i * 2 * math.pi / 10 + k * 0.3
            dots(c, [(13 + 10.4 * math.cos(a), 17 + 9.4 * math.sin(a))], rp("honey")[3 + i % 2])
    # bat
    by = 5 + BOB[f]
    c.stamp(2, by, ["v...v", "vvvvv", ".vrv."] if f % 2 else [".....", "vvvvv", "vvrvv"], {"v": rp("void")[4], "r": rp("red")[3]})
    for xx, y in ((26, 35), (14, 36)):
        c.fill(E(xx, y, 1.8, 1.4), "ember", "ball", bias=0.2)


# ---- more uncommons -------------------------------------------------------------------------

@skin("gatling", "Sugar Rush")
def sugar_rush(c, f, k):
    c.fill(P((10, 27), (22, 27), (25.4, 37.4), (6.6, 37.4)), "teal", "cyl", bias=0.2)
    c.fill(R(5.6, 35, 20.8, 2.6, 1), "teal", "hcyl", bias=0.4)
    c.fill(R(13, 31.4, 6, 4.2, 1.4), "char", "flat", ol="in", bias=-1)
    c.fill(E(21.4, 31, 1.9), "brass", "ball", ol="in", bias=0.8)
    c.dot(21, 30 + f % 2, rp("brass")[0])
    # globe, its balls go round like barrels
    c.fill(E(16, 19, 11.2, 10.6), "ice", "ball", bias=0.2)
    c.fill(E(16, 19, 9.6, 9), "blue", "flat", ol=False, bias=-1.4, rim=False)
    a0 = (f + k * 1.5) * math.pi / 12
    cols = ("red", "honey", "toxic", "pink", "ice", "ember")
    for i in range(6):
        a = a0 + i * math.pi / 3
        x, y = 16 + 6 * math.cos(a), 19.2 + 5.8 * math.sin(a)
        c.fill(E(x, y, 2.9), cols[i], "ball", ol="in", bias=0.5)
        if k and i % 2 == k % 2:
            burst(c, x, y, 3.8, 0.4, "ember", 5, a)
    c.fill(E(16, 19.2, 2.8), "purple", "ball", ol="in", bias=0.8)
    c.path([(6.6, 18), (7.6, 14), (10, 11.4)], WHITE)
    c.fill(R(8, 26.4, 16, 2.6, 1), "brass", "cyl", bias=0.6)
    c.fill(E(16, 9.6, 8, 2.2) | R(9, 7.6, 14, 2.4), "teal", "hcyl", bias=0.6)
    for x in (11, 21):
        c.fill(E(x, 6.4, 4, 4), "white", "ball")
        if f == 3 and not k:
            c.fill(E(x, 6.4, 4, 4), "teal", "ball", ol=False)
            c.rect(x - 3, 7, 6, 1, BLACK)
        else:
            # pupils of somebody on their ninth gumball
            c.fill(E(x, 6.4, 2.6), "pink", "flat", ol="in", bias=0.6, rim=False)
            c.rect(x - 1 + (0 if k else WOB[f]), 5, 2, 3, BLACK)
            c.dot(x - 1 + (0 if k else WOB[f]), 5, WHITE)
    if k:
        dots(c, [(3, 12), (4, 12), (28, 9), (29, 9), (28, 26)] if k == 1 else [(2, 9), (29, 14), (3, 27)], rp("pink")[3])


@skin("sawblade", "Broken Record")
def broken_record(c, f, k):
    c.fill(P((4.6, 30), (27.4, 30), (28.6, 37.4), (3.4, 37.4)), "wood", "cyl", bias=0.4)
    for x in (8, 11, 14):
        c.rect(x, 33, 1, 3, rp("wood")[0])
    c.fill(E(22.6, 34.2, 1.6), "brass", "ball", ol="in", bias=0.8)
    for x in (5.4, 26.6):
        c.fill(R(x - 1.6, 17, 3.2, 14), "iron", "cyl", bias=0)
    cy = 17 + [0, -1.6, -0.8][k]
    a0 = (f + k * 1.5) * math.pi / 16
    # vinyl with a bite missing and a rim worn to teeth
    pts = []
    n = 16
    for i in range(n):
        a = a0 + i * 2 * math.pi / n
        q = 9.4 if i == 13 else 13
        pts += [(16 + q * math.cos(a), cy + q * math.sin(a)), (16 + min(q, 11.2) * math.cos(a + 0.2), cy + min(q, 11.2) * math.sin(a + 0.2))]
    c.fill(P(*pts), "void", "ball", bias=1.2)
    ch = rp("void")
    for r in (10, 7.8):
        for i in range(60):
            a = i * math.pi / 30
            x, y = 16 + r * math.cos(a), cy + r * math.sin(a)
            if c.get(int(x), int(y)) in ch:
                c.ldot(x, y, ch[0])
    # light wedges stay put while the disc spins
    for a1 in (-2.3, 0.85):
        for r in (6.6, 8.8, 11):
            for d in (-0.16, 0, 0.16):
                x, y = 16 + r * math.cos(a1 + d), cy + r * math.sin(a1 + d)
                if c.get(int(x), int(y))[3]:
                    c.ldot(x, y, ch[4] if a1 > 0 else rp("iron")[4])
    c.fill(E(16, cy, 5.6), "purple", "ball", bias=0.4)
    for i in range(4):
        a = a0 + i * math.pi / 2
        c.ldot(16 + 4.8 * math.cos(a), cy + 4.8 * math.sin(a), rp("honey")[4])
    c.fill(E(16, cy, 3.6), "white", "ball", ol="in")
    if f == 3 and not k:
        c.fill(E(16, cy, 3.6), "purple", "ball", ol="in")
        c.rect(13, cy, 6, 1, BLACK)
    else:
        c.flat(E(16 + WOB[f] * 0.8, cy, 1.5, 2), BLACK)
        c.dot(15 + WOB[f] * 0.8, cy - 1, WHITE)
    c.fill(R(3.4, 28.4, 25, 3.2, 1), "wood", "hcyl", bias=0.7)
    # tone arm
    c.fill(C([(27, 29), (28, 22), (24.6, 18.6)], 1.2, 1), "iron", d=1.2, bias=0.8)
    c.fill(R(22.4, 16.8 + WOB[f] * 0.3, 3.4, 3), "red", "flat", bias=0.4)
    if k:
        dots(c, [(4, 6), (6, 4), (3, 9), (28, 6), (26, 3), (29, 9)] if k == 1 else [(3, 5), (29, 5)], rp("ember")[3])
    elif f % 2:
        note(c, 2, 5, rp("pink")[4])
    else:
        note(c, 27, 4, rp("teal")[4])


@skin("blunderbuss", "Clowning Around")
def clowning_around(c, f, k):
    q = [0, 2, 1][k]
    b = q + BOB[f] * 0.5
    c.fill(P((9, 37), (11, 28), (21, 28), (23, 37)), "blue", "cyl", bias=0.6)
    for x, y in ((13, 34), (18, 32), (20, 36)):
        c.rect(x, y, 1, 1, rp("honey")[4])
    # ruff
    for i, x in enumerate((7, 11.5, 16, 20.5, 25)):
        c.fill(E(x, 31, 3.2, 2.6), ("red", "honey")[i % 2], "ball", bias=0.5)
    with c.shifted(0, b):
        for s in (-1, 1):
            for x, y, r in ((12, 12, 3.6), (12.4, 17.6, 3), (10, 8.4, 3)):
                c.fill(E(16 + s * x * 0.94, y, min(r, 14.6 - x * 0.94 + 0.6), r), "toxic", "ball", bias=0.2)
        c.fill(E(16, 17.6, 11, 11), "white", "ball", bias=0.3)
        # tiny hat
        c.fill(P((13, 7.4), (16.4, 0.8 if not k else 1.4), (20, 7.4)), "purple", d=2, bias=0.5)
        c.fill(E(16.4, 7.6, 4.6, 1.2), "purple", "hcyl", bias=0.8)
        c.dot(16, 3 + b, rp("honey")[4])
        c.fill(E(16, 22, 9, 6.4), "red", "ball", ol="in", bias=0.5)
        c.fill(E(16, 22.2, 7.4, 4.9), "char", "flat", ol="in", bias=-2, rim=False)
        c.fill(E(16, 26, 4.2, 1.9) & E(16, 22.2, 7.4, 4.9), "flesh", "ball", ol=False)
        for s in (-1, 1):
            c.fill(P((16 + s * 4.4, 8.6), (16 + s * 6.6, 12), (16 + s * 4.4, 17), (16 + s * 2.2, 12)), "blue", "flat", ol=False, bias=0.6)
            c.rect(16 + s * 9 - (s > 0), 17 + b, 2, 1, rp("pink")[3])
    y = int(b)
    for x in (10, 13, 17, 20):
        c.stamp(x, 18 + y + (x in (10, 20)), ["tt", "tt", "t."], {"t": TEETH})
    for x in (10, 19):
        if f == 3 and not k:
            c.rect(x, 13 + y, 3, 1, BLACK)
        else:
            c.rect(x, 10 + y, 3, 4, BLACK)
            c.dot(x + 1, 11 + y, WHITE)
    with c.shifted(0, b):
        c.fill(E(16, 15.4, 2.7, 2.5), "red", "ball", bias=0.8)
    c.dot(15, 14 + y, WHITE)
    if k:
        burst(c, 16, 23, [0, 11, 7][k], 0.55, "ember", 9)
        if k == 1:
            for i, (x, yy) in enumerate(((2, 8), (5, 3), (27, 4), (29, 10), (3, 30), (28, 32), (24, 2), (8, 35))):
                dots(c, [(x, yy), (x + i % 2, yy + 1 - i % 2)], rp(("teal", "honey", "pink", "blue")[i % 4])[3])


@skin("cryomortar", "Yeti Yawn")
def yeti_yawn(c, f, k):
    q = [0, 2, 0.8][k]
    c.fill(E(16, 36, 13, 2.2), "ice", "ball", bias=-0.2)
    # furry pear of a body
    def fur(cx, y0, y1, w0, w1, n):
        pts = [(cx - w0, y0), (cx + w0, y0)]
        for i in range(1, n + 1):
            t = i / n
            w = w0 + (w1 - w0) * t
            pts += [(cx + w + 1.6, y0 + (y1 - y0) * (t - 0.25 / n)), (cx + w - 0.6, y0 + (y1 - y0) * t)]
        for i in range(n, 0, -1):
            t = i / n
            w = w0 + (w1 - w0) * t
            pts += [(cx - w + 0.6, y0 + (y1 - y0) * t), (cx - w - 1.6, y0 + (y1 - y0) * (t - 0.25 / n))]
        return P(*pts)
    c.fill(fur(16, 14 + q, 35, 9.6, 12, 4), "snow", d=6, bias=0.3, dither=0.16)
    for s in (-1, 1):
        c.fill(C([(16 + s * 9, 10 + q), (16 + s * 13, 8 + q), (16 + s * 13, 3 + q)], 2, 0.7), "bone", d=1.8, bias=0.2)
    c.fill(E(16, 12 + q, 11.6, 6.4), "snow", "ball", bias=0.7, dither=0.14)
    c.fill(E(16, 12 + q, 9, 4.6), "blue", "ball", ol="in", bias=0.2)
    c.fill(E(16, 12.2 + q, 7.8, 3.6), "void", "flat", ol="in", bias=-1.4, rim=False)
    c.fill(E(16, 14 + q, 4.6, 1.9) & E(16, 12.2 + q, 7.8, 3.6), "pink", "flat", ol=False, bias=-0.4)
    t = int(9 + q)
    for x in (10, 20):
        c.stamp(x, t, ["tt", "tt", "t."], {"t": TEETH})
    for x in (13, 17):
        c.stamp(x, t - 1, ["tt", "t."], {"t": TEETH})
    for x in (12, 19):
        c.stamp(x, t + 5, [".t", "tt"], {"t": TEETH})
    y = int(20 + q * 0.5)
    # blue face, sleepy
    c.fill(E(16, y + 3, 8.6, 4.8), "blue", "ball", ol="in", bias=0.6)
    pair(c, 10, 19, y + 1, 3, 4, shut=f == 3 and not k)
    c.fill(E(16, y + 4.4, 1.7, 1.2), "blue", "flat", ol="in", bias=-1)
    for s in (-1, 1):
        c.seg(16 + s * 3.4, y - 1.6, 16 + s * 7, y - 0.8, rp("snow")[4])
        # hands on the belly
        c.fill(E(16 + s * 6.6, 31 + BOB[f] * 0.6, 3.4, 2.8), "snow", "ball", bias=0.4)
        c.rect(16 + s * 6.6 - 2, 32 + BOB[f] * 0.6, 1, 2, rp("blue")[3])
        c.rect(16 + s * 6.6 + 0.4, 32 + BOB[f] * 0.6, 1, 2, rp("blue")[3])
        c.fill(E(16 + s * 5, 36.4, 4, 1.8), "blue", "ball", bias=0.6)
    for x, n in ((6, 3), (26, 3)):
        c.fill(P((x - 1.4, 16 + q), (x + 1.4, 16 + q), (x, 17 + q + n)), "ice", d=1.2, ol="in", bias=1.2)
    if k == 1:
        burst(c, 16, 8, 8, 0.4, "ice", 8)
    elif k == 2:
        for x, yy, r in ((12, 7, 3), (19, 5, 3.6), (16, 9, 3)):
            puff(c, x, yy, r, "snow")
    else:
        dots(c, [(12 + WOB[f], 6 - f), (19 - WOB[f], 4 + f % 3), (16, 3 + (f + 2) % 4)], WHITE)


@skin("leech", "Count Suckula")
def count_suckula(c, f, k):
    w = WOB[f]
    m = [0, 1, 0.5][k]
    top = [9.4, 8, 8.8][k]
    c.fill(E(16, 36, 12.5, 2.2), "blood", "ball", bias=-0.4)
    # cape
    c.fill(P((8, 17), (24, 17), (29, 36), (25, 34), (21, 36.6), (16, 34.6), (11, 36.6), (7, 34), (3, 36)), "robe", d=5, bias=0)
    c.fill(P((11.6, 19), (20.4, 19), (23, 34), (16, 34), (9, 34)), "red", "cyl", ol="in", bias=-0.2)
    # pale worm in evening dress
    c.fill(C([(17, 34), (19.6, 29), (13.6 - w * 0.4, 24), (16 + w * 0.6, top + 6)], 4.6, 4.6), "lilac", d=4.4, bias=0.2)
    for x0, y0, x1 in ((14, 32, 21), (13, 28, 21), (10.4, 24, 17.4)):
        c.path([(x0, y0), ((x0 + x1) / 2, y0 + 1.4), (x1, y0)], rp("lilac")[1])
    # collar
    for s in (-1, 1):
        c.fill(P((16 + s * 2, 20), (16 + s * 9, 19), (16 + s * 14, 7), (16 + s * 9, 11), (16 + s * 5, 18)), "robe", d=2, bias=0.2)
        c.fill(P((16 + s * 4, 19), (16 + s * 8.4, 17.4), (16 + s * 12.4, 9.6), (16 + s * 9, 12)), "red", "flat", ol=False, bias=0.4)
    c.fill(E(16, 21.4, 2.1, 1.9), "gold", "ball", bias=0.8)
    c.dot(16, 21, rp("red")[3])
    with c.shifted(w, 0):
        c.fill(E(16, top + 2, 8.4 + m * 0.4, 7 + m), "lilac", "ball", bias=0.5)
        # slick hair with a widow's peak
        hair = E(16, top + 1.4, 8.8 + m * 0.4, 7.2 + m) & P((6, -2), (26, -2), (25, top + 1), (20, top - 2.6), (16, top - 0.4), (12, top - 2.6), (7, top + 1))
        c.fill(hair, "char", d=2.6, ol="in", bias=0.8)
        mo = E(16, top + 4.6, 5.2 + m * 0.5, 2.9 + m)
        c.fill(mo, "blood", "flat", ol="in", bias=-2, rim=False)
        c.fill(E(16, top + 6.4 + m, 3, 1.3) & mo, "flesh", "flat", ol=False)
    x, y = int(w), int(top)
    for tx in (12, 18):
        c.rect(tx + x, y + 3 - (k > 0), 2, 2, TEETH)
        c.rect(tx + x + (tx == 18), y + 5 - (k > 0), 1, 1, TEETH)
    c.rect(15 + x, y + 3 - (k > 0), 2, 1, TEETH)
    g = rp("red")
    for ex in (11, 18):
        if f == 3 and not k:
            c.rect(ex + x, y, 3, 1, BLACK)
        else:
            c.rect(ex + x, y - 2, 3, 3, BLACK)
            c.dot(ex + 1 + x, y - 1, g[3 if not k else 4])
            c.dot(ex + 1 + x, y - 2, WHITE)
    if k:
        dots(c, [(5, 6), (27, 5), (28, 12), (4, 13)] if k == 1 else [(6, 4), (26, 3)], rp("blood")[3])
    else:
        c.dot(13 + w, y + 7 + f % 3, rp("blood")[3])
        c.stamp(1 + f % 2, 4 + BOB[f], ["v...v", "vvvvv", "..v.."] if f % 2 else ["..v..", "vvvvv", "v.v.v"], {"v": rp("robe")[4]})


@skin("totem", "Head Count")
def head_count(c, f, k):
    plinth(c, 10, 34, "stone", 2)
    y0 = -1 if k == 1 else 0
    for s in (-1, 1):
        for i, r in enumerate(("teal", "pink", "toxic")):
            a = 0.36 + i * 0.4
            c.fill(L(16 + s * 4, 9, 16 + s * 12 * math.sin(a), 11 - 9.6 * math.cos(a) + BOB[f] * 0.5, 1.7, 1.0), r, d=1.4, bias=0.4)
    # crossed bones hold the pile up
    for s in (-1, 1):
        c.fill(L(16 - s * 11, 33, 16 + s * 11, 24, 1.2), "bone", d=1.2, bias=-0.2)
        c.fill(E(16 + s * 11.6, 23.4, 1.9), "bone", "ball", bias=0.2)
        c.fill(E(16 - s * 11.4, 33.6, 1.9), "bone", "ball", bias=-0.2)

    def skull(x, y, w, h, b, tilt=0):
        c.fill(R(x - w * 0.62, y, w * 1.24, h, 2), "bone", "cyl", bias=b - 0.4)
        c.fill(E(x + tilt, y, w, h * 0.92), "bone", "ball", bias=b, dither=0.1)
    skull(16, 29, 8.6, 5.6, -0.6)
    skull(15.4, 21.4, 7.8, 5.2, -0.2)
    with c.shifted(0, y0):
        skull(16, 11.4, 9, 7, 0.4)
    # bottom one has retired, the middle one keeps an eye out
    for x in (11, 18):
        c.rect(x, 28, 3, 3, BLACK)
    c.stamp(12, 33, ["ktktktkt"], {"k": BLACK, "t": TEETH})
    for x in (10, 17):
        c.rect(x, 20, 4, 3, BLACK)
    if f != 3:
        c.rect(18 + (f == 1), 21, 2, 1, rp("teal")[4])
    c.rect(15, 24, 1, 1, BLACK)
    # war paint and fire in the top one
    g = rp("ember")
    for x in (9, 18):
        c.rect(x, 10 + y0, 5, 5, BLACK)
        if f != 3 or k:
            c.rect(x + 1, 11 + y0, 3, 3, g[2])
            c.rect(x + 1, 11 + y0 + (f % 2), 2, 2, g[4 if k else 3])
        else:
            c.rect(x + 1, 13, 3, 1, g[1])
    c.stamp(15, 15 + y0, [".k.", "k.k"][:1], {"k": BLACK})
    for x in (8, 23):
        c.rect(x, 8 + y0, 1, 3, rp("red")[3])
    c.rect(14, 6 + y0, 4, 1, rp("red")[3])
    c.rect(15, 5 + y0, 2, 4, rp("red")[3])
    if k:
        c.fill(E(16, 18.4, 4, 2.4), [BLACK] * 5, "flat", ol="in", rim=False)
        c.stamp(13, 16, ["t.tt.t"], {"t": TEETH})
        r = [0, 6, 9][k]
        for s in (-1, 1):
            for d in (0, 3):
                dots(c, [(16 + s * (r + d - 0.6), 16.4), (16 + s * (r + d), 18), (16 + s * (r + d), 19), (16 + s * (r + d - 0.6), 20.6)], g[3 + (d > 0) * -1])
    else:
        c.stamp(11, 17, ["ktktktktkt"], {"k": BLACK, "t": TEETH})


# ---- more rares -----------------------------------------------------------------------------

@skin("railgun", "French Resistance")
def french_resistance(c, f, k):
    c.fill(R(4.6, 32, 22.8, 5.4, 2), "wood", "hcyl", bias=0.3)
    for i in range(7):
        c.rect(6 + i * 3, 33 + i % 2 * 2, 3, 2, rp("red" if i % 2 else "white")[3])
    glow = [2, 3, 4, 3][f] if not k else 4
    c.fill(R(13.4, 5, 5.2, 22), "blue", "flat", bias=-1)
    for i, y in enumerate(range(6, 24, 3)):
        r = rp(("blue", "white", "red")[i % 3])
        c.rect(14, y, 4, 2, r[max(1, glow - (i + f) % 3)])
    # day-old baguettes, harder than steel
    for s in (-1, 1):
        x = 16 + s * 6.4
        c.fill(L(x, 28, x + s * 0.6, 5.4, 3.1, 2.7), "sand", d=3, bias=-0.1, dither=0.14)
        for y in (6, 11, 16, 21):
            c.fill(L(x - 1.8, y + 2.6, x + 1.8, y, 0.9), "bone", "flat", ol=False, bias=1)
            c.seg(x - 1.8, y + 3.6, x + 2, y + 1.2, rp("sand")[1])
    # the eye of a camembert
    c.fill(E(16, 26.4, 6.4, 5.8), "white", "ball", bias=0.2)
    c.fill(E(16, 26.8, 3.9, 3.4), "ice", "ball", ol="in", bias=0.6)
    if f == 3 and not k:
        c.rect(13, 27, 7, 1, BLACK)
    else:
        c.flat(E(16, 27, 1.7, 1.9), WHITE if k else BLACK)
        c.dot(14, 25, WHITE)
    for s in (-1, 1):
        c.fill(C([(16, 31.4), (16 + s * 4, 32), (16 + s * 7, 29.6)], 1.3, 0.6), "char", d=1.3, bias=0.6)
    # beret
    c.fill(E(15, 20.4, 7.2, 2.8) | E(12, 19.4, 4.4, 2.4), "void", "ball", bias=1)
    c.rect(15, 17, 1, 2, rp("void")[4])
    if k:
        def beam():
            w = [0, 3, 1.4][k]
            for dx, r in ((-w, "blue"), (w / 3, "red")):
                c.fill(R(16 + dx, 1, w * 2 / 3, 18), [rp(r)[3]] * 5, "flat", ol=False, rim=False)
            c.fill(R(16 - w / 3, 1, w * 2 / 3, 18), [WHITE] * 5, "flat", ol=False, rim=False)
        c.post.append(beam)
        burst(c, 16, 5, [0, 7, 4][k], 0.3, "white", 6)
        dots(c, [(3, 9), (28, 12), (4, 20), (29, 24)], rp("sand")[4])


@skin("prism", "Pyramid Scheme")
def pyramid_scheme(c, f, k):
    c.fill(E(16, 35.8, 13.6, 2.6), "sand", "ball", bias=-0.2)
    # a heap of other people's savings
    for x, y in ((6, 34), (10, 35.6), (22, 35.4), (26, 34), (16, 36)):
        c.fill(E(x, y, 2.4, 1.6), "gold", "ball", bias=0.8)
    b = BOB[f]
    with c.shifted(0, b):
        a, l, r, m = (16, 2.6), (2.8, 29), (29.2, 29), (19, 32)
        c.fill(P(a, r, m, l), "sand", "flat", rim=False)
        c.fill(P(a, m, l), "sand", "flat", ol=False, bias=1, rim=False)
        c.fill(P(a, r, m), "brick", "flat", ol=False, bias=-0.2, rim=False)
        sd, br = rp("sand"), rp("brick")
        for i, y in enumerate((13, 17, 21, 25, 28.4)):
            t = (y - 2.6) / 26.4
            xl, xm, xr = 16 - 13.2 * t, 16 + 2.8 * t, 16 + 13 * t
            c.seg(xl + 1, y, xm, y + 2.4 * t, sd[2])
            c.seg(xm, y + 2.4 * t, xr - 1, y, br[1])
            for j in range(1 + i):
                xx = xl + (xm - xl) * (j + 0.5 + 0.3 * (i % 2)) / (1 + i)
                c.seg(xx, y - 3, xx, y, sd[2])
        # glass capstone does the actual work
        c.fill(P(a, (20.6, 11.8), (17, 13), (11.4, 11.8)), "ice", "flat", ol="in", bias=0.4 + (f % 2) * 0.6 + (1 if k else 0), rim=False)
        for i, col in enumerate(("red", "honey", "toxic", "blue", "purple")):
            c.fill(P(a, (17 + i * 0.8, 12.8 - i * 0.2), (17.8 + i * 0.8, 12.6 - i * 0.2)), col, "flat", ol=False, bias=0.9, rim=False)
    y = int(b)
    pair(c, 10, 17, 18 + y, 3, 4, shut=f == 3 and not k)
    if k:
        c.rect(13, 24 + y, 4, 2, BLACK)
        c.rect(13, 24 + y, 4, 1, TEETH)
        burst(c, 16, 6, [0, 6, 4][k], 0.3, "white", 8, 0)
    else:
        c.stamp(12, 24 + y, ["k....k", ".ktkk."], {"k": BLACK, "t": rp("gold")[3]})
    for i, (x, yy) in enumerate(((5, 9), (26, 8), (28, 17), (3, 18))):
        if (i + f) % 4 < 2:
            sparkle(c, x, yy, [rp("honey")[4], rp("ice")[4], rp("gold")[4], WHITE][i], 1 + i % 2)


@skin("stormcloud", "Baa-d Weather")
def baad_weather(c, f, k):
    c.fill(E(16, 36, 11, 2), "grass", "ball", bias=0.4)
    c.fill(R(13.4, 24, 5.2, 12, 0.6), "wood", "cyl", bias=0.2)
    for s in (-1, 1):
        c.fill(R(16 + (4 if s > 0 else -12), 28, 8, 2.8, 0.4), "wood", "hcyl", bias=0.3)
    c.seg(15, 30, 15, 35, rp("wood")[1])
    x = WOB[f] * 0.6
    with c.shifted(x, 0):
        # legs that gave up on the ground
        for i, lx in enumerate((8, 12, 20, 24)):
            c.fill(R(lx - 1.2, 18, 2.4, 6.4 + (f + i) % 2 * 0.8, 0.6), "char", "cyl", bias=0.2)
        wool = U(E(7.6, 14, 5.6, 5), E(12, 8, 6, 5.2), E(20, 7.6, 6, 5.2), E(24.6, 13.4, 5, 5), E(10, 18, 5.4, 3.8), E(22, 18, 5.4, 3.8), E(16, 14, 9, 7))
        c.fill(wool, "snow", d=5, bias=0.5 + (0.8 if k == 1 else 0), dither=0.16)
        c.tint(wool & S(lambda u, v: v > 18.6), "blue")
        for p in (((5, 12), (7, 11), (8, 13)), ((11, 5), (13, 4), (14, 6)), ((20, 5), (22, 4.6), (23, 6)), ((25, 11), (27, 12), (26, 14))):
            c.path(p, rp("snow")[2])
        for s in (-1, 1):
            c.fill(P((16 + s * 5, 11), (16 + s * 10, 11.6), (16 + s * 8, 15)), "brown", d=1.6, bias=1)
        c.fill(E(16, 14, 6.4, 6.6), "brown", "ball", bias=1.1)
        c.fill(U(E(13.6, 8.4, 2.6, 2), E(18.4, 8.4, 2.6, 2), E(16, 7.4, 2.8, 2.2)), "snow", d=2, bias=0.9)
    ex = int(math.floor(x + 0.5))
    grump(c, 11 + ex, 12, -1, f == 3 and not k, "brown")
    grump(c, 17 + ex, 12, 1, f == 3 and not k, "brown")
    if k:
        c.rect(14 + ex, 17, 4, 2, rp("blood")[1])
        c.rect(14 + ex, 17, 4, 1, TEETH)
        bolt(c, [(8, 20), (5, 25), (9, 27), (5, 34)] if k == 1 else [(24, 20), (28, 25), (23, 27), (27, 34)], "honey", 1.3)
        bolt(c, [(24, 20), (22, 24), (26, 26)] if k == 1 else [(8, 20), (10, 24), (6, 26)], "honey", 0.8)
    else:
        c.stamp(14 + ex, 18, ["p..p", ".pp."], {"p": rp("pink")[3]})
        for i, (rx, ry) in enumerate(((4, 21), (10, 26), (22, 25), (28, 20), (26, 32), (5, 31))):
            yy = ry + (f * 2 + i) % 4
            dots(c, [(rx, yy), (rx, yy + 1)], rp("ice")[3])


@skin("beehive", "Buzz Skull")
def buzz_skull(c, f, k):
    c.fill(E(16, 36, 12.6, 2.2), "dirt", "ball")
    q = [0, 0.8, 0.4][k]
    # jaw, then the cranium
    c.fill(R(8, 26, 16, 9.6, 3), "bone", "cyl", bias=-0.2)
    c.fill(E(16, 18, 12.2 + q * 0.5, 11.6 + q * 0.4), "bone", "ball", dither=0.12, bias=0.2)
    # broken top, full of comb
    c.fill(P((6, 11), (9, 12), (11, 9.6), (14, 12.4), (17, 10), (20, 12.6), (22.6, 9.8), (26, 11.4), (25, 2), (7, 2)) & E(16, 16, 12, 12.4), "honey", "ball", ol="in", bias=0.6)
    hn = rp("honey")
    for j in range(3):
        for i in range(5):
            x, y = 7 + i * 4 + (j % 2) * 2, 5 + j * 3
            if c.get(x, y) in hn and c.get(x + 1, y + 1) in hn:
                c.rect(x, y, 2, 2, hn[0 if (i + j + f) % 5 else 4])
    c.path([(26, 15), (24, 17), (25, 19), (23, 21)], rp("bone")[1])
    # sockets: one tenant each
    for x in (10.6, 21.4):
        c.fill(E(x, 20.4, 3.9, 4), "char", "flat", ol="in", bias=-2, rim=False)
    if f == 3 and not k:
        c.rect(9, 21, 3, 1, hn[3])
        c.rect(20, 21, 3, 1, hn[3])
    else:
        for x in (9, 20):
            c.rect(x, 18, 3, 4, WHITE)
            c.rect(x + 1, 19, 2, 2, BLACK)
    c.fill(P((16, 23), (18, 26.6), (14, 26.6)), "char", "flat", ol=False, bias=-2)
    c.rect(9, 30, 14, 1, BLACK)
    for x in (10, 13, 16, 19, 22):
        c.rect(x, 28, 1, 5, rp("bone")[1])
    for x, y, n in ((10, 24, 4 + f % 2), (22.4, 24, 2.6), (6, 12, 5), (19.6, 30.6, 3 + f % 2)):
        c.fill(L(x, y, x, y + n, 1.1, 1.4), "honey", "flat", ol="in", bias=1.2)
    bees = [((4, 8), (27, 6), (28, 25)), ((3, 10), (28, 8), (27, 27)), ((4, 12), (26, 5), (29, 26)), ((5, 10), (25, 4), (28, 24))][f]
    if k:
        bees = [((3, 8), (28, 5), (28, 14), (3, 25), (10, 4)), ((2, 4), (29, 2), (29, 10), (2, 22), (7, 2))][k - 1]
    for i, (x, y) in enumerate(bees):
        bee(c, x, y, (i + f) % 2)


@skin("vault", "House Always Wins")
def house_always_wins(c, f, k):
    c.fill(E(16, 35.6, 13.4, 2.8), "gold", "ball", dither=0.2)
    # lever
    ly = [12, 13, 16, 13][f]
    c.fill(L(27.4, 21, 28.6, ly, 1), "iron", d=1.1, bias=0.6)
    c.fill(E(28.4, ly - 1, 1.9), "red", "ball", bias=0.8)
    c.fill(R(4, 8, 23, 28, 3), "red", "cyl", bias=0.2)
    c.fill(R(6, 34.4, 19, 3, 1), "iron", "hcyl", bias=0)
    # bulbs over the door
    c.fill(R(6, 2.4, 19, 7, 3.4), "honey", "hcyl", bias=0.2)
    c.stamp(8, 4, ["kkk.kkk.kkk", "..k...k...k", ".k...k...k.", ".k...k...k."], {"k": rp("red")[1]})
    for i, x in enumerate((6, 10, 14, 18, 22, 25)):
        c.dot(x, 9, WHITE if (i + f) % 2 else rp("honey")[1])
        c.dot(x, 2, WHITE if (i + f) % 2 == 0 else rp("honey")[1])
    # reels: two eyes and bad luck
    c.fill(R(5.6, 11.4, 20, 10, 1.4), "brass", "flat", ol="in", bias=0.6)
    for i, x in enumerate((7, 13, 19)):
        c.fill(R(x, 13, 5, 7), "white", "hcyl", ol="in", bias=0.4)
    for x in (7, 19):
        if f == 3:
            c.rect(x, 16, 5, 1, BLACK)
        else:
            c.rect(x + 1, 14, 3, 5, BLACK)
            c.rect(x + 1 + (f == 1), 15, 2, 3, rp("purple")[3])
            c.dot(x + 1 + (f == 1), 15, rp("purple")[4])
    c.stamp(13, 14, [["..g..", ".grg.", "..g..", "g...g"], ["..l..", ".l.l.", "rr.rr", "rr.rr"], ["kkkk.", "kwkw.", "kkkk.", ".kk.."], ["..l..", ".l.l.", "rr.rr", "rr.rr"]][f],
            {"g": rp("gold")[2], "r": rp("red")[2], "l": rp("leaf")[2], "k": rp("char")[1], "w": WHITE})
    # payout tray, hungry
    c.fill(E(15.6, 27.6, 8, 4 + BOB[f] * 0.4), [BLACK] * 5, "flat", ol="in", rim=False)
    c.fill(C([(15.6, 28), (18, 30), (17.4, 33), (19 + WOB[f], 36)], 2.2, 1.6), "pink", d=2, ol="in", bias=0.2)
    c.stamp(9, 24, [".ttt.tt.ttt.t", "..t..tt..t..."], {"t": rp("gold")[4]})
    for x, y in ((4, 34.6), (8, 36.4), (12, 36.4), (25, 35.4), (28, 35), (22, 37)):
        c.fill(E(x, y, 2, 1.5), "gold", "ball", ol="in", bias=0.8)
    sparkle(c, *((6, 34), (27, 34), (11, 35), (24, 11))[f], WHITE)


# ---- epics ----------------------------------------------------------------------------------

@skin("dragonhead", "Fossil Fuel")
def fossil_fuel(c, f, k):
    # oil and a ribcage
    c.fill(E(16, 35.6, 13, 2.8), "void", "ball", bias=0.4)
    c.fill(R(14, 22, 4, 13), "bone", "cyl", bias=-0.4)
    for i, y in enumerate((25, 28.4, 31.8)):
        for s in (-1, 1):
            c.fill(C([(16, y), (16 + s * (6.4 + i), y - 0.4), (16 + s * (6.6 + i), y + 3.4)], 1.4, 0.8), "bone", d=1.3, bias=0.1)
    j = [0, 4, 3][k]
    b = BOB[f] * 0.6 - (1 if k else 0)
    with c.shifted(0, b):
        # frill
        fr = U(E(16, 11.4, 13.6, 10), R(5, 10, 22, 6, 3))
        c.fill(fr, "bone", d=3, bias=-0.6)
        for i in range(7):
            a = math.pi + i * math.pi / 6
            c.fill(P((16 + 12.4 * math.cos(a) - 1.6, 11 + 8.6 * math.sin(a)), (16 + 14.2 * math.cos(a), 11.4 + 10.2 * math.sin(a)), (16 + 12.4 * math.cos(a) + 1.6, 11 + 8.6 * math.sin(a))), "bone", "flat", ol="in", bias=0.6)
        for s in (-1, 1):
            c.fill(E(16 + s * 8, 8, 2.4, 2.8), "ash", "flat", ol="in", bias=-1)
        if k:
            c.fill(R(10.4, 21 + j, 11.2, 4, 2), "bone", "cyl", bias=-0.2)
            c.fill(E(16, 20 + j * 0.7, 5.6, 4.4), "ember", "flat", ol="in", bias=1.2, rim=False)
        c.fill(U(E(16, 13, 8.4, 7.4), R(10, 13, 12, 8.4, 3)), "bone", "ball", bias=0.5, dither=0.1)
        for s in (-1, 1):
            c.fill(C([(16 + s * 5, 9), (16 + s * 7, 5), (16 + s * 11, 1.8)], 1.9, 0.5), "bone", d=1.8, bias=1)
        c.fill(P((14, 14.6), (16, 9.6), (18, 14.6)), "bone", d=1.8, bias=1)
        for s in (-1, 1):
            c.flat(E(16 + s * 2, 18, 0.9, 1.2), BLACK)
        c.path([(11, 7), (12.6, 9), (12, 11)], rp("bone")[1])
    y = int(math.floor(11 + b))
    for x in (9, 19):
        c.rect(x, y, 4, 4, BLACK)
        if f != 3 or k:
            c.rect(x + 1, y + 1, 2, 2, rp("ember")[3])
            c.dot(x + 1, y + 1, rp("ember")[4])
        else:
            c.rect(x + 1, y + 3, 2, 1, rp("ember")[1])
    ty = int(math.floor(20 + b))
    if k:
        c.stamp(10, ty, ["tt.t..t.tt", ".t......t."], {"t": TEETH})

        def fire():
            w = [0, 10, 13][k]
            for q, n in ((1, 2), (0.7, 3), (0.4, 4)):
                c.flat(P((16 - 3 * q, 22), (16 + 3 * q, 22), (16 + w * q, 36), (16 + w * q * 0.5, 34), (16 + w * q * 0.2, 38), (16 - w * q * 0.3, 35), (16 - w * q * 0.6, 38), (16 - w * q, 35)), rp("ember")[n])
        c.post.append(fire)
    else:
        c.rect(10, ty, 12, 1, rp("bone")[0])
        c.stamp(10, ty + 1, ["t.tt.tt.tt.t"], {"t": TEETH})
        for s in (-1, 1):
            q = (f + (s > 0)) % 4
            c.post.append(lambda s=s, q=q: c.flat(E(16 + s * (5 + q * 1.6), 18 - q * 3, 0.8 + q * 0.3), rp("ash")[4 - (q > 1)]))


@skin("timespire", "Five More Minutes")
def five_more_minutes(c, f, k):
    # a pillow too comfortable to leave
    c.fill(U(R(4, 31, 24, 5.6, 2.8), P((2, 30), (8, 32), (6, 36)), P((30, 30), (24, 32), (26, 36)), P((1.8, 37.4), (8, 33), (8, 36.8)), P((30.2, 37.4), (24, 33), (24, 36.8))), "lilac", d=3, bias=0.4)
    for x in (9, 14, 19):
        c.rect(x, 34, 2, 1, rp("purple")[3])
    for s in (-1, 1):
        c.fill(L(16 + s * 6, 27, 16 + s * 8.6, 32, 1.7), "iron", d=1.6, bias=0.4)
    sh = (0, 0, 0, 0)[f] + ((-1, 1)[k - 1] if k else 0)
    with c.shifted(sh, 0):
        # bells and hammer
        for s in (-1, 1):
            c.fill(E(16 + s * 7.4, 7.4, 4.8, 4.2) & S(lambda x, y, s=s: y < 9.6 + s * (x - 16) * 0.1), "brass", "ball", bias=0.6)
            c.fill(E(16 + s * 7.6, 3, 1.1), "brass", "ball", bias=0.8)
        c.fill(R(15, 2.6, 2, 6), "iron", "cyl", bias=0.6)
        c.fill(R(12.6 + WOB[f] * 0.6, 2, 6.8, 2.6, 1), "iron", "hcyl", bias=0.6)
        c.fill(E(16, 19, 11.2, 11), "teal", "ball", bias=0.4)
        c.fill(E(16, 19, 8.8, 8.6), "bone", "ball", ol="in", bias=0.9 if not k else 1.8)
        br = rp("teal")[0]
        for i in range(12):
            a = i * math.pi / 6
            c.ldot(16 + 7.6 * math.cos(a), 19 + 7.4 * math.sin(a), br if i % 3 == 0 else rp("bone")[2])
        # nightcap
        c.fill(C([(13, 8.4), (6, 6.4), (3.6, 10), (4 + WOB[f] * 0.4, 14)], 3, 1.3), "blue", d=2.6, bias=0.5)
        c.fill(L(8.6, 12.2, 19, 8.6, 1.6), "white", d=1.6, bias=0.3)
        c.fill(E(4 + WOB[f] * 0.4, 16, 2), "white", "ball", bias=0.6)
    x = int(sh)
    if k:
        pair(c, 11 + x, 18 + x, 15, 3, 4)
        c.fill(E(16 + x, 24, 2.6, 2), [BLACK] * 5, "flat", ol=False)
    else:
        # half open, at best
        for ex in (11, 18):
            c.rect(ex, 18, 3, 1, BLACK)
            if f in (1, 2):
                c.rect(ex, 19, 3, 1, BLACK)
        c.fill(E(21, 23.4, 1 + f * 0.4), "ice", "ball", ol="in", bias=0.8)
        z = rp("ghost")[4]
        dots(c, [(26, 11 - f), (27, 11 - f), (28, 11 - f), (27, 12 - f), (26, 13 - f), (27, 13 - f), (28, 13 - f)], z)
    a = [-2.1, -1.8, -1.35, -1.0][f] - (k * 1.9)
    ir = rp("iron")[0]
    c.seg(16, 20, 16 + 5.4 * math.cos(a), 20 + 4.6 * math.sin(a), ir)
    c.seg(16, 20, 19, 22.6, ir)
    c.rect(15 + x, 19, 2, 2, rp("red")[2])
    n = 7
    for i in range(n):
        u = (f + k * 2) * math.pi / 14 * (-1 if k else 1) + i * 2 * math.pi / n
        px, py = 16 + 13.4 * math.cos(u), 27 + 3 * math.sin(u)
        if math.sin(u) > -0.2:
            r = rp("ghost" if not k else "honey")
            dots(c, [(px, py), (px + 1, py)], r[4])
            dots(c, [(px, py + 1)], r[3])
    if k:
        r = [0, 13, 14.4][k]
        dots(c, [(16 + r * math.cos(t * 0.3), 18 + r * math.sin(t * 0.3)) for t in range(21) if t % 4 != 3], rp("ghost")[4])


@skin("reaper", "Doctor's Orders")
def doctors_orders(c, f, k):
    c.fill(E(16, 36, 13, 2.4), "stone", "ball", bias=-0.4)
    b = BOB[f] * 0.6
    if k != 1:
        c.fill(L(26, 34, 24, 5, 0.9), "char", d=1.4, bias=1)
        c.fill(P((25.4, 3.2), (17, 1.8), (9, 4.8), (5.2, 10.6), (12, 7.2), (19, 6.4), (25.4, 7.4)), "iron", d=2, bias=0.9)
    coat = P((10, 18), (22, 18), (25.4, 36), (6.6, 36))
    c.fill(coat, "teal", d=5, bias=-0.2)
    c.seg(16, 20, 16, 35, rp("teal")[0])
    for y in (23, 27, 31):
        c.dot(14, y, rp("brass")[4])
        c.dot(18, y, rp("brass")[2])
    c.fill(R(8.6, 28, 14.8, 2), "char", "cyl", ol="in", bias=0.4)
    # bag of leeches and a bottle
    c.fill(R(18.4, 29.4, 6, 4.6, 1), "wood", "cyl", ol=True, bias=0.4)
    c.rect(21, 31, 1, 3, rp("red")[3])
    c.rect(20, 32, 3, 1, rp("red")[3])
    with c.shifted(0, b):
        c.fill(P((8.6, 18.6), (16, 15.4), (23.4, 18.6), (24.4, 23), (16, 21), (7.6, 23)), "teal", d=2.4, bias=0.2)
        c.fill(E(16, 13.4, 7, 6.6), "char", "ball", bias=0.6)
        # beak
        c.fill(E(16, 13.4, 5.8, 5.2), "bone", "ball", ol="in", bias=0.3)
        c.fill(P((11.6, 14), (20, 13.6), (18, 18), (13, 26.4), (11.8, 20)), "bone", d=2.6, bias=1)
        c.seg(13, 18, 13, 25, rp("bone")[1])
        for yy in (18, 21):
            c.seg(12.6, yy, 15.6, yy - 0.4, rp("bone")[1])
        c.fill(P((11, 8), (12, 2.4), (20, 2.4), (21, 8)), "char", "cyl", bias=0.5)
        c.fill(E(16, 8, 11.4, 2.3), "char", "hcyl", bias=0.8)
        c.fill(R(11.2, 5.4, 9.8, 1.8), "red", "cyl", ol=False, bias=0)
    y = int(11 + b)
    g = rp("soul")
    for x in (11, 17):
        c.fill(E(x + 1.9, y + 1.9, 2.5), "brass", "flat", ol="in", bias=0.4)
        if f == 3 and not k:
            c.rect(x, y + 1, 4, 2, g[1])
        else:
            c.rect(x, y + 1, 4, 2, g[3])
            c.rect(x + 1, y, 2, 4, g[3])
            c.dot(x + 1, y + 1, WHITE)
    if k != 1:
        c.fill(E(24.6, 22, 2, 1.8), "char", "ball", bias=1)
    # medicine, probably
    c.fill(R(5.6, 20.4, 4, 5, 1.4), "soul", "cyl", bias=0.2 + (f % 2) * 0.6)
    c.fill(R(6.4, 18.4, 2.4, 2.2), "wood", "cyl", bias=0.4)
    c.fill(E(8.6, 25.4, 2, 1.7), "char", "ball", bias=1)
    if k == 1:
        c.fill(L(26, 20, 12, 30, 0.9), "char", d=1.4, bias=1)
        c.fill(P((13.4, 27), (3, 22), (2.4, 30), (6, 36), (6, 30), (12, 32)), "iron", d=2, bias=1)
        dots(c, [(27 - i * 0.9, 8 + (i - 8) ** 2 * 0.06) for i in range(26)], g[4])
        dots(c, [(27 - i * 0.9, 9 + (i - 8) ** 2 * 0.06) for i in range(26)], g[3])
    else:
        x, yy = [(4, 17), (3, 14), (4, 11), (3, 8)][f]
        dots(c, [(x, yy), (x + 1, yy), (x, yy + 1), (x + 1, yy + 1)], g[3])
        dots(c, [(x + 1, yy + 3)], g[4])


@skin("gravwell", "Spin Cycle")
def spin_cycle(c, f, k):
    sh = WOB[f] * 0.5 if not k else (-1, 1)[k - 1]
    for x in (6, 22):
        c.fill(R(x, 35, 4, 2.6), "char", "flat", bias=0.4)
    with c.shifted(sh, 0):
        c.fill(R(3, 4, 26, 32, 2), "white", "cyl", bias=0.1)
        c.fill(R(3, 4, 26, 5.6, 2), "white", "hcyl", ol="in", bias=0.6)
        c.fill(E(8, 6.8, 1.9), "red", "ball", ol="in", bias=0.4)
        c.fill(R(12, 5.6, 8, 2.6, 0.6), "char", "flat", ol="in", bias=-1)
        for i, x in enumerate((23, 26)):
            c.ldot(x, 7, rp(("toxic", "ember")[(i + f) % 2])[3])
        c.ldot(13 + (f * 2) % 7, 6.6, rp("red")[4])
        c.ldot(14 + (f * 2) % 5, 6.6, rp("red")[3])
    cx, cy = 16 + sh, 21.6
    R0 = 10
    pr = rp("purple")
    c.fill(E(cx, cy, 12, 11.8), "iron", "ball", bias=0.6)

    def swirl(x, y):
        dx, dy = x - cx, (y - cy) * 1.04
        d = math.hypot(dx, dy)
        return d, (math.atan2(dy, dx) + d * 0.42 - (f + k * 1.4) * math.pi / 4) % math.pi
    c.fill(E(cx, cy, R0, R0 * 0.96), "void", "flat", ol="in", rim=False)
    inside = lambda q, a: S(lambda x, y: swirl(x, y)[0] < R0 * q and swirl(x, y)[1] < a)
    c.flat(inside(0.98, 1.75), pr[1])
    c.flat(inside(0.94, 1.15), pr[2])
    c.flat(inside(0.86, 0.62), pr[3])
    # laundry from several dimensions
    for i, r in enumerate(("red", "teal", "honey")):
        u = (f + k * 1.5) * math.pi / 4 + i * 2.1
        x, y = cx + 7.4 * math.cos(u), cy + 7 * math.sin(u)
        c.fill(L(x - 1.2, y - 0.8, x + 1.2, y + 0.8, 1.2), r, "flat", ol=False, bias=0.8)
    q = [4.6, 6, 5.2][k]
    c.flat(E(cx, cy, q + 1, q * 0.95 + 1), pr[4] if k else pr[3])
    c.flat(E(cx, cy, q, q * 0.95), BLACK)
    y, x0 = int(cy - 2), int(math.floor(sh + 0.5))
    if f == 3 and not k:
        c.rect(12 + x0, y + 2, 3, 1, WHITE)
        c.rect(17 + x0, y + 2, 3, 1, WHITE)
    else:
        for x in (12, 17):
            c.rect(x + x0, y, 3, 3, WHITE)
            c.dot(x + 1 + x0, y + 1, BLACK)
    c.path([(8 + sh, 18), (9.6 + sh, 14.8), (12 + sh, 13)], WHITE)
    # leaking foam
    for x, r in ((6, 2.6), (10, 2), (26, 2.4), (22.6, 1.8)):
        c.fill(E(x, 36 - r * 0.4, r, r * 0.9), "snow", "ball", bias=0.8)
    for i, (x, yy) in enumerate(((4, 3), (27, 2), (20, 1))):
        q = (f + i) % 4
        c.fill(E(x + WOB[q] * 0.5, max(2.4, yy + 3 - q), 1.3), "ice", "ball", bias=0.8)


# ---- legendaries ----------------------------------------------------------------------------

@skin("sunforge", "Flower Power")
def flower_power(c, f, k):
    c.fill(P((8, 31), (24, 31), (22, 37.4), (10, 37.4)), "blue", "cyl", bias=0.5)
    c.fill(R(6.6, 29.4, 18.8, 3, 1), "gold", "cyl", bias=0.4)
    c.stamp(12, 34, ["g.g.g.g", ".g.g.g."], {"g": rp("gold")[3]})
    c.fill(R(14.6, 22, 2.8, 8.4), "green", "cyl", bias=0.5)
    for s in (-1, 1):
        c.fill(P((16, 29), (16 + s * 6, 23.6 - WOB[f] * s * 0.6), (16 + s * 12.6, 25 + WOB[f] * s * 0.6), (16 + s * 8, 29)), "green", d=2.4, bias=0.5)
        c.seg(16 + s * 3, 27.6, 16 + s * 10, 25.4, rp("green")[1])
    cy = 13.4 + BOB[f] * 0.6
    a0 = (f + k * 1.5) * math.pi / 40
    gain = [0, 1, 0.5][k]
    for ring, (n, q0, w, r, bi) in enumerate(((11, 12.6, 2.6, "ember", 0.2), (11, 11.4, 2.5, "honey", 0.8))):
        for i in range(n):
            a = a0 + (i + 0.5 * ring) * 2 * math.pi / n
            ux, uy = math.cos(a), math.sin(a)
            q = min(q0 + gain, 11.8 / max(0.01, abs(uy)))
            c.fill(U(L(16 + 6 * ux, cy + 6 * uy, 16 + (q - 2.4) * ux, cy + (q - 2.4) * uy, w * 0.8, w * 0.75), P((16 + (q - 3) * ux - w * 0.7 * uy, cy + (q - 3) * uy + w * 0.7 * ux), (16 + q * ux, cy + q * uy), (16 + (q - 3) * ux + w * 0.7 * uy, cy + (q - 3) * uy - w * 0.7 * ux))),
                   r, "flat", ol="in" if ring else True, bias=bi + (0.6 if uy < 0 else -0.2))
    c.fill(E(16, cy, 7.8), "brown", "ball", bias=0.7, dither=0.2)
    br = rp("brown")
    for x, y in ((10, -3), (12, -6), (16, -7), (20, -6), (22, -3), (10, 3), (22, 3), (13, 6), (19, 6)):
        c.ldot(x, y + cy, br[4])
        c.ldot(x + 1, y + cy + 1, br[1])
    y = int(cy - 3)
    if f == 3 and not k:
        pair(c, 11, 18, y, 3, 4, shut=True)
    else:
        for x in (11, 18):
            c.rect(x, y, 3, 4, BLACK)
            c.dot(x + 1, y + 1, WHITE)
            if k:
                c.rect(x, y, 3, 4, rp("ember")[4])
                c.rect(x + 1, y + 1, 1, 2, WHITE)
    for x in (9, 21):
        c.rect(x, y + 5, 2, 1, rp("pink")[2])
    if k:
        c.flat(E(16, y + 7, 2.6, 2), BLACK)
        c.rect(15, y + 6, 2, 1, TEETH)
        burst(c, 16, 26, [0, 8, 5][k], 0.4, "ember", 8)
    else:
        c.stamp(13, y + 5, ["k....k", ".kttk."], {"k": BLACK, "t": TEETH})
    for i, (x, yy) in enumerate(((4, 27), (28, 30), (3, 35))):
        q = (f + i) % 4
        dots(c, [(x, yy - q)], rp("honey")[4 - q // 2])


@skin("worldtree", "Cherry Bomb")
def cherry_bomb(c, f, k):
    w = WOB[f] * 0.5
    for pts in ([(13, 31), (7, 33), (2.8, 36.6)], [(19, 31), (25, 33), (29, 36.6)], [(15, 32), (12, 36), (9, 37)], [(17, 32), (20, 36), (23, 37)]):
        if k:
            pts = [pts[0], (pts[1][0], pts[1][1] - 2.4), (pts[2][0], pts[2][1] - [0, 5, 2][k])]
        c.fill(C(pts, 2.6, 1), "ash", d=2, bias=0.4)
    c.fill(P((11, 18), (21, 18), (20.4, 27), (23, 35), (9, 35), (11.6, 27)), "ash", "cyl", bias=0.7)
    c.fill(R(10.4, 30, 11.2, 2), "red", "cyl", ol="in", bias=0.4)
    c.fill(P((15, 31), (17, 31), (19, 35.4), (16.6, 34), (13.4, 35.4)), "red", "flat", ol="in", bias=0.6)
    for x, y, rx, ry, b in ((7, 15, 5.2, 4.8, -0.2), (25, 15, 5, 4.8, -0.4), (10, 8.4, 6, 5.4, 0.4), (22, 8.4, 6, 5.4, 0), (16, 7, 7.4, 4.8, 0.8), (12, 15.4, 6, 4.6, 0.5), (20.6, 15.6, 6, 4.6, 0.2)):
        c.fill(E(x + w * (1 if y < 12 else 0.4), y, rx, ry), "pink", "ball", ol="in", dither=0.2, bias=b + 0.4)
    for x, y in ((8, 6), (13, 3), (19, 4), (5, 12), (14, 13), (23, 12)):
        c.stamp(int(x + w), y, [".w.", "wpw", ".w."], {"w": WHITE, "p": rp("pink")[3]})
    # cherries with opinions: pairs of lit bombs
    for i, (x, y) in enumerate(((8, 18.6), (24.4, 18), (19.6, 11))):
        g = rp("leaf")
        c.path([(x - 1.6 + w, y), (x + w, y - 4), (x + 2 + w, y - 1)], g[2])
        for dx, dy in ((-1.8, 0.6), (2, 0)):
            c.fill(E(x + dx + w, y + dy, 2.1), "char" if dx < 0 else "red", "ball", bias=0.8)
            c.ldot(x + dx - 0.8 + w, y + dy - 0.9, WHITE)
        s = (f + i) % 3
        dots(c, [(x + w, y - 5), (x + w + (s == 1) - (s == 2), y - 6)], rp("ember")[4 if s else 3])
    pair(c, 12, 17, 23, 3, 4, shut=f == 3 and not k, col=BLACK)
    ah = rp("ash")
    c.seg(11, 21, 14, 22, ah[0])
    c.seg(20, 21, 17, 22, ah[0])
    if k:
        c.flat(E(16, 29, 2.4, 1.6), BLACK)
        burst(c, 24, 18, [0, 5, 3][k], 0.4, "ember", 7)
        burst(c, 8, 18, [0, 3.4, 4.4][k], 0.4, "ember", 7)
    else:
        c.stamp(14, 28, ["kkkk"], {"k": BLACK})
    for i, (x, y) in enumerate(((4, 23), (28, 24), (26, 21), (5, 28))):
        q = (f + i) % 4
        dots(c, [(x + WOB[q], y + q), (x + 1 + WOB[q], y + q)][:1 + i % 2], rp("pink")[3 + (q < 2)])


@skin("the_eye", "Misfortune Teller")
def misfortune_teller(c, f, k):
    cy = 14.2
    # velvet cloth with stars
    c.fill(P((7, 27), (25, 27), (30, 37.4), (26, 36), (22, 37.6), (16, 36.2), (10, 37.6), (6, 36), (2, 37.4)), "crimson", d=4, bias=0.4)
    for x, y in ((9, 32), (22, 31), (16, 34), (26, 34), (5, 35)):
        c.rect(x, y, 1, 1, rp("gold")[4])
    c.fill(P((8, 28.4), (24, 28.4), (21, 24), (11, 24)), "gold", "cyl", bias=0.2)
    for s in (-1, 1):
        c.fill(C([(16 + s * 5, 27), (16 + s * 11, 25), (16 + s * 11, 20)], 1.7, 0.7), "gold", d=1.6, bias=0.5)
    c.fill(E(16, 26.4, 2), "teal", "ball", ol="in", bias=0.8)
    c.fill(E(16, cy, 12, 11.8), "purple", "ball", bias=0.2, dither=0.14)
    # mist turning inside
    pr = rp("purple")

    def swirl(x, y):
        dx, dy = x - 16, y - cy
        d = math.hypot(dx, dy)
        return d, (math.atan2(dy, dx) + d * 0.3 - (f + k) * math.pi / 6) % (2 * math.pi / 3)
    c.flat(S(lambda x, y: 6 < swirl(x, y)[0] < 10.4 and swirl(x, y)[1] < 0.8), pr[1])
    c.flat(S(lambda x, y: 6.6 < swirl(x, y)[0] < 9.8 and swirl(x, y)[1] < 0.36), rp("pink")[3])
    op = 5 if f != 3 or k else 1
    lid = E(16, cy + 0.6, 8.6, op + 0.6)
    c.fill(lid, "white", "ball", ol="in", bias=0.4, box=(16, cy, 9, 6))
    if f != 3 or k:
        lx = 16 + (0 if k else [0, 1.8, -1.8, 0][f])
        q = [4.2, 4.8, 4.4][k]
        c.fill(E(lx, cy + 0.6, q) & lid, "teal" if not k else "ember", "ball", ol="in", bias=1)
        # the pupil is a small star: your future, unreadable
        c.flat(star(lx, cy + 0.8, 3 if not k else 3.8, 0.42, 4), BLACK)
        c.flat(E(lx - 1.8, cy - 1.8, 1.1, 1), WHITE)
        for s in (-1, 1):
            for d, h in ((3, 1.4), (6, 0.4)):
                c.seg(16 + s * d, cy - op + h - 1, 16 + s * (d + 0.8), cy - op + h - 2.6, pr[0])
    else:
        c.seg(8, cy + 0.6, 24, cy + 0.6, BLACK)
        for s in (-1, 1):
            for d in (2, 5):
                c.seg(16 + s * d, cy + 1.6, 16 + s * (d + 0.6), cy + 2.8, pr[0])
    c.path([(6.6, 13), (7.4, 9), (9.6, 6), (12, 4.4)], WHITE)
    c.ldot(7.6, 15, rp("lilac")[4])
    for i, (x, y) in enumerate(((3, 6), (28, 4), (29, 20), (2, 21))):
        if (i + f) % 4 < 2 and not k:
            sparkle(c, x, y, rp("honey")[4], 1)
    if k:
        r = [0, 13.6, 15][k]
        dots(c, [(16 + r * math.cos(t * 0.26), cy + r * 0.92 * math.sin(t * 0.26)) for t in range(24) if t % 3], rp("ember")[4])
