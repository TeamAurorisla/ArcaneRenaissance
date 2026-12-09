package net.aurorisla.renaissance.arcane.block.utility.codifier;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Codifier input: the core salt, the ink page stack and the six reagent slots.
 */
public record CodifierInput(ItemStack core, ItemStack page, List<ItemStack> reagents) implements RecipeInput {
    @Override
    public @NotNull ItemStack getItem(int index) {
        if (index == 0) {
            return this.core;
        }
        if (index == 1) {
            return this.page;
        }
        return this.reagents.get(index - 2);
    }

    @Override
    public int size() {
        return 2 + this.reagents.size();
    }

    @Override
    public boolean isEmpty() {
        return this.core.isEmpty();
    }
}
