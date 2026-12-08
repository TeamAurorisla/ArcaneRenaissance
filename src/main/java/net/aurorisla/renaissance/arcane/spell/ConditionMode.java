package net.aurorisla.renaissance.arcane.spell;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum ConditionMode implements StringRepresentable {
    REQUIRED("required"),
    OPTIONAL("optional");

    public static final Codec<ConditionMode> CODEC = StringRepresentable.fromEnum(ConditionMode::values);
    private final String id;

    ConditionMode(String id) {
        this.id = id;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.id;
    }
}
