"""Shared parts for the tower skins: the registry and a few props on top of towers.py."""
import math

from forms import *
from towers import (BOB, TEETH, WOB, bolt, burst, dots, drum, eye, grump, pair, plinth, puff, shard, vflame)

__all__ = ["math", "Art", "S", "E", "R", "P", "L", "C", "U", "rp", "BLACK", "WHITE", "OUT", "rgba", "BOB", "TEETH", "WOB",
           "bolt", "burst", "dots", "drum", "eye", "grump", "pair", "plinth", "puff", "shard", "vflame",
           "registry", "star", "heart", "gem", "smile", "stripes", "note", "sparkle", "bee"]


def registry():
    """Returns (dict tower -> (name, draw function), decorator filling it)."""
    skins = {}

    def skin(tower, name):
        def add(fn):
            skins[tower] = (name, fn)
            return fn
        return add
    return skins, skin


def star(x, y, r, inner=0.45, n=5, rot=-math.pi / 2):
    """Star shape with n points, one of them up."""
    pts = []
    for i in range(n * 2):
        a, q = rot + math.pi * i / n, r if i % 2 == 0 else r * inner
        pts.append((x + q * math.cos(a), y + q * math.sin(a)))
    return P(*pts)


def heart(x, y, r):
    """Heart with its tip at (x, y + r)."""
    return U(E(x - r * 0.48, y - r * 0.3, r * 0.56), E(x + r * 0.48, y - r * 0.3, r * 0.56),
             P((x - r * 0.98, y - r * 0.08), (x + r * 0.98, y - r * 0.08), (x, y + r)))


def gem(c, x, y, r, col="red", h=None):
    """Cut stone: light upper left facet, dark lower right one."""
    h = h or r * 1.2
    q = rp(col)
    c.fill(P((x - r, y), (x, y - h), (x + r, y), (x, y + h)), [q[2]] * 5, "flat", rim=False)
    c.fill(P((x - r, y), (x, y - h), (x, y)), [q[4]] * 5, "flat", ol=False, rim=False)
    c.fill(P((x, y - h), (x + r, y), (x, y)), [q[3]] * 5, "flat", ol=False, rim=False)
    c.fill(P((x, y), (x + r, y), (x, y + h)), [q[1]] * 5, "flat", ol=False, rim=False)


def smile(c, x, y, w=4, up=True, col=BLACK):
    """Thin curved mouth, w pixels wide between its corners."""
    d = 1 if up else 0
    c.rect(x, y + d, w, 1, col)
    c.dot(x - 1, y + 1 - d, col)
    c.dot(x + w, y + 1 - d, col)


def stripes(c, shape, step, width, r, slant=0.0, phase=0.0):
    """Recolours diagonal or horizontal bands of a shape, keeping its light."""
    c.tint(shape & S(lambda x, y: (y + x * slant + phase) % step < width), r)


def note(c, x, y, col):
    """Musical note, drawn after the outline."""
    dots(c, [(x + 1, y), (x + 2, y), (x + 1, y + 1), (x + 1, y + 2), (x, y + 3), (x + 1, y + 3)], col)


def sparkle(c, x, y, col, r=1):
    dots(c, [(x, y)] + [(x + i * d, y) for i in range(1, r + 1) for d in (-1, 1)] + [(x, y + i * d) for i in range(1, r + 1) for d in (-1, 1)], col)


def bee(c, x, y, up, body="honey"):
    c.stamp(max(1, min(27, x - 1)), max(2, y - 1), [".w..", "okok", "okok"] if up else ["ww..", "okok", "okok"],
            {"w": WHITE, "o": rp(body)[3], "k": BLACK})
