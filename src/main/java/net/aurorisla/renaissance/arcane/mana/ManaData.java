package net.aurorisla.renaissance.arcane.mana;

import javax.annotation.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public final class ManaData {
    public static final Codec<ManaData> CODEC = Balances.CODEC.xmap(ManaData::new, mana -> mana.balances);

    Balances balances;
    int regenTicks;
    @Nullable ManaSnapshot lastSent;

    public ManaData(double stable, double dynamic) {
        this(new Balances(stable, dynamic));
    }

    private ManaData(Balances balances) {
        this.balances = balances;
    }

    record Balances(double stable, double dynamic) {
        private static final Codec<Double> AMOUNT = Codec.doubleRange(0.0, Double.MAX_VALUE);
        private static final Codec<Balances> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                AMOUNT.fieldOf("stable").forGetter(Balances::stable),
                AMOUNT.fieldOf("dynamic").forGetter(Balances::dynamic)
        ).apply(instance, Balances::new));
    }
}
