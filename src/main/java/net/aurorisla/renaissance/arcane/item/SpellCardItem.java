package net.aurorisla.renaissance.arcane.item;

import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.aurorisla.renaissance.arcane.spell.cast.CastResult;
import net.aurorisla.renaissance.arcane.spell.cast.SpellCasting;
import net.minecraft.ChatFormatting;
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
 * Inscribed card: releases its spell without mana, always at the base stage, and shares one long
 * item cooldown across every card of the same spell.
 */
public final class SpellCardItem extends Item {
    private static final String PREFIX = "item.arcane_renaissance.spell_card.";
    // The design only fixes "long cooldown"; the exact value waits for the inscription pass.
    private static final int COOLDOWN_TICKS = 1200;

    public SpellCardItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player,
                                                           @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.displayClientMessage(Component.translatable(PREFIX + "cooldown"), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.success(stack);
        }
        ResourceLocation spell = SpellItemStacks.spellOf(stack);
        if (spell == null) {
            serverPlayer.displayClientMessage(Component.translatable(PREFIX + "empty"), true);
            return InteractionResultHolder.fail(stack);
        }
        CastResult result = SpellCasting.castItem(serverPlayer, spell, SpellMastery.NOVICE);
        if (result.messageKey() != null) {
            serverPlayer.displayClientMessage(Component.translatable(
                    "item.arcane_renaissance.spell_item.error." + result.messageKey()), true);
            return InteractionResultHolder.fail(stack);
        }
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, Item.@NotNull TooltipContext context,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        SpellItemStacks.appendTooltip(stack, context, tooltip, PREFIX);
        tooltip.add(Component.translatable(PREFIX + "cooldown_hint")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
