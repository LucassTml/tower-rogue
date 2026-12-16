package io.github.lucasstml.towerrogue.battle;

import io.github.lucasstml.towerrogue.content.AttackKind;
import io.github.lucasstml.towerrogue.content.OnHitDef;
import io.github.lucasstml.towerrogue.content.Stat;
import io.github.lucasstml.towerrogue.content.StatSheet;
import io.github.lucasstml.towerrogue.content.TargetMode;
import io.github.lucasstml.towerrogue.content.TowerDef;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Runtime tower. Its {@link StatSheet} is recomputed by the battle whenever something that
 * could change it happens (placement, upgrade, synergy change), never per frame. Aura
 * buffs from support towers are the only per-tick values.
 */
public final class Tower {
    public final int id;
    public final TowerDef def;
    public final int cx, cy;
    public final boolean onRune;

    int level = 1;
    TowerDef.Branch branch;
    int invested;
    TargetMode targetMode;
    StatSheet stats;
    List<OnHitDef> onHit = List.of();
    double cooldown;
    double disabled;
    /** Facing angle in radians (cosmetic, but cheap to keep in the simulation). */
    public double aim;
    double auraDamage;
    double auraSpeed;
    double auraRange;
    /** Temporary buff from powers. */
    double boostDamage, boostSpeed, boostTime;
    /** Temporary attack slow from enemies (slime, wails). */
    double slowPct, slowTime;
    /** Attack speed granted by relic hooks, which keep it up to date themselves. */
    double hookSpeed;
    /** Waves cleared since it was built (growth). */
    int wavesGrown;
    int souls;
    private double spin;
    private double idle;
    private Enemy beamTarget;
    private int beamHits;
    private List<Enemy> beamTargets = List.of();
    /** Field towers: consecutive hits per enemy id and the time of the last one. Looked up only, never iterated. */
    private final Map<Integer, double[]> grips = new HashMap<>();
    int kills;
    double damageDealt;

    Tower(int id, TowerDef def, int cx, int cy, boolean onRune, int invested) {
        this.id = id;
        this.def = def;
        this.cx = cx;
        this.cy = cy;
        this.onRune = onRune;
        this.invested = invested;
        this.targetMode = def.defaultTarget();
        this.aim = -Math.PI / 2;
    }

    public double x() { return cx + 0.5; }
    public double y() { return cy + 0.5; }
    public int level() { return level; }
    public TowerDef.Branch branch() { return branch; }
    public int invested() { return invested; }
    public TargetMode targetMode() { return targetMode; }
    public StatSheet stats() { return stats; }
    public List<OnHitDef> onHit() { return onHit; }
    public double disabled() { return disabled; }
    public int kills() { return kills; }
    public double damageDealt() { return damageDealt; }
    public double auraDamage() { return auraDamage; }
    public double auraSpeed() { return auraSpeed; }
    public double range() { return stats.get(Stat.RANGE) * (1 + auraRange); }
    public double auraRange() { return auraRange; }
    public int souls() { return souls; }
    /** Current spin-up bonus to attack speed (0.5 = +50%). */
    public double spin() { return spin; }
    /** Enemies currently hit by the tower's beams, main target first (empty for other towers). */
    public List<Enemy> beamTargets() { return beamTargets; }
    /** 0..1, how far the beam has ramped up on its target. */
    public double beamHeat() {
        double max = stats.get(Stat.RAMP_MAX);
        return max <= 0 ? 0 : Math.min(1, beamHits * stats.get(Stat.RAMP) / max);
    }
    public boolean hitsAir() { return stats.flag(Stat.HIT_AIR); }

    public boolean isMaxLevel() {
        return level >= def.maxLevel();
    }

    public boolean providesAura() {
        return stats.get(Stat.SUPPORT_DAMAGE) > 0 || stats.get(Stat.SUPPORT_SPEED) > 0
                || stats.get(Stat.SUPPORT_RANGE) > 0 || stats.get(Stat.WEALTH) > 0;
    }

    /** Multiplier from growing with every cleared wave. */
    public double growth() {
        return 1 + stats.get(Stat.GROWTH) * wavesGrown;
    }

    /** Damage per hit including aura buffs. */
    public double effectiveDamage() {
        return stats.get(Stat.DAMAGE) * (1 + auraDamage + boostDamage) * growth() * (1 + stats.get(Stat.SOULS) * souls);
    }

    public double effectiveCooldown() {
        return stats.get(Stat.COOLDOWN) / (stats.get(Stat.ATTACK_SPEED) * (1 - slowPct) * Math.max(0.1, 1 + auraSpeed + boostSpeed + hookSpeed) * (1 + spin));
    }

    /** Rough damage per second for the UI (ignores splash/chains/effects). */
    public double estimatedDps() {
        if (def.kind() == AttackKind.SUPPORT || def.kind() == AttackKind.GENERATOR) return 0;
        double critFactor = 1 + stats.get(Stat.CRIT_CHANCE) * (stats.get(Stat.CRIT_MULT) - 1);
        double targets = multishot();
        return effectiveDamage() * critFactor * targets / effectiveCooldown();
    }

    private int multishot() {
        return def.kind() == AttackKind.PROJECTILE || def.kind() == AttackKind.SAW ? (int) stats.get(Stat.MULTISHOT) : 1;
    }

    /** Applies a temporary buff (the stronger one wins while both last). */
    public void boost(double damage, double speed, double seconds) {
        boostDamage = Math.max(boostDamage, damage);
        boostSpeed = Math.max(boostSpeed, speed);
        boostTime = Math.max(boostTime, seconds);
    }

    public void addHookSpeed(double delta) { hookSpeed += delta; }

    public double boostTime() { return boostTime; }

    /** Slows attacks by a fraction for a while (the stronger slow wins while both last). */
    public void slow(double pct, double seconds) {
        slowPct = Math.min(0.75, Math.max(slowPct, pct));
        slowTime = Math.max(slowTime, seconds);
    }

    public double slowTime() { return slowTime; }

    void update(Battle b, double dt) {
        if (boostTime > 0) {
            boostTime -= dt;
            if (boostTime <= 0) boostTime = boostDamage = boostSpeed = 0;
        }
        if (slowTime > 0 && (slowTime -= dt) <= 0) slowTime = slowPct = 0;
        if (disabled > 0) {
            disabled = Math.max(0, disabled - dt);
            return;
        }
        switch (def.kind()) {
            case SUPPORT -> rally(b, dt); // constant auras are applied by the battle
            case GENERATOR -> {
                if (b.state() != Battle.State.WAVE) return;
                cooldown -= dt;
                if (cooldown <= 0) {
                    cooldown += effectiveCooldown();
                    int amount = (int) Math.round(stats.get(Stat.INCOME));
                    b.addMana(amount);
                    b.emit(Fx.text(x(), y() - 0.4, "+" + amount, 0x5AB0FF));
                }
            }
            case TRAP -> layTrap(b, dt);
            case CLOUD -> {
                for (int i = b.countProjectiles(this); i < (int) stats.get(Stat.CHARGES); i++) b.addProjectile(Projectile.cloud(this, i));
            }
            default -> attack(b, dt);
        }
    }

    private void rally(Battle b, double dt) {
        double seconds = stats.get(Stat.RALLY_TIME);
        if (seconds <= 0 || b.state() != Battle.State.WAVE) return;
        cooldown -= dt;
        if (cooldown > 0) return;
        cooldown += effectiveCooldown();
        double power = stats.get(Stat.STATUS_POWER), r = range();
        b.emit(Fx.at(Fx.Type.PULSE, x(), y(), r, def.color()));
        for (Tower t : b.towers()) {
            if (t == this || Math.hypot(t.x() - x(), t.y() - y()) > r) continue;
            t.boost(stats.get(Stat.RALLY_DAMAGE) * power, stats.get(Stat.RALLY_SPEED) * power, seconds);
            b.emit(Fx.at(Fx.Type.SPAWN, t.x(), t.y(), 0.6, def.color()));
        }
    }

    private void layTrap(Battle b, double dt) {
        if (cooldown > 0) cooldown -= dt;
        if (cooldown > 0 || b.countProjectiles(this) >= (int) stats.get(Stat.CHARGES)) return;
        double[] spot = b.trapSpot(this);
        cooldown += effectiveCooldown();
        if (spot != null) b.addProjectile(Projectile.trap(this, spot[0], spot[1]));
    }

    private void attack(Battle b, double dt) {
        if (cooldown > 0) cooldown -= dt;
        if (cooldown > 0) return;
        List<Enemy> targets = b.targeting().select(this, b.enemies(), multishot());
        if (targets.isEmpty()) {
            cooldown = 0; // stay ready, fire the moment something enters range
            idle += dt;
            if (idle > 1) spin = 0;
            beamTarget = null;
            beamTargets = List.of();
            beamHits = 0;
            return;
        }
        idle = 0;
        if (def.kind() == AttackKind.SWARM && b.countProjectiles(this) >= (int) stats.get(Stat.CHARGES)) return;
        Enemy primary = targets.get(0);
        aim = Math.atan2(primary.y - y(), primary.x - x());
        cooldown += effectiveCooldown();
        spin = Math.min(stats.get(Stat.SPIN_MAX), spin + stats.get(Stat.SPIN));
        switch (def.kind()) {
            case PROJECTILE -> {
                for (Enemy t : targets) b.fireProjectile(this, t);
                b.emit(Fx.at(Fx.Type.MUZZLE, x() + Math.cos(aim) * 0.35, y() + Math.sin(aim) * 0.35, 0, def.color()));
            }
            case CHAIN -> chain(b, primary);
            case PULSE -> pulse(b);
            case BEAM -> beam(b, primary);
            case CONE -> cone(b);
            case LINE -> line(b);
            case FIELD -> field(b);
            case SAW -> {
                for (Enemy t : targets) b.throwSaw(this, Math.atan2(t.y - y(), t.x - x()));
            }
            case SWARM -> b.addProjectile(Projectile.bee(this));
            case VORTEX -> vortex(b);
            default -> { }
        }
    }

    private void chain(Battle b, Enemy first) {
        List<Enemy> hit = new ArrayList<>();
        double dmg = effectiveDamage();
        double fromX = x(), fromY = y() - 0.3;
        Enemy current = first;
        int jumps = (int) stats.get(Stat.CHAIN);
        double chainRange = stats.get(Stat.CHAIN_RANGE);
        for (int j = 0; j <= jumps && current != null; j++) {
            b.emit(Fx.line(Fx.Type.CHAIN, fromX, fromY, current.x, current.y, def.color()));
            fromX = current.x;
            fromY = current.y;
            hit.add(current);
            b.strike(this, current, dmg);
            dmg *= 0.85;
            current = b.targeting().nearestExcept(fromX, fromY, chainRange, hitsAir(), hit, b.enemies());
        }
    }

    private void pulse(Battle b) {
        double r = range();
        b.emit(Fx.at(Fx.Type.PULSE, x(), y(), Math.min(r, 9), def.color()));
        List<Enemy> inRange = b.targeting().allInRange(this, b.enemies());
        double dmg = effectiveDamage();
        for (Enemy e : inRange) b.strike(this, e, dmg);
    }

    /** Stays on its target while it can and hits harder the longer it does. */
    private void beam(Battle b, Enemy preferred) {
        if (beamTarget == null || !b.targeting().inRange(this, beamTarget) || beamTarget.invulnerable > 0) {
            beamTarget = preferred;
            beamHits = 0;
        }
        Enemy main = beamTarget;
        aim = Math.atan2(main.y - y(), main.x - x());
        List<Enemy> lit = new ArrayList<>();
        lit.add(main);
        int split = (int) stats.get(Stat.SPLIT);
        if (split > 0) {
            for (Enemy e : b.targeting().select(this, b.enemies(), split + 1)) {
                if (e != main && lit.size() <= split) lit.add(e);
            }
        }
        beamTargets = List.copyOf(lit);
        double dmg = effectiveDamage() * (1 + Math.min(stats.get(Stat.RAMP_MAX), beamHits * stats.get(Stat.RAMP)));
        beamHits++;
        double ox = x(), oy = y() - 0.4;
        for (Enemy e : lit) {
            double ex = e.x, ey = e.y;
            b.emit(new Fx(Fx.Type.BEAM, ox, oy, ex, ey, beamHeat(), def.color(), def.id()));
            b.strike(this, e, e == main ? dmg : dmg * 0.5);
            if (e == main) {
                ox = ex;
                oy = ey;
            }
        }
    }

    private void cone(Battle b) {
        double half = Math.toRadians(stats.get(Stat.CONE)) / 2, r = range();
        b.emit(new Fx(Fx.Type.CONE, x(), y(), x() + Math.cos(aim) * r, y() + Math.sin(aim) * r, half * 2, def.color(), def.id()));
        double dmg = effectiveDamage();
        for (Enemy e : b.targeting().allInRange(this, b.enemies())) {
            double off = Math.atan2(e.y - y(), e.x - x()) - aim;
            off = Math.abs(Math.atan2(Math.sin(off), Math.cos(off)));
            if (off <= half + 0.12) b.strike(this, e, dmg);
        }
    }

    private void line(Battle b) {
        double reach = 18, ux = Math.cos(aim), uy = Math.sin(aim), width = stats.get(Stat.SPLASH);
        b.emit(new Fx(Fx.Type.BEAM, x(), y() - 0.3, x() + ux * reach, y() + uy * reach, 1, def.color(), def.id()));
        double dmg = effectiveDamage();
        for (Enemy e : b.targeting().inRadius(x(), y(), reach, hitsAir() ? 2 : 0, b.enemies())) {
            double dx = e.x - x(), dy = e.y - y();
            if (dx * ux + dy * uy >= 0 && Math.abs(dx * uy - dy * ux) <= width + e.radius() * 0.5) b.strike(this, e, dmg);
        }
    }

    private void field(Battle b) {
        double dmg = effectiveDamage(), ramp = stats.get(Stat.RAMP), max = stats.get(Stat.RAMP_MAX);
        for (Enemy e : b.targeting().allInRange(this, b.enemies())) {
            double mult = 1;
            if (ramp > 0) {
                double[] grip = grips.computeIfAbsent(e.id, k -> new double[2]);
                if (b.time() - grip[1] > 1.5) grip[0] = 0;
                mult += Math.min(max, grip[0] * ramp);
                grip[0]++;
                grip[1] = b.time();
            }
            b.strike(this, e, dmg * mult);
        }
    }

    /** Opens on the enemy with the most company in range. */
    private void vortex(Battle b) {
        double r = stats.get(Stat.SPLASH), pull = stats.get(Stat.PULL);
        int layer = hitsAir() ? 2 : 0;
        Enemy best = null;
        int most = 0;
        for (Enemy e : b.targeting().allInRange(this, b.enemies())) {
            int n = b.targeting().inRadius(e.x, e.y, r, layer, b.enemies()).size();
            if (n > most) {
                most = n;
                best = e;
            }
        }
        if (best == null) return;
        double zx = best.x, zy = best.y, tick = 0.1;
        int[] count = {0};
        b.emit(Fx.at(Fx.Type.SHOCKWAVE, zx, zy, r, def.color()));
        b.addZone(new Zone(def.id(), zx, zy, r, def.color(), stats.get(Stat.LINGER), tick, bt -> {
            boolean crush = count[0]++ % 3 == 0;
            double dmg = effectiveDamage();
            for (Enemy e : bt.targeting().inRadius(zx, zy, r, layer, bt.enemies())) {
                bt.dragTowards(e, zx, zy, pull * tick);
                if (crush) bt.strike(this, e, dmg);
            }
        }, null));
    }
}
