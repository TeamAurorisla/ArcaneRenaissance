package net.aurorisla.renaissance.arcane.client;

import net.aurorisla.renaissance.arcane.block.utility.assembler.StaffAssemblerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

/**
 * Staff assembler: four part slots, a preview slot and the part labels.
 */
public final class StaffAssemblerScreen extends AbstractContainerScreen<StaffAssemblerMenu> {
    private static final String[] PART_KEYS = {
            "staff_part.arcane_renaissance.shaft",
            "staff_part.arcane_renaissance.core",
            "staff_part.arcane_renaissance.heart",
            "staff_part.arcane_renaissance.binding"
    };

    public StaffAssemblerScreen(StaffAssemblerMenu menu, Inventory inventory, Component title) {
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

        for (int index = 0; index < 4; index++) {
            this.slot(graphics, left + 26, top + 17 + index * 18);
        }
        this.slot(graphics, left + 80, top + 17);
        for (int index = 0; index < 3; index++) {
            this.slot(graphics, left + 80, top + 39 + index * 18);
        }
        this.slot(graphics, left + 134, top + 44);
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.slot(graphics, left + 8 + column * 18, top + 113 + row * 18);
            }
        }
        for (int column = 0; column < 9; column++) {
            this.slot(graphics, left + 8 + column * 18, top + 171);
        }
    }

    private void slot(GuiGraphics graphics, int x, int y) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF373737);
        graphics.fill(x, y, x + 16, y + 16, 0xFF8B8B8B);
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);
        for (int index = 0; index < PART_KEYS.length; index++) {
            graphics.drawString(this.font, Component.translatable(PART_KEYS[index]), 8, 21 + index * 18,
                    0x404040, false);
        }
        graphics.drawString(this.font, Component.translatable("container.arcane_renaissance.staff_assembler.staff"),
                72, 6, 0x404040, false);
        graphics.drawString(this.font, Component.translatable("container.arcane_renaissance.staff_assembler.rune"),
                72, 29, 0x404040, false);
        graphics.drawString(this.font, Component.translatable("container.arcane_renaissance.staff_assembler.output"),
                124, 30, 0x404040, false);
        if (this.menu.dismantling()) {
            graphics.drawString(this.font, Component.translatable("container.arcane_renaissance.staff_assembler.dismantle"),
                    124, 6, 0xA03030, false);
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
