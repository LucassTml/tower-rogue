"""Gold prestige skins (_3) for the v3.3 towers, made with the skins_gold generator.

python3 skins_gold3.py [tower ...]              writes sprites/skins/<tower>_3(_fire)
python3 skins_gold3.py sheet out.png [tower ...]  review sheet (skins.py layout)
"""
import sys

import skins_gold as G
import towers as T
import towers3 as T3
from skins_gold import coin, crown, halo, laurel, prestige
from skins_kit import *
from pixelkit import save_strip

T.TOWERS.update(T3.TOWERS3)
T.NO_FIRE.update(T3.NO_FIRE3)


@prestige("bellringer", "Ring of Gold", {"pink": "pink"}, ("brass",))
def _(c, f, k, b):
    for x in (7, 25):
        gem(c, x, 21, 1.6, "red")
    gem(c, 16, 6, 1.8, "blue")


@prestige("catapult", "Gold Lob", {}, ("stone",))
def _(c, f, k, b):
    gem(c, 16, 29, 1.8, "red")
    for x in (2.6, 29.4):
        coin(c, x, 36, 1.6)


@prestige("scarecrow", "Man of Straw Means", {"teal": "green"}, ("red",))
def _(c, f, k, b):
    gem(c, 19.4, 23, 1.8, "red")
    for x in (11, 21):
        coin(c, x, 35.6, 1.6)


@prestige("owl_nest", "Night Owl Royale", {"honey": "soul", "ember": "ember"}, ("brown",))
def _(c, f, k, b):
    laurel(c, 16, 26, 12, 6, 4)
    gem(c, 16, 29, 1.6, "red")


@prestige("tar_pit", "Black Gold", {"dark": "dark", "pink": "pink"}, ("stone",))
def _(c, f, k, b):
    crown(c, 16, 11.4 + b * 0.5 - (k == 1), 4.4, "red", 4)


@prestige("mirror", "Vanity", {"ghost": "ghost", "purple": "red"}, ("brass",))
def _(c, f, k, b):
    for x, y in ((7.4, 6), (24.6, 6), (7.4, 21), (24.6, 21)):
        gem(c, x, y, 1.4, "red")


@prestige("mine_cart", "Gold Rush", {"red": "red", "fire": "fire"}, ("iron",))
def _(c, f, k, b):
    for x, y in ((3, 32), (29, 32.6), (5.4, 34)):
        coin(c, x, y, 1.6)
    gem(c, 16, 21, 1.6, "blue")


@prestige("piggy_bank", "Old Money", {}, ("pink",))
def _(c, f, k, b):
    c.fill(E(21, 20 + b * 0.5, 3.4) - E(21, 20 + b * 0.5, 2.4), G.METAL["pale"], "flat", ol=False, bias=1.4)
    c.seg(24, 22 + b * 0.5, 25, 30, G.METAL["pale"][3])
    for x in (4, 28):
        coin(c, x, 35.4, 1.8)


@prestige("snowman", "Cold Cash", {"fire": "ember", "char": "char"}, ("snow",))
def _(c, f, k, b):
    gem(c, 21.4, 20.6, 1.6, "red")
    gem(c, 16, 26.4, 1.8, "blue")


@prestige("hydra", "Three-Karat", {"honey": "red", "teal": "teal"}, ("green",))
def _(c, f, k, b):
    gem(c, 16, 31.6, 2, "green")
    for x in (5, 27):
        coin(c, x, 35, 1.6)


@prestige("necro_totem", "Grave Goods", {"soul": "soul"}, ("bone",))
def _(c, f, k, b):
    for x in (5, 27):
        gem(c, x, 24.6, 1.4, "green")
    gem(c, 16, 33.6, 1.6, "red")


@prestige("storm_rod", "Gilt Conductor", {"blue": "blue", "ghost": "ghost"}, ("copper",))
def _(c, f, k, b):
    for y in (28, 32.6):
        gem(c, 16, y, 1.4, "blue")


@prestige("clay_forge", "Forged Fortune", {"ember": "ember", "cloth": "cloth"}, ("brick",))
def _(c, f, k, b):
    gem(c, 16, 13.6, 1.8, "red")
    for x in (27, 29.6):
        coin(c, x, 35, 1.6)


@prestige("acid_geyser", "Liquid Assets", {"toxic": "toxic"}, ("moss",))
def _(c, f, k, b):
    for x, y in ((6, 33), (24, 31), (11, 28), (21, 25.6)):
        gem(c, x, y, 1.4, "green")


@prestige("black_cat", "Fat Cat", {"pink": "pink", "red": "red"}, ("robe",))
def _(c, f, k, b):
    coin(c, 16, 22.6 + b * 0.5 + (k > 0), 2.2)
    for x in (4, 28):
        gem(c, x, 30, 1.4, "red")


@prestige("wishing_well", "Money Pit", {"honey": "honey"}, ("stone",))
def _(c, f, k, b):
    gem(c, 16, 6, 1.6, "blue")
    for x in (13, 19, 4):
        coin(c, x, 36, 1.6)


@prestige("bone_organ", "Grand Organ", {"crimson": "crimson", "purple": "purple"}, ("bone",))
def _(c, f, k, b):
    for x in (5, 27):
        gem(c, x, 27, 1.6, "red")
    crown(c, 16.6, 1.4 + 4, 3.4, "blue", 3)


@prestige("tentacle_pit", "Golden Grasp", {"red": "red", "white": "white"}, ("purple",))
def _(c, f, k, b):
    for x in (4, 27):
        gem(c, x, 32, 1.6, "red")


@prestige("moon_altar", "Harvest Moon", {"ghost": "ghost", "pink": "pink"}, ("white",))
def _(c, f, k, b):
    gem(c, 16, 27, 1.8, "blue")
    for x in (9, 23):
        gem(c, x, 22.4, 1.2, "red")


@prestige("dragon_egg", "Nest Egg", {"crimson": "red", "ember": "ember"}, ("lilac",))
def _(c, f, k, b):
    for x in (4, 28):
        coin(c, x, 34, 1.8)
    gem(c, 16 + [0, 1, 0, -1][f], 26, 1.6, "green")


def build(tower):
    fn = G.SKINS[tower][1]
    save_strip(f"skins/{tower}_3", [T.frame(fn, f, 0) for f in range(4)])
    if tower not in T.NO_FIRE:
        save_strip(f"skins/{tower}_3_fire", [T.frame(fn, 0, k) for k in (1, 2)])


if __name__ == "__main__":
    args = sys.argv[1:]
    if args[:1] == ["sheet"]:
        import skins
        skins.SETS[3] = G.SKINS
        skins.NO_FIRE.update(T3.NO_FIRE3)
        skins.sheet(args[1], 3, args[2:] or list(T3.TOWERS3))
    else:
        for t in T3.TOWERS3:
            if not args or t in args:
                build(t)
