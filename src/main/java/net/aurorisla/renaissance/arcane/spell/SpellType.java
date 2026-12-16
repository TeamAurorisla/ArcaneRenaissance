package net.aurorisla.renaissance.arcane.spell;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum SpellType implements StringRepresentable {
    ATTACK("attack"),
    DEFENSE("defense"),
    BUFF("buff"),
    SUMMON("summon");

    public static final Codec<SpellType> CODEC = StringRepresentable.fromEnum(SpellType::values);
    private final String id;

    SpellType(String id) {
        this.id = id;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.id;
    }
}
