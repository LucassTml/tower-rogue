"""Pixel versions of free typefaces for the "Text font" setting: each glyph is rendered by FreeType in
monochrome (hinted for pixels) at a size where the capitals are a fixed number of pixels tall, then
built into a TrueType pixel font with the same pipeline as tools/art/font.py.

Sources (free licences, copied next to the fonts as NOTO-LICENSE.txt and HACK-LICENSE.txt): Noto Serif, Hack.
"""
import os
import sys

from PIL import Image, ImageDraw, ImageFont

import font as F

CHARS = [ch for ch in F.BODY] + [ch for ch in F.COMPOSED]


def raster(path, cap, chars, mono=False):
    """Returns {ch: (ink set, width)} with y up from the baseline, capitals `cap` pixels tall."""
    size = cap
    while True:  # grow until "H" is cap pixels tall in monochrome
        f = ImageFont.truetype(path, size)
        if f.getmask("H", mode="1").getbbox()[3] - f.getmask("H", mode="1").getbbox()[1] >= cap:
            break
        size += 1
    asc, desc = f.getmetrics()
    out = {}
    for ch in chars:
        img = Image.new("1", (size * 3, size * 3), 0)
        d = ImageDraw.Draw(img)
        d.fontmode = "1"
        d.text((size, size), ch, font=f, fill=1)
        box = img.getbbox()
        adv = round(f.getlength(ch))
        if box is None:
            continue
        base = size + asc
        ink = {(x - size, base - 1 - y) for x in range(box[0], box[2]) for y in range(box[1], box[3]) if img.getpixel((x, y))}
        if mono:  # keep the typeface's own cell: every glyph one advance wide
            shift = -min(0, min(x for x, _ in ink))
            out[ch] = ({(x + shift, y) for x, y in ink}, max(adv - 1, max(x for x, _ in ink) + shift + 1))
            continue
        left = min(x for x, _ in ink)
        ink = {(x - left, y) for x, y in ink}
        w = max(x for x, _ in ink) + 1
        out[ch] = (ink, max(w, adv - left - 1))
    return out


def main():
    srcs = {
        "serif": ("/usr/share/fonts/noto/NotoSerif-Regular.ttf", "/usr/share/fonts/noto/NotoSerif-Bold.ttf", "Rogue Pixel Serif"),
        "mono": ("/usr/share/fonts/TTF/Hack-Regular.ttf", "/usr/share/fonts/TTF/Hack-Bold.ttf", "Rogue Pixel Typewriter"),
    }
    for key, (reg, bold, fam) in srcs.items():
        if len(sys.argv) > 1 and key not in sys.argv[1:]:
            continue
        # small: capitals 8 px (like ink_small), body: capitals 9 px (like ink_body)
        m = key == "mono"
        F.build("px_small_" + key, fam + " Small", raster(reg, 8, CHARS, m), None, 10, 2, 3, 6, 8)
        F.build("px_small_bold_" + key, fam + " Small Bold", raster(bold, 8, CHARS, m), None, 10, 2, 3, 6, 8)
        F.build("px_body_" + key, fam, raster(reg, 9, CHARS, m), None, 12, 3, 4, 7, 9)
        F.build("px_body_bold_" + key, fam + " Bold", raster(bold, 9, CHARS, m), None, 12, 3, 4, 7, 9)
    print("pixel fonts built")


if __name__ == "__main__":
    main()
