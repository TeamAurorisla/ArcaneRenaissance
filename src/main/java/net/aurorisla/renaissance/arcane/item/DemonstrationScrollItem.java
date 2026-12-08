package net.aurorisla.renaissance.arcane.item;

import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.aurorisla.renaissance.arcane.spell.cast.CastResult;
import net.aurorisla.renaissance.arcane.spell.cast.SpellCasting;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Creative-only carrier: releases its spell without mana and without a cooldown, so player
 * attributes and mastery still apply.
 */
public final class DemonstrationScrollItem extends Item {
    private static final String PREFIX = "item.arcane_renaissance.demonstration_scroll.";

    public DemonstrationScrollItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player,
                                                           @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.success(stack);
        }
        ResourceLocation spell = SpellItemStacks.spellOf(stack);
        if (spell == null) {
            serverPlayer.displayClientMessage(Component.translatable(PREFIX + "empty"), true);
            return InteractionResultHolder.fail(stack);
        }
        SpellMastery stage = SpellbookManager.stage(serverPlayer, spell);
        CastResult result = SpellCasting.castItem(serverPlayer, spell, stage);
        if (result.messageKey() != null) {
            serverPlayer.displayClientMessage(Component.translatable(
                    "item.arcane_renaissance.spell_item.error." + result.messageKey()), true);
            return InteractionResultHolder.fail(stack);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, Item.@NotNull TooltipContext context,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        SpellItemStacks.appendTooltip(stack, context, tooltip, PREFIX);
    }
}
