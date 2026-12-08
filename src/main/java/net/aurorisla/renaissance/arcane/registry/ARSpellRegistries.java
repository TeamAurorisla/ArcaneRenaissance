package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.spell.SpellBehavior;
import net.aurorisla.renaissance.arcane.spell.SpellDefinition;
import net.aurorisla.renaissance.arcane.spell.SpellSchool;
import net.aurorisla.renaissance.arcane.staff.RuneDefinition;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

/**
 * Spell registries. Spell definitions load from datapacks and sync to clients; schools and behaviours
 * are built-in Java registries registered identically on both sides.
 */
public final class ARSpellRegistries {
    public static final ResourceKey<Registry<SpellDefinition>> SPELL = key("spell");
    public static final ResourceKey<Registry<RuneDefinition>> RUNE = key("rune");
    public static final ResourceKey<Registry<SpellBehavior>> SPELL_BEHAVIOR = key("spell_behavior");
    public static final ResourceKey<Registry<SpellSchool>> SPELL_SCHOOL = key("spell_school");

    private static Registry<SpellBehavior> behaviors;
    private static Registry<SpellSchool> schools;

    private ARSpellRegistries() {
    }

    public static void newRegistries(NewRegistryEvent event) {
        behaviors = event.create(new RegistryBuilder<>(SPELL_BEHAVIOR));
        schools = event.create(new RegistryBuilder<>(SPELL_SCHOOL));
    }

    public static void newDataPackRegistries(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(SPELL, SpellDefinition.CODEC, SpellDefinition.CODEC);
        event.dataPackRegistry(RUNE, RuneDefinition.CODEC, RuneDefinition.CODEC);
    }

    public static void registerContent(RegisterEvent event) {
        if (event.getRegistryKey().equals(SPELL_BEHAVIOR)) {
            event.register(SPELL_BEHAVIOR, ARSpellBehaviors::register);
        } else if (event.getRegistryKey().equals(SPELL_SCHOOL)) {
            event.register(SPELL_SCHOOL, ARSpellSchools::register);
        }
    }

    public static Registry<SpellBehavior> behaviors() {
        return behaviors;
    }

    public static Registry<SpellSchool> schools() {
        return schools;
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, path);
    }

    private static <T> ResourceKey<Registry<T>> key(String path) {
        return ResourceKey.createRegistryKey(id(path));
    }
}
