package net.aurorisla.renaissance.arcane.client;

import net.aurorisla.renaissance.arcane.item.StaffItem;
import net.aurorisla.renaissance.arcane.mana.ManaText;
import net.aurorisla.renaissance.arcane.momentum.MomentumData;
import net.aurorisla.renaissance.arcane.network.CastStatePayload;
import net.aurorisla.renaissance.arcane.spell.SpellDefinition;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spell.SpellRarity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Provisional candidate list shown while a staff is held. R3 replaces it with the spell selection
 * screen; this list only exposes the server-side session for play testing.
 */
public final class CastHud implements LayeredDraw.Layer {
    private static final int LINE_HEIGHT = 11;
    private static final int MARGIN = 10;
    private static final int TEXT_COLOR = 0xFFFFFF;
    private static final int SELECTED_COLOR = 0xFFD47A;
    private static final int DIM_COLOR = 0x9AA0A6;
    private static final int BACKGROUND = 0x60000000;
    private static final int HIGHLIGHT = 0x40FFD47A;

    @Override
    public void render(@NotNull GuiGraphics graphics, @NotNull DeltaTracker deltaTracker) {
        Minecraft game = Minecraft.getInstance();
        if (game.player == null || game.level == null || game.options.hideGui || game.screen != null
                || !(game.player.getMainHandItem().getItem() instanceof StaffItem)) {
            return;
        }
        CastStatePayload state = ClientCastState.current();
        if (state == null || state.candidates().isEmpty()) {
            return;
        }

        int selected = Math.clamp(state.selected(), 0, state.candidates().size() - 1);
        List<Component> lines = new ArrayList<>();
        lines.add(this.costLine(game, state.candidates().get(selected)));
        for (int index = 0; index < state.candidates().size(); index++) {
            Component name = Component.translatable(SpellDefinitions.nameKey(state.candidates().get(index)));
            lines.add(Component.translatable("hud.arcane_renaissance.cast.slot", index + 1, name)
                    .withStyle(index == selected ? ChatFormatting.GOLD : ChatFormatting.WHITE));
        }
        state.preview().ifPresent(preview -> lines.add(Component
                .translatable("hud.arcane_renaissance.cast.preview",
                        Component.translatable(SpellDefinitions.nameKey(preview)))
                .withStyle(ChatFormatting.DARK_GRAY)));

        int width = lines.stream().mapToInt(game.font::width).max().orElse(0);
        int top = Math.max(MARGIN, graphics.guiHeight() / 2 - lines.size() * LINE_HEIGHT / 2);
        graphics.fill(MARGIN - 2, top - 2, MARGIN + width + 2, top + lines.size() * LINE_HEIGHT, BACKGROUND);

        int selectedTop = top + LINE_HEIGHT + selected * LINE_HEIGHT;
        graphics.fill(MARGIN - 2, selectedTop - 1, MARGIN + width + 2, selectedTop + LINE_HEIGHT - 1, HIGHLIGHT);

        for (int index = 0; index < lines.size(); index++) {
            int color = index == 0 ? DIM_COLOR : (index - 1 == selected ? SELECTED_COLOR : TEXT_COLOR);
            graphics.drawString(game.font, lines.get(index), MARGIN, top + index * LINE_HEIGHT, color, true);
        }
        this.renderMomentum(graphics, game, state, top, width);
    }

    /**
     * Epic candidates carry a golden frame whose alpha follows the current momentum.
     */
    private void renderMomentum(GuiGraphics graphics, Minecraft game, CastStatePayload state, int top, int width) {
        int epicRow = -1;
        for (int index = 0; index < state.candidates().size(); index++) {
            ResourceLocation spell = state.candidates().get(index);
            boolean epic = SpellDefinitions.get(game.level.registryAccess(), spell)
                    .map(definition -> definition.rarity() == SpellRarity.EPIC)
                    .orElse(false);
            if (epic) {
                epicRow = index;
                break;
            }
        }
        if (epicRow < 0) {
            return;
        }
        int rowTop = top + LINE_HEIGHT + epicRow * LINE_HEIGHT;
        int alpha = 0x30 + (int) (0xCF * (state.momentum() / (double) MomentumData.MAX));
        int color = (alpha << 24) | 0xFFD47A;
        graphics.fill(MARGIN - 2, rowTop - 1, MARGIN + width + 2, rowTop, color);
        graphics.fill(MARGIN - 2, rowTop + LINE_HEIGHT - 2, MARGIN + width + 2, rowTop + LINE_HEIGHT - 1, color);
        graphics.fill(MARGIN - 2, rowTop - 1, MARGIN - 1, rowTop + LINE_HEIGHT - 1, color);
        graphics.fill(MARGIN + width + 1, rowTop - 1, MARGIN + width + 2, rowTop + LINE_HEIGHT - 1, color);
        Component label = Component.translatable("hud.arcane_renaissance.cast.momentum", state.momentum(),
                MomentumData.MAX);
        graphics.drawString(game.font, label, MARGIN, top - LINE_HEIGHT, color, true);
    }

    private Component costLine(Minecraft game, ResourceLocation spell) {
        Optional<SpellDefinition> definition = SpellDefinitions.get(game.level.registryAccess(), spell);
        return definition.map(value -> Component.translatable("hud.arcane_renaissance.cast.cost",
                        ManaText.formatAmount(value.manaCost())))
                .orElseGet(() -> Component.translatable("hud.arcane_renaissance.cast.cost", "?"));
    }
}
