package io.github.lucasstml.towerrogue.content;

import java.util.HashMap;
import java.util.Map;

/**
 * Every tower number that upgrades, relics or synergies can modify.
 * The JSON key is used in content files, e.g. {@code {"stat": "range", "pct": 0.15}}.
 */
public enum Stat {
    DAMAGE("damage", "Damage", 0),
    /** Base seconds between attacks. Effective cooldown = cooldown / attack_speed. */
    COOLDOWN("cooldown", "Cooldown", 1),
    ATTACK_SPEED("attack_speed", "Attack speed", 1),
    /** In tiles. */
    RANGE("range", "Range", 2.5),
    SPLASH("splash", "Splash radius", 0),
    CHAIN("chain", "Chain jumps", 0),
    CHAIN_RANGE("chain_range", "Chain range", 1.8),
    MULTISHOT("multishot", "Targets", 1),
    CRIT_CHANCE("crit_chance", "Crit chance", 0, true),
    CRIT_MULT("crit_mult", "Crit damage", 2),
    PROJECTILE_SPEED("projectile_speed", "Projectile speed", 9),
    ARMOR_PEN("armor_pen", "Armor pierce", 0),
    STATUS_POWER("status_power", "Effect power", 1),
    STATUS_DURATION("status_duration", "Effect duration", 1),
    STATUS_CHANCE("status_chance", "Effect chance", 0, true),
    SUPPORT_DAMAGE("support_damage", "Aura damage", 0, true),
    SUPPORT_SPEED("support_speed", "Aura speed", 0, true),
    INCOME("income", "Mana per cycle", 0),
    /** 0 or 1. */
    HIT_AIR("hit_air", "Hits flying", 0),
    /** 0 or 1: its hits are explosions, which some warded enemies fear more than anything. */
    EXPLOSIVE("explosive", "Explosive", 0),

    // ---- rule-bending stats: 0 means "does not have this ability" ----
    /** Projectile ricochets to other enemies (each bounce keeps 75% of the damage). */
    BOUNCE("bounce", "Bounces", 0),
    /** Damage gained per consecutive hit on the same enemy, up to RAMP_MAX. */
    RAMP("ramp", "Ramp per hit", 0, true),
    RAMP_MAX("ramp_max", "Max ramp", 0, true),
    /** Attack speed gained per attack while firing, up to SPIN_MAX; lost after a pause. */
    SPIN("spin", "Spin-up per attack", 0, true),
    SPIN_MAX("spin_max", "Max spin-up", 0, true),
    /** Tiles enemies are thrown back (bosses and repeated pushes: much less). */
    KNOCKBACK("knockback", "Knockback", 0),
    /** Tiles per second enemies are dragged towards a vortex. */
    PULL("pull", "Pull", 0),
    /** Degrees swept by a cone attack. */
    CONE("cone", "Cone angle", 60),
    /** Seconds that splash leaves a damaging zone behind. */
    LINGER("linger", "Lingering seconds", 0),
    /** Extra beams hitting other enemies at 50% damage. */
    SPLIT("split", "Split beams", 0),
    /** Traps, bees or clouds that can exist at once. */
    CHARGES("charges", "Max active", 1),
    /** Base HP healed per kill (fractions accumulate). */
    LEECH("leech", "Base HP per kill", 0),
    /** Damage gained per soul; every enemy dying in range is one soul, up to SOUL_CAP. */
    SOULS("souls", "Damage per soul", 0, true),
    SOUL_CAP("soul_cap", "Max souls", 0),
    /** Kills non-boss enemies left below this HP fraction. */
    EXECUTE("execute", "Execute threshold", 0, true),
    /** Extra damage per hit as a fraction of the target's max HP (a fifth of it on bosses). */
    HP_PCT("hp_pct", "Max HP damage", 0, true),
    /** Enemies killed by the tower explode for this fraction of their max HP. */
    KILL_BLAST("kill_blast", "Corpse explosion", 0, true),
    SUPPORT_RANGE("support_range", "Aura range", 0, true),
    /** 0 or 1: the aura reaches every tower on the map. */
    GLOBAL_AURA("global_aura", "Global aura", 0),
    /** Support burst: attack speed and damage granted for RALLY_TIME seconds every cooldown. */
    RALLY_SPEED("rally_speed", "Rally speed", 0, true),
    RALLY_DAMAGE("rally_damage", "Rally damage", 0, true),
    RALLY_TIME("rally_time", "Rally seconds", 0),
    /** Fraction of stored mana paid when a wave is cleared, up to INTEREST_CAP. */
    INTEREST("interest", "Interest", 0, true),
    INTEREST_CAP("interest_cap", "Interest cap", 0),
    /** Aura damage per 100 stored mana (at most 400 counts). */
    WEALTH("wealth", "Aura damage per 100 mana", 0, true),
    /** Damage and aura gained for every wave cleared since the tower was built. */
    GROWTH("growth", "Growth per wave", 0, true),
    /** Base HP healed for every wave cleared. */
    REGROWTH("regrowth", "Base HP per wave", 0),

    // ---- v3.3 tower mechanics ----
    /** Seconds every hit stops the enemy in place (bosses: about a third). */
    STUN("stun", "Stun seconds", 0),
    /** Tiles around the tower it cannot aim at. */
    MIN_RANGE("min_range", "Dead zone", 0),
    /** Seconds a hit flyer is pulled down, so towers that cannot hit air can hit it. */
    GROUND("ground", "Grounding seconds", 0),
    /** Extra damage against flyers; towers with it aim at flyers first. */
    AIR_BONUS("air_bonus", "Damage vs flying", 0, true),
    /** Fire damage per second of a burning tar puddle, as a multiple of damage. Every third puddle lights itself; all of them at 5 or more. */
    IGNITE("ignite", "Tar fire", 0),
    /** Adjacent towers: each attack throws a reflected copy at another enemy for this fraction of its damage. */
    MIRROR("mirror", "Split shot damage", 0, true),
    /** Seconds an enemy must stay in the cold before it freezes. */
    CHILL("chill", "Seconds to freeze", 0),
    FREEZE_TIME("freeze_time", "Freeze seconds", 0),
    /** Heads at most; one more grows for every wave cleared. */
    HEADS("heads", "Max heads", 0),
    /** Seconds a skeleton or golem can hold the road before it breaks. */
    TOUGHNESS("toughness", "Blocker toughness", 0),
    /** Tiles two rods can be apart and still close their lightning fence. */
    FENCE("fence", "Fence length", 0),
    /** Armour removed for good by every hit. */
    ARMOR_STRIP("armor_strip", "Armor stripped", 0),
    /** Chance per hit of something odd happening. */
    LUCK("luck", "Odd luck", 0, true),
    /** Every Nth attack hits everything in range. */
    CRESCENDO("crescendo", "Big note every", 0),
    /** Tiles grabbed enemies are dragged back. */
    GRAB("grab", "Drag-back tiles", 0),
    /** Waves cleared before it hatches. */
    HATCH("hatch", "Waves to hatch", 0),
    /** Gold paid at the end of a won battle per mana stored. */
    GOLD_RATE("gold_rate", "Gold per stored mana", 0),
    /** Gold paid for every wave cleared. */
    GOLD_WAVE("gold_wave", "Gold per wave", 0),
    /** Day: attack speed for towers in range. */
    DAY_SPEED("day_speed", "Day speed", 0, true),
    /** Night: damage for towers in range. */
    NIGHT_DAMAGE("night_damage", "Night damage", 0, true);

    public final String key;
    public final String label;
    public final double defaultValue;
    /** Shown as a percentage in tooltips. */
    public final boolean fraction;

    private static final Map<String, Stat> BY_KEY = new HashMap<>();

    static {
        for (Stat s : values()) BY_KEY.put(s.key, s);
    }

    Stat(String key, String label, double defaultValue) {
        this(key, label, defaultValue, false);
    }

    Stat(String key, String label, double defaultValue, boolean fraction) {
        this.key = key;
        this.label = label;
        this.defaultValue = defaultValue;
        this.fraction = fraction;
    }

    public static Stat byKey(String key) {
        Stat s = BY_KEY.get(key);
        if (s == null) throw new IllegalArgumentException("unknown stat '" + key + "'");
        return s;
    }
}
