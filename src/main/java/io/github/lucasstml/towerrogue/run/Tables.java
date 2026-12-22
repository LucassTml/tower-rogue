package io.github.lucasstml.towerrogue.run;

import io.github.lucasstml.towerrogue.content.ContentException;
import io.github.lucasstml.towerrogue.core.Rng;
import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.List;

/**
 * Games of chance played out for real at an event: what is thrown ({@link #throwFaces}), which branch
 * of outcomes it leads to, and the true chance of every branch. Luck does not bend these: the odds
 * shown are the odds of the wheel, the dice and the reels.
 *
 * <ul>
 * <li>{@code roulette}: one of 37 pockets (0 green). {@code bet}: red, black, odd, even, low, high or a number.
 *     Branches {@code win}, {@code lose}.</li>
 * <li>{@code sevens}: two dice. {@code bet}: under (2-6), over (8-12) or seven. Branches {@code win}, {@code lose}.</li>
 * <li>{@code slots}: three reels of coin, chest, bolt, skull. Branches {@code coins}, {@code chests}, {@code bolts},
 *     {@code skulls} (three alike), {@code pair} (exactly two alike) and {@code lose}.</li>
 * </ul>
 */
public final class Tables {
    public static final List<String> TYPES = List.of("roulette", "sevens", "slots");
    private static final int[] RED = {1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36};
    /** Reel symbols, in the order of the {@code slots} triple branches. */
    public static final List<String> SYMBOLS = List.of("coins", "chests", "bolts", "skulls");

    private Tables() {
    }

    public static boolean is(String type) {
        return TYPES.contains(type);
    }

    public static List<String> branches(JsonObject o) {
        return o.getString("type").equals("slots") ? List.of("coins", "chests", "bolts", "skulls", "pair", "lose") : List.of("win", "lose");
    }

    public static boolean red(int pocket) {
        for (int r : RED) if (r == pocket) return true;
        return false;
    }

    /** What the wheel, dice or reels show: a pocket, two dice, or three symbols (index in {@link #SYMBOLS}). */
    public static int[] throwFaces(JsonObject o, Rng rng) {
        return switch (o.getString("type")) {
            case "roulette" -> new int[]{rng.nextInt(37)};
            case "sevens" -> new int[]{1 + rng.nextInt(6), 1 + rng.nextInt(6)};
            case "slots" -> new int[]{rng.nextInt(4), rng.nextInt(4), rng.nextInt(4)};
            default -> throw new ContentException("unknown table game '" + o.getString("type") + "'");
        };
    }

    /** Index in {@link #branches} that the faces lead to. */
    public static int branch(JsonObject o, int[] f) {
        String bet = o.getString("bet", "");
        return switch (o.getString("type")) {
            case "roulette" -> wins(bet, f[0]) ? 0 : 1;
            case "sevens" -> {
                int sum = f[0] + f[1];
                yield (bet.equals("under") ? sum < 7 : bet.equals("over") ? sum > 7 : sum == 7) ? 0 : 1;
            }
            default -> f[0] == f[1] && f[1] == f[2] ? f[0] : f[0] == f[1] || f[1] == f[2] || f[0] == f[2] ? 4 : 5;
        };
    }

    private static boolean wins(String bet, int pocket) {
        if (pocket == 0) return bet.equals("0");
        return switch (bet) {
            case "red" -> red(pocket);
            case "black" -> !red(pocket);
            case "odd" -> pocket % 2 == 1;
            case "even" -> pocket % 2 == 0;
            case "low" -> pocket <= 18;
            case "high" -> pocket > 18;
            default -> bet.equals(Integer.toString(pocket));
        };
    }

    /** True chance of every branch, adding up to 1. */
    public static double[] chances(JsonObject o) {
        return switch (o.getString("type")) {
            case "roulette" -> {
                int n = 0;
                for (int p = 0; p < 37; p++) if (wins(o.getString("bet", ""), p)) n++;
                yield new double[]{n / 37.0, 1 - n / 37.0};
            }
            case "sevens" -> {
                String bet = o.getString("bet", "");
                double w = bet.equals("seven") ? 6 / 36.0 : 15 / 36.0;
                yield new double[]{w, 1 - w};
            }
            default -> new double[]{1 / 64.0, 1 / 64.0, 1 / 64.0, 1 / 64.0, 36 / 64.0, 24 / 64.0};
        };
    }

    /** The log line of a throw. */
    public static String describe(JsonObject o, int[] f) {
        return switch (o.getString("type")) {
            case "roulette" -> "The ball lands on " + (f[0] == 0 ? "0, green." : f[0] + ", " + (red(f[0]) ? "red." : "black."));
            case "sevens" -> "The bones roll " + f[0] + " and " + f[1] + ": " + (f[0] + f[1]) + ".";
            default -> "The reels stop: " + symbol(f[0]) + ", " + symbol(f[1]) + ", " + symbol(f[2]) + ".";
        };
    }

    private static String symbol(int i) {
        return switch (i) {
            case 0 -> "coin";
            case 1 -> "chest";
            case 2 -> "bolt";
            default -> "skull";
        };
    }
}
