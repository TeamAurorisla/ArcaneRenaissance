package net.aurorisla.renaissance.arcane.block.utility;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeInput;
import org.jetbrains.annotations.Nullable;

public record CountedIngredient(Ingredient ingredient, int count) {
    public static final Codec<CountedIngredient> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(CountedIngredient::ingredient),
            Codec.intRange(1, 99).optionalFieldOf("count", 1).forGetter(CountedIngredient::count)
    ).apply(instance, CountedIngredient::new));

    @Nullable
    public static int[] matchSlots(List<CountedIngredient> ingredients, RecipeInput input) {
        int occupied = 0;
        for (int slot = 0; slot < input.size(); slot++) {
            if (!input.getItem(slot).isEmpty()) {
                occupied++;
            }
        }
        if (occupied != ingredients.size()) {
            return null;
        }

        int[] consumption = new int[input.size()];
        return assign(ingredients, input, consumption, 0) ? consumption : null;
    }

    private static boolean assign(List<CountedIngredient> ingredients, RecipeInput input, int[] consumption, int index) {
        if (index == ingredients.size()) {
            return true;
        }

        CountedIngredient required = ingredients.get(index);
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (consumption[slot] == 0 && stack.getCount() >= required.count && required.ingredient.test(stack)) {
                consumption[slot] = required.count;
                if (assign(ingredients, input, consumption, index + 1)) {
                    return true;
                }
                consumption[slot] = 0;
            }
        }
        return false;
    }
}
