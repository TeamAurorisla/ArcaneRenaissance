package net.aurorisla.renaissance.arcane.staff;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/**
 * Fixed attribute values of one assembled staff. Percentage fields are stored as fractions.
 */
public record StaffAttributes(int durability, double melee, double missile, double spellPower,
                              double efficiency, double attackSpeed, Map<ResourceLocation, Double> affinities) {
    public static final Codec<StaffAttributes> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("durability").forGetter(StaffAttributes::durability),
            Codec.DOUBLE.fieldOf("melee").forGetter(StaffAttributes::melee),
            Codec.DOUBLE.fieldOf("missile").forGetter(StaffAttributes::missile),
            Codec.DOUBLE.fieldOf("spell_power").forGetter(StaffAttributes::spellPower),
            Codec.DOUBLE.fieldOf("efficiency").forGetter(StaffAttributes::efficiency),
            Codec.DOUBLE.fieldOf("attack_speed").forGetter(StaffAttributes::attackSpeed),
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.DOUBLE).optionalFieldOf("affinities", Map.of())
                    .forGetter(StaffAttributes::affinities)
    ).apply(instance, StaffAttributes::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, StaffAttributes> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);
}
