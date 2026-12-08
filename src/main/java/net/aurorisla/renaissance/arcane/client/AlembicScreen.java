package net.aurorisla.renaissance.arcane.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.alembic.AlembicMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

public final class AlembicScreen extends AbstractContainerScreen<AlembicMenu> {
    private static final String TOOLTIP = "container.arcane_renaissance.alembic.";
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "textures/gui/alembic.png");
    private static final int VALVE_X = 151;
    private static final int VALVE_Y = 30;
    private static final int VALVE_WIDTH = 17;
    private static final int VALVE_HEIGHT = 18;
    private static final int TANK_X = 52;
    private static final int TANK_Y = 32;
    private static final int TANK_WIDTH = 48;
    private static final int TANK_HEIGHT = 57;
    private static final int TANK_TEXTURE_X = 177;
    private static final int TANK_TEXTURE_Y = 17;
    private static final int TANK_INSET_X = 2;
    private static final int TANK_INSET_Y = 1;
    private static final float SUBMERGED_GLASS_ALPHA = 0.60F;
    private static final int FIRST_TUBE_X = 117;
    private static final int SECOND_TUBE_X = 135;
    private static final int TUBE_Y = 46;
    private static final int TUBE_WIDTH = 4;
    private static final int TUBE_HEIGHT = 14;
    private static final int TUBE_TEXTURE_X = 194;
    private final AlembicLiquidRenderer liquid = new AlembicLiquidRenderer();

    public AlembicScreen(AlembicMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 195;
        this.titleLabelX = 6;
        this.titleLabelY = 3;
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(new Button(Button.builder(Component.translatable("container.arcane_renaissance.alembic.valve"),
                        button -> this.clickMenuButton(AlembicMenu.TOGGLE_VALVE))
                .bounds(this.leftPos + VALVE_X, this.topPos + VALVE_Y, VALVE_WIDTH, VALVE_HEIGHT)) {
            @Override
            protected void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
                if (AlembicScreen.this.menu.status().isOpen()) {
                    graphics.blit(TEXTURE, this.getX(), this.getY(), 176, 0, 17, 17);
                }
            }

            @Override
            public void playDownSound(@NotNull SoundManager sounds) {
                sounds.play(SimpleSoundInstance.forUI(SoundEvents.LEVER_CLICK, 1.0F));
            }
        });
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        int tankX = this.leftPos + TANK_X;
        int tankY = this.topPos + TANK_Y;
        int fill = this.liquid.render(graphics, this.menu.view(), tankX + TANK_INSET_X, tankY + TANK_INSET_Y,
                TANK_WIDTH - 2 * TANK_INSET_X, TANK_HEIGHT - 2 * TANK_INSET_Y);
        this.renderGlass(graphics, tankX, tankY, fill);
        int height = Math.round(this.menu.progress() * TUBE_HEIGHT);
        if (height > 0) {
            graphics.blit(TEXTURE, this.leftPos + FIRST_TUBE_X, this.topPos + TUBE_Y, TUBE_TEXTURE_X, 0, TUBE_WIDTH, height);
            graphics.blit(TEXTURE, this.leftPos + SECOND_TUBE_X, this.topPos + TUBE_Y, TUBE_TEXTURE_X, 0, TUBE_WIDTH, height);
        }
    }

    private void renderGlass(GuiGraphics graphics, int x, int y, int fill) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            if (fill == 0) {
                blitGlass(graphics, x, y, 0, 0, TANK_WIDTH, TANK_HEIGHT);
                return;
            }
            int bottom = TANK_HEIGHT - TANK_INSET_Y;
            int surface = bottom - fill;
            blitGlass(graphics, x, y, 0, 0, TANK_WIDTH, surface);
            blitGlass(graphics, x, y, 0, surface, TANK_INSET_X, fill);
            blitGlass(graphics, x, y, TANK_WIDTH - TANK_INSET_X, surface, TANK_INSET_X, fill);
            blitGlass(graphics, x, y, 0, bottom, TANK_WIDTH, TANK_INSET_Y);
            graphics.setColor(1.0F, 1.0F, 1.0F, SUBMERGED_GLASS_ALPHA);
            blitGlass(graphics, x, y, TANK_INSET_X, surface, TANK_WIDTH - 2 * TANK_INSET_X, fill);
        } finally {
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
        }
    }

    private static void blitGlass(GuiGraphics graphics, int x, int y, int offsetX, int offsetY, int width, int height) {
        graphics.blit(TEXTURE, x + offsetX, y + offsetY, TANK_TEXTURE_X + offsetX, TANK_TEXTURE_Y + offsetY, width, height);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
        if (this.isHovering(TANK_X, TANK_Y, TANK_WIDTH, TANK_HEIGHT, mouseX, mouseY)) {
            this.renderTankTooltip(graphics, mouseX, mouseY);
        }
    }

    private void renderTankTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        AlembicMenu.View view = this.menu.view();
        Component solvent = view.solvent().isEmpty() ? Component.translatable(TOOLTIP + "empty")
                : Component.translatable(TOOLTIP + "solvent", view.solvent().getHoverName(), view.solvent().getAmount());
        if (view.materials().isEmpty() && view.results().isEmpty()) {
            graphics.renderTooltip(this.font, solvent, mouseX, mouseY);
        } else {
            graphics.renderTooltip(this.font, List.of(solvent),
                    Optional.of(new AlembicTankTooltip(view.materials(), view.results(), graphics.guiWidth(), graphics.guiHeight())),
                    mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if ((button == 0 || button == 1) && this.isHovering(TANK_X, TANK_Y, TANK_WIDTH, TANK_HEIGHT, mouseX, mouseY)) {
            if (!this.menu.getCarried().isEmpty()) {
                this.clickMenuButton(AlembicMenu.TRANSFER_SOLVENT);
                return true;
            }
            if (button == 1 && this.menu.view().solvent().isEmpty()) {
                this.clickMenuButton(AlembicMenu.RETRIEVE_DRY_MATERIALS);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void clickMenuButton(int button) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, button);
        }
    }
}
