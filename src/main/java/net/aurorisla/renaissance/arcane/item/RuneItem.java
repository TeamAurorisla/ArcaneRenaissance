package net.aurorisla.renaissance.arcane.item;

import net.aurorisla.renaissance.arcane.registry.ARDataComponents;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.aurorisla.renaissance.arcane.staff.RuneDefinition;
import net.aurorisla.renaissance.arcane.staff.RuneDefinitions;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;

/**
 * A rune item carrying its datapack rune id. Elemental runes convert the staff missile school.
 */
public final class RuneItem extends Item {
    private static final String PREFIX = "item.arcane_renaissance.rune.";

    public RuneItem(Properties properties) {
        super(properties);
    }

    public static ItemStack create(ResourceLocation rune) {
        ItemStack stack = new ItemStack(ARItems.RUNE.get());
        stack.set(ARDataComponents.RUNE_ID.get(), rune);
        return stack;
    }

    @Nullable
    public static ResourceLocation runeOf(ItemStack stack) {
        return stack.get(ARDataComponents.RUNE_ID.get());
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, Item.@NotNull TooltipContext context,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        ResourceLocation rune = runeOf(stack);
        if (rune == null) {
            return;
        }
        tooltip.add(Component.translatable(RuneDefinitions.nameKey(rune)).withStyle(ChatFormatting.LIGHT_PURPLE));
        RuneDefinition definition = RuneDefinitions.get(context.registries(), rune).orElse(null);
        if (definition == null) {
            return;
        }
        definition.school().ifPresent(school -> tooltip.add(Component
                .translatable(PREFIX + "school", Component.translatable(SpellDefinitions.schoolNameKey(school)))
                .withStyle(ChatFormatting.GRAY)));
        addModifier(tooltip, "spell_power", definition.spellPower());
        addModifier(tooltip, "efficiency", definition.efficiency());
        addModifier(tooltip, "durability", definition.durability());
        addModifier(tooltip, "attack_speed", definition.attackSpeed());
        definition.affinities().forEach((school, value) -> tooltip.add(Component
                .translatable(PREFIX + "affinity",
                        Component.translatable(SpellDefinitions.schoolNameKey(school)), percent(value))
                .withStyle(ChatFormatting.DARK_GRAY)));
        tooltip.add(Component.translatable(PREFIX + "hint").withStyle(ChatFormatting.DARK_GRAY));
    }

    private static void addModifier(List<Component> tooltip, String key, double value) {
        if (value != 0.0) {
            tooltip.add(Component.translatable(PREFIX + key, percent(value)).withStyle(ChatFormatting.GRAY));
        }
    }

    private static String percent(double value) {
        return String.format(Locale.ROOT, "%+.0f%%", value);
    }
}
