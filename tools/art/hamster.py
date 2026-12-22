"""Mr. Nibbles, the carnival's hamster boss: 48x48, four frames facing right, running inside a prize-booth hamster ball.

The ball's seams roll with the frames while the hamster scrambles at the bottom of it.
Usage: hamster.py
"""
import math

from enemies import INK, UP, W, eye, feet, part, render
from pixelkit import hexramp, ramp, rgba, save_strip

FUR = hexramp("4e2a1a", "8a5228", "c8843a", "eab468", "fbe2b0")
CREAM = hexramp("8a6a58", "b49a80", "dcc8a8", "f0e4cc", "fff8ec")
PINK = ramp("pink")
GLASS = hexramp("1e3450", "3a6688", "6aa4c4", "a8dcec", "eefcff")
RIBBON = ramp("blue")
GOLD = ramp("gold")


def ball(c, f, cx=24, cy=24, r=20):
    """The plastic ball: a 2px rim with seams that roll a quarter turn per frame and a glint at the top-left."""
    turn = f * math.pi / 4
    for y in range(48):
        for x in range(48):
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            if not (r - 2 <= d <= r):
                continue
            a = math.atan2(y + 0.5 - cy, x + 0.5 - cx)
            light = -math.cos(a + math.pi / 4)  # top-left is lit
            k = 2 + round(light * 1.4) + (1 if d > r - 1 else 0) - (1 if d <= r - 1.5 and light < 0 else 0)
            for seam in (turn, turn + math.pi * 2 / 3, turn + math.pi * 4 / 3):
                if abs(math.atan2(math.sin(a - seam), math.cos(a - seam))) < 0.11:
                    k = 0
            c.dot(x, y, GLASS[max(0, min(4, k))])
    # glint: a short white arc inside the rim, top-left
    for t in range(14):
        a = math.radians(196 + t * 4)
        c.dot(cx + math.cos(a) * (r - 4.5), cy + math.sin(a) * (r - 4.5), GLASS[4] if t % 5 else W)
    c.dot(cx - 9, cy - 13, W)


def mr_nibbles(c, f):
    u = UP[f]
    ball(c, f)
    feet(c, f, 30, 17, 43, PINK, 5, 4, stride=3, lift=2)
    with part(c, 0.8) as l:
        l.blob(23, 34 - u, 12.5, 8.6, FUR, tone=0.1)
        l.blob(26, 38 - u, 7.5, 4.2, CREAM, tone=0.4)
        # tail nub and a prize rosette pinned to the rump
        l.blob(11, 34 - u, 2.2, 2, FUR, tone=-0.3)
        l.blob(15, 31 - u, 2.6, 2.6, RIBBON, tone=0.3)
        l.dot(15, 31 - u, GOLD[4])
        l.rect(14, 33 - u, 1, 3, RIBBON[1])
        l.rect(16, 33 - u, 1, 3, RIBBON[2])
    for ex in (22, 32):
        with part(c, 0.8) as l:
            l.blob(ex, 17 - u, 3, 3, FUR, tone=0.1)
            l.blob(ex + 0.3, 17.3 - u, 1.6, 1.6, PINK, tone=0.4)
    with part(c, 0.8) as l:
        l.blob(29, 25 - u, 9.6, 8.2, FUR, tone=0.3)
        # stuffed cheeks (your mana is in there)
        l.blob(22.5, 29.5 - u, 4.2, 3.6, CREAM, tone=0.3)
        l.blob(35.5, 28.5 - u, 4.4, 3.8, CREAM, tone=0.5)
        l.dot(23, 28 - u, rgba("5ab0ff"))
        l.dot(36, 27 - u, rgba("5ab0ff"))
        eye(l, 24, 19 - u, 4, 5)
        eye(l, 31, 19 - u, 4, 5)
        l.rect(37, 24 - u, 2, 2, PINK[3])
        l.dot(37, 24 - u, PINK[4])
        l.rect(36, 27 - u, 1, 2, W)
        l.rect(37, 27 - u, 1, 2, CREAM[3])
        for wy in (25, 27):
            l.line(39, wy - u, 42, wy - 1 - u, CREAM[1])
    # sweat drop when the frame is a passing pose: it never stops running
    if f in (1, 3):
        c.dot(19, 22 - u, GLASS[3])
        c.dot(19, 23 - u, GLASS[2])


if __name__ == "__main__":
    save_strip("bosses/mr_nibbles", render(mr_nibbles, 48))
