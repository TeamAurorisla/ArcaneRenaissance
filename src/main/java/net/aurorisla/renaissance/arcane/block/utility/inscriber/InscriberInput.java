package net.aurorisla.renaissance.arcane.block.utility.inscriber;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Inscriber recipe input: the mold pattern, the item being engraved and the three consumable slots.
 */
public record InscriberInput(ResourceLocation pattern, ItemStack engraved,
                             List<ItemStack> consumables) implements RecipeInput {
    @Override
    public @NotNull ItemStack getItem(int index) {
        return index == 0 ? this.engraved : this.consumables.get(index - 1);
    }

    @Override
    public int size() {
        return 1 + this.consumables.size();
    }

    @Override
    public boolean isEmpty() {
        return this.engraved.isEmpty();
    }
}
