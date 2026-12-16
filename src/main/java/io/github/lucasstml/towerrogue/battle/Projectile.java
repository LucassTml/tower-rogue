package io.github.lucasstml.towerrogue.battle;

import io.github.lucasstml.towerrogue.content.OnHitDef;
import io.github.lucasstml.towerrogue.content.Stat;

import java.util.ArrayList;
import java.util.List;

/**
 * Anything a tower puts on the field. Homing projectiles track their target; ground-targeted ones
 * (mortar) fly to a point predicted at launch and can miss fast enemies, which is the
 * intended trade-off for their huge splash. The other {@link Mode}s stay around longer: blades,
 * traps, bees and clouds are all drawn from their position like a normal shot.
 */
public final class Projectile {

    public enum Mode {
        /** Flies to its target and hits once (or bounces on). */
        SHOT,
        /** Blade: flies out in a straight line, cuts everything, returns to the tower. */
        SAW,
        /** Lies on the path until a ground enemy steps on it. */
        TRAP,
        /** Hunts enemies on its own and stings several times. */
        BEE,
        /** Drifts after enemies and strikes everything below it. */
        CLOUD
    }

    private static final double BOUNCE_RANGE = 2.2;
    private static final double BOUNCE_DAMAGE = 0.75;
    private static final double STING_PAUSE = 0.3;
    private static final double LINGER_TICK = 0.5;
    private static final double LINGER_DAMAGE = 0.25;

    public final Tower source;
    public final boolean homing;
    public final double splash;
    public final boolean crit;
    public final Mode mode;
    final double damage;
    final List<OnHitDef> onHit;
    final double speed;
    Enemy target;
    public double x, y;
    public final double startX, startY;
    public double tx, ty;
    public final double totalDistance;
    boolean alive = true;
    private final List<Enemy> hit = new ArrayList<>();
    private int charges;
    private double timer;
    private boolean returning;
    private int index;

    Projectile(Tower source, Enemy target, double damage, boolean crit, double speed, double splash,
               boolean homing, double tx, double ty) {
        this(Mode.SHOT, source, target, damage, crit, speed, splash, homing, source.x(), source.y() - 0.25, tx, ty);
        this.charges = (int) source.stats().get(Stat.BOUNCE);
    }

    private Projectile(Mode mode, Tower source, Enemy target, double damage, boolean crit, double speed, double splash,
                       boolean homing, double x, double y, double tx, double ty) {
        this.mode = mode;
        this.source = source;
        this.target = target;
        this.damage = damage;
        this.crit = crit;
        this.speed = speed;
        this.splash = splash;
        this.homing = homing;
        this.onHit = source.onHit();
        this.x = this.startX = x;
        this.y = this.startY = y;
        this.tx = tx;
        this.ty = ty;
        this.totalDistance = Math.max(0.01, Math.hypot(tx - x, ty - y));
    }

    static Projectile saw(Tower t, double angle, double reach, double damage, boolean crit) {
        return new Projectile(Mode.SAW, t, null, damage, crit, t.stats().get(Stat.PROJECTILE_SPEED), t.stats().get(Stat.SPLASH),
                true, t.x(), t.y(), t.x() + Math.cos(angle) * reach, t.y() + Math.sin(angle) * reach);
    }

    static Projectile trap(Tower t, double x, double y) {
        return new Projectile(Mode.TRAP, t, null, 0, false, 0, t.stats().get(Stat.SPLASH), true, x, y, x + 1, y);
    }

    static Projectile bee(Tower t) {
        Projectile p = new Projectile(Mode.BEE, t, null, 0, false, t.stats().get(Stat.PROJECTILE_SPEED), 0, true,
                t.x(), t.y() - 0.3, t.x(), t.y() - 1);
        p.charges = 1 + (int) t.stats().get(Stat.BOUNCE);
        return p;
    }

    static Projectile cloud(Tower t, int index) {
        Projectile p = new Projectile(Mode.CLOUD, t, null, 0, false, 0, t.stats().get(Stat.SPLASH), true,
                t.x(), t.y() - 0.8, t.x(), t.y() - 0.8);
        p.index = index;
        return p;
    }

    /** 0..1 progress of a ground-targeted shell, used by the renderer to draw an arc. */
    public double flightProgress() {
        double done = Math.hypot(x - startX, y - startY);
        return Math.min(1, done / totalDistance);
    }

    void update(Battle b, double dt) {
        if (!alive) return;
        switch (mode) {
            case SHOT -> updateShot(b, dt);
            case SAW -> updateSaw(b, dt);
            case TRAP -> updateTrap(b);
            case BEE -> updateBee(b, dt);
            case CLOUD -> updateCloud(b, dt);
        }
    }

    /** Moves towards (tx, ty); true on arrival. */
    private boolean advance(double step) {
        double dx = tx - x, dy = ty - y;
        double d = Math.sqrt(dx * dx + dy * dy);
        if (d <= step) {
            x = tx;
            y = ty;
            return true;
        }
        x += dx / d * step;
        y += dy / d * step;
        return false;
    }

    // ------------------------------------------------------------------ shots

    private void updateShot(Battle b, double dt) {
        if (homing && target != null && target.alive) {
            tx = target.x;
            ty = target.y;
        }
        if (advance(speed * dt)) impact(b);
    }

    private void impact(Battle b) {
        alive = false;
        if (splash > 0) {
            boolean air = target != null && target.flying();
            b.emit(Fx.at(Fx.Type.EXPLOSION, x, y, splash, source.def.color()));
            int layer = air ? 1 : 0;
            for (Enemy e : b.targeting().inRadius(x, y, splash, layer, b.enemies())) {
                b.strike(source, e, damage, crit, onHit);
            }
            linger(b);
        } else if (homing && target != null && target.alive) {
            b.strike(source, target, damage, crit, onHit);
        } else {
            // Homing target died mid-flight, or a ground shell landed: hit whatever is right there.
            List<Enemy> near = b.targeting().inRadius(x, y, 0.3, source.hitsAir() ? 2 : 0, b.enemies());
            if (!near.isEmpty()) b.strike(source, near.get(0), damage, crit, onHit);
        }
        if (homing && charges > 0) bounce(b);
    }

    private void bounce(Battle b) {
        if (target != null) hit.add(target);
        Enemy next = b.targeting().nearestExcept(x, y, BOUNCE_RANGE, source.hitsAir(), hit, b.enemies());
        if (next == null) return;
        Projectile p = new Projectile(Mode.SHOT, source, next, damage * BOUNCE_DAMAGE, crit, speed, splash, true, x, y, next.x, next.y);
        p.charges = charges - 1;
        p.hit.addAll(hit);
        b.addProjectile(p);
    }

    private void linger(Battle b) {
        double seconds = source.stats().get(Stat.LINGER);
        if (seconds <= 0) return;
        double zx = x, zy = y;
        int layer = source.hitsAir() ? 2 : 0;
        b.addZone(new Zone(source.def.id(), zx, zy, splash, source.def.color(), seconds, LINGER_TICK, bt -> {
            for (Enemy e : bt.targeting().inRadius(zx, zy, splash, layer, bt.enemies())) {
                bt.strike(source, e, damage * LINGER_DAMAGE, false, onHit);
            }
        }, null));
    }

    // ------------------------------------------------------------------ blades, traps, bees, clouds

    private void updateSaw(Battle b, double dt) {
        boolean arrived = advance(speed * dt);
        for (Enemy e : b.targeting().inRadius(x, y, splash, source.hitsAir() ? 2 : 0, b.enemies())) {
            if (hit.contains(e)) continue;
            hit.add(e);
            b.strike(source, e, damage, crit, onHit);
        }
        if (!arrived) return;
        if (returning) {
            alive = false;
            return;
        }
        returning = true;
        hit.clear();
        tx = source.x();
        ty = source.y();
    }

    private void updateTrap(Battle b) {
        if (b.targeting().inRadius(x, y, 0.15, 0, b.enemies()).isEmpty()) return;
        alive = false;
        b.emit(Fx.at(Fx.Type.EXPLOSION, x, y, splash, source.def.color()));
        double dmg = source.effectiveDamage();
        for (Enemy e : b.targeting().inRadius(x, y, splash, 0, b.enemies())) b.strike(source, e, dmg);
    }

    private void updateBee(Battle b, double dt) {
        timer -= dt;
        if (target == null || !target.alive) {
            target = b.targeting().nearestExcept(x, y, 99, source.hitsAir(), hit, b.enemies());
            if (target == null && !hit.isEmpty()) {
                // Only already stung enemies are left: sting them again.
                hit.clear();
                return;
            }
        }
        if (target == null) {
            if (timer < -3) alive = false; // nobody left to chase: go home
            return;
        }
        tx = target.x;
        ty = target.y;
        if (!advance(speed * dt) || timer > 0) return;
        timer = STING_PAUSE;
        b.strike(source, target, source.effectiveDamage());
        hit.clear();
        hit.add(target);
        target = null;
        if (--charges <= 0) alive = false;
    }

    private void updateCloud(Battle b, double dt) {
        int clouds = (int) source.stats().get(Stat.CHARGES);
        if (index >= clouds) {
            alive = false;
            return;
        }
        if (source.disabled() > 0) return;
        timer -= dt;
        List<Enemy> prey = b.targeting().select(source, b.enemies(), clouds);
        if (prey.isEmpty()) {
            tx = source.x();
            ty = source.y() - 0.8;
        } else {
            Enemy e = prey.get(Math.min(index, prey.size() - 1));
            tx = e.x;
            ty = e.y;
        }
        advance(source.stats().get(Stat.PROJECTILE_SPEED) * dt);
        if (timer > 0) return;
        double r = source.stats().get(Stat.SPLASH);
        List<Enemy> below = b.targeting().inRadius(x, y, r, source.hitsAir() ? 2 : 0, b.enemies());
        if (below.isEmpty()) return;
        timer = source.effectiveCooldown();
        b.emit(Fx.at(Fx.Type.PULSE, x, y, r, source.def.color()));
        double dmg = source.effectiveDamage();
        for (Enemy e : below) {
            b.emit(Fx.line(Fx.Type.CHAIN, x, y - 0.6, e.x, e.y, source.def.color()));
            b.strike(source, e, dmg);
        }
    }
}
