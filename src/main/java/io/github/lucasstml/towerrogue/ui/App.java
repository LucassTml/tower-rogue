package io.github.lucasstml.towerrogue.ui;

import io.github.lucasstml.towerrogue.run.RunPhase;
import io.github.lucasstml.towerrogue.audio.Sfx;
import io.github.lucasstml.towerrogue.audio.Audio;
import io.github.lucasstml.towerrogue.content.AchievementDef;
import io.github.lucasstml.towerrogue.meta.Achievements;
import io.github.lucasstml.towerrogue.ui.screens.AchievementPopups;
import io.github.lucasstml.towerrogue.ui.screens.AchievementsScreen;
import io.github.lucasstml.towerrogue.ui.screens.CharacterSelectScreen;
import io.github.lucasstml.towerrogue.ui.screens.CollectionScreen;
import io.github.lucasstml.towerrogue.ui.screens.LoadoutScreen;
import io.github.lucasstml.towerrogue.content.Content;
import io.github.lucasstml.towerrogue.meta.MetaProgression;
import io.github.lucasstml.towerrogue.meta.Profile;
import io.github.lucasstml.towerrogue.run.RunController;
import io.github.lucasstml.towerrogue.run.RunState;
import io.github.lucasstml.towerrogue.save.SaveManager;
import io.github.lucasstml.towerrogue.ui.screens.BattleScreen;
import io.github.lucasstml.towerrogue.ui.screens.EventScreen;
import io.github.lucasstml.towerrogue.ui.screens.HelpOverlay;
import io.github.lucasstml.towerrogue.ui.screens.MainMenuScreen;
import io.github.lucasstml.towerrogue.ui.screens.RestScreen;
import io.github.lucasstml.towerrogue.ui.screens.RewardScreen;
import io.github.lucasstml.towerrogue.ui.screens.RunEndScreen;
import io.github.lucasstml.towerrogue.ui.screens.RunMapScreen;
import io.github.lucasstml.towerrogue.ui.screens.SanctumScreen;
import io.github.lucasstml.towerrogue.ui.screens.SettingsOverlay;
import io.github.lucasstml.towerrogue.ui.screens.ShopScreen;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;
import java.awt.event.KeyEvent;

/**
 * Application context and navigation. Owns the long-lived services (content, saves,
 * profile) and the current run, and decides which screen shows each {@link
 * io.github.lucasstml.towerrogue.run.RunPhase}. Screens receive this object instead of
 * reaching for globals.
 */
public final class App {
    public final Content content;
    public final SaveManager saves;
    public final Input input;
    public Profile profile;
    public final Settings settings;
    /** Kept up to date by the window; screens use it for {@link Settings#pauseOnFocusLoss}. */
    public volatile boolean windowFocused = true;
    /** Set by screens with a focused text field so global hotkeys don't steal letters. */
    public boolean textInputActive;

    private final ScreenManager screens = new ScreenManager();
    private final Ui ui;
    private final HelpOverlay help = new HelpOverlay();
    private final SettingsOverlay settingsOverlay = new SettingsOverlay();
    private RunController run;
    private boolean runRecorded;
    /** Toggled with M, not stored. */
    private boolean silenced;
    private int lastGold, lastRelics;
    private int lastEssence;
    private boolean quit;
    private double time;
    private String crash;
    private final AchievementPopups popups;

    App(Content content, Input input) {
        this.content = content;
        this.input = input;
        this.ui = new Ui(input);
        this.saves = new SaveManager(content);
        this.profile = saves.loadProfile();
        this.popups = new AchievementPopups(content);
        this.settings = Settings.load(saves.directory());
        Lang.use(settings.language);
        screens.set(new MainMenuScreen(this));
    }

    // ================================================================== navigation

    public void toMainMenu() {
        screens.set(new MainMenuScreen(this));
    }

    public void toSanctum() {
        screens.set(new SanctumScreen(this));
    }

    public void toCharacterSelect() {
        screens.set(new CharacterSelectScreen(this));
    }

    public void toAchievements() {
        screens.set(new AchievementsScreen(this));
    }

    public void toCollection() {
        screens.set(new CollectionScreen(this));
    }

    public void newRun(long seed, int ascension, String character) {
        RunState state = MetaProgression.startRun(content, profile, seed, ascension, character);
        saves.saveProfile(profile);
        attach(state);
        showRunPhase();
    }

    public boolean continueRun() {
        RunState state = saves.loadRun();
        if (state == null) return false;
        attach(state);
        showRunPhase();
        return true;
    }

    private void attach(RunState state) {
        run = new RunController(content, state);
        runRecorded = false;
        lastRelics = state.relics.size();
        lastGold = state.gold;
        run.setOnChange(this::onRunChanged);
        saves.saveRun(state);
    }

    /** Autosave after every run transition; record the result once the run ends. */
    private void onRunChanged() {
        RunState s = run.state();
        if (s.relics.size() > lastRelics) Audio.play(Sfx.ITEM);
        else if (s.gold != lastGold) Audio.play(Sfx.COIN);
        lastRelics = s.relics.size();
        lastGold = s.gold;
        if (!s.phase.finished()) announce(Achievements.check(content, profile, s, false));
        if (s.phase.finished()) {
            if (!runRecorded) {
                runRecorded = true;
                lastEssence = MetaProgression.recordRun(content, profile, s);
                announce(Achievements.check(content, profile, s, true));
                saves.saveProfile(profile);
                saves.deleteRun();
            }
        } else {
            saves.saveRun(s);
        }
    }

    /** Queues "achievement unlocked" popups; they are drawn above every screen. */
    private void announce(List<AchievementDef> earned) {
        if (earned.isEmpty()) return;
        popups.add(earned);
        Audio.play(Sfx.ACHIEVEMENT);
        saves.saveProfile(profile);
    }

    /** Shows the screen that matches the current run phase. */
    public void showRunPhase() {
        if (run == null) {
            toMainMenu();
            return;
        }
        Screen next = switch (run.state().phase) {
            case LOADOUT -> new LoadoutScreen(this);
            case MAP -> new RunMapScreen(this);
            case BATTLE -> new BattleScreen(this);
            case REWARD -> new RewardScreen(this);
            case SHOP -> new ShopScreen(this);
            case EVENT -> new EventScreen(this);
            case REST -> new RestScreen(this);
            case VICTORY, DEFEAT -> new RunEndScreen(this, lastEssence);
        };
        screens.set(next);
    }

    Screen currentScreen() {
        return screens.current();
    }

    void finishForScreenshot() {
        onRunChanged();
    }

    public RunController run() {
        return run;
    }

    public void saveProfile() {
        saves.saveProfile(profile);
    }

    public void toggleHelp() {
        help.toggle();
    }

    /** Opens the settings dialog above the current screen, which stands still meanwhile. */
    public void openSettings() {
        settingsOverlay.open();
    }

    /** Stores the settings after a change. */
    public void settingsChanged() {
        applyVolumes();
        settings.save();
    }

    public void quit() {
        quit = true;
    }

    boolean quitRequested() {
        return quit;
    }

    // ================================================================== loop hooks

    void update(double dt) {
        time += dt;
        if (crash == null && !help.isOpen() && !settingsOverlay.isOpen()) screens.update(dt);
    }

    void applyVolumes() {
        Audio.volumes(settings.music, settings.sounds);
    }

    /** Picks the music for what is on screen; calling it every frame is cheap. */
    private void updateMusic() {
        Audio.mute(silenced || (settings.muteInBackground && !windowFocused));
        Screen s = screens.target();
        Audio.Scene scene = Audio.Scene.MENU;
        if (s instanceof BattleScreen b) scene = b.scene();
        else if (s instanceof LoadoutScreen) scene = Audio.Scene.SUMMONING;
        else if (s instanceof ShopScreen) scene = Audio.Scene.SHOP;
        else if (s instanceof RestScreen) scene = Audio.Scene.CAMP;
        else if (s instanceof RunEndScreen) scene = run.state().phase == RunPhase.VICTORY ? Audio.Scene.WON : Audio.Scene.LOST;
        else if (s instanceof RunMapScreen || s instanceof RewardScreen || s instanceof EventScreen) scene = Audio.Scene.ROAD;
        Audio.music(scene, scene == Audio.Scene.BATTLE ? run.biome().id() : null);
    }

    void renderFrame(Graphics2D g, double frameDt) {
        updateMusic();
        ui.begin(g, time);
        if (crash != null) {
            renderCrash(g);
            ui.end();
            return;
        }
        boolean settingsOpen = settingsOverlay.isOpen();
        if (!textInputActive && !settingsOpen && input.keyPressed(KeyEvent.VK_H)) {
            help.toggle();
            input.clearKeys();
        }
        if (!textInputActive && input.keyPressed(KeyEvent.VK_M)) silenced = !silenced;
        boolean helpOpen = help.isOpen();
        boolean escape = input.keyPressed(KeyEvent.VK_ESCAPE);
        boolean modal = helpOpen || settingsOpen;
        double mx = input.mx, my = input.my;
        int wheel = input.wheel;
        if (modal) {
            // Hide the mouse from the screen below: hovering, clicking and scrolling belong to the dialog.
            input.clearKeys();
            input.mx = input.my = -1000;
            input.wheel = 0;
        }
        screens.render(g, ui, frameDt);
        input.mx = mx;
        input.my = my;
        input.wheel = wheel;
        if (settingsOpen) settingsOverlay.render(g, ui, this, escape);
        else if (helpOpen) help.render(g, ui, escape);
        if (settingsOpen) applyVolumes();
        // In battle the corner below the map holds the wave preview, so the cards sit above it.
        popups.render(g, input, time, frameDt, screens.target() instanceof BattleScreen ? 650 : 714,
                screens.target() instanceof RunEndScreen ? 1 : 3);
        ui.end();
    }

    void crashed(Throwable t) {
        t.printStackTrace();
        crash = t.getClass().getSimpleName() + ": " + t.getMessage();
    }

    private void renderCrash(Graphics2D g) {
        g.setColor(new Color(0x10131C));
        g.fillRect(0, 0, GameApp.WIDTH, GameApp.HEIGHT);
        Draw.shadowText(g, "Something went wrong", 640, 280, Theme.title(36), Theme.HP);
        Draw.textCentered(g, Draw.ellipsize(g, crash, Theme.font(15), 1100), 640, 330, Theme.font(15), Theme.TEXT_DIM);
        Draw.textCentered(g, "Your run was autosaved before this screen. You can continue it from the menu.",
                640, 360, Theme.font(15), Theme.TEXT_DIM);
        if (ui.button("Return to menu", 540, 410, 200, 46, true, Ui.Style.PRIMARY)) {
            crash = null;
            toMainMenu();
        }
    }

    void shutdown() {
        saves.saveProfile(profile);
    }
}
