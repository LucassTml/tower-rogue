package io.github.lucasstml.towerrogue.battle;

import io.github.lucasstml.towerrogue.content.PowerDef;

/**
 * Facts published on the battle {@link io.github.lucasstml.towerrogue.core.EventBus}.
 * {@link Hit} (damage about to be dealt) is also published and is mutable on purpose.
 */
public final class BattleEvents {
    private BattleEvents() {
    }

    public record EnemySpawned(Enemy enemy) {
    }

    public record EnemyKilled(Enemy enemy, Tower killer) {
    }

    /** Mutable: hooks may reduce {@link #damage} (e.g. a shield relic sets it to 0). */
    public static final class EnemyLeaked {
        public final Enemy enemy;
        public int damage;
        /** A boss at the gate ends the run whatever {@link #damage} says, unless something survives it. */
        public final boolean fatal;
        private boolean survived;

        EnemyLeaked(Enemy enemy, int damage, boolean fatal) {
            this.enemy = enemy;
            this.damage = damage;
            this.fatal = fatal;
        }

        /** For effects that explicitly outlive a fatal leak; {@link #damage} is dealt as usual afterwards. */
        public void survive(int damage) {
            this.damage = damage;
            survived = true;
        }

        public boolean survived() {
            return survived;
        }
    }

    public record WaveStarted(int index, boolean early) {
    }

    public record WaveCleared(int index) {
    }

    public record TowerBuilt(Tower tower) {
    }

    public record TowerSold(Tower tower) {
    }

    /** A tower gained a level or a specialization. */
    public record TowerUpgraded(Tower tower) {
    }

    /** Published once per simulation step, before anything moves. */
    public record Tick(long tick) {
    }

    /** Last word on a leak, after every hook changed its damage (damage caps, revives). */
    public record LeakResolved(EnemyLeaked leak) {
    }

    public record PowerCast(PowerDef power, double x, double y) {
    }

    /** A dying boss came back as another boss. */
    public record BossTransformed(Enemy from, Enemy into) {
    }
}
