package net.aurorisla.renaissance.arcane.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class AlembicTankTooltip implements TooltipComponent, ClientTooltipComponent {
    private static final String KEY = "container.arcane_renaissance.alembic.";
    private static final int MAX_COLUMNS = 8;
    private static final int ICON_PITCH = 20;
    private static final int LABEL_HEIGHT = 12;
    private static final int HEADER_AND_MARGIN = 24;
    private static final int SECTION_GAP = 3;

    private final int columns;
    private final List<ItemStack> materials;
    private final List<ItemStack> results;
    @Nullable
    private final Component remaining;

    AlembicTankTooltip(List<ItemStack> materials, List<ItemStack> results, int screenWidth, int screenHeight) {
        this.columns = Mth.clamp((screenWidth - 16) / ICON_PITCH, 1, MAX_COLUMNS);
        this.results = results;
        int heightForMaterials = screenHeight - HEADER_AND_MARGIN - LABEL_HEIGHT - this.sectionHeight(results);
        if (!results.isEmpty()) {
            heightForMaterials -= SECTION_GAP;
        }
        int shown = Math.min(materials.size(), Math.max(1, heightForMaterials / ICON_PITCH) * this.columns);
        if (shown < materials.size()) {
            shown = Math.min(materials.size(), Math.max(1, (heightForMaterials - LABEL_HEIGHT) / ICON_PITCH) * this.columns);
        }
        this.materials = materials.subList(0, shown);
        this.remaining = shown < materials.size()
                ? Component.translatable(KEY + "more_materials", materials.size() - shown) : null;
    }

    @Override
    public int getHeight() {
        int gap = this.materials.isEmpty() || this.results.isEmpty() ? 0 : SECTION_GAP;
        return this.sectionHeight(this.materials) + this.sectionHeight(this.results) + gap
                + (this.remaining == null ? 0 : LABEL_HEIGHT);
    }

    @Override
    public int getWidth(@NotNull Font font) {
        int gridWidth = Math.min(this.columns, Math.max(this.materials.size(), this.results.size())) * ICON_PITCH;
        int materialsLabelWidth = this.materials.isEmpty() ? 0 : font.width(Component.translatable(KEY + "materials"));
        int resultsLabelWidth = this.results.isEmpty() ? 0 : font.width(Component.translatable(KEY + "results"));
        int remainingWidth = this.remaining == null ? 0 : font.width(this.remaining);
        return Math.max(Math.max(gridWidth, remainingWidth), Math.max(materialsLabelWidth, resultsLabelWidth));
    }

    @Override
    public void renderImage(@NotNull Font font, int x, int y, @NotNull GuiGraphics graphics) {
        if (!this.materials.isEmpty()) {
            this.renderSection(font, graphics, x, y, Component.translatable(KEY + "materials"), this.materials);
            y += this.sectionHeight(this.materials);
            if (this.remaining != null) {
                graphics.drawString(font, this.remaining, x, y, 0xAAAAAA, true);
                y += LABEL_HEIGHT;
            }
            y += SECTION_GAP;
        }
        if (!this.results.isEmpty()) {
            this.renderSection(font, graphics, x, y, Component.translatable(KEY + "results"), this.results);
        }
    }

    private int sectionHeight(List<ItemStack> items) {
        return items.isEmpty() ? 0 : LABEL_HEIGHT + Mth.positiveCeilDiv(items.size(), this.columns) * ICON_PITCH;
    }

    private void renderSection(Font font, GuiGraphics graphics, int x, int y, Component title, List<ItemStack> stacks) {
        graphics.drawString(font, title, x, y, 0xFFFFFF, true);
        for (int index = 0; index < stacks.size(); index++) {
            ItemStack stack = stacks.get(index);
            int iconX = x + index % this.columns * ICON_PITCH;
            int iconY = y + LABEL_HEIGHT + index / this.columns * ICON_PITCH;
            graphics.renderItem(stack, iconX, iconY);
            graphics.renderItemDecorations(font, stack, iconX, iconY, Integer.toString(stack.getCount()));
        }
    }
}
