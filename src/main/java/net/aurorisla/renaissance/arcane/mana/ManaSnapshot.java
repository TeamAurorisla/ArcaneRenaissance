package net.aurorisla.renaissance.arcane.mana;

/** Current balances and effective capacities for one player. */
public record ManaSnapshot(double stable, double dynamic, double maxStable, double maxDynamic) {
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
