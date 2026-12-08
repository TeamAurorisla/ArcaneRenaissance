package net.aurorisla.renaissance.arcane.compat.jei;

import net.aurorisla.renaissance.arcane.block.utility.CountedIngredient;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Machine-neutral recipe view for JEI: counted inputs, item outputs and the processing time.
 */
public record ArcaneRecipeView(ResourceLocation id, List<CountedIngredient> inputs, List<ItemStack> outputs,
                               int ticks) {
    public ArcaneRecipeView {
        inputs = List.copyOf(inputs);
        outputs = List.copyOf(outputs);
    }
}
