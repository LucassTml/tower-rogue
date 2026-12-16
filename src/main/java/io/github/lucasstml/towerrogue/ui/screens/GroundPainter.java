package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.battle.BattleMap;
import io.github.lucasstml.towerrogue.battle.Lane;
import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.pixel.PixelBuffer;
import io.github.lucasstml.towerrogue.ui.pixel.Strip;

import java.awt.Color;
import java.util.List;
import java.util.Random;

/**
 * Composes the static part of a battlefield once: ground and road tiles picked by position, ragged
 * road borders with rounded turns, and the obstacles.
 */
final class GroundPainter {
    private static final int N = 30, TILE = Battlefield.TILE, INK = 0x1B1018;
    /** Neighbour offsets in the order of the edge strip: N, E, S, W, NE, SE, SW, NW. */
    private static final int[][] SIDES = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}, {1, -1}, {1, 1}, {-1, 1}, {-1, -1}};

    private final BattleMap map;
    private final long seed;
    private final Strip ground, path, edge, props;
    private final boolean square;

    GroundPainter(BattleMap map, ActDef biome, long seed) {
        this.map = map;
        this.seed = seed;
        var t = biome.theme();
        String id = biome.id();
        this.ground = tile(id + "_ground", t.grass(), t.grassAlt(), 4);
        this.path = tile(id + "_path", t.path(), t.pathEdge(), 4);
        this.edge = Strip.load("tiles/" + id + "_edge", N);
        Strip p = Strip.load("tiles/" + id + "_props", N);
        this.props = p != null ? p : Strip.paint("tiles/" + id + "_props", N, N, 3, (g, f) -> {
            int r = 8 + f * 2;
            g.setColor(new Color(INK));
            g.fillOval(15 - r - 1, 26 - r * 2 + 1, r * 2 + 2, r * 2);
            g.setColor(Theme.rgb(t.rock()));
            g.fillOval(15 - r, 26 - r * 2 + 2, r * 2, r * 2 - 2);
            g.setColor(Theme.shade(Theme.rgb(t.rock()), 1.3));
            g.fillOval(15 - r + 2, 26 - r * 2 + 3, r, r - 2);
        });
        this.square = id.equals("foundry") || id.equals("cathedral");
    }

    private static Strip tile(String name, int base, int alt, int frames) {
        Strip s = Strip.load("tiles/" + name, N);
        return s != null ? s : Strip.paint("tiles/" + name, N, N, frames, (g, f) -> {
            g.setColor(Theme.rgb(base));
            g.fillRect(0, 0, N, N);
            Random r = new Random(f);
            g.setColor(Theme.rgb(alt));
            for (int i = 0; i < 26; i++) g.fillRect(r.nextInt(N), r.nextInt(N), 1 + r.nextInt(2), 1);
        });
    }

    void paint(PixelBuffer b) {
        for (int x = 0; x < BattleMap.COLS; x++) for (int y = -1; y < BattleMap.ROWS; y++) ground(b, x, y);
        b.rect(0, -b.head, b.w, b.head, INK, 110);
        for (int x = 0; x < BattleMap.COLS; x++) {
            for (int y = 0; y < BattleMap.ROWS; y++) if (road(x, y)) path(b, x, y);
        }
        for (int x = 0; x < BattleMap.COLS; x++) {
            for (int y = 0; y < BattleMap.ROWS; y++) {
                if (map.tile(x, y) != BattleMap.Tile.ROCK) continue;
                int h = hash(x, y, 3);
                b.ellipse(x * TILE + 32, y * TILE + 50, 24, 8, INK, 70, false);
                b.blit(props, h % props.frames, x * TILE, y * TILE, 2, (h >> 8 & 1) == 0, 0, 0, 256);
            }
        }
        // soft vignette so the board sinks into its frame
        for (int i = 0; i < 4; i++) {
            int a = 60 - i * 14, d = i * 6;
            b.rect(0, d - b.head, b.w, 6, INK, a);
            b.rect(0, b.h - d - 6, b.w, 6, INK, a);
            b.rect(d, -b.head, 6, b.h + b.head, INK, a);
            b.rect(b.w - d - 6, -b.head, 6, b.h + b.head, INK, a);
        }
    }

    private void ground(PixelBuffer b, int x, int y) {
        int h = hash(x, y, 1), plain = Math.max(1, ground.frames / 2);
        // the second half of the strip carries flowers, bones and other details: use it sparingly
        int v = y >= 0 && h % 100 < 16 && map.tile(x, y) == BattleMap.Tile.GRASS ? plain + (h >> 8) % Math.max(1, ground.frames - plain) : (h >> 8) % plain;
        b.blit(ground, v, x * TILE, y * TILE, 2, false, 0, 0, 256);
    }

    private void path(PixelBuffer b, int x, int y) {
        int px = x * TILE, py = y * TILE;
        b.blit(path, (hash(x, y, 2) >> 4) % path.frames, px, py, 2, false, 0, 0, 256);
        if (edge != null && edge.frames >= 8) {
            for (int s = 0; s < 4; s++) if (!near(x, y, s)) b.blit(edge, s, px, py, 2, false, 0, 0, 256);
            for (int s = 4; s < 8; s++) {
                if (!near(x, y, s) && near(x, y, s == 4 || s == 7 ? 0 : 2) && near(x, y, s == 4 || s == 5 ? 1 : 3)) {
                    b.blit(edge, s, px, py, 2, false, 0, 0, 256);
                }
            }
        } else {
            for (int s = 0; s < 4; s++) {
                if (near(x, y, s)) continue;
                int[] d = SIDES[s];
                b.rect(px + (d[0] > 0 ? TILE - 6 : 0), py + (d[1] > 0 ? TILE - 6 : 0), d[0] == 0 ? TILE : 6, d[1] == 0 ? TILE : 6, INK, 80);
            }
        }
        if (!square) for (int s = 4; s < 8; s++) round(b, x, y, s);
    }

    /** Grows the ground over the outer corner of a turn so the road bends instead of making a square. */
    private void round(PixelBuffer b, int x, int y, int corner) {
        boolean right = SIDES[corner][0] > 0, bottom = SIDES[corner][1] > 0;
        if (near(x, y, right ? 1 : 3) || near(x, y, bottom ? 2 : 0)) return;
        int r = 15, variant = (hash(x, y, 1) >> 8) % Math.max(1, ground.frames / 2);
        for (int j = 0; j < r; j++) {
            for (int i = 0; i < r; i++) {
                double d = Math.hypot(r - i - 0.5, r - j - 0.5) + ((i * 7 + j * 13) % 5 - 2) * 0.35;
                double limit = r - 3.4;
                if (d < limit - 1.6) continue;
                int ax = right ? N - 1 - i : i, ay = bottom ? N - 1 - j : j;
                int c = ground.argb(variant, ax, ay) & 0xFFFFFF;
                if (d < limit) {
                    if (!bottom && !right || (ax + ay & 1) == 0) b.rect(x * TILE + ax * 2, y * TILE + ay * 2, 2, 2, INK, 80);
                } else {
                    if (d < limit + 1) c = PixelBuffer.mix(c, INK, 140);
                    else if (d < limit + 2) c = PixelBuffer.mix(c, INK, 46);
                    b.rect(x * TILE + ax * 2, y * TILE + ay * 2, 2, 2, c, 256);
                }
            }
        }
    }

    private boolean road(int x, int y) {
        return BattleMap.inBounds(x, y) && map.tile(x, y) == BattleMap.Tile.PATH;
    }

    /** True when the road continues towards a side or corner, also off the board where a lane enters. */
    private boolean near(int x, int y, int side) {
        int nx = x + SIDES[side][0], ny = y + SIDES[side][1];
        if (BattleMap.inBounds(nx, ny)) return road(nx, ny);
        for (Lane l : map.groundLanes()) {
            int ex = (int) Math.floor(l.pointX(1)), ey = (int) Math.floor(l.pointY(1));
            double sx = l.pointX(0), sy = l.pointY(0);
            if (ex == x && ey == y && side < 4
                    && Math.signum(sx - l.pointX(1)) == SIDES[side][0] && Math.signum(sy - l.pointY(1)) == SIDES[side][1]) return true;
        }
        return false;
    }

    private int hash(int x, int y, int salt) {
        long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (y * 0xC2B2AE3D27D4EB4FL) ^ (salt * 0x165667B19E3779F9L);
        h = (h ^ (h >>> 31)) * 0xBF58476D1CE4E5B9L;
        return (int) ((h ^ (h >>> 29)) & 0x3FFFFFFF);
    }

    /** The ground and road strips of a biome, for screens that want to show a sample of it. */
    static List<Strip> sample(ActDef biome) {
        var t = biome.theme();
        return List.of(tile(biome.id() + "_ground", t.grass(), t.grassAlt(), 4), tile(biome.id() + "_path", t.path(), t.pathEdge(), 4));
    }
}
