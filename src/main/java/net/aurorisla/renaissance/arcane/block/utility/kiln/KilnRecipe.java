package net.aurorisla.renaissance.arcane.block.utility.kiln;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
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
import java.util.Set;

public record KilnRecipe(List<CountedIngredient> ingredients, List<Product> products, int cookingTime,
                         double experience,
                         List<KilnPlugin> requiredPlugins) implements Recipe<KilnRecipe.Input> {
    private static final MapCodec<KilnRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            CountedIngredient.CODEC.listOf(1, 4).fieldOf("ingredients").forGetter(KilnRecipe::ingredients),
            Product.CODEC.listOf(1, 2).fieldOf("results").forGetter(KilnRecipe::products),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("cooking_time", 200).forGetter(KilnRecipe::cookingTime),
            WorkshopExperience.CODEC.optionalFieldOf("experience", 0.0).forGetter(KilnRecipe::experience),
            KilnPlugin.CODEC.listOf(0, 4).optionalFieldOf("required_plugins", List.of()).forGetter(KilnRecipe::requiredPlugins)
    ).apply(instance, KilnRecipe::new));

    @Override
    public boolean matches(@NotNull Input input, @NotNull Level level) {
        return this.matchConsumption(input) != null;
    }

    int[] matchConsumption(Input input) {
        return input.plugins().containsAll(this.requiredPlugins) ? CountedIngredient.matchSlots(this.ingredients, input) : null;
    }

    List<ItemStack> makeProducts(boolean bellows) {
        return this.products.stream().map(product -> product.stack().copyWithCount(
                product.stack().getCount() * (bellows && product.bellowsBonus() ? 2 : 1))).toList();
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull Input input, HolderLookup.@NotNull Provider registries) {
        return this.getResultItem(registries).copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= this.ingredients.size();
    }

    @Override
    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider registries) {
        return this.products.getFirst().stack();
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
    public @NotNull RecipeSerializer<KilnRecipe> getSerializer() {
        return ARRecipeSerializers.KILN.get();
    }

    @Override
    public @NotNull RecipeType<KilnRecipe> getType() {
        return ARRecipeTypes.KILN.get();
    }

    public record Input(List<ItemStack> stacks, Set<KilnPlugin> plugins) implements RecipeInput {
        @Override
        public @NotNull ItemStack getItem(int index) {
            return this.stacks.get(index);
        }

        @Override
        public int size() {
            return this.stacks.size();
        }
    }

    public record Product(ItemStack stack, boolean bellowsBonus) {
        private static final Codec<Product> CODEC = RecordCodecBuilder.<Product>create(instance -> instance.group(
                ItemStack.STRICT_CODEC.fieldOf("stack").forGetter(Product::stack),
                Codec.BOOL.optionalFieldOf("bellows_bonus", false).forGetter(Product::bellowsBonus)
        ).apply(instance, Product::new)).validate(product -> product.bellowsBonus()
                && product.stack().getCount() * 2 > product.stack().getMaxStackSize()
                ? DataResult.error(() -> "Kiln result exceeds its stack size with bellows")
                : DataResult.success(product));
    }

    public static final class Serializer implements RecipeSerializer<KilnRecipe> {
        private static final StreamCodec<RegistryFriendlyByteBuf, KilnRecipe> STREAM_CODEC =
                ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

        @Override
        public @NotNull MapCodec<KilnRecipe> codec() {
            return CODEC;
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, KilnRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
