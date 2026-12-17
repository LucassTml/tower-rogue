package io.github.lucasstml.towerrogue.content;

import io.github.lucasstml.towerrogue.json.JsonArray;
import io.github.lucasstml.towerrogue.json.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * A narrative "?" node. Each choice lists outcomes interpreted by {@code run.EventEngine},
 * e.g. {@code {"type":"gold","amount":50}} or a {@code gamble} with win/lose branches.
 *
 * @param special special events (like the run-start blessing) never appear randomly
 */
public record EventDef(String id, String title, String text, List<Integer> acts, boolean special,
                       List<Choice> choices) {

    /**
     * @param requires optional requirements, e.g. {@code {"gold": 40}}; empty object if none
     * @param anim     how a gamble in the outcomes is played out, one of {@link #ANIMS}; null picks one by its odds
     */
    public record Choice(String label, String description, JsonObject requires, JsonArray outcomes, String anim) {
    }

    /** Ways to reveal a gamble, see {@code ui.screens.GambleShow}. */
    public static final List<String> ANIMS = List.of("dice", "coin", "wheel", "cups", "crates", "cards", "vending", "kick", "mimic");

    public static EventDef parse(JsonObject o) {
        List<Choice> choices = new ArrayList<>();
        for (JsonObject c : o.getArray("choices").objects()) {
            String anim = c.getString("anim", null);
            if (anim != null && !ANIMS.contains(anim)) throw new ContentException("unknown gamble animation '" + anim + "'");
            choices.add(new Choice(c.getString("label"), c.getString("description", ""),
                    c.optObject("requires"), c.optArray("outcomes"), anim));
        }
        return new EventDef(
                o.getString("id"),
                o.getString("title"),
                o.getString("text"),
                List.copyOf(o.optArray("acts").ints()),
                o.getBool("special", false),
                List.copyOf(choices));
    }
}
