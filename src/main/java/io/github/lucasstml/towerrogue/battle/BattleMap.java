package io.github.lucasstml.towerrogue.battle;

import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.content.Balance;
import io.github.lucasstml.towerrogue.core.MathUtil;
import io.github.lucasstml.towerrogue.core.Rng;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The battlefield grid plus the lanes derived from the generated paths.
 * Coordinates are in tiles: cell (x, y) spans [x, x+1) × [y, y+1), so its center is (x+0.5, y+0.5).
 * The renderer decides how many pixels a tile is; the simulation never knows.
 */
public final class BattleMap {
    public static final int COLS = 15;
    public static final int ROWS = 10;

    private static final int MIN_BUILDABLE = 30;
    private static final double REFERENCE_LENGTH = 34;

    public enum Tile { GRASS, PATH, ROCK, RUNE }

    private final Tile[][] tiles = new Tile[COLS][ROWS];
    private final List<Lane> groundLanes = new ArrayList<>();
    private final List<Lane> airLanes = new ArrayList<>();
    private final List<List<int[]>> pathCells = new ArrayList<>();
    private final List<double[]> spawns = new ArrayList<>();
    private final List<Lane> flightPreviews = new ArrayList<>();
    private Tuning flight = Tuning.empty();
    private int cleared;
    private int revision;
    private List<int[]> devRocks;
    private MapStyle style;
    private int baseX;
    private int baseY;

    private BattleMap() {
    }

    /** A map in one of the styles the biome likes, with the default tuning. */
    public static BattleMap generate(Rng rng, ActDef act) {
        return generate(rng, act, null);
    }

    /** A map in one of the styles the biome likes; rocks and flight routes follow balance.json. */
    public static BattleMap generate(Rng rng, ActDef act, Balance balance) {
        boolean twoLanes = rng.chance(act.twoLaneChance());
        List<MapStyle> options = new ArrayList<>();
        for (MapStyle s : MapStyle.values()) if (s.twoLanes() == twoLanes) options.add(s);
        MapStyle style = rng.weighted(options, s -> act.maps().getOrDefault(s.key(), 1.0));
        return generate(rng, style == null ? options.get(0) : style, act.rocks(),
                Tuning.of(balance, "battlefield"), Tuning.of(balance, "flight"));
    }

    public static BattleMap generate(Rng rng, boolean twoLanes) {
        return generate(rng, twoLanes ? MapStyle.MERGE : MapStyle.WINDING, 1, Tuning.empty(), Tuning.empty());
    }

    static BattleMap generate(Rng rng, MapStyle wanted, double rocks, Tuning field, Tuning flight) {
        BattleMap m = new BattleMap();
        m.flight = flight;
        for (Tile[] col : m.tiles) java.util.Arrays.fill(col, Tile.GRASS);

        PathGenerator.Result r = PathGenerator.generate(rng, COLS, ROWS, wanted);
        m.style = r.style();
        int[] base = r.main().get(r.main().size() - 1);
        m.baseX = base[0];
        m.baseY = base[1];
        double bx = base[0] + 0.5, by = base[1] + 0.5;

        // Main lane: enters from off-screen on the left.
        int[] first = r.main().get(0);
        double[] spawnA = {-0.8, first[1] + 0.5};
        m.addLane(spawnA, r.main(), bx, by);

        if (r.second() != null) {
            int[] s0 = r.second().get(0);
            double[] spawnB = {s0[0] + 0.5, r.secondFromTop() ? -0.8 : ROWS + 0.8};
            List<int[]> cells = new ArrayList<>(r.second());
            cells.addAll(r.main().subList(r.joinIndex(), r.main().size()));
            m.addLane(spawnB, cells, bx, by);
            m.pathCells.set(1, r.second());
        }
        for (List<int[]> cells : m.pathCells) {
            for (int[] c : cells) m.tiles[c[0]][c[1]] = Tile.PATH;
        }
        m.decorate(rng, rocks, field);
        for (int i = 0; i < m.laneCount(); i++) m.flightPreviews.add(m.flightRoute(i, Rng.derive(rng.nextLong(), "flight")));
        return m;
    }

    private void addLane(double[] spawn, List<int[]> cells, double bx, double by) {
        List<double[]> pts = new ArrayList<>();
        pts.add(spawn);
        for (int[] c : cells) pts.add(new double[]{c[0] + 0.5, c[1] + 0.5});
        groundLanes.add(new Lane(pts));
        List<double[]> air = new ArrayList<>();
        air.add(spawn);
        air.add(new double[]{bx, by});
        airLanes.add(new Lane(air));
        pathCells.add(cells);
        spawns.add(spawn);
    }

    /**
     * Scatters rocks (blocked, but they can be cleared with mana) and a few rune tiles (empowering)
     * near the path. Density varies a lot from map to map and by style, some styles grow boulder
     * fields, but enough tiles next to the road always stay free.
     */
    private void decorate(Rng rng, double rocks, Tuning t) {
        String key = style.key();
        double[] roll = t.pair("densityRoll", 0.4, 1.9);
        double density = rocks * rng.range(roll[0], roll[1]) * t.in("styleRocks", key, style == MapStyle.STRAIGHT ? 1.5 : 1);
        double near = t.d("rockNear", 0.055), far = t.d("rockFar", 0.165), max = t.d("rockChanceMax", 0.45);
        for (int x = 0; x < COLS; x++) {
            for (int y = 0; y < ROWS; y++) {
                if (tiles[x][y] == Tile.GRASS && rng.chance(Math.min(max, (nearPath(x, y) ? near : far) * density))) tiles[x][y] = Tile.ROCK;
            }
        }
        double clump = t.in("styleClumps", key, 0);
        if (clump > 0) {
            List<int[]> seeds = new ArrayList<>();
            for (int x = 0; x < COLS; x++) for (int y = 0; y < ROWS; y++) if (tiles[x][y] == Tile.ROCK) seeds.add(new int[]{x, y});
            for (int[] c : seeds) {
                if (!rng.chance(clump)) continue;
                int d = rng.nextInt(4), nx = c[0] + (d == 0 ? 1 : d == 1 ? -1 : 0), ny = c[1] + (d == 2 ? 1 : d == 3 ? -1 : 0);
                if (inBounds(nx, ny) && tiles[nx][ny] == Tile.GRASS) tiles[nx][ny] = Tile.ROCK;
            }
        }
        List<int[]> free = new ArrayList<>(), nearRocks = new ArrayList<>();
        for (int x = 0; x < COLS; x++) {
            for (int y = 0; y < ROWS; y++) {
                if (!nearPath(x, y)) continue;
                if (tiles[x][y] == Tile.GRASS) free.add(new int[]{x, y});
                else if (tiles[x][y] == Tile.ROCK) nearRocks.add(new int[]{x, y});
            }
        }
        rng.shuffle(nearRocks);
        int keep = t.i("minBuildableNearRoad", MIN_BUILDABLE);
        while (free.size() < keep && !nearRocks.isEmpty()) {
            int[] c = nearRocks.remove(nearRocks.size() - 1);
            tiles[c[0]][c[1]] = Tile.GRASS;
            free.add(c);
        }
        rng.shuffle(free);
        double[] runeRange = t.pair("runes", 1, 4);
        int runes = rng.range((int) runeRange[0], (int) runeRange[1]) + (style == MapStyle.STRAIGHT ? t.i("straightExtraRunes", 2) : 0);
        runes = Math.min(runes, free.size());
        for (int i = 0; i < runes; i++) tiles[free.get(i)[0]][free.get(i)[1]] = Tile.RUNE;
    }

    /** Turns a rock into grass; false if there is no rock there. Runes and roads are never touched. */
    boolean clearRock(int x, int y) {
        if (!inBounds(x, y) || tiles[x][y] != Tile.ROCK) return false;
        tiles[x][y] = Tile.GRASS;
        cleared++;
        revision++;
        return true;
    }

    /** Changes whenever a tile changes (the renderer repaints the ground then). */
    public int revision() {
        return revision;
    }

    /** Dev: takes every rock away (remembering where), or puts back the ones whose tile is still free. True if rocks are now gone. */
    boolean devToggleRocks(java.util.function.BiPredicate<Integer, Integer> free) {
        if (devRocks == null) {
            devRocks = new ArrayList<>();
            for (int x = 0; x < COLS; x++) for (int y = 0; y < ROWS; y++) if (tiles[x][y] == Tile.ROCK) {
                devRocks.add(new int[]{x, y});
                tiles[x][y] = Tile.GRASS;
            }
        } else {
            for (int[] c : devRocks) if (tiles[c[0]][c[1]] == Tile.GRASS && free.test(c[0], c[1])) tiles[c[0]][c[1]] = Tile.ROCK;
            devRocks = null;
        }
        revision++;
        return devRocks != null;
    }

    /** Rocks cleared with mana in this battle (the renderer repaints when it changes). */
    public int obstaclesCleared() {
        return cleared;
    }

    public int rockCount() {
        int n = 0;
        for (Tile[] col : tiles) for (Tile t : col) if (t == Tile.ROCK) n++;
        return n;
    }

    /**
     * A smooth wavering flight from a lane's spawn to the castle: a few gentle bends (whole sine
     * waves across the straight line, so it always starts at the spawn and ends at the castle),
     * scaled until it is about {@code lengthRatio} times the straight line, and kept on the board.
     */
    public Lane flightRoute(int lane, Rng rng) {
        double[] s = spawns.get(Math.min(lane, spawns.size() - 1));
        double sx = s[0], sy = s[1], bx = baseX + 0.5, by = baseY + 0.5;
        double dx = bx - sx, dy = by - sy, straight = Math.max(0.5, Math.hypot(dx, dy));
        double[] ratio = flight.pair("lengthRatio", 1.3, 1.6), bendRange = flight.pair("bends", 2, 4);
        double target = straight * rng.range(ratio[0], ratio[1]);
        int bends = rng.range((int) bendRange[0], (int) bendRange[1]);
        double sign = rng.chance(0.5) ? 1 : -1, second = rng.range(-0.35, 0.35);
        int n = Math.max(24, (int) (straight * 5));
        double lo = 0, hi = Math.min(4, straight * 0.45);
        if (routeLength(sx, sy, dx, dy, n, bends, sign, second, hi) > target) {
            for (int k = 0; k < 30; k++) {
                double mid = (lo + hi) / 2;
                if (routeLength(sx, sy, dx, dy, n, bends, sign, second, mid) < target) lo = mid;
                else hi = mid;
            }
        }
        List<double[]> pts = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) pts.add(routePoint(sx, sy, dx, dy, i / (double) n, bends, sign, second, hi));
        return new Lane(pts);
    }

    private static double routeLength(double sx, double sy, double dx, double dy, int n, int bends, double sign, double second, double amp) {
        double len = 0;
        double[] prev = routePoint(sx, sy, dx, dy, 0, bends, sign, second, amp);
        for (int i = 1; i <= n; i++) {
            double[] p = routePoint(sx, sy, dx, dy, i / (double) n, bends, sign, second, amp);
            len += Math.hypot(p[0] - prev[0], p[1] - prev[1]);
            prev = p;
        }
        return len;
    }

    private static double[] routePoint(double sx, double sy, double dx, double dy, double t, int bends, double sign, double second, double amp) {
        double l = Math.hypot(dx, dy), nx = l == 0 ? 0 : -dy / l, ny = l == 0 ? 0 : dx / l;
        double off = amp * (sign * Math.sin(bends * Math.PI * t) + second * Math.sin((bends + 1) * Math.PI * t));
        double lx = sx + dx * t, ly = sy + dy * t, m = 0.4;
        return new double[]{MathUtil.clamp(lx + nx * off, Math.min(m, lx), Math.max(COLS - m, lx)),
                MathUtil.clamp(ly + ny * off, Math.min(m, ly), Math.max(ROWS - m, ly))};
    }

    private boolean nearPath(int x, int y) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int ax = x + dx, ay = y + dy;
                if (inBounds(ax, ay) && tiles[ax][ay] == Tile.PATH) return true;
            }
        }
        return false;
    }

    public static boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < COLS && y < ROWS;
    }

    public Tile tile(int x, int y) {
        return tiles[x][y];
    }

    public boolean buildable(int x, int y) {
        return inBounds(x, y) && (tiles[x][y] == Tile.GRASS || tiles[x][y] == Tile.RUNE);
    }

    public List<Lane> groundLanes() {
        return Collections.unmodifiableList(groundLanes);
    }

    /** Straight flight lines; real flyers waver around them on their own {@link #flightRoute}. */
    public List<Lane> airLanes() {
        return Collections.unmodifiableList(airLanes);
    }

    /** One typical flight route per lane, for drawing the way flyers will come. */
    public List<Lane> flightPreviews() {
        return Collections.unmodifiableList(flightPreviews);
    }

    public List<List<int[]>> pathCells() {
        return Collections.unmodifiableList(pathCells);
    }

    public List<double[]> spawns() {
        return Collections.unmodifiableList(spawns);
    }

    public MapStyle style() {
        return style;
    }

    /** Enemy HP multiplier that makes up for short (below 1) and long (above 1) roads. */
    double lengthFactor() {
        double total = 0;
        for (Lane l : groundLanes) total += l.length();
        return MathUtil.clamp(Math.pow(total / groundLanes.size() / REFERENCE_LENGTH, 0.35), 0.86, 1.08);
    }

    public int laneCount() {
        return groundLanes.size();
    }

    public int baseX() {
        return baseX;
    }

    public int baseY() {
        return baseY;
    }
}
