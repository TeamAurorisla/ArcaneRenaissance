package net.aurorisla.renaissance.arcane.momentum;

import net.aurorisla.renaissance.arcane.registry.ARAttachments;
import net.minecraft.server.level.ServerPlayer;

/**
 * Server-side momentum rules. Gain, decay and the damage curve are prototype values; the design
 * only fixes the range, the epic gate and the 12-point neutral line.
 */
public final class MomentumManager {
    public static final int EPIC_THRESHOLD = 4;
    public static final int NEUTRAL = 12;

    private MomentumManager() {
    }

    public static int value(ServerPlayer player) {
        return player.getData(ARAttachments.MOMENTUM).value;
    }

    public static void set(ServerPlayer player, int value) {
        MomentumData data = player.getData(ARAttachments.MOMENTUM);
        data.value = Math.clamp(value, 0, MomentumData.MAX);
        data.idleTicks = 0;
        data.decayTicks = 0;
    }

    /**
     * Grows the idle counter and drops one point per interval after the delay.
     */
    public static void tick(ServerPlayer player) {
        MomentumData data = player.getData(ARAttachments.MOMENTUM);
        if (data.value <= 0) {
            data.idleTicks = 0;
            data.decayTicks = 0;
            return;
        }
        if (data.idleTicks < MomentumData.IDLE_BEFORE_DECAY) {
            ++data.idleTicks;
            return;
        }
        if (++data.decayTicks >= MomentumData.DECAY_INTERVAL) {
            data.decayTicks = 0;
            --data.value;
        }
    }

    /**
     * Applies the post-cast rule: epic casts spend everything, other casts add one point.
     */
    public static void onCast(ServerPlayer player, boolean epic) {
        MomentumData data = player.getData(ARAttachments.MOMENTUM);
        data.idleTicks = 0;
        data.decayTicks = 0;
        data.value = epic ? 0 : Math.min(MomentumData.MAX, data.value + 1);
    }

    /**
     * 12 points is neutral, 20 caps at +25%, 0 floors at -50%.
     */
    public static double damageMultiplier(int value) {
        if (value >= NEUTRAL) {
            double ratio = (value - NEUTRAL) / (double) (MomentumData.MAX - NEUTRAL);
            return 1.0 + 0.25 * ratio;
        }
        double ratio = (NEUTRAL - value) / (double) NEUTRAL;
        return 1.0 - 0.5 * ratio;
    }
}
