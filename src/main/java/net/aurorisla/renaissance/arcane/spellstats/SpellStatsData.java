package net.aurorisla.renaissance.arcane.spellstats;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/**
 * Per-spell usage and mastery counters. The statistics screen cannot host data-driven spell ids,
 * so the counters live in the player attachment and are read through the arcane command.
 */
public final class SpellStatsData {
    public static final Codec<SpellStatsData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT).optionalFieldOf("casts", Map.of())
                    .forGetter(data -> data.casts),
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT).optionalFieldOf("mastery", Map.of())
                    .forGetter(data -> data.mastery)
    ).apply(instance, SpellStatsData::new));

    Map<ResourceLocation, Integer> casts;
    Map<ResourceLocation, Integer> mastery;

    public SpellStatsData() {
        this(Map.of(), Map.of());
    }

    private SpellStatsData(Map<ResourceLocation, Integer> casts, Map<ResourceLocation, Integer> mastery) {
        this.casts = new HashMap<>(casts);
        this.mastery = new HashMap<>(mastery);
    }

    public void addCast(ResourceLocation spell) {
        this.casts.merge(spell, 1, Integer::sum);
    }

    public void addMastery(ResourceLocation spell) {
        this.mastery.merge(spell, 1, Integer::sum);
    }

    public Map<ResourceLocation, Integer> casts() {
        return Map.copyOf(this.casts);
    }

    public Map<ResourceLocation, Integer> mastery() {
        return Map.copyOf(this.mastery);
    }
}
