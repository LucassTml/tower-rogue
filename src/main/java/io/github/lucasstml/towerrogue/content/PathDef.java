package io.github.lucasstml.towerrogue.content;

import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * The Isaac-style route beyond act 4 (data/paths.json): the doors offered at the Crossroads, the
 * endings behind them and where the two key halves of the last door hide. Run logic: run/Paths.java.
 *
 * @param doors      in display order
 * @param gatekeeper the rare elite that carries one key half
 * @param lockedDoor the event that holds the other half
 */
public record PathDef(List<Door> doors, List<Ending> endings, Secret gatekeeper, Secret lockedDoor) {

    /**
     * @param act      act number behind the door; it is offered when the boss of act - 1 falls
     * @param requires profile unlock that makes the door appear (an achievement's "unlocks")
     * @param keys     opening it also takes both key halves
     * @param ending   ending reached by beating the boss behind it
     * @param locked   what opens it, shown while it is shut
     */
    public record Door(String id, String name, String biome, int act, String requires, boolean keys, String ending,
                       String text, String locked, int color) {
    }

    public record Ending(String id, String title, String text, int color) {
    }

    /**
     * Where a key half may turn up.
     *
     * @param id     enemy id (Gatekeeper) or event id (Locked Door)
     * @param chance per listed act that one node of the act map hides it
     */
    public record Secret(String id, List<Integer> acts, double chance) {
    }

    public static final PathDef NONE = new PathDef(List.of(), List.of(), new Secret("", List.of(), 0), new Secret("", List.of(), 0));

    public Door door(String id) {
        for (Door d : doors) if (d.id().equals(id)) return d;
        throw new ContentException("unknown door '" + id + "'");
    }

    public boolean hasDoor(String id) {
        for (Door d : doors) if (d.id().equals(id)) return true;
        return false;
    }

    public Ending ending(String id) {
        for (Ending e : endings) if (e.id().equals(id)) return e;
        throw new ContentException("unknown ending '" + id + "'");
    }

    /** Doors that lead into the given act. */
    public List<Door> doorsInto(int act) {
        List<Door> out = new ArrayList<>();
        for (Door d : doors) if (d.act() == act) out.add(d);
        return out;
    }

    /** True for biomes only reached through a door; runs never roll them. */
    public boolean pathBiome(String biome) {
        for (Door d : doors) if (d.biome().equals(biome)) return true;
        return false;
    }

    /** Every profile unlock that some door asks for. */
    public List<String> unlocks() {
        List<String> out = new ArrayList<>();
        for (Door d : doors) if (!out.contains(d.requires())) out.add(d.requires());
        return out;
    }

    /** The unlock that starts the hunt for key halves (the "requires" of a door that takes keys), or null. */
    public String keyUnlock() {
        for (Door d : doors) if (d.keys()) return d.requires();
        return null;
    }

    public static PathDef parse(JsonObject o) {
        List<Door> doors = new ArrayList<>();
        for (JsonObject d : o.getArray("doors").objects()) {
            doors.add(new Door(d.getString("id"), d.getString("name"), d.getString("biome"), d.getInt("act"),
                    d.getString("requires"), d.getBool("keys", false), d.getString("ending"), d.getString("text"),
                    d.getString("locked"), ContentLoader.parseColor(d.getString("color", "#f2c14e"))));
        }
        List<Ending> endings = new ArrayList<>();
        for (JsonObject e : o.getArray("endings").objects()) {
            endings.add(new Ending(e.getString("id"), e.getString("title"), e.getString("text"),
                    ContentLoader.parseColor(e.getString("color", "#f2c14e"))));
        }
        PathDef p = new PathDef(List.copyOf(doors), List.copyOf(endings), secret(o.getObject("gatekeeper")), secret(o.getObject("lockedDoor")));
        for (Door d : doors) p.ending(d.ending());
        return p;
    }

    private static Secret secret(JsonObject o) {
        return new Secret(o.getString("id"), List.copyOf(o.getArray("acts").ints()), o.getDouble("chance"));
    }
}
