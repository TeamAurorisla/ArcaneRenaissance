package net.aurorisla.renaissance.arcane.client;

import net.aurorisla.renaissance.arcane.block.utility.inscriber.InscriberMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/**
 * Inscriber screen. Drawn without a texture: a plain workshop panel, slot wells, a progress bar and
 * the lava/conflict labels.
 */
public final class InscriberScreen extends AbstractContainerScreen<InscriberMenu> {
    private static final int PROGRESS_X = 26;
    private static final int PROGRESS_Y = 84;
    private static final int PROGRESS_WIDTH = 32;
    private static final int BAR_HEIGHT = 6;

    public InscriberScreen(InscriberMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 195;
        this.titleLabelX = 6;
        this.titleLabelY = 3;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = this.leftPos;
        int top = this.topPos;
        graphics.fill(left, top, left + this.imageWidth, top + this.imageHeight, 0xFFC6C6C6);
        graphics.fill(left, top, left + this.imageWidth, top + 1, 0xFF8B8B8B);
        graphics.fill(left, top, left + 1, top + this.imageHeight, 0xFF8B8B8B);
        graphics.fill(left + this.imageWidth - 1, top, left + this.imageWidth, top + this.imageHeight, 0xFF373737);
        graphics.fill(left, top + this.imageHeight - 1, left + this.imageWidth, top + this.imageHeight, 0xFF373737);

        this.slot(graphics, left + 26, top + 24);
        for (int index = 0; index < 3; index++) {
            this.slot(graphics, left + 62 + index * 18, top + 24);
        }
        this.slot(graphics, left + 62, top + 52);
        this.slot(graphics, left + 134, top + 24);
        this.slot(graphics, left + 134, top + 52);
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.slot(graphics, left + 8 + column * 18, top + 113 + row * 18);
            }
        }
        for (int column = 0; column < 9; column++) {
            this.slot(graphics, left + 8 + column * 18, top + 171);
        }

        graphics.fill(left + PROGRESS_X, top + PROGRESS_Y, left + PROGRESS_X + PROGRESS_WIDTH,
                top + PROGRESS_Y + BAR_HEIGHT, 0xFF373737);
        int filled = Mth.ceil(this.menu.progress() * PROGRESS_WIDTH);
        if (filled > 0) {
            graphics.fill(left + PROGRESS_X, top + PROGRESS_Y, left + PROGRESS_X + filled,
                    top + PROGRESS_Y + BAR_HEIGHT, 0xFF5E9A3A);
        }
    }

    private void slot(GuiGraphics graphics, int x, int y) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF373737);
        graphics.fill(x, y, x + 16, y + 16, 0xFF8B8B8B);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);
        Component lava = Component.translatable("container.arcane_renaissance.inscriber.lava",
                this.menu.lavaMb(), this.menu.fuelCapacity());
        graphics.drawString(this.font, lava, 8, 94, 0x404040, false);
        if (this.menu.conflict()) {
            graphics.drawString(this.font,
                    Component.translatable("container.arcane_renaissance.inscriber.conflict"), 70, 94, 0x9A2A2A,
                    false);
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
