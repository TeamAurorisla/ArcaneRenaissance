package net.aurorisla.renaissance.arcane.spell;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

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
    public String getSerializedName() {
        return this.id;
    }
}
