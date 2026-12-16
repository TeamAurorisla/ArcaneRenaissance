package net.aurorisla.renaissance.arcane;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public final class ARConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> INITIAL_SPELLS;

    static {
        var builder = new ModConfigSpec.Builder();
        builder.push("spells");
        INITIAL_SPELLS = builder.comment("Unlock once on login. Empty keeps players eligible.",
                        "Example: [\"arcane_renaissance:fireball\"]")
                .defineListAllowEmpty("initial_spells", List.of(), value -> value instanceof String);
        builder.pop();
        SPEC = builder.build();
    }

    private ARConfig() {
    }
}
