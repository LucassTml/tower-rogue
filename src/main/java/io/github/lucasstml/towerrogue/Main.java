package io.github.lucasstml.towerrogue;

import io.github.lucasstml.towerrogue.battle.power.Powers;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.ContentLoader;
import io.github.lucasstml.towerrogue.meta.Achievements;
import io.github.lucasstml.towerrogue.relic.RelicEffects;
import io.github.lucasstml.towerrogue.save.SaveManager;
import io.github.lucasstml.towerrogue.tools.Headless;
import io.github.lucasstml.towerrogue.tools.RunSimulator;
import io.github.lucasstml.towerrogue.ui.GameApp;
import io.github.lucasstml.towerrogue.ui.Screenshots;
import io.github.lucasstml.towerrogue.update.Updater;
import io.github.lucasstml.towerrogue.update.Version;

/**
 * Entry point.
 * <pre>
 *   java -jar TwiceCursed.jar                          # play
 *   java -jar TwiceCursed.jar --verify-determinism     # headless replay check
 *   java -jar TwiceCursed.jar --balance-report 20      # headless bot balance stats
 *   java -jar TwiceCursed.jar --version                # version number
 *   java -jar TwiceCursed.jar --update                 # look for a new version and install it
 * </pre>
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws Exception {
        Content content = ContentLoader.loadDefault();
        RelicEffects.validate(content);
        Powers.validate(content);
        Achievements.validate(content);
        io.github.lucasstml.towerrogue.meta.TowerMastery.tune(content.balance());
        if (args.length > 0 && args[0].equals("--version")) {
            System.out.println(Version.current());
            return;
        }
        // The updater runs a new version with this before installing it: it loads, and it is what was promised.
        if (args.length > 1 && args[0].equals("--check-version")) System.exit(Version.current().equals(Version.parse(args[1])) ? 0 : 3);
        if (args.length > 0 && args[0].equals("--update")) System.exit(new Updater(new SaveManager(content).directory()).commandLine());
        if (args.length > 0 && args[0].equals("--verify-determinism")) {
            System.exit(Headless.verifyDeterminism(content, args.length > 1 ? args[1] : null));
        }
        if (args.length > 0 && args[0].equals("--balance-report")) {
            System.exit(Headless.balanceReport(content, args.length > 1 ? Integer.parseInt(args[1]) : 10));
        }
        if (args.length > 1 && args[0].equals("--simulate-runs")) {
            System.exit(RunSimulator.simulate(content, Integer.parseInt(args[1]), args.length > 2 ? args[2] : "all",
                    args.length > 3 && args[3].equals("unlock-all")));
        }
        if (args.length > 0 && args[0].equals("--check-progression")) System.exit(RunSimulator.checkProgression(content));
        if (args.length > 2 && args[0].equals("--screenshot")) System.exit(Screenshots.run(content, args));
        GameApp.launch(content);
    }
}
