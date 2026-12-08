package net.aurorisla.renaissance.arcane.staff;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

/**
 * The four staff parts. Each declares its weight per attribute; the weights of one attribute sum to
 * one across the four parts, so the weighted sum is a weighted average.
 */
public enum StaffPart implements StringRepresentable {
    SHAFT("shaft", 0.6, 0.6, 0.0, 0.0, 0.0, 0.7, 0.1),
    CORE("core", 0.1, 0.2, 0.4, 0.6, 0.4, 0.1, 0.4),
    HEART("heart", 0.0, 0.0, 0.6, 0.3, 0.6, 0.0, 0.4),
    BINDING("binding", 0.3, 0.2, 0.0, 0.1, 0.0, 0.2, 0.1);

    public static final Codec<StaffPart> CODEC = StringRepresentable.fromEnum(StaffPart::values);
    public static final StreamCodec<ByteBuf, StaffPart> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(StaffPart::byId, StaffPart::ordinal);

    private final String id;
    private final double durabilityWeight;
    private final double meleeWeight;
    private final double missileWeight;
    private final double spellPowerWeight;
    private final double efficiencyWeight;
    private final double attackSpeedWeight;
    private final double affinityWeight;

    StaffPart(String id, double durabilityWeight, double meleeWeight, double missileWeight,
              double spellPowerWeight, double efficiencyWeight, double attackSpeedWeight,
              double affinityWeight) {
        this.id = id;
        this.durabilityWeight = durabilityWeight;
        this.meleeWeight = meleeWeight;
        this.missileWeight = missileWeight;
        this.spellPowerWeight = spellPowerWeight;
        this.efficiencyWeight = efficiencyWeight;
        this.attackSpeedWeight = attackSpeedWeight;
        this.affinityWeight = affinityWeight;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.id;
    }

    public double durabilityWeight() {
        return this.durabilityWeight;
    }

    public double meleeWeight() {
        return this.meleeWeight;
    }

    public double missileWeight() {
        return this.missileWeight;
    }

    public double spellPowerWeight() {
        return this.spellPowerWeight;
    }

    public double efficiencyWeight() {
        return this.efficiencyWeight;
    }

    public double attackSpeedWeight() {
        return this.attackSpeedWeight;
    }

    public double affinityWeight() {
        return this.affinityWeight;
    }

    public static StaffPart byId(int id) {
        StaffPart[] values = values();
        return values[Math.clamp(id, 0, values.length - 1)];
    }
}
