package net.aurorisla.renaissance.arcane.spellbook;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

/** One saved spell group. Every group has the same fixed slot count; an absent id leaves the slot empty. */
public record SpellGroup(List<ResourceLocation> slots) {
    public static final int SLOTS = 8;
    public static final Codec<SpellGroup> CODEC = ResourceLocation.CODEC.listOf(0, SLOTS)
            .xmap(SpellGroup::new, SpellGroup::slots);

    public SpellGroup {
        slots = List.copyOf(slots);
    }
}
