"""Relic icons, second half (ids from "l" on), 24x24, drawn with the shape layer of forms.py.

Run after relics.py, which writes placeholders for relics it does not know: python3 relics2.py [id ...]
"""
import math
import sys

from forms import *
from pixelkit import save_strip
from powers import spark, star

PAPER = [rgba(h) for h in ("6a5058", "b09c8c", "dccdb0", "f2e8cc", "fffbee")]
INK = rgba("4a3a52")
FONT = {"D": "ww. w.w w.w w.w ww.", "A": ".w. w.w www w.w w.w", "V": "w.w w.w w.w w.w .w.", "E": "www w.. ww. w.. www",
        "L": "w.. w.. w.. w.. www", "!": ".w. .w. .w. ... .w."}


def text(c, x, y, s, col, step=4):
    for i, ch in enumerate(s):
        c.stamp(x + i * step, y, FONT[ch].split(), {"w": col})


def eyes(c, x0, x1, y, w=2, h=3, col=BLACK):
    for x in (x0, x1):
        c.rect(x, y, w, h, col)
        c.dot(x, y, WHITE)


# ---- uncommon -------------------------------------------------------------------------------

def plague_flask(c):
    c.fill(R(9, 1.6, 6, 3), "wood", "hcyl", bias=0.5)
    c.fill(R(9.6, 4.6, 4.8, 5), "snow", "cyl", bias=-0.5)
    c.fill(E(12, 14.8, 8.2, 7.2), "snow", "ball", bias=-0.6)
    c.fill(E(12, 14.8, 7, 6) & S(lambda x, y: y > 11.4), "toxic", "ball", ol=False, bias=0.5, rim=False)
    c.rect(6, 11, 12, 1, rp("toxic")[4])
    c.fill(E(12, 15, 3.8, 3.2) | R(10, 16, 4, 3), "bone", "ball", ol="in", bias=0.9)
    c.stamp(9, 14, ["kk.kk", "kk.kk", ".....", ".k.k."], {"k": BLACK})
    c.path([(5, 13), (6, 11), (7, 10)], WHITE)
    c.dot(13, 7, rp("toxic")[3])
    c.dot(11, 9, rp("toxic")[3])


def merchant_seal(c):
    for pts in ((6, 12, 2.4, 20.6, 6, 20, 8, 22.2, 11.4, 13), (18, 12, 21.6, 20.6, 18, 20, 16, 22.2, 12.6, 13)):
        c.fill(P(*zip(pts[::2], pts[1::2])), "blue", d=2, bias=0.5)
    blob = U(E(12, 9, 7.2, 7), E(5.8, 11.4, 2.2), E(18.2, 6.6, 2.2), E(15.6, 14, 2.2))
    c.fill(blob, "red", "ball", dither=0.12, bias=0.4)
    c.fill(E(12, 9, 5.2), "red", "ball", ol="in", bias=-0.4)
    c.fill(E(12, 9, 4.1), "gold", "ball", ol=False, bias=0.8)
    c.stamp(10, 6, [".bb.", "b...", ".bb.", "...b", "bbb."], {"b": rp("gold")[1]})
    c.path([(6, 5), (7, 4), (9, 3)], rp("red")[4])


def wisdom_tooth(c):
    t = U(E(8.4, 11.6, 5, 5), E(15.6, 11.6, 5, 5), R(6, 8, 12, 8), P((4, 13), (11, 13), (9, 22), (6, 21)), P((20, 13), (13, 13), (15, 22), (18, 21)))
    c.fill(t, "bone", d=4.5, bias=0.8)
    # mortarboard and reading glasses
    c.fill(P((12, 1.4), (22, 5), (12, 8.8), (2, 5)), "robe", d=2, bias=0.7)
    c.path([(12, 5), (19, 6), (19, 10)], rp("gold")[3])
    c.rect(18, 10, 2, 2, rp("gold")[2])
    for x in (8, 16):
        c.fill(E(x, 12.4, 3) - E(x, 12.4, 2), "brass", "flat", ol=False, bias=0.2)
        c.rect(x - 1, 11, 2, 3, BLACK)
        c.dot(x - 1, 11, WHITE)
    c.rect(11, 12, 2, 1, rp("brass")[2])
    c.path([(10, 16), (11, 17), (13, 17), (14, 16)], rp("bone")[0])


def mood_ring(c):
    c.fill(E(12, 15.6, 7, 6.4) - E(12, 16, 4.6, 4.2), "gold", "ball", bias=0.5)
    c.fill(R(7.6, 9.4, 8.8, 3, 1), "gold", "hcyl", bias=0.8)
    g = E(12, 6.6, 6.6, 5)
    c.fill(g, "teal", "ball", bias=0.8)
    c.tint(g & S(lambda x, y: x > 12), "pink")
    c.rect(8, 5, 2, 2, BLACK)
    c.rect(14, 5, 2, 2, BLACK)
    c.path([(9, 8), (10, 9), (12, 9), (13, 8), (14, 8), (15, 9)], BLACK)
    c.path([(7, 4), (8, 3), (10, 2)], WHITE)
    spark(c, 20, 13)
    spark(c, 3, 15, rp("gold")[4], 0)


def rainbow_sticker(c):
    base = (E(12, 14, 10.4, 11.4) & S(lambda x, y: y < 16)) | R(1.6, 12, 20.8, 8, 3)
    c.fill(base, [rgba(h) for h in ("a09cb0", "ccc8d4", "f4f0f4", "ffffff", "ffffff")], "flat")
    for q, n in ((9, "red"), (7.6, "fire"), (6.2, "gold"), (4.8, "leaf"), (3.4, "blue")):
        c.fill(E(12, 14.6, q, q + 1) & S(lambda x, y: y < 16), n, "flat", ol=False, bias=1, rim=False)
    c.fill(E(12, 15.4, 2, 2.4) & S(lambda x, y: y < 16), "white", "flat", ol=False, bias=2, rim=False)
    for x in (5.6, 18.4):
        c.fill(U(E(x, 16.4, 3.4, 2.6), E(x + 1.6, 15.4, 1.8)), "ice", d=2, ol="in", bias=1.5)
        c.rect(x - 1, 16, 1, 1, BLACK)
        c.rect(x + 1, 16, 1, 1, BLACK)
    c.fill(P((17, 21), (23, 15), (22.6, 21)), "cloth", d=2, bias=1)


def book(c, r, x0=4, y0=2.6, w=15, h=18.6, bias=0.2):
    """Upright closed book with a page block at the right and bottom."""
    c.fill(R(x0 + 1, y0 + 1, w + 1, h), r, "flat", bias=bias - 1)
    c.fill(R(x0 + 2, y0 + 1.6, w - 1.2, h - 1.6), PAPER, "flat", ol=False, bias=-0.4)
    for y in range(int(y0) + 3, int(y0 + h), 2):
        c.rect(x0 + w, y, 1, 1, PAPER[1])
    c.fill(R(x0, y0, w - 0.6, h - 2.4, 1), r, "flat", ol="in", bias=bias)
    c.fill(R(x0, y0, 2.6, h - 2.4), r, "flat", ol=False, bias=bias - 1)


def overdue_grimoire(c):
    book(c, "purple", bias=0.4)
    for x, y in ((8, 4), (16, 4), (8, 17), (16, 17)):
        c.rect(x, y, 2, 1, rp("gold")[3])
        c.rect(x + (0 if x == 8 else 1), y - 1 if y > 9 else y + 1, 1, 1, rp("gold")[2])
    c.fill(E(13, 9.6, 4, 3.2), "white", "flat", ol="in", bias=1, rim=False)
    c.flat(E(13, 9.8, 1.9, 2.4), rp("red")[2])
    c.flat(E(13, 9.8, 0.9, 1.6), BLACK)
    c.dot(12, 8, WHITE)
    c.fill(P((9, 14.6), (21.6, 11.8), (22.4, 16), (9.8, 18.8)), "red", "flat", bias=1)
    for x in (11, 13, 15, 17, 19):
        c.rect(x, 16 - (x - 10) // 4, 1, 2, TEETHC)
    c.rect(15, 20, 2, 3, rp("red")[3])


def stolen_lunchbox(c):
    c.fill(R(7, 2.4, 10, 6, 2.4) - R(9, 4.4, 6, 5, 1), "iron", "flat", bias=0.8)
    c.fill(R(1.8, 7, 20.4, 14.4, 2.4), "green", "ball", bias=0.6, dither=0.1)
    c.rect(2, 11, 20, 1, rp("green")[0])
    c.rect(2, 12, 20, 1, rp("green")[4])
    for x in (6, 16):
        c.fill(R(x - 1, 9.6, 3.4, 3), "gold", "flat", ol="in", bias=0.9)
    c.fill(R(2.8, 13.4, 18.6, 6.8), PAPER, "flat", ol="in", bias=0.6)
    text(c, 4, 14, "DAVE", rp("red")[2])
    c.path([(4, 20), (19, 20)], rp("red")[3])


def left_glove(c):
    h = U(R(6.4, 8, 11, 9, 3), L(8, 10, 6.6, 4, 1.7), L(11, 9, 10.6, 2.9, 1.7), L(14, 9, 14.6, 3.4, 1.7), L(17, 11, 18.6, 6, 1.6), L(7.6, 14, 3.4, 11.4, 1.9))
    c.fill(h, "copper", d=2.6, bias=0.2)
    for x0, x1 in ((9.4, 9), (12.6, 12.6), (15.8, 16.4)):
        c.seg(x0, 9, x1, 5, rp("copper")[0])
    c.fill(R(6.6, 17, 10.8, 4.6, 1), "wood", "cyl", bias=0.5)
    c.rect(7, 19, 10, 1, rp("wood")[1])
    text(c, 11, 11, "L", rp("gold")[4])
    c.rect(8, 8, 1, 1, rp("copper")[4])


# ---- rare -----------------------------------------------------------------------------------

def sharpshooter(c):
    c.fill(L(13, 13, 19, 19, 3.2), "iron", "hcyl", bias=0.2)
    c.fill(L(18.6, 18.6, 19.4, 19.4, 3), "brass", d=3, bias=0.5)
    c.fill(L(17, 8, 19, 10, 1.6), "brass", d=2, bias=0.8)
    c.fill(E(9.6, 9.6, 7.8), "iron", "ball", bias=0.8)
    c.fill(E(9.6, 9.6, 5.8), "ice", "ball", ol="in", bias=0.8)
    c.rect(9, 4, 1, 11, BLACK)
    c.rect(4, 9, 11, 1, BLACK)
    for x, y in ((7, 7), (11, 7), (7, 11), (11, 11)):
        c.dot(x, y, rp("red")[2])
    c.rect(8, 8, 3, 3, rp("red")[3])
    c.dot(9, 9, WHITE)
    c.path([(5, 7), (6, 6), (7, 5)], WHITE)


def satchel(c):
    for x, a in ((13.4, 2.8), (17.4, 4.6)):
        c.fill(L(x - 3, 10, x, a, 2), "blue", d=2, bias=0.9)
        c.fill(E(x, a, 1.4, 1.2), "ice", "flat", ol="in", bias=1.6)
    c.path([(3, 9), (4, 5), (8, 3)], rp("wood")[3])
    c.fill(R(2.4, 8, 19, 13.4, 2.4), "wood", "ball", bias=0.4)
    c.fill(P((2.4, 8), (21.4, 8), (21, 13), (12, 17.4), (2.8, 13)), "copper", d=3, bias=0)
    c.fill(R(10, 14, 4, 4, 0.6), "gold", "flat", ol="in", bias=0.9)
    c.rect(11, 15, 2, 2, rp("gold")[0])
    for x in (4, 7, 16, 19):
        c.dot(x, 13 if x in (4, 19) else 15, rp("copper")[4])
    c.dot(4, 19, rp("wood")[0])
    c.dot(19, 19, rp("wood")[0])


def sage_codex(c):
    c.fill(P((1.6, 10), (12, 12.4), (22.4, 10), (22.4, 19.6), (12, 22), (1.6, 19.6)), "blue", d=2, bias=0.4)
    c.fill(P((3, 8.4), (8, 8), (12, 10.6), (12, 20.2), (3, 18)), PAPER, "flat", bias=0.6)
    c.fill(P((21, 8.4), (16, 8), (12, 10.6), (12, 20.2), (21, 18)), PAPER, "flat", bias=0)
    for y in (11, 13, 15):
        c.rect(5, y, 5, 1, PAPER[1])
        c.rect(14, y, 5, 1, PAPER[1])
    c.fill(star(12, 5.2, 4, 4, 0.42), "ice", "flat", bias=1.6)
    for x, y in ((5, 4), (19, 4), (8, 2), (16, 6)):
        c.dot(x, y, rp("ice")[4])


def shark_tooth(c):
    c.path([(3, 2), (4, 5), (7, 7), (9, 8)], rp("wood")[3])
    c.path([(20, 2), (19, 5), (16, 7), (14, 8)], rp("wood")[3])
    c.fill(R(8.4, 6.4, 7, 3, 1), "brass", "hcyl", bias=0.6)
    c.fill(P((4.4, 9), (19.6, 9), (17.4, 13), (12.6, 22.2), (10.6, 19), (7, 13)), "snow", d=4, bias=0.2)
    for x, y in ((6, 13), (8, 16), (17, 13), (15, 16)):
        c.dot(x, y, rp("snow")[0])
    c.fill(P((9, 17), (11.4, 18.4), (14.6, 17), (12.6, 22.2)), "blood", "flat", ol=False, bias=1)
    c.path([(7, 10), (9, 14)], WHITE)
    for x in (4, 19):
        c.fill(E(x, 5.4, 1.4), "teal", "ball", bias=0.7)


def second_opinion(c):
    g = U(E(12, 10, 8, 7.6), P((4, 10), (20, 10), (20.4, 21.6), (17.4, 19.4), (14.8, 21.8), (12, 19.4), (9.2, 21.8), (6.6, 19.4), (3.6, 21.6)))
    c.fill(g, "ghost", "ball", bias=1, box=(12, 12, 9.6, 12), dither=0.14)
    c.fill(R(4.4, 5, 15.2, 2.2), "white", "cyl", ol="in", bias=0)
    c.fill(E(12, 4.8, 3), "iron", "ball", bias=1)
    c.fill(E(12, 4.8, 1.3), "ice", "flat", ol="in", bias=2)
    eyes(c, 8, 14, 9, 2, 3)
    c.rect(11, 13, 2, 1, BLACK)
    k = rp("iron")
    c.path([(7, 13), (7, 16), (10, 18), (14, 18), (17, 16), (17, 13)], k[0])
    c.fill(E(12, 18.6, 1.8), "iron", "ball", ol="in", bias=1)


def panic_button(c):
    c.fill(R(2, 14, 20, 7.4, 1.4), "honey", "flat", bias=0.3)
    for x in range(3, 21, 5):
        c.fill(P((x, 21.4), (x + 3, 14), (x + 5.4, 14), (x + 2.4, 21.4)) & R(2.4, 15, 19.2, 5.6), [BLACK] * 5, "flat", ol=False, rim=False)
    c.fill(E(12, 14.2, 8.6, 3), "iron", "ball", bias=0.5)
    c.fill(E(12, 9, 6.8, 6.2) | R(5.2, 9, 13.6, 4.4, 2), "red", "ball", bias=0.5, dither=0.12)
    c.path([(7, 8), (8, 6), (10, 5)], WHITE)
    c.rect(12, 6, 1, 4, WHITE)
    c.rect(12, 11, 1, 1, WHITE)
    for pts in ([(3, 3), (5, 5)], [(20, 3), (18, 5)], [(2, 9), (3, 9)], [(20, 9), (21, 9)]):
        c.path(pts, rp("red")[4])


def misprinted_horoscope(c):
    c.fill(P((4, 3), (20, 2), (21, 20), (5, 21)), "lilac", d=3, bias=0.4)
    c.fill(R(2.8, 1.6, 17, 3, 1.4), "lilac", "hcyl", bias=0.8)
    c.fill(R(4.2, 19, 17.4, 3, 1.4), "lilac", "hcyl", bias=0.4)
    ink = rp("purple")[1]
    c.fill(E(12.4, 10.6, 5.4) - E(12.4, 10.6, 4.6), [ink] * 5, "flat", ol=False, rim=False)
    c.fill(E(12.4, 10.6, 3) - E(14, 9.8, 2.6), "gold", "flat", ol=False, bias=1)
    for x, y in ((12, 4.6), (18, 11), (6.4, 10), (12, 17)):
        c.dot(x, y + 0.5, rp("red")[2])
    c.fill(star(15, 9.6, 1.8, 4, 0.4), "gold", "flat", ol=False, bias=2, rim=False)
    # the same stars printed twice, off register
    for x, y in ((8, 7), (17, 7), (8, 15), (17, 15)):
        c.dot(x, y, ink)
        c.dot(x + 1, y + 1, rp("teal")[3])
    c.path([(7, 18), (17, 17)], ink)


def leaky_battery(c):
    c.fill(E(13, 20.6, 8.6, 1.9), "toxic", "ball", bias=0.5)
    c.fill(R(9.6, 1.8, 5, 3, 0.8), "iron", "cyl", bias=1)
    c.fill(R(6, 4.2, 12, 16.4, 1.6), "char", "cyl", bias=0.9)
    c.fill(R(6, 4.2, 12, 5, 1), "copper", "cyl", ol="in", bias=0.6)
    c.rect(11, 5, 2, 3, WHITE)
    c.rect(10, 6, 4, 1, WHITE)
    c.stamp(7, 11, ["ww..ww", "wk..wk", "wk..wk"], {"w": WHITE, "k": BLACK})
    c.path([(8, 17), (9, 16), (11, 16), (12, 17)], rp("char")[4])
    for x, y, n in ((17, 8.6, 8.6),):
        c.fill(L(x, y, x, y + n, 1.2, 1.7), "toxic", d=1.6, ol="in", bias=1)
    c.rect(4, 17, 1, 2, rp("toxic")[3])


def sourdough(c):
    c.fill(R(4.6, 8, 14.8, 14, 3), "ice", "cyl", bias=-0.4)
    c.fill(R(6, 10, 12, 10.6, 2), "sand", "ball", ol=False, bias=0.8, rim=False)
    c.fill(U(E(8, 7, 4.8, 3.6), E(14, 5.6, 5.6, 4), E(17.6, 9, 3, 3), E(5.4, 10.6, 2.2, 3)), "bone", d=4, bias=0.7)
    for x, y, q in ((14, 4, 1.3), (9, 6, 1), (17, 8, 0.9)):
        c.fill(E(x, y, q), "sand", "flat", ol=False, bias=0.2)
    eyes(c, 8, 14, 12, 2, 3)
    c.stamp(10, 16, ["kkkk", ".pp."], {"k": BLACK, "p": rp("flesh")[3]})
    for x, y in ((8, 18), (16, 17), (12, 11)):
        c.dot(x, y, rp("sand")[4])
    c.rect(6, 12, 1, 6, WHITE)


def siege_manual(c):
    book(c, "moss", bias=0.4)
    c.fill(E(12.4, 12.4, 4.4), "iron", "ball", bias=-0.6)
    c.fill(R(11, 6.8, 3, 2), "iron", "flat", ol="in", bias=0.6)
    c.path([(13, 7), (14, 5), (16, 5)], rp("sand")[4])
    spark(c, 17, 5, rp("ember")[3])
    c.dot(17, 5, WHITE)
    c.stamp(10, 11, ["w..w"], {"w": rp("ember")[4]})
    c.rect(11, 14, 3, 1, rp("ember")[3])
    c.rect(8, 17, 9, 1, rp("gold")[3])


def loaded_dice(c):
    c.fill(P((12, 8), (21.6, 10.6), (19.4, 21.4), (9.6, 19)), "red", d=2.2, bias=0.4)
    c.stamp(14, 13, ["t..t", "....", ".tt.", "t..t"], {"t": WHITE})
    top, left, right = P((2.4, 5.4), (10, 2), (16.6, 5), (8.6, 8.8)), P((2.4, 5.4), (8.6, 8.8), (8.6, 17.6), (2.6, 13.4)), P((8.6, 8.8), (16.6, 5), (16.2, 13.4), (8.6, 17.6))
    c.fill(top | left | right, "white", "flat", rim=False)
    c.fill(top, "white", "flat", ol=False, bias=1.6, rim=False)
    c.fill(left, "white", "flat", ol=False, bias=0.6, rim=False)
    c.fill(right, "white", "flat", ol=False, bias=-0.8, rim=False)
    for x, y in ((6, 5), (9, 4), (9, 6), (12, 5), (4, 8), (6, 14), (5, 11)):
        c.dot(x, y, BLACK)
    c.stamp(10, 9, ["kk.kk", "kk.kk", "..k..", ".kkk."], {"k": BLACK})
    spark(c, 19, 5, rp("gold")[4])


# ---- epic -----------------------------------------------------------------------------------

def life_insurance(c):
    c.fill(P((4, 1.8), (17, 1.8), (20.6, 5.6), (20.6, 22), (4, 22)), PAPER, "flat", bias=0.9)
    c.fill(P((17, 1.8), (20.6, 5.6), (17, 5.6)), PAPER, "flat", ol="in", bias=-0.8)
    c.rect(6, 4, 8, 1, INK)
    c.fill(E(10.4, 9.4, 2.6, 2.4) | E(14.4, 9.4, 2.6, 2.4) | P((8, 10.2), (16.8, 10.2), (12.4, 15)), "red", "ball", bias=0.7, ol="in")
    c.path([(12, 8), (13, 10), (12, 11), (13, 13)], WHITE)
    for y in (16, 18, 20):
        for x in range(6, 14 if y > 16 else 18):
            if (x * 5 + y) % 7:
                c.dot(x, y, PAPER[1])
    c.fill(E(16.6, 18.6, 3.4), "blue", "ball", bias=0.6)
    c.stamp(15, 17, ["w.w", "...", "www"], {"w": WHITE})


def understudy_script(c):
    for k in (1.4, 0):
        c.fill(R(8 + k, 2 + k, 12.6, 18), PAPER, "flat", bias=0.6 - k * 0.6)
    for y in (5, 7, 15, 17):
        c.rect(12, y, 6 if y % 4 == 1 else 7, 1, PAPER[1])
    c.rect(10, 3, 1, 2, rp("iron")[2])
    m = P((1.6, 7), (6, 8.4), (11, 8.4), (15.6, 7), (15.4, 14), (12, 20), (8.6, 21.8), (5, 20), (1.8, 14))
    c.fill(m, "lilac", "ball", bias=0.8, dither=0.12)
    c.tint(m & S(lambda x, y: x > 8.6), "crimson")
    for x in (4, 11):
        c.rect(x, 11, 3, 3, BLACK)
    c.dot(12, 12, rp("ember")[3])
    c.path([(5, 18), (6, 17), (8, 17)], BLACK)
    c.path([(9, 17), (10, 17), (11, 17), (12, 16)], BLACK)
    c.rect(4, 15, 1, 2, rp("ice")[3])


def ledger_that_bites(c):
    c.fill(P((2, 14), (21, 12.4), (22, 20), (3, 21.8)), "crimson", d=2.4, bias=0.4)
    c.fill(P((4, 13.6), (20.4, 12), (20.4, 14.6), (4, 16)), PAPER, "flat", ol="in", bias=0.2)
    c.fill(P((4, 15), (12, 14), (14, 18), (9, 21.6), (5, 20)), "pink", d=2, ol="in", bias=0.2)
    c.fill(P((2, 12), (3, 4), (20, 1.8), (22, 10)), "crimson", d=3, bias=0.5)
    c.fill(P((2, 11), (22, 9), (22, 10.4), (2, 12.6)), PAPER, "flat", ol=False, bias=0)
    for i in range(6):
        x = 3 + i * 3.2
        c.flat(P((x, 12 - i * 0.3), (x + 2.6, 11.8 - i * 0.3), (x + 1.3, 15.4 - i * 0.3)), WHITE)
        if i > 2:
            c.flat(P((x, 16.6 - i * 0.3), (x + 2.6, 16.4 - i * 0.3), (x + 1.3, 13.6 - i * 0.3)), PAPER[2])
    for x, y in ((7, 5), (14, 4)):
        c.rect(x, y, 3, 3, rp("gold")[4])
        c.rect(x + 1, y, 1, 3, BLACK)
    c.path([(5, 3), (9, 4)], BLACK)
    c.path([(18, 2), (14, 3)], BLACK)
    c.fill(E(9, 17.6, 2), "gold", "ball", ol="in", bias=0.9)


def small_doll_of_you(c):
    for x0, y0, x1, y1 in ((8, 15, 4, 18.4), (16, 15, 20, 18.4), (10, 19, 9, 21.4), (14, 19, 15, 21.4)):
        c.fill(L(x0, y0, x1, y1, 1.7), "skin", d=1.8, bias=0.6)
    c.fill(R(8, 13, 8, 7, 2), "blue", "cyl", bias=0.5)
    c.rect(11, 16, 2, 2, rp("red")[3])
    c.fill(E(12, 8, 7.6, 6.2), "skin", "ball", bias=0.8, dither=0.12)
    c.fill(U(*[L(5 + i * 2.3, 5.4 - (2.4 if 0 < i < 6 else 0.6), 4.6 + i * 2.4, 6.6 - (i in (2, 3, 4)) * 1.4, 1.5) for i in range(7)]), "wood", d=1.8, bias=0.1)
    # a button, and an eye that blinks sometimes
    c.fill(E(8.6, 9, 2.1), "iron", "ball", ol="in", bias=0.9)
    c.dot(8, 8.6, BLACK)
    c.dot(9, 9.6, BLACK)
    c.fill(E(15.4, 9, 2.4), "white", "flat", ol="in", bias=1.4, rim=False)
    c.rect(15, 8, 2, 3, BLACK)
    c.dot(15, 8, WHITE)
    c.stamp(9, 12, [".k..k.", "kkkkkk"], {"k": rp("skin")[1]})


def moon_panel(c):
    c.fill(R(10.6, 16, 2.8, 5), "iron", "cyl", bias=0.4)
    c.fill(R(6.6, 20, 10.8, 2, 0.8), "iron", "hcyl", bias=0.6)
    c.fill(P((4.6, 3), (21.6, 3), (19.4, 17.4), (1.8, 17.4)), "snow", "flat", bias=-0.2)
    inn = P((5.8, 4.6), (19.8, 4.6), (18, 16), (3.8, 16))
    c.fill(inn, "blue", "flat", ol=False, bias=-1, rim=False)
    for x in (0.25, 0.5, 0.75):
        c.seg(5.8 + 14 * x, 4.6, 3.8 + 14.2 * x, 15.9, rp("blue")[2])
    for y in (8, 12):
        c.rect(5, y, 14, 1, rp("blue")[2])
    c.fill(E(11.6, 10.2, 4.8) - E(14, 8.8, 4.2), "honey", "ball", ol="in", bias=1.2)
    for x, y in ((17, 6), (7, 6), (16, 13)):
        c.dot(x, y, WHITE)
    spark(c, 20, 2)


# ---- legendary ------------------------------------------------------------------------------

def red_pen(c):
    c.path([(2, 21), (4, 20), (6, 21), (8, 20), (11, 21), (14, 20), (17, 21)], rp("red")[3])
    c.fill(L(9.6, 14.4, 18.6, 5.4, 3), "red", "ball", bias=0.4, box=(13, 9, 10, 10))
    c.fill(L(18.4, 5.6, 19.2, 4.8, 2.8), "char", d=3, bias=1)
    c.fill(P((11.4, 17), (7, 12.6), (5, 14.6), (3, 21), (9.4, 19)), "gold", d=2.2, bias=0.9)
    c.seg(4, 19, 8, 15, rp("gold")[0])
    for q in (8.2, 13.6):
        c.seg(q + 3.4, 26.4 - q - 5.2, q + 6.8, 26.4 - q - 1.8, rp("gold")[4 if q < 10 else 3])
    c.path([(10, 10), (14, 6)], WHITE)
    for x, y in ((5, 5), (20, 15)):
        spark(c, x, y, rp("gold")[4])


def last_laugh(c):
    for x in (7, 17):
        c.fill(E(x, 21, 3, 1.7), "honey", "ball", bias=0.5)
    c.fill(L(20, 12, 22, 12, 0.8), "gold", "flat")
    c.fill(P((2.2, 11), (4, 4), (12, 1.8), (19.4, 4), (20.6, 11), (12, 13)), "red", d=3, bias=0.6)
    c.fill(P((3, 15), (12, 13.6), (20, 15), (18.4, 20.4), (5, 20.4)), "red", d=3, bias=0.2)
    c.flat(P((4, 10), (19.4, 10), (19, 16), (4.6, 16)), BLACK)
    for i in range(5):
        x = 4 + i * 3
        h = 4 if i in (1, 2, 3) else 3
        c.rect(x, 8, 3, h, PAPER[4])
        c.rect(x + 2, 8, 1, h, PAPER[2])
        c.rect(x, 18 - h, 3, h - 1, PAPER[3])
        c.rect(x + 2, 18 - h, 1, h - 1, PAPER[1])
    c.rect(10, 8, 2, 4, rp("gold")[3])
    eyes(c, 7, 14, 4, 2, 2)


def pocket_infinity(c):
    inf = (E(7.4, 6.6, 5.6, 4.8) - E(7.2, 6.6, 2.6, 2)) | (E(16.6, 6.6, 5.6, 4.8) - E(16.8, 6.6, 2.6, 2))
    c.fill(inf, "purple", d=2.4, bias=0.9)
    for x, y in ((4, 5), (9, 4), (14, 8), (20, 6), (12, 7)):
        c.dot(x, y, WHITE)
    c.fill(P((3.4, 13), (20.6, 13), (20.6, 18.6), (12, 22.4), (3.4, 18.6)), "blue", d=2.6, bias=0)
    c.fill(R(3, 11.6, 18, 3), "blue", "hcyl", bias=0.6)
    th = rp("sand")[4]
    for x in range(5, 20, 2):
        c.dot(x, 13, th)
    for x, y in ((5, 16), (5, 18), (18, 16), (18, 18), (7, 19), (9, 20), (14, 20), (16, 19)):
        c.dot(x, y, th)
    eyes(c, 9, 13, 16, 2, 3)


def maybe_a_cat(c):
    c.fill(C([(17, 12), (21, 8), (19.4, 3.4)], 1.3), "char", d=1.6, bias=0.8)
    c.fill(P((6, 11), (6, 3), (9.4, 6), (13, 6), (16, 3), (16, 11)) | E(11, 9, 5.4, 4.4), "char", d=3, bias=0.5)
    for x in (7, 12):
        c.rect(x, 8, 3, 3, rp("toxic")[3])
        c.rect(x + 1, 8, 1, 3, BLACK)
    c.fill(R(3, 12, 18, 9.8), "sand", "flat", bias=0)
    c.fill(R(15, 12, 6, 9.8), "sand", "flat", ol=False, bias=-0.9)
    c.fill(P((3, 12), (12, 12), (9.6, 15), (1.4, 15)), "sand", d=2, bias=0.8)
    c.fill(P((21, 12), (13, 12), (15, 15), (22.6, 15)), "sand", d=2, bias=0.4)
    c.stamp(11, 16, ["bb.", "..b", ".b.", "...", ".b."], {"b": rp("brown")[1]})


# ---- boss -----------------------------------------------------------------------------------

def overcharger(c):
    c.fill(R(9, 1.8, 6, 3, 0.6), "iron", "cyl", bias=0.8)
    for y in (4, 18.6):
        c.fill(R(4.6, y, 14.8, 3.2, 1), "iron", "cyl", bias=0.3)
    c.fill(R(6, 7, 12, 12), "purple", "cyl", bias=0.6)
    c.fill(P((13.6, 7.4), (8, 13.6), (11.4, 13.6), (9.8, 18.6), (16, 11.8), (12.6, 11.8), (15, 7.4)), "ember", "flat", ol="in", bias=2, rim=False)
    c.rect(7, 8, 1, 8, rp("purple")[4])
    for pts in ([(4, 8), (2, 10), (4, 12), (2, 15)], [(19, 8), (21, 10), (19, 13), (21, 15)]):
        c.path(pts, rp("lilac")[4])
    for x in (6, 12, 17):
        c.dot(x, 20, rp("red")[3])


def philosopher(c):
    c.fill(E(12, 12.4, 10) - E(12, 12.4, 8), "gold", "ball", bias=0.5)
    c.fill(P((12, 2.4), (21, 18.2), (3, 18.2)) - P((12, 6.4), (17.6, 16.2), (6.4, 16.2)), "gold", "flat", bias=0.8)
    c.fill(P((12, 7), (16.4, 10.6), (15, 16.6), (9, 16.6), (7.6, 10.6)), "red", d=3, bias=0.8)
    c.fill(P((12, 7), (9.6, 11), (7.6, 10.6)), "red", "flat", ol=False, bias=2, rim=False)
    c.fill(P((12, 7), (9.6, 11), (14, 11.4)), "red", "flat", ol=False, bias=1, rim=False)
    eyes(c, 10, 13, 12, 1, 2)
    for x, y in ((3, 4), (20, 4), (12, 21)):
        spark(c, x, y, rp("gold")[4], 0 if x == 12 else 1)


def skyward(c):
    for s in (-1, 1):
        m = lambda *q: [(12 + s * x, y) for x, y in q]
        for (x1, y1), b in (((10, 4.4), 0.8), ((9.6, 8.8), 0.3), ((7.6, 12.6), -0.2)):
            c.fill(L(*m((2.6, 11))[0], *m((x1, y1))[0], 2.4, 1.2), "snow", d=2, bias=b)
    c.fill(E(12, 3.4, 2.4) - E(12, 3.4, 1.2), "gold", "flat", bias=0.8)
    c.fill(P((12, 5.4), (16.4, 11.6), (12, 21.8), (7.6, 11.6)), "gold", d=2, bias=0.5)
    c.fill(P((12, 8), (14.8, 11.8), (12, 18.6), (9.2, 11.8)), "ice", "flat", ol="in", bias=0.5, rim=False)
    c.fill(P((12, 8), (12, 18.6), (9.2, 11.8)), "ice", "flat", ol=False, bias=2, rim=False)
    for x, y in ((4, 19), (19, 18)):
        spark(c, x, y, rp("ice")[4])


def war_drum(c):
    c.fill(L(3, 2.6, 13, 8, 0.9), "wood", "flat", bias=1)
    c.fill(L(21, 2.6, 11, 8, 0.9), "wood", "flat", bias=0.6)
    for x in (3, 21):
        c.fill(E(x, 3, 2), "bone", "ball", bias=0.5)
    c.fill(R(3, 10, 18, 9) | E(12, 19, 9, 3), "red", "cyl", bias=0.3)
    for i in range(4):
        x = 3 + i * 4.5
        c.path([(x, 12), (x + 2.2, 20), (x + 4.4, 12)], rp("gold")[3])
    c.fill(E(12, 10, 9.4, 3.4), "wood", "flat", bias=0.2)
    c.fill(E(12, 9.8, 7.8, 2.4), "bone", "flat", ol="in", bias=1.2, rim=False)
    c.path([(9, 10), (11, 9), (14, 10)], rp("blood")[2])
    for x in (3, 8, 15, 20):
        c.dot(x, 12, rp("gold")[4])


def two_headed_coin(c):
    c.fill(E(12, 12, 10.2), "gold", "ball", bias=0.4)
    c.fill(E(12, 12, 8.4), "gold", "ball", ol="in", bias=-0.5)
    # two profiles back to back
    for s, b in ((-1, 1.4), (1, 0.8)):
        m = lambda *q: P(*[(12 + s * x, y) for x, y in q])
        c.fill(m((0, 6), (4, 6), (5, 9), (6.8, 11.6), (5.2, 12.4), (5.4, 15), (3, 15.6), (3, 18.6), (0, 18.6)), "gold", "flat", ol="in", bias=b)
        c.rect(12 + (3 if s > 0 else -4), 9, 1, 2, BLACK)
    c.path([(15, 14), (16, 13)], BLACK)
    c.path([(7, 13), (8, 14)], BLACK)
    c.rect(8, 5, 8, 1, rp("leaf")[3])
    c.dot(7, 6, rp("leaf")[3])
    c.dot(16, 6, rp("leaf")[2])
    spark(c, 19, 4)


def minimalist_manifesto(c):
    w = [rgba(h) for h in ("8c8898", "c4c0cc", "f0eef0", "fbfafa", "ffffff")]
    c.fill(R(4.4, 2, 15.4, 20), w, "flat", bias=0.2)
    c.rect(11, 10, 3, 3, BLACK)
    c.rect(7, 19, 4, 1, w[1])


TEETHC = rgba("fff4e0")
RELICS = {f.__name__: f for f in (
    plague_flask, merchant_seal, wisdom_tooth, mood_ring, rainbow_sticker, overdue_grimoire, stolen_lunchbox, left_glove,
    sharpshooter, satchel, sage_codex, shark_tooth, second_opinion, panic_button, misprinted_horoscope, leaky_battery,
    sourdough, siege_manual, loaded_dice, life_insurance, understudy_script, ledger_that_bites, small_doll_of_you, moon_panel,
    red_pen, last_laugh, pocket_infinity, maybe_a_cat, overcharger, philosopher, skyward, war_drum, two_headed_coin, minimalist_manifesto)}

if __name__ == "__main__":
    for n, fn in RELICS.items():
        if len(sys.argv) < 2 or n in sys.argv[1:]:
            c = Art(24, 24)
            fn(c)
            c.outline()
            c.erase_margin()
            save_strip("relics/" + n, [c])
