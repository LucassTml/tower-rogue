package io.github.lucasstml.towerrogue.battle;

import io.github.lucasstml.towerrogue.core.Rng;

import java.util.ArrayList;
import java.util.List;

/**
 * Procedural enemy paths.
 *
 * <p>The main path is a randomized depth-first self-avoiding walk from the left edge to the
 * right edge. Two rules give readable, winding roads: a new cell may not touch (4-neighbour)
 * any earlier cell except the one it came from, and a walk only succeeds if its length is
 * within [min, max]. Dead ends backtrack; a step budget bounds the worst case, and a
 * straight path is the last-resort fallback so generation can never fail.
 *
 * <p>An optional second lane starts on the top or bottom edge and walks until it is next to
 * the main path, then merges into it; at a crossroads it cuts straight through the main path
 * first. Snakes, spirals and knots are drawn from corner points with random coordinates.
 * A style that does not fit falls back to a simpler one.
 */
final class PathGenerator {
    private static final int[] DX = {1, 0, 0, -1};
    private static final int[] DY = {0, -1, 1, 0};
    /** Direction weights: right, up, down, left. */
    private static final double[] WIND = {3.0, 2.0, 2.0, 0.7};
    private static final double[] DIRECT = {4.0, 1.5, 1.5, 0};
    private static final int MIN_JOIN = 5;
    /** The second lane is never a shortcut: at least this many tiles up to the base. */
    private static final int MIN_SECOND = 18;

    record Result(MapStyle style, List<int[]> main, List<int[]> second, int joinIndex, boolean secondFromTop) {
    }

    private interface Goal {
        boolean reached(int x, int y);
    }

    private PathGenerator() {
    }

    static Result generate(Rng rng, int cols, int rows, MapStyle style) {
        return switch (style) {
            case WINDING -> single(style, mainPath(rng, cols, rows, 1.9, 3.0, WIND));
            case STRAIGHT -> single(style, mainPath(rng, cols, rows, 1.3, 1.7, DIRECT));
            case SNAKE -> single(style, snake(rng, cols, rows));
            case SPIRAL -> single(style, spiral(rng, cols, rows));
            case KNOT -> single(style, knot(rng, cols, rows));
            case MERGE -> merge(rng, cols, rows);
            case CROSSROADS -> crossroads(rng, cols, rows);
        };
    }

    private static Result single(MapStyle style, List<int[]> path) {
        return new Result(style, path, null, -1, false);
    }

    /** Vertical or horizontal sweeps with two free tiles between them. */
    private static List<int[]> snake(Rng rng, int cols, int rows) {
        List<int[]> corners = new ArrayList<>();
        boolean up = rng.nextBoolean();
        if (rng.nextBoolean()) {
            int y = rng.range(2, rows - 3);
            corners.add(new int[]{0, y});
            for (int x = rng.range(1, 2); x < cols - 2; x += rng.range(3, 4)) {
                corners.add(new int[]{x, y});
                y = up ? rng.range(0, 2) : rows - 1 - rng.range(0, 2);
                corners.add(new int[]{x, y});
                up = !up;
            }
            corners.add(new int[]{cols - 1, y});
        } else {
            int a = rng.range(0, 1), b = rng.range(4, 5), c = rng.range(8, rows - 1);
            int right = cols - rng.range(2, 4), left = rng.range(1, 4);
            corners.add(new int[]{0, a});
            corners.add(new int[]{right, a});
            corners.add(new int[]{right, b});
            corners.add(new int[]{left, b});
            corners.add(new int[]{left, c});
            corners.add(new int[]{cols - 1, c});
            if (up) flip(corners, rows);
        }
        return trace(corners);
    }

    private static List<int[]> spiral(Rng rng, int cols, int rows) {
        int top = rng.range(0, 1), bottom = rows - 1 - rng.range(0, 1);
        int right = cols - rng.range(1, 2), left = rng.range(1, 3), inner = top + rng.range(3, 4);
        List<int[]> corners = new ArrayList<>();
        corners.add(new int[]{0, top});
        corners.add(new int[]{right, top});
        corners.add(new int[]{right, bottom});
        corners.add(new int[]{left, bottom});
        corners.add(new int[]{left, inner});
        corners.add(new int[]{right - rng.range(3, 4), inner});
        if (rng.nextBoolean()) flip(corners, rows);
        return trace(corners);
    }

    private static List<int[]> knot(Rng rng, int cols, int rows) {
        int above = rng.range(2, 4), below = rng.range(3, 4);
        int y = rng.range(above, rows - 1 - below);
        int far = rng.range(8, cols - 4), near = rng.range(3, 5);
        List<int[]> corners = new ArrayList<>();
        corners.add(new int[]{0, y});
        corners.add(new int[]{far, y});
        corners.add(new int[]{far, y - above});
        corners.add(new int[]{near, y - above});
        corners.add(new int[]{near, y + below});
        corners.add(new int[]{cols - 1, y + below});
        if (rng.nextBoolean()) flip(corners, rows);
        return trace(corners);
    }

    private static void flip(List<int[]> corners, int rows) {
        for (int[] c : corners) c[1] = rows - 1 - c[1];
    }

    /** Every cell along the axis-aligned polyline. */
    private static List<int[]> trace(List<int[]> corners) {
        List<int[]> out = new ArrayList<>();
        int x = corners.get(0)[0], y = corners.get(0)[1];
        out.add(new int[]{x, y});
        for (int[] c : corners) {
            while (x != c[0] || y != c[1]) {
                x += Integer.signum(c[0] - x);
                if (x == c[0]) y += Integer.signum(c[1] - y);
                out.add(new int[]{x, y});
            }
        }
        return out;
    }

    private static Result merge(Rng rng, int cols, int rows) {
        List<int[]> main = mainPath(rng, cols, rows, 1.9, 3.0, WIND);
        Grid g = new Grid(main, cols, rows);
        int maxJoin = main.size() - 7;
        for (int attempt = 0; attempt < 120 && maxJoin > MIN_JOIN; attempt++) {
            boolean fromTop = rng.nextBoolean();
            int sx = rng.range(3, cols - 6);
            int sy = fromTop ? 0 : rows - 1;
            if (g.on[sx][sy] || touches(g.on, sx, sy, cols, rows)) continue;
            List<int[]> second = walk(rng, cols, rows, g.on, sx, sy, 4, 16, g.join(MIN_JOIN, maxJoin), inward(fromTop), g.on);
            if (second == null) continue;
            int join = g.joinOf(second, MIN_JOIN, maxJoin);
            if (second.size() + main.size() - join < MIN_SECOND) continue;
            return new Result(MapStyle.MERGE, main, second, join, fromTop);
        }
        return single(MapStyle.WINDING, main);
    }

    /**
     * The second lane walks to a straight stretch of the main road, crosses it and keeps going on
     * the other side until it can join further on.
     */
    private static Result crossroads(Rng rng, int cols, int rows) {
        for (int attempt = 0; attempt < 60; attempt++) {
            List<int[]> main = mainPath(rng, cols, rows, 1.4, 2.4, WIND);
            Grid g = new Grid(main, cols, rows);
            boolean fromTop = rng.nextBoolean();
            int dir = fromTop ? 1 : -1;
            int cross = rng.range(3, main.size() - 10);
            int[] a = main.get(cross - 1), c = main.get(cross), b = main.get(cross + 1);
            if (a[1] != c[1] || b[1] != c[1]) continue;
            int beforeY = c[1] - dir, afterY = c[1] + dir;
            if (!in(c[0], beforeY, cols, rows) || !in(c[0], afterY, cols, rows) || g.on[c[0]][beforeY] || g.on[c[0]][afterY]) continue;
            int sx = rng.range(2, cols - 5), sy = fromTop ? 0 : rows - 1;
            if (g.on[sx][sy] || touches(g.on, sx, sy, cols, rows) && (sx != c[0] || sy != beforeY)) continue;
            List<int[]> first = walk(rng, cols, rows, g.on, sx, sy, 1, 10, (x, y) -> x == c[0] && y == beforeY, inward(fromTop), g.on);
            if (first == null) continue;
            boolean[][] avoid = new boolean[cols][rows];
            for (int x = 0; x < cols; x++) avoid[x] = g.on[x].clone();
            for (int[] f : first) avoid[f[0]][f[1]] = true;
            int minJoin = cross + 5, maxJoin = main.size() - 3;
            List<int[]> rest = walk(rng, cols, rows, avoid, c[0], afterY, 3, 16, g.join(minJoin, maxJoin), WIND, avoid);
            if (rest == null) continue;
            List<int[]> second = new ArrayList<>(first);
            second.add(c);
            second.addAll(rest);
            int join = g.joinOf(second, minJoin, maxJoin);
            if (second.size() + main.size() - join < MIN_SECOND) continue;
            return new Result(MapStyle.CROSSROADS, main, second, join, fromTop);
        }
        return merge(rng, cols, rows);
    }

    private static double[] inward(boolean fromTop) {
        return fromTop ? new double[]{1.5, 0.4, 3.0, 1.5} : new double[]{1.5, 3.0, 0.4, 1.5};
    }

    /** Which cells the main path covers, and at which index. */
    private static final class Grid {
        final boolean[][] on;
        private final int[][] index;
        private final int cols, rows;

        Grid(List<int[]> path, int cols, int rows) {
            this.cols = cols;
            this.rows = rows;
            on = new boolean[cols][rows];
            index = new int[cols][rows];
            for (int i = 0; i < path.size(); i++) {
                int[] c = path.get(i);
                on[c[0]][c[1]] = true;
                index[c[0]][c[1]] = i;
            }
        }

        /** Reached when the cell is next to the main path between the two indices. */
        Goal join(int min, int max) {
            return (x, y) -> neighbour(x, y, min, max) >= 0;
        }

        int joinOf(List<int[]> lane, int min, int max) {
            int[] last = lane.get(lane.size() - 1);
            return neighbour(last[0], last[1], min, max);
        }

        private int neighbour(int x, int y, int min, int max) {
            for (int d = 0; d < 4; d++) {
                int ax = x + DX[d], ay = y + DY[d];
                if (in(ax, ay, cols, rows) && on[ax][ay] && index[ax][ay] >= min && index[ax][ay] <= max) return index[ax][ay];
            }
            return -1;
        }
    }

    private static List<int[]> mainPath(Rng rng, int cols, int rows, double minLength, double maxLength, double[] weights) {
        int minLen = (int) (cols * minLength);
        int maxLen = (int) (cols * maxLength);
        boolean[][] blocked = new boolean[cols][rows];
        for (int attempt = 0; attempt < 300; attempt++) {
            int sy = rng.range(1, rows - 2);
            for (int y = 0; y < rows; y++) blocked[0][y] = y != sy;
            List<int[]> p = walk(rng, cols, rows, blocked, 0, sy, minLen, maxLen, (x, y) -> x == cols - 1, weights, null);
            if (p != null) return p;
        }
        List<int[]> straight = new ArrayList<>();
        for (int x = 0; x < cols; x++) straight.add(new int[]{x, rows / 2});
        return straight;
    }

    /**
     * Iterative randomized DFS. Each frame keeps its own shuffled direction order so
     * backtracking resumes where it left off.
     */
    private static List<int[]> walk(Rng rng, int cols, int rows, boolean[][] blocked, int sx, int sy,
                                    int minLen, int maxLen, Goal goal, double[] weights, boolean[][] avoidTouch) {
        boolean[][] used = new boolean[cols][rows];
        List<int[]> stack = new ArrayList<>(); // {x, y, nextDirIndex, order...}
        stack.add(frame(sx, sy, rng, weights));
        used[sx][sy] = true;
        int budget = 8000;
        while (!stack.isEmpty() && budget-- > 0) {
            int[] f = stack.get(stack.size() - 1);
            int len = stack.size();
            if (len >= minLen && goal.reached(f[0], f[1])) {
                List<int[]> path = new ArrayList<>(len);
                for (int[] fr : stack) path.add(new int[]{fr[0], fr[1]});
                return path;
            }
            if (f[2] >= 4 || len >= maxLen) {
                stack.remove(stack.size() - 1);
                used[f[0]][f[1]] = false;
                continue;
            }
            int d = f[3 + f[2]++];
            int nx = f[0] + DX[d], ny = f[1] + DY[d];
            if (!in(nx, ny, cols, rows) || used[nx][ny] || blocked[nx][ny]) continue;
            if (touchesOther(used, nx, ny, f[0], f[1], cols, rows)) continue;
            boolean reaches = goal.reached(nx, ny);
            if (avoidTouch != null && !reaches && touches(avoidTouch, nx, ny, cols, rows)) continue;
            if (reaches && len + 1 < minLen) continue;
            used[nx][ny] = true;
            stack.add(frame(nx, ny, rng, weights));
        }
        return null;
    }

    /** Frame layout: x, y, cursor, then a weighted random permutation of the 4 directions. */
    private static int[] frame(int x, int y, Rng rng, double[] weights) {
        int[] f = new int[7];
        f[0] = x;
        f[1] = y;
        double[] w = weights.clone();
        for (int k = 0; k < 4; k++) {
            double total = 0;
            for (double v : w) total += v;
            double roll = rng.nextDouble() * total;
            int pick = 0;
            for (int i = 0; i < 4; i++) {
                if (w[i] <= 0) continue;
                pick = i;
                roll -= w[i];
                if (roll < 0) break;
            }
            f[3 + k] = pick;
            w[pick] = 0;
        }
        return f;
    }

    private static boolean touchesOther(boolean[][] used, int x, int y, int px, int py, int cols, int rows) {
        for (int d = 0; d < 4; d++) {
            int ax = x + DX[d], ay = y + DY[d];
            if (ax == px && ay == py) continue;
            if (in(ax, ay, cols, rows) && used[ax][ay]) return true;
        }
        return false;
    }

    private static boolean touches(boolean[][] grid, int x, int y, int cols, int rows) {
        for (int d = 0; d < 4; d++) {
            int ax = x + DX[d], ay = y + DY[d];
            if (in(ax, ay, cols, rows) && grid[ax][ay]) return true;
        }
        return false;
    }

    private static boolean in(int x, int y, int cols, int rows) {
        return x >= 0 && y >= 0 && x < cols && y < rows;
    }
}
