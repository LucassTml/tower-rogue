"""Hero select close-ups: each hero is drawn again, zoomed on the face (1.3x the battle sprite),
in its portrait pose (frame 1, the extra portrait details on, mirrored), on a 30x30 canvas with the
same outline rules, so it reads as the same pixel art seen closer. Run after heroes.py and
world3_heroes.py.
"""
import os
import sys

from PIL import Image

import heroes as H
import world3_heroes as W
from pixelkit import ROOT

SIZE, ZOOM, FACE_Y = 30, 1.3, 13.2


def bust(name):
    mod = W if name.split("_")[0] in W.BASE else H
    fn = getattr(mod, name)
    alt = name.endswith("_alt")
    mod.REMAP.clear()
    mod.REMAP.update(mod.ALT_RAMPS[name[:-4]] if alt else {})
    c = mod.Art(SIZE, SIZE, ZOOM, SIZE / 2 - 16 * ZOOM, SIZE / 2 + 1 - FACE_Y * ZOOM)
    c.noeyes = alt
    fn(c, 1, 0, True)
    c.outline()
    mod.REMAP.clear()
    c.img.transpose(Image.FLIP_LEFT_RIGHT).save(os.path.join(ROOT, "heroes", name + "_bust.png"))


if __name__ == "__main__":
    names = [n for b in H.BASE + W.BASE for n in (b, b + "_alt")]
    for n in names:
        if len(sys.argv) < 2 or n in sys.argv[1:]:
            bust(n)
    print(len(names), "busts")
