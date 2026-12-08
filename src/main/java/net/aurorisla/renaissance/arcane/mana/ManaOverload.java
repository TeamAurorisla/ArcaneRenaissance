package net.aurorisla.renaissance.arcane.mana;

import java.math.BigDecimal;

final class ManaOverload {
    static final BigDecimal MAX_SHORTFALL = BigDecimal.valueOf(4);
    private static final double INITIAL_PENALTY = 4.0;
    private static final int TICKS_PER_SECOND = 20;
    private static final int HOLD_SECONDS = 30;
    private static final int RECOVERY_SECONDS = 30;
    static final int DURATION_TICKS = (HOLD_SECONDS + RECOVERY_SECONDS) * TICKS_PER_SECOND;

    private ManaOverload() {
    }

    static int secondsRemaining(int ticksRemaining) {
        return (ticksRemaining + TICKS_PER_SECOND - 1) / TICKS_PER_SECOND;
    }

    static double stableCapacityPenalty(int secondsRemaining) {
        return INITIAL_PENALTY * Math.min(secondsRemaining, RECOVERY_SECONDS) / RECOVERY_SECONDS;
    }
}
