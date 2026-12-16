package net.aurorisla.renaissance.arcane.spellbook;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;

/**
 * Player spellbook attachment state: unlocks, saved groups and the current group index.
 */
public final class SpellbookData {
    public static final int MAX_GROUPS = 64;

    public static final Codec<SpellbookData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(ResourceLocation.CODEC, SpellMastery.CODEC).optionalFieldOf("unlocks", Map.of())
                    .forGetter(data -> data.snapshot.unlocks()),
            SpellGroup.CODEC.listOf(0, MAX_GROUPS).optionalFieldOf("groups", List.of())
                    .forGetter(data -> data.snapshot.groups()),
            Codec.intRange(0, MAX_GROUPS - 1).optionalFieldOf("current_group", 0)
                    .forGetter(data -> data.snapshot.currentGroup()),
            Codec.BOOL.optionalFieldOf("initial_granted", false).forGetter(data -> data.initialGranted)
    ).apply(instance, (unlocks, groups, current, granted) ->
            new SpellbookData(new SpellbookSnapshot(unlocks, groups, current), granted)));

    private SpellbookSnapshot snapshot;
    private boolean initialGranted;
    private boolean pending = true;

    public SpellbookData() {
        this(SpellbookSnapshot.EMPTY, false);
    }

    boolean initialGranted() {
        return initialGranted;
    }

    void markInitialGranted() {
        initialGranted = true;
    }

    private SpellbookData(SpellbookSnapshot snapshot, boolean initialGranted) {
        this.initialGranted = initialGranted;
        this.snapshot = snapshot;
    }

    SpellbookSnapshot snapshot() {
        return snapshot;
    }

    void replace(SpellbookSnapshot next) {
        snapshot = next;
        pending = true;
    }

    void requestSync() {
        pending = true;
    }

    boolean needsSync() {
        return pending;
    }

    void markSent(SpellbookSnapshot sent) {
        if (snapshot == sent) {
            pending = false;
        }
    }
}
