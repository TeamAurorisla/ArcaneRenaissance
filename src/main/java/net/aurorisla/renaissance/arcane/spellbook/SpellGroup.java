package net.aurorisla.renaissance.arcane.spellbook;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Eight positional slots. Missing definitions retain their id until the player edits the group. */
public record SpellGroup(List<Optional<ResourceLocation>> slots) {
    public static final int SLOTS = 8;
    private static final Codec<SpellGroup> SPARSE = Codec.unboundedMap(Codec.STRING, ResourceLocation.CODEC)
            .comapFlatMap(SpellGroup::decode, SpellGroup::encode);
    public static final Codec<SpellGroup> CODEC = Codec.withAlternative(SPARSE,
            ResourceLocation.CODEC.listOf(0, SLOTS), SpellGroup::fromLegacy);

    public SpellGroup {
        slots = List.copyOf(slots);
        if (slots.size() != SLOTS) {
            throw new IllegalArgumentException("Expected eight spell slots");
        }
        Set<ResourceLocation> seen = new HashSet<>();
        for (Optional<ResourceLocation> slot : slots) {
            if (slot.isPresent() && (slot.get().getPath().isEmpty() || !seen.add(slot.get()))) {
                throw new IllegalArgumentException("Empty or duplicate spell id " + slot.get());
            }
        }
    }

    private static List<Optional<ResourceLocation>> emptySlots() {
        return new ArrayList<>(Collections.nCopies(SLOTS, Optional.empty()));
    }

    private static DataResult<SpellGroup> decode(Map<String, ResourceLocation> entries) {
        var slots = emptySlots();
        for (var entry : entries.entrySet()) {
            String key = entry.getKey();
            if (key.length() != 1 || key.charAt(0) < '0' || key.charAt(0) >= '0' + SLOTS) {
                return DataResult.error(() -> "Invalid spell slot " + key);
            }
            slots.set(key.charAt(0) - '0', Optional.of(entry.getValue()));
        }
        try {
            return DataResult.success(new SpellGroup(slots));
        } catch (IllegalArgumentException ex) {
            return DataResult.error(ex::getMessage);
        }
    }

    private Map<String, ResourceLocation> encode() {
        Map<String, ResourceLocation> entries = new LinkedHashMap<>();
        for (int i = 0; i < SLOTS; i++) {
            if (slots.get(i).isPresent()) {
                entries.put(Integer.toString(i), slots.get(i).get());
            }
        }
        return entries;
    }

    // Old lists allowed duplicates and empty paths. Leave those positions vacant instead of shifting later slots.
    private static SpellGroup fromLegacy(List<ResourceLocation> ids) {
        var slots = emptySlots();
        Set<ResourceLocation> seen = new HashSet<>();
        for (int i = 0; i < ids.size(); i++) {
            ResourceLocation id = ids.get(i);
            if (!id.getPath().isEmpty() && seen.add(id)) {
                slots.set(i, Optional.of(id));
            }
        }
        return new SpellGroup(slots);
    }
}
