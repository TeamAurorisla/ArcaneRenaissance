package net.aurorisla.renaissance.arcane.item;

import net.aurorisla.renaissance.arcane.registry.ARDataComponents;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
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

public final class SpellCardItem extends Item {
    private static final String PREFIX = "item.arcane_renaissance.spell_card";

    public SpellCardItem(Properties properties) {
        super(properties);
    }

    public static ItemStack create(ResourceLocation spell) {
        ItemStack stack = new ItemStack(ARItems.SPELL_CARD.get());
        stack.set(ARDataComponents.SPELL_ID.get(), spell);
        return stack;
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        ResourceLocation id = SpellScrollItem.spellOf(stack);
        return id == null ? super.getName(stack)
                : Component.translatable(PREFIX + ".named", Component.translatable(SpellDefinitions.nameKey(id)));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, Item.@NotNull TooltipContext context,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable(PREFIX + ".hint").withStyle(ChatFormatting.AQUA));
        SpellScrollItem.appendSpellDetails(stack, context, tooltip, false);
        var id = SpellScrollItem.spellOf(stack);
        if (id != null) {
            SpellDefinitions.get(context.registries(), id).ifPresent(definition -> {
                int ticks = definition.cardCooldownTicks();
                tooltip.add(ticks > 0
                        ? Component.translatable(PREFIX + ".duration", ticks / 20.0).withStyle(ChatFormatting.GRAY)
                        : Component.translatable(PREFIX + ".unavailable").withStyle(ChatFormatting.RED));
            });
        }
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer caster)) {
            return InteractionResultHolder.success(stack);
        }
        ResourceLocation id = SpellScrollItem.spellOf(stack);
        var definition = id == null ? null : SpellDefinitions.get(caster.registryAccess(), id).orElse(null);
        if (definition == null || definition.cardCooldownTicks() == 0) {
            caster.displayClientMessage(Component.translatable(PREFIX + ".unavailable"), true);
            return InteractionResultHolder.fail(stack);
        }
        long remaining = SpellCasting.useCard(caster, id, definition);
        if (remaining > 0) {
            caster.displayClientMessage(Component.translatable(PREFIX + ".cooldown", (remaining + 19) / 20), true);
        } else if (remaining == -2) {
            caster.displayClientMessage(Component.translatable("casting.arcane_renaissance.failed"), true);
        } else if (remaining < 0) {
            caster.displayClientMessage(Component.translatable("casting.arcane_renaissance.aim"), true);
        } else {
            caster.displayClientMessage(Component.translatable("casting.arcane_renaissance.success",
                    Component.translatable(SpellDefinitions.nameKey(id))), true);
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.fail(stack);
    }
}
