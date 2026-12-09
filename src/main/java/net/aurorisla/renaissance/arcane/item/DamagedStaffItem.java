package net.aurorisla.renaissance.arcane.item;

import net.aurorisla.renaissance.arcane.registry.ARDataComponents;
import net.aurorisla.renaissance.arcane.registry.ARDataMaps;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.aurorisla.renaissance.arcane.staff.StaffMaterial;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * A staff whose durability ran out. It keeps the original components, cannot be repaired and can
 * only be dismantled at the staff assembler.
 */
public final class DamagedStaffItem extends Item {
    private static final String PREFIX = "item.arcane_renaissance.damaged_staff.";
    private static final int[][] EXPERIENCE = {
            {5, 6}, {10, 12}, {17, 20}, {30, 35}, {50, 80}, {120, 150}
    };

    public DamagedStaffItem(Properties properties) {
        super(properties);
    }

    /**
     * Experience granted by dismantling: the tier average of the four parts picks the range.
     */
    public static int dismantleExperience(ItemStack staff, RandomSource random) {
        List<ItemStack> parts = staff.get(ARDataComponents.STAFF_PARTS.get());
        if (parts == null || parts.isEmpty()) {
            return 0;
        }
        double total = 0.0;
        int counted = 0;
        for (ItemStack part : parts) {
            StaffMaterial material = part.getItemHolder().getData(ARDataMaps.STAFF_MATERIAL);
            if (material != null) {
                total += material.tier();
                counted++;
            }
        }
        if (counted == 0) {
            return 0;
        }
        int tier = Math.clamp((int) Math.round(total / counted), 1, EXPERIENCE.length);
        int[] range = EXPERIENCE[tier - 1];
        return range[0] + random.nextInt(range[1] - range[0] + 1);
    }

    /**
     * The shaft material recovered by dismantling. Only one item comes back.
     */
    public static ItemStack recoveredShaft(ItemStack staff) {
        List<ItemStack> parts = staff.get(ARDataComponents.STAFF_PARTS.get());
        if (parts == null || parts.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return parts.getFirst().copyWithCount(1);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, Item.@NotNull TooltipContext context,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable(PREFIX + "broken").withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.translatable(PREFIX + "hint").withStyle(ChatFormatting.GRAY));
        StaffItem.appendStats(stack, tooltip);
        tooltip.add(Component.translatable(PREFIX + "dismantle",
                        Component.translatable(ARItems.STAFF_REMNANT.get().getDescriptionId()))
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
