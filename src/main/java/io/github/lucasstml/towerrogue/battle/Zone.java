package io.github.lucasstml.towerrogue.battle;

import java.util.function.Consumer;

/**
 * A lasting area on the battlefield (poison cloud, ice patch, black hole...). It calls its effect
 * every {@code interval} seconds and an optional one when it expires. A zone with radius 0 is just
 * a timer, used for delayed strikes. The renderer can read every public field.
 */
public final class Zone {
    /** Tower or power id that made the zone. */
    public final String id;
    public final double x, y, radius;
    public final int color;
    public final double duration;
    private final double interval;
    private final Consumer<Battle> onTick;
    private final Consumer<Battle> onEnd;
    private double age;
    private double next;
    private boolean ended;

    public Zone(String id, double x, double y, double radius, int color, double duration, double interval,
                Consumer<Battle> onTick, Consumer<Battle> onEnd) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.color = color;
        this.duration = duration;
        this.interval = Math.max(Battle.DT, interval);
        this.onTick = onTick;
        this.onEnd = onEnd;
    }

    /** Removes the zone at the next update, without its end effect. */
    public void end() {
        ended = true;
    }

    public boolean ended() {
        return ended || age >= duration;
    }

    public double age() {
        return age;
    }

    /** 1 when fresh, 0 when it is about to vanish. */
    public double remainingFraction() {
        return duration <= 0 ? 0 : Math.max(0, 1 - age / duration);
    }

    /** Returns false once the zone has expired. */
    boolean update(Battle b, double dt) {
        if (ended) return false;
        while (next <= age + 1e-9 && next < duration - 1e-9) {
            next += interval;
            onTick.accept(b);
        }
        age += dt;
        if (age < duration) return true;
        if (onEnd != null) onEnd.accept(b);
        return false;
    }
}
