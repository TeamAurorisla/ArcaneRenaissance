package net.aurorisla.renaissance.arcane.mana;

/** Current balances, effective capacities, and overload countdown for one player. */
public record ManaSnapshot(double stable, double dynamic, double maxStable, double maxDynamic,
                           int overloadSecondsRemaining) {
    public ManaSnapshot(double stable, double dynamic, double maxStable, double maxDynamic) {
        this(stable, dynamic, maxStable, maxDynamic, 0);
    }

    public boolean overloaded() {
        return overloadSecondsRemaining > 0;
    }

    public double total() {
        return stable + dynamic;
    }

    public double current(ManaPool pool) {
        return switch (pool) {
            case STABLE -> stable;
            case DYNAMIC -> dynamic;
        };
    }

    public double capacity(ManaPool pool) {
        return switch (pool) {
            case STABLE -> maxStable;
            case DYNAMIC -> maxDynamic;
        };
    }
}
