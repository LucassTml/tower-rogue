"""Third skin of every tower: the prestige set. The original drawing recast in gold on an onyx foot, with a slow shine and its own jewels."""
import towers as T
from forms import EXTRA
from pixelkit import RAMPS
from skins_kit import *

SKINS, skin = registry()

METAL = {"gold": ["4e2410", "94561a", "d8962a", "f8d04c", "fff6b8"],
         "pale": ["6a4420", "b8863c", "e8c470", "fbeaa4", "fffbe0"],
         "deep": ["3c1810", "74381c", "b06428", "dc9440", "f8cc7c"],
         "onyx": ["0e0a18", "1e1830", "342c4c", "564c74", "8c82ac"]}
METAL = {n: [rgba(h) for h in r] for n, r in METAL.items()}
GOLDS = [METAL[n] for n in ("gold", "pale", "deep")]
PALE = {"iron", "bone", "white", "ice", "snow", "stone", "cloth", "sand", "lilac", "ghost"}
DEEP = {"wood", "brown", "char", "dirt", "copper", "crimson", "brick", "ash", "dark"}
FOOT = {"stone", "dirt", "snow", "void", "blood", "sand"}
LOOKUP = {}
for _name, _r in list(EXTRA.items()) + list(RAMPS.items()):
    for _i, _h in enumerate(_r):
        LOOKUP.setdefault(rgba(_h), (_name, _i))


def gild(c, f, k, keep, body):
    """Recasts everything drawn so far. keep: ramp -> gem ramp left in colour; body: ramps cast in plain gold."""
    shine = 18 if k else 2 + f * 15
    foot = max(y for y in range(c.h) for x in range(c.w) if c.px[x, y][3]) - 4
    for y in range(c.h):
        for x in range(c.w):
            p = c.px[x, y]
            if p[3] == 0 or p in (BLACK, OUT, WHITE, TEETH) or p not in LOOKUP:
                continue
            name, lv = LOOKUP[p]
            if name in keep:
                c.px[x, y] = rp(keep[name])[lv]
                continue
            if (name == "char" and lv < 2) or (name == "blood" and lv == 0):
                c.px[x, y] = rgba("2c0e14")
                continue
            if y >= foot and name in FOOT:
                r = METAL["onyx"]
            else:
                r = GOLDS[0 if name in body else 1 if name in PALE else 2 if name in DEEP else 0]
                d = x + y * 0.5 - shine
                lv += 1 if abs(d) < 2.5 or 4 < d < 5.5 else 0
            c.px[x, y] = r[min(4, lv)]
    c.src.clear()


def prestige(tower, name, keep=None, body=()):
    """Registers the gilded tower; the decorated function adds the ornament on top."""
    def add(ornament):
        def draw(c, f, k):
            T.TOWERS[tower](c, f, k)
            gild(c, f, k, keep or {}, set(body))
            ornament(c, f, k, BOB[f] if not k else 0)
        return skin(tower, name)(draw)
    return add


# ---- jewels ---------------------------------------------------------------------------------

def crown(c, x, y, w=5, gemcol="red", h=5):
    """Crown whose band sits on y."""
    c.fill(P((x - w, y), (x - w - 0.6, y - h), (x - w * 0.5, y - h * 0.45), (x, y - h - 1), (x + w * 0.5, y - h * 0.45), (x + w + 0.6, y - h), (x + w, y)), METAL["gold"], "cyl", bias=0.9)
    c.fill(R(x - w, y - 1.2, 2 * w, 1.8), METAL["pale"], "cyl", ol=False, bias=0.4)
    g = rp(gemcol)
    c.ldot(x - 0.5, y - 1.8, g[4])
    c.ldot(x + 0.5, y - 1.8, g[2])
    for s in (-1, 1):
        c.ldot(x + s * w * 0.66, y - 0.8, g[3])


def laurel(c, x, y, rx, ry, n=5):
    """Two emerald branches rising from (x, y + ry)."""
    for s in (-1, 1):
        for i in range(n):
            a = math.pi / 2 - s * (0.35 + i * 0.36)
            px, py = x + rx * math.cos(a), y + ry * math.sin(a)
            c.fill(L(px, py, px + s * 1.4, py - 2, 1.2, 0.6), "green", "flat", bias=0.6 + (i % 2) * 0.8)


def wings(c, x, y, f, span=7):
    for s in (-1, 1):
        for i in range(3):
            c.fill(L(x, y + i * 2, x + s * (span - i * 1.6), y - 3 + i * 2.6 - WOB[f] * 0.5, 1.4, 0.9), METAL["pale"], d=1.4, bias=0.6 - i * 0.3)


def top_hat(c, x, y, w=5, band="red"):
    c.fill(R(x - w * 0.66, y - 6, w * 1.32, 6), METAL["onyx"], "cyl", bias=0.4)
    c.fill(R(x - w * 0.66, y - 2.4, w * 1.32, 1.6), band, "cyl", ol=False, bias=0.8)
    c.fill(R(x - w - 1, y - 0.6, 2 * w + 2, 1.6, 0.6), METAL["onyx"], "hcyl", bias=1)


def coin(c, x, y, r=2):
    c.fill(E(x, y, r, r), METAL["gold"], "ball", bias=0.9)
    c.ldot(x, y, METAL["gold"][1])


def halo(c, x, y, rx, ry=1.8):
    c.fill(E(x, y, rx, ry) - E(x, y, rx - 1.6, ry - 0.9), METAL["pale"], "flat", bias=1.4)


# ---- the set --------------------------------------------------------------------------------

@prestige("archer", "Bow Royale", {"honey": "soul"}, ("red",))
def _(c, f, k, b):
    gem(c, 16, 8, 2.6, "red")
    for x in (7, 25):
        c.rect(x, 12, 1, 2, rp("red")[3])


@prestige("cannon", "Loaded", {}, ("iron",))
def _(c, f, k, b):
    laurel(c, 16, 28, 11, 8, 4)
    gem(c, 16, 16.4 + b * 0.5 + [0, 2.4, 1.2][k], 2, "red")


@prestige("frost", "Frozen Assets", {}, ("ice",))
def _(c, f, k, b):
    gem(c, 16, 11, 2.2, "blue", 3)
    gem(c, 6.6, 29, 1.6, "ice")
    gem(c, 25.6, 27, 1.6, "ice")
    crown(c, 16, 8, 4.4, "blue", 4)


@prestige("brazier", "Money to Burn", {"ember": "ember", "fire": "ember"}, ("iron",))
def _(c, f, k, b):
    for x, r in ((9, "blue"), (16, "red"), (23, "blue")):
        gem(c, x, 27, 1.8, r)
    for i, x in enumerate((6, 26)):
        coin(c, x, 20 - (f + i) % 2, 1.8)


@prestige("venom", "Filthy Rich", {"toxic": "toxic", "pink": "red", "flesh": "flesh"}, ("leaf",))
def _(c, f, k, b):
    crown(c, 16, 12 + b * 0.6, 5.4, "toxic", 6)


@prestige("tesla", "Current Currency", {"purple": "purple"}, ("copper",))
def _(c, f, k, b):
    crown(c, 16, 5, 4, "purple", 3)
    for i, y in enumerate((20, 28)):
        gem(c, 16, y, 1.7, "purple")


@prestige("mortar", "Gold Standard", {}, ("moss",))
def _(c, f, k, b):
    for x, r in ((8, "red"), (16, "blue"), (24, "red")):
        gem(c, x, 31, 1.7, r)
    if not k:
        for x, y in ((12, 13), (17, 12.6), (21, 13.4)):
            coin(c, x, y, 1.8)


@prestige("ballista", "Top Bolt", {}, ("wood", "brown"))
def _(c, f, k, b):
    wings(c, 16, 21, f, 9)
    c.fill(R(13, 18, 6, 10, 2), METAL["gold"], "cyl", bias=0.4)
    gem(c, 16, 22, 2.2, "red")


@prestige("beacon", "Blood, Sweat and Bling", {"red": "crimson", "ember": "ember"}, ())
def _(c, f, k, b):
    laurel(c, 16, 24, 8, 8, 5)
    gem(c, 16, 16, 2, "red")


@prestige("alchemist", "Lead No More", {"blue": "blue", "ice": "ice"}, ("copper",))
def _(c, f, k, b):
    for x, y in ((5, 36), (8, 34.6), (12, 36.4), (21, 36), (25, 34.8), (27, 36.6)):
        coin(c, x, y, 1.8)
    gem(c, 7.6, 25, 2.2, "red")


@prestige("obelisk", "Eye Bling", {"pink": "soul"}, ("void",))
def _(c, f, k, b):
    y = b - (1 if k else 0)
    gem(c, 16, 7 + y, 1.8, "purple")
    for s in (-1, 1):
        c.fill(C([(16 + s * 7, 24 + y), (16 + s * 11, 19 + y), (16 + s * 8, 13 + y)], 1.2, 0.7), METAL["pale"], d=1.2, bias=0.6)


@prestige("slinger", "Stone Rich", {"stone": "ice", "leaf": "green"}, ("wood",))
def _(c, f, k, b):
    c.fill(R(10.6, 20.4, 10.8, 1.8), "green", "cyl", bias=0.8)
    gem(c, 16, 21, 2, "red")
    if not k:
        y = 12.6 + b
        c.fill(P((11.4, y - 1.6), (13.4, y - 4.4), (18.6, y - 4.4), (20.6, y - 1.6), (16, y + 3.4)), "ice", "flat", bias=0.8)
        c.fill(P((13.6, y - 1.6), (18.4, y - 1.6), (16, y + 3)), "white", "flat", ol=False, bias=1.4)


@prestige("spikes", "Sharp Investment", {}, ("stone",))
def _(c, f, k, b):
    # monocle and chain
    c.fill(E(21, 26, 3.8) - E(21, 26, 2.7), METAL["pale"], "flat", bias=1.2)
    c.path([(24, 28), (26, 31), (25, 34)], METAL["pale"][3])
    for x, y, r in ((9, 17, "red"), (16, 13.4, "blue"), (22.6, 17, "red")):
        gem(c, x, y, 1.6, r)


@prestige("thornvine", "Gilded Thorn", {"green": "green", "bone": "bone"}, ("red",))
def _(c, f, k, b):
    crown(c, 16, 6.6, 5, "pink", 4)
    for x, y in ((8, 14), (24, 14)):
        gem(c, x, y, 1.7, "pink")


@prestige("lantern", "Golden Hour", {}, ("iron", "honey"))
def _(c, f, k, b):
    gem(c, 8.6, 30, 2.4, "purple")
    gem(c, 22.4, 24, 1.7, "red")
    laurel(c, 8.6, 31, 5, 4.6, 3)


@prestige("gatling", "Cash Flow", {"white": "white"}, ("iron",))
def _(c, f, k, b):
    top_hat(c, 16, 7, 4.4)
    gem(c, 16, 20.4, 2, "red")


@prestige("sawblade", "Cutting Costs", {"white": "white", "red": "green"}, ("iron",))
def _(c, f, k, b):
    dy = [0, -1.6, -0.8][k]
    a0 = (f + k * 1.5) * math.pi / 24
    for i in range(4):
        a = a0 + i * math.pi / 2 + 0.6
        gem(c, 16 + 8 * math.cos(a), 17 + dy + 8 * math.sin(a), 1.6, ("red", "ice")[i % 2])


@prestige("blunderbuss", "Big Spender", {"flesh": "flesh"}, ("brass",))
def _(c, f, k, b):
    q = [0, 2, 1][k]
    c.path([(6, 25 + q), (9, 29 + q), (16, 31 + q), (23, 29 + q), (26, 25 + q)], METAL["pale"][4])
    c.path([(6, 26 + q), (9, 30 + q), (16, 32 + q), (23, 30 + q), (26, 26 + q)], METAL["deep"][1])
    c.fill(E(16, 33 + q * 0.5, 3.8), METAL["gold"], "ball", bias=0.9)
    c.stamp(15, 31 + q // 2, [".g", "gg", "g.", "gg", ".g"], {"g": rp("green")[2]})


@prestige("cryomortar", "Cold Cash", {"ice": "ice"}, ("blue",))
def _(c, f, k, b):
    for x, r in ((8, "blue"), (16, "ice"), (24, "blue")):
        gem(c, x, 31.4, 1.9, r)


@prestige("leech", "Tax Collector", {"crimson": "crimson"}, ("flesh",))
def _(c, f, k, b):
    top = [8.6, 7, 7.8][k]
    top_hat(c, 16 + WOB[f], top - 1.6, 4.6, "green")
    coin(c, 16 + WOB[f], top + 4, 2)


@prestige("totem", "Idol Rich", {"red": "red", "honey": "blue", "teal": "teal", "ember": "soul"}, ("wood",))
def _(c, f, k, b):
    gem(c, 16, 9 - (k == 1), 2.2, "teal")
    for x in (4.6, 27.4):
        gem(c, x, 26, 1.5, "red")


@prestige("railgun", "Fast Money", {"blue": "blue", "ice": "ice"}, ("snow",))
def _(c, f, k, b):
    for s in (-1, 1):
        for y, r in ((14, "red"), (23, "green")):
            gem(c, 16 + s * 6, y, 1.6, r)
    laurel(c, 16, 28, 8, 6, 3)


@prestige("prism", "Twenty-Four Karat", {"ice": "ice", "blue": "blue", "pink": "pink"}, ())
def _(c, f, k, b):
    crown(c, 16, 7 + b, 3.6, "red", 4)
    gem(c, 16, 34, 2.2, "purple")


@prestige("stormcloud", "Gold Lining", {}, ("stone", "blue"))
def _(c, f, k, b):
    gem(c, 16, 27, 2, "blue", 2.8)
    if not k:
        for i, (x, y) in enumerate(((6, 23), (25.6, 22), (9, 28), (23.6, 29))):
            coin(c, x, y + (f + i) % 4, 1.6)
    for x, y in ((8, 14), (25, 14)):
        gem(c, x, y, 1.6, "ice")


@prestige("beehive", "Honey Money", {}, ("honey",))
def _(c, f, k, b):
    crown(c, 16, 7, 4.4, "red", 4)
    for x, y in ((9, 17), (23, 17), (16, 13)):
        c.fill(star(x, y, 2.4, 0.86, 6), "honey", "flat", bias=-0.6)
        c.ldot(x - 0.5, y - 0.5, WHITE)


@prestige("vault", "Too Big to Fail", {"purple": "soul", "pink": "pink"}, ("iron",))
def _(c, f, k, b):
    crown(c, 16, 8, 6, "red", 5)
    for x, y, r in ((6.6, 12, "red"), (25.4, 12, "blue"), (6.6, 29, "blue"), (25.4, 29, "red")):
        gem(c, x, y, 1.8, r)


@prestige("dragonhead", "Dragon's Hoard", {"ember": "ember"}, ("red", "crimson"))
def _(c, f, k, b):
    y = b * 0.6 - (1 if k else 0)
    gem(c, 16, 8 + y, 2.2, "red", 3)
    for s in (-1, 1):
        c.rect(16 + s * 12 - (s > 0), 8 + y, 2, 1, rp("red")[3])
    if not k:
        for x, r in ((10.6, "blue"), (16, "red"), (21.4, "blue")):
            gem(c, x, 32.4, 1.7, r)


@prestige("timespire", "Time Is Money", {}, ("teal",))
def _(c, f, k, b):
    wings(c, 16, 29, f, 13)
    c.fill(R(10, 27.4, 12, 7), METAL["deep"], "cyl", bias=0.2)
    gem(c, 16, 30.6, 2.2, "blue")
    for x, y in ((16, 10), (9, 16.6), (23, 16.6)):
        c.rect(x - 0.5, y, 1, 2, rp("red")[2])


@prestige("reaper", "Death and Taxes", {"soul": "soul"}, ("robe",))
def _(c, f, k, b):
    crown(c, 16, 8.4 + b * 0.6, 4.6, "purple", 4.6)
    gem(c, 16, 23.4, 2.2, "purple")


@prestige("gravwell", "Money Pit", {}, ("purple", "void"))
def _(c, f, k, b):
    cy = 15 + b * 0.6
    for i in range(3):
        u = f * math.pi / 8 + i * 2.1 + k * 0.5
        coin(c, 16 + 12 * math.cos(u), cy + 11 * math.sin(u), 2.2)
    for s, r in ((-1, "purple"), (1, "purple")):
        gem(c, 16 + s * 10.6, 24, 1.8, r)
    gem(c, 16, 33, 2, "red")


@prestige("sunforge", "Sunny Money", {"ember": "ember"}, ("honey",))
def _(c, f, k, b):
    y = 11 + b * 0.6
    ox = METAL["onyx"]
    c.rect(9, y - 1, 14, 1, ox[0])
    for x in (10, 17):
        c.rect(x, y - 1, 5, 5, ox[0])
        c.rect(x + 1, y, 3, 2, ox[1])
        c.seg(x + 1 + (f % 3), y + 1.4, x + 2 + (f % 3), y + 0.4, WHITE)
    gem(c, 16, 27, 2.2, "red")


@prestige("worldtree", "Grows on Trees", {}, ("leaf",))
def _(c, f, k, b):
    w = WOB[f] * 0.5
    for x, y, r in ((7, 18, "red"), (25.4, 18, "blue"), (16, 11.4, "green"), (23, 5.6, "red"), (10, 8, "blue")):
        gem(c, x + w, y, 1.9, r)
    for x, y in ((5, 35), (27, 35)):
        coin(c, x, y, 1.8)


@prestige("the_eye", "All That Glitters", {"crimson": "green", "ember": "soul", "white": "white", "blood": "blood"}, ("flesh",))
def _(c, f, k, b):
    crown(c, 16, 6 + b * 0.5, 5.6, "green", 4)
    gem(c, 16, 27.6, 2.2, "red")
