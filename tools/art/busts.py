"""Hero select close-ups: a 21x21 head-and-shoulders crop of each 32x32 hero sprite (idle frame 2,
mirrored), so the second picture on the hero screen keeps the exact pixel grid of the big one
(both draw at 6 screen pixels per sprite pixel). Run after heroes.py and world3_heroes.py.
"""
import os
import sys

from PIL import Image

from pixelkit import ROOT

SIZE = 21


def bust(name):
    strip = Image.open(os.path.join(ROOT, "heroes", name + ".png")).convert("RGBA")
    frame = strip.crop((64, 0, 96, 32)) if strip.width >= 96 else strip.crop((0, 0, 32, 32))
    frame = frame.transpose(Image.FLIP_LEFT_RIGHT)
    l, t, r, b = frame.getbbox()
    cx = (l + r) // 2
    x0 = max(0, min(32 - SIZE, cx - SIZE // 2))
    y0 = max(0, min(32 - SIZE, t - 1))
    out = frame.crop((x0, y0, x0 + SIZE, y0 + SIZE))
    out.save(os.path.join(ROOT, "heroes", name + "_bust.png"))


if __name__ == "__main__":
    d = os.path.join(ROOT, "heroes")
    names = sorted(f[:-4] for f in os.listdir(d)
                   if f.endswith(".png") and not f.endswith(("_portrait.png", "_bust.png")))
    for n in names:
        if len(sys.argv) < 2 or n in sys.argv[1:]:
            bust(n)
    print(len(names), "busts")
