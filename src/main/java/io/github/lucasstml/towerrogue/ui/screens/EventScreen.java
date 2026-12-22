package io.github.lucasstml.towerrogue.ui.screens;

import io.github.lucasstml.towerrogue.content.EventDef;
import io.github.lucasstml.towerrogue.content.Rarity;
import io.github.lucasstml.towerrogue.json.JsonObject;
import io.github.lucasstml.towerrogue.run.Blackjack;
import io.github.lucasstml.towerrogue.run.GambleRoll;
import io.github.lucasstml.towerrogue.run.RunController;
import io.github.lucasstml.towerrogue.run.RunState;
import io.github.lucasstml.towerrogue.ui.App;
import io.github.lucasstml.towerrogue.ui.Draw;
import io.github.lucasstml.towerrogue.ui.Screen;
import io.github.lucasstml.towerrogue.ui.Theme;
import io.github.lucasstml.towerrogue.ui.Ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Narrative "?" node (also the run-start blessing). */
public final class EventScreen implements Screen {
    /** Mood colour and cast of an event's picture, see {@link Scenery}. */
    private record Scene(int color, List<String> cast) {
    }

    private static final String HERO = "heroes/$hero@0.2,0.9*3";
    private static final Scene UNKNOWN = new Scene(0x8FC8FF, List.of("ui/question@0.6,0.72*8~!", HERO));
    private static final Map<String, Scene> SCENES = new HashMap<>();

    private static void scene(String id, int color, String... cast) {
        SCENES.put(id, new Scene(color, List.of(cast)));
    }

    static {
        scene("blessing", 0xF2C14E, "towers/beacon@0.55,0.72*5!", "ui/star@0.28,0.5*3~", "ui/star@0.82,0.46*3~", HERO);
        scene("shrine", 0xC08CFF, "towers/obelisk@0.56,0.72*5!", "relics/birthday_candle@0.34,0.74*2", "relics/birthday_candle@0.8,0.74*2", HERO);
        scene("cart", 0xFF8A3D, "ui/chest@0.5,0.7*5", "ui/chest@0.74,0.68*4", "ui/scroll@0.62,0.84*3", "enemies/ghoul@0.88,0.62*3#<", HERO);
        scene("forge", 0xFF8A3D, "ui/campfire_l@0.64,0.7*3!", "towers/brazier@0.36,0.7*3", "relics/siege_manual@0.82,0.84*2", HERO);
        scene("gambler", 0x6AD182, "heroes/jack@0.62,0.74*5<", "ui/dice@0.46,0.88*3", "ui/dice@0.58,0.92*3", HERO);
        scene("library", 0x5AB0FF, "ui/book@0.42,0.72*5", "ui/book@0.66,0.7*6!", "ui/scroll@0.84,0.74*4", "relics/overdue_grimoire@0.6,0.4*3~", HERO);
        scene("fountain", 0x5AB0FF, "tiles/rune@0.58,0.8*6!", "ui/mana@0.58,0.6*6~", "ui/mana@0.42,0.72*2~", "ui/mana@0.76,0.7*2~", HERO);
        scene("ambush", 0xE05561, "enemies/brute@0.64,0.74*6<!", "enemies/shieldbearer@0.42,0.68*4<", "enemies/grunt@0.86,0.68*4<", HERO);
        scene("sage", 0xF2C14E, "heroes/cog@0.62,0.74*5<", "ui/scroll@0.4,0.8*3", "ui/gear@0.84,0.56*3~", HERO);
        scene("idol", 0x6AD182, "tiles/rune@0.6,0.8*4", "relics/golden_idol@0.6,0.72*7!", HERO);
        scene("refugees", 0xF28BB0, "heroes/warden@0.46,0.7*3<", "heroes/sylva@0.64,0.74*4<", "heroes/morrow@0.84,0.7*3<", "relics/satchel@0.56,0.88*2", HERO);
        scene("well_of_compliments", 0xF28BB0, "towers/vault@0.6,0.74*5", "ui/heart@0.6,0.4*4~!", "ui/heart@0.4,0.5*2~", "ui/heart@0.8,0.48*2~", HERO);
        scene("relic_swap", 0xEEC04A, "heroes/midas@0.64,0.68*4<", "relics/banana_peel@0.4,0.84*2", "relics/left_glove@0.55,0.86*2", "relics/maybe_a_cat@0.7,0.84*2", "relics/garden_gnome@0.85,0.86*2", HERO);
        scene("evil_architect", 0xC56CF0, "heroes/cog_alt@0.6,0.76*5<!", "relics/evil_moustache@0.82,0.42*3~", "relics/architect@0.38,0.48*3~", HERO);
        scene("identical_coins", 0xEEC04A, "ui/coin@0.5,0.76*4~", "ui/coin@0.66,0.7*6~!", "ui/coin@0.82,0.76*4~", "ui/coin@0.58,0.5*3~", "ui/coin@0.76,0.48*3~", "ui/coin@0.42,0.56*2~", HERO);
        scene("blood_bank", 0xE05561, "enemies/skeleton@0.62,0.72*6<", "ui/heart@0.4,0.82*3", "ui/heart@0.84,0.82*3", "relics/used_bandage@0.62,0.9*2", HERO);
        scene("moth_court", 0xF0E4C0, "enemies/moth@0.62,0.58*6~!", "enemies/moth@0.36,0.5*3~", "enemies/moth@0.86,0.5*3~<", "enemies/moth@0.44,0.36*2~", "enemies/moth@0.78,0.34*2~<", HERO);
        scene("omen_peddler", 0x8C7CD0, "heroes/nyx@0.64,0.76*5<", "towers/stormcloud@0.36,0.5*3~", "ui/eye@0.86,0.44*3~!", HERO);
        scene("forgetful_wizard", 0x6A9CE8, "heroes/isolde@0.62,0.76*5<", "ui/question@0.44,0.46*4~", "ui/question@0.82,0.4*3~", "relics/overdue_grimoire@0.86,0.84*2", HERO);
        scene("mirror_you", 0xB0D8FA, "heroes/$hero@0.32,0.8*5", "heroes/$twin@0.7,0.8*5<!");
        scene("honest_mimic", 0xD8A860, "ui/chest@0.6,0.76*9!", "relics/full_dentures@0.6,0.6*3", "ui/heart@0.84,0.46*2~", HERO);
        scene("tax_collector", 0xA49AA0, "enemies/zombie@0.62,0.74*6<", "relics/ledger_that_bites@0.4,0.82*3", "ui/coin@0.82,0.84*3", HERO);
        scene("bone_orchestra", 0xC8B8F0, "enemies/skeleton@0.4,0.68*4", "enemies/skeleton@0.64,0.72*5<", "enemies/skeleton@0.86,0.68*4<", "relics/war_drum@0.52,0.84*3", "relics/rude_doorbell@0.78,0.86*2", HERO);
        scene("subscription_box", 0xF0A050, "ui/chest@0.6,0.76*8", "ui/clock@0.6,0.46*4~!", HERO);
        scene("hungry_anvil", 0xE8662A, "enemies/cogling@0.62,0.74*7<!", "relics/hot_sauce@0.4,0.84*2", "ui/campfire@0.86,0.7*3", HERO);
        scene("support_group", 0xB08CE0, "heroes/mortis@0.6,0.66*4", "enemies/imp@0.4,0.72*3", "enemies/warlock@0.82,0.72*3<", "enemies/shade@0.72,0.9*3<", "ui/campfire_l@0.56,0.82*2!", HERO);
        scene("wishing_hand", 0x9CCC3E, "relics/frostbitten_finger@0.6,0.76*7!", "ui/star@0.4,0.46*3~", "ui/star@0.6,0.36*3~", "ui/star@0.8,0.46*3~", HERO);
        scene("goblin_union", 0x9CCC3E, "enemies/grunt@0.4,0.7*4<", "enemies/grunt@0.62,0.76*5<", "enemies/shaman@0.84,0.7*4<", "relics/bounty_poster@0.5,0.46*3~", "relics/red_pen@0.78,0.46*2~", HERO);
        scene("haunted_vending", 0x5CC2E8, "towers/vault@0.62,0.74*6!", "relics/pickled_egg@0.42,0.46*2~", "relics/mood_ring@0.62,0.38*2~", "relics/snow_globe@0.82,0.46*2~", HERO);
        scene("dead_cartographer", 0xCBB79A, "enemies/skeleton@0.64,0.72*5<", "ui/scroll@0.44,0.84*4", "ui/scroll@0.82,0.86*3", "ui/flag@0.84,0.66*3", HERO);
        scene("dealer_of_bones", 0x4FB07A, "enemies/skeleton@0.62,0.72*6<!", "ui/coin@0.42,0.86*3", "ui/coin@0.5,0.9*2", "ui/crown@0.62,0.4*3~", HERO);
        scene("bone_wheel", 0xC8463A, "enemies/skeleton@0.66,0.72*5<", "ui/star@0.4,0.5*3~", "ui/coin@0.44,0.86*3!", "ui/coin@0.84,0.86*2", HERO);
        scene("knucklebones", 0x9CCC3E, "enemies/ghoul@0.44,0.72*4<", "enemies/ghoul@0.7,0.74*5<", "ui/dice@0.56,0.88*3!", "ui/dice@0.66,0.9*2", "ui/skull@0.86,0.86*2", HERO);
        scene("hungry_machine", 0xE8A03A, "towers/vault@0.62,0.74*6!", "ui/coin@0.42,0.46*3~", "ui/skull@0.82,0.44*3~", "ui/heart@0.62,0.36*2~", HERO);
        scene("the_understairs", 0x7A4AA0, "ui/door@0.6,0.76*9!", "ui/eye@0.6,0.66*2~", HERO);
    }

    /** A log line that names a relic, power or blueprint starts with its tag (see EventEngine.tag). */
    private static final Pattern TAG = Pattern.compile("\\[(relic|power|tower|lostrelic|lostpower):([A-Za-z0-9_]+)] (.*)");
    private final App app;
    private final RunController run;
    /** The blackjack hand in play, if any. */
    private BlackjackTable table;
    private double time;
    private Scenery scenery;
    private String sceneryFor;
    /** The gamble being played out and how its choice wants it. */
    private GambleShow show;
    private String showAnim;

    public EventScreen(App app) {
        this.app = app;
        this.run = app.run();
    }

    @Override
    public void update(double dt) {
        time += dt;
        if (table != null) {
            table.update(dt);
            if (run.state().eventGame == null) table = null;
        }
        if (show == null) return;
        show.update(dt);
        if (show.done()) nextShow();
    }

    /** Puts the next unseen gamble on stage, or clears the way for the result. */
    private void nextShow() {
        if (show != null) run.gambles().remove(0);
        if (run.gambles().isEmpty()) {
            show = null;
            return;
        }
        RunState s = run.state();
        long seed = s.seed ^ (s.eventId + s.currentNode + ":" + run.gambles().size()).hashCode() * 31L ^ s.eventRng.getState();
        show = new GambleShow(app, showAnim, run.gambles().get(0), SCENES.getOrDefault(s.eventId, UNKNOWN).color(), seed);
    }

    @Override
    public void render(Graphics2D g, Ui ui, double frameDt) {
        RunState s = run.state();
        EventDef e = run.currentEvent();
        if (e == null) { // the run already moved on; we're fading out
            Widgets.background(g, time, Theme.TEXT_DIM);
            return;
        }
        Scene scene = SCENES.getOrDefault(e.id(), UNKNOWN);
        Color c = Theme.rgb(scene.color());
        Widgets.background(g, time, c);
        // whatever the gamble did stays out of the top bar until it is revealed
        RunState shown = show == null || (show.revealed() && run.gambles().size() == 1) ? s : show.roll.before();
        Widgets.topBar(g, ui, app, shown, shown.hp, shown.maxHp, 0, null, Theme.TEXT);

        // illustration
        double ix = 40, iy = 66, iw = 452, ih = 608;
        Draw.panel(g, ix, iy, iw, ih, Theme.PANEL, Theme.shade(c, 0.8));
        if (scenery == null || !e.id().equals(sceneryFor)) {
            sceneryFor = e.id();
            scenery = new Scenery(run.biome(), 420, 536, 0.52, scene.color(), s.seed + e.id().hashCode());
        }
        Widgets.rect(g, ix + 14, iy + 14, 424, 540, Widgets.INK);
        scenery.draw(g, ix + 16, iy + 16, time, app.content.character(s.character), scene.cast());
        Draw.textCentered(g, e.special() ? "A gift for the journey" : run.biome().name(), ix + iw / 2, iy + ih - 30, Theme.font(14), Theme.TEXT_DIM);

        // text & choices
        double tx = 540, tw = 690;
        Draw.shadowText(g, e.title(), tx + tw / 2, 110, Theme.title(34), Theme.TEXT);
        double ty = 160 + Draw.paragraph(g, e.text(), tx, 160, tw, Theme.font(17), Theme.TEXT_DIM, 24) + 20;

        if (Blackjack.is(s.eventGame)) {
            if (table == null) table = new BlackjackTable(app, scene.color(), s.seed ^ s.eventRng.getState());
            double top = Math.min(ty - 6, 706 - BlackjackTable.HEIGHT);
            boolean key = ui.in.keyPressed(KeyEvent.VK_SPACE) || ui.in.keyPressed(KeyEvent.VK_ENTER);
            if (key || ui.clicked(tx, top, BlackjackTable.W, BlackjackTable.H)) table.skip();
            table.render(g, ui, tx, top);
        } else if (show != null) {
            show.render(g, tx, stageTop(ty));
            boolean key = ui.in.keyPressed(KeyEvent.VK_SPACE) || ui.in.keyPressed(KeyEvent.VK_ENTER);
            if (key || ui.clicked(0, 0, 1280, 720)) {
                show.skip();
                nextShow();
            }
        } else if (!s.eventResolved) {
            for (int i = 0; i < e.choices().size(); i++) {
                EventDef.Choice ch = e.choices().get(i);
                boolean ok = run.choiceAvailable(ch);
                double by = ty + i * 74;
                if (ui.button("", tx, by, tw, 62, ok, Ui.Style.NORMAL)) {
                    showAnim = ch.anim();
                    run.chooseEvent(i);
                    if (!run.gambles().isEmpty()) {
                        nextShow();
                        show.render(g, tx, stageTop(ty));
                        return;
                    }
                }
                if (run.modifiers().eventLuck != 0) realOdds(g, run.odds(ch), tx + tw - 20, by + 26, ok);
                Draw.text(g, stakes(ch, ch.label()), tx + 20, by + 26, Theme.bold(17), ok ? Theme.GOLD : Theme.TEXT_FAINT);
                String desc = stakes(ch, ch.description());
                if (!ok) desc = requirement(ch) + "   " + desc;
                Draw.text(g, desc, tx + 20, by + 48, Theme.font(14), ok ? Theme.TEXT_DIM : Theme.BAD);
            }
        } else {
            Draw.text(g, "Outcome", tx, ty + 4, Theme.bold(18), Theme.GOLD);
            double ly = ty + 34;
            for (String line : s.eventLog) ly += logLine(g, ui, line, tx, ly, tw);
            String label = s.eventBattlePending ? "To battle!" : "Continue";
            if (ui.button(label, tx + tw / 2 - 130, Math.max(ly + 20, 560), 260, 50, true,
                    s.eventBattlePending ? Ui.Style.DANGER : Ui.Style.PRIMARY, Theme.bold(17))) {
                run.continueEvent();
                app.showRunPhase();
            }
        }
    }

    /** "$stake" in a choice's words: the gold its bet would put on the table now. */
    private String stakes(EventDef.Choice ch, String text) {
        if (!text.contains("$stake")) return text;
        int gold = run.state().gold, amount = 0;
        for (JsonObject o : ch.outcomes().objects()) {
            if (o.getString("type").equals("stake") || o.has("pct") && o.getString("type").equals("blackjack")) {
                amount = GambleRoll.stakeOf(gold, o);
                break;
            }
        }
        return text.replace("$stake", Integer.toString(amount));
    }

    /** One line of the outcome; what was gained or lost gets its icon, its name in its rarity's colour and a tooltip. */
    private double logLine(Graphics2D g, Ui ui, String line, double x, double y, double w) {
        Matcher m = TAG.matcher(line);
        if (!m.matches()) { // the dash apart, so lines with numbers still find their translation
            Draw.text(g, "-", x, y, Theme.font(16), Theme.TEXT);
            return Draw.paragraph(g, line, x + 16, y, w - 16, Theme.font(16), Theme.TEXT, 22) + 4;
        }
        String kind = m.group(1), id = m.group(2), text = m.group(3);
        boolean lost = kind.startsWith("lost");
        double box = 40, cy = y - 5;
        Rarity rarity = null;
        var relic = kind.endsWith("relic") ? app.content.relic(id) : null;
        var power = kind.endsWith("power") ? app.content.power(id) : null;
        if (relic != null) rarity = relic.rarity();
        else if (power != null) rarity = power.rarity();
        else if (kind.equals("tower")) rarity = app.content.tower(id).rarity();
        Color tone = rarity == null ? Theme.GOLD : Theme.rgb(rarity.color);
        Draw.fillRound(g, x, cy - box / 2, box, box, 6, Theme.alpha(lost ? 0xE05561 : rarity == null ? 0xF2C14E : rarity.color, 0.22));
        if (relic != null) Widgets.relicIcon(g, relic, x + box / 2, cy, box - 6);
        else if (power != null) Widgets.powerIcon(g, power, x + box / 2, cy, box - 6, time);
        else io.github.lucasstml.towerrogue.ui.pixel.Sprites.icon(g, "towers/" + id, x + box / 2, cy, box - 6, time);
        Draw.text(g, text, x + box + 12, y + 1, Theme.bold(17), lost ? Theme.BAD : tone);
        if (rarity != null) Draw.text(g, rarity.label, x + box + 12, y + 18, Theme.font(12), Theme.TEXT_DIM);
        if (ui.hover(x, cy - box / 2, w, box)) {
            if (relic != null) Widgets.relicTooltip(ui, app, relic);
            else if (power != null) Widgets.powerTooltip(ui, power);
        }
        return box + 8;
    }

    private static double stageTop(double ty) {
        return Math.min(ty - 6, 702 - GambleShow.HEIGHT);
    }

    /** The descriptions quote the plain chances; with luck on your side the real ones stand next to them. */
    private static void realOdds(Graphics2D g, List<GambleRoll.Stake> odds, double right, double y, boolean ok) {
        if (odds.isEmpty()) return;
        StringBuilder sb = new StringBuilder("With your luck: ");
        for (int i = 0; i < odds.size(); i++) sb.append(i == 0 ? "" : " / ").append(Math.round(odds.get(i).chance() * 100)).append("%");
        Draw.textRight(g, sb.toString(), right, y, Theme.bold(14), ok ? Theme.GOOD : Theme.TEXT_FAINT);
    }

    private static String requirement(EventDef.Choice ch) {
        StringBuilder sb = new StringBuilder("Requires");
        if (ch.requires().has("gold")) sb.append(" ").append(ch.requires().getInt("gold")).append(" gold");
        if (ch.requires().has("hp")) sb.append(" ").append(ch.requires().getInt("hp")).append(" HP");
        if (ch.requires().has("relics")) sb.append(" ").append(ch.requires().getInt("relics")).append(" relic(s)");
        if (ch.requires().has("powers")) sb.append(" ").append(ch.requires().getInt("powers")).append(" power(s)");
        if (ch.requires().has("blueprints")) sb.append(" ").append(ch.requires().getInt("blueprints")).append(" blueprints");
        if (ch.requires().has("omen")) sb.append(" an active omen");
        return sb.toString();
    }
}
