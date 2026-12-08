package net.aurorisla.renaissance.arcane.spell;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum SpellCategory implements StringRepresentable {
    ATTACK("attack"),
    DEFENSE("defense"),
    BUFF("buff"),
    SUMMON("summon");

    public static final Codec<SpellCategory> CODEC = StringRepresentable.fromEnum(SpellCategory::values);
    private final String id;

    SpellCategory(String id) {
        this.id = id;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.id;
    }
}
