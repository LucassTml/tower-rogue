"""Battlefield tiles: ground, path, path edges and props for every biome, plus castle, portal and rune.

Seamless rule: everything that touches a tile border comes from one random stream shared by all
variants and wraps around; only the inside of a tile differs.
"""
import math
import random
import sys

from pixelkit import OUT, Canvas, Sculpt, hexramp, mix, ramp, rgba, save_strip

N = 30


class Tile(Sculpt):
    """30x30 tile whose dots wrap around the borders."""

    def __init__(self):
        super().__init__(N, N)

    def wrap(self, x, y, c):
        self.px[int(x) % N, int(y) % N] = c

    def wstamp(self, x, y, rows, pal):
        for j, row in enumerate(rows):
            for i, ch in enumerate(row):
                if ch in pal:
                    self.wrap(x + i, y + j, pal[ch])


def noise(name, variant, cells=6):
    """Periodic value noise in 0..1 whose border is the same for every variant."""
    common, own = random.Random(name), random.Random(f"{name}{variant}")
    grid = []
    for j in range(cells):
        row = []
        for i in range(cells):
            a, b = common.random(), own.random()
            row.append(a if i in (0, 1, cells - 1) or j in (0, 1, cells - 1) else b)
        grid.append(row)
    size = N / cells

    def at(x, y):
        fx, fy = x / size, y / size
        i, j = int(fx), int(fy)
        tx, ty = fx - i, fy - j
        tx, ty = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty)
        g = lambda a, b: grid[b % cells][a % cells]
        top = g(i, j) * (1 - tx) + g(i + 1, j) * tx
        low = g(i, j + 1) * (1 - tx) + g(i + 1, j + 1) * tx
        return top * (1 - ty) + low * ty

    return at


def patches(t, name, v, dark, base, light, lo=0.36, hi=0.66, fine=0.25):
    """Soft, low contrast blotches."""
    a, b = noise(name, v, 5), noise(name + "fine", v, 10)
    for y in range(N):
        for x in range(N):
            n = a(x, y) * (1 - fine) + b(x, y) * fine
            t.px[x, y] = dark if n < lo else light if n > hi else base


def scatter(t, name, v, n_common, n_own, draw, gap=5):
    """Calls draw(x, y, rng) at spread-out spots: shared ones near the border, own ones inside."""
    common, own, spots = random.Random(name + "s"), random.Random(f"{name}s{v}"), []

    def far(x, y):
        return all(min(abs(x - a), N - abs(x - a)) + min(abs(y - b), N - abs(y - b)) >= gap for a, b in spots)

    for want, rng, inner in ((n_common, common, False), (n_own, own, True)):
        got = tries = 0
        while got < want and tries < 400:
            tries += 1
            x, y = rng.randrange(N), rng.randrange(N)
            inside = 6 <= x <= 22 and 6 <= y <= 22
            if inside == inner and far(x, y):
                spots.append((x, y))
                draw(x, y, rng)
                got += 1


def cobbles(t, name, v, r, cells=5, joint=1.3, jitter=0.62, tint=0.35):
    """Rounded stones (wrapping Voronoi cells) with a lit top-left edge."""
    common, own, size, pts = random.Random(name), random.Random(f"{name}{v}"), N / cells, []
    for j in range(cells):
        for i in range(cells):
            edge = i in (0, cells - 1) or j in (0, cells - 1)
            c = [common.random() for _ in range(3)]
            o = [own.random() for _ in range(3)]
            u = c if edge else o
            off = size / 2 * (j % 2)
            pts.append(((i * size + off + size / 2 + (u[0] - 0.5) * size * jitter),
                        (j * size + size / 2 + (u[1] - 0.5) * size * jitter), u[2]))
    ids = {}
    for y in range(N):
        for x in range(N):
            ds = []
            for k, (a, b, _) in enumerate(pts):
                dx, dy = abs(x + 0.5 - a) % N, abs(y + 0.5 - b) % N
                ds.append((math.hypot(min(dx, N - dx), min(dy, N - dy)), k))
            ds.sort()
            ids[x, y] = -1 if ds[1][0] - ds[0][0] < joint else ds[0][1]
    for y in range(N):
        for x in range(N):
            k = ids[x, y]
            if k < 0:
                t.px[x, y] = r[0]
                continue
            lit = ids[(x - 1) % N, y] != k or ids[x, (y - 1) % N] != k
            dim = ids[(x + 1) % N, y] != k or ids[x, (y + 1) % N] != k
            body = mix(r[2], r[3] if pts[k][2] > 0.5 else r[1], abs(pts[k][2] - 0.5) * 2 * tint)
            t.px[x, y] = mix(body, r[4], 0.45) if lit and not dim else mix(body, r[1], 0.6) if dim and not lit else body


def slabs(t, r, rows, joint=0):
    """Dressed rectangular stones: rows of (y, h, [x joints], shades)."""
    for y, h, xs, shades in rows:
        for k, x in enumerate(xs):
            w = (xs[(k + 1) % len(xs)] - x) % N or N
            body = mix(r[2], r[3] if shades[k] > 0 else r[1], abs(shades[k]))
            for j in range(h):
                for i in range(w):
                    c = body
                    if j == h - 1 or i == w - 1:
                        c = r[joint]
                    elif j == 0 or i == 0:
                        c = mix(body, r[4], 0.4)
                    elif j == h - 2 or i == w - 2:
                        c = mix(body, r[1], 0.5)
                    t.wrap(x + i, y + j, c)


def crack(t, x, y, steps, c, rng, lit=None):
    """Short jagged crack kept inside the tile."""
    dx = rng.choice((-1, 1))
    for _ in range(steps):
        if not (2 < x < N - 3 and 2 < y < N - 3):
            break
        t.dot(x, y, c)
        if lit:
            t.dot(x, y + 1, lit)
        x, y = x + dx, y + rng.choice((-1, 0, 1, 1))
        if rng.random() < 0.2:
            dx = -dx


# ------------------------------------------------------------------------------------ biomes

TUFT = ["l.l", "dld", ".d."]
TUFT2 = [".l", "ld", "d."]


def greenwood_ground(v):
    t = Tile()
    r = hexramp("3a5536", "42603a", "49683d", "507042", "678a4c")
    patches(t, "gw", v, r[1], r[2], r[3])
    pal = {"l": r[4], "d": r[0]}
    scatter(t, "gw", v, 5, 4, lambda x, y, g: t.wstamp(x, y, g.choice((TUFT, TUFT2, ["l", "d"])), pal), 7)
    if v == 3:
        for x, y, c in ((9, 10, "d9c25a"), (19, 17, "d9c25a"), (12, 20, "cfd3c4")):
            t.stamp(x, y, [".p.", "pcp", ".p.", ".s."], {"p": rgba(c), "c": rgba("8a5a34"), "s": r[0]})
    if v == 4:
        t.stamp(12, 12, [".rr.", "rwrr", "drrd", ".ss.", ".sd."],
                {"r": rgba("a8524a"), "w": rgba("e8d8c0"), "d": rgba("74343c"), "s": rgba("c8b494")})
    if v == 5:
        t.stamp(10, 14, [".ll...", "lldd.l", "d..lld", "....d."], {"l": rgba("5f8a44"), "d": rgba("36522f")})
    return t


def greenwood_path(v):
    t = Tile()
    r = hexramp("634b39", "826548", "937451", "a1835d", "bb9d73")
    patches(t, "gwp", v, r[1], r[2], r[3], 0.4, 0.62, 0.5)

    def pebble(x, y, g):
        t.wstamp(x, y, g.choice((["ll.", "lld", ".dd"], ["ll", "dd"], ["l", "d"])), {"l": r[4], "d": r[0]})

    scatter(t, "gwp", v, 4, 3, pebble, 8)
    scatter(t, "gwp2", v, 4, 4, lambda x, y, g: t.wstamp(x, y, ["dd"], {"d": r[0]}), 6)
    return t


def hollow_ground(v):
    t = Tile()
    r = hexramp("26343a", "2e4041", "344a47", "3b544d", "537563")
    patches(t, "ho", v, r[1], r[2], r[3])
    scatter(t, "ho", v, 6, 5, lambda x, y, g: t.wstamp(x, y, g.choice((["l.", "dl"], ["l", "d"], [".l.", "ldl"])),
                                                      {"l": r[4], "d": r[0]}), 6)
    glow = {"c": rgba("7fc7b0"), "w": rgba("c9efd2"), "s": rgba("6f7f78"), "d": rgba("3f7f78"), "p": rgba("8a5f8c")}
    if v == 3:
        t.stamp(10, 11, [".wc.", "cccd", ".s..", ".s.."], glow)
        t.stamp(16, 15, ["wc", "cd", "s."], glow)
    if v == 4:
        for x, y in ((9, 9), (13, 8), (17, 10), (19, 14), (17, 18), (13, 19), (9, 17), (8, 13)):
            t.stamp(x, y, ["pp", "s."], {"p": rgba("8f7a8c"), "s": rgba("5a6660")})
    if v == 5:
        t.stamp(11, 13, ["....d.", ".dddd.", "d..d.d", "...d.."], {"d": rgba("5d6f68")})
    return t


def hollow_path(v):
    t = Tile()
    r = hexramp("493b4a", "64505f", "725c6a", "816a74", "a08a8c")
    patches(t, "hop", v, r[1], r[2], r[3], 0.4, 0.62, 0.5)

    def thread(x, y, g):
        dx = g.choice((-1, 1))
        for i in range(g.randrange(4, 7)):
            t.wrap(x, y, r[4])
            x, y = x + dx, y + g.choice((0, 0, 1))

    scatter(t, "hop", v, 3, 3, thread, 9)
    scatter(t, "hop2", v, 4, 3, lambda x, y, g: t.wstamp(x, y, ["ll", "dd"], {"l": r[3], "d": r[0]}), 7)
    return t


def cemetery_ground(v):
    t = Tile()
    r = hexramp("3b3e3a", "484c42", "505548", "585d4d", "70755c")
    patches(t, "ce", v, r[1], r[2], r[3])
    scatter(t, "ce", v, 4, 4, lambda x, y, g: t.wstamp(x, y, g.choice((TUFT2, ["l.l", ".d."], ["d"])),
                                                      {"l": r[4], "d": r[0]}), 7)
    bone = {"w": rgba("cfc4a4"), "g": rgba("958a74"), "k": rgba("2c2a2c")}
    if v == 3:
        t.stamp(10, 13, ["w.....w", "wwwwwww", "g.....g"], bone)
    if v == 4:
        t.stamp(12, 11, [".www.", "wwwwg", "kwkwg", "wwwg.", ".w.w."], bone)
    if v == 5:
        crack(t, 8, 12, 12, rgba("2f302f"), random.Random(7), r[3])
    return t


def cemetery_path(v):
    t = Tile()
    cobbles(t, "cep", v, hexramp("3f3c48", "5f5b68", "75707c", "858089", "a6a0a4"))
    return t


def frostmarch_ground(v):
    t = Tile()
    r = hexramp("7f97b2", "93aac0", "9fb4c7", "abbfce", "c9d9e0")
    patches(t, "fr", v, r[1], r[2], r[3])
    scatter(t, "fr", v, 4, 3, lambda x, y, g: t.wstamp(x, y, g.choice((["lll", ".dd"], ["ll", "d."], ["l"])),
                                                      {"l": r[4], "d": r[0]}), 8)
    if v == 3:
        for k, (x, y) in enumerate(((8, 18), (12, 15), (15, 11), (19, 9))):
            t.stamp(x, y, ["dd", "dd", "ll"], {"d": rgba("7089a8"), "l": r[4]})
    if v == 4:
        t.stamp(12, 12, ["..w..", "..i..", "wiwiw", "..i..", "..w.."], {"w": rgba("eaf6f8"), "i": rgba("b9d8e6")})
    if v == 5:
        t.stamp(11, 13, ["l..b..", "bl.b.l", ".b.bb.", "..bb..", "..bd.."],
                {"b": rgba("6a5a62"), "l": rgba("dfeaee"), "d": r[0]})
    return t


def frostmarch_path(v):
    t = Tile()
    r = hexramp("3a4863", "4c6080", "57708f", "64809d", "8db0c4")
    patches(t, "frp", v, r[1], r[2], r[3], 0.4, 0.6, 0.5)

    def shine(x, y, g):
        for i in range(g.randrange(2, 5)):
            t.wrap(x + i, y - i, r[4])

    scatter(t, "frp", v, 3, 3, shine, 9)
    scatter(t, "frp2", v, 3, 3, lambda x, y, g: t.wstamp(x, y, g.choice((["dd.", "..d"], [".d", "d.", "d."])), {"d": r[0]}), 8)
    return t


def ruins_ground(v):
    t = Tile()
    r = hexramp("27444a", "2f5053", "36595a", "3e6361", "58807a")
    patches(t, "ru", v, r[1], r[2], r[3])

    def ripple(x, y, g):
        t.wstamp(x, y, g.choice((["..ll..", "ll..ll"], ["ll..", "..ll"], ["lll"])), {"l": r[3] if g.random() < 0.5 else r[4]})
        t.wstamp(x, y + 2, ["ddd"], {"d": r[0]})

    scatter(t, "ru", v, 4, 3, ripple, 9)
    if v == 3:
        t.stamp(12, 12, ["..o..", "..o..", "ooloo", ".ooo.", ".o.o."], {"o": rgba("b9715a"), "l": rgba("dda07a")})
    if v == 4:
        t.stamp(11, 13, [".www.", "wgwgw", "gwgwg", ".gwg."], {"w": rgba("c9c0a6"), "g": rgba("8f8a7c")})
    if v == 5:
        t.stamp(9, 9, ["aab..", "abbcc", ".bccb", "..cbb"], {"a": rgba("6f9a90"), "b": rgba("4b7672"), "c": rgba("8a8f78")})
        t.stamp(17, 17, ["ac", "cb"], {"a": rgba("6f9a90"), "b": rgba("4b7672"), "c": rgba("8a8f78")})
    return t


def ruins_path(v):
    t = Tile()
    r = hexramp("5c5b52", "847f69", "98917a", "a69e83", "c2b999")
    g = random.Random(f"rup{v}")
    s = lambda: g.choice((0, 0.5, -0.5, 0.25, -0.3))
    slabs(t, r, [(0, 10, (4, 19), (0.2, -0.3)), (10, 10, (9 + v % 2, 24), (s(), -0.2)), (20, 10, (3, 13 + v % 3, 21), (0.1, s(), 0.2))])
    if v == 1:
        crack(t, 12, 4, 9, r[0], random.Random(3))
    if v == 3:
        t.stamp(12, 13, [".mm..", "mmmm.", ".mmmm", "..m.."], {"m": rgba("6f8466")})
        t.stamp(18, 24, ["mm.", ".mm"], {"m": rgba("6f8466")})
    return t


def ashen_ground(v):
    t = Tile()
    r = hexramp("2a2127", "362b2e", "3e3233", "463938", "5e4c47")
    patches(t, "as", v, r[1], r[2], r[3])
    scatter(t, "as", v, 5, 4, lambda x, y, g: t.wstamp(x, y, g.choice((["ll", "dd"], ["l", "d"], ["dd.", ".dd"])),
                                                      {"l": r[4], "d": r[0]}), 7)
    ember = {"h": rgba("e07a3a"), "o": rgba("a2452c"), "d": rgba("241a20")}
    if v == 3:
        t.stamp(9, 12, ["doo......d", ".dohho.oo.", "...dhod..o", "....od...."], ember)
    if v == 4:
        t.stamp(13, 9, ["..o.", ".ohd", "dho.", ".oh.", "..od"], ember)
    if v == 5:
        t.stamp(12, 13, ["ww.ww", ".www.", "g.w.g"], {"w": rgba("8d7a70"), "g": rgba("5f5049")})
    return t


def ashen_path(v):
    t = Tile()
    r = hexramp("4d2a28", "774634", "86513a", "955e42", "b67c57")
    cobbles(t, "asp", v, r, cells=4, joint=1.0, jitter=0.95, tint=0.8)
    return t


def foundry_ground(v):
    t = Tile()
    r = hexramp("262b39", "343b4a", "3d4554", "465060", "5d6979")
    for oy in (0, 15):
        for ox in (0, 15):
            body = mix(r[2], r[3] if (ox == oy) else r[1], 0.5)
            t.rect(ox, oy, 15, 15, body)
            t.rect(ox, oy, 15, 1, mix(body, r[4], 0.35))
            t.rect(ox, oy, 1, 15, mix(body, r[4], 0.35))
            t.rect(ox, oy + 14, 15, 1, r[0])
            t.rect(ox + 14, oy, 1, 15, r[0])
            for a, b in ((2, 2), (11, 2), (2, 11), (11, 11)):
                t.dot(ox + a, oy + b, r[4])
                t.dot(ox + a + 1, oy + b + 1, r[0])
    g = random.Random(f"fo{v}")
    for _ in range(4):
        x, y = g.randrange(4, 22), g.randrange(4, 24)
        for i in range(g.randrange(2, 4)):
            if t.px[x + i, y - i] not in (r[0], r[4]):
                t.px[x + i, y - i] = mix(r[3], r[4], 0.3)
    if v == 3:
        for k in range(3):
            t.rect(18, 19 + k * 3, 8, 1, r[0])
            t.rect(18, 20 + k * 3, 8, 1, r[1])
    if v == 4:
        t.stamp(4, 5, [".dddd..", "dooodd.", "dodddddd", ".dddddd.", "...dd..."], {"d": rgba("1f2230"), "o": rgba("4d4a66")})
    if v == 5:
        t.stamp(19, 4, [".y.y.", "yyyyy", ".y.y.", "yyyyy", ".y.y."], {"y": rgba("7a5c3c")})
        t.dot(21, 6, r[0])
    return t


def foundry_path(v):
    t = Tile()
    r = hexramp("43302f", "6b4a38", "7e5a3f", "8f6a48", "b48d5e")
    g = random.Random(f"fop{v}")
    s = lambda: g.choice((0, 0.5, -0.5, 0.3))
    slabs(t, r, [(0, 6, (0, 15), (s(), s())), (6, 6, (8, 22), (0.2, -0.2)), (12, 6, (0, 15), (s(), s())),
                 (18, 6, (8, 22), (-0.3, 0.2)), (24, 6, (0, 15), (s(), s()))])
    if v == 2:
        t.stamp(10, 13, [".dd.", "dddd", ".dd."], {"d": r[1]})
    if v == 3:
        t.stamp(11, 8, ["ly", "yd"], {"l": rgba("e0b870"), "y": rgba("c08a44"), "d": r[0]})
    return t


def abyss_ground(v):
    t = Tile()
    r = hexramp("171227", "1f1833", "251d3b", "2c2344", "4a3c6c")
    patches(t, "ab", v, r[1], r[2], r[3])
    scatter(t, "ab", v, 5, 4, lambda x, y, g: t.wrap(x, y, g.choice((r[4], r[4], rgba("7f72a8")))), 6)
    scatter(t, "ab2", v, 3, 2, lambda x, y, g: t.wstamp(x, y, ["ddd", "lll"], {"l": r[3], "d": r[0]}), 9)
    if v == 3:
        t.stamp(11, 12, ["..ppp..", ".pwkwp.", "..ppp.."], {"p": rgba("4c3766"), "w": rgba("a79ac0"), "k": rgba("120c1c")})
    if v == 4:
        t.stamp(13, 10, ["..w..", "..b..", "wbwbw", "..b..", "..w.."], {"w": rgba("9a8cc8"), "b": rgba("5f5296")})
    if v == 5:
        crack(t, 8, 10, 14, rgba("100c1c"), random.Random(11), rgba("55377a"))
    return t


def abyss_path(v):
    t = Tile()
    cobbles(t, "abp", v, hexramp("2b2347", "544a78", "675c8c", "786d9c", "a59cc4"), cells=4, joint=1.5, jitter=0.5)
    return t


def cathedral_ground(v):
    t = Tile()
    r = hexramp("35313f", "48434f", "524c58", "5d5661", "776f76")
    for oy in (0, 15):
        for ox in (0, 15):
            body = r[3] if ox == oy else r[1]
            t.rect(ox, oy, 15, 15, body)
            t.rect(ox, oy, 14, 1, mix(body, r[4], 0.4))
            t.rect(ox, oy, 1, 14, mix(body, r[4], 0.4))
            t.rect(ox, oy + 14, 15, 1, r[0])
            t.rect(ox + 14, oy, 1, 15, r[0])
    g = random.Random(f"ca{v}")
    for _ in range(3):
        x, y = g.choice((3, 18)) + g.randrange(4), g.choice((6, 21)) + g.randrange(3)
        for i in range(g.randrange(3, 6)):
            t.px[x + i, y - i // 2] = mix(t.px[x + i, y - i // 2], r[4], 0.25)
    if v == 3:
        crack(t, 4, 4, 9, r[0], random.Random(2))
    if v == 4:
        t.stamp(19, 20, ["..w...", ".ywy..", "wwwww.", ".wwwww"], {"w": rgba("b8ab92"), "y": rgba("d9a850")})
    if v == 5:
        t.stamp(4, 19, ["...g...", "..g.g..", ".g.g.g.", "g.ggg.g", ".g.g.g.", "..g.g..", "...g..."], {"g": rgba("85714f")})
    return t


def cathedral_path(v):
    t = Tile()
    r = hexramp("4a1a2c", "6b2735", "7a2f3a", "883a41", "b0683f")
    for y in range(N):
        for x in range(N):
            a, b = (x + y) % 10, (x - y) % 10
            t.px[x, y] = r[1] if a == 0 or b == 0 else r[3] if (a == 1 or b == 1) else r[2]
    for cx in (0, 10, 20):
        for cy in (0, 10, 20):
            for ox, oy in ((5, 5),):
                t.stamp(cx + ox - 1, cy + oy - 1, [".g.", "g.g", ".g."], {"g": mix(r[4], r[2], 0.35)})
    g = random.Random(f"cap{v}")
    for _ in range(v * 3):
        x, y = g.randrange(4, 24), g.randrange(4, 24)
        t.rect(x, y, g.randrange(2, 5), 1, r[1])
    return t


def heart_ground(v):
    t = Tile()
    r = hexramp("3a1424", "4c1c2b", "572231", "632937", "8a3f48")
    patches(t, "he", v, r[1], r[2], r[3])

    def vein(x, y, g):
        dx = g.choice((-1, 1))
        for i in range(g.randrange(5, 9)):
            t.wrap(x, y, r[0])
            t.wrap(x, y - 1, r[3])
            x, y = x + dx, y + g.choice((-1, 0, 0, 1))

    scatter(t, "he", v, 2, 2, vein, 11)
    scatter(t, "he2", v, 3, 2, lambda x, y, g: t.wstamp(x, y, ["l"], {"l": r[4]}), 9)
    if v == 3:
        t.stamp(12, 12, [".hl.", "hlld", "lddd", ".dd."], {"h": rgba("d98a80"), "l": rgba("a54f54"), "d": rgba("6e2a38")})
        t.stamp(18, 17, ["hl", "ld"], {"h": rgba("d98a80"), "l": rgba("a54f54"), "d": rgba("6e2a38")})
    if v == 4:
        t.stamp(12, 13, ["ww.", "wwg", ".g."], {"w": rgba("cbb59a"), "g": rgba("87685c")})
    if v == 5:
        t.stamp(10, 13, [".dddddd.", "dkkkkkkd", ".llllll."], {"d": rgba("7d3540"), "k": rgba("220a16"), "l": r[4]})
    return t


def heart_path(v):
    t = Tile()
    r = hexramp("6e3440", "9a5654", "a8635d", "b57268", "d29a84")
    a, b = noise("hep", v, 5), noise("hepf", v, 10)
    for y in range(N):
        for x in range(N):
            w = math.sin((y + a(x, y) * 7) / N * 2 * math.pi * 5)
            t.px[x, y] = r[1] if w < -0.72 else r[3] if w > 0.55 else r[2]
            if w > 0.55 and b(x, y) > 0.72:
                t.px[x, y] = r[4]
    scatter(t, "hep", v, 2, 3, lambda x, y, g: t.wstamp(x, y, [".d", "dd"], {"d": r[0]}), 9)
    return t


BIOMES = ["greenwood", "hollow", "cemetery", "frostmarch", "ruins", "ashen_wastes", "foundry", "abyss", "cathedral", "heart"]
KEY = {"ashen_wastes": "ashen"}


def edges(biome):
    """Overlay for path cells: 12 frames of ground creeping in: side N, E, S, W; inner corner NE, SE, SW, NW
    (only the diagonal neighbour is ground); outer corner NE, SE, SW, NW (both sides are ground), drawn last."""
    ground = globals()[KEY.get(biome, biome) + "_ground"](0)
    built = biome in ("foundry", "cathedral")
    trim = {"foundry": hexramp("1f2431", "5d6979", "8b98a6"), "cathedral": hexramp("4a2a20", "a8783c", "dcb468")}.get(biome)
    rng = random.Random(biome + "edge")
    cell = [rng.random() for _ in range(10)]

    def depth(i):
        f = i / 3
        k, f2 = int(f), f - int(f)
        return 1.6 + 2.6 * (cell[k % 10] * (1 - f2) + cell[(k + 1) % 10] * f2)

    def blend(t, x, y, d, edge, lit):
        """d is the distance from the side of the tile."""
        if built:
            if d < 2:
                t.px[x, y] = trim[2 if d == 0 else 1] if lit else trim[1 if d == 0 else 2]
            elif d == 2:
                t.px[x, y] = trim[0]
            elif d == 3 and not lit:
                t.px[x, y] = OUT[:3] + (70,)
        elif d < edge - 1:
            t.px[x, y] = ground.px[x, y]
        elif d < edge:
            t.px[x, y] = mix(ground.px[x, y], OUT, 0.18)
        elif d < edge + 1:
            t.px[x, y] = mix(ground.px[x, y], OUT, 0.55)
        elif d < edge + 2 and not lit:
            t.px[x, y] = OUT[:3] + (70,)

    frames = []
    for side in range(4):
        t = Tile()
        for y in range(N):
            for x in range(N):
                d, i = ((y, x), (N - 1 - x, y), (N - 1 - y, x), (x, y))[side]
                blend(t, x, y, d, depth(i), side in (1, 2))
        frames.append(t)
    for sx, sy in ((1, 0), (1, 1), (0, 1), (0, 0)):
        t = Tile()
        for y in range(N):
            for x in range(N):
                a, b = (N - 1 - x if sx else x), (N - 1 - y if sy else y)
                blend(t, x, y, max(a, b) if built else int(math.hypot(a, b)), 2.6 if not built else 0, (sx, sy) == (1, 1))
        frames.append(t)
    for sx, sy in ((1, 0), (1, 1), (0, 1), (0, 0)):
        t = Tile()
        for y in range(N):
            for x in range(N):
                a, b = (N - 1 - x if sx else x), (N - 1 - y if sy else y)
                if built:
                    if max(a, b) < 3 and min(a, b) < 2:
                        blend(t, x, y, min(a, b), 0, (sx, sy) != (0, 0))
                elif a < 7 and b < 7:
                    m = min(a - depth(y), b - depth(x))
                    if m < 0:
                        t.px[x, y] = ground.px[x, y]
                    elif m < 1:
                        t.px[x, y] = mix(ground.px[x, y], OUT, 0.55)
        frames.append(t)
    return frames


def grounds():
    for b in BIOMES:
        k = KEY.get(b, b)
        save_strip(f"tiles/{b}_ground", [globals()[k + "_ground"](v) for v in range(6)])
        save_strip(f"tiles/{b}_path", [globals()[k + "_path"](v) for v in range(4)])
        save_strip(f"tiles/{b}_edge", edges(b))


# ------------------------------------------------------------------------------------- props

W, INK = rgba("f8f4ec"), rgba("120a12")
SHADOW = OUT[:3] + (90,)


def prop(draw):
    """Draws on a 30x30 canvas, outlines it and puts a flat contact shadow underneath."""
    c = Sculpt(N, N)
    draw(c)
    c.outline()
    xs = [x for x in range(N) for y in range(20, N) if c.px[x, y][3]] or [8, 22]
    bottom = max(y for y in range(N) for x in range(N) if c.px[x, y][3])
    s = Sculpt(N, N)
    cx, rx = (min(xs) + max(xs)) / 2 + 1.5, (max(xs) - min(xs)) / 2 + 1
    s.ellipse(min(cx, N - 1 - rx), bottom - 0.5, rx, 3, SHADOW)
    s.paste(c)
    return s


def rock(c, r, cx=15, by=26, w=20, h=15, top=None, seed=1):
    g = random.Random(seed)
    l, t = cx - w / 2, by - h
    c.shape([(l, by), (l - 0.5, by - h * 0.45), (l + w * 0.22, t + g.random() * 3), (l + w * 0.55, t), (l + w * 0.86, t + h * 0.3),
             (l + w, by - h * 0.3), (l + w - 1, by)], r, dither=0.1)
    c.line(l + w * 0.55, t + 2, l + w * 0.45, t + h * 0.5, r[4])
    c.line(l + w * 0.6, t + 2, l + w * 0.62, t + h * 0.55, r[1])
    c.line(l + w * 0.62, t + h * 0.55, l + w * 0.75, by - 2, r[0])
    if top:
        for x in range(N):
            for y in range(N):
                if c.px[x, y][3]:
                    for k in range(2 + (x * 7 + seed) % 3):
                        c.over_opaque(x, y + k, top[3 if k == 0 else 2 if k == 1 else 1])
                    break


def pine(c, r, trunk, snow=None, by=27):
    c.rect(13, by - 4, 4, 4, trunk[1])
    c.rect(13, by - 4, 1, 4, trunk[3])
    for k, (y, w) in enumerate(((by - 4, 22), (by - 10, 18), (by - 16, 12))):
        l = c.layer()
        pts = [(15, y - 9), (15 + w / 2, y - 1), (15 + w / 4, y), (15, y + 1), (15 - w / 4, y), (15 - w / 2, y - 1)]
        l.shape(pts, r, tone=-0.3 + k * 0.2, dither=0.25)
        if snow:
            for x in range(N):
                for yy in range(N):
                    if l.px[x, yy][3]:
                        for q in range(1 + (x + k) % 2):
                            l.over_opaque(x, yy + q, snow[4 - q])
                        break
        c.over(l, seam=0.45)


def deadtree(c, r, by=27):
    c.tube([(14, by - 1), (14.5, 17), (13, 9)], 3, 1.4, r)
    c.tube([(14, 17), (21, 12), (24, 6)], 1.6, 0.8, r)
    c.tube([(13.5, 14), (7, 10), (5, 5)], 1.4, 0.7, r)
    c.tube([(13, 10), (16, 4)], 1.2, 0.6, r)
    c.tube([(21, 12), (26, 13)], 0.9, 0.5, r)
    c.rect(10, by - 2, 9, 2, r[1])
    c.rect(13, 18, 2, 3, r[0])


def mushroom(c, cap, stem, x, by, w, h, spots=True):
    l = c.layer()
    l.tube([(x, by - 1), (x, by - h * 0.6)], w * 0.2, w * 0.15, stem)
    l2 = c.layer()
    l2.blob(x, by - h * 0.55, w / 2, h * 0.45, cap, clip=lambda a, b: b < by - h * 0.45)
    for a in range(int(x - w / 2) + 2, int(x + w / 2) - 1):
        l2.over_opaque(a, by - h * 0.45 - 1, cap[0] if a % 2 else cap[1])
    if spots:
        for a, b, s in ((-0.22, -0.75, 2), (0.14, -0.86, 1), (0.2, -0.66, 2)):
            l2.rect(x + a * w, by + b * h, s, max(1, s - 1), stem[4])
    l.over(l2, seam=0.5)
    c.over(l, seam=0.8)


def crystal(c, r, shards, by=27):
    for x, w, h, lean in shards:
        l = c.layer()
        tip = (x + lean, by - h)
        l.poly([(x - w / 2, by), (x - w / 2 + lean * 0.6, by - h * 0.7), tip, (x + w / 2 + lean * 0.6, by - h * 0.65), (x + w / 2, by)], r[2])
        l.poly([(x - w / 2, by), (x - w / 2 + lean * 0.6, by - h * 0.7), tip, (x + lean * 0.5, by - h * 0.55), (x - w * 0.05, by)], r[3])
        l.poly([(x + w * 0.2, by), (x + lean * 0.5 + w * 0.2, by - h * 0.55), tip, (x + w / 2 + lean * 0.6, by - h * 0.65), (x + w / 2, by)], r[1])
        l.line(x - w * 0.25, by - 2, x - w * 0.25 + lean * 0.55, by - h * 0.65, r[4])
        c.over(l, seam=0.8)


def gravestone(c, r, kind, by=27):
    if kind == "round":
        c.blob(15, 15, 8, 9, r, p=3, clip=lambda x, y: y < 16)
        c.shape([(7, 14), (23, 14), (23, by), (7, by)], r, tone=-0.2)
        c.stamp(10, 12, ["kk..k.kk.", "k.k.k.k.k", "kk..k.kk.", "k.k.k.k.."], {"k": r[0]})
        c.line(19, 20, 22, 17, r[0])
        c.line(17, 24, 19, 20, r[0])
    elif kind == "cross":
        c.shape([(12, 4), (18, 4), (18, by), (12, by)], r)
        c.shape([(6, 9), (24, 9), (24, 15), (6, 15)], r, tone=0.1)
        c.rect(12, 10, 6, 5, r[2])
        c.rect(14, 11, 2, 3, r[0])
        c.rect(8, by - 3, 14, 3, r[1])
        c.rect(8, by - 3, 14, 1, r[3])
    else:
        c.shape([(8, 10), (14, 7), (17, 10), (20, 8), (23, 12), (22, by), (7, by)], r)
        c.stamp(11, 13, [".kkk.", "kkkkk", "k.k.k", "kkkkk", ".k.k."], {"k": r[0]})
        c.shape([(18, 20), (27, 22), (27, by), (19, by)], r, tone=-0.3)


def skulls(c, r, at, by=27):
    for x, y, s in at:
        l = c.layer()
        l.blob(x, y, 4.6 * s, 4 * s, r)
        l.rect(x - 2 * s, y + 3 * s - 1, 4 * s, 2.4 * s, r[3])
        l.rect(x - 3 * s, y - 0.5, 2 * s, 2.5 * s, INK)
        l.rect(x + 1 * s, y - 0.5, 2 * s, 2.5 * s, INK)
        l.dot(x, y + 2.5 * s, r[0])
        for k in range(int(4 * s)):
            if k % 2:
                l.dot(x - 2 * s + k, y + 4 * s + 0.4, r[1])
        c.over(l, seam=0.9)


def pillar(c, r, top=4, broken=False, moss=None, by=27):
    c.shade_box(6, by - 4, 18, 4, r)
    c.shape([(9, top + 3), (21, top + 3), (21, by - 4), (9, by - 4)], r, dither=0)
    for x in (11, 14, 17):
        c.rect(x, top + 4, 1, by - top - 8, r[1])
        c.rect(x + 1, top + 4, 1, by - top - 8, r[3] if x < 16 else r[2])
    if broken:
        for x in range(8, 23):
            for y in range(0, top + 4 + (x * 5 % 4) + (4 if x > 16 else 0)):
                c.dot(x, y, (0, 0, 0, 0))
        c.line(10, by - 10, 15, by - 13, r[0])
        c.shade_box(21, by - 4, 7, 5, r)
    else:
        c.shade_box(6, top, 18, 4, r)
    if moss:
        for x, h in ((7, 2), (8, 4), (9, 3), (10, 2), (18, 2), (19, 5), (20, 3)):
            c.line(x, by - 4, x, by - 5 - h, moss[2 + x % 2])


def barrel(c, r, hoop, x=15, by=27, w=16, h=18):
    l = c.layer()
    l.blob(x, by - h / 2, w / 2, h / 2 + 1, r, p=4, dither=0)
    for k in range(int(x - w / 2) + 2, int(x + w / 2), 3):
        l.line(k, by - h + 2, k, by - 1, r[1])
    for y in (by - h + 4, by - 5):
        for k in range(N):
            if l.px[k, y][3]:
                l.px[k, y] = hoop[3] if k < x - 2 else hoop[2] if k < x + 4 else hoop[1]
                l.px[k, y + 1] = hoop[1]
    l.ellipse(x, by - h + 1.5, w / 2 - 2, 2, r[1])
    l.ellipse(x, by - h + 1.5, w / 2 - 3.5, 1.2, r[0])
    c.over(l, seam=0.9)


def lump(c, r, cx=15, by=27, w=22, h=15):
    c.blob(cx, by - h * 0.42, w / 2, h * 0.6, r, p=2.6, clip=lambda x, y: y < by)


def eyeball(c, x, y, s, iris, veins=True):
    l = c.layer()
    l.blob(x, y, s, s, hexramp("8a5a68", "c49a98", "e4cabc", "f6ead8", "ffffff"))
    if veins:
        l.line(x - s + 1, y + s * 0.3, x - s * 0.3, y + s * 0.6, rgba("c05058"))
        l.line(x + s * 0.2, y - s + 1, x + s * 0.5, y - s * 0.5, rgba("c05058"))
    l.ellipse(x + s * 0.2, y, s * 0.55, s * 0.6, iris)
    l.ellipse(x + s * 0.25, y, s * 0.32, s * 0.42, INK)
    l.dot(x, y - s * 0.4, W)
    c.over(l, seam=0.9)


def greenwood_props():
    wood, leaf, stone = ramp("wood"), hexramp("1c3030", "2a4c34", "3f7040", "62964a", "94be5c"), ramp("stone")

    def stump(c):
        c.shape([(7, 15), (23, 15), (24, 24), (27, 27), (3, 27), (6, 24)], wood)
        for x in (9, 13, 19, 22):
            c.line(x, 18, x, 26, wood[1])
        c.ellipse(15, 14, 8.6, 4.4, wood[3])
        c.ellipse(15, 14.2, 6.4, 3, wood[4])
        c.ellipse(15, 14.4, 4, 1.8, wood[2])
        c.ellipse(15, 14.4, 2.2, 0.9, wood[4])
        mushroom(c, ramp("blood"), ramp("bone"), 22, 28, 7, 8, False)

    def bush(c):
        for x, y, a in ((9, 20, 7), (21, 20, 7), (15, 15, 8.5)):
            l = c.layer()
            l.blob(x, y, a, a * 0.85, leaf, dither=0.5)
            c.over(l, seam=0.35)
        for x, y in ((8, 18), (13, 12), (18, 16), (23, 21), (14, 21)):
            c.stamp(x, y, ["wr", "rd"], {"w": rgba("ffc0b0"), "r": rgba("d8483a"), "d": rgba("8a2430")})

    def oak(c):
        c.tube([(15, 27), (15, 16)], 3.4, 2.4, wood)
        c.rect(9, 26, 12, 2, wood[1])
        for x, y, a in ((8, 13, 6.4), (22, 13, 6.4), (15, 9, 8.4), (15, 15, 6)):
            l = c.layer()
            l.blob(x, y, a, a * 0.85, leaf, dither=0.5)
            c.over(l, seam=0.35)

    def log(c):
        c.shape([(3, 16), (22, 16), (22, 27), (3, 27)], wood, dither=0)
        for y in (18, 21, 24):
            c.line(4, y, 18, y, wood[1])
        c.ellipse(22, 21.5, 4.6, 5.8, wood[3])
        c.ellipse(22, 21.5, 3, 4, wood[1])
        c.ellipse(22.3, 21.8, 2, 3, wood[0])
        for x in range(4, 15):
            c.rect(x, 15, 1, 2 + x % 3, leaf[3 - x % 2])

    return [lambda c: rock(c, stone, top=leaf), stump, bush, oak, log, lambda c: pine(c, leaf, wood),
            lambda c: (rock(c, stone, 18, 27, 18, 19, None, 5), rock(c, stone, 8, 28, 11, 9, leaf, 9))]


def hollow_props():
    soil, stem, moss = hexramp("241c2c", "40324a", "5f4c66", "83708a", "ac9cae"), ramp("bone"), hexramp("16282c", "22484a", "357064", "5ca382", "a4dca4")

    def cluster(c):
        mushroom(c, ramp("purple"), stem, 11, 27, 18, 22)
        mushroom(c, ramp("teal"), stem, 22, 28, 12, 13)

    def puffball(c):
        for x, y, s in ((9, 20, 7), (20, 17, 8.5), (16, 24, 5)):
            l = c.layer()
            l.blob(x, y, s, s * 0.9, hexramp("4a3a4a", "7a6670", "a8948c", "d0bfa8", "f2e8cc"), dither=0.3)
            l.ellipse(x - 0.5, y - s * 0.55, 1.8, 1, rgba("3a2a38"))
            c.over(l, seam=0.7)

    def roots(c):
        for pts in ([(3, 27), (6, 14), (15, 10), (22, 16), (26, 27)], [(9, 27), (13, 18), (20, 8), (26, 6)], [(15, 27), (16, 20), (22, 20)]):
            l = c.layer()
            l.tube(pts, 2.6, 1.6, soil)
            c.over(l, seam=0.8)

    def shelf(c):
        c.shape([(9, 4), (20, 3), (22, 27), (7, 27)], soil, dither=0.3)
        for x, y, w in ((8, 10, 11), (21, 15, 12), (9, 21, 13)):
            l = c.layer()
            l.blob(x, y, w / 2, 3.4, hexramp("5a2a2a", "94502f", "c88444", "ecb866", "ffe6a0"), clip=lambda a, b, y=y: b < y + 1)
            c.over(l, seam=0.8)

    return [cluster, puffball, lambda c: rock(c, soil, top=moss), roots, shelf,
            lambda c: mushroom(c, hexramp("4a1a34", "8a3048", "c2505a", "e88a74", "fcc8a0"), stem, 15, 28, 25, 25),
            lambda c: crystal(c, ramp("teal"), ((8, 7, 13, -3), (21, 8, 15, 3), (14, 9, 22, 0)))]


def cemetery_props():
    stone, wood, bone = hexramp("2a2a34", "474854", "6c6e76", "9a9c9c", "cccdc2"), ramp("wood"), ramp("bone")

    def coffin(c):
        c.shape([(10, 3), (20, 3), (25, 10), (20, 27), (10, 27), (5, 10)], wood, dither=0.1)
        c.line(11, 5, 7, 10, wood[4])
        c.line(7, 10, 11, 25, wood[3])
        c.line(19, 5, 23, 10, wood[1])
        c.line(23, 10, 19, 25, wood[1])
        c.rect(14, 8, 2, 12, rgba("d0a850"))
        c.rect(11, 11, 8, 2, rgba("d0a850"))
        c.dot(22, 14, wood[0])

    def mound(c):
        lump(c, ramp("dirt"), h=12, w=25)
        c.tube([(13, 20), (12, 12)], 1.8, 1.4, hexramp("2c3a34", "48604c", "6f8c62", "98b47c", "c8d8a0"))
        for k, x in enumerate((9, 11, 13, 15)):
            c.tube([(12, 12), (x, 6 + (k % 3))], 1, 0.7, hexramp("2c3a34", "48604c", "6f8c62", "98b47c", "c8d8a0"))

    return [lambda c: gravestone(c, stone, "round"), lambda c: gravestone(c, stone, "cross"), coffin, lambda c: gravestone(c, stone, "broken"),
            lambda c: deadtree(c, hexramp("1e1a22", "39313a", "574a4e", "7d6c68", "a8958a")),
            lambda c: skulls(c, bone, ((8, 21, 1), (21, 21, 1), (14.5, 13, 1.1))), mound]


def frostmarch_props():
    ice, snow, stone = ramp("ice"), hexramp("6078a0", "88a0c0", "b4cad8", "dceaee", "ffffff"), hexramp("28304a", "404c6a", "5f6e8a", "8a9ab0", "bccad4")

    def snowman(c):
        c.blob(15, 21, 8, 7, snow)
        l = c.layer()
        l.blob(15, 10.5, 6, 5.6, snow)
        l.eye(13, 10, 1.2, 2)
        l.eye(18, 10, 1.2, 2)
        l.tube([(16, 13), (21, 14)], 1.2, 0.5, ramp("fire"))
        c.over(l, seam=0.5)
        c.rect(11, 3, 8, 3, rgba("3a3048"))
        c.rect(9, 6, 12, 1, rgba("54466a"))
        c.line(7, 19, 3, 14, rgba("6a4a3a"))
        c.line(23, 19, 27, 15, rgba("6a4a3a"))
        c.dot(15, 19, INK)
        c.dot(15, 22, INK)

    def frozen(c):
        c.shape([(6, 8), (12, 3), (23, 5), (26, 14), (25, 27), (4, 27)], ice, dither=0.1)
        c.stamp(10, 9, ["..kkkk...", ".kkkkkk..", ".kwkwkk..", ".kkkkkk..", "..k.kk...", ".kkkkkkk.", "k.kkkk.k.", "..kkkk...", "..k..k...", "..k..k..."],
                {"k": rgba("35548a"), "w": rgba("c8ecf8")})
        c.line(8, 10, 8, 22, ice[4])
        c.line(13, 5, 20, 6, ice[4])
        c.line(22, 10, 18, 24, ice[3])

    def drift(c):
        lump(c, snow, w=26, h=14)
        c.tube([(19, 18), (22, 6)], 1.2, 0.8, ramp("wood"))
        c.shape([(22, 5), (28, 7), (21, 12)], ramp("blood"))

    return [lambda c: rock(c, stone, top=snow), lambda c: pine(c, hexramp("182a3c", "28465a", "3c6a74", "5c9490", "94c4b4"), ramp("wood"), snow),
            lambda c: crystal(c, ice, ((7, 7, 14, -3), (22, 7, 13, 3), (14, 9, 23, 0))), snowman, frozen, drift,
            lambda c: deadtree(c, hexramp("2a2438", "4a3e54", "6e6074", "9a90a0", "e4eef0"))]


def ruins_props():
    stone, moss = hexramp("2c3238", "525650", "827e68", "b2a884", "e2d8b0"), hexramp("163034", "24524a", "3c7c5c", "68a868", "b0d888")

    def amphora(c):
        r = hexramp("4a1e28", "84402f", "bc6a42", "e09a60", "f8cc94")
        c.tube([(9, 10), (7, 13), (9, 17)], 1.2, 1.2, r)
        c.tube([(21, 10), (23, 13), (21, 17)], 1.2, 1.2, r, tone=-1)
        c.blob(15, 18, 8, 8.5, r)
        c.shape([(12, 5), (18, 5), (17, 11), (13, 11)], r)
        c.rect(11, 4, 8, 2, r[3])
        for x in range(8, 23):
            c.over_opaque(x, 16 + (x % 4 in (0, 1)), r[0])
            c.over_opaque(x, 20, r[1])
        c.line(17, 10, 21, 14, r[0])

    def coral(c):
        r = hexramp("4c1838", "8c2c4c", "cc5060", "f08a7c", "fcc8a8")
        for pts in ([(14, 27), (13, 17), (7, 11), (7, 5)], [(14, 20), (17, 12), (15, 4)], [(15, 24), (22, 17), (24, 9)], [(22, 17), (27, 15)], [(8, 13), (3, 12)]):
            c.tube(pts, 2.2, 1.5, r)
        c.rect(9, 26, 12, 2, r[1])

    def head(c):
        c.shape([(8, 6), (20, 5), (23, 12), (22, 27), (7, 27), (6, 14)], stone)
        c.rect(8, 10, 13, 2, stone[3])
        c.rect(9, 12, 4, 3, stone[0])
        c.rect(17, 12, 4, 3, stone[0])
        c.shape([(14, 12), (17, 12), (18, 19), (13, 19)], stone, tone=0.6)
        c.rect(11, 22, 8, 1, stone[0])
        c.rect(11, 23, 8, 1, stone[3])
        for x in range(6, 14):
            c.rect(x, 5, 1, 2 + x * 3 % 4, moss[2 + x % 2])
        c.rect(19, 17, 1, 8, moss[2])

    def weed(c):
        for k, x in enumerate((6, 11, 16, 21, 25)):
            s = 2 if k % 2 else -2
            c.tube([(x, 27), (x + s, 20), (x - s, 13), (x + s, 5 + k * 3 % 7)], 1.8, 0.8, moss, tone=-0.6 if k % 2 else 0)

    def clam(c):
        r = hexramp("3c2c50", "6a4c74", "a07c94", "d0b0b0", "f4e4d4")
        c.blob(15, 23, 11, 5, r, clip=lambda x, y: y > 20)
        c.rect(5, 18, 20, 3, rgba("2a1428"))
        c.blob(15, 16, 11.5, 9, r, clip=lambda x, y: y < 18)
        for x in (8, 12, 16, 20):
            c.line(x, 17, 15 + (x - 14) * 0.4, 8, r[1])
        for x in range(5, 25, 3):
            c.rect(x, 18, 2, 1, r[4])
        c.blob(15, 20, 2.6, 2.4, hexramp("7a7a98", "a8a8c0", "d4d8e0", "f0f4f4", "ffffff"))

    return [lambda c: pillar(c, stone, 3, True, moss), amphora, coral, head, lambda c: rock(c, stone, top=moss), weed, clam]


def ashen_props():
    ash, lava = hexramp("1a141c", "32262c", "504044", "786460", "a69084"), hexramp("7a1c1c", "c83e20", "f07a2a", "fcb848", "fff0a0")

    def spikes(c):
        crystal(c, ash, ((7, 8, 14, -2), (23, 8, 12, 2), (14, 10, 24, 1)))

    def lavarock(c):
        rock(c, ash, w=23, h=18, seed=3)
        for pts in ([(6, 23), (10, 19), (13, 21), (17, 15)], [(13, 21), (16, 25)], [(19, 22), (23, 18)]):
            for a, b in zip(pts, pts[1:]):
                c.line(*a, *b, lava[2])
                c.line(a[0], a[1] + 1, b[0], b[1] + 1, lava[1])
        c.dot(13, 21, lava[4])
        c.dot(10, 19, lava[3])

    def horned(c):
        b = hexramp("3a2c30", "6c5450", "a48a78", "d0b89c", "f0e4c8")
        c.tube([(10, 12), (4, 10), (3, 3)], 2.4, 0.8, b, tone=-0.4)
        c.tube([(20, 12), (26, 10), (27, 3)], 2.4, 0.8, b, tone=-0.4)
        c.blob(15, 14, 7.5, 7, b)
        c.shape([(10, 18), (20, 18), (18, 27), (12, 27)], b)
        c.ellipse(11.8, 15, 2, 2.6, INK)
        c.ellipse(18.2, 15, 2, 2.6, INK)
        c.dot(12, 15, lava[2])
        c.dot(18, 15, lava[2])
        c.rect(14, 22, 1, 2, b[0])
        c.rect(16, 22, 1, 2, b[0])

    def vent(c):
        c.shape([(9, 12), (21, 12), (27, 27), (3, 27)], ash, dither=0.3)
        c.ellipse(15, 12.5, 6.6, 2.8, lava[1])
        c.ellipse(15, 12.8, 5, 1.8, lava[3])
        c.tube([(19, 14), (21, 20), (20, 24)], 1.4, 1, lava)
        c.blob(12, 6, 3.4, 2.6, ramp("stone"), tone=-1)
        c.blob(17, 4, 2.6, 2.2, ramp("stone"), tone=-1)

    def brazier(c):
        c.shape([(6, 14), (24, 14), (20, 21), (10, 21)], ramp("iron"))
        for x in (9, 15, 20):
            c.rect(x, 21, 2, 6, ramp("iron")[1])
        c.shape([(8, 14), (9, 8), (12, 10), (14, 2), (18, 8), (20, 6), (22, 14)], lava, tone=-0.3)
        c.shape([(11, 14), (14, 7), (18, 14)], lava, tone=1.2)

    return [lambda c: rock(c, ash, w=22, h=16, seed=2), spikes, lavarock, horned,
            lambda c: deadtree(c, hexramp("140e14", "2a1e22", "443034", "6a4c48", "c25a34")), vent, brazier]


def foundry_props():
    iron, brass, rust = ramp("iron"), ramp("gold"), hexramp("35191e", "64302a", "984c34", "c47c50", "e8b48a")

    def pipes(c):
        c.tube([(8, 27), (8, 12), (20, 12), (20, 4)], 4, 4, iron, dither=0)
        for x, y, w, h in ((3, 22, 10, 3), (15, 6, 10, 3)):
            c.shade_box(x, y, w, h, brass)
        c.tube([(22, 27), (22, 20)], 3.6, 3.6, rust, dither=0)
        c.shade_box(17, 19, 10, 3, brass)
        c.stamp(20, 15, ["w.", "gw"], {"w": W, "g": iron[4]})

    def gear(c):
        for k in range(8):
            a = k * math.pi / 4 + 0.2
            c.tube([(15, 16), (15 + math.cos(a) * 11, 16 + math.sin(a) * 11)], 2.4, 2.2, brass, tone=-0.4)
        c.blob(15, 16, 9, 9, brass)
        c.ellipse(15, 16, 5.6, 5.6, brass[1])
        c.ellipse(15, 16, 4.6, 4.6, brass[2])
        c.ellipse(15, 16, 2.4, 2.4, INK)

    def crate(c):
        w = ramp("wood")
        c.shade_box(5, 9, 20, 18, w)
        for y in (13, 18, 22):
            c.rect(6, y, 18, 1, w[1])
        c.shade_box(5, 9, 4, 18, w, 3)
        c.shade_box(21, 9, 4, 18, w, 2)
        c.shade_box(5, 9, 20, 3, w, 3)
        c.line(9, 24, 20, 13, w[3], 2)
        for x, y in ((6, 10), (23, 10), (6, 25), (23, 25)):
            c.dot(x, y, iron[0])

    def anvil(c):
        c.shape([(3, 9), (8, 7), (26, 7), (26, 12), (19, 14), (19, 19), (24, 23), (24, 27), (7, 27), (7, 23), (12, 19), (12, 14)], iron, dither=0.05)
        c.rect(8, 7, 18, 1, iron[4])
        c.rect(8, 23, 15, 1, iron[3])

    def furnace(c):
        c.shape([(5, 10), (9, 5), (21, 5), (25, 10), (25, 27), (5, 27)], iron, dither=0)
        c.shade_box(11, 1, 8, 5, rust)
        c.rect(8, 15, 14, 9, INK)
        c.shape([(9, 24), (10, 18), (13, 21), (15, 16), (18, 20), (20, 18), (21, 24)], ramp("fire"), tone=0.8)
        for x in (11, 15, 19):
            c.rect(x, 15, 1, 9, iron[0])
        for x, y in ((7, 11), (23, 11), (7, 25), (23, 25)):
            c.dot(x, y, brass[3])

    def drums(c):
        barrel(c, hexramp("1c3028", "34523c", "527a4c", "84a85c", "c0d488"), iron, 10, 24, 13, 17)
        barrel(c, rust, iron, 20, 28, 14, 18)
        c.stamp(18, 18, [".y.", "yky", "yyy"], {"y": brass[3], "k": INK})

    return [pipes, gear, crate, anvil, furnace, drums]


def abyss_props():
    v, stone = hexramp("1a0e38", "3c1e70", "6c3cb0", "a878e4", "e8d0ff"), hexramp("17122a", "2e2648", "4c4270", "766c9c", "aca4cc")

    def eyestalk(c):
        c.tube([(8, 27), (8, 20), (10, 14)], 2.4, 1.6, ramp("purple"))
        c.tube([(21, 27), (22, 20), (20, 15)], 2.6, 1.8, ramp("purple"), tone=-0.5)
        eyeball(c, 9.5, 9.5, 6, rgba("7a3cc0"))
        eyeball(c, 21.5, 14, 5, rgba("3c8ac0"))
        c.rect(5, 26, 20, 2, ramp("purple")[1])

    def tentacles(c):
        r = ramp("purple")
        for k, pts in enumerate(([(8, 27), (6, 18), (9, 11), (5, 6)], [(22, 27), (25, 19), (21, 12), (25, 8)], [(15, 27), (13, 17), (18, 10), (15, 3)])):
            l = c.layer()
            l.tube(pts, 3.6, 1, r)
            for i, (x, y) in enumerate(pts[:3]):
                l.over_opaque(x - 1, y - 2, rgba("f0b0d0"))
                l.over_opaque(x - 1, y - 5, rgba("f0b0d0"))
            c.over(l, seam=0.8)

    def obelisk(c):
        c.shape([(11, 6), (15, 1), (19, 6), (22, 25), (8, 25)], stone, dither=0.1)
        c.poly([(15, 1), (19, 6), (22, 25), (16, 25)], stone[1])
        c.stamp(12, 10, [".c.", "c.c", ".c.", "...", "ccc", ".c.", "...", "c.c", ".c."], {"c": v[4]})
        c.shade_box(5, 24, 20, 4, stone)

    def floating(c):
        c.shape([(4, 10), (12, 5), (22, 6), (26, 11), (20, 17), (15, 24), (10, 17)], stone, dither=0.3)
        c.poly([(4, 10), (12, 5), (22, 6), (26, 11), (14, 12)], stone[3])
        c.stamp(11, 7, ["w..w", ".ww."], {"w": v[4]})
        c.rect(20, 22, 3, 2, stone[2])
        c.rect(7, 21, 2, 2, stone[2])

    def rift(c):
        c.shape([(14, 2), (18, 8), (17, 13), (22, 18), (17, 27), (15, 20), (9, 17), (13, 11)], v, tone=0.8)
        c.shape([(14, 6), (16, 10), (15, 14), (19, 18), (16, 23), (14, 18), (11, 16), (14, 12)], hexramp("050308", "050308", "0c0618", "0c0618", "180c30"))
        for x, y in ((6, 8), (24, 10), (8, 24), (23, 25)):
            c.rect(x, y, 2, 2, stone[3])

    return [lambda c: crystal(c, v, ((7, 7, 13, -3), (23, 7, 15, 2), (14, 10, 24, 1))), eyestalk, tentacles, obelisk, floating, rift,
            lambda c: rock(c, stone, w=22, h=16, seed=4)]


def cathedral_props():
    marble, gold, wood = hexramp("3a3448", "645c70", "968c96", "c8bcb4", "f4ecd8"), ramp("gold"), ramp("wood")

    def flame(c, x, y):
        c.stamp(x - 1, y - 4, [".o.", ".yo", "oyo", "oy."], {"o": rgba("f08a30"), "y": rgba("fff0a0")})

    def candles(c):
        for x, h, w in ((8, 10, 4), (20, 8, 5), (14, 16, 5)):
            l = c.layer()
            l.shade_box(x - w // 2, 26 - h, w, h, ramp("bone"), 3)
            l.rect(x - w // 2 + 1, 26 - h, 1, h // 2, ramp("bone")[4])
            c.over(l, seam=0.8)
            flame(c, x, 26 - h)
        c.ellipse(15, 26, 11, 2, ramp("bone")[2])

    def candelabra(c):
        c.rect(14, 10, 2, 16, gold[3])
        c.rect(16, 10, 1, 16, gold[1])
        c.tube([(5, 10), (6, 15), (15, 17), (24, 15), (25, 10)], 1.1, 1.1, gold)
        c.shade_box(9, 25, 12, 3, gold)
        for x, y in ((5, 8), (15, 7), (25, 8)):
            c.rect(x - 1, y, 3, 4, ramp("bone")[4])
            c.rect(x - 2, y + 3, 5, 1, gold[4])
            flame(c, x, y)

    def angel(c):
        for m in (1, -1):
            c.shape([(15, 13), (15 + 5 * m, 5), (15 + 12 * m, 3), (15 + 11 * m, 13), (15 + 6 * m, 19)], marble, tone=-0.5)
            for k in range(3):
                c.line(15 + (6 + 2 * k) * m, 7 + k, 15 + (5 + 2 * k) * m, 16 - k * 2, marble[1])
        l = c.layer()
        l.shape([(12, 12), (18, 12), (21, 25), (9, 25)], marble)
        l.line(13, 15, 12, 24, marble[1])
        l.line(17, 15, 18, 24, marble[1])
        c.over(l, seam=0.6)
        l = c.layer()
        l.blob(15, 8.5, 4.6, 4.6, marble)
        l.rect(12, 8, 2, 2, INK)
        l.rect(16, 8, 2, 2, INK)
        l.line(12, 10, 12, 13, rgba("5a3050"))
        c.over(l, seam=0.6)
        c.shade_box(7, 25, 16, 3, marble, 1)

    def pew(c):
        c.shade_box(3, 9, 24, 9, wood)
        for x in (9, 15, 21):
            c.rect(x, 10, 1, 7, wood[1])
        c.shade_box(3, 18, 24, 4, wood, 3)
        for x in (3, 23):
            c.shade_box(x, 7, 4, 20, wood, 2)
        c.rect(14, 12, 3, 1, gold[3])

    def window(c):
        c.blob(15, 13, 10, 11, marble, p=2.2, clip=lambda x, y: y < 14)
        c.rect(5, 13, 20, 14, marble[2])
        c.rect(5, 13, 1, 14, marble[3])
        c.rect(24, 13, 1, 14, marble[1])
        cols = [rgba(h) for h in ("c84a4a", "e0a23c", "4a8ac8", "6ab070", "9a5ac0")]
        for y in range(5, 25):
            for x in range(7, 23):
                if (y >= 13 or ((x + 0.5 - 15) / 8) ** 2 + ((y + 0.5 - 13) / 8.5) ** 2 <= 1):
                    a = int((math.atan2(y - 13, x - 15) + math.pi) / (math.pi / 4))
                    ring = math.hypot(x + 0.5 - 15, y + 0.5 - 13)
                    k = INK if abs(ring - 4) < 0.6 or x == 15 or (y - 13) in (0, 7) else cols[(a + (ring > 4) * 2) % 5]
                    c.dot(x, y, k if k == INK else mix(k, W, 0.25) if (x + y) % 5 == 0 else k)
        c.shade_box(4, 25, 22, 3, marble)

    def font(c):
        c.shape([(12, 16), (18, 16), (20, 27), (10, 27)], marble, tone=-0.4)
        c.blob(15, 13, 11, 7, marble, clip=lambda x, y: y > 11)
        c.ellipse(15, 11, 11, 3.6, marble[3])
        c.ellipse(15, 11.2, 9, 2.4, rgba("6a1c2c"))
        c.ellipse(13, 10.8, 4, 1, rgba("b03a40"))
        c.tube([(22, 13), (22, 20)], 1, 1.2, ramp("blood"))
        c.rect(8, 26, 14, 2, marble[1])

    return [candles, lambda c: pillar(c, marble, 2), angel, pew, window, font, candelabra]


def heart_props():
    flesh, meat, bone = ramp("flesh"), hexramp("2e0c1e", "5c1a2c", "963440", "c8605a", "f09c84"), ramp("bone")

    def blob_eye(c):
        lump(c, meat, h=18, w=25)
        eyeball(c, 15, 15, 6.4, rgba("c89a30"))
        for x, y in ((6, 22), (24, 21), (21, 25)):
            c.stamp(x, y, ["ll", "ld"], {"l": meat[4], "d": meat[1]})

    def teeth(c):
        lump(c, flesh, h=12, w=26)
        for x, h in ((5, 8), (10, 13), (15, 10), (20, 14), (25, 8)):
            l = c.layer()
            l.shape([(x - 2.5, 24), (x - 1.5, 24 - h), (x + 1, 23 - h), (x + 2.6, 24)], bone)
            c.over(l, seam=0.9)
        c.rect(3, 24, 24, 1, flesh[3])
        c.rect(3, 25, 24, 2, flesh[1])

    def veins(c):
        for pts in ([(14, 27), (14, 16), (7, 10), (6, 3)], [(15, 20), (21, 12), (20, 4)], [(20, 14), (26, 10)], [(10, 13), (4, 14)]):
            c.tube(pts, 2.6, 1, meat)
        for x, y in ((6, 4), (20, 5), (26, 10), (4, 14)):
            l = c.layer()
            l.blob(x if x > 5 else 5, y, 2.8, 2.8, ramp("blood"), tone=0.6)
            c.over(l, seam=0.8)
        c.rect(9, 26, 11, 2, meat[1])

    def pustules(c):
        lump(c, flesh, h=15, w=25)
        for x, y, s in ((9, 18, 4.4), (19, 15, 5), (22, 22, 3), (14, 23, 3)):
            l = c.layer()
            l.blob(x, y, s, s, hexramp("7a3a34", "b86a48", "e0a860", "f4dc90", "fffbd0"))
            c.over(l, seam=0.7)

    def ribs(c):
        c.rect(5, 25, 20, 3, meat[1])
        for x in (6, 12, 18, 24):
            l = c.layer()
            s = -1 if x < 15 else 1
            l.tube([(x, 26), (x + 2 * s, 16), (x, 8), (x - 4 * s, 4)], 1.8, 0.8, bone)
            c.over(l, seam=0.8)
        c.blob(15, 24, 6, 3.5, meat)

    def valve(c):
        c.blob(15, 18, 11, 9.5, meat)
        c.tube([(11, 11), (9, 3)], 3.4, 3, flesh)
        c.ellipse(9, 3.6, 2.2, 1.4, meat[0])
        c.tube([(20, 12), (23, 5)], 2.8, 2.6, ramp("blue"), tone=0.2)
        c.ellipse(23, 5, 1.8, 1.2, rgba("141438"))
        c.line(8, 17, 13, 22, flesh[3])
        c.line(13, 22, 12, 26, flesh[3])
        c.line(17, 15, 22, 20, meat[0])

    return [blob_eye, teeth, veins, pustules, ribs, valve]


def props():
    for b in BIOMES:
        save_strip(f"tiles/{b}_props", [prop(d) for d in globals()[KEY.get(b, b) + "_props"]()])


# --------------------------------------------------------------------------------- landmarks

def castle(f):
    c = Sculpt(48, 48)
    st, roof, wood = hexramp("332c44", "5a5068", "857a88", "b4a8a4", "e4dac4"), hexramp("3a1430", "6e2440", "a83c48", "d86a54", "f8a878"), ramp("wood")

    def wall(x, y, w, h, tone=0):
        l = c.layer()
        l.shape([(x, y), (x + w, y), (x + w, y + h), (x, y + h)], st, tone=tone, dither=0.1, round_=0.75)
        for j in range(y + 4, y + h, 5):
            for i in range(x + 1 + (j // 5 % 2) * 4, x + w - 2, 8):
                l.rect(i, j, 3, 1, st[1 if i > x + w / 3 else 2])
        return l

    keep = wall(11, 16, 26, 28)
    for x in (10, 18, 25, 33):
        keep.shade_box(x, 12, 5, 5, st, 3 if x < 24 else 2)
    keep.rect(10, 17, 28, 1, st[1])
    c.over(keep)
    for x, tone in ((3, 0), (35, -0.7)):
        l = wall(x, 25, 10, 19, tone)
        l.shape([(x - 1, 25), (x + 5, 8), (x + 11, 25)], roof, tone=tone * 0.6)
        l.rect(x - 1, 24, 12, 1, roof[0])
        l.rect(x + 4, 30, 3, 4, INK)
        l.rect(x + 4, 30, 1, 2, rgba("f8d070"))
        c.over(l)
    for x in (18, 30):                                                     # worried eyes
        c.ellipse(x, 25, 4, 4.6, rgba("f4ecdc"))
        c.ellipse(x + 0.5, 25.5, 2.8, 3.6, INK)
        c.rect(x - 1, 23, 2, 2, W)
        c.dot(x + 1, 27, rgba("8a6aa0"))
    c.line(13, 21, 18, 18, st[0], 2)
    c.line(34, 21, 29, 18, st[0], 2)
    c.ellipse(24, 38, 6, 7.5, st[0])                                        # door: a trembling mouth
    c.rect(18, 38, 12, 7, st[0])
    c.ellipse(24, 38.5, 4.6, 6, wood[1])
    c.rect(19.5, 38, 9, 7, wood[1])
    for x in (21, 24, 27):
        c.rect(x, 34 + abs(x - 24) // 2, 1, 10, wood[0])
        c.rect(x - 1, 35 + abs(x - 24) // 2, 1, 9, wood[2])
    c.rect(20, 33, 2, 2, W)
    c.rect(26, 33, 2, 2, W)
    c.dot(27, 40, rgba("eec04a"))
    c.rect(14, 31 + f % 2, 2, 3, rgba("8ccce8"))                            # sweat
    c.dot(14, 31 + f % 2, W)
    c.rect(24, 2, 1, 11, wood[3])                                           # flag
    for i in range(12):
        dy = round(math.sin(i * 0.65 - f * math.pi / 2) * min(1.5, i * 0.3))
        for j in range(7 if i < 9 else 7 - (i - 8)):
            k = 3 if math.cos(i * 0.65 - f * math.pi / 2) > 0.2 else 2
            c.dot(25 + i, 2 + j + dy, roof[k if j < 6 else 1])
    c.outline()
    c.rect(2, 45, 44, 1, SHADOW)
    c.rect(4, 46, 40, 1, SHADOW)
    return c


def portal(f):
    """A toothy stone maw with a turning spiral inside."""
    c = Sculpt(48, 48)
    st, v = hexramp("1e1830", "3c3454", "665a7c", "9686a4", "cabccc"), hexramp("0c0618", "241048", "4c2088", "8a44cc", "d08cf8")
    for k in range(11):
        a = math.pi * (0.86 + 1.28 * k / 10)
        x, y = round(24 + math.cos(a) * 18), round(25 + math.sin(a) * 18.5)
        l = c.layer()
        l.blob(x, y, 5.3 - (k % 2) * 0.5, 5.2, st, p=3, tone=0.3 if k < 6 else -0.5)
        c.over(l, seam=0.9)
    for y in range(48):
        for x in range(48):
            nx, ny = (x + 0.5 - 24) / 14.5, (y + 0.5 - 27) / 16.5
            d = math.hypot(nx, ny)
            if d < 1:
                s = math.sin(math.atan2(ny, nx) * 2 + d * 8 + f * math.pi / 2)
                t = 0 if d < 0.22 else int(1.4 + s * 1.2 + d * 1.6)
                c.px[x, y] = v[max(0, min(4, t))]
    for x, h in ((12, 6), (18, 8), (24, 9), (30, 8), (36, 6)):
        top = 27 - 16.5 * math.sqrt(max(0, 1 - ((x - 24) / 14.5) ** 2))
        c.shape([(x - 3, top - 1), (x + 3, top - 1), (x + 0.5, top + h)], ramp("bone"), tone=0.2)
    for x, tone in ((13, 0), (35, -0.6)):
        l = c.layer()
        l.blob(x - 4 + (4 if x > 24 else 0) * 2 - (0 if x < 24 else 0), 41, 7, 5, st, p=3, tone=tone)
        c.over(l, seam=0.9)
    for s in (-1, 1):                                                       # brow eyes on the arch
        c.ellipse(24 + s * 7, 8 + 0.5, 2, 2.2, INK)
        c.dot(24 + s * 7 + [0, 1, 0, -1][f] * 0.5, 8, rgba("e8a0ff"))
    g = random.Random(f)
    for _ in range(4):
        a, q = g.random() * 6.28, 8 + g.random() * 5
        c.dot(24 + math.cos(a) * q, 28 + math.sin(a) * q, v[4])
    c.outline()
    c.rect(6, 46, 36, 1, SHADOW)
    return c


def rune(f):
    c = Sculpt(30, 30)
    g = [0.15, 0.5, 0.9, 0.5][f]
    st = hexramp("27304a", "44546e", "6a7e90", "94a8ae", "c8d8d0")
    dim, hot = rgba("3c9ab0"), rgba("c8fff0")
    for y in range(3, 27):
        for x in range(3, 27):
            cut = min(x - 3, 26 - x) + min(y - 3, 26 - y)
            if cut < 5:
                continue
            lit, dimmed = cut == 5 and x + y < 29 or y == 3 or x == 3, cut == 5 and x + y > 29 or y == 26 or x == 26
            c.px[x, y] = st[4] if lit else st[0] if dimmed else st[1] if y == 25 or x == 25 else st[3] if x + y < 18 else st[2]
    ink = mix(dim, hot, g)
    for y in range(30):
        for x in range(30):
            d = math.hypot(x + 0.5 - 15, y + 0.5 - 15)
            if abs(d - 9.4) < 0.6:
                c.px[x, y] = ink if (math.atan2(y - 14.5, x - 14.5) * 4 / math.pi + 8.5) % 2 > 0.45 else st[0]
    c.stamp(11, 10, ["...ii...", "..iiii..", ".ii..ii.", "ii.ii.ii", "...ii...", "i..ii..i", "iiiiiiii", "...ii...", "...ii...", "..iiii.."], {"i": ink})
    c.outline(mix(OUT, dim, 0.2 + g * 0.35))
    if f == 2:
        for x, y in ((7, 8), (22, 9), (21, 22), (8, 21)):
            c.dot(x, y, W)
    return c


def landmarks():
    save_strip("tiles/castle", [castle(f) for f in range(4)])
    save_strip("tiles/portal", [portal(f) for f in range(4)])
    save_strip("tiles/rune", [rune(f) for f in range(4)])


if __name__ == "__main__":
    for w in sys.argv[1:] or ["grounds", "props", "landmarks"]:
        globals()[w]()
