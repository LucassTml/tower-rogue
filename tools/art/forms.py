"""Shape layer on top of pixelkit: combinable shapes, inflated directional shading, relightable pixels.

Shapes are predicates in local units; Art maps them to pixels (local * s + offset), so the same
drawing code yields a 32x32 sprite (s = 1) and a 64x64 portrait (s > 1).
"""
import math

from pixelkit import OUT, RAMPS, Canvas, ramp, rgba

BLACK = (18, 10, 18, 255)
WHITE = (255, 255, 255, 255)

EXTRA = {
    "green":  ["16282a", "234a34", "35703c", "5c9c48", "98c864"],
    "ember":  ["6a1c1c", "c0401e", "f07c28", "fcc048", "fff4b0"],
    "ghost":  ["1c3a5c", "2c6e94", "4cb0c4", "8ce8dc", "e8fff4"],
    "soul":   ["1e4a3c", "2e8a50", "5ccc60", "a8f07c", "f0ffd0"],
    "char":   ["120c10", "221820", "362830", "504048", "706068"],
    "frostskin": ["34406c", "5c78a8", "92b4d4", "c4dfec", "f2fbfc"],
    "pale":   ["4c3850", "8c7088", "c4a8b4", "ecd8d4", "fff6ec"],
    "brass":  ["3a2420", "74482a", "b07c3c", "dcb45c", "fae8a4"],
    "copper": ["3c1c20", "78362a", "b45c3a", "dc8c5c", "f8c49c"],
    "lilac":  ["382858", "68508c", "a084bc", "d0b8dc", "f4e8f8"],
    "void":   ["0a0818", "161030", "281c50", "443078", "6c50a8"],
    "brown":  ["241418", "442824", "683e2e", "8e5c3e", "b88458"],
    "robe":   ["14101e", "241c34", "382c4c", "52426a", "745e8c"],
    "red":    ["3a0f20", "74182a", "b0282c", "e04c3a", "f88c64"],
    "honey":  ["54281a", "984c1c", "d88424", "f8bc3c", "ffec98"],
    "moss":   ["1c2428", "323e30", "505c38", "768048", "a4a868"],
    "mossy":  ["232630", "3e4a44", "5e6e58", "8a9874", "bcc49c"],
    "white":  ["6c6880", "a4a0b0", "d0ccd0", "ece8e4", "ffffff"],
    "brick":  ["30182a", "5a2c36", "884640", "b46c50", "d89c74"],
    "sand":   ["4c3430", "80583e", "b48a58", "dcb87c", "f6e2ac"],
    "crimson": ["2c0a1c", "58102a", "8c1a30", "c03038", "ec6650"],
}


REMAP = {}  # ramp name -> ramp name, set while drawing a corrupted variant


def rp(name):
    if not isinstance(name, str):
        return name
    name = REMAP.get(name, name)
    if name in EXTRA:
        return [rgba(h) for h in EXTRA[name]]
    return ramp(name)


class S:
    """A shape: predicate over local coordinates, combinable with | & -."""

    def __init__(self, f):
        self.f = f

    def __or__(self, o):
        return S(lambda x, y: self.f(x, y) or o.f(x, y))

    def __and__(self, o):
        return S(lambda x, y: self.f(x, y) and o.f(x, y))

    def __sub__(self, o):
        return S(lambda x, y: self.f(x, y) and not o.f(x, y))

    def at(self, dx, dy):
        return S(lambda x, y: self.f(x - dx, y - dy))


def E(cx, cy, rx, ry=None):
    ry = ry or rx
    return S(lambda x, y: ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1)


def R(x0, y0, w, h, r=0):
    def f(x, y):
        if not (x0 <= x <= x0 + w and y0 <= y <= y0 + h):
            return False
        if r:
            dx = max(x0 + r - x, 0, x - (x0 + w - r))
            dy = max(y0 + r - y, 0, y - (y0 + h - r))
            return dx * dx + dy * dy <= r * r
        return True
    return S(f)


def P(*pts):
    def f(x, y):
        hit, j = False, len(pts) - 1
        for i in range(len(pts)):
            (xi, yi), (xj, yj) = pts[i], pts[j]
            if (yi > y) != (yj > y) and x < (xj - xi) * (y - yi) / (yj - yi) + xi:
                hit = not hit
            j = i
        return hit
    return S(f)


def L(x0, y0, x1, y1, r0, r1=None):
    """Tapered capsule."""
    r1 = r0 if r1 is None else r1
    d2 = (x1 - x0) ** 2 + (y1 - y0) ** 2 or 1e-6

    def f(x, y):
        t = max(0, min(1, ((x - x0) * (x1 - x0) + (y - y0) * (y1 - y0)) / d2))
        r = r0 + (r1 - r0) * t
        return (x - x0 - t * (x1 - x0)) ** 2 + (y - y0 - t * (y1 - y0)) ** 2 <= r * r
    return S(f)


def C(pts, r0, r1=None):
    """Smooth tapered tube through points (tentacles, horns, locks of hair)."""
    r1 = r0 if r1 is None else r1
    p = [pts[0]] + list(pts) + [pts[-1]]
    out = []
    for i in range(1, len(p) - 2):
        for k in range(6):
            t = k / 6
            out.append(tuple(0.5 * (2 * p[i][a] + (p[i + 1][a] - p[i - 1][a]) * t
                             + (2 * p[i - 1][a] - 5 * p[i][a] + 4 * p[i + 1][a] - p[i + 2][a]) * t * t
                             + (3 * p[i][a] - p[i - 1][a] - 3 * p[i + 1][a] + p[i + 2][a]) * t ** 3) for a in (0, 1)))
    out.append(pts[-1])
    n = len(out) - 1
    segs = [L(*out[i], *out[i + 1], r0 + (r1 - r0) * i / n, r0 + (r1 - r0) * (i + 1) / n) for i in range(n)]
    return S(lambda x, y: any(s.f(x, y) for s in segs))


def U(*shapes):
    return S(lambda x, y: any(s.f(x, y) for s in shapes))


def _level(l, l0, lo, hi):
    return 2.5 + ((l - l0) / (1 - l0) * hi if l > l0 else (l - l0) * lo)


class Art(Canvas):
    def __init__(self, w, h, s=1.0, ox=0.0, oy=0.0):
        super().__init__(w, h)
        self.s, self.ox, self.oy = s, ox, oy
        self.src = {}

    def shifted(self, dx, dy):
        """Context manager moving the local origin (breathing heads, bobbing props)."""
        art = self

        class M:
            def __enter__(self):
                art.ox += dx * art.s
                art.oy += dy * art.s

            def __exit__(self, *a):
                art.ox -= dx * art.s
                art.oy -= dy * art.s
        return M()

    def put(self, x, y, r, lv):
        if 0 <= x < self.w and 0 <= y < self.h:
            lv = max(0, min(4, int(lv)))
            self.px[x, y] = r[lv]
            self.src[x, y] = (r, lv)

    def mask(self, shape):
        s, ox, oy, f = self.s, self.ox, self.oy, shape.f
        return {(x, y) for y in range(self.h) for x in range(self.w) if f((x + 0.5 - ox) / s, (y + 0.5 - oy) / s)}

    def fill(self, shape, r, mode="soft", d=4.0, dither=0.0, ol=True, bias=0.0, rim=True, box=None, hi=2.0, lo=2.1):
        """Draws a shape with form shading.

        mode: soft (inflated by d units), ball, cyl (vertical cylinder), hcyl, flat.
        ol: True dark ring, "in" ring in the darkest ramp tone (only over existing pixels), False none.
        """
        r = rp(r)
        m = self.mask(shape)
        if not m:
            return m
        if ol:
            col = OUT if ol is True else r[0]
            for x, y in list(m):
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    q = (x + dx, y + dy)
                    if q not in m and 0 <= q[0] < self.w and 0 <= q[1] < self.h:
                        if ol is True or self.px[q][3]:
                            self.px[q] = col
                            self.src.pop(q, None)
        xs, ys = [p[0] for p in m], [p[1] for p in m]
        if box:
            bx, by, rx, ry = box[0] * self.s + self.ox, box[1] * self.s + self.oy, box[2] * self.s, box[3] * self.s
        else:
            bx, by = (min(xs) + max(xs) + 1) / 2, (min(ys) + max(ys) + 1) / 2
            rx, ry = (max(xs) - min(xs) + 1) / 2 + 0.2, (max(ys) - min(ys) + 1) / 2 + 0.2
        hgt = self._height(m, d * self.s) if mode == "soft" else None
        for x, y in m:
            nx, ny = (x + 0.5 - bx) / rx, (y + 0.5 - by) / ry
            if mode == "ball":
                q = nx * nx + ny * ny
                if q > 1:
                    nx, ny, q = nx / math.sqrt(q), ny / math.sqrt(q), 1
                v = _level(-0.5 * nx - 0.62 * ny + 0.6 * math.sqrt(1 - q), 0.6, lo, hi)
            elif mode == "cyl" or mode == "hcyl":
                a = max(-1, min(1, nx if mode == "cyl" else ny))
                v = _level(-0.6 * a + 0.8 * math.sqrt(1 - a * a), 0.8, lo, hi)
            elif mode == "soft":
                g = lambda a, b: hgt.get((a, b), 0)
                gx, gy = (g(x + 1, y) - g(x - 1, y)) / 2, (g(x, y + 1) - g(x, y - 1)) / 2
                k = 1 / math.sqrt(gx * gx + gy * gy + 1)
                v = _level((0.5 * gx + 0.62 * gy + 0.6) * k, 0.6, lo, hi)
            else:
                v = 2.5
            v += bias
            if dither:
                v += dither if (x + y) % 2 == 0 else -dither
            if rim and mode != "soft":
                if (x, y - 1) not in m or (x - 1, y) not in m:
                    v += 0.6
                if (x, y + 1) not in m or (x + 1, y) not in m:
                    v -= 0.8
            self.put(x, y, r, v)
        return m

    def _height(self, m, d):
        k = int(math.ceil(d)) + 1
        out = {}
        for x, y in m:
            best = d * d
            for j in range(-k, k + 1):
                for i in range(-k, k + 1):
                    q = i * i + j * j
                    if q < best and (x + i, y + j) not in m:
                        best = q
            t = math.sqrt(best) / d
            out[x, y] = math.sqrt(max(0, 1 - (1 - t) ** 2)) * d * 0.9
        return out

    def flat(self, shape, c):
        """Solid colour, no outline."""
        for x, y in self.mask(shape):
            self.px[x, y] = c
            self.src.pop((x, y), None)

    def tint(self, shape, r):
        """Swaps the ramp under a shape, keeping the light."""
        r = rp(r)
        for p in self.mask(shape):
            if p in self.src:
                self.put(*p, r, self.src[p][1])

    def lift(self, shape, n):
        """Makes the pixels under a shape n steps lighter (or darker)."""
        for p in self.mask(shape):
            if p in self.src:
                r, lv = self.src[p]
                self.put(*p, r, lv + n)

    def glow(self, shape, c, over=True):
        """Dithered halo; only on empty pixels unless over."""
        for x, y in self.mask(shape):
            if (x + y) % 2 == 0 and (over or self.px[x, y][3] == 0):
                self.px[x, y] = c
                self.src.pop((x, y), None)

    def stamp(self, x, y, rows, pal):
        """Hand-placed pixels: characters index pal, '.' and ' ' are transparent."""
        for j, row in enumerate(rows):
            for i, ch in enumerate(row):
                if ch in pal:
                    self.dot(x + i, y + j, pal[ch])

    def dot(self, x, y, c):
        x, y = int(math.floor(x)), int(math.floor(y))
        if 0 <= x < self.w and 0 <= y < self.h:
            self.px[x, y] = c
            self.src.pop((x, y), None)

    def ldot(self, x, y, c):
        """A dot given in local units."""
        self.dot(x * self.s + self.ox, y * self.s + self.oy, c)

    def seg(self, x0, y0, x1, y1, c):
        """One-pixel line in local units."""
        s, ox, oy = self.s, self.ox, self.oy
        x0, y0, x1, y1 = x0 * s + ox, y0 * s + oy, x1 * s + ox, y1 * s + oy
        n = int(max(abs(x1 - x0), abs(y1 - y0))) or 1
        for i in range(n + 1):
            self.dot(x0 + (x1 - x0) * i / n, y0 + (y1 - y0) * i / n, c)

    def path(self, pts, c):
        for a, b in zip(pts, pts[1:]):
            self.seg(*a, *b, c)

    def erase_margin(self):
        for x in range(self.w):
            for y in range(self.h):
                if x in (0, self.w - 1) or y in (0, self.h - 1):
                    self.px[x, y] = (0, 0, 0, 0)


__all__ = ["Art", "S", "E", "R", "P", "L", "C", "U", "rp", "BLACK", "WHITE", "OUT", "RAMPS", "rgba", "REMAP"]
