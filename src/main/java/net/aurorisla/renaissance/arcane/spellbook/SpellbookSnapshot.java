package net.aurorisla.renaissance.arcane.spellbook;

import java.util.List;
import java.util.Map;
import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.minecraft.resources.ResourceLocation;

/** Immutable spellbook view synced to the owning client. */
public record SpellbookSnapshot(Map<ResourceLocation, SpellMastery> unlocks, List<SpellGroup> groups,
                                int currentGroup) {
    public static final SpellbookSnapshot EMPTY = new SpellbookSnapshot(Map.of(), List.of(), 0);

    public SpellbookSnapshot {
        unlocks = Map.copyOf(unlocks);
        groups = List.copyOf(groups);
    }

    public boolean unlocked(ResourceLocation spell) {
        return this.unlocks.containsKey(spell);
    }

    public SpellMastery stage(ResourceLocation spell) {
        return this.unlocks.get(spell);
    }
}
