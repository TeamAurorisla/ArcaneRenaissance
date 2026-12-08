package net.aurorisla.renaissance.arcane.client;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public final class KilnScreen extends AbstractContainerScreen<KilnMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "textures/gui/kiln.png");
    private static final int PANEL_WIDTH = 176;
    private static final int PANEL_HEIGHT = 195;
    private static final int PLUGIN_PANEL_WIDTH = 27;
    private static final int PLUGIN_PANEL_TOP = 24;
    private static final int PLUGIN_PANEL_HEIGHT = 85;
    private static final int SPRITE_ROW_Y = 196;
    private static final int PLUGIN_BUTTON_X = 176;
    private static final int PLUGIN_BUTTON_Y = 3;
    private static final int PLUGIN_BUTTON_ACTIVE_TEXTURE_X = 200;
    private static final int CRUCIBLE_MASK_X = 24;
    private static final int CRUCIBLE_MASK_Y = 37;
    private static final int CRUCIBLE_MASK_WIDTH = 36;
    private static final int CRUCIBLE_MASK_HEIGHT = 18;

    public KilnScreen(KilnMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = PANEL_WIDTH + PLUGIN_PANEL_WIDTH;
        this.imageHeight = PANEL_HEIGHT;
        this.titleLabelX = 6;
        this.titleLabelY = 3;
    }

    @Override
    protected void init() {
        super.init();
        Component label = Component.translatable("container.arcane_renaissance.kiln.plugins");
        Button button = new Button(Button.builder(label, ignored -> this.menu.togglePluginSlots())
                .bounds(this.leftPos + PLUGIN_BUTTON_X, this.topPos + PLUGIN_BUTTON_Y, 21, 19)) {
            @Override
            protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
                boolean expanded = KilnScreen.this.menu.arePluginSlotsVisible();
                int textureX = expanded ? PLUGIN_BUTTON_ACTIVE_TEXTURE_X : PLUGIN_BUTTON_X;
                graphics.blit(TEXTURE, this.getX(), this.getY(), textureX, PLUGIN_BUTTON_Y, this.getWidth(), this.getHeight());
                if (expanded) {
                    graphics.blit(TEXTURE, this.getX() + 4, this.getY() + 5, 86, SPRITE_ROW_Y, 12, 12);
                }
            }

            @Override
            public void playDownSound(SoundManager soundManager) {
                soundManager.play(SimpleSoundInstance.forUI(SoundEvents.LEVER_CLICK, 1.0F));
            }
        };
        button.setTooltip(Tooltip.create(label));
        this.addRenderableWidget(button);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
        if (this.menu.isOutputFull() && this.isHovering(72, 30, 32, 15, mouseX, mouseY)) {
            graphics.renderTooltip(this.font, Component.translatable("container.arcane_renaissance.kiln.output_full"), mouseX, mouseY);
        } else if (!this.menu.hasCrucible() && this.isHovering(CRUCIBLE_MASK_X, CRUCIBLE_MASK_Y,
                CRUCIBLE_MASK_WIDTH, CRUCIBLE_MASK_HEIGHT, mouseX, mouseY)) {
            graphics.renderTooltip(this.font, Component.translatable("container.arcane_renaissance.kiln.requires_crucible"), mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        if (this.menu.arePluginSlotsVisible()) {
            graphics.blit(TEXTURE, this.leftPos + PANEL_WIDTH, this.topPos + PLUGIN_PANEL_TOP,
                    PANEL_WIDTH, PLUGIN_PANEL_TOP, PLUGIN_PANEL_WIDTH, PLUGIN_PANEL_HEIGHT);
        }
        if (!this.menu.hasCrucible()) {
            graphics.blit(TEXTURE, this.leftPos + CRUCIBLE_MASK_X, this.topPos + CRUCIBLE_MASK_Y,
                    1, SPRITE_ROW_Y, CRUCIBLE_MASK_WIDTH, CRUCIBLE_MASK_HEIGHT);
        }

        int flame = Mth.ceil(this.menu.burnProgress() * 14);
        if (flame > 0) {
            graphics.blit(TEXTURE, this.leftPos + 34, this.topPos + 72 - flame, 70, SPRITE_ROW_Y + 14 - flame, 16, flame);
        }
        int progress = Mth.ceil(this.menu.cookProgress() * 31);
        if (progress > 0) {
            graphics.blit(TEXTURE, this.leftPos + 73, this.topPos + 30, 38, SPRITE_ROW_Y, progress, 14);
        }
    }
}
