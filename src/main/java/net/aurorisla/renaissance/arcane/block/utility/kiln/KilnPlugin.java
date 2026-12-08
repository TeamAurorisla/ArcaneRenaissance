package net.aurorisla.renaissance.arcane.block.utility.kiln;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum KilnPlugin implements StringRepresentable {
    BELLOWS("bellows"),
    OBSERVATION_WINDOW("observation_window"),
    CRUCIBLE("crucible"),
    GRATE("grate"),
    REFRACTORY_LINING("refractory_lining");

    public static final Codec<KilnPlugin> CODEC = StringRepresentable.fromEnum(KilnPlugin::values);
    private final String id;

    KilnPlugin(String id) {
        this.id = id;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.id;
    }
}
