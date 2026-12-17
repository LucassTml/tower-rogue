"""Props for the gamble animations: dice, coin, wheel, cups, crates, cards, the alcove and the mimic."""
import math
import sys

from pixelkit import *

BONE, GOLD, WOOD, IRON, BLOOD, DARK = (ramp(n) for n in ("bone", "gold", "wood", "iron", "blood", "dark"))
PURPLE, PINK, STONE, TEAL, BLUE, CLOTH = (ramp(n) for n in ("purple", "pink", "stone", "teal", "blue", "cloth"))
INK = rgba("120a12")
WHITE = (255, 255, 255, 255)


# ------------------------------------------------------------------------------- small 3D helper
def rot(ax, ay, az):
    cx, sx, cy, sy, cz, sz = math.cos(ax), math.sin(ax), math.cos(ay), math.sin(ay), math.cos(az), math.sin(az)
    rx = [[1, 0, 0], [0, cx, -sx], [0, sx, cx]]
    ry = [[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]
    rz = [[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]
    return mul(rz, mul(ry, rx))


def mul(a, b):
    return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]


def back(m, v):
    """Inverse rotation of a vector (the transpose)."""
    return [sum(m[k][i] * v[k] for k in range(3)) for i in range(3)]


LIGHT = [-0.3, -0.5, 0.81]

PIPS = {1: [(0, 0)], 2: [(-1, -1), (1, 1)], 3: [(-1, -1), (0, 0), (1, 1)], 4: [(-1, -1), (1, -1), (-1, 1), (1, 1)],
        5: [(-1, -1), (1, -1), (0, 0), (-1, 1), (1, 1)], 6: [(-1, -1), (-1, 0), (-1, 1), (1, -1), (1, 0), (1, 1)]}


def die_frame(value, m, size=32, half=9.2):
    """Ray-casts a bone cube whose +z face shows {value}. y grows downwards, z towards the viewer."""
    others = [v for v in (1, 2, 3, 4, 5, 6) if v not in (value, 7 - value)]
    faces = {(2, 1): value, (2, -1): 7 - value, (0, 1): others[0], (0, -1): 7 - others[0]}
    rest = [v for v in others if v not in (others[0], 7 - others[0])]
    faces[(1, -1)], faces[(1, 1)] = rest[0], rest[1]
    c = Canvas(size, size, 3)
    d = back(m, [0, 0, -1])
    for py in range(size):
        for px in range(size):
            o = back(m, [px + 0.5 - size / 2, py + 0.5 - size / 2, 60])
            t0, t1, axis = -1e9, 1e9, 0
            hit = True
            for k in range(3):
                if abs(d[k]) < 1e-9:
                    hit = hit and abs(o[k]) <= half
                    continue
                a, b = (-half - o[k]) / d[k], (half - o[k]) / d[k]
                if a > b:
                    a, b = b, a
                if a > t0:
                    t0, axis = a, k
                t1 = min(t1, b)
            if not hit or t0 > t1:
                continue
            p = [o[k] + d[k] * t0 for k in range(3)]
            q = [abs(v) / half for v in p]
            if sorted(q)[1] > 0.93 and sum(1 for v in q if v > 0.9) == 3:
                continue  # knocked-off corners
            side = 1 if p[axis] > 0 else -1
            n = [0, 0, 0]
            n[axis] = side
            world = [sum(m[i][k] * n[k] for k in range(3)) for i in range(3)]
            light = sum(world[i] * LIGHT[i] for i in range(3))
            v = 0.7 + light * 3.7
            u = [p[k] / half for k in range(3) if k != axis]
            edge = max(abs(u[0]), abs(u[1]))
            if edge > 0.86:
                v += 0.7 if light > 0.25 else -0.6
            face = faces[(axis, side)]
            col = BONE[max(0, min(4, int(v)))]
            r = 0.3 if face == 1 else 0.2
            spread = 0.5
            for (a, b) in PIPS[face]:
                if max(abs(u[0] - a * spread), abs(u[1] - b * spread)) <= r:
                    col = BLOOD[2] if face == 1 else INK
                    if face == 1 and light < 0.3:
                        col = BLOOD[1]
            c.dot(px, py, col)
    c.outline()
    return c


def dice():
    frames = []
    for value in range(1, 7):
        for k in range(8):
            turn = k * math.pi * 2 / 8
            # at rest the face looks up at the player; the tumble rolls around a slightly skewed axis
            m = mul(rot(0.62, -0.34, 0.1), rot(turn, turn * (1 if value % 2 else -1), 0.0))
            frames.append(die_frame(value, m))
    save_strip("gamble/die", frames)


# ------------------------------------------------------------------------------- coin
STAR = ["......#......", "......#......", ".....###.....", ".....###.....", "#############", ".###########.", "..#########..",
        "...#######...", "...#######...", "..####.####..", "..###...###..", ".##.......##."]
SKULL = ["...#######...", "..#########..", ".###########.", ".#..####..##.", ".#...##...##.", ".#...##...##.", ".###.##.####.",
         "..####.####..", "...#######...", "...#.#.#.#...", "...#.#.#.#..."]


def coin():
    frames, n, size, r, thick = [], 16, 40, 16.5, 2.6
    for i in range(n):
        a = i * math.pi * 2 / n
        c = Canvas(size, size)
        co, si = math.cos(a), math.sin(a)
        up = co >= 0
        metal = GOLD if up else hexramp("1c1a2e", "3a3450", "625a78", "9a92a8", "dcd4dc")
        h = max(0.6, abs(co) * r)
        # the rim: the disc swept along its thickness
        offs = thick * abs(si)
        tilt = -1 if (si > 0) == up else 1
        for y in range(size):
            for x in range(size):
                dx, dy = (x + 0.5 - size / 2) / r, y + 0.5 - size / 2
                for s in range(7):
                    o = (s / 6 - 0.5) * 2 * offs
                    if dx * dx + ((dy - o) / h) ** 2 <= 1:
                        c.px[x, y] = metal[1 if (x // 2) % 2 else 2]
                        if dx < -0.55:
                            c.px[x, y] = metal[2 if (x // 2) % 2 else 3]
                        break
        face = tilt * offs
        art = STAR if up else SKULL
        ah, aw = len(art), len(art[0])
        if h > 1.4:
            for y in range(size):
                for x in range(size):
                    dx, dy = (x + 0.5 - size / 2) / r, (y + 0.5 - size / 2 - face) / h
                    d = dx * dx + dy * dy
                    if d > 1:
                        continue
                    glow = 0.25 * co if up else 0
                    v = 2.75 - dx * 0.9 - dy * 0.9 + glow
                    if d > 0.74:
                        v = 3.6 - (dx + dy) * 1.5
                    elif d > 0.64:
                        v = 1.4
                    col = metal[max(0, min(4, int(v)))]
                    fx, fy = math.floor(dx * r / 1.3 + aw / 2), math.floor(dy * r / 1.3 + ah / 2)
                    if 0 <= fy < ah and 0 <= fx < aw and d < 0.62:
                        if art[fy][fx] == "#":
                            col = metal[4] if (dx + dy) < 0.15 else metal[3]
                        else:
                            col = metal[0 if 2 < fy < 8 and 1 < fx < 11 else 2] if not up else metal[2]
                    c.px[x, y] = col
        c.outline()
        frames.append(c)
    save_strip("gamble/coin", frames)


# ------------------------------------------------------------------------------- wheel of fortune
def wheel():
    size, mid, frames = 78, 39, []
    for lit in range(2):
        c = Canvas(size, size, 5)
        for y in range(size):
            for x in range(size):
                dx, dy = x + 0.5 - mid, y + 0.5 - mid
                d = math.hypot(dx, dy)
                if 29.5 <= d <= 37.6:
                    l = -(dx * 0.5 + dy * 0.8) / d
                    v = 1.7 + l * 1.4
                    if d > 36.4:
                        v += 0.8 * l + 0.3
                    if d < 30.8:
                        v = 0.6 if l > 0 else 1.6
                    if (int(math.atan2(dy, dx) * 14 + d * 0.3) + int(d)) % 7 == 0:
                        v -= 0.6
                    c.px[x, y] = WOOD[max(0, min(4, int(v + 0.5)))]
        for k in range(16):
            a = k * math.pi / 8 + math.pi / 16
            x, y = mid + math.cos(a) * 33.8, mid + math.sin(a) * 33.8
            on = k % 2 == lit
            c.ellipse(x, y, 2.2, 2.2, INK)
            c.rect(round(x - 1), round(y - 1), 2, 2, GOLD[4] if on else GOLD[1])
            if on:
                c.dot(round(x - 1), round(y), GOLD[3])
                c.dot(round(x), round(y), GOLD[3])
        c.outline()
        src = c.img.copy().load()
        for y in range(size):  # inner lip: shadow falling on the slices
            for x in range(size):
                d = math.hypot(x + 0.5 - mid, y + 0.5 - mid)
                if src[x, y][3] == 0 and 27.8 < d < 29.5:
                    c.px[x, y] = (0x12, 0x0a, 0x12, 120 if (y < mid) else 60)
        frames.append(c)
    save_strip("gamble/wheel_rim", frames)

    hubs = []
    for mood in range(3):
        c = Canvas(24, 24)
        c.ball(12, 12, 9.5, 9.5, GOLD)
        for (x, y) in ((4, 7), (19, 7), (4, 16), (19, 16)):
            c.dot(x, y, GOLD[0])
        if mood == 0:  # cannot look
            for x in (8, 16):
                c.ellipse(x, 11, 3, 3.4, WHITE)
                c.rect(x - 1, 11, 2, 2, INK)
            c.rect(9, 17, 2, 1, INK)
            c.rect(11, 16, 2, 1, INK)
            c.rect(13, 17, 2, 1, INK)
            c.dot(19, 8, BLUE[4])
            c.dot(19, 9, BLUE[3])
        elif mood == 1:
            for x in (6, 14):
                for dx, dy in ((0, 1), (1, 0), (2, 0), (3, 1)):
                    c.dot(x + dx, 10 + dy, INK)
                    c.dot(x + dx, 11 + dy, INK)
            c.rect(8, 15, 8, 1, INK)
            c.rect(9, 16, 6, 2, BLOOD[1])
            c.rect(10, 18, 4, 1, INK)
            c.rect(10, 17, 4, 1, PINK[3])
        else:
            for x in (7, 14):
                for k in range(3):
                    c.dot(x + k, 9 + k, INK)
                    c.dot(x + 2 - k, 9 + k, INK)
            c.rect(9, 16, 6, 1, INK)
            c.dot(8, 17, INK)
            c.dot(15, 17, INK)
            c.rect(7, 13, 1, 3, BLUE[4])
        c.outline()
        hubs.append(c)
    save_strip("gamble/wheel_hub", hubs)

    points = []
    for bend in (0, 2, 4):  # a leather tongue flicked aside by the pegs
        c = Canvas(20, 20)
        c.poly([(5, 2), (15, 2), (14, 9), (10.5 + bend, 17), (9.5 + bend, 17), (6, 9)], BLOOD[2])
        c.line(6, 3, 8, 9, BLOOD[4])
        c.line(8, 9, 10 + bend, 15, BLOOD[3])
        c.line(13, 4, 12, 10, BLOOD[1])
        c.ellipse(10, 5, 2.4, 2.4, GOLD[3])
        c.dot(9, 4, GOLD[4])
        c.dot(11, 6, GOLD[1])
        c.outline()
        points.append(c)
    save_strip("gamble/wheel_pointer", points)

    c = Canvas(100, 49, 4)
    for s in (0, 1):
        x0, x1 = (26, 8) if s == 0 else (74, 92)
        c.line(x0, 0, x1, 43, WOOD[1], 7)
        c.line(x0 - 1, 0, x1 - 1, 43, WOOD[2], 4)
        c.line(x0 - 2, 0, x1 - 2, 43, WOOD[3], 1)
    c.shade_box(2, 39, 96, 8, WOOD)
    for x in range(5, 96, 13):
        c.rect(x, 42, 6, 1, WOOD[1])
        c.dot(x + 8, 44, WOOD[1])
    c.outline()
    save_strip("gamble/wheel_stand", [c])


# ------------------------------------------------------------------------------- cups, crates, cards
def cups():
    frames = []
    for blink in range(2):
        c = Sculpt(34, 36, 2)
        for y in range(4, 33):
            w = 8.4 + (y - 4) * 0.2
            if y < 6:
                w -= (6 - y) * 1.4
            for x in range(34):
                dx = (x + 0.5 - 17) / w
                if abs(dx) > 1:
                    continue
                v = 2.9 - dx * 1.5 - (0.9 if dx > 0.55 else 0) + (0.8 if -0.62 < dx < -0.42 else 0)
                if y < 6:
                    v += 0.7
                if y in (9, 10, 27):
                    v -= 1.1
                c.px[x, y] = GOLD[max(0, min(4, int(v)))]
        c.shade_box(2, 30, 30, 4, GOLD, 3)
        c.rect(22, 30, 9, 3, GOLD[2])
        for x in range(5, 30, 4):
            c.dot(x, 32, GOLD[1])
        if blink:
            c.rect(10, 18, 4, 1, INK)
            c.rect(20, 18, 4, 1, INK)
        else:
            c.eye(12, 18, 2.3, 3)
            c.eye(22, 18, 2.3, 3)
        c.rect(15, 23, 4, 1, INK)
        c.dot(14, 22, INK)
        c.dot(19, 22, INK)
        c.outline()
        frames.append(c)
    save_strip("gamble/cup", frames)


def crates():
    frames = []
    for state in range(4):  # shut, something looks out, open and empty, open with company
        c = Canvas(40, 42, 6)
        top = 12
        if state >= 2:
            c.rect(6, 8, 28, 8, INK)
            c.shade_box(4, 6, 32, 2, WOOD, 1)
            if state == 3:
                c.ball(20, 12, 10, 8, STONE)
                c.poly([(11, 8), (12, 1), (17, 6)], STONE[1])
                c.poly([(29, 8), (28, 1), (23, 6)], STONE[1])
                for x in (15, 24):
                    c.rect(x, 8, 3, 2, GOLD[4])
                    c.dot(x + 1, 9, BLOOD[2])
                c.rect(14, 12, 12, 3, INK)
                for x in range(14, 26, 2):
                    c.dot(x, 12, WHITE)
                    c.dot(x + 1, 14, BONE[4])
        c.shade_box(4, top, 32, 28, WOOD)
        for x in (4, 14, 25):
            c.rect(x + 9, top + 1, 1, 26, WOOD[0])
            c.rect(x + 2, top + 5, 1, 9, WOOD[1])
            c.rect(x + 5, top + 14, 1, 8, WOOD[3])
        c.shade_box(4, top, 32, 5, WOOD, 3)
        c.shade_box(4, top + 23, 32, 5, WOOD, 2)
        for x in (6, 33):
            for y in (top + 2, top + 25):
                c.dot(x, y, IRON[4])
                c.dot(x, y + 1, IRON[1])
        c.rect(15, top + 9, 10, 10, BONE[3])
        c.rect(15, top + 18, 10, 1, BONE[1])
        c.rect(24, top + 9, 1, 10, BONE[2])
        for dx, dy in ((1, 2), (3, 2), (5, 2), (7, 2), (2, 4), (4, 4), (6, 4), (1, 6), (3, 6), (4, 6), (7, 6)):
            c.dot(15 + dx, top + 9 + dy, BLUE[2])
        if state < 2:
            c.shade_box(2, top - 4, 36, 5, WOOD, 3)
            c.rect(5, top - 2, 12, 1, WOOD[2])
            c.rect(22, top - 2, 9, 1, WOOD[2])
            if state == 1:
                c.rect(4, top + 1, 32, 5, INK)
                for x in (13, 24):
                    c.rect(x, top + 2, 4, 2, GOLD[4])
                    c.dot(x + 2, top + 2, BLOOD[2])
                    c.dot(x + 2, top + 3, BLOOD[2])
        c.outline()
        frames.append(c)
    save_strip("gamble/crate", frames)


def cards():
    frames = []
    for kind in range(3):
        c = Canvas(36, 50, 3)
        edge, fill = (GOLD, PURPLE) if kind == 0 else (GOLD, BONE) if kind == 1 else (DARK, CLOTH)
        base = fill[1] if kind == 0 else fill[4] if kind == 1 else fill[1]
        c.rect(3, 2, 30, 46, edge[2])
        c.rect(2, 3, 32, 44, edge[2])
        c.rect(3, 3, 30, 1, edge[4])
        c.rect(3, 3, 1, 44, edge[3])
        c.rect(32, 4, 1, 43, edge[1])
        c.rect(4, 46, 29, 1, edge[1])
        c.rect(4, 4, 28, 42, base)
        if kind == 0:  # back: the Moth Court's seal
            for y in range(5, 45):
                for x in range(5, 31):
                    if (x + y) % 6 == 0 or (x - y) % 6 == 0:
                        c.dot(x, y, PURPLE[2])
            c.ellipse(18, 25, 11, 11, PURPLE[0])
            for s in (-1, 1):
                c.poly([(18, 25), (18 + s * 9.5, 18), (18 + s * 9, 25), (18 + s * 3, 28)], BONE[3])
                c.poly([(18, 26), (18 + s * 7, 27), (18 + s * 6, 32), (18 + s * 2, 30)], BONE[2])
                c.rect(17.5 + s * 6 - (1 if s > 0 else 0), 21, 2, 2, PURPLE[1])
                c.line(18 + s, 18, 18 + s * 3, 15, BONE[3])
            c.rect(17, 18, 2, 12, BONE[1])
            c.rect(17, 18, 2, 3, BONE[4])
            for x, y in ((6, 6), (28, 6), (6, 42), (28, 42)):
                c.rect(x, y, 2, 2, GOLD[3])
        else:
            c.rect(6, 6, 24, 1, edge[3 if kind == 1 else 3])
            c.rect(6, 43, 24, 1, edge[3])
            c.rect(6, 6, 1, 38, edge[3])
            c.rect(29, 6, 1, 38, edge[3])
            if kind == 1:
                c.ellipse(18, 25, 9, 9, GOLD[4])
                for k in range(8):
                    a = k * math.pi / 4 + math.pi / 8
                    c.line(17.5 + math.cos(a) * 10.4, 24.5 + math.sin(a) * 12, 17.5 + math.cos(a) * 11.4, 24.5 + math.sin(a) * 15, GOLD[3])
            else:
                c.ellipse(18, 25, 10.5, 10.5, DARK[1])
                for x, y in ((8, 9), (26, 10), (10, 39), (25, 37), (18, 11), (16, 40)):
                    c.dot(x, y, CLOTH[4])
        c.outline()
        frames.append(c)
    save_strip("gamble/card", frames)


# ------------------------------------------------------------------------------- the alcove of goods
def alcove():
    w, h = 118, 90
    steel = hexramp("14202c", "20384a", "32586a", "568c96", "a0d4cc")
    b = Canvas(w, h, 9)
    b.rect(8, 8, 78, 62, rgba("0e1420"))
    for y in range(8, 70):  # cold light from above
        for x in range(8, 86):
            k = 1 - (y - 8) / 62
            if (x * 7 + y * 13) % 11 < k * 7:
                b.dot(x, y, rgba("16283a"))
            if y < 14 and (x + y) % 2 == 0:
                b.dot(x, y, rgba("2c5866"))
    for x0 in (34, 60):
        b.rect(x0, 8, 1, 62, rgba("22384a"))
    b.rect(8, 8, 78, 1, rgba("bdf4ea"))
    b.rect(8, 9, 78, 1, rgba("5cc2c8"))
    f = Canvas(w, h, 9)
    f.shade_box(2, 2, 114, 85, steel)
    f.rect(3, 3, 112, 2, steel[3])
    f.rect(112, 5, 3, 80, steel[1])
    f.speckle(steel[2], steel[1], 0.05)
    f.rect(7, 7, 80, 64, steel[0])
    for y in range(8, 70):
        for x in range(8, 86):
            f.px[x, y] = (0, 0, 0, 0)
    for k in range(60):  # glare on the glass
        for d in (0, 1, 2, 3, 9, 10):
            x, y = 58 + d + k // 2, 68 - k
            if 8 <= x < 86 and 8 <= y < 70:
                f.px[x, y] = (200, 240, 240, 34)
    # tray
    f.rect(16, 74, 62, 11, steel[0])
    f.rect(18, 75, 58, 9, INK)
    f.rect(18, 75, 58, 2, steel[1])
    f.rect(18, 83, 58, 1, steel[3])
    # side panel: a face made of controls
    f.shade_box(90, 8, 21, 64, steel, 1)
    f.rect(92, 11, 17, 11, INK)
    f.rect(93, 12, 15, 9, rgba("12302a"))
    for x in (96, 102):
        f.rect(x, 14, 3, 4, TEAL[4])
        f.rect(x + 1, 15, 1, 2, INK)
    for y, col in ((27, ramp("leaf")), (38, ramp("leaf"))):
        f.shade_box(93, y, 15, 8, col)
        f.rect(95, y + 3, 11, 1, col[4])
        f.rect(95, y + 5, 8, 1, col[1])
    f.rect(98, 51, 5, 9, INK)
    f.rect(100, 52, 1, 7, steel[3])
    for x in range(93, 108, 3):
        f.rect(x, 65, 2, 3, steel[0])
    f.rect(8, 87, 12, 2, steel[0])
    f.rect(98, 87, 12, 2, steel[0])
    f.outline()
    for y in range(8, 70):
        for x in range(8, 86):
            if f.px[x, y] == OUT:
                f.px[x, y] = (0, 0, 0, 0)
    save_strip("gamble/alcove", [b, f])

    frames = []
    for k in range(6):
        c = Canvas(26, 14)
        c.rect(2, 11, 22, 2, IRON[1])
        c.rect(2, 11, 22, 1, IRON[2])
        for i in range(4 * 24):  # a wire helix seen from slightly above; only the front halves shine
            t = i * math.pi / 12 + k * math.pi / 3
            x, y, front = 3 + i * 0.19 + math.cos(t) * 2, 6.5 + math.sin(t) * 4, math.cos(t) > -0.2
            if front or c.get(int(round(x)), int(round(y)))[3] == 0:
                c.dot(x, y, IRON[4 if math.sin(t) < 0 else 3] if front else IRON[1])
        frames.append(c)
    save_strip("gamble/spiral", frames)


def parcels():
    """Wrapped goods: 0 plain, then one per rarity (common .. legendary)."""
    ribbons = [ramp("blood"), hexramp("4c4650", "7a7480", "a8a2aa", "d0cac8", "f4efe8"), ramp("blue"), ramp("gold"), ramp("purple"), ramp("fire")]
    papers = [ramp("dirt"), ramp("dirt"), ramp("ice"), ramp("blood"), ramp("pink"), ramp("dark")]
    frames = []
    for rib, pap in zip(ribbons, papers):
        c = Canvas(20, 20, 2)
        c.shade_box(3, 7, 14, 11, pap, 3)
        c.rect(13, 8, 3, 9, pap[2])
        c.rect(4, 15, 12, 2, pap[2])
        c.rect(9, 7, 3, 11, rib[2])
        c.rect(9, 7, 1, 11, rib[3])
        c.rect(3, 11, 14, 2, rib[2])
        c.rect(3, 11, 14, 1, rib[3])
        c.poly([(10, 7), (4, 3), (4, 7)], rib[3])
        c.poly([(11, 7), (17, 3), (17, 7)], rib[2])
        c.rect(5, 4, 2, 1, rib[4])
        c.rect(9, 5, 3, 3, rib[4])
        c.outline()
        frames.append(c)
    save_strip("gamble/parcel", frames)


# ------------------------------------------------------------------------------- the mimic
def mimic_frame(gap, squash=0, mood="calm", tongue=False, tear=0):
    """{gap} is how far the jaw is open, {squash} how much the whole chest is pressed down."""
    c = Sculpt(72, 64, 4)
    cx, floor = 36, 61
    wide = 25 + squash // 2
    base_h, lid_h = 22 - squash, 19 - squash // 2
    by = floor - base_h
    # mouth
    if gap > 0:
        c.rect(cx - wide + 2, by - gap, wide * 2 - 4, gap + 6, rgba("2a0a16"))
        c.rect(cx - wide + 6, by - gap + 2, wide * 2 - 12, gap, rgba("4a1424"))
        if tongue:
            c.tube([(cx + 4, by + 1), (cx + 7, by + 5), (cx + 6, by + 13)], 5, 4.5, PINK)
            c.line(cx + 5, by + 3, cx + 6, by + 12, PINK[1])
    # lower half
    c.shade_box(cx - wide, by, wide * 2, base_h, WOOD)
    for y in range(by + 5, floor - 2, 6):
        c.rect(cx - wide + 1, y, wide * 2 - 2, 1, WOOD[1])
        c.rect(cx - wide + 1, y + 1, wide * 2 - 2, 1, WOOD[3])
    # lid: a rounded slab
    ly = by - gap - lid_h
    for y in range(lid_h):
        inset = int(max(0, 5 - y) ** 1.4 / 1.6)
        for x in range(cx - wide - 1 + inset, cx + wide + 1 - inset):
            v = 3.6 - y * 2.4 / lid_h - (0.8 if x > cx + wide - 8 else 0)
            if y % 6 == 5:
                v -= 1.1
            c.dot(x, ly + y, WOOD[max(0, min(4, int(v)))])
    # brass fittings
    for x in (cx - wide + 4, cx + wide - 9):
        for y in range(lid_h):
            if c.get(x, ly + y)[3]:
                c.rect(x, ly + y, 5, 1, GOLD[3 if y < 6 else 2])
                c.dot(x + 4, ly + y, GOLD[1])
        c.rect(x, by, 5, base_h, GOLD[2])
        c.rect(x, by, 1, base_h, GOLD[3])
        c.rect(x + 4, by, 1, base_h, GOLD[1])
        c.dot(x + 2, by + base_h - 4, GOLD[4])
    c.rect(cx - wide - 1, by - gap - 3, wide * 2 + 2, 3, GOLD[2])
    c.rect(cx - wide - 1, by - gap - 3, wide * 2 + 2, 1, GOLD[4])
    c.rect(cx - wide, by, wide * 2, 3, GOLD[2])
    c.rect(cx - wide, by, wide * 2, 1, GOLD[3])
    # teeth
    n = 8
    for k in range(n):
        x = cx - wide + 5 + k * (wide * 2 - 12) / (n - 1)
        size = 5 if k in (1, 6) else 4
        low = 0 if gap < 2 else 2 if gap < 8 else size
        for j in range(size):
            half = (size - j) / 2
            c.rect(round(x - half + 1), by - gap + j, max(1, round(half * 2)), 1, BONE[4] if j < 2 else BONE[3])
        if low:
            x += 3
            for j in range(low):
                half = (low - j) / 2
                if k < n - 1:
                    c.rect(round(x - half + 1), by - 1 - j, max(1, round(half * 2)), 1, BONE[3] if j < 2 else BONE[4])
    # eyes sit on the lid
    ey = ly + lid_h // 2 + 1
    if mood == "calm":
        for x in (cx - 8, cx + 8):
            c.eye(x, ey, 3.4, 4.4)
            c.dot(x + 1, ey + 2, rgba("6a5a70"))
    elif mood == "worried":
        for x in (cx - 8, cx + 8):
            c.ellipse(x, ey, 4.4, 5, WHITE)
            c.ellipse(x, ey + 1, 2, 2.4, INK)
        c.line(cx - 13, ey - 4, cx - 6, ey - 7, WOOD[0], 2)
        c.line(cx + 13, ey - 4, cx + 6, ey - 7, WOOD[0], 2)
    elif mood == "shut":
        for x in (cx - 8, cx + 8):
            for k in range(4):
                s = 1 if x < cx else -1
                c.rect(x - 4 * s + k * 2 * s, ey - 3 + k, 2, 2, INK)
                c.rect(x - 4 * s + k * 2 * s, ey + 3 - k, 2, 2, INK)
    elif mood == "proud":
        for x in (cx - 8, cx + 8):
            for dx, dy in ((-4, 1), (-3, 0), (-2, -1), (-1, -2), (0, -2), (1, -1), (2, 0), (3, 1)):
                c.rect(x + dx, ey + dy, 2, 2, INK)
        for x in (cx - 15, cx + 12):
            c.rect(x, ey + 3, 4, 2, PINK[2])
    elif mood == "sorry":
        for x in (cx - 8, cx + 8):
            c.eye(x, ey + 1, 3.6, 4.4)
            c.rect(x - 2, ey + 3, 5, 2, BLUE[3])
            c.rect(x - 1, ey, 2, 1, WHITE)
        c.line(cx - 13, ey - 3, cx - 6, ey - 6, WOOD[0], 2)
        c.line(cx + 13, ey - 3, cx + 6, ey - 6, WOOD[0], 2)
        for x in (cx - 9, cx + 8):
            c.rect(x, ey + 6 + tear, 2, 4, BLUE[4])
            c.rect(x, ey + 9 + tear, 2, 2, BLUE[3])
    c.outline()
    return c


def mimic():
    save_strip("gamble/mimic", [
        mimic_frame(0),                                   # 0 shut
        mimic_frame(5, mood="worried"),                   # 1 ajar
        mimic_frame(15, mood="worried", tongue=True),     # 2 wide open
        mimic_frame(1, 3, "shut"),                        # 3 chewing, pressed
        mimic_frame(6, 0, "shut"),                        # 4 chewing, lifted
        mimic_frame(8, 0, "proud", tongue=True),          # 5 it held still
        mimic_frame(2, 1, "sorry"),                       # 6 thorry
        mimic_frame(2, 1, "sorry", tear=2),               # 7 thorry, tear falling
    ])
    c = Sculpt(52, 18, 3)  # an arm reaching in from the right
    c.tube([(50, 9), (22, 9)], 7, 5.6, ramp("leaf"))
    c.rect(19, 3, 5, 13, WOOD[3])
    c.rect(19, 3, 1, 13, WOOD[4])
    c.rect(23, 3, 1, 13, WOOD[1])
    c.blob(13.5, 9, 6, 5.4, ramp("skin"))
    for y in (5, 8, 11):
        c.tube([(11, y + 0.5), (3.5, y + 0.5)], 1.8, 1.5, ramp("skin"))
    c.tube([(14, 13), (9, 15.5)], 1.8, 1.4, ramp("skin"))
    c.outline()
    save_strip("gamble/arm", [c])


# ------------------------------------------------------------------------------- icons for what is at stake
def icons():
    P = {"k": INK, "r": BLOOD[2], "R": BLOOD[3], "d": BLOOD[1], "p": BLOOD[4], "g": GOLD[3], "G": GOLD[4], "o": GOLD[2], "v": PURPLE[2],
         "V": PURPLE[3], "w": PURPLE[4], "c": CLOTH[3], "C": CLOTH[4], "i": IRON[3], "I": IRON[4], "j": IRON[1], "b": WOOD[2],
         "B": WOOD[3], "t": WOOD[1]}
    art = [
        [".rRr...rrd..", "rpRRr.rrrrd.", "rRRRR.rrrrd.", "rRRRr.rrrrd.", "rRRRRr.rrrd.", ".rRRr.rrrd..", "..rRRr.rd...",
         "...rr.rd....", "....r.r.....", ".....d......"],                                  # broken heart
        [".....G......", ".G...G...G..", "..G.ggg.G...", "...gGGgg....", "..gGGggog...", "GGgGgggogGG.", "..ggggoog...",
         "...ggoog....", "..G.ooo.G...", ".G...G...G..", ".....G......"],                   # blessing
        ["....vvvv....", "..vvVVVVvv..", ".vVwwwwwwVv.", "vVwwkkkkwwVv", "VwwkkRRkkwwV", "VwwkkRRkkwwV", "vVwwkkkkwwVv",
         ".vVwwwwwwVv.", "..vvVVVVvv..", "...v.vv.v...", "...v..v.v...", "......v....."],  # curse
        ["CCCCCCCCCCC.", "CCc...c..c..", "CcCc..cc....", "C..Cc.c.....", "C...Ccc.....", "Ccc..CC.....", "C.ccccCC....",
         "C.....c.C...", "Cc...c......", "C.c.c.......", "C..c........"],                  # cobweb: nothing
        ["..iIIIIIi...", ".iIIIIIIIi..", ".jiiiiiiij..", "..jjjbBjj...", ".....bB.....", ".....bB.....", ".....bB.....",
         ".....bB.....", ".....bB.....", ".....tb....."],                                  # hammer: upgrades
        ["...BBBB.....", "...bBBB.....", "...bBBB.....", "...bBBB.....", "...bBBBB....", "...bBBBBBB..", "...bbBBBBBB.",
         "...tbbbbbbb.", "...tt.ttttt."],                                                  # boot: away safely
    ]
    frames = []
    for rows in art:
        c = Sculpt(16, 16)
        c.stamp(2, 2 + (12 - len(rows)) // 2, rows, P)
        c.outline()
        frames.append(c)
    save_strip("gamble/icons", frames)


if __name__ == "__main__":
    for make in (dice, coin, wheel, cups, crates, cards, alcove, parcels, mimic, icons):
        if len(sys.argv) < 2 or make.__name__ in sys.argv[1:]:
            make()
