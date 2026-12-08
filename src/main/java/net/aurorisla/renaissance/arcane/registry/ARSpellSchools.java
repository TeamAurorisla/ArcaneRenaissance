package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.spell.SpellSchool;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;

/**
 * Built-in schools. Colours are placeholder values until the school art pass.
 */
public final class ARSpellSchools {
    public static final ResourceLocation BLAZE = ARSpellRegistries.id("blaze");
    public static final ResourceLocation FROST = ARSpellRegistries.id("frost");
    public static final ResourceLocation STORM = ARSpellRegistries.id("storm");
    public static final ResourceLocation GEO = ARSpellRegistries.id("geo");
    public static final ResourceLocation DIVINE = ARSpellRegistries.id("divine");

    public static final List<ResourceLocation> BUILT_IN = List.of(BLAZE, FROST, STORM, GEO, DIVINE);

    private ARSpellSchools() {
    }

    static void register(RegisterEvent.RegisterHelper<SpellSchool> helper) {
        helper.register(BLAZE, new SpellSchool(0xFF6A32));
        helper.register(FROST, new SpellSchool(0x6FC3FF));
        helper.register(STORM, new SpellSchool(0xB98CFF));
        helper.register(GEO, new SpellSchool(0xB08A5A));
        helper.register(DIVINE, new SpellSchool(0xFFE08A));
    }

    public static ResourceLocation affinityAttribute(ResourceLocation school) {
        return ResourceLocation.fromNamespaceAndPath(school.getNamespace(), "affinity." + school.getPath());
    }
}
