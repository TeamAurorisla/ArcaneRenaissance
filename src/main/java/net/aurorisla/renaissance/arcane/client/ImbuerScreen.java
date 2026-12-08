package net.aurorisla.renaissance.arcane.client;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.imbuer.ImbuerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public final class ImbuerScreen extends AbstractContainerScreen<ImbuerMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "textures/gui/imbuer.png");
    private static final int PROGRESS_WIDTH = 58;
    private static final int PILLAR_X = 58;
    private static final int PILLAR_Y = 89;
    private static final int PILLAR_STEP = 10;
    private static final int EFFICIENCY_CENTER = 136;

    public ImbuerScreen(ImbuerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 195;
        this.titleLabelX = 6;
        this.titleLabelY = 3;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        int progress = Mth.ceil(this.menu.progress() * PROGRESS_WIDTH);
        if (progress > 0) {
            graphics.blit(TEXTURE, this.leftPos + 61, this.topPos + 46, 1, 196, progress, 11);
        }
        for (int index = 0; index < this.menu.boundPillars(); index++) {
            graphics.blit(TEXTURE, this.leftPos + PILLAR_X + index * PILLAR_STEP, this.topPos + PILLAR_Y, 1, 208, 9, 9);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);
        String efficiency = this.menu.efficiency() + "%";
        graphics.drawString(this.font, efficiency, EFFICIENCY_CENTER - this.font.width(efficiency) / 2, 90, 0x34323A, false);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
