package net.aurorisla.renaissance.arcane.client;

import net.aurorisla.renaissance.arcane.block.utility.concentrator.ConcentratorMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/**
 * Concentrator interface: two concentric rings with the four role slots on the inner circle, the
 * output and lava gauge on the right and the progress bar under the rings.
 */
public final class ConcentratorScreen extends AbstractContainerScreen<ConcentratorMenu> {
    private static final int CENTER_X = 80;
    private static final int CENTER_Y = 35;
    private static final int OUTER_RADIUS = 44;
    private static final int INNER_RADIUS = 26;
    private static final String[] ROLE_KEYS = {
            "concentrator.arcane_renaissance.core",
            "concentrator.arcane_renaissance.guide",
            "concentrator.arcane_renaissance.stabilizer",
            "concentrator.arcane_renaissance.activator"
    };

    public ConcentratorScreen(ConcentratorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 195;
        this.titleLabelX = 6;
        this.titleLabelY = 3;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = this.leftPos;
        int top = this.topPos;
        graphics.fill(left, top, left + this.imageWidth, top + this.imageHeight, 0xFFC6C6C6);
        graphics.fill(left, top, left + this.imageWidth, top + 1, 0xFF8B8B8B);
        graphics.fill(left, top, left + 1, top + this.imageHeight, 0xFF8B8B8B);
        graphics.fill(left + this.imageWidth - 1, top, left + this.imageWidth, top + this.imageHeight, 0xFF373737);
        graphics.fill(left, top + this.imageHeight - 1, left + this.imageWidth, top + this.imageHeight, 0xFF373737);

        this.ring(graphics, left + CENTER_X, top + CENTER_Y, OUTER_RADIUS, 0xFF7A5A3A);
        this.ring(graphics, left + CENTER_X, top + CENTER_Y, INNER_RADIUS, 0xFFAE8A5C);
        this.slot(graphics, left + 71, top + 26);
        this.slot(graphics, left + 71, top + 8);
        this.slot(graphics, left + 53, top + 26);
        this.slot(graphics, left + 89, top + 26);
        this.slot(graphics, left + 143, top + 26);
        this.slot(graphics, left + 125, top + 26);

        int barTop = top + 58;
        int barWidth = 64;
        graphics.fill(left + 48, barTop, left + 48 + barWidth, barTop + 5, 0xFF373737);
        graphics.fill(left + 48, barTop, left + 48 + (int) (barWidth * this.menu.progress()), barTop + 5,
                0xFFB060D0);
        this.fuelBar(graphics, left + 164, top + 20);
    }

    private void fuelBar(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 6, y + 40, 0xFF373737);
        int filled = this.menu.lavaMb() * 38 / Math.max(1, this.menu.fuelCapacity());
        graphics.fill(x + 1, y + 39 - filled, x + 5, y + 39, 0xFFE05A1E);
    }

    private void ring(GuiGraphics graphics, int centerX, int centerY, int radius, int color) {
        for (int step = 0; step < 72; step++) {
            double angle = Math.PI * 2.0 * step / 72.0;
            int x = centerX + (int) Math.round(Math.cos(angle) * radius);
            int y = centerY + (int) Math.round(Math.sin(angle) * radius);
            graphics.fill(x, y, x + 2, y + 1, color);
        }
    }

    private void slot(GuiGraphics graphics, int x, int y) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF373737);
        graphics.fill(x, y, x + 16, y + 16, 0xFF8B8B8B);
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);
        for (int index = 0; index < ROLE_KEYS.length; index++) {
            graphics.drawString(this.font, Component.translatable(ROLE_KEYS[index]), 6, 76 + index * 9,
                    0x404040, false);
        }
        graphics.drawString(this.font, Component.translatable("container.arcane_renaissance.concentrator.fuel",
                        this.menu.lavaMb(), this.menu.fuelCapacity()), 104, 62, 0x404040, false);
        graphics.drawString(this.font, Component.translatable("container.arcane_renaissance.concentrator.output"),
                143, 17, 0x404040, false);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
