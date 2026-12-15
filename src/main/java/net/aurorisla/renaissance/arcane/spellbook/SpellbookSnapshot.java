package net.aurorisla.renaissance.arcane.spellbook;

import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spell.SpellParameters;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Immutable spellbook view synced to the owning client.
 */
public record SpellbookSnapshot(Map<ResourceLocation, SpellMastery> unlocks, List<SpellGroup> groups,
                                int currentGroup) {
    public static final SpellbookSnapshot EMPTY = new SpellbookSnapshot(Map.of(), List.of(), 0);

    public SpellbookSnapshot {
        unlocks = Map.copyOf(unlocks);
        groups = List.copyOf(groups);
        if (groups.size() > SpellbookData.MAX_GROUPS) {
            throw new IllegalArgumentException("Too many spell groups");
        }
        currentGroup = groups.isEmpty() ? 0 : Math.clamp(currentGroup, 0, groups.size() - 1);
    }

    public boolean unlocked(ResourceLocation spell) {
        return this.unlocks.containsKey(spell);
    }

    public Optional<SpellParameters> resolve(HolderLookup.Provider registries, ResourceLocation spell) {
        SpellMastery saved = this.unlocks.get(spell);
        if (saved == null) {
            return Optional.empty();
        }
        return SpellDefinitions.get(registries, spell).map(definition -> definition.resolve(saved));
    }

    /** Raw persisted stage. Use resolve for gameplay. */
    public SpellMastery stage(ResourceLocation spell) {
        return this.unlocks.get(spell);
    }
}
