package net.aurorisla.renaissance.arcane.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

/**
 * Opens the portable spellbook. The binding is rebindable; the default is unused in vanilla.
 */
public final class SpellbookKeys {
    public static final KeyMapping OPEN = new KeyMapping("key.arcane_renaissance.spellbook",
            GLFW.GLFW_KEY_B, "key.categories.arcane_renaissance");

    private SpellbookKeys() {
    }

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(OPEN);
    }

    public static void tick() {
        Minecraft game = Minecraft.getInstance();
        while (OPEN.consumeClick()) {
            if (game.screen == null && game.player != null) {
                game.setScreen(new SpellbookScreen());
            }
        }
    }
}
