package net.aurorisla.renaissance.arcane.mana;

import java.math.BigDecimal;

import javax.annotation.Nullable;

import net.aurorisla.renaissance.arcane.event.mana.ManaChangedEvent;
import net.aurorisla.renaissance.arcane.event.mana.ManaGainEvent;
import net.aurorisla.renaissance.arcane.mana.ManaData.Balances;
import net.aurorisla.renaissance.arcane.network.ManaStatePayload;
import net.aurorisla.renaissance.arcane.registry.ManaAttachments;
import net.aurorisla.renaissance.arcane.registry.ManaAttributes;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;

public final class ManaManager {
    private static final int REGEN_INTERVAL = 20;
    private static final double BASE_STABLE_REGEN_PER_SECOND = 1.0;
    private static final ManaGainContext NATURAL_REGEN =
            new ManaGainContext(ManaGainContext.Source.NATURAL_REGEN, null, null);

    private ManaManager() {}

    /** Reads a player's balances and capacities on the server thread. */
    public static ManaSnapshot snapshot(ServerPlayer player) {
        ManaData mana = player.getExistingDataOrNull(ManaAttachments.MANA);
        double maxStable = player.getAttributeValue(ManaAttributes.MAX_STABLE);
        double maxDynamic = player.getAttributeValue(ManaAttributes.MAX_DYNAMIC);
        if (mana == null) {
            return new ManaSnapshot(maxStable, 0.0, maxStable, maxDynamic);
        }
        return new ManaSnapshot(Math.min(mana.balances.stable(), maxStable),
                Math.min(mana.balances.dynamic(), maxDynamic), maxStable, maxDynamic);
    }

    /** Applies a gain on the server thread and returns the amount actually added. */
    public static double gain(ServerPlayer player, ManaPool pool, double amount, ManaGainContext context) {
        if (!player.isAlive() || !isPositiveFinite(amount)) {
            return 0.0;
        }
        ManaData mana = player.getData(ManaAttachments.MANA);
        ManaSnapshot before = reconcileCapacity(player, mana);
        if (before.current(pool) >= before.capacity(pool)) {
            return 0.0;
        }

        var event = NeoForge.EVENT_BUS.post(new ManaGainEvent.Pre(player, pool, amount, context));
        if (event.isCanceled() || !isPositiveFinite(event.getAmount()) || !player.isAlive()) {
            return 0.0;
        }

        before = reconcileCapacity(player, mana);
        double current = before.current(pool);
        double next = Math.min(current + event.getAmount(), before.capacity(pool));
        if (next <= current) {
            return 0.0;
        }

        updateBalance(player, mana, pool, before, next, ManaChangedEvent.Reason.GAIN, context);
        return next - current;
    }

    /** Sets one balance on the server thread, subject to its effective capacity. */
    public static ManaSnapshot set(ServerPlayer player, ManaPool pool, double amount) {
        if (!Double.isFinite(amount) || amount < 0.0) {
            throw new IllegalArgumentException("Mana amount must be finite and nonnegative");
        }
        if (!player.isAlive()) {
            return snapshot(player);
        }
        ManaData mana = player.getData(ManaAttachments.MANA);
        ManaSnapshot before = reconcileCapacity(player, mana);
        double next = Math.max(0.0, Math.min(amount, before.capacity(pool)));
        if (next != before.current(pool)) {
            updateBalance(player, mana, pool, before, next, ManaChangedEvent.Reason.SET, null);
        }
        return snapshot(player);
    }

    /** Removes up to the requested amount from one pool and returns the amount removed. */
    public static double deduct(ServerPlayer player, ManaPool pool, double amount) {
        if (!player.isAlive() || !isPositiveFinite(amount)) {
            return 0.0;
        }
        ManaSnapshot before = snapshot(player);
        double current = before.current(pool);
        double next = Math.max(0.0, current - amount);
        if (next >= current) {
            return 0.0;
        }
        updateBalance(player, player.getData(ManaAttachments.MANA), pool, before, next,
                ManaChangedEvent.Reason.DEDUCT, null);
        return current - next;
    }

    /** Checks whether the current pools can pay the amount in the specified order on the server thread. */
    public static boolean canConsume(ServerPlayer player, double amount, ManaPool first) {
        return player.isAlive() && remainingAfterConsumption(snapshot(player), amount, first) != null;
    }

    /** Pays the entire amount on the server thread or leaves both balances unchanged. */
    public static boolean consume(ServerPlayer player, double amount, ManaPool first) {
        if (!player.isAlive()) {
            return false;
        }
        ManaSnapshot before = snapshot(player);
        Balances remaining = remainingAfterConsumption(before, amount, first);
        if (remaining == null) {
            return false;
        }
        if (amount > 0.0) {
            updateBalances(player, player.getData(ManaAttachments.MANA), before, remaining,
                    ManaChangedEvent.Reason.CONSUME, null);
        }
        return true;
    }

    public static void tick(ServerPlayer player) {
        ManaData mana = player.getData(ManaAttachments.MANA);
        reconcileCapacity(player, mana);
        if (++mana.regenTicks >= REGEN_INTERVAL) {
            mana.regenTicks = 0;
            double rate = player.getAttributeValue(ManaAttributes.STABLE_REGEN_RATE);
            gain(player, ManaPool.STABLE, BASE_STABLE_REGEN_PER_SECOND * rate, NATURAL_REGEN);
        }
        ManaSnapshot current = snapshot(player);
        if (!current.equals(mana.lastSent)) {
            ManaStatePayload.sendTo(player, current);
            mana.lastSent = current;
        }
    }

    public static void requestSnapshot(ServerPlayer player) {
        ManaData mana = player.getExistingDataOrNull(ManaAttachments.MANA);
        if (mana != null) {
            mana.lastSent = null;
        }
    }

    public static void resetOnDeath(ServerPlayer player) {
        // The next live player tick initializes the balances after equipment updates.
        player.removeData(ManaAttachments.MANA);
    }

    private static void updateBalance(ServerPlayer player, ManaData mana, ManaPool pool, ManaSnapshot before,
                                      double amount, ManaChangedEvent.Reason reason, @Nullable ManaGainContext context) {
        Balances updated = switch (pool) {
            case STABLE -> new Balances(amount, before.dynamic());
            case DYNAMIC -> new Balances(before.stable(), amount);
        };
        updateBalances(player, mana, before, updated, reason, context);
    }

    private static void updateBalances(ServerPlayer player, ManaData mana, ManaSnapshot before, Balances updated,
                                       ManaChangedEvent.Reason reason, @Nullable ManaGainContext context) {
        mana.balances = updated;
        NeoForge.EVENT_BUS.post(new ManaChangedEvent(player, before, snapshot(player), reason, context));
    }

    @Nullable
    private static Balances remainingAfterConsumption(ManaSnapshot before, double amount, ManaPool first) {
        if (!Double.isFinite(amount) || amount < 0.0) {
            return null;
        }

        boolean stableFirst = switch (first) {
            case STABLE -> true;
            case DYNAMIC -> false;
        };
        double firstBalance = stableFirst ? before.stable() : before.dynamic();
        double secondBalance = stableFirst ? before.dynamic() : before.stable();
        // Compare the decimal values of the doubles so a cost of 0.9 can use 0.3 and 0.6 exactly.
        BigDecimal cost = BigDecimal.valueOf(amount);
        BigDecimal primary = BigDecimal.valueOf(firstBalance);
        BigDecimal secondary = BigDecimal.valueOf(secondBalance);
        BigDecimal fromFirst = primary.min(cost);
        BigDecimal fromSecond = cost.subtract(fromFirst);
        if (fromSecond.compareTo(secondary) > 0) {
            return null;
        }

        double firstAfter = primary.subtract(fromFirst).doubleValue();
        double secondAfter = secondary.subtract(fromSecond).doubleValue();
        if (amount > 0.0 && firstAfter == firstBalance && secondAfter == secondBalance) {
            return null;
        }
        return stableFirst ? new Balances(firstAfter, secondAfter) : new Balances(secondAfter, firstAfter);
    }

    private static ManaSnapshot reconcileCapacity(ServerPlayer player, ManaData mana) {
        ManaSnapshot current = snapshot(player);
        var limited = new Balances(current.stable(), current.dynamic());
        if (!limited.equals(mana.balances)) {
            Balances previous = mana.balances;
            mana.balances = limited;
            if (mana.lastSent != null) {
                var before = new ManaSnapshot(previous.stable(), previous.dynamic(),
                        mana.lastSent.maxStable(), mana.lastSent.maxDynamic());
                NeoForge.EVENT_BUS.post(new ManaChangedEvent(player, before, current,
                        ManaChangedEvent.Reason.CAPACITY_CLAMP, null));
                return snapshot(player);
            }
        }
        return current;
    }

    private static boolean isPositiveFinite(double amount) {
        return Double.isFinite(amount) && amount > 0.0;
    }
}
