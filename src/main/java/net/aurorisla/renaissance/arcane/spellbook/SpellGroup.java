package net.aurorisla.renaissance.arcane.spellbook;

import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * One saved spell group. Every group has the same fixed slot count; an absent id leaves the slot empty.
 */
public record SpellGroup(List<ResourceLocation> slots) {
    public static final int SLOTS = 8;
    public static final Codec<SpellGroup> CODEC = ResourceLocation.CODEC.listOf(0, SLOTS)
            .xmap(SpellGroup::new, SpellGroup::slots);

    public SpellGroup {
        slots = List.copyOf(slots);
    }
}
