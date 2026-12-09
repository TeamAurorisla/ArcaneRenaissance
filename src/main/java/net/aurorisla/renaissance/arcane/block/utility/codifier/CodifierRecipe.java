package net.aurorisla.renaissance.arcane.block.utility.codifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.aurorisla.renaissance.arcane.block.utility.CountedIngredient;
import net.aurorisla.renaissance.arcane.registry.ARRecipeSerializers;
import net.aurorisla.renaissance.arcane.registry.ARRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Codifier recipe: one core salt, loose reagents, ink pages and a scroll result.
 */
public record CodifierRecipe(Ingredient core, List<CountedIngredient> reagents, int pages, int time,
                             ItemStack result) implements Recipe<CodifierInput> {
    private static final MapCodec<CodifierRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("core").forGetter(CodifierRecipe::core),
            CountedIngredient.CODEC.listOf(0, 6).optionalFieldOf("reagents", List.of())
                    .forGetter(CodifierRecipe::reagents),
            Codec.intRange(1, 64).optionalFieldOf("pages", 1).forGetter(CodifierRecipe::pages),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("time", 160).forGetter(CodifierRecipe::time),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(CodifierRecipe::result)
    ).apply(instance, CodifierRecipe::new));

    @Override
    public boolean matches(CodifierInput input, @NotNull Level level) {
        return this.core.test(input.core())
                && !input.page().isEmpty()
                && input.page().getCount() >= this.pages
                && this.consumption(input.reagents()) != null;
    }

    /**
     * Per-slot reagent consumption, or null when the pool cannot satisfy the recipe.
     */
    public int[] consumption(List<ItemStack> stacks) {
        int[] remaining = new int[stacks.size()];
        int[] used = new int[stacks.size()];
        for (int slot = 0; slot < stacks.size(); slot++) {
            remaining[slot] = stacks.get(slot).getCount();
        }
        for (CountedIngredient required : this.reagents) {
            int need = required.count();
            for (int slot = 0; slot < stacks.size() && need > 0; slot++) {
                if (remaining[slot] > 0 && required.ingredient().test(stacks.get(slot))) {
                    int take = Math.min(need, remaining[slot]);
                    remaining[slot] -= take;
                    used[slot] += take;
                    need -= take;
                }
            }
            if (need > 0) {
                return null;
            }
        }
        return used;
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull CodifierInput input, HolderLookup.@NotNull Provider registries) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider registries) {
        return this.result;
    }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.add(this.core);
        this.reagents.forEach(counted -> ingredients.add(counted.ingredient()));
        return ingredients;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public @NotNull RecipeSerializer<CodifierRecipe> getSerializer() {
        return ARRecipeSerializers.CODIFIER.get();
    }

    @Override
    public @NotNull RecipeType<CodifierRecipe> getType() {
        return ARRecipeTypes.CODIFIER.get();
    }

    public static final class Serializer implements RecipeSerializer<CodifierRecipe> {
        private static final StreamCodec<RegistryFriendlyByteBuf, CodifierRecipe> STREAM_CODEC =
                ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

        @Override
        public @NotNull MapCodec<CodifierRecipe> codec() {
            return CODEC;
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, CodifierRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
