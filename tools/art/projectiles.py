"""Projectiles, 12x12, 2 frames, pointing right.

python3 projectiles.py
"""
import math

from forms import *
from pixelkit import save_strip


def saw(c, r, rot, ramp_="iron"):
    pts = []
    for i in range(8):
        a = rot + i * math.pi / 4
        pts += [(6 + r * math.cos(a), 6 + r * math.sin(a)), (6 + r * 0.68 * math.cos(a + 0.3), 6 + r * 0.68 * math.sin(a + 0.3))]
    c.fill(P(*pts), ramp_, "ball", bias=0.8)


def archer(c, f):
    c.rect(2, 5, 6, 1, rp("sand")[3])
    c.rect(2, 6, 6, 1, rp("sand")[1])
    c.fill(P((7, 3), (10.8, 6), (7, 9)), "iron", "flat", ol=False, bias=1)
    c.stamp(1, 4, ["r..", "rr.", "rr.", "r.."] if f == 0 else ["rr.", "r..", "r..", "rr."], {"r": rp("red")[3]})


def cannon(c, f):
    c.fill(E(6, 6, 3.9), "iron", "ball", bias=-0.2)
    c.stamp(4, 5, ["k.k"], {"k": BLACK})
    c.dot(4 + f, 3, WHITE)


def frost(c, f):
    c.fill(P((1, 6), (6, 3), (11, 6), (6, 9)), "ice", d=2, bias=0.6)
    c.seg(4, 5, 8, 5, WHITE)
    c.dot(1 + f, 3, rp("ice")[4])
    c.dot(3 - f, 9, rp("ice")[3])


def venom(c, f):
    c.fill(E(6.8, 6, 3.4, 3.4 - f * 0.5) | P((1.2 + f, 6), (6, 3.6), (6, 8.4)), "toxic", d=2.6, bias=0.4)
    c.rect(7, 5, 2, 1, BLACK)
    c.dot(5, 4, WHITE)


def mortar(c, f):
    c.fill(E(6, 6.6, 3.9), "moss", "ball", bias=-0.1)
    c.fill(R(3.4, 5.8, 5.4, 1.4), "brass", "flat", ol=False, bias=0.6)
    c.rect(6, 2, 1, 1, rp("sand")[3])
    c.rect(7, 1, 1 + f, 1, rp("ember")[4 - f])


def ballista(c, f):
    c.rect(1, 5, 7, 2, rp("wood")[3])
    c.rect(1, 6, 7, 1, rp("wood")[1])
    c.fill(P((6.6, 2), (11, 6), (6.6, 10), (8, 6)), "iron", "flat", ol=False, bias=1.3)
    c.rect(1, 3 + f, 2, 1, rp("red")[3])
    c.rect(1, 8 - f, 2, 1, rp("red")[2])
    c.rect(4, 5, 1, 2, rp("brass")[3])


def slinger(c, f):
    c.fill(P((3, 5), (5, 2.6), (8.4, 3), (9.6, 6), (8, 9), (4, 9)), "stone", d=2, bias=0.7)
    c.dot(5 + f, 5, rp("stone")[1])
    c.dot(7 - f, 7, rp("stone")[1])


def spikes(c, f):
    for a in (-math.pi / 2, math.pi * 0.16, math.pi * 0.84):
        a += f * 0.12
        c.fill(L(6, 7, 6 + 4 * math.cos(a), 7 + 4 * math.sin(a), 1.3, 0.5), "iron", "flat", bias=1)
    c.fill(E(6, 7, 1.7), "iron", "ball", ol=False, bias=0.6)


def gatling(c, f):
    c.fill(L(5, 6, 8.4, 6, 1.5, 1.3), "honey", "hcyl", bias=0.6)
    c.rect(1 + f, 5, 2, 1, rp("ember")[3])
    c.rect(2, 6, 1, 1, rp("ember")[2])


def sawblade(c, f):
    saw(c, 4.9, f * math.pi / 8)
    c.fill(E(6, 6, 1.6), "red", "ball", ol="in", bias=0.6)


def blunderbuss(c, f):
    for x, y, r, q in ((8, 4, "iron", 1.5), (4, 3.4 + f, "brass", 1.3), (7, 8, "copper", 1.4), (3, 8 - f, "iron", 1.1)):
        c.fill(R(x - q, y - q, 2 * q, 2 * q), r, d=1.2, bias=0.8)


def cryomortar(c, f):
    c.fill(E(6, 6, 4), "snow", "ball", bias=0.3)
    c.stamp(4, 4, ["i.i", ".w.", "i.i"] if f == 0 else [".i.", "iwi", ".i."], {"i": rp("ice")[2], "w": WHITE})


def beehive(c, f):
    c.fill(E(5.8, 7, 3.6, 2.6), "honey", "ball", bias=0.5)
    c.rect(4, 5, 1, 4, BLACK)
    c.rect(6, 5, 1, 4, BLACK)
    c.dot(8, 6, BLACK)
    c.dot(1, 7, BLACK)
    c.fill(E(5, 3.4, 1.8, 1.4) if f == 0 else E(4, 4, 1.8, 1), "white", "flat", bias=0.6)


def stormcloud(c, f):
    c.fill(U(E(4, 6.4, 2.6, 2.4), E(8, 6.4, 2.6, 2.4), E(6, 4.6, 2.8, 2.6)), "stone", d=2.4, bias=0.6)
    c.path([(6, 8), (5 + f, 9), (6 + f, 9), (5, 11)], rp("honey")[4])


def tesla(c, f):
    pts = [(1, 6), (3, 3), (5, 8), (7, 4), (10, 6)] if f == 0 else [(1, 6), (3, 8), (5, 4), (7, 8), (10, 6)]
    c.path(pts, rp("purple")[4])
    c.fill(E(8, 6, 1.6), "lilac", "flat", ol=False, bias=2)


def fireball(c, f, r="ember"):
    r = rp(r)
    c.fill(E(7.4, 6, 3.2) | P((1.2, 4 + f * 3), (6, 3), (6, 9)), [r[1]] * 5, "flat", rim=False)
    c.flat(E(7.6, 6, 2.5) | P((3, 5 + f), (6, 4), (6, 8)), r[2])
    c.flat(E(8, 6, 1.6), r[4])


def railgun(c, f):
    c.fill(L(2, 6, 10, 6, 0.6, 1.6), "ice", "flat", bias=1 + f)
    c.rect(6, 5, 4, 1, WHITE)


def leaf(c, f):
    c.fill(P((1.4, 6), (5, 2.6 + f), (10.8, 6), (5, 9.4 - f)), "leaf", d=2, bias=0.6)
    c.seg(2, 6, 9, 6, rp("leaf")[1])


def soul(c, f):
    c.fill(E(7.4, 5.6, 3, 2.9) | P((1.2, 7 + f), (6, 3), (7, 8.4)), "soul", d=2.4, bias=0.4)
    c.dot(7, 5, BLACK)
    c.dot(9, 5, BLACK)


PROJECTILES = dict(archer=archer, cannon=cannon, frost=frost, venom=venom, mortar=mortar, ballista=ballista, slinger=slinger,
                   spikes=spikes, gatling=gatling, sawblade=sawblade, blunderbuss=blunderbuss, cryomortar=cryomortar, beehive=beehive,
                   stormcloud=stormcloud, tesla=tesla, dragonhead=fireball, brazier=fireball, railgun=railgun, worldtree=leaf, reaper=soul)

if __name__ == "__main__":
    for n, fn in PROJECTILES.items():
        frames = []
        for f in (0, 1):
            c = Art(12, 12)
            fn(c, f)
            c.outline()
            frames.append(c)
        save_strip("projectiles/" + n, frames)
