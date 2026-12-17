"""v3.3 heroes: bram, vex, tilda, ash and their twisted _alt forms (32x32 idle strips, 64x64 portraits).

python3 world3_heroes.py [id ...]
"""
import sys

from forms import *
from heroes import TEETH, drip, eye, eyeball, eyes, feet, hand, shine, smile
from pixelkit import save_strip


def alt(c):
    return getattr(c, "noeyes", False)


# ---- bram, the bell-ringer monk --------------------------------------------------------------

def bell(c, f, x, y, s=1.0, r="gold"):
    """Hand bell hanging from (x, y); the clapper swings."""
    c.fill(R(x - 0.7 * s, y - 2.4 * s, 1.4 * s, 2.6 * s), "wood", "cyl")
    c.fill(P((x - 3.4 * s, y + 7 * s), (x - 2.6 * s, y + 2 * s), (x - 1.4 * s, y + 0.4 * s), (x + 1.4 * s, y + 0.4 * s),
             (x + 2.6 * s, y + 2 * s), (x + 3.4 * s, y + 7 * s)), r, "cyl", bias=0.3)
    c.fill(E(x, y + 7 * s, 3.8 * s, 1.1 * s), r, "hcyl", bias=-0.6)
    c.fill(E(x + [0, 0.8, 0, -0.8][f] * s, y + 8.4 * s, 1 * s, 1 * s), "iron", "ball")


def bram(c, f, hy, P_):
    feet(c, "char")
    c.fill(P((9, 19), (23, 19), (25.5, 29), (6.5, 29)), "brown", d=3)
    c.fill(R(9.6, 23, 12.8, 1.3), "sand", "flat", ol=False, bias=0.4)
    c.fill(L(12, 24, 11.2, 28, 0.6), "sand", "flat", ol=False)
    with c.shifted(0, hy):
        c.fill(E(16, 20.6, 10, 3.6), "brown", d=2, bias=-0.3)
        face = E(16, 13.8, 9.6, 8.2)
        c.fill(face, "skin", "ball", dither=0.15)
        ring = (E(16, 13.8, 10.1, 8.5) - E(16, 10.2, 7.8, 6.6)) & S(lambda x, y: y < 16.4)
        c.fill(ring, "brown", d=1.5, bias=-0.2)
        c.lift(E(13, 8.2, 2.6, 1.4), 1)
        eyes(c, f, 15.4)
        if not alt(c):
            c.seg(10.4, 12, 13.4, 11.7, rp("wood")[1])
            c.seg(18.6, 11.7, 21.6, 12, rp("wood")[1])
        c.flat(E(10.4, 18.2, 1.4, 0.8), rp("flesh")[3])
        c.flat(E(21.6, 18.2, 1.4, 0.8), rp("flesh")[3])
        smile(c, 16, 18.8, 3, 0.7, rgba("5a2f3a"))
        if P_:
            c.fill(E(16, 17.2, 1.4, 1.0), "skin", "ball", ol="in", bias=0.4)
    bell(c, f, 25.6, 19.6)
    hand(c, 25.6, 17.6, "skin")
    hand(c, 7.2, 25, "skin")


def bram_alt(c, f, hy, P_):
    bram(c, f, hy, P_)
    with c.shifted(0, hy):
        c.fill(P((7, 19.4), (8, 11), (10.2, 5.8), (13.4, 3.4), (18.6, 3.4), (21.8, 5.8), (24, 11), (25, 19.4)), "gold", "cyl", bias=0.2)
        c.fill(E(16, 19.6, 10, 1.6), "gold", "flat", bias=-1)
        c.fill(R(14.6, 0.6, 2.8, 2.6), "gold", "cyl")
        crack = P((14.6, 5), (16.6, 8), (14.2, 11), (17, 14.6), (15, 17.6), (12.6, 15), (11.4, 11.6), (13.2, 9))
        c.flat(crack, BLACK)
        shine(c, f, 13.8, 12.6, 1.2, 1.4, "ember")
        c.path([(19, 6), (20.6, 9), (19.6, 12)], rp("gold")[1])
        c.fill(L(16, 20, 16, 23.6 + [0, 0.4, 0.6, 0.2][f], 1.4, 1.9), "flesh", "soft", d=1.5, bias=0.3)
        c.seg(16, 21, 16, 23, rp("flesh")[1])
        drip(c, f, 21.4, 20.6, 1.4, "blood")


# ---- vex, the goblin alchemist ---------------------------------------------------------------

def vex(c, f, hy, P_):
    feet(c, "char")
    c.fill(P((10, 19), (22, 19), (24, 28.6), (8, 28.6)), "brown", d=3)
    c.fill(P((11.8, 20), (20.2, 20), (21.2, 28.4), (10.8, 28.4)), "cloth", "flat", ol="in", bias=0.3)
    c.flat(E(13.4, 25, 1.1, 0.8), rp("toxic")[2])
    c.flat(E(18.4, 22.8, 0.9, 0.7), rp("purple")[3])
    with c.shifted(0, hy):
        for s in (-1, 1):
            c.fill(P((16 + s * 6.5, 11.4), (16 + s * 15.4, 8.2), (16 + s * 8.6, 17.4)), "green", d=2, bias=-0.2)
            c.flat(P((16 + s * 9, 12.6), (16 + s * 13, 10.2), (16 + s * 9.6, 15)), rp("flesh")[2])
        c.fill(C([(16, 7.4), (14.6, 4.4), (17.6, 2.4)], 1.5, 0.5), "char", d=1)
        c.fill(E(16, 14.6, 9, 7.6), "green", "ball", dither=0.12)
        c.fill(R(7, 8.2, 18, 2), "char", "hcyl")
        for x in (12.4, 19.6):
            c.fill(E(x, 9, 2.7, 2.3), "brass", "ball", bias=0.3)
            c.fill(E(x, 9, 1.7, 1.4), "ice", "ball", ol="in", bias=0.4)
        eyes(c, f, 14.8, gap=3.8, rx=1.8, ry=2.2)
        c.fill(C([(16, 14.6), (17.8, 17.2), (16.6, 19.2)], 1.6, 1.0), "green", d=1.5, bias=0.4)
        smile(c, 16, 19.8, 6, 0.8)
        c.flat(R(17.6, 20.1, 1, 1), TEETH)
        c.flat(R(13.4, 20.1, 1, 1), TEETH)
    bub = [0, 1, 2, 3][f]
    c.fill(R(24.6, 17.4, 2, 3), "white", "cyl", bias=0.4)
    c.fill(R(24.3, 16.4, 2.6, 1.4), "wood", "flat")
    c.fill(E(25.6, 23.6, 3.6, 3.6), "white", "ball", bias=0.6)
    c.fill(E(25.6, 24.4, 3.2, 2.8) & S(lambda x, y: y > 22.4), "toxic", "ball", ol=False, bias=0.4)
    c.ldot(25 + bub % 2, 15 - bub, rp("toxic")[3])
    c.ldot(26.4 - bub % 2, 13.6 - bub * 0.8, rp("toxic")[4])
    hand(c, 23, 25, "green")
    hand(c, 7.4, 25, "green")


def vex_alt(c, f, hy, P_):
    vex(c, f, hy, P_)
    with c.shifted(0, hy):
        c.fill(E(21.4, 10, 5.2, 4.6), "pink", "ball", bias=0.2)
        for x, y, q in ((19.6, 6.4, 1), (24.6, 12, 0.9), (18, 12.6, 0.8)):
            c.fill(E(x, y, q, q), "toxic", "ball", ol="in", bias=0.6)
        eyeball(c, 22, 9.6, 2.2, "toxic", ([0, 0.5, 0, -0.5][f], 0.3))
        eye(c, f, 12, 15)
        shine(c, f, 19.6, 15.6, 1.4, 1.6, "toxic")
        c.flat(P((12, 19.2), (20.4, 19.2), (18.6, 21.6), (13.6, 21.6)), BLACK)
        for x in (12.8, 14.8, 16.8, 18.8):
            c.flat(P((x, 19.2), (x + 1.4, 19.2), (x + 0.7, 20.6)), TEETH)
        drip(c, f, 15, 21.4, 0.8, "toxic")
    c.path([(24, 21.6), (25.6, 23.4), (24.8, 25), (26.4, 26.4)], BLACK)
    drip(c, f, 27, 27, 0.8, "toxic")


# ---- tilda, the clockwork girl ---------------------------------------------------------------

def tilda(c, f, hy, P_):
    w = [2.6, 1.5, 0.5, 1.5][f]
    c.fill(L(5, 22, 9, 22, 0.7), "brass", "hcyl", ol=True)
    c.fill(E(3.6, 20.2, w, 1.9) | E(3.6, 23.8, w, 1.9), "brass", "ball", bias=0.2)
    feet(c, "char")
    c.fill(P((10, 19), (22, 19), (25, 28.4), (7, 28.4)), "blue", d=3)
    c.fill(P((7.6, 27), (24.4, 27), (25, 28.4), (7, 28.4)), "white", "flat", ol=False, bias=0.3)
    c.fill(P((12, 19), (20, 19), (18.4, 21.8), (16, 20.6), (13.6, 21.8)), "white", "flat", ol="in", bias=0.5)
    for y in (23, 25.4):
        c.fill(E(16, y, 0.9, 0.9), "brass", "ball", ol="in")
    with c.shifted(0, hy):
        for s in (-1, 1):
            c.fill(C([(16 + s * 8, 11), (16 + s * 11.6, 15), (16 + s * 11, 20.4)], 2.7, 1.5), "copper", d=2)
            c.fill(E(16 + s * 10.4, 13, 1.6, 1.2), "brass", "ball", ol="in", bias=0.5)
        c.fill(E(16, 14.2, 9, 7.8), "pale", "ball", dither=0.1)
        c.fill(E(16, 13, 9.8, 8.8) & S(lambda x, y: y < 10.2 + abs(x - 16) * 0.28 - (0.9 if int(x) % 3 == 0 else 0)), "copper", d=3)
        c.fill(E(22.6, 6.4, 2.5, 2.5) | E(22.6, 6.4, 3.2, 0.9) | E(22.6, 6.4, 0.9, 3.2), "brass", "ball", bias=0.2)
        c.flat(E(22.6, 6.4, 0.8, 0.8), rp("brass")[0])
        for x in (13, 19):
            c.seg(x, 19, x, 21.4, rp("pale")[1])
        c.flat(E(10.8, 17.4, 1.3, 0.8), rp("pink")[3])
        c.flat(E(21.2, 17.4, 1.3, 0.8), rp("pink")[3])
        eyes(c, f, 15, gap=3.8)
        smile(c, 16, 18.4, 2.4, 0.5, rgba("84305e"))
    c.fill(P((23.6, 27), (28.4, 27), (27.8, 22.4), (24.2, 22.4)), "iron", "cyl", bias=0.3)
    c.fill(L(27.6, 23.4, 30, 20.4, 0.5), "iron", "flat", ol=True, bias=0.8)
    hand(c, 24, 24.4, "pale")
    hand(c, 8, 25, "pale")


def tilda_alt(c, f, hy, P_):
    tilda(c, f, hy, P_)
    c.path([(5, 20), (6.4, 18.6), (6, 17)], BLACK)
    with c.shifted(0, hy):
        hole = P((16.4, 9.6), (24.6, 11), (24.6, 18), (21, 20.2), (17.6, 18.8), (18.6, 15.4), (16, 13.4))
        c.fill(hole, "char", "flat", ol="in", bias=-0.5)
        c.fill(E(21.6, 17.6, 2.3, 2.3) | E(21.6, 17.6, 3, 0.7) | E(21.6, 17.6, 0.7, 3), "brass", "ball", ol="in", bias=-0.2)
        shine(c, f, 20.6, 13.6, 1.5, 1.7, "red")
        c.path([(16.4, 9.6), (15, 7.6), (15.6, 5.4)], BLACK)
        c.path([(17.6, 18.8), (16.2, 20.6), (16.6, 22)], BLACK)
        c.flat(E(11.6, 15, 2.3, 2.6 if f != 3 else 0.6), BLACK)
        for dx, dy in ((-0.7, -0.7), (0.7, -0.7), (-0.7, 0.7), (0.7, 0.7)):
            if f != 3:
                c.ldot(11.6 + dx, 15 + dy, rp("pale")[2])
        c.flat(R(13, 19.6, 6, 1.8 + [0, 0.4, 0.8, 0.4][f]), BLACK)
        drip(c, f, 11, 17.6, 1.6, "char")


# ---- ash, the fallen angel -------------------------------------------------------------------

def ash(c, f, hy, P_):
    w = [0, 0.6, 1, 0.6][f]
    for s in (-1, 1):
        wing = P((16 + s * 6, 17), (16 + s * 10, 4 - w), (16 + s * 13.4, 1.6 - w), (16 + s * 15.6, 6 - w), (16 + s * 15.6, 15), (16 + s * 14.4, 20.6),
                 (16 + s * 12.4, 24), (16 + s * 10, 22), (16 + s * 7, 23))
        c.fill(wing, "char", d=2.5, bias=0.6)
        for k in range(3):
            c.seg(16 + s * (15.4 - k * 1.8), 14 + k * 3, 16 + s * (9.6 - k * 0.4), 15 + k * 2.4, rp("char")[0])
            c.ldot(16 + s * (15 - k * 1.4), 16 + k * 3, rp("ember")[2])
    feet(c, "char")
    robe = P((10, 19), (22, 19), (24.5, 28.6), (21, 27.6), (18.6, 28.6), (16, 27.4), (13, 28.6), (10.6, 27.6), (7.5, 28.6))
    c.fill(robe, "white", d=3)
    c.lift(E(19.4, 26.6, 2.6, 1.6) | E(12, 24.6, 1.6, 1), -2)
    c.fill(R(10.6, 22.4, 10.8, 1.3), "gold", "flat", ol=False)
    with c.shifted(0, hy):
        c.fill(E(16, 13.4, 10.2, 9) | C([(7.4, 14), (6.6, 19), (8, 22)], 2, 1.2) | C([(24.6, 14), (25.4, 19), (24, 22)], 2, 1.2), "sand", d=4)
        face = E(16, 15, 8.2, 6.8)
        c.fill(face, "pale", "ball", dither=0.12)
        c.fill(E(16, 13, 10.2, 9) & S(lambda x, y: y < 10.4 + abs(x - 16) * 0.2 - (1 if int(x) % 4 == 1 else 0)), "sand", d=3, bias=0.2)
        eyes(c, f, 15.4)
        if not alt(c):
            c.seg(10.6, 12, 13.2, 11.2, rp("sand")[0])
            c.seg(18.8, 11.2, 21.4, 12, rp("sand")[0])
            c.seg(11.6, 18.2, 11.6, 19.8, rp("pale")[1])
            smile(c, 16, 19.6, 2.6, -0.6, rgba("5a2f3a"))
            hb = [0, -0.4, -0.8, -0.4][f]
            halo = (E(17.4, 3.6 + hb, 6, 1.8) - E(17.4, 3.6 + hb, 4.2, 0.9)) - R(20.4, 0, 1.6, 8)
            c.fill(halo, "gold", "flat", bias=0.8)
    hand(c, 7.6, 25, "pale")
    hand(c, 24.4, 25, "pale")


def ash_alt(c, f, hy, P_):
    ash(c, f, hy, P_)
    for s in (-1, 1):
        c.path([(16 + s * 7, 16), (16 + s * 11, 4), (16 + s * 13.4, 2)], rp("bone")[3])
        c.path([(16 + s * 13.4, 2), (16 + s * 15, 6), (16 + s * 14.2, 21)], rp("bone")[2])
    with c.shifted(0, hy):
        for s in (-1, 1):
            h = [(16 + s * 6, 7), (16 + s * 9.6, 3.4), (16 + s * 8.6, -0.4)]
            c.fill(C(h, 1.6, 0.5), "bone", d=1.5, bias=-0.2)
        shine(c, f, 12, 15.4, 2, 2.2, "ember")
        shine(c, f, 20, 15.4, 2, 2.2, "ember")
        shine(c, f, 16, 10.4, 1, 1.4, "ember")
        c.flat(P((11.6, 18.4), (20.4, 18.4), (18.8, 21), (13.2, 21)), BLACK)
        for x in (12.4, 18.4):
            c.flat(P((x, 18.4), (x + 1.4, 18.4), (x + 0.7, 20.4)), TEETH)
        drip(c, f, 12, 17.6, 1.6, "char")
        drip(c, f, 20, 17.6, 1.0, "char")
        hb = [0, -0.4, -0.8, -0.4][f]
        ring = E(16, 3 + hb, 6.4, 1.8) - E(16, 3 + hb, 4.6, 0.9)
        c.fill(ring, "iron", "flat", bias=-0.4)
        for x in (10.4, 13.6, 18.4, 21.6):
            c.fill(P((x - 0.7, 3.4 + hb), (x + 0.7, 3.4 + hb), (x, 1 + hb)), "iron", "flat", ol=False, bias=0.4)


ALT_RAMPS = {
    "bram": {"brown": "robe", "skin": "pale", "gold": "copper", "wood": "char", "sand": "blood"},
    "vex": {"green": "purple", "toxic": "blood", "brass": "iron", "ice": "crimson", "cloth": "char"},
    "tilda": {"blue": "robe", "copper": "char", "pale": "white", "white": "cloth"},
    "ash": {"char": "crimson", "sand": "char", "pale": "ash", "white": "robe", "gold": "iron"},
}
BASE = ["bram", "vex", "tilda", "ash"]


def build(name):
    fn = globals()[name]
    is_alt = name.endswith("_alt")
    REMAP.clear()
    REMAP.update(ALT_RAMPS[name[:-4]] if is_alt else {})
    frames = []
    for f in range(4):
        c = Art(32, 32)
        c.noeyes = is_alt
        fn(c, f, [0, 1, 1, 0][f], False)
        c.outline()
        c.erase_margin()
        frames.append(c)
    save_strip("heroes/" + name, frames)
    c = Art(64, 64, 2.45, 32 - 16 * 2.45, 32 - 13.5 * 2.45)
    c.noeyes = is_alt
    fn(c, 0, 0, True)
    c.outline()
    save_strip("heroes/" + name + "_portrait", [c])
    REMAP.clear()


if __name__ == "__main__":
    for n in BASE + [b + "_alt" for b in BASE]:
        if len(sys.argv) < 2 or n in sys.argv[1:]:
            build(n)
