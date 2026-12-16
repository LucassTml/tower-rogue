package io.github.lucasstml.towerrogue;

import io.github.lucasstml.towerrogue.battle.power.Powers;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.ContentLoader;
import io.github.lucasstml.towerrogue.meta.Achievements;
import io.github.lucasstml.towerrogue.relic.RelicEffects;
import io.github.lucasstml.towerrogue.tools.Headless;
import io.github.lucasstml.towerrogue.tools.RunSimulator;
import io.github.lucasstml.towerrogue.ui.GameApp;
import io.github.lucasstml.towerrogue.ui.Screenshots;

/**
 * Entry point.
 * <pre>
 *   java -jar TowerRogue.jar                          # play
 *   java -jar TowerRogue.jar --verify-determinism     # headless replay check
 *   java -jar TowerRogue.jar --balance-report 20      # headless bot balance stats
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
