package net.aurorisla.renaissance.arcane.item;

import net.aurorisla.renaissance.arcane.mana.ManaText;
import net.aurorisla.renaissance.arcane.registry.ARDataComponents;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.aurorisla.renaissance.arcane.spell.SpellDefinition;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookManager;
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

import javax.annotation.Nullable;
import java.util.List;

/**
 * Scroll carrying one spell id in a data component. Using it unlocks the spell for the player; the
 * unlock entry is shared with future reward sources.
 */
public final class SpellScrollItem extends Item {
    private static final String PREFIX = "item.arcane_renaissance.spell_scroll.";

    public SpellScrollItem(Properties properties) {
        super(properties);
    }

    public static ItemStack create(ResourceLocation spell) {
        ItemStack stack = new ItemStack(ARItems.SPELL_SCROLL.get());
        stack.set(ARDataComponents.SPELL_ID.get(), spell);
        return stack;
    }

    @Nullable
    public static ResourceLocation spellOf(ItemStack stack) {
        return stack.get(ARDataComponents.SPELL_ID.get());
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.success(stack);
        }
        ResourceLocation spell = spellOf(stack);
        if (spell == null) {
            serverPlayer.displayClientMessage(Component.translatable(PREFIX + "empty"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (SpellDefinitions.get(level.registryAccess(), spell).isEmpty()) {
            serverPlayer.displayClientMessage(
                    Component.translatable(PREFIX + "unavailable", spell.toString()), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!SpellbookManager.unlock(serverPlayer, spell)) {
            serverPlayer.displayClientMessage(Component.translatable(PREFIX + "known"), true);
            return InteractionResultHolder.fail(stack);
        }
        stack.consume(1, serverPlayer);
        serverPlayer.displayClientMessage(Component.translatable(PREFIX + "learned",
                Component.translatable(SpellDefinitions.nameKey(spell))), true);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, Item.@NotNull TooltipContext context, @NotNull List<Component> tooltip,
                                @NotNull TooltipFlag flag) {
        appendSpellDetails(stack, context, tooltip, true);
    }

    static void appendSpellDetails(ItemStack stack, TooltipContext context, List<Component> tooltip, boolean showCost) {
        ResourceLocation spell = spellOf(stack);
        if (spell == null) {
            tooltip.add(Component.translatable(PREFIX + "empty").withStyle(ChatFormatting.GRAY));
            return;
        }
        SpellDefinition definition = SpellDefinitions.get(context.registries(), spell).orElse(null);
        if (definition == null) {
            tooltip.add(Component.translatable(PREFIX + "unavailable", spell.toString())
                    .withStyle(ChatFormatting.RED));
            return;
        }
        tooltip.add(Component.translatable(SpellDefinitions.nameKey(spell)).withStyle(definition.rarity().color()));
        tooltip.add(Component.translatable(PREFIX + "school",
                        Component.translatable(SpellDefinitions.schoolNameKey(definition.school())))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(PREFIX + "rarity",
                        Component.translatable("rarity.arcane_renaissance." + definition.rarity().getSerializedName()))
                .withStyle(ChatFormatting.GRAY));
        if (showCost) {
            tooltip.add(Component.translatable(PREFIX + "mana", ManaText.formatAmount(definition.manaCost()))
                    .withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable(SpellDefinitions.descriptionKey(spell)).withStyle(ChatFormatting.DARK_GRAY));
    }
}
