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
 * Player spellbook attachment state: unlocks, saved groups and the current group index.
 */
public final class SpellbookData {
    public static final int MAX_GROUPS = 64;

    public static final Codec<SpellbookData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(ResourceLocation.CODEC, SpellMastery.CODEC).optionalFieldOf("unlocks", Map.of())
                    .forGetter(data -> data.unlocks),
            SpellGroup.CODEC.listOf(0, MAX_GROUPS).optionalFieldOf("groups", List.of())
                    .forGetter(data -> data.groups),
            Codec.intRange(0, MAX_GROUPS - 1).optionalFieldOf("current_group", 0)
                    .forGetter(data -> data.currentGroup)
    ).apply(instance, SpellbookData::new));

    Map<ResourceLocation, SpellMastery> unlocks;
    List<SpellGroup> groups;
    int currentGroup;
    @Nullable
    SpellbookSnapshot lastSent;

    public SpellbookData() {
        this(Map.of(), List.of(), 0);
    }

    private SpellbookData(Map<ResourceLocation, SpellMastery> unlocks, List<SpellGroup> groups, int currentGroup) {
        this.unlocks = new HashMap<>(unlocks);
        this.groups = new ArrayList<>(groups);
        this.currentGroup = groups.isEmpty() ? 0 : Math.clamp(currentGroup, 0, groups.size() - 1);
    }
}
