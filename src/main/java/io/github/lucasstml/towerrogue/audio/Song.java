package io.github.lucasstml.towerrogue.audio;

/**
 * The score of one piece of music. Harmony, groove and instruments are written down; {@link Composer}
 * improvises the melody over them, so a track never repeats exactly.
 *
 * <p>Chords are scale degrees, one per bar. Drum patterns have one character per sixteenth note
 * ({@code x} hit, {@code o} soft hit); their length also sets the length of a bar (12 = a waltz).
 */
enum Song {
    MENU(84, 50, Scale.MINOR, "0 5 2 6", "3 5 0 4", Voice.BOX, Voice.PAD, Voice.SUB, Arp.SLOW, "................", "................", "................", 0.55, 0.66),
    ROAD(92, 48, Scale.DORIAN, "0 3 0 6", "5 3 0 4", Voice.PLUCK, Voice.PAD, Voice.ROUND, Arp.SLOW, "x.......x.......", "........o.......", "..o...o...o...o.", 0.5, 1.0),
    SUMMONING(100, 47, Scale.HARMONIC, "0 5 0 4", "3 5 1 4", Voice.BOX, Voice.PAD, Voice.SUB, Arp.UP, "x...............", "................", "o...o...o...o...", 0.35, 0.7),
    SHOP(116, 53, Scale.MAJOR, "0 5 3 4", "2 5 1 4", Voice.PLUCK, Voice.ORGAN, Voice.ROUND, Arp.OOMPAH, "x...........", "....o...o...", "............", 0.6, 0.42),
    CAMP(70, 45, Scale.PENTA, "0 3 0 4", "5 3 0 0", Voice.BREATH, Voice.PAD, Voice.SUB, Arp.SLOW, "................", "................", "................", 0.4, 0.71),
    WON(112, 48, Scale.MAJOR, "0 4 5 3", "3 4 0 0", Voice.LEAD, Voice.PAD, Voice.ROUND, Arp.UP, "x...x...x...x...", "....x.......x...", "o.o.o.o.o.o.o.o.", 0.6, 0.81),
    LOST(62, 45, Scale.MINOR, "0 5 3 4", "0 6 5 4", Voice.BREATH, Voice.PAD, Voice.SUB, Arp.SLOW, "................", "................", "................", 0.35, 0.75),
    // menus beside the title: hero select, and the Collection / Sanctum / achievements / history pages
    HEROES(96, 48, Scale.DORIAN, "0 2 3 4", "5 3 6 4", Voice.PLUCK, Voice.PAD, Voice.SUB, Arp.UP, "x.......x.......", "................", "....o.......o...", 0.45, 0.76),
    ARCHIVE(76, 52, Scale.MAJOR, "0 5 3 4", "1 4 0 0", Voice.BELL, Voice.PAD, Voice.SUB, Arp.UPDOWN, "................", "................", "................", 0.4, 0.75),
    // the act map: ROAD is act 1, then one road per act, BEYOND past act 4
    TRAIL(88, 50, Scale.MINOR, "0 5 3 4", "5 2 6 4", Voice.BELL, Voice.PAD, Voice.ROUND, Arp.SLOW, "x.......x.......", "................", "..o...o...o...o.", 0.45, 0.90),
    EMBER_ROAD(96, 46, Scale.PHRYGIAN, "0 1 5 0", "3 1 6 4", Voice.BREATH, Voice.ORGAN, Voice.ROUND, Arp.SYNCOPE, "x.....x.x.......", "........o.......", "..o...o...o...o.", 0.45, 0.56),
    DEEP_ROAD(80, 43, Scale.LOCRIAN, "0 1 0 5", "3 1 4 0", Voice.BELL, Voice.PAD, Voice.SUB, Arp.SLOW, "x...............", "................", "........o.......", 0.35, 0.72),
    BEYOND(72, 47, Scale.HARMONIC, "0 5 1 4", "3 5 6 4", Voice.ORGAN, Voice.PAD, Voice.SUB, Arp.UPDOWN, "x...........", "............", "......o.....", 0.4, 0.68),
    // between battles
    EVENT(100, 51, Scale.DORIAN, "0 3 0 4", "5 1 6 4", Voice.BOX, Voice.PAD, Voice.ROUND, Arp.SYNCOPE, "x.....x.....", "......o.....", "..o...o...o.", 0.5, 0.78),
    CROSSROADS(66, 44, Scale.HARMONIC, "0 5 6 4", "0 1 5 4", Voice.BREATH, Voice.ORGAN, Voice.SUB, Arp.SLOW, "x..x............", "................", "................", 0.35, 0.52),
    // each ending has its own page and its own tune
    ENDING_HEAVEN(92, 52, Scale.MAJOR, "0 3 4 0", "5 3 1 4", Voice.BELL, Voice.ORGAN, Voice.ROUND, Arp.UPDOWN, "x.......x.......", "................", "o...o...o...o...", 0.5, 0.62),
    ENDING_HELL(104, 41, Scale.PHRYGIAN, "0 1 0 6", "5 1 3 4", Voice.LEAD, Voice.STAB, Voice.GRIT, Arp.SYNCOPE, "x..x....x..x....", "....x.......x...", "o.o.o.o.o.o.o.o.", 0.5, 1.04),
    ENDING_LORE(80, 48, Scale.DORIAN, "0 6 3 4", "5 6 0 0", Voice.BOX, Voice.PAD, Voice.SUB, Arp.SLOW, "................", "................", "................", 0.45, 0.74),
    ENDING_TRUE(88, 50, Scale.MAJOR, "0 4 5 3", "1 4 0 0", Voice.LEAD, Voice.PAD, Voice.ROUND, Arp.UP, "x.......x.......", "....o.......o...", "o.o.o.o.o.o.o.o.", 0.55, 0.91),

    GREENWOOD(118, 50, Scale.DORIAN, "0 6 3 0", "5 6 0 0", Voice.PLUCK, Voice.PAD, Voice.ROUND, Arp.UP, "x.....x.x.......", "....x.......x...", "o.o.o.o.o.o.o.o.", 0.6, 0.98),
    HOLLOW(104, 49, Scale.MINOR, "0 1 0 6", "3 1 5 4", Voice.BOX, Voice.ORGAN, Voice.ROUND, Arp.SYNCOPE, "x..x....x..x....", "....o.......x...", "..o...o...o...oo", 0.5, 0.57),
    CEMETERY(126, 45, Scale.HARMONIC, "0 3 4 0", "5 3 1 4", Voice.ORGAN, Voice.PAD, Voice.ROUND, Arp.OOMPAH, "x...........", "....o...o...", "..o...o...o.", 0.6, 1.04),
    FROSTMARCH(108, 52, Scale.MINOR, "0 5 2 6", "3 0 5 4", Voice.BELL, Voice.PAD, Voice.ROUND, Arp.UPDOWN, "x.......x.x.....", "....x.......x...", "o...o.o.o...o.o.", 0.5, 0.79),
    RUINS(98, 47, Scale.PHRYGIAN, "0 1 0 6", "5 1 3 0", Voice.BREATH, Voice.PAD, Voice.ROUND, Arp.UPDOWN, "x.....x.....x...", "........x.......", "o..o..o..o..o.o.", 0.5, 0.74),
    ASHEN_WASTES(132, 45, Scale.PHRYGIAN, "0 0 1 0", "3 1 5 4", Voice.LEAD, Voice.STAB, Voice.GRIT, Arp.DRIVE, "x...x...x...x.x.", "....x.......x...", "o.o.o.o.o.o.o.o.", 0.55, 1.23),
    FOUNDRY(124, 43, Scale.MINOR, "0 0 5 6", "3 3 5 4", Voice.LEAD, Voice.STAB, Voice.GRIT, Arp.SYNCOPE, "x..x..x.x..x..x.", "....x.......x.oo", "x.x.x.x.x.x.x.x.", 0.5, 1.26),
    ABYSS(90, 41, Scale.LOCRIAN, "0 1 4 0", "5 4 1 0", Voice.BELL, Voice.PAD, Voice.GRIT, Arp.SYNCOPE, "x.........x.....", "........x.......", "....o.......o.o.", 0.4, 1.05),
    CATHEDRAL(112, 50, Scale.HARMONIC, "0 3 4 0", "5 3 1 4", Voice.ORGAN, Voice.ORGAN, Voice.ROUND, Arp.UPDOWN, "x.......x.......", "....o.......x...", "o...o...o...o...", 0.65, 0.52),
    HEART(138, 44, Scale.HARMONIC, "0 1 0 4", "5 1 3 4", Voice.LEAD, Voice.STAB, Voice.GRIT, Arp.DRIVE, "xx......xx......", "....x.......x...", "..o...o...o...o.", 0.5, 1.27),
    MIRE(96, 44, Scale.DORIAN, "0 3 1 0", "5 3 6 4", Voice.BREATH, Voice.PAD, Voice.GRIT, Arp.SYNCOPE, "x.....x...x.....", "........x.......", "..o..o..o..o..o.", 0.45, 0.83),
    CARNIVAL(144, 50, Scale.HARMONIC, "0 4 0 4", "5 1 4 0", Voice.BOX, Voice.ORGAN, Voice.ROUND, Arp.OOMPAH, "x...........", "....x...x...", "..o...o...o.", 0.65, 0.65),
    SPIRE(120, 52, Scale.MAJOR, "0 4 5 1", "3 4 6 4", Voice.BELL, Voice.ORGAN, Voice.ROUND, Arp.UPDOWN, "x.......x.......", "....x.......x...", "o.o.o.o.o.o.o.o.", 0.55, 0.70),
    PIT(140, 40, Scale.LOCRIAN, "0 1 0 4", "5 4 1 0", Voice.LEAD, Voice.STAB, Voice.GRIT, Arp.DRIVE, "x.x.x..xx.x.x..x", "....x.......x...", "o.o.o.o.o.o.o.o.", 0.6, 0.89),
    MARGIN(110, 48, Scale.PENTA, "0 6 5 3", "4 6 0 0", Voice.BELL, Voice.PAD, Voice.SUB, Arp.SYNCOPE, "x.......x..x....", "....o.......o...", "o...o...o...o...", 0.5, 0.90),

    BOSS(148, 45, Scale.HARMONIC, "0 0 5 4", "3 1 0 4", Voice.LEAD, Voice.STAB, Voice.GRIT, Arp.DRIVE, "x.x...x.x.x...x.", "....x.......x..x", "x.o.x.o.x.o.x.o.", 0.7, 1.31),
    LAST_BOSS(158, 42, Scale.PHRYGIAN, "0 1 0 6", "5 4 1 0", Voice.ORGAN, Voice.STAB, Voice.GRIT, Arp.DRIVE, "x.xx..x.x.xx..x.", "....x.......x.xx", "x.x.x.x.x.x.x.x.", 0.75, 1.21),
    // after a boss transforms into its second form
    BOSS_FORM(156, 44, Scale.PHRYGIAN, "0 1 5 4", "3 1 6 4", Voice.LEAD, Voice.STAB, Voice.GRIT, Arp.DRIVE, "x.xx..x.x.x...x.", "....x.......x.xx", "x.o.x.o.x.o.x.o.", 0.75, 1.24),
    LAST_FORM(166, 41, Scale.LOCRIAN, "0 1 0 4", "5 1 6 0", Voice.ORGAN, Voice.STAB, Voice.GRIT, Arp.DRIVE, "xxx...x.xxx...x.", "....x.......x.xx", "x.x.x.x.x.x.x.x.", 0.8, 1.14);

    enum Arp { NONE, SLOW, UP, UPDOWN, SYNCOPE, DRIVE, OOMPAH }

    static final class Scale {
        static final int[] MAJOR = {0, 2, 4, 5, 7, 9, 11};
        static final int[] MINOR = {0, 2, 3, 5, 7, 8, 10};
        static final int[] DORIAN = {0, 2, 3, 5, 7, 9, 10};
        static final int[] PHRYGIAN = {0, 1, 3, 5, 7, 8, 10};
        static final int[] LOCRIAN = {0, 1, 3, 5, 6, 8, 10};
        static final int[] HARMONIC = {0, 2, 3, 5, 7, 8, 11};
        /** Minor with a soft sixth; the composer mostly lands on its chord tones. */
        static final int[] PENTA = {0, 2, 3, 5, 7, 9, 10};

        private Scale() {
        }
    }

    final double bpm;
    /** MIDI note of the tonic in the bass register. */
    final int root;
    final int[] scale;
    final int[][] chords;
    final Voice lead, pad, bass;
    final Arp arp;
    final String kick, snare, hat;
    /** Share of possible melody notes that are played. */
    final double density;
    final double gain;

    Song(double bpm, int root, int[] scale, String a, String b, Voice lead, Voice pad, Voice bass, Arp arp,
         String kick, String snare, String hat, double density, double gain) {
        this.bpm = bpm;
        this.root = root;
        this.scale = scale;
        this.chords = new int[][]{degrees(a), degrees(b)};
        this.lead = lead;
        this.pad = pad;
        this.bass = bass;
        this.arp = arp;
        this.kick = kick;
        this.snare = snare;
        this.hat = hat;
        this.density = density;
        this.gain = gain;
    }

    private static int[] degrees(String s) {
        return java.util.Arrays.stream(s.split(" ")).mapToInt(Integer::parseInt).toArray();
    }

    int steps() {
        return kick.length();
    }

    /** MIDI note of a scale degree (any octave, may be negative). */
    int note(int degree) {
        return root + 12 * Math.floorDiv(degree, 7) + scale[Math.floorMod(degree, 7)];
    }

    boolean battle() {
        return ordinal() >= GREENWOOD.ordinal();
    }
}
