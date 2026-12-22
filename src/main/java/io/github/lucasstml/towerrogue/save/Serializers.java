package io.github.lucasstml.towerrogue.save;

import io.github.lucasstml.towerrogue.content.Balance;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.content.EncounterKind;
import io.github.lucasstml.towerrogue.content.Rarity;
import io.github.lucasstml.towerrogue.json.JsonArray;
import io.github.lucasstml.towerrogue.json.JsonException;
import io.github.lucasstml.towerrogue.json.JsonObject;
import io.github.lucasstml.towerrogue.meta.Profile;
import io.github.lucasstml.towerrogue.core.Stats;
import io.github.lucasstml.towerrogue.run.Blueprint;
import io.github.lucasstml.towerrogue.run.LoadoutCard;
import io.github.lucasstml.towerrogue.run.Snapshot;
import io.github.lucasstml.towerrogue.run.RewardOption;
import io.github.lucasstml.towerrogue.run.RunMapGenerator;
import io.github.lucasstml.towerrogue.run.RunPhase;
import io.github.lucasstml.towerrogue.run.RunState;
import io.github.lucasstml.towerrogue.run.ShopStock;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Hand-written JSON mapping for saves. Explicit mapping (instead of reflection) keeps the
 * file format stable and readable, and makes version migrations a matter of reading
 * {@code version} and branching.
 */
final class Serializers {
    static final int RUN_VERSION = 5;
    static final int PROFILE_VERSION = 4;

    /** Floors per act of every map saved before version 3. */
    private static final int CLASSIC_FLOORS = 7;

    private Serializers() {
    }

    // ================================================================== run

    static JsonObject writeRun(RunState r) {
        JsonObject o = new JsonObject()
                .put("version", RUN_VERSION)
                .put("seed", r.seed)
                .put("difficulty", r.difficulty)
                .put("character", r.character)
                .put("mastery", r.mastery)
                .put("finalAct", r.finalAct)
                .put("biomes", strings(r.biomes))
                .put("omen", r.omen)
                .put("powers", strings(r.powers))
                .put("powerPool", strings(r.powerPool))
                .put("rerolls", r.rerolls)
                .put("earned", strings(r.earned))
                .put("counters", stats(r.stats))
                .put("lastBattle", stats(r.lastBattle))
                .put("act", r.act)
                .put("mapStyle", r.mapStyle)
                .put("mapFloors", r.mapFloors)
                .put("actLeaks", r.actLeaks)
                .put("currentNode", r.currentNode)
                .put("visited", ints(r.visited))
                .put("hp", r.hp)
                .put("maxHp", r.maxHp)
                .put("gold", r.gold)
                .put("phase", r.phase.name())
                .put("rng", new JsonObject()
                        .put("rewards", r.rewardRng.getState())
                        .put("shop", r.shopRng.getState())
                        .put("events", r.eventRng.getState())
                        .put("loadout", r.loadoutRng.getState()))
                .put("rarePity", r.rarePity)
                .put("forgeUses", r.forgeUses)
                .put("battleCounter", r.battleCounter)
                .put("battlesBanked", r.battlesBanked)
                .put("towerXp", longs(r.towerXp))
                .put("towerPool", strings(r.towerPool))
                .put("relicPool", strings(r.relicPool))
                .put("relics", strings(r.relics))
                .put("seenEvents", strings(r.seenEvents))
                .put("battleKind", r.battleKind.name())
                .put("lastGoldReward", r.lastGoldReward)
                .put("eventId", r.eventId)
                .put("eventResolved", r.eventResolved)
                .put("eventBattlePending", r.eventBattlePending)
                .put("eventGame", r.eventGame)
                .put("eventLog", strings(r.eventLog))
                .put("pathUnlocks", strings(r.pathUnlocks))
                .put("route", strings(r.route))
                .put("doors", strings(r.doors))
                .put("keys", strings(r.keys))
                .put("gatekeeperNode", r.gatekeeperNode)
                .put("lockedDoorNode", r.lockedDoorNode)
                .put("ending", r.ending);
        JsonObject perks = new JsonObject();
        r.perks.forEach(perks::put);
        o.put("perks", perks);

        JsonArray bps = new JsonArray();
        for (Blueprint b : r.blueprints) bps.add(new JsonObject().put("id", b.towerId).put("tier", b.tier));
        o.put("blueprints", bps);

        JsonArray loadout = new JsonArray();
        for (LoadoutCard c : r.loadout) {
            loadout.add(new JsonObject().put("kind", c.kind.name()).put("id", c.id).put("rarity", c.rarity.name()).put("rerolled", c.rerolled));
        }
        o.put("loadout", loadout);
        o.put("timeline", timeline(r.timeline));

        JsonArray rewards = new JsonArray();
        for (RewardOption ro : r.rewards) {
            rewards.add(new JsonObject().put("kind", ro.kind.name()).put("id", ro.id).put("amount", ro.amount)
                    .put("group", ro.group).put("rarity", ro.rarity.name()).put("taken", ro.taken));
        }
        o.put("rewards", rewards);

        if (r.shop != null) {
            JsonArray items = new JsonArray();
            for (ShopStock.Item it : r.shop.items) {
                items.add(new JsonObject().put("kind", it.kind.name()).put("id", it.id).put("price", it.price).put("sold", it.sold));
            }
            o.put("shop", new JsonObject().put("items", items).put("forgePrice", r.shop.forgePrice)
                    .put("healPrice", r.shop.healPrice).put("forgeUsed", r.shop.forgeUsed).put("healUsed", r.shop.healUsed));
        }
        o.put("stats", new JsonObject().put("floorsCleared", r.floorsCleared).put("kills", r.kills)
                .put("elitesKilled", r.elitesKilled).put("bossesKilled", r.bossesKilled)
                .put("leaks", r.leaks).put("damage", r.damage));
        return o;
    }

    static RunState readRun(JsonObject o, Content content) {
        int version = o.getInt("version", 0);
        // Version 1 runs predate heroes, biomes and powers; the defaults below continue them as before.
        // Before version 3 every map used the classic layout, whose node ids the save refers to.
        if (version < 1 || version > RUN_VERSION) throw new JsonException("unsupported run save version " + version);
        RunState r = new RunState(o.getLong("seed"));
        // Version 5 replaced the 15 Ascension levels with 4 difficulty levels.
        r.difficulty = version >= 5 ? o.getInt("difficulty", 0) : Balance.difficultyOfAscension(o.getInt("ascension", 0));
        r.act = o.getInt("act");
        r.mapStyle = o.getInt("mapStyle", RunMapGenerator.STYLE_CLASSIC);
        r.mapFloors = o.getInt("mapFloors", CLASSIC_FLOORS);
        r.actLeaks = o.getInt("actLeaks", 0);
        r.character = o.getString("character", "warden");
        content.character(r.character);
        r.mastery = o.getInt("mastery", 0);
        r.finalAct = o.getInt("finalAct", 3);
        r.biomes.addAll(o.optArray("biomes").strings());
        for (int a = r.biomes.size() + 1; a <= content.actCount(); a++) r.biomes.add(content.act(a).id());
        for (String b : r.biomes) content.biome(b);
        r.omen = o.getString("omen", null);
        if (r.omen != null) content.omen(r.omen);
        for (String p : o.optArray("powers").strings()) {
            content.power(p);
            r.powers.add(p);
        }
        for (String id : o.optArray("powerPool").strings()) if (content.hasPower(id)) r.powerPool.add(id);
        r.rerolls = o.getInt("rerolls", 0);
        r.earned.addAll(o.optArray("earned").strings());
        readStats(o.optObject("counters"), r.stats);
        readStats(o.optObject("lastBattle"), r.lastBattle);
        for (JsonObject c : o.optArray("loadout").objects()) {
            LoadoutCard card = new LoadoutCard(LoadoutCard.Kind.valueOf(c.getString("kind")), c.getString("id"),
                    Rarity.valueOf(c.getString("rarity")));
            requireItem(content, card.kind.name(), card.id);
            card.rerolled = c.getInt("rerolled", 0);
            r.loadout.add(card);
        }
        r.timeline.addAll(readTimeline(o.optArray("timeline")));
        r.currentNode = o.getInt("currentNode");
        r.visited.addAll(o.getArray("visited").ints());
        r.hp = o.getInt("hp");
        r.maxHp = o.getInt("maxHp");
        r.gold = o.getInt("gold");
        r.phase = RunPhase.valueOf(o.getString("phase"));
        JsonObject rng = o.getObject("rng");
        r.rewardRng.setState(rng.getLong("rewards"));
        r.shopRng.setState(rng.getLong("shop"));
        r.eventRng.setState(rng.getLong("events"));
        if (rng.has("loadout")) r.loadoutRng.setState(rng.getLong("loadout"));
        r.rarePity = o.getDouble("rarePity", 0);
        r.forgeUses = o.getInt("forgeUses", 0);
        r.battleCounter = o.getInt("battleCounter", 0);
        r.battlesBanked = o.getInt("battlesBanked", r.battleCounter);
        readLongs(o.optObject("towerXp"), r.towerXp);
        for (String id : o.getArray("towerPool").strings()) if (content.hasTower(id)) r.towerPool.add(id);
        for (String id : o.getArray("relicPool").strings()) if (content.hasRelic(id)) r.relicPool.add(id);
        for (String id : o.getArray("relics").strings()) {
            content.relic(id);
            r.relics.add(id);
        }
        r.seenEvents.addAll(o.optArray("seenEvents").strings());
        r.battleKind = EncounterKind.valueOf(o.getString("battleKind", "NORMAL"));
        r.lastGoldReward = o.getInt("lastGoldReward", 0);
        r.eventId = o.getString("eventId", null);
        if (r.eventId != null) content.event(r.eventId);
        r.eventResolved = o.getBool("eventResolved", false);
        r.eventBattlePending = o.getBool("eventBattlePending", false);
        r.eventGame = o.getString("eventGame", null);
        r.eventLog.addAll(o.optArray("eventLog").strings());
        // Version 4 added the route beyond act 4; older runs have none and keep their act count.
        r.pathUnlocks.addAll(o.optArray("pathUnlocks").strings());
        for (String d : o.optArray("route").strings()) {
            content.paths().door(d);
            r.route.add(d);
        }
        for (String d : o.optArray("doors").strings()) {
            content.paths().door(d);
            r.doors.add(d);
        }
        r.keys.addAll(o.optArray("keys").strings());
        r.gatekeeperNode = o.getInt("gatekeeperNode", -1);
        r.lockedDoorNode = o.getInt("lockedDoorNode", -1);
        r.ending = o.getString("ending", null);
        JsonObject perks = o.optObject("perks");
        for (String k : perks.keys()) if (content.hasPerk(k)) r.perks.put(k, perks.getInt(k));

        for (JsonObject b : o.getArray("blueprints").objects()) {
            String id = b.getString("id");
            content.tower(id);
            r.blueprints.add(new Blueprint(id, b.getInt("tier")));
        }
        for (JsonObject ro : o.optArray("rewards").objects()) {
            RewardOption opt = new RewardOption(RewardOption.Kind.valueOf(ro.getString("kind")), ro.getString("id"),
                    ro.getInt("amount"), ro.getInt("group"), Rarity.valueOf(ro.getString("rarity")));
            requireItem(content, opt.kind.name(), opt.id);
            opt.taken = ro.getBool("taken", false);
            r.rewards.add(opt);
        }
        if (o.has("shop")) {
            JsonObject s = o.getObject("shop");
            ShopStock shop = new ShopStock();
            for (JsonObject it : s.getArray("items").objects()) {
                ShopStock.Item item = new ShopStock.Item(ShopStock.Kind.valueOf(it.getString("kind")), it.getString("id"),
                        it.getInt("price"));
                requireItem(content, item.kind.name(), item.id);
                item.sold = it.getBool("sold", false);
                shop.items.add(item);
            }
            shop.forgePrice = s.getInt("forgePrice");
            shop.healPrice = s.getInt("healPrice");
            shop.forgeUsed = s.getBool("forgeUsed", false);
            shop.healUsed = s.getBool("healUsed", false);
            r.shop = shop;
        }
        JsonObject st = o.optObject("stats");
        r.floorsCleared = st.getInt("floorsCleared", 0);
        r.kills = st.getInt("kills", 0);
        r.elitesKilled = st.getInt("elitesKilled", 0);
        r.bossesKilled = st.getInt("bossesKilled", 0);
        r.leaks = st.getInt("leaks", 0);
        r.damage = st.getLong("damage", 0);
        if (r.timeline.isEmpty() && r.phase != RunPhase.LOADOUT) {
            r.timeline.add(new Snapshot(r.act, 0, "Start", r.hp, r.maxHp, r.gold, r.kills, r.damage, r.leaks,
                    r.relics.size(), r.blueprints.size(), r.stats.get("seconds")));
        }
        return r;
    }

    /** Throws if a saved card, reward or shop item no longer exists, so the save is set aside instead of crashing later. */
    private static void requireItem(Content content, String kind, String id) {
        switch (kind) {
            case "TOWER", "NEW_TOWER", "UPGRADE_TOWER" -> content.tower(id);
            case "RELIC" -> content.relic(id);
            case "POWER" -> content.power(id);
            default -> { }
        }
    }

    // ================================================================== profile

    /** A deep copy of a profile, through the save format. */
    public static Profile copyProfile(Profile p) {
        return readProfile(writeProfile(p));
    }

    static JsonObject writeProfile(Profile p) {
        JsonObject perks = new JsonObject();
        p.perks.forEach(perks::put);
        JsonObject mastery = new JsonObject();
        p.mastery.forEach(mastery::put);
        JsonObject skins = new JsonObject();
        p.skins.forEach(skins::put);
        JsonArray history = new JsonArray();
        for (Profile.HistoryEntry h : p.history) {
            history.add(new JsonObject().put("seed", h.seed()).put("difficulty", h.difficulty()).put("won", h.won())
                    .put("act", h.act()).put("floors", h.floors()).put("essence", h.essence()).put("date", h.date()).put("character", h.character())
                    .put("kills", h.kills()).put("damage", h.damage()).put("seconds", h.seconds()));
            JsonObject last = history.getObject(history.size() - 1);
            if (h.dev()) last.put("dev", true);
            Profile.RunDetail d = h.detail();
            if (d != null) {
                last.put("detail", new JsonObject().put("relics", strings(d.relics())).put("towers", strings(d.towers()))
                        .put("powers", strings(d.powers())).put("biomes", strings(d.biomes())).put("finalAct", d.finalAct())
                        .put("ending", d.ending()).put("leaks", d.leaks()).put("bosses", d.bosses())
                        .put("timeline", timeline(d.timeline())));
            }
        }
        return new JsonObject()
                .put("version", PROFILE_VERSION)
                .put("essence", p.essence)
                .put("totalEssence", p.totalEssence)
                .put("unlocked", strings(p.unlocked))
                .put("perks", perks)
                .put("mastery", mastery)
                .put("towerXp", longs(p.towerXp))
                .put("skins", skins)
                .put("achievements", strings(p.achievements))
                .put("counters", stats(p.stats))
                .put("lastCharacter", p.lastCharacter)
                .put("name", p.name)
                .put("maxDifficulty", p.maxDifficulty)
                .put("runs", p.runs)
                .put("wins", p.wins)
                .put("bestFloor", p.bestFloor)
                .put("totalKills", p.totalKills)
                .put("bossesKilled", p.bossesKilled)
                .put("history", history);
    }

    static Profile readProfile(JsonObject o) {
        Profile p = new Profile();
        p.essence = o.getInt("essence", 0);
        p.totalEssence = o.getInt("totalEssence", 0);
        p.unlocked.addAll(o.optArray("unlocked").strings());
        JsonObject perks = o.optObject("perks");
        for (String k : perks.keys()) p.perks.put(k, perks.getInt(k));
        JsonObject mastery = o.optObject("mastery");
        for (String k : mastery.keys()) p.mastery.put(k, mastery.getInt(k));
        readLongs(o.optObject("towerXp"), p.towerXp);
        JsonObject skins = o.optObject("skins");
        for (String k : skins.keys()) p.skins.put(k, skins.getInt(k));
        p.achievements.addAll(o.optArray("achievements").strings());
        readStats(o.optObject("counters"), p.stats);
        p.lastCharacter = o.getString("lastCharacter", "warden");
        int version = o.getInt("version", 1);
        p.name = o.getString("name", "");
        // Version 4 replaced the 15 Ascension levels with 4 difficulty levels: winning Ascension n opened n + 1,
        // so the highest level won maps to a difficulty and the one above it opens.
        p.maxDifficulty = version >= 4 ? o.getInt("maxDifficulty", 0)
                : o.getInt("maxAscension", 0) <= 0 ? 0 : Math.min(3, Balance.difficultyOfAscension(o.getInt("maxAscension", 0) - 1) + 1);
        p.runs = o.getInt("runs", 0);
        p.wins = o.getInt("wins", 0);
        p.bestFloor = o.getInt("bestFloor", 0);
        p.totalKills = o.getInt("totalKills", 0);
        p.bossesKilled = o.getInt("bossesKilled", 0);
        if (version < 2) seedCounters(p);
        if (version < 4) fromAscension(p);
        for (JsonObject h : o.optArray("history").objects()) {
            int level = h.has("difficulty") ? h.getInt("difficulty") : Balance.difficultyOfAscension(h.getInt("ascension", 0));
            Profile.RunDetail detail = null;
            if (h.has("detail")) {
                JsonObject d = h.getObject("detail");
                detail = new Profile.RunDetail(List.copyOf(d.optArray("relics").strings()), List.copyOf(d.optArray("towers").strings()),
                        List.copyOf(d.optArray("powers").strings()), List.copyOf(d.optArray("biomes").strings()),
                        readTimeline(d.optArray("timeline")), d.getInt("finalAct", 3), d.getString("ending", ""),
                        d.getLong("leaks", 0), d.getLong("bosses", 0));
            }
            p.history.add(new Profile.HistoryEntry(h.getString("seed"), level, h.getBool("won", false),
                    h.getInt("act"), h.getInt("floors"), h.getInt("essence"), h.getString("date", ""),
                    h.getString("character", "warden"), h.getLong("kills", 0), h.getLong("damage", 0), h.getLong("seconds", 0),
                    h.getBool("dev", false), detail));
        }
        return p;
    }

    /** Version 1 profiles had no named counters and only one (nameless) hero: the Warden. */
    private static void seedCounters(Profile p) {
        Stats s = p.stats;
        s.set("runs", p.runs);
        s.set("runs.warden", p.runs);
        s.set("wins", p.wins);
        s.set("wins.warden", p.wins);
        s.set("wins.act3", p.wins);
        s.set("defeats", Math.max(0, p.runs - p.wins));
        s.set("kills", p.totalKills);
        s.set("kills.boss", p.bossesKilled);
        s.max("floors", p.bestFloor);
    }

    /** Ascension counters and achievements of version 3 profiles, as difficulty levels. */
    private static void fromAscension(Profile p) {
        Stats s = p.stats;
        for (var e : s.withPrefix("max.ascension.won").entrySet()) {
            s.max("difficulty.won" + e.getKey(), Balance.difficultyOfAscension((int) (long) e.getValue()));
        }
        // The Ascension achievements are gone; what they unlocked stays unlocked.
        p.achievements.removeIf(a -> a.startsWith("ascension_"));
        if (p.maxDifficulty >= 2) p.achievements.add("win_hard");
        if (p.maxDifficulty >= 3) p.achievements.add("win_cursed");
    }

    static JsonArray timeline(List<Snapshot> points) {
        JsonArray timeline = new JsonArray();
        for (Snapshot s : points) {
            timeline.add(new JsonObject().put("act", s.act()).put("floor", s.floor()).put("label", s.label())
                    .put("hp", s.hp()).put("maxHp", s.maxHp()).put("gold", s.gold()).put("kills", s.kills())
                    .put("damage", s.damage()).put("leaks", s.leaks()).put("relics", s.relics())
                    .put("towers", s.towers()).put("seconds", s.seconds()));
        }
        return timeline;
    }

    static List<Snapshot> readTimeline(JsonArray a) {
        List<Snapshot> out = new ArrayList<>();
        for (JsonObject s : a.objects()) {
            out.add(new Snapshot(s.getInt("act"), s.getInt("floor"), s.getString("label"), s.getInt("hp"),
                    s.getInt("maxHp"), s.getInt("gold"), s.getLong("kills"), s.getLong("damage"), s.getLong("leaks"),
                    s.getInt("relics"), s.getInt("towers"), s.getLong("seconds")));
        }
        return out;
    }

    private static JsonObject longs(Map<String, Long> values) {
        JsonObject o = new JsonObject();
        values.forEach(o::put);
        return o;
    }

    private static void readLongs(JsonObject o, Map<String, Long> into) {
        for (String k : o.keys()) into.put(k, o.getLong(k));
    }

    private static JsonObject stats(Stats s) {
        JsonObject o = new JsonObject();
        s.view().forEach(o::put);
        return o;
    }

    private static void readStats(JsonObject o, Stats into) {
        for (String k : o.keys()) into.set(k, o.getLong(k));
    }

    private static JsonArray strings(Collection<String> values) {
        JsonArray a = new JsonArray();
        for (String s : values) a.add(s);
        return a;
    }

    private static JsonArray ints(Collection<Integer> values) {
        JsonArray a = new JsonArray();
        for (int v : values) a.add((long) v);
        return a;
    }
}
