package io.github.lucasstml.towerrogue.run;

import io.github.lucasstml.towerrogue.core.Rng;

import java.util.ArrayList;
import java.util.List;

/**
 * One hand of blackjack against the dealer of an event. The deck is shuffled from the run's event
 * stream when the hand is dealt and saved with the moves taken so far, so the whole hand is replayed
 * from {@link RunState#eventGame}: reloading shows the same cards and no move can be taken back.
 *
 * <p>Rules: one 52-card deck, the dealer peeks for blackjack, stands on every 17, a natural pays
 * 3:2, a push returns the bet, double down on the first two cards (one more card), no splits.
 * Cards are 0..51: rank {@code c % 13} (0 = ace, 9..12 = ten to king), suit {@code c / 13}.
 */
public final class Blackjack {
    public static final String PREFIX = "blackjack";
    public enum Result { NATURAL, WIN, PUSH, LOSE }

    public final int stake;
    /** Index of the event choice that holds the payouts. */
    public final int choice;
    private final int[] deck;
    private final StringBuilder moves;
    private final List<Integer> player = new ArrayList<>(), dealer = new ArrayList<>();
    private int next;
    private boolean doubled, stood;

    private Blackjack(int stake, int choice, int[] deck, String moves) {
        this.stake = stake;
        this.choice = choice;
        this.deck = deck;
        this.moves = new StringBuilder();
        next = 0;
        player.add(draw());
        dealer.add(draw());
        player.add(draw());
        dealer.add(draw());
        for (char m : moves.toCharArray()) move(m);
        settleDealer();
    }

    /** A fresh hand from a deck shuffled by {@code rng}. */
    public static Blackjack deal(Rng rng, int stake, int choice) {
        int[] d = new int[52];
        for (int i = 0; i < 52; i++) d[i] = i;
        for (int i = 51; i > 0; i--) {
            int j = rng.nextInt(i + 1), t = d[i];
            d[i] = d[j];
            d[j] = t;
        }
        return new Blackjack(stake, choice, d, "");
    }

    public static boolean is(String saved) {
        return saved != null && saved.startsWith(PREFIX + ";");
    }

    public static Blackjack parse(String saved) {
        String[] p = saved.split(";", -1);
        int[] d = new int[52];
        for (int i = 0; i < 52; i++) d[i] = Integer.parseInt(p[3].substring(i * 2, i * 2 + 2), 36);
        return new Blackjack(Integer.parseInt(p[1]), Integer.parseInt(p[2]), d, p[4]);
    }

    public String save() {
        StringBuilder sb = new StringBuilder(PREFIX).append(';').append(stake).append(';').append(choice).append(';');
        for (int c : deck) {
            String s = Integer.toString(c, 36);
            sb.append(s.length() < 2 ? "0" : "").append(s);
        }
        return sb.append(';').append(moves).toString();
    }

    private int draw() {
        return deck[next++];
    }

    // ================================================================== moves

    public boolean canHit() {
        return !over();
    }

    public boolean canDouble() {
        return !over() && player.size() == 2 && moves.isEmpty();
    }

    /** 'H' hit, 'S' stand, 'D' double down. Returns false when the move is not allowed now. */
    public boolean move(char m) {
        if (over() || (m == 'D' && !canDouble()) || "HSD".indexOf(m) < 0) return false;
        moves.append(m);
        if (m != 'S') player.add(draw());
        if (m == 'D') doubled = true;
        if (m != 'H') stood = true;
        settleDealer();
        return true;
    }

    /** Once the player is done the dealer draws to 17; a bust or a natural leaves the dealer as dealt. */
    private void settleDealer() {
        if (!over() || total(player) > 21 || natural(player) || natural(dealer)) return;
        while (total(dealer) < 17) dealer.add(draw());
    }

    /** The player has nothing left to decide. */
    public boolean over() {
        return stood || total(player) >= 21 || natural(dealer);
    }

    public Result result() {
        int p = total(player), d = total(dealer);
        if (natural(player)) return natural(dealer) ? Result.PUSH : Result.NATURAL;
        if (natural(dealer) || p > 21) return Result.LOSE;
        if (d > 21 || p > d) return Result.WIN;
        return p == d ? Result.PUSH : Result.LOSE;
    }

    public boolean doubled() {
        return doubled;
    }

    /** Gold at risk now: the stake, twice it after a double. */
    public int atRisk() {
        return doubled ? stake * 2 : stake;
    }

    public List<Integer> player() {
        return List.copyOf(player);
    }

    public List<Integer> dealer() {
        return List.copyOf(dealer);
    }

    public String moves() {
        return moves.toString();
    }

    /** The textbook move for the cards on the table (simplified basic strategy, no splits): for bots and tests. */
    public char advice() {
        int t = total(player), up = Math.min(10, dealer.get(0) % 13 + 1);
        boolean soft = soft(player), first = player.size() == 2 && moves.isEmpty();
        if (soft) {
            if (first && t >= 15 && t <= 18 && up >= 4 && up <= 6 && stake > 0) return 'D';
            return t >= 19 || (t == 18 && up <= 8 && up != 1) ? 'S' : 'H';
        }
        if (first && stake > 0 && (t == 11 || (t == 10 && up <= 9 && up != 1) || (t == 9 && up >= 3 && up <= 6))) return 'D';
        if (t >= 17) return 'S';
        if (t >= 13) return up >= 2 && up <= 6 ? 'S' : 'H';
        if (t == 12) return up >= 4 && up <= 6 ? 'S' : 'H';
        return 'H';
    }

    // ================================================================== counting

    public static int value(int card) {
        int r = card % 13;
        return r == 0 ? 11 : Math.min(10, r + 1);
    }

    public static int total(List<Integer> hand) {
        int t = 0, aces = 0;
        for (int c : hand) {
            t += value(c);
            if (c % 13 == 0) aces++;
        }
        while (t > 21 && aces-- > 0) t -= 10;
        return t;
    }

    /** An ace still counted as 11. */
    public static boolean soft(List<Integer> hand) {
        int hard = 0;
        boolean ace = false;
        for (int c : hand) {
            hard += c % 13 == 0 ? 1 : value(c);
            ace |= c % 13 == 0;
        }
        return ace && hard + 10 <= 21;
    }

    public static boolean natural(List<Integer> hand) {
        return hand.size() == 2 && total(hand) == 21;
    }

    // ================================================================== true odds, from what the player can see

    /** Values 1..10 (ace = 1) of the cards the player has not seen: the rest of the deck and the dealer's hidden card. */
    private int[] unseen() {
        int[] n = new int[11];
        for (int i = next; i < 52; i++) n[Math.min(10, deck[i] % 13 + 1)]++;
        n[Math.min(10, dealer.get(1) % 13 + 1)]++;
        return n;
    }

    /** Chance that one more card takes the player over 21. */
    public double bustChance() {
        int[] n = unseen();
        int all = 0, bust = 0;
        for (int v = 1; v <= 10; v++) {
            all += n[v];
            List<Integer> h = new ArrayList<>(player);
            h.add(v == 1 ? 0 : v == 10 ? 9 : v - 1);
            if (total(h) > 21) bust += n[v];
        }
        return all == 0 ? 0 : (double) bust / all;
    }

    /** Chances to win, push and lose if the player stands now (the dealer's peek already ruled out a natural). */
    public double[] standOdds() {
        int[] n = unseen();
        int p = total(player);
        int up = dealer.get(0) % 13 + 1;
        double[] out = new double[3];
        double kept = 0;
        int all = 0;
        for (int v = 1; v <= 10; v++) all += n[v];
        for (int v = 1; v <= 10; v++) {
            if (n[v] == 0) continue;
            boolean nat = (up == 1 && v == 10) || (Math.min(10, up) == 10 && v == 1);
            if (nat) continue;
            double w = (double) n[v] / all;
            kept += w;
            n[v]--;
            int hard = Math.min(10, up) + v;
            boolean ace = up == 1 || v == 1;
            dealerPlays(n, hard, ace, p, w, out);
            n[v]++;
        }
        for (int i = 0; i < 3; i++) out[i] = kept == 0 ? 0 : out[i] / kept;
        return out;
    }

    private static void dealerPlays(int[] n, int hard, boolean ace, int p, double w, double[] out) {
        int t = ace && hard + 10 <= 21 ? hard + 10 : hard;
        if (t >= 17) {
            out[t > 21 || p > t ? 0 : p == t ? 1 : 2] += w;
            return;
        }
        int all = 0;
        for (int v = 1; v <= 10; v++) all += n[v];
        if (all == 0) {
            out[p > t ? 0 : p == t ? 1 : 2] += w;
            return;
        }
        for (int v = 1; v <= 10; v++) {
            if (n[v] == 0) continue;
            double k = w * n[v] / all;
            n[v]--;
            dealerPlays(n, hard + v, ace || v == 1, p, k, out);
            n[v]++;
        }
    }
}
