package net.aurorisla.renaissance.arcane.spellbook;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Player spellbook attachment state: unlocks, saved groups, the current group index and the
 * one-time mastery conditions already met.
 */
public final class SpellbookData {
    public static final int MAX_GROUPS = 64;

    public static final Codec<SpellbookData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(ResourceLocation.CODEC, SpellMastery.CODEC).optionalFieldOf("unlocks", Map.of())
                    .forGetter(data -> data.unlocks),
            SpellGroup.CODEC.listOf(0, MAX_GROUPS).optionalFieldOf("groups", List.of())
                    .forGetter(data -> data.groups),
            Codec.intRange(0, MAX_GROUPS - 1).optionalFieldOf("current_group", 0)
                    .forGetter(data -> data.currentGroup),
            Codec.unboundedMap(ResourceLocation.CODEC, SpellMastery.CODEC.listOf(0, SpellMastery.values().length))
                    .optionalFieldOf("conditions_met", Map.of())
                    .forGetter(data -> data.conditionsMet),
            Codec.BOOL.optionalFieldOf("initial_granted", false).forGetter(data -> data.initialGranted)
    ).apply(instance, SpellbookData::new));

    Map<ResourceLocation, SpellMastery> unlocks;
    List<SpellGroup> groups;
    int currentGroup;
    Map<ResourceLocation, List<SpellMastery>> conditionsMet;
    boolean initialGranted;
    @Nullable
    SpellbookSnapshot lastSent;

    public SpellbookData() {
        this(Map.of(), List.of(), 0, Map.of(), false);
    }

    private SpellbookData(Map<ResourceLocation, SpellMastery> unlocks, List<SpellGroup> groups, int currentGroup,
                          Map<ResourceLocation, List<SpellMastery>> conditionsMet, boolean initialGranted) {
        this.unlocks = new HashMap<>(unlocks);
        this.groups = new ArrayList<>(groups);
        this.currentGroup = groups.isEmpty() ? 0 : Math.clamp(currentGroup, 0, groups.size() - 1);
        this.conditionsMet = new HashMap<>(conditionsMet);
        this.initialGranted = initialGranted;
    }

    public boolean conditionMet(ResourceLocation spell, SpellMastery stage) {
        return this.conditionsMet.getOrDefault(spell, List.of()).contains(stage);
    }

    public void recordCondition(ResourceLocation spell, SpellMastery stage) {
        List<SpellMastery> stages = new ArrayList<>(this.conditionsMet.getOrDefault(spell, List.of()));
        if (!stages.contains(stage)) {
            stages.add(stage);
        }
        this.conditionsMet.put(spell, stages);
    }
}
