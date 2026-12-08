package net.aurorisla.renaissance.arcane.block.utility.imbuer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.aurorisla.renaissance.arcane.block.utility.WorkshopExperience;
import net.aurorisla.renaissance.arcane.registry.ARItems;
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

public record ImbuerRecipe(Ingredient ingredient, ItemStack result, int imbuingTime, double experience)
        implements Recipe<SingleRecipeInput> {
    private static final MapCodec<ImbuerRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(ImbuerRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ImbuerRecipe::result),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("imbuing_time", 600).forGetter(ImbuerRecipe::imbuingTime),
            WorkshopExperience.CODEC.optionalFieldOf("experience", 0.0).forGetter(ImbuerRecipe::experience)
    ).apply(instance, ImbuerRecipe::new));

    @Override
    public boolean matches(SingleRecipeInput input, @NotNull Level level) {
        return this.ingredient.test(input.item());
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull SingleRecipeInput input, HolderLookup.@NotNull Provider registries) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 1 && height >= 1;
    }

    @Override
    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider registries) {
        return this.result;
    }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, this.ingredient);
    }

    @Override
    public @NotNull ItemStack getToastSymbol() {
        return new ItemStack(ARItems.IMBUER.get());
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public @NotNull RecipeSerializer<ImbuerRecipe> getSerializer() {
        return ARRecipeSerializers.IMBUER.get();
    }

    @Override
    public @NotNull RecipeType<ImbuerRecipe> getType() {
        return ARRecipeTypes.IMBUER.get();
    }

    public static final class Serializer implements RecipeSerializer<ImbuerRecipe> {
        private static final StreamCodec<RegistryFriendlyByteBuf, ImbuerRecipe> STREAM_CODEC =
                ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

        @Override
        public @NotNull MapCodec<ImbuerRecipe> codec() {
            return CODEC;
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, ImbuerRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
