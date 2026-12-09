package net.aurorisla.renaissance.arcane;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * Server config. The initial spell list is data-driven through the config as the design requires;
 * the default is empty until the per-school starter content is decided.
 */
public final class ARConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> INITIAL_SPELLS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("spells");
        INITIAL_SPELLS = builder
                .comment("Spell ids unlocked once, the first time a player joins.",
                        "Example: [\"arcane_renaissance:fireball\"]")
                .defineListAllowEmpty("initial_spells", List.of(), ARConfig::isSpellId);
        builder.pop();
        SPEC = builder.build();
    }

    private ARConfig() {
    }

    private static boolean isSpellId(Object value) {
        if (!(value instanceof String text) || text.isBlank() || text.indexOf(':') <= 0) {
            return false;
        }
        return ResourceLocation.tryParse(text) != null;
    }
}
