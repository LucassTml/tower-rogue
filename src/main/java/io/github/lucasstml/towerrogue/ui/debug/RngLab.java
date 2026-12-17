package io.github.lucasstml.towerrogue.ui.debug;

import io.github.lucasstml.towerrogue.core.Rng;
import io.github.lucasstml.towerrogue.run.DevTools;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static io.github.lucasstml.towerrogue.ui.debug.DevPanel.*;

/**
 * Dev panel tab: rolls one of the game's random choices N times on a background thread with a
 * fixed seed and compares the measured distribution with the odds the game claims (chi-square),
 * then repeats the start with the same seed to prove the rolls are reproducible.
 */
final class RngLab {
    private static final int[] SIZES = {100, 1000, 10000, 100000};
    private static final int REPEAT = 2000;

    private int kind, option, size = 1;
    private final StringBuilder seed = new StringBuilder("12345");
    private boolean seedFocus;
    private final DevScroll scroll = new DevScroll();
    private volatile Result result;
    private volatile long done;
    private volatile Thread worker;

    private record Result(DevTools.Lab lab, long[] counts, long total, int n, long seed, Boolean same, String error) {
    }

    boolean typing() {
        return seedFocus;
    }

    void render(Graphics2D g, Ui ui, App app, DevPanel panel) {
        double x = X + 24, y = TOP + 26;
        if (!runActive(app)) {
            heading(g, "No run in progress", x, y);
            note(g, "The lab rolls with the current run's pools, luck and act: start or continue a run first.", x, y + 24);
            return;
        }
        boolean busy = worker != null;
        heading(g, "Experiment", x, y);
        for (int i = 0; i < DevTools.KINDS.size(); i++) {
            if (btn(ui, DevTools.KINDS.get(i), x + (i % 3) * 124, y + 12 + (i / 3) * 30, 118, !busy, i == kind ? Ui.Style.PRIMARY : Ui.Style.GHOST)) {
                kind = i;
                option = 0;
            }
        }
        y += 112;
        List<String> options = DevTools.options(app.run(), DevTools.KINDS.get(kind));
        option = Math.floorMod(option, options.size());
        Draw.textLeftMid(g, "Option", x, y + 12, LABEL, Theme.TEXT);
        if (btn(ui, "<", x + 70, y, 28, !busy && options.size() > 1)) option--;
        Draw.textCentered(g, Draw.ellipsize(g, options.get(Math.floorMod(option, options.size())), BTN, 230), x + 220, y + 12, BTN, Theme.TEXT);
        if (btn(ui, ">", x + 342, y, 28, !busy && options.size() > 1)) option++;
        y += 34;
        Draw.textLeftMid(g, "Rolls", x, y + 12, LABEL, Theme.TEXT);
        for (int i = 0; i < SIZES.length; i++) {
            if (btn(ui, compact(SIZES[i]), x + 70 + i * 76, y, 70, !busy, i == size ? Ui.Style.PRIMARY : Ui.Style.GHOST)) size = i;
        }
        y += 34;
        Draw.textLeftMid(g, "Seed", x, y + 12, LABEL, Theme.TEXT);
        seedFocus = field(g, ui, seed, "seed", x + 70, y, 150, seedFocus, panel.typed, ui.time());
        y += 40;
        if (!busy) {
            if (btn(ui, "Roll", x, y, 160, !seed.isEmpty(), Ui.Style.PRIMARY) || (seedFocus && panel.enter)) start(app, options.get(Math.floorMod(option, options.size())));
        } else {
            Draw.bar(g, x, y + 6, 260, 12, done / (double) Math.max(1, SIZES[size]), Theme.GOLD, new Color(0, 0, 0, 120));
            if (btn(ui, "Stop", x + 270, y, 90, true, Ui.Style.DANGER)) worker.interrupt();
        }
        y += 40;
        note(g, "Waves build whole battles: 100000 of them takes a while.", x, y);
        note(g, "Same seed, same counts: the lab repeats the first", x, y + 18);
        note(g, REPEAT + " rolls to check that.", x, y + 36);
        results(g, ui, X + 430, TOP + 12, W - 444, BOTTOM - TOP - 12);
    }

    private void start(App app, String opt) {
        Long s = seed.toString().trim().matches("-?\\d{1,18}") ? Long.valueOf(seed.toString().trim()) : parseSeed(seed.toString());
        if (s == null) return;
        long fixed = s;
        int n = SIZES[size];
        String k = DevTools.KINDS.get(kind);
        // Built on the UI thread: they read the run once; the samplers only touch scratch copies.
        DevTools.Lab lab = DevTools.lab(app.run(), k, opt), again = DevTools.lab(app.run(), k, opt);
        done = 0;
        Thread t = new Thread(() -> {
            try {
                long[] counts = new long[lab.labels().size()], first = null;
                Rng rng = new Rng(fixed);
                for (int i = 0; i < n; i++) {
                    if (Thread.interrupted()) throw new InterruptedException();
                    lab.sampler().draw(rng, counts);
                    if (i + 1 == Math.min(n, REPEAT)) first = counts.clone();
                    done = i + 1;
                }
                long[] repeat = new long[counts.length];
                Rng rng2 = new Rng(fixed);
                for (int i = 0; i < Math.min(n, REPEAT); i++) again.sampler().draw(rng2, repeat);
                long total = Arrays.stream(counts).sum();
                result = new Result(lab, counts, total, n, fixed, Arrays.equals(first, repeat), null);
            } catch (InterruptedException e) {
                result = null;
            } catch (RuntimeException e) {
                result = new Result(lab, new long[0], 0, n, fixed, null, e.toString());
            } finally {
                worker = null;
            }
        }, "rng-lab");
        t.setDaemon(true);
        worker = t;
        t.start();
    }

    private void results(Graphics2D g, Ui ui, double x, double y, double w, double h) {
        Draw.fillRound(g, x, y, w, h, 6, new Color(0, 0, 0, 60));
        Result r = result;
        if (r == null) {
            note(g, "Pick an experiment and press Roll.", x + 14, y + 24);
            return;
        }
        Draw.text(g, Draw.ellipsize(g, r.lab().title(), LABEL, w - 28), x + 14, y + 22, LABEL, Theme.GOLD);
        if (r.error() != null) {
            Draw.text(g, Draw.ellipsize(g, r.error(), SMALL, w - 28), x + 14, y + 44, SMALL, Theme.BAD);
            return;
        }
        String head = compact(r.n()) + " rolls, " + r.total() + " outcomes, seed " + r.seed();
        Draw.text(g, head, x + 14, y + 42, SMALL, Theme.TEXT_DIM);
        boolean exact = r.lab().note().contains("no fit test");
        String fit = exact ? "Fit: not tested (no exact odds)" : fitLine(r);
        Draw.text(g, fit, x + 14, y + 60, LABEL, exact ? Theme.TEXT_DIM : fit.contains("consistent") ? Theme.GOOD : Theme.BAD);
        String rep = r.same() == null ? "" : r.same() ? "Reproducible: same seed gave the same counts" : "NOT reproducible: same seed gave other counts";
        Draw.text(g, rep, x + 14, y + 78, LABEL, Boolean.TRUE.equals(r.same()) ? Theme.GOOD : Theme.BAD);
        if (!r.lab().note().isEmpty()) Draw.text(g, Draw.ellipsize(g, r.lab().note(), SMALL, w - 28), x + 14, y + 96, SMALL, Theme.TEXT_FAINT);

        double max = 1e-9;
        for (int i = 0; i < r.counts().length; i++) {
            max = Math.max(max, share(r, i));
            if (i < r.lab().expected().length) max = Math.max(max, r.lab().expected()[i]);
        }
        double top = y + 108, rh = 22, lw = 230, bw = w - lw - 230;
        double start = scroll.begin(g, ui, x, top, w - 4, h - 112, r.counts().length * rh);
        for (int i = 0; i < r.counts().length; i++) {
            double ry = start + i * rh;
            if (!scroll.visible(ry, rh)) continue;
            double m = share(r, i), e = i < r.lab().expected().length ? r.lab().expected()[i] : 0;
            Draw.textLeftMid(g, Draw.ellipsize(g, r.lab().labels().get(i), SMALL, lw - 20), x + 14, ry + 11, SMALL, Theme.TEXT);
            double bx = x + lw;
            g.setColor(new Color(0, 0, 0, 110));
            g.fillRect((int) bx, (int) ry + 4, (int) bw, 14);
            g.setColor(Theme.GOLD);
            g.fillRect((int) bx, (int) ry + 4, (int) (bw * m / max), 14);
            if (e > 0) Draw.line(g, bx + bw * e / max, ry + 1, bx + bw * e / max, ry + 21, Theme.MANA, 3);
            String nums = pct(m) + " (" + r.counts()[i] + ")  vs " + (r.lab().expected().length > i ? pct(e) : "-");
            Draw.textLeftMid(g, nums, bx + bw + 10, ry + 11, SMALL, Theme.TEXT_DIM);
        }
        scroll.end(g);
        Draw.text(g, "Measured in gold, expected in blue", x + w - 270, y + 22, SMALL, Theme.TEXT_FAINT);
    }

    private static double share(Result r, int i) {
        return r.total() == 0 ? 0 : r.counts()[i] / (double) r.total();
    }

    /** Pearson chi-square over categories the game says can happen; an "impossible" outcome fails at once. */
    private static String fitLine(Result r) {
        double chi = 0;
        int cells = 0;
        double[] exp = r.lab().expected();
        for (int i = 0; i < r.counts().length; i++) {
            double e = i < exp.length ? exp[i] * r.total() : 0;
            if (e <= 0) {
                if (r.counts()[i] > 0) return "Fit: FAILED, an outcome with 0% odds came up " + r.counts()[i] + " times";
                continue;
            }
            chi += (r.counts()[i] - e) * (r.counts()[i] - e) / e;
            cells++;
        }
        if (cells < 2) return "Fit: consistent (single outcome)";
        int df = cells - 1;
        double p = gammaQ(df / 2.0, chi / 2);
        return String.format(Locale.ROOT, "Fit: chi-square %.2f, %d degrees of freedom, p = %.3f, %s", chi, df, p,
                p >= 0.001 ? "consistent with the odds" : "the odds look wrong");
    }

    /** Regularized upper incomplete gamma Q(a, x) (Numerical Recipes: series below a+1, continued fraction above). */
    static double gammaQ(double a, double x) {
        if (x <= 0) return 1;
        double gln = lnGamma(a);
        if (x < a + 1) {
            double ap = a, sum = 1 / a, del = sum;
            for (int n = 0; n < 1000; n++) {
                ap++;
                del *= x / ap;
                sum += del;
                if (Math.abs(del) < Math.abs(sum) * 1e-14) break;
            }
            return 1 - sum * Math.exp(-x + a * Math.log(x) - gln);
        }
        double b = x + 1 - a, c = 1 / 1e-300, d = 1 / b, hh = d;
        for (int i = 1; i < 1000; i++) {
            double an = -i * (i - a);
            b += 2;
            d = an * d + b;
            if (Math.abs(d) < 1e-300) d = 1e-300;
            c = b + an / c;
            if (Math.abs(c) < 1e-300) c = 1e-300;
            d = 1 / d;
            double del = d * c;
            hh *= del;
            if (Math.abs(del - 1) < 1e-14) break;
        }
        return Math.exp(-x + a * Math.log(x) - gln) * hh;
    }

    private static double lnGamma(double x) {
        double[] cof = {76.18009172947146, -86.50532032941677, 24.01409824083091, -1.231739572450155, 0.1208650973866179e-2, -0.5395239384953e-5};
        double y = x, tmp = x + 5.5;
        tmp -= (x + 0.5) * Math.log(tmp);
        double ser = 1.000000000190015;
        for (double c : cof) ser += c / ++y;
        return -tmp + Math.log(2.5066282746310005 * ser / x);
    }

    private static String pct(double v) {
        return String.format(Locale.ROOT, "%.2f%%", v * 100);
    }

    private static String compact(int n) {
        return n >= 1000 ? n / 1000 + "k" : String.valueOf(n);
    }
}
