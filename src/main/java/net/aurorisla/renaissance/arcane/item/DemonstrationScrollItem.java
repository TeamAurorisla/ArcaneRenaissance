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

public final class DemonstrationScrollItem extends Item {
    private static final String PREFIX = "item.arcane_renaissance.demonstration_scroll";

    public DemonstrationScrollItem(Properties properties) {
        super(properties);
    }

    public static ItemStack create(ResourceLocation spell) {
        ItemStack stack = new ItemStack(ARItems.DEMONSTRATION_SCROLL.get());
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
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer caster)) {
            return InteractionResultHolder.success(stack);
        }
        ResourceLocation id = SpellScrollItem.spellOf(stack);
        if (!caster.isAlive() || caster.isSpectator() || !(caster.isCreative() || caster.hasPermissions(2))) {
            caster.displayClientMessage(Component.translatable(PREFIX + ".restricted"), true);
        } else if (id == null) {
            caster.displayClientMessage(Component.translatable("item.arcane_renaissance.spell_scroll.empty"), true);
        } else {
            var definition = SpellDefinitions.get(caster.registryAccess(), id).orElse(null);
            if (definition == null) {
                caster.displayClientMessage(Component.translatable("item.arcane_renaissance.spell_scroll.unavailable",
                        id.toString()), true);
            } else if (SpellCasting.demonstrate(caster, id, definition)) {
                caster.displayClientMessage(Component.translatable("casting.arcane_renaissance.success",
                        Component.translatable(SpellDefinitions.nameKey(id))), true);
                return InteractionResultHolder.consume(stack);
            } else {
                caster.displayClientMessage(Component.translatable("casting.arcane_renaissance.aim"), true);
            }
        }
        return InteractionResultHolder.fail(stack);
    }
}
