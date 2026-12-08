package net.aurorisla.renaissance.arcane.spell;

import com.mojang.logging.LogUtils;
import net.aurorisla.renaissance.arcane.registry.ARSpellEffects;
import net.aurorisla.renaissance.arcane.registry.ARSpellRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class SpellDefinitions {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static Registry<SpellDefinition> validated;

    private SpellDefinitions() {
    }

    public static Optional<SpellDefinition> get(HolderLookup.Provider registries, ResourceLocation id) {
        return registries.lookup(ARSpellRegistries.SPELL)
                .flatMap(lookup -> lookup.get(ResourceKey.create(ARSpellRegistries.SPELL, id)))
                .map(Holder.Reference::value);
    }

    public static Stream<Holder.Reference<SpellDefinition>> all(HolderLookup.Provider registries) {
        return registries.lookup(ARSpellRegistries.SPELL)
                .map(HolderLookup.RegistryLookup::listElements)
                .orElseGet(Stream::empty);
    }

    public static String nameKey(ResourceLocation id) {
        return "spell." + id.getNamespace() + "." + id.getPath();
    }

    public static String descriptionKey(ResourceLocation id) {
        return nameKey(id) + ".description";
    }

    public static String schoolNameKey(ResourceLocation id) {
        return "spell_school." + id.getNamespace() + "." + id.getPath();
    }

    public static String masteryKey(SpellMastery stage) {
        return "spell_mastery." + stage.getSerializedName();
    }

    /**
     * Logs every cross-registry problem once per loaded spell registry.
     */
    public static void validateOnce(MinecraftServer server) {
        Registry<SpellDefinition> registry = server.registryAccess()
                .registryOrThrow(ARSpellRegistries.SPELL);
        if (registry == validated) {
            return;
        }
        validated = registry;
        validate(server.registryAccess());
    }

    /**
     * Checks school ids, behaviour ids and release compatibility.
     */
    public static void validate(HolderLookup.Provider registries) {
        Registry<SpellBehavior> behaviors = ARSpellRegistries.behaviors();
        Registry<SpellSchool> schools = ARSpellRegistries.schools();
        List<Holder.Reference<SpellDefinition>> definitions = all(registries).toList();
        for (Holder.Reference<SpellDefinition> holder : definitions) {
            ResourceLocation id = holder.key().location();
            SpellDefinition definition = holder.value();
            if (schools == null || !schools.containsKey(definition.school())) {
                LOGGER.warn("Spell {} field school: unknown school id {}", id, definition.school());
            }
            SpellBehavior behavior = behaviors == null ? null : behaviors.get(definition.behavior());
            if (behavior == null) {
                LOGGER.warn("Spell {} field behavior: unknown behaviour id {}", id, definition.behavior());
                continue;
            }
            checkRelease(id, "release", definition.release(), behavior);
            definition.mastery().forEach((stage, masteryStage) -> masteryStage.release()
                    .ifPresent(release -> checkRelease(id, "mastery." + stage.getSerializedName() + ".release",
                            release, behavior)));
        }
        LOGGER.info("Validated {} spell definition(s); burn action bound: {}", definitions.size(),
                ARSpellEffects.BURN.isBound());
    }

    private static void checkRelease(ResourceLocation spell, String field, SpellRelease release,
                                     SpellBehavior behavior) {
        if (!behavior.supports(release.type())) {
            LOGGER.warn("Spell {} field {}: behaviour does not support release type {}", spell, field,
                    release.type().getSerializedName());
        }
    }
}
