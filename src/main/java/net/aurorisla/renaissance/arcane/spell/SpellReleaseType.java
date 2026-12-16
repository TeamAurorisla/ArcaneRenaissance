package net.aurorisla.renaissance.arcane.spell;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum SpellReleaseType implements StringRepresentable {
    PROJECTILE("projectile"),
    HOMING("homing"),
    SUMMON("summon"),
    TARGETED("targeted"),
    SELF("self"),
    AREA("area");

    public static final Codec<SpellReleaseType> CODEC = StringRepresentable.fromEnum(SpellReleaseType::values);
    private final String id;

    SpellReleaseType(String id) {
        this.id = id;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.id;
    }

    public SpellReleaseType fallback() {
        return switch (this) {
            case HOMING -> PROJECTILE;
            case TARGETED -> SUMMON;
            default -> this;
        };
    }

    public boolean requiresTargetSelector() {
        return this == HOMING || this == TARGETED;
    }
}
