package net.aurorisla.renaissance.arcane.spellbook;

import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;

/**
 * Immutable spellbook view synced to the owning client.
 */
public record SpellbookSnapshot(Map<ResourceLocation, SpellMastery> unlocks, List<SpellGroup> groups,
                                int currentGroup, Map<ResourceLocation, List<SpellMastery>> conditionsMet) {
    public static final SpellbookSnapshot EMPTY = new SpellbookSnapshot(Map.of(), List.of(), 0, Map.of());

    public SpellbookSnapshot {
        unlocks = Map.copyOf(unlocks);
        groups = List.copyOf(groups);
        conditionsMet = Map.copyOf(conditionsMet);
    }

    public boolean unlocked(ResourceLocation spell) {
        return this.unlocks.containsKey(spell);
    }

    public SpellMastery stage(ResourceLocation spell) {
        return this.unlocks.get(spell);
    }

    /**
     * Whether the one-off mastery condition of that stage was already completed.
     */
    public boolean conditionMet(ResourceLocation spell, SpellMastery stage) {
        return this.conditionsMet.getOrDefault(spell, List.of()).contains(stage);
    }
}
