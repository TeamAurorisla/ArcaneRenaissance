package net.aurorisla.renaissance.arcane.block.utility.inscriber;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.aurorisla.renaissance.arcane.block.utility.CountedIngredient;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.aurorisla.renaissance.arcane.registry.ARRecipeSerializers;
import net.aurorisla.renaissance.arcane.registry.ARRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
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
 * Inscriber recipe: a mold pattern, an engraved item, loose consumables and a result.
 */
public record InscriberRecipe(ResourceLocation pattern, Ingredient engraved, List<CountedIngredient> consumables,
                              int time, ItemStack result) implements Recipe<InscriberInput> {
    private static final MapCodec<InscriberRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("pattern").forGetter(InscriberRecipe::pattern),
            Ingredient.CODEC_NONEMPTY.fieldOf("engraved").forGetter(InscriberRecipe::engraved),
            CountedIngredient.CODEC.listOf(0, 3).optionalFieldOf("consumables", List.of())
                    .forGetter(InscriberRecipe::consumables),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("time", 200).forGetter(InscriberRecipe::time),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(InscriberRecipe::result)
    ).apply(instance, InscriberRecipe::new));

    @Override
    public boolean matches(InscriberInput input, @NotNull Level level) {
        return this.pattern.equals(input.pattern())
                && !input.engraved().isEmpty()
                && this.engraved.test(input.engraved())
                && this.consumption(input.consumables()) != null;
    }

    /**
     * Per-slot consumption for the loose consumable match, or null when the slots cannot satisfy it.
     */
    public int[] consumption(List<ItemStack> stacks) {
        int[] remaining = new int[stacks.size()];
        int[] used = new int[stacks.size()];
        for (int slot = 0; slot < stacks.size(); slot++) {
            remaining[slot] = stacks.get(slot).getCount();
        }
        for (CountedIngredient required : this.consumables) {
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
    public @NotNull ItemStack assemble(@NotNull InscriberInput input, HolderLookup.@NotNull Provider registries) {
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
        ingredients.add(this.engraved);
        this.consumables.forEach(counted -> ingredients.add(counted.ingredient()));
        return ingredients;
    }

    @Override
    public @NotNull ItemStack getToastSymbol() {
        return new ItemStack(ARItems.INSCRIBER.get());
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public @NotNull RecipeSerializer<InscriberRecipe> getSerializer() {
        return ARRecipeSerializers.INSCRIBER.get();
    }

    @Override
    public @NotNull RecipeType<InscriberRecipe> getType() {
        return ARRecipeTypes.INSCRIBER.get();
    }

    public static final class Serializer implements RecipeSerializer<InscriberRecipe> {
        private static final StreamCodec<RegistryFriendlyByteBuf, InscriberRecipe> STREAM_CODEC =
                ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

        @Override
        public @NotNull MapCodec<InscriberRecipe> codec() {
            return CODEC;
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, InscriberRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
