package net.aurorisla.renaissance.arcane.spell;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum SpellVisibility implements StringRepresentable {
    VISIBLE("visible"),
    OBSCURED("obscured"),
    HIDDEN("hidden");

    public static final Codec<SpellVisibility> CODEC = StringRepresentable.fromEnum(SpellVisibility::values);
    private final String id;

    SpellVisibility(String id) {
        this.id = id;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.id;
    }
}
