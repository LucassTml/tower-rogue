package io.github.lucasstml.towerrogue.content;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Read-only registry of every definition in the game. Built once by {@link ContentLoader}
 * and passed explicitly to the systems that need it (no global singletons), which keeps
 * the simulation testable with alternative content.
 */
public final class Content {
    private final Map<String, TowerDef> towers = new LinkedHashMap<>();
    private final Map<String, EnemyDef> enemies = new LinkedHashMap<>();
    private final Map<String, AffixDef> affixes = new LinkedHashMap<>();
    private final Map<String, RelicDef> relics = new LinkedHashMap<>();
    private final Map<String, EventDef> events = new LinkedHashMap<>();
    private final Map<String, PerkDef> perks = new LinkedHashMap<>();
    private final Map<String, CharacterDef> characters = new LinkedHashMap<>();
    private final Map<String, PowerDef> powers = new LinkedHashMap<>();
    private final Map<String, RelicSetDef> sets = new LinkedHashMap<>();
    private final Map<String, OmenDef> omens = new LinkedHashMap<>();
    private final Map<String, AchievementDef> achievements = new LinkedHashMap<>();
    /** Every biome; several may share an act number, and a run picks one of them per act. */
    private final List<ActDef> acts = new ArrayList<>();
    private final List<SynergyDef> synergies = new ArrayList<>();
    private final Map<String, SkinDef> skins = new LinkedHashMap<>();
    private Balance balance;
    private PathDef paths = PathDef.NONE;

    Content(Balance balance) {
        this.balance = balance;
    }

    void addTower(TowerDef d) { putUnique(towers, d.id(), d, "tower"); }
    void addEnemy(EnemyDef d) { putUnique(enemies, d.id(), d, "enemy"); }
    void addAffix(AffixDef d) { putUnique(affixes, d.id(), d, "affix"); }
    void addRelic(RelicDef d) { putUnique(relics, d.id(), d, "relic"); }
    void addEvent(EventDef d) { putUnique(events, d.id(), d, "event"); }
    void addPerk(PerkDef d) { putUnique(perks, d.id(), d, "perk"); }
    void addCharacter(CharacterDef d) { putUnique(characters, d.id(), d, "character"); }
    void addPower(PowerDef d) { putUnique(powers, d.id(), d, "power"); }
    void addSet(RelicSetDef d) { putUnique(sets, d.id(), d, "relic set"); }
    void addOmen(OmenDef d) { putUnique(omens, d.id(), d, "omen"); }
    void addAchievement(AchievementDef d) { putUnique(achievements, d.id(), d, "achievement"); }
    void addSkins(SkinDef d) { putUnique(skins, d.tower(), d, "skins of tower"); }
    void addAct(ActDef d) { acts.add(d); }
    void addSynergy(SynergyDef d) { synergies.add(d); }
    void setPaths(PathDef p) { paths = p; }

    private static <T> void putUnique(Map<String, T> map, String id, T value, String kind) {
        if (map.putIfAbsent(id, value) != null) throw new ContentException("duplicate " + kind + " id '" + id + "'");
    }

    public Balance balance() { return balance; }

    public TowerDef tower(String id) { return require(towers, id, "tower"); }
    public EnemyDef enemy(String id) { return require(enemies, id, "enemy"); }
    public AffixDef affix(String id) { return require(affixes, id, "affix"); }
    public RelicDef relic(String id) { return require(relics, id, "relic"); }
    public EventDef event(String id) { return require(events, id, "event"); }
    public PerkDef perk(String id) { return require(perks, id, "perk"); }

    public CharacterDef character(String id) { return require(characters, id, "character"); }
    public PowerDef power(String id) { return require(powers, id, "power"); }
    public RelicSetDef set(String id) { return require(sets, id, "relic set"); }
    public OmenDef omen(String id) { return require(omens, id, "omen"); }
    public AchievementDef achievement(String id) { return require(achievements, id, "achievement"); }

    public boolean hasCharacter(String id) { return characters.containsKey(id); }
    public boolean hasPower(String id) { return powers.containsKey(id); }
    public boolean hasTower(String id) { return towers.containsKey(id); }
    public boolean hasPerk(String id) { return perks.containsKey(id); }
    public boolean hasRelic(String id) { return relics.containsKey(id); }
    public boolean hasEvent(String id) { return events.containsKey(id); }
    public boolean hasAchievement(String id) { return achievements.containsKey(id); }
    /** Doors, endings and key halves beyond act 4. */
    public PathDef paths() { return paths; }
    public boolean hasEnemy(String id) { return enemies.containsKey(id); }

    /**
     * Takes over every definition of a freshly loaded (and validated) registry: the dev panel's
     * "Reload data". Objects already built from the old definitions (a running battle) keep them.
     */
    public synchronized void adopt(Content fresh) {
        balance = fresh.balance;
        towers.clear(); towers.putAll(fresh.towers);
        enemies.clear(); enemies.putAll(fresh.enemies);
        affixes.clear(); affixes.putAll(fresh.affixes);
        relics.clear(); relics.putAll(fresh.relics);
        events.clear(); events.putAll(fresh.events);
        perks.clear(); perks.putAll(fresh.perks);
        characters.clear(); characters.putAll(fresh.characters);
        powers.clear(); powers.putAll(fresh.powers);
        sets.clear(); sets.putAll(fresh.sets);
        omens.clear(); omens.putAll(fresh.omens);
        achievements.clear(); achievements.putAll(fresh.achievements);
        acts.clear(); acts.addAll(fresh.acts);
        synergies.clear(); synergies.addAll(fresh.synergies);
        skins.clear(); skins.putAll(fresh.skins);
        paths = fresh.paths;
    }

    public Collection<TowerDef> towers() { return towers.values(); }
    public Collection<EnemyDef> enemies() { return enemies.values(); }
    public Collection<AffixDef> affixes() { return affixes.values(); }
    public Collection<RelicDef> relics() { return relics.values(); }
    public Collection<EventDef> events() { return events.values(); }
    public Collection<PerkDef> perks() { return perks.values(); }
    public List<SynergyDef> synergies() { return synergies; }
    public List<ActDef> acts() { return acts; }

    public Collection<CharacterDef> characters() { return characters.values(); }
    public Collection<PowerDef> powers() { return powers.values(); }
    public Collection<RelicSetDef> sets() { return sets.values(); }
    public Collection<OmenDef> omens() { return omens.values(); }
    public Collection<AchievementDef> achievements() { return achievements.values(); }

    public Collection<SkinDef> skins() { return skins.values(); }

    /** Skin names of a tower; generic ones when {@code skins.json} does not list it. */
    public SkinDef skins(String tower) {
        SkinDef d = skins.get(tower);
        return d != null ? d : new SkinDef(tower, List.of());
    }

    /** Every tag used by a tower, in definition order. */
    public java.util.Set<String> towerTags() {
        java.util.Set<String> out = new java.util.LinkedHashSet<>();
        for (TowerDef t : towers.values()) out.addAll(t.tags());
        return out;
    }

    /** Number of distinct acts (not biomes). */
    public int actCount() {
        int n = 0;
        for (ActDef a : acts) n = Math.max(n, a.act());
        return n;
    }

    public List<ActDef> biomes(int actNumber) {
        List<ActDef> out = new ArrayList<>();
        for (ActDef a : acts) if (a.act() == actNumber) out.add(a);
        return out;
    }

    public ActDef biome(String id) {
        for (ActDef a : acts) if (a.id().equals(id)) return a;
        throw new ContentException("unknown biome '" + id + "'");
    }

    public boolean hasBiome(String id) {
        for (ActDef a : acts) if (a.id().equals(id)) return true;
        return false;
    }

    /** Default biome of an act. */
    public ActDef act(int number) {
        for (ActDef a : acts) if (a.act() == number) return a;
        throw new ContentException("unknown act " + number);
    }

    private static <T> T require(Map<String, T> map, String id, String kind) {
        T v = map.get(id);
        if (v == null) throw new ContentException("unknown " + kind + " id '" + id + "'");
        return v;
    }
}
