package io.github.lucasstml.towerrogue.tools;

import io.github.lucasstml.towerrogue.battle.Battle;
import io.github.lucasstml.towerrogue.content.CharacterDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.NodeType;
import io.github.lucasstml.towerrogue.core.Rng;
import io.github.lucasstml.towerrogue.core.Stats;
import io.github.lucasstml.towerrogue.meta.Achievements;
import io.github.lucasstml.towerrogue.meta.MetaProgression;
import io.github.lucasstml.towerrogue.meta.Profile;
import io.github.lucasstml.towerrogue.meta.Reachability;
import io.github.lucasstml.towerrogue.meta.TowerMastery;
import io.github.lucasstml.towerrogue.run.RewardOption;
import io.github.lucasstml.towerrogue.run.RunController;
import io.github.lucasstml.towerrogue.run.RunMap;
import io.github.lucasstml.towerrogue.run.RunMapGenerator;
import io.github.lucasstml.towerrogue.run.RunPhase;
import io.github.lucasstml.towerrogue.run.RunState;
import io.github.lucasstml.towerrogue.save.SaveManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Plays whole runs with bots ({@code --simulate-runs n [character|all] [unlock-all]}): exercises
 * loadouts, events, shops, bosses, saves and achievements without a window.
 *
 * <p>Options as system properties: {@code -Dsim.acts=3} caps the run length, {@code -Dsim.difficulty=n}
 * fixes the difficulty level (default 0; "climb" lets each hero climb as it wins) and
 * {@code -Dsim.mastery=n} gives every hero that mastery level. {@code -Dsim.towers=true} prints tower XP per run.
 */
public final class RunSimulator {
    private RunSimulator() {
    }

    public static int simulate(Content content, int n, String who, boolean unlockAll) throws Exception {
        Path tmp = Files.createTempDirectory("towerrogue-sim");
        SaveManager saves = new SaveManager(content, tmp);
        Stats deaths = new Stats();
        int acts = Integer.getInteger("sim.acts", 5), mastery = Integer.getInteger("sim.mastery", 0);
        String difficulty = System.getProperty("sim.difficulty", "0");
        System.out.println("hero              win  past act 1/2/3/4        floors  minutes  essence  forms  achievements");
        for (CharacterDef hero : content.characters()) {
            if (!who.equals("all") && !who.equals(hero.id())) continue;
            Profile p = new Profile();
            p.unlocked.add(hero.id());
            if (unlockAll) unlockEverything(content, p);
            if (mastery > 0) p.mastery.put(hero.id(), Math.min(mastery, hero.mastery().size()));
            int wins = 0, forms = 0;
            int[] cleared = new int[6];
            double floors = 0, minutes = 0, essence = 0;
            for (int i = 0; i < n; i++) {
                if (acts < 5) p.unlocked.remove("act5");
                if (acts < 4) p.unlocked.remove("act4");
                if (!difficulty.equals("climb")) p.maxDifficulty = Integer.parseInt(difficulty);
                RunState s = play(content, p, Rng.deriveSeed(i, "sim:" + hero.id()), hero.id(), saves);
                if (Boolean.getBoolean("sim.towers")) printMastery(p, s, i + 1);
                if (s.phase == RunPhase.VICTORY) wins++;
                else deaths.add("act " + s.act + " " + s.battleKind, 1);
                for (int a = 1; a <= 5; a++) if (s.stats.get("boss.act" + a) > 0) cleared[a]++;
                if (s.ending != null) deaths.add("ending " + s.ending, 1);
                floors += s.floorsCleared;
                minutes += s.stats.get("seconds") / 60.0;
                essence += MetaProgression.essenceFor(content.balance(), s);
                forms += (int) s.stats.get("boss.transformed");
            }
            System.out.printf(Locale.ROOT, "%-16s %3.0f%%  %3.0f%% %3.0f%% %3.0f%% %3.0f%%  %12.1f  %7.1f  %7.0f  %5.1f  %d/%d%n",
                    hero.id(), 100.0 * wins / n, 100.0 * cleared[1] / n, 100.0 * cleared[2] / n, 100.0 * cleared[3] / n,
                    100.0 * cleared[4] / n, floors / n, minutes / n, essence / n, forms / (double) n,
                    p.achievements.size(), content.achievements().size());
        }
        System.out.println("deaths: " + deaths.view());
        return 0;
    }

    /** Tower XP of a run and how far its regulars (standing in most waves) have come in the profile. */
    private static void printMastery(Profile p, RunState s, int runNo) {
        StringBuilder b = new StringBuilder();
        long waves = s.stats.get("waves.cleared");
        s.towerXp.forEach((id, xp) -> {
            boolean regular = s.stats.get("waves.tower." + id) >= waves * 0.5;
            b.append(regular ? "  *" : "  ").append(id).append(" +").append(xp).append(" lv").append(TowerMastery.level(p, id));
        });
        System.out.println("  run " + runNo + " act " + s.act + ", " + waves + " waves:" + b);
    }

    /** {@code --check-progression}: unlock reachability and the guarantees of the map generator. */
    public static int checkProgression(Content content) {
        List<String> problems = new ArrayList<>(Reachability.problems(content));
        int maps = 0;
        Map<String, Integer> layouts = new TreeMap<>();
        for (int floors = 5; floors <= 10; floors++) {
            for (int i = 0; i < 2000; i++) {
                for (int style = RunMapGenerator.STYLE_CLASSIC; style <= RunMapGenerator.STYLE_LAYOUTS; style++) {
                    RunMap m = RunMapGenerator.generate(Rng.derive(i, "check:" + floors), floors, style);
                    String bad = mapProblem(m);
                    if (bad != null) problems.add("map seed " + i + " floors " + floors + " (" + m.title() + "): " + bad);
                    layouts.merge(m.title(), 1, Integer::sum);
                    maps++;
                }
            }
        }
        System.out.println("maps checked: " + maps + " " + layouts);
        for (String p : problems) System.out.println("PROBLEM " + p);
        System.out.println(problems.isEmpty() ? "RESULT: everything can be unlocked, every map is valid"
                : "RESULT: " + problems.size() + " problem(s)");
        return problems.isEmpty() ? 0 : 1;
    }

    private static String mapProblem(RunMap m) {
        Set<Integer> reached = new HashSet<>();
        Deque<RunMap.Node> open = new ArrayDeque<>();
        int starts = 0, shops = 0;
        for (RunMap.Node n : m.nodes()) {
            if (n.floor == 0) {
                starts++;
                open.add(n);
                reached.add(n.id);
            }
            if (n.type == null) return "node without a type";
            if (n.type == NodeType.SHOP) shops++;
            if (n.type != NodeType.BOSS && n.next.isEmpty()) return "dead end at node " + n.id;
            for (int a : n.next) {
                if (m.node(a).floor != n.floor + 1) return "edge skips a floor";
                for (RunMap.Node o : m.nodes()) {
                    if (o.floor != n.floor || o.col <= n.col || m.node(a).type == NodeType.BOSS) continue;
                    for (int b : o.next) if (m.node(b).col < m.node(a).col) return "crossing edges";
                }
            }
        }
        while (!open.isEmpty()) for (int id : open.poll().next) if (reached.add(id)) open.add(m.node(id));
        if (starts < 2) return "only one start";
        if (reached.size() != m.nodes().size()) return "unreachable nodes";
        return shops == 0 ? "no shop" : null;
    }

    static void unlockEverything(Content c, Profile p) {
        c.towers().forEach(t -> p.unlocked.add(t.id()));
        c.relics().forEach(t -> p.unlocked.add(t.id()));
        c.powers().forEach(t -> p.unlocked.add(t.id()));
        c.characters().forEach(t -> p.unlocked.add(t.id()));
        c.acts().forEach(t -> p.unlocked.add(t.id()));
        p.unlocked.add("act4");
        p.unlocked.add("act5");
        p.unlocked.addAll(c.paths().unlocks());
    }

    /** Plays one run to the end, saving and reloading at every step to prove saves are complete. */
    static RunState play(Content content, Profile p, long seed, String hero, SaveManager saves) throws Exception {
        RunController run = new RunController(content, MetaProgression.startRun(content, p, seed, p.maxDifficulty, hero));
        Rng rng = Rng.derive(seed, "bot");
        for (int guard = 0; guard < 400 && !run.state().phase.finished(); guard++) {
            saves.saveRun(run.state());
            RunState back = saves.loadRun();
            if (back == null) throw new IllegalStateException("run save did not load (seed " + seed + ")");
            Path file = saves.directory().resolve("run.json");
            String before = Files.readString(file);
            saves.saveRun(back);
            if (!before.equals(Files.readString(file))) throw new IllegalStateException("run save changed on reload (seed " + seed + ")");
            run = new RunController(content, back);
            step(content, run, rng);
            TowerMastery.bank(content, p, run.state());
            if (!run.state().phase.finished()) Achievements.check(content, p, run.state(), false);
        }
        MetaProgression.recordRun(content, p, run.state());
        Achievements.check(content, p, run.state(), true);
        saves.saveProfile(p);
        saves.loadProfile();
        return run.state();
    }

    private static void step(Content content, RunController run, Rng rng) {
        RunState s = run.state();
        switch (s.phase) {
            case LOADOUT -> {
                if (s.rerolls > 0 && rng.chance(0.7)) run.rerollLoadout(rng.nextInt(s.loadout.size()));
                else run.acceptLoadout();
            }
            case MAP -> {
                List<RunMap.Node> next = run.reachableNodes();
                run.chooseNode(rng.pick(io.github.lucasstml.towerrogue.run.Paths.towardSecrets(run, next)).id);
            }
            case BATTLE -> {
                Battle b = new Battle(content, run.battleConfig());
                Headless.run(b, new AutoPlayer(b), null);
                run.finishBattle(b.result());
            }
            case REWARD -> {
                for (int i = 0; i < s.rewards.size(); i++) {
                    RewardOption o = s.rewards.get(i);
                    if (!run.groupResolved(o.group)) run.takeReward(i);
                }
                run.continueFromRewards();
            }
            case SHOP -> {
                for (int i = 0; i < s.shop.items.size(); i++) run.buyItem(i);
                run.leaveShop();
            }
            case REST -> {
                if (s.hp < s.maxHp * 0.7 || s.upgradeableBlueprints().isEmpty()) run.rest();
                else run.restForge(rng.pick(s.upgradeableBlueprints()).towerId);
            }
            case EVENT -> {
                if (s.eventGame != null) { // a blackjack hand: textbook play, then the payout
                    var hand = io.github.lucasstml.towerrogue.run.Blackjack.parse(s.eventGame);
                    run.playEvent(hand.over() ? "settle" : String.valueOf(hand.advice()));
                } else if (s.eventResolved) run.continueEvent();
                else {
                    var choices = run.currentEvent().choices();
                    int c = rng.nextInt(choices.size());
                    if (!run.choiceAvailable(choices.get(c))) c = choices.size() - 1;
                    run.chooseEvent(c);
                }
            }
            case CROSSROADS -> { // the bot takes a random open door, so simulations cover the paths
                List<String> open = run.openDoors();
                run.chooseDoor(open.isEmpty() ? io.github.lucasstml.towerrogue.run.Paths.LEAVE : rng.pick(open));
            }
            default -> { }
        }
    }
}
