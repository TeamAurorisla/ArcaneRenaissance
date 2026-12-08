package net.aurorisla.renaissance.arcane.staff;

import net.aurorisla.renaissance.arcane.registry.ARSpellRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

public final class RuneDefinitions {
    private RuneDefinitions() {
    }

    public static Optional<RuneDefinition> get(HolderLookup.Provider registries, ResourceLocation id) {
        return registries.lookup(ARSpellRegistries.RUNE)
                .flatMap(lookup -> lookup.get(ResourceKey.create(ARSpellRegistries.RUNE, id)))
                .map(Holder.Reference::value);
    }

    public static String nameKey(ResourceLocation id) {
        return "rune." + id.getNamespace() + "." + id.getPath();
    }
}
