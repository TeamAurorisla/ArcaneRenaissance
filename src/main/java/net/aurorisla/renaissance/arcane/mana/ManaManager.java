package net.aurorisla.renaissance.arcane.mana;

import net.aurorisla.renaissance.arcane.event.mana.ManaChangedEvent;
import net.aurorisla.renaissance.arcane.event.mana.ManaGainEvent;
import net.aurorisla.renaissance.arcane.mana.ManaData.Balances;
import net.aurorisla.renaissance.arcane.network.ManaStatePayload;
import net.aurorisla.renaissance.arcane.registry.ARAttachments;
import net.aurorisla.renaissance.arcane.registry.ARAttributes;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;

import javax.annotation.Nullable;
import java.math.BigDecimal;

public final class ManaManager {
    private static final int REGEN_INTERVAL = 20;
    private static final double BASE_STABLE_REGEN_PER_SECOND = 1.0;
    private static final ManaGainContext NATURAL_REGEN =
            new ManaGainContext(ManaGainContext.Source.NATURAL_REGEN, null, null);

    private ManaManager() {
    }

    /**
     * Reads a player's balances and capacities on the server thread.
     */
    public static ManaSnapshot snapshot(ServerPlayer player) {
        ManaData mana = player.getExistingDataOrNull(ARAttachments.MANA);
        int overloadSeconds = mana == null ? 0 : ManaOverload.secondsRemaining(mana.overloadTicksRemaining);
        double maxStable = Math.max(0.0, player.getAttributeValue(ARAttributes.MAX_STABLE)
                - ManaOverload.stableCapacityPenalty(overloadSeconds));
        double maxDynamic = player.getAttributeValue(ARAttributes.MAX_DYNAMIC);
        if (mana == null || mana.refillOnRespawn) {
            return new ManaSnapshot(maxStable, 0.0, maxStable, maxDynamic, overloadSeconds);
        }
        return new ManaSnapshot(Math.min(mana.balances.stable(), maxStable),
                Math.min(mana.balances.dynamic(), maxDynamic), maxStable, maxDynamic, overloadSeconds);
    }

    /**
     * Returns whether the server is tracking an active overload for this player.
     */
    public static boolean isOverloaded(ServerPlayer player) {
        ManaData mana = player.getExistingDataOrNull(ARAttachments.MANA);
        return mana != null && mana.overloadTicksRemaining > 0;
    }

    /**
     * Applies a gain on the server thread and returns the amount actually added.
     */
    public static double gain(ServerPlayer player, ManaPool pool, double amount, ManaGainContext context) {
        if (!canChangeMana(player) || !isPositiveFinite(amount)) {
            return 0.0;
        }
        ManaData mana = player.getData(ARAttachments.MANA);
        ManaSnapshot before = reconcileCapacity(player, mana);
        if (before.current(pool) >= before.capacity(pool)) {
            return 0.0;
        }

        ManaGainEvent.Pre event = NeoForge.EVENT_BUS.post(new ManaGainEvent.Pre(player, pool, amount, context));
        if (event.isCanceled() || !isPositiveFinite(event.getAmount()) || !canChangeMana(player)) {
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

    /**
     * Sets one balance on the server thread, subject to its effective capacity.
     */
    public static ManaSnapshot set(ServerPlayer player, ManaPool pool, double amount) {
        if (!Double.isFinite(amount) || amount < 0.0) {
            throw new IllegalArgumentException("Mana amount must be finite and nonnegative");
        }
        if (!canChangeMana(player)) {
            return snapshot(player);
        }
        ManaData mana = player.getData(ARAttachments.MANA);
        ManaSnapshot before = reconcileCapacity(player, mana);
        double next = Math.max(0.0, Math.min(amount, before.capacity(pool)));
        if (next != before.current(pool)) {
            updateBalance(player, mana, pool, before, next, ManaChangedEvent.Reason.SET, null);
        }
        return snapshot(player);
    }

    /**
     * Removes up to the requested amount from one pool and returns the amount removed.
     */
    public static double deduct(ServerPlayer player, ManaPool pool, double amount) {
        if (!canChangeMana(player) || !isPositiveFinite(amount)) {
            return 0.0;
        }
        ManaSnapshot before = snapshot(player);
        double current = before.current(pool);
        double next = Math.max(0.0, current - amount);
        if (next >= current) {
            return 0.0;
        }
        updateBalance(player, player.getData(ARAttachments.MANA), pool, before, next,
                ManaChangedEvent.Reason.DEDUCT, null);
        return current - next;
    }

    /**
     * Checks whether the current pools can pay the amount in the specified order on the server thread.
     */
    public static boolean canConsume(ServerPlayer player, double amount, ManaPool first) {
        return previewConsumption(player, amount, first, OverloadPolicy.NORMAL_ONLY) == ManaPaymentResult.NORMAL;
    }

    /**
     * Pays the entire amount on the server thread or leaves both balances unchanged.
     */
    public static boolean consume(ServerPlayer player, double amount, ManaPool first) {
        return consume(player, amount, first, OverloadPolicy.NORMAL_ONLY) == ManaPaymentResult.NORMAL;
    }

    /**
     * Evaluates payment and overload on the server thread without changing player state.
     */
    public static ManaPaymentResult previewConsumption(ServerPlayer player, double amount, ManaPool first,
                                                       OverloadPolicy policy) {
        return canChangeMana(player) ? planConsumption(snapshot(player), amount, first, policy).result()
                : ManaPaymentResult.INVALID;
    }

    /**
     * Rechecks and commits a normal or explicitly overload-enabled payment on the server thread.
     */
    public static ManaPaymentResult consume(ServerPlayer player, double amount, ManaPool first, OverloadPolicy policy) {
        if (!canChangeMana(player)) {
            return ManaPaymentResult.INVALID;
        }
        ManaSnapshot before = snapshot(player);
        Payment payment = planConsumption(before, amount, first, policy);
        if (amount > 0.0 && payment.remaining() != null) {
            ManaData mana = player.getData(ARAttachments.MANA);
            if (payment.result() == ManaPaymentResult.OVERLOADED) {
                mana.overloadTicksRemaining = ManaOverload.DURATION_TICKS;
                updateBalances(player, mana, before, payment.remaining(), ManaChangedEvent.Reason.OVERLOAD, null);
            } else {
                updateBalances(player, mana, before, payment.remaining(), ManaChangedEvent.Reason.CONSUME, null);
            }
        }
        return payment.result();
    }

    public static void tick(ServerPlayer player) {
        ManaData mana = player.getData(ARAttachments.MANA);
        if (mana.refillOnRespawn) {
            mana.balances = new Balances(snapshot(player).maxStable(), 0.0);
            mana.refillOnRespawn = false;
        } else if (mana.overloadTicksRemaining > 0) {
            --mana.overloadTicksRemaining;
        }
        reconcileCapacity(player, mana);
        if (++mana.regenTicks >= REGEN_INTERVAL) {
            mana.regenTicks = 0;
            double rate = player.getAttributeValue(ARAttributes.STABLE_REGEN_RATE);
            gain(player, ManaPool.STABLE, BASE_STABLE_REGEN_PER_SECOND * rate, NATURAL_REGEN);
        }
        ManaSnapshot current = snapshot(player);
        if (!current.equals(mana.lastSent)) {
            ManaStatePayload.sendTo(player, current);
            ManaResourceBridge.mirror(player, current);
            mana.lastSent = current;
        }
    }

    public static void requestSnapshot(ServerPlayer player) {
        ManaData mana = player.getExistingDataOrNull(ARAttachments.MANA);
        if (mana != null) {
            mana.lastSent = null;
        }
    }

    public static void resetOnDeath(ServerPlayer player) {
        // The next live player tick initializes the balances after equipment updates.
        ManaData mana = player.getData(ARAttachments.MANA);
        mana.refillOnRespawn = true;
        mana.regenTicks = 0;
        mana.lastSent = null;
    }

    public static void copyOverloadOnDeath(ServerPlayer original, ServerPlayer player) {
        ManaData previous = original.getExistingDataOrNull(ARAttachments.MANA);
        ManaData mana = player.getData(ARAttachments.MANA);
        mana.overloadTicksRemaining = previous == null ? 0 : previous.overloadTicksRemaining;
        resetOnDeath(player);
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

    private static Payment planConsumption(ManaSnapshot before, double amount, ManaPool first, OverloadPolicy policy) {
        if (!Double.isFinite(amount) || amount < 0.0) {
            return new Payment(ManaPaymentResult.INVALID, null);
        }

        BigDecimal cost = BigDecimal.valueOf(amount);
        Balances remaining = remainingAfterConsumption(before, cost, first);
        if (remaining != null) {
            return new Payment(ManaPaymentResult.NORMAL, remaining);
        }

        BigDecimal shortfall = cost.subtract(BigDecimal.valueOf(before.stable())).subtract(BigDecimal.valueOf(before.dynamic()));
        if (shortfall.signum() <= 0) {
            return new Payment(ManaPaymentResult.INVALID, null);
        }
        if (policy != OverloadPolicy.ALLOW_OVERLOAD || shortfall.compareTo(ManaOverload.MAX_SHORTFALL) > 0) {
            return new Payment(ManaPaymentResult.INSUFFICIENT, null);
        }
        if (before.overloaded()) {
            return new Payment(ManaPaymentResult.OVERLOAD_ACTIVE, null);
        }
        return new Payment(ManaPaymentResult.OVERLOADED, new Balances(0.0, 0.0));
    }

    @Nullable
    private static Balances remainingAfterConsumption(ManaSnapshot before, BigDecimal cost, ManaPool first) {
        boolean stableFirst = switch (first) {
            case STABLE -> true;
            case DYNAMIC -> false;
        };
        double firstBalance = stableFirst ? before.stable() : before.dynamic();
        double secondBalance = stableFirst ? before.dynamic() : before.stable();
        // Compare the decimal values of the doubles so a cost of 0.9 can use 0.3 and 0.6 exactly.
        BigDecimal primary = BigDecimal.valueOf(firstBalance);
        BigDecimal secondary = BigDecimal.valueOf(secondBalance);
        BigDecimal fromFirst = primary.min(cost);
        BigDecimal fromSecond = cost.subtract(fromFirst);
        if (fromSecond.compareTo(secondary) > 0) {
            return null;
        }

        double firstAfter = primary.subtract(fromFirst).doubleValue();
        double secondAfter = secondary.subtract(fromSecond).doubleValue();
        if (cost.signum() > 0 && firstAfter == firstBalance && secondAfter == secondBalance) {
            return null;
        }
        return stableFirst ? new Balances(firstAfter, secondAfter) : new Balances(secondAfter, firstAfter);
    }

    private static ManaSnapshot reconcileCapacity(ServerPlayer player, ManaData mana) {
        ManaSnapshot current = snapshot(player);
        Balances limited = new Balances(current.stable(), current.dynamic());
        if (!limited.equals(mana.balances)) {
            Balances previous = mana.balances;
            mana.balances = limited;
            if (mana.lastSent != null) {
                ManaSnapshot before = new ManaSnapshot(previous.stable(), previous.dynamic(),
                        mana.lastSent.maxStable(), mana.lastSent.maxDynamic(), mana.lastSent.overloadSecondsRemaining());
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

    private static boolean canChangeMana(ServerPlayer player) {
        ManaData mana = player.getExistingDataOrNull(ARAttachments.MANA);
        return player.isAlive() && (mana == null || !mana.refillOnRespawn);
    }

    private record Payment(ManaPaymentResult result, @Nullable Balances remaining) {
    }
}
