package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.spell.SpellAspect;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;

/**
 * Built-in aspects. Colours are placeholder values until the aspect art pass.
 */
public final class ARSpellAspects {
    public static final ResourceLocation FLAME = ARSpellRegistries.id("flame");
    public static final ResourceLocation FROST = ARSpellRegistries.id("frost");
    public static final ResourceLocation TEMPEST = ARSpellRegistries.id("tempest");
    public static final ResourceLocation EARTH = ARSpellRegistries.id("earth");
    public static final ResourceLocation RADIANCE = ARSpellRegistries.id("radiance");

    public static final List<ResourceLocation> BUILT_IN = List.of(FLAME, FROST, TEMPEST, EARTH, RADIANCE);

    private ARSpellAspects() {
    }

    static void register(RegisterEvent.RegisterHelper<SpellAspect> helper) {
        helper.register(FLAME, new SpellAspect(0xFF6A32));
        helper.register(FROST, new SpellAspect(0x6FC3FF));
        helper.register(TEMPEST, new SpellAspect(0xB98CFF));
        helper.register(EARTH, new SpellAspect(0xB08A5A));
        helper.register(RADIANCE, new SpellAspect(0xFFE08A));
    }

    public static ResourceLocation affinityAttribute(ResourceLocation aspect) {
        return ResourceLocation.fromNamespaceAndPath(aspect.getNamespace(), "affinity." + aspect.getPath());
    }
}
