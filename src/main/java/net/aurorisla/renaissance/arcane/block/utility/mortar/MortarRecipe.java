package net.aurorisla.renaissance.arcane.block.utility.mortar;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.aurorisla.renaissance.arcane.block.utility.CountedIngredient;
import net.aurorisla.renaissance.arcane.block.utility.WorkshopExperience;
import net.aurorisla.renaissance.arcane.registry.ARRecipeSerializers;
import net.aurorisla.renaissance.arcane.registry.ARRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record MortarRecipe(List<CountedIngredient> ingredients, ItemStack result, double experience)
        implements Recipe<MortarRecipe.Input> {
    private static final MapCodec<MortarRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            CountedIngredient.CODEC.listOf(1, MortarBlockEntity.INPUT_SLOTS).fieldOf("ingredients").forGetter(MortarRecipe::ingredients),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(MortarRecipe::result),
            WorkshopExperience.CODEC.optionalFieldOf("experience", 0.0).forGetter(MortarRecipe::experience)
    ).apply(instance, MortarRecipe::new));

    @Override
    public boolean matches(@NotNull Input input, @NotNull Level level) {
        return this.matchConsumption(input) != null;
    }

    int[] matchConsumption(Input input) {
        return CountedIngredient.matchSlots(this.ingredients, input);
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull Input input, HolderLookup.@NotNull Provider registries) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= this.ingredients.size();
    }

    @Override
    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider registries) {
        return this.result;
    }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> result = NonNullList.create();
        this.ingredients.forEach(input -> result.add(input.ingredient()));
        return result;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public @NotNull RecipeSerializer<MortarRecipe> getSerializer() {
        return ARRecipeSerializers.MORTAR.get();
    }

    @Override
    public @NotNull RecipeType<MortarRecipe> getType() {
        return ARRecipeTypes.MORTAR.get();
    }

    public record Input(List<ItemStack> items) implements RecipeInput {
        @Override
        public @NotNull ItemStack getItem(int slot) {
            return this.items.get(slot);
        }

        @Override
        public int size() {
            return this.items.size();
        }
    }

    public static final class Serializer implements RecipeSerializer<MortarRecipe> {
        private static final StreamCodec<RegistryFriendlyByteBuf, MortarRecipe> STREAM_CODEC =
                ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

        @Override
        public @NotNull MapCodec<MortarRecipe> codec() {
            return CODEC;
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, MortarRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
