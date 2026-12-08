package net.aurorisla.renaissance.arcane.spellbook;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * One saved spell group. Every group has eight slots; a slot either holds one spell or stays empty,
 * and empty slots keep their position.
 */
public record SpellGroup(Map<Integer, ResourceLocation> slots) {
    public static final int SLOTS = 8;
    private static final Codec<Map<String, ResourceLocation>> RAW =
            Codec.unboundedMap(Codec.STRING, ResourceLocation.CODEC);

    public static final Codec<SpellGroup> CODEC = RAW.flatXmap(SpellGroup::parse, SpellGroup::serialize);

    public static final StreamCodec<ByteBuf, SpellGroup> STREAM_CODEC = StreamCodec.of(
            (buffer, group) -> {
                buffer.writeByte(group.slots().size());
                group.slots().forEach((index, spell) -> {
                    ByteBufCodecs.VAR_INT.encode(buffer, index);
                    ResourceLocation.STREAM_CODEC.encode(buffer, spell);
                });
            },
            buffer -> {
                int size = buffer.readUnsignedByte();
                Map<Integer, ResourceLocation> slots = new LinkedHashMap<>();
                for (int count = 0; count < size; count++) {
                    slots.put(ByteBufCodecs.VAR_INT.decode(buffer), ResourceLocation.STREAM_CODEC.decode(buffer));
                }
                return new SpellGroup(slots);
            });

    public SpellGroup {
        slots = Collections.unmodifiableMap(new TreeMap<>(slots));
    }

    public static SpellGroup empty() {
        return new SpellGroup(Map.of());
    }

    /**
     * Packs a plain spell list into the first slots, used for the initial group.
     */
    public static SpellGroup of(List<ResourceLocation> spells) {
        Map<Integer, ResourceLocation> slots = new LinkedHashMap<>();
        for (int index = 0; index < Math.min(SLOTS, spells.size()); index++) {
            slots.put(index, spells.get(index));
        }
        return new SpellGroup(slots);
    }

    public boolean isEmpty() {
        return this.slots.isEmpty();
    }

    public int size() {
        return this.slots.size();
    }

    public Optional<ResourceLocation> at(int index) {
        return Optional.ofNullable(this.slots.get(index));
    }

    /**
     * Spells in slot order, skipping empty slots.
     */
    public List<ResourceLocation> spells() {
        return List.copyOf(this.slots.values());
    }

    public SpellGroup with(int index, ResourceLocation spell) {
        Map<Integer, ResourceLocation> updated = new LinkedHashMap<>(this.slots);
        updated.put(index, spell);
        return new SpellGroup(updated);
    }

    public SpellGroup without(int index) {
        Map<Integer, ResourceLocation> updated = new LinkedHashMap<>(this.slots);
        updated.remove(index);
        return new SpellGroup(updated);
    }

    private static DataResult<SpellGroup> parse(Map<String, ResourceLocation> raw) {
        TreeMap<Integer, ResourceLocation> slots = new TreeMap<>();
        for (Map.Entry<String, ResourceLocation> entry : raw.entrySet()) {
            int index;
            try {
                index = Integer.parseInt(entry.getKey());
            } catch (NumberFormatException exception) {
                return DataResult.error(() -> "spell group slot must be a number: " + entry.getKey());
            }
            if (index < 0 || index >= SLOTS) {
                return DataResult.error(() -> "spell group slot out of range: " + index);
            }
            slots.put(index, entry.getValue());
        }
        return DataResult.success(new SpellGroup(slots));
    }

    private DataResult<Map<String, ResourceLocation>> serialize() {
        Map<String, ResourceLocation> raw = new LinkedHashMap<>();
        this.slots.forEach((index, spell) -> raw.put(Integer.toString(index), spell));
        return DataResult.success(raw);
    }
}
