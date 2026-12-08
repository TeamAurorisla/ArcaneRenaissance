package net.aurorisla.renaissance.arcane.staff;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;

/**
 * One material usable as a staff part, loaded from the item data map.
 */
public record StaffMaterial(int tier, int durability, double melee, double missile, double spellPower,
                            double efficiency, double attackSpeed, Map<ResourceLocation, Double> affinities,
                            double activity, List<StaffPart> parts) {
    public static final Codec<StaffMaterial> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, 6).optionalFieldOf("tier", 1).forGetter(StaffMaterial::tier),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("durability", 132)
                    .forGetter(StaffMaterial::durability),
            Codec.DOUBLE.optionalFieldOf("melee", 2.0).forGetter(StaffMaterial::melee),
            Codec.DOUBLE.optionalFieldOf("missile", 3.0).forGetter(StaffMaterial::missile),
            Codec.DOUBLE.optionalFieldOf("spell_power", 0.0).forGetter(StaffMaterial::spellPower),
            Codec.DOUBLE.optionalFieldOf("efficiency", 0.0).forGetter(StaffMaterial::efficiency),
            Codec.DOUBLE.optionalFieldOf("attack_speed", 50.0).forGetter(StaffMaterial::attackSpeed),
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.DOUBLE).optionalFieldOf("affinities", Map.of())
                    .forGetter(StaffMaterial::affinities),
            Codec.doubleRange(0.0, 100.0).optionalFieldOf("activity", 50.0).forGetter(StaffMaterial::activity),
            StaffPart.CODEC.listOf(1, 4).fieldOf("parts").forGetter(StaffMaterial::parts)
    ).apply(instance, StaffMaterial::new));
}
