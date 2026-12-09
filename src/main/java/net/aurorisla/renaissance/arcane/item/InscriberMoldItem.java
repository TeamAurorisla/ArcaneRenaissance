package net.aurorisla.renaissance.arcane.item;

import net.aurorisla.renaissance.arcane.block.utility.inscriber.InscriberMoldMaterial;
import net.aurorisla.renaissance.arcane.registry.ARDataComponents;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.aurorisla.renaissance.arcane.spell.SpellDefinitions;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Inscriber mold: carries the engraved pattern, its material durability and the remaining uses.
 */
public final class InscriberMoldItem extends Item {
    private static final String PREFIX = "item.arcane_renaissance.inscriber_mold.";

    public InscriberMoldItem(Properties properties) {
        super(properties);
    }

    public static ItemStack create(ResourceLocation pattern, InscriberMoldMaterial material) {
        ItemStack stack = new ItemStack(ARItems.INSCRIBER_MOLD.get());
        stack.set(ARDataComponents.INSCRIBER_PATTERN.get(), pattern);
        stack.set(ARDataComponents.INSCRIBER_MATERIAL.get(), material);
        stack.set(ARDataComponents.INSCRIBER_USES.get(), material.uses());
        return stack;
    }

    @Nullable
    public static ResourceLocation patternOf(ItemStack stack) {
        return stack.get(ARDataComponents.INSCRIBER_PATTERN.get());
    }

    public static InscriberMoldMaterial materialOf(ItemStack stack) {
        InscriberMoldMaterial material = stack.get(ARDataComponents.INSCRIBER_MATERIAL.get());
        return material == null ? InscriberMoldMaterial.WOOD : material;
    }

    public static int usesLeft(ItemStack stack) {
        Integer uses = stack.get(ARDataComponents.INSCRIBER_USES.get());
        return uses == null ? materialOf(stack).uses() : uses;
    }

    /**
     * Spends one use and returns the resulting mold stack, or an empty stack when it breaks.
     */
    public static ItemStack wear(ItemStack stack) {
        int left = usesLeft(stack) - 1;
        if (left <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack worn = stack.copyWithCount(1);
        worn.set(ARDataComponents.INSCRIBER_USES.get(), left);
        return worn;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, Item.@NotNull TooltipContext context,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        ResourceLocation pattern = patternOf(stack);
        if (pattern != null) {
            Component name = SpellDefinitions.get(context.registries(), pattern)
                    .map(definition -> Component.translatable(SpellDefinitions.nameKey(pattern)))
                    .orElseGet(() -> Component.literal(pattern.toString()));
            tooltip.add(Component.translatable(PREFIX + "pattern", name).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable(PREFIX + "material",
                        Component.translatable(PREFIX + "material." + materialOf(stack).getSerializedName()))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(PREFIX + "uses", usesLeft(stack)).withStyle(ChatFormatting.DARK_GRAY));
    }
}
