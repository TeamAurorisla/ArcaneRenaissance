package net.aurorisla.renaissance.arcane.spell;

import com.mojang.serialization.Codec;
import net.minecraft.ChatFormatting;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum SpellRarity implements StringRepresentable {
    COMMON("common", ChatFormatting.WHITE),
    RARE("rare", ChatFormatting.AQUA),
    EPIC("epic", ChatFormatting.LIGHT_PURPLE);

    public static final Codec<SpellRarity> CODEC = StringRepresentable.fromEnum(SpellRarity::values);
    private final String id;
    private final ChatFormatting color;

    SpellRarity(String id, ChatFormatting color) {
        this.id = id;
        this.color = color;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.id;
    }

    public ChatFormatting color() {
        return this.color;
    }
}
