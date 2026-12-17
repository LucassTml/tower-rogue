"""Tower skins: sprites/skins/<tower>_1|_2|_3 strips (same layout as towers/<tower>) and data/skins.json.

python3 skins.py [tower ...]        writes the sprites and the json
python3 skins.py sheet out.png N [tower ...]   review sheet: original, idle 0/1/3 and fire frames of skin N
"""
import json
import os
import sys

from PIL import Image

from pixelkit import ROOT, save_strip
from towers import NO_FIRE, TOWERS, frame
import skins_one

SETS = {1: skins_one.SKINS}
for n, mod in ((2, "skins_two"), (3, "skins_gold")):
    if os.path.exists(os.path.join(os.path.dirname(os.path.abspath(__file__)), mod + ".py")):
        SETS[n] = __import__(mod).SKINS


def build(tower, n):
    fn = SETS[n][tower][1]
    save_strip(f"skins/{tower}_{n}", [frame(fn, f, 0) for f in range(4)])
    if tower not in NO_FIRE:
        save_strip(f"skins/{tower}_{n}_fire", [frame(fn, 0, k) for k in (1, 2)])


def sheet(out, n, towers, zoom=4, cols=2):
    """Each cell: the original next to three idle frames and the fire strip of its skin."""
    load = lambda p: Image.open(os.path.join(ROOT, p + ".png")).convert("RGBA")
    cw, ch = 34 * 6 + 8, 42
    im = Image.new("RGBA", (cw * cols, ch * ((len(towers) + cols - 1) // cols)), (88, 104, 72, 255))
    for i, t in enumerate(towers):
        x, y = i % cols * cw + 2, i // cols * ch + 1
        idle, cells = load(f"skins/{t}_{n}"), [load("towers/" + t).crop((0, 0, 32, 40))]
        cells += [idle.crop((f * 32, 0, f * 32 + 32, 40)) for f in (0, 1, 3)]
        if t not in NO_FIRE:
            fire = load(f"skins/{t}_{n}_fire")
            cells += [fire.crop((f * 32, 0, f * 32 + 32, 40)) for f in (0, 1)]
        for j, cell in enumerate(cells):
            im.alpha_composite(cell, (x + j * 34 + (4 if j else 0), y))
    im.resize((im.width * zoom, im.height * zoom), Image.NEAREST).save(out)


def write_json():
    path = os.path.join(ROOT, "..", "data", "skins.json")
    rows = [f'  {{ "tower": "{t}", "skins": [ ' + ", ".join('{ "name": %s }' % json.dumps(SETS[n][t][0]) for n in sorted(SETS) if t in SETS[n]) + " ] }"
            for t in TOWERS]
    with open(path, "w") as out:
        out.write("// Cosmetic skins unlocked by tower mastery; skin N uses sprites/skins/<tower>_N. Written by tools/art/skins.py.\n[\n" + ",\n".join(rows) + "\n]\n")


if __name__ == "__main__":
    args = sys.argv[1:]
    if args[:1] == ["sheet"]:
        n = int(args[2])
        sheet(args[1], n, args[3:] or list(SETS[n]))
    else:
        only = {int(a) for a in args if a.isdigit()} or set(SETS)
        towers = [a for a in args if not a.isdigit()] or list(TOWERS)
        for n in sorted(only):
            for t in towers:
                if t in SETS[n]:
                    build(t, n)
        if all(len(SETS.get(n, ())) == len(TOWERS) for n in (1, 2, 3)):
            write_json()
