package net.aurorisla.renaissance.arcane.spell;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

/**
 * Fixed mastery ladder. Declaration order is the advancement order.
 */
public enum SpellMastery implements StringRepresentable {
    NOVICE("novice"),
    ADEPT("adept"),
    EXPERT("expert"),
    RESONANT("resonant"),
    HARMONIOUS("harmonious");

    public static final Codec<SpellMastery> CODEC = StringRepresentable.fromEnum(SpellMastery::values);
    private final String id;

    SpellMastery(String id) {
        this.id = id;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.id;
    }

    public boolean isBaseStage() {
        return this == NOVICE;
    }

    public static SpellMastery fromName(String name) {
        for (SpellMastery stage : values()) {
            if (stage.id.equals(name)) {
                return stage;
            }
        }
        throw new IllegalArgumentException("Unknown mastery " + name);
    }

    public static SpellMastery byId(int id) {
        SpellMastery[] values = values();
        return values[Math.clamp(id, 0, values.length - 1)];
    }
}
