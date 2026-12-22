"""Props of the table games: a deck of playing cards (52 faces + back), chips, and the cursed slot machine's reels."""
import sys

from pixelkit import *

BONE, GOLD, BLOOD, DARK, PURPLE, TEAL, IRON, BLUE = (ramp(n) for n in ("bone", "gold", "blood", "dark", "purple", "teal", "iron", "blue"))
INK = rgba("120a12")

# 3x5 glyphs; "10" is drawn narrow
GLYPHS = {
    "A": [".#.", "#.#", "###", "#.#", "#.#"], "2": ["##.", "..#", ".#.", "#..", "###"], "3": ["##.", "..#", ".#.", "..#", "##."],
    "4": ["#.#", "#.#", "###", "..#", "..#"], "5": ["###", "#..", "##.", "..#", "##."], "6": [".##", "#..", "###", "#.#", "###"],
    "7": ["###", "..#", ".#.", ".#.", ".#."], "8": ["###", "#.#", "###", "#.#", "###"], "9": ["###", "#.#", "###", "..#", "##."],
    "J": ["..#", "..#", "..#", "#.#", ".#."], "Q": [".#.", "#.#", "#.#", "##.", ".##"], "K": ["#.#", "##.", "#..", "##.", "#.#"],
    "10": ["#.###", "#.#.#", "#.#.#", "#.#.#", "#.###"],
}
RANKS = ["A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"]
# hearts, diamonds, clubs, spades: 5x5
SUITS = [
    [".#.#.", "#####", "#####", ".###.", "..#.."],
    ["..#..", ".###.", "#####", ".###.", "..#.."],
    [".###.", ".###.", "#####", "##.##", "..#.."],
    ["..#..", ".###.", "#####", "#####", "..#.."],
]
W, H = 20, 28


def glyph(c, rows, x, y, col):
    for j, row in enumerate(rows):
        for i, ch in enumerate(row):
            if ch == "#":
                c.dot(x + i, y + j, col)


def blank(c, fill, edge):
    c.rect(2, 1, W - 4, H - 2, edge)
    c.rect(1, 2, W - 2, H - 4, edge)
    c.rect(2, 2, W - 4, H - 4, fill)


def face(rank, suit):
    c = Canvas(W, H, rank * 7 + suit)
    blank(c, BONE[4], BONE[2])
    c.rect(2, H - 3, W - 4, 1, BONE[3])  # a little thickness at the bottom
    ink = BLOOD[2] if suit < 2 else DARK[2]
    r = RANKS[rank]
    gw = len(GLYPHS[r][0])
    glyph(c, GLYPHS[r], 3, 3, ink)
    glyph(c, [row[::-1] for row in GLYPHS[r][::-1]], W - 3 - gw, H - 8, ink)
    if rank >= 10:  # court cards: a hooded skull in a gold frame
        c.rect(7, 8, 9, 12, GOLD[3])
        c.rect(8, 9, 7, 10, PURPLE[2] if suit < 2 else TEAL[1])
        c.rect(9, 10, 5, 4, BONE[3])
        c.dot(10, 11, INK)
        c.dot(12, 11, INK)
        c.rect(10, 13, 3, 1, BONE[2])
        c.rect(9, 15, 5, 3, ink)
        c.dot(11, 8, GOLD[4])
    else:
        for j, row in enumerate(SUITS[suit]):
            for i, ch in enumerate(row):
                if ch == "#":
                    c.rect(5 + i * 2, 9 + j * 2, 2, 2, ink)
        c.dot(7, 11, BLOOD[4] if suit < 2 else DARK[4])
    c.outline()
    return c


def back():
    c = Canvas(W, H, 99)
    blank(c, PURPLE[1], GOLD[2])
    for y in range(3, H - 3):
        for x in range(3, W - 3):
            if (x + y) % 4 == 0 or (x - y) % 4 == 0:
                c.dot(x, y, PURPLE[2])
    c.rect(7, 10, 6, 7, PURPLE[0])
    c.rect(8, 11, 4, 3, BONE[3])
    c.dot(8, 12, INK)
    c.dot(11, 12, INK)
    c.rect(9, 14, 2, 2, BONE[2])
    for x, y in ((3, 3), (W - 4, 3), (3, H - 4), (W - 4, H - 4)):
        c.dot(x, y, GOLD[4])
    c.outline()
    return c


def deck():
    frames = [face(r, s) for s in range(4) for r in range(13)]
    frames.append(back())
    save_strip("gamble/deck", frames)


def chips():
    """Chips seen from a low angle: gold, blood, bone, teal."""
    frames = []
    for ramp_ in (GOLD, BLOOD, BONE, TEAL):
        c = Canvas(14, 8, 3)
        c.ellipse(6.5, 4.5, 6, 2.6, ramp_[1])
        c.ellipse(6.5, 3.5, 6, 2.6, ramp_[3])
        c.ellipse(6.5, 3.5, 3.4, 1.3, ramp_[2])
        for x in (2, 6, 10):
            c.dot(x + 0.5, 3.5 if x == 6 else 3.5, ramp_[4])
        c.rect(1, 4, 1, 1, ramp_[2])
        c.rect(12, 4, 1, 1, ramp_[2])
        c.outline()
        frames.append(c)
    save_strip("gamble/chip", frames)


if __name__ == "__main__":
    for make in (deck, chips):
        if len(sys.argv) < 2 or make.__name__ in sys.argv[1:]:
            make()
