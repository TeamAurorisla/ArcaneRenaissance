package net.aurorisla.renaissance.arcane.spell;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Built-in spell aspect data. Only the 24-bit RGB colour lives in the registry.
 */
public record SpellAspect(int color) {
    public static final Codec<SpellAspect> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(0, 0xFFFFFF).fieldOf("color").forGetter(SpellAspect::color)
    ).apply(instance, SpellAspect::new));
}
