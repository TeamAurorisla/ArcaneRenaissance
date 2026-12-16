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

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class SpellDefinitions {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static WeakReference<Registry<SpellDefinition>> validated = new WeakReference<>(null);

    private SpellDefinitions() {
    }

    public static Optional<SpellDefinition> get(HolderLookup.Provider registries, ResourceLocation id) {
        return registries.lookup(ARSpellRegistries.SPELL)
                .flatMap(lookup -> lookup.get(ResourceKey.create(ARSpellRegistries.SPELL, id)))
                .map(Holder.Reference::value)
                .filter(SpellDefinitions::isUsable);
    }

    public static Stream<Holder.Reference<SpellDefinition>> all(HolderLookup.Provider registries) {
        return registries.lookup(ARSpellRegistries.SPELL)
                .map(HolderLookup.RegistryLookup::listElements)
                .orElseGet(Stream::empty)
                .filter(holder -> isUsable(holder.value()));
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

    /**
     * Logs every cross-registry problem once per loaded spell registry.
     */
    public static void validateOnce(MinecraftServer server) {
        Registry<SpellDefinition> registry = server.registryAccess()
                .registryOrThrow(ARSpellRegistries.SPELL);
        if (registry == validated.get()) {
            return;
        }
        validated = new WeakReference<>(registry);
        validate(server.registryAccess());
    }

    /**
     * Checks school ids, behaviour ids and release compatibility.
     */
    public static void validate(HolderLookup.Provider registries) {
        List<Holder.Reference<SpellDefinition>> definitions = registries.lookupOrThrow(ARSpellRegistries.SPELL)
                .listElements().toList();
        int invalid = 0;
        for (Holder.Reference<SpellDefinition> holder : definitions) {
            ResourceLocation id = holder.key().location();
            List<String> errors = problems(holder.value());
            if (!errors.isEmpty()) {
                invalid++;
                errors.forEach(error -> LOGGER.warn("Unavailable spell {} field {}", id, error));
            }
        }
        LOGGER.info("Validated {} usable spell definition(s), {} unavailable; burn action bound: {}",
                definitions.size() - invalid, invalid, ARSpellEffects.BURN.isBound());
    }

    private static boolean isUsable(SpellDefinition definition) {
        return problems(definition).isEmpty();
    }

    private static List<String> problems(SpellDefinition definition) {
        List<String> errors = new ArrayList<>();
        Registry<SpellSchool> schools = ARSpellRegistries.schools();
        if (schools == null || !schools.containsKey(definition.school())) {
            errors.add("school: unknown school id " + definition.school());
        }
        Registry<SpellBehavior> behaviors = ARSpellRegistries.behaviors();
        SpellBehavior behavior = behaviors == null ? null : behaviors.get(definition.behavior());
        if (behavior == null) {
            errors.add("behavior: unknown behaviour id " + definition.behavior());
            return errors;
        }
        if (!behavior.supports(definition.release().type())) {
            errors.add("release: unsupported type or fallback for " + definition.release().type());
        }
        definition.mastery().forEach((stage, entry) -> entry.release()
                .filter(release -> !behavior.supports(release.type()))
                .ifPresent(release -> errors.add("mastery." + stage.getSerializedName()
                        + ".release: unsupported type or fallback for " + release.type())));
        return errors;
    }
}
