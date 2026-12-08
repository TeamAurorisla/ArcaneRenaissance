package net.aurorisla.renaissance.arcane.client;

import net.aurorisla.renaissance.arcane.mana.ManaText;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class ManaHud {
    private static final int MARGIN = 6;
    private static final int COLOR = 0xFFFFFF;

    private ManaHud() {
    }

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui || minecraft.getDebugOverlay().showDebugScreen()) {
            return;
        }
        ClientManaState.current().ifPresent(snapshot -> {
            int lineSpacing = minecraft.font.lineHeight + 2;
            graphics.drawString(minecraft.font, ManaText.stable(snapshot), MARGIN, MARGIN, COLOR);
            graphics.drawString(minecraft.font, ManaText.dynamic(snapshot), MARGIN, MARGIN + lineSpacing, COLOR);
            if (snapshot.overloaded()) {
                graphics.drawString(minecraft.font, ManaText.overload(snapshot), MARGIN, MARGIN + lineSpacing * 2, COLOR);
            }
        });
    }
}
