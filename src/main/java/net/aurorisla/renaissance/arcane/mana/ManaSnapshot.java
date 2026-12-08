package net.aurorisla.renaissance.arcane.mana;

/**
 * Current balances, effective capacities, and overload countdown for one player.
 */
public record ManaSnapshot(double stable, double dynamic, double maxStable, double maxDynamic,
                           int overloadSecondsRemaining) {
    public ManaSnapshot(double stable, double dynamic, double maxStable, double maxDynamic) {
        this(stable, dynamic, maxStable, maxDynamic, 0);
    }

    public boolean overloaded() {
        return this.overloadSecondsRemaining > 0;
    }

    public double total() {
        return this.stable + this.dynamic;
    }

    public double current(ManaPool pool) {
        return switch (pool) {
            case STABLE -> this.stable;
            case DYNAMIC -> this.dynamic;
        };
    }

    public double capacity(ManaPool pool) {
        return switch (pool) {
            case STABLE -> this.maxStable;
            case DYNAMIC -> this.maxDynamic;
        };
    }
}
