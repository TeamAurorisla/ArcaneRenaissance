package net.aurorisla.renaissance.arcane.mana;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import javax.annotation.Nullable;

public final class ManaData {
    private static final Codec<Double> AMOUNT = Codec.doubleRange(0.0, Double.MAX_VALUE);
    public static final Codec<ManaData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            AMOUNT.fieldOf("stable").forGetter(mana -> mana.balances.stable()),
            AMOUNT.fieldOf("dynamic").forGetter(mana -> mana.balances.dynamic()),
            Codec.INT.optionalFieldOf("overload_ticks_remaining", 0).forGetter(mana -> mana.overloadTicksRemaining),
            Codec.BOOL.optionalFieldOf("refill_on_respawn", false).forGetter(mana -> mana.refillOnRespawn)
    ).apply(instance, ManaData::new));

    Balances balances;
    int regenTicks;
    int overloadTicksRemaining;
    boolean refillOnRespawn;
    @Nullable
    ManaSnapshot lastSent;

    public ManaData(double stable, double dynamic) {
        this(stable, dynamic, 0, false);
    }

    private ManaData(double stable, double dynamic, int overloadTicksRemaining, boolean refillOnRespawn) {
        this.balances = new Balances(stable, dynamic);
        this.overloadTicksRemaining = Math.clamp(overloadTicksRemaining, 0, ManaOverload.DURATION_TICKS);
        this.refillOnRespawn = refillOnRespawn;
    }

    record Balances(double stable, double dynamic) {
    }
}
