package net.aurorisla.renaissance.arcane.item;

import net.aurorisla.renaissance.arcane.mana.ManaText;
import net.aurorisla.renaissance.arcane.registry.ARDataComponents;
import net.aurorisla.renaissance.arcane.spell.SpellDefinition;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Shared construction and tooltip for items carrying one spell in the spell_id component.
 */
public final class SpellItemStacks {
    private SpellItemStacks() {
    }

    public static ItemStack create(Item item, ResourceLocation spell) {
        ItemStack stack = new ItemStack(item);
        stack.set(ARDataComponents.SPELL_ID.get(), spell);
        return stack;
    }

    @Nullable
    public static ResourceLocation spellOf(ItemStack stack) {
        return stack.get(ARDataComponents.SPELL_ID.get());
    }

    public static void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                     String prefix) {
        ResourceLocation spell = spellOf(stack);
        if (spell == null) {
            tooltip.add(Component.translatable(prefix + "empty").withStyle(ChatFormatting.GRAY));
            return;
        }
        SpellDefinition definition = SpellDefinitions.get(context.registries(), spell).orElse(null);
        if (definition == null) {
            tooltip.add(Component.translatable(prefix + "unavailable", spell.toString())
                    .withStyle(ChatFormatting.RED));
            return;
        }
        tooltip.add(Component.translatable(SpellDefinitions.nameKey(spell)).withStyle(definition.rarity().color()));
        tooltip.add(Component.translatable(prefix + "school",
                        Component.translatable(SpellDefinitions.schoolNameKey(definition.school())))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(prefix + "mana", ManaText.formatAmount(definition.manaCost()))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(SpellDefinitions.descriptionKey(spell)).withStyle(ChatFormatting.DARK_GRAY));
    }
}
