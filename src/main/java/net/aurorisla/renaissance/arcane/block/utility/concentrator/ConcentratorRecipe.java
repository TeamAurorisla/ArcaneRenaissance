package net.aurorisla.renaissance.arcane.block.utility.concentrator;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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

/**
 * Concentrator recipe with one fixed role per slot: the body material plus a guiding medium, a
 * stabilizer and an activator. The design fixes the roles but not the visual positions inside the
 * inner circle, so the four slots are addressed by role.
 */
public record ConcentratorRecipe(Ingredient core, Ingredient guide, Ingredient stabilizer,
                                 Ingredient activator, ItemStack result, int time,
                                 double experience) implements Recipe<ConcentratorRecipe.Input> {
    private static final MapCodec<ConcentratorRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("core").forGetter(ConcentratorRecipe::core),
            Ingredient.CODEC_NONEMPTY.fieldOf("guide").forGetter(ConcentratorRecipe::guide),
            Ingredient.CODEC_NONEMPTY.fieldOf("stabilizer").forGetter(ConcentratorRecipe::stabilizer),
            Ingredient.CODEC_NONEMPTY.fieldOf("activator").forGetter(ConcentratorRecipe::activator),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ConcentratorRecipe::result),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("time", 200).forGetter(ConcentratorRecipe::time),
            WorkshopExperience.CODEC.optionalFieldOf("experience", 0.0).forGetter(ConcentratorRecipe::experience)
    ).apply(instance, ConcentratorRecipe::new));

    @Override
    public boolean matches(@NotNull Input input, @NotNull Level level) {
        return this.core.test(input.core())
                && this.guide.test(input.guide())
                && this.stabilizer.test(input.stabilizer())
                && this.activator.test(input.activator());
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull Input input, HolderLookup.@NotNull Provider registries) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 4;
    }

    @Override
    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider registries) {
        return this.result;
    }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.add(this.core);
        ingredients.add(this.guide);
        ingredients.add(this.stabilizer);
        ingredients.add(this.activator);
        return ingredients;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public @NotNull RecipeSerializer<ConcentratorRecipe> getSerializer() {
        return ARRecipeSerializers.CONCENTRATOR.get();
    }

    @Override
    public @NotNull RecipeType<ConcentratorRecipe> getType() {
        return ARRecipeTypes.CONCENTRATOR.get();
    }

    public record Input(ItemStack core, ItemStack guide, ItemStack stabilizer,
                        ItemStack activator) implements RecipeInput {
        @Override
        public @NotNull ItemStack getItem(int index) {
            return switch (index) {
                case 0 -> this.core;
                case 1 -> this.guide;
                case 2 -> this.stabilizer;
                case 3 -> this.activator;
                default -> ItemStack.EMPTY;
            };
        }

        @Override
        public int size() {
            return 4;
        }
    }

    public static final class Serializer implements RecipeSerializer<ConcentratorRecipe> {
        private static final StreamCodec<RegistryFriendlyByteBuf, ConcentratorRecipe> STREAM_CODEC =
                ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

        @Override
        public @NotNull MapCodec<ConcentratorRecipe> codec() {
            return CODEC;
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, ConcentratorRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
