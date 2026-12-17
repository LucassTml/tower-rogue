package io.github.lucasstml.towerrogue.content;

/** How a tower turns its stats into an effect on the battlefield. */
public enum AttackKind {
    /** Fires projectiles (homing or ground-targeted), optionally with splash and multishot. */
    PROJECTILE,
    /** Instant hit that jumps between nearby enemies. */
    CHAIN,
    /** Instant area pulse that hits every enemy in range. */
    PULSE,
    /** Continuous beam locked on one target; made for ramping and draining. */
    BEAM,
    /** Instant hit on everything inside a cone in front of the tower. */
    CONE,
    /** Instant shot that pierces every enemy on a straight line. */
    LINE,
    /** Quiet area: ticks on every enemy inside its range, no burst. */
    FIELD,
    /** Lays traps on the path in range; they stock up between waves. */
    TRAP,
    /** Thrown blade that flies through enemies and comes back. */
    SAW,
    /** Releases hunters that chase enemies and sting several times. */
    SWARM,
    /** Keeps a cloud that drifts after enemies and strikes below itself. */
    CLOUD,
    /** Opens a vortex on the densest group in range and drags enemies into it. */
    VORTEX,
    /** Spills tar puddles on the road that slow; fire sets them ablaze. */
    TAR,
    /** Sends a cart rolling back up the road through everything, exploding at the end. */
    CART,
    /** Raises enemies dying in range as skeletons that walk back up the road and fight. */
    NECRO,
    /** Zaps the nearest enemy; two rods in reach close a lightning fence between them. */
    FENCE,
    /** Sends clay golems up the road that block enemies until broken. */
    FORGE,
    /** Marks the densest group in range; it erupts a moment later. */
    GEYSER,
    /** Grabs enemies and drags them back along the road. */
    GRAB,
    /** Day/night shrine: speeds towers by day, empowers them and strikes by night. */
    MOON,
    /** Does nothing until it hatches, then a dragon circles it breathing fire. */
    EGG,
    /** No attack; buffs nearby towers (constantly, or in rallying bursts). */
    SUPPORT,
    /** No attack; generates mana while a wave is running. */
    GENERATOR
}
