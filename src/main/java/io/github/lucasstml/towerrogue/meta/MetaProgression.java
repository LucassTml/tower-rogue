package io.github.lucasstml.towerrogue.meta;

import io.github.lucasstml.towerrogue.content.ActDef;
import io.github.lucasstml.towerrogue.content.Balance;
import io.github.lucasstml.towerrogue.content.CharacterDef;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.PerkDef;
import io.github.lucasstml.towerrogue.content.PowerDef;
import io.github.lucasstml.towerrogue.content.RelicDef;
import io.github.lucasstml.towerrogue.content.TowerDef;
import io.github.lucasstml.towerrogue.core.SeedCodec;
import io.github.lucasstml.towerrogue.run.Paths;
import io.github.lucasstml.towerrogue.run.RunController;
import io.github.lucasstml.towerrogue.run.RunPhase;
import io.github.lucasstml.towerrogue.run.RunSetup;
import io.github.lucasstml.towerrogue.run.RunState;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Between-run progression: Essence earned per run, unlocks, perks and difficulty levels.
 * Only this class reads the profile when a run starts, and a run keeps a snapshot of what
 * it needs, so meta code never leaks into run logic.
 */
public final class MetaProgression {
    private MetaProgression() {
    }

    public static boolean isUnlocked(Profile p, TowerDef t) {
        return !t.locked() || p.unlocked.contains(t.id());
    }

    public static boolean isUnlocked(Profile p, RelicDef r) {
        return !r.locked() || p.unlocked.contains(r.id());
    }

    public static boolean isUnlocked(Profile p, PowerDef d) {
        return !d.locked() || p.unlocked.contains(d.id());
    }

    public static boolean isUnlocked(Profile p, CharacterDef c) {
        return !c.locked() || p.unlocked.contains(c.id());
    }

    public static boolean isUnlocked(Profile p, ActDef biome) {
        return !biome.locked() || p.unlocked.contains(biome.id());
    }

    /** How deep a run goes: act 3 at first, act 4 once unlocked. Acts 5 and 6 are only reached through doors (run/Paths). */
    public static int finalAct(Content content, Profile p) {
        return Math.min(p.unlocked.contains("act4") ? 4 : 3, content.actCount());
    }

    public static RunState startRun(Content content, Profile profile, long seed, int difficulty, String character) {
        List<String> towers = new ArrayList<>(), relics = new ArrayList<>(), powers = new ArrayList<>(), biomes = new ArrayList<>();
        for (TowerDef t : content.towers()) if (isUnlocked(profile, t)) towers.add(t.id());
        for (RelicDef r : content.relics()) if (isUnlocked(profile, r)) relics.add(r.id());
        for (PowerDef d : content.powers()) if (isUnlocked(profile, d)) powers.add(d.id());
        for (ActDef a : content.acts()) if (isUnlocked(profile, a)) biomes.add(a.id());
        int asc = Math.max(0, Math.min(difficulty, Math.min(profile.maxDifficulty, content.balance().maxDifficulty())));
        String hero = isUnlocked(profile, content.character(character)) ? character : content.characters().iterator().next().id();
        profile.lastCharacter = hero;
        return RunController.create(content, new RunSetup(seed, asc, hero, profile.masteryLevel(hero),
                finalAct(content, profile), towers, relics, powers, biomes, profile.perks, Paths.unlocksOf(content, profile.unlocked)));
    }

    /** Essence price of the hero's next mastery level, or -1 when maxed. */
    public static int masteryCost(CharacterDef c, Profile p) {
        int lvl = p.masteryLevel(c.id());
        return lvl >= c.mastery().size() ? -1 : c.mastery().get(lvl).cost();
    }

    public static boolean buyMastery(CharacterDef c, Profile p) {
        int cost = masteryCost(c, p);
        if (cost < 0 || p.essence < cost || !isUnlocked(p, c)) return false;
        p.essence -= cost;
        p.mastery.put(c.id(), p.masteryLevel(c.id()) + 1);
        return true;
    }

    public static int essenceFor(Balance b, RunState run) {
        boolean won = run.phase == RunPhase.VICTORY;
        double base = run.floorsCleared * b.essencePerFloor
                + run.elitesKilled * b.essencePerElite
                + run.bossesKilled * b.essencePerBoss
                + (won ? b.essenceWin : 0);
        return (int) Math.round(base * (1 + b.level(run.difficulty).essence()));
    }

    /** Records a finished run into the profile and returns the essence earned. */
    public static int recordRun(Content content, Profile p, RunState run) {
        Balance b = content.balance();
        int essence = essenceFor(b, run);
        boolean won = run.phase == RunPhase.VICTORY;
        p.essence += essence;
        p.totalEssence += essence;
        p.runs++;
        if (won) p.wins++;
        p.bestFloor = Math.max(p.bestFloor, run.floorsCleared);
        p.totalKills += run.kills;
        p.bossesKilled += run.bossesKilled;
        if (won && run.difficulty >= p.maxDifficulty && p.maxDifficulty < b.maxDifficulty()) p.maxDifficulty++;
        List<String> towers = new ArrayList<>();
        for (var bp : run.blueprints) towers.add(bp.towerId);
        Profile.RunDetail detail = new Profile.RunDetail(List.copyOf(run.relics), towers, List.copyOf(run.powers),
                List.copyOf(run.biomes), List.copyOf(run.timeline), run.finalAct, run.ending == null ? "" : run.ending,
                run.leaks, run.bossesKilled);
        p.history.add(0, new Profile.HistoryEntry(SeedCodec.encode(run.seed), run.difficulty, won, run.act,
                run.floorsCleared, essence, LocalDate.now().toString(), run.character, run.kills, run.damage, run.stats.get("seconds"),
                run.stats.get("dev") > 0, detail));
        p.stats.merge(run.stats);
        Achievements.addRunTotals(run, p.stats);
        while (p.history.size() > Profile.HISTORY_SIZE) p.history.remove(p.history.size() - 1);
        return essence;
    }

    public static int perkCost(PerkDef perk, Profile p) {
        int lvl = p.perkLevel(perk.id());
        return lvl >= perk.maxLevel() ? -1 : perk.costs().get(lvl);
    }

    public static boolean buyPerk(PerkDef perk, Profile p) {
        int cost = perkCost(perk, p);
        if (cost < 0 || p.essence < cost) return false;
        p.essence -= cost;
        p.perks.put(perk.id(), p.perkLevel(perk.id()) + 1);
        return true;
    }

    /** Buys content in the Sanctum. Anything priced 0 is an achievement reward and never for sale. */
    public static boolean unlock(Profile p, String id, int cost) {
        if (cost <= 0 || p.unlocked.contains(id) || p.essence < cost) return false;
        p.essence -= cost;
        p.unlocked.add(id);
        return true;
    }
}
