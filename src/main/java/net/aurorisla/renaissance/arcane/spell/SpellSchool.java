package net.aurorisla.renaissance.arcane.spell;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Built-in spell school data. Only the 24-bit RGB colour lives in the registry.
 */
public record SpellSchool(int color) {
    public static final Codec<SpellSchool> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(0, 0xFFFFFF).fieldOf("color").forGetter(SpellSchool::color)
    ).apply(instance, SpellSchool::new));
}
