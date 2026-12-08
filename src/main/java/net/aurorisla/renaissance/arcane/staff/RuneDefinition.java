package net.aurorisla.renaissance.arcane.staff;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Optional;

/**
 * Datapack rune definition. Elemental runes carry a school and convert the staff missile; rune
 * numbers are additive percentage points on top of the frozen staff attributes.
 */
public record RuneDefinition(Optional<ResourceLocation> school, double spellPower, double efficiency,
                             double durability, double attackSpeed, Map<ResourceLocation, Double> affinities) {
    public static final Codec<RuneDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.optionalFieldOf("school").forGetter(RuneDefinition::school),
            Codec.DOUBLE.optionalFieldOf("spell_power", 0.0).forGetter(RuneDefinition::spellPower),
            Codec.DOUBLE.optionalFieldOf("efficiency", 0.0).forGetter(RuneDefinition::efficiency),
            Codec.DOUBLE.optionalFieldOf("durability", 0.0).forGetter(RuneDefinition::durability),
            Codec.DOUBLE.optionalFieldOf("attack_speed", 0.0).forGetter(RuneDefinition::attackSpeed),
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.DOUBLE).optionalFieldOf("affinities", Map.of())
                    .forGetter(RuneDefinition::affinities)
    ).apply(instance, RuneDefinition::new));
}
