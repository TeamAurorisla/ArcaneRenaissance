package net.aurorisla.renaissance.arcane.block.utility.inscriber;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

/**
 * Mold materials. Only the durability differs; the pattern is carried by the mold component.
 */
public enum InscriberMoldMaterial implements StringRepresentable {
    WOOD("wood", 3),
    CLAY("clay", 32),
    METAL("metal", 128);

    public static final Codec<InscriberMoldMaterial> CODEC = StringRepresentable.fromEnum(InscriberMoldMaterial::values);
    public static final StreamCodec<ByteBuf, InscriberMoldMaterial> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(InscriberMoldMaterial::byId, InscriberMoldMaterial::ordinal);

    private final String id;
    private final int uses;

    InscriberMoldMaterial(String id, int uses) {
        this.id = id;
        this.uses = uses;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.id;
    }

    public int uses() {
        return this.uses;
    }

    public static InscriberMoldMaterial byId(int id) {
        InscriberMoldMaterial[] values = values();
        return values[Math.clamp(id, 0, values.length - 1)];
    }
}
