package net.aurorisla.renaissance.arcane.block.utility.kiln;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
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
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public record KilnRecipe(List<RequiredInput> ingredients, List<Product> products, int cookingTime, double experience,
                         List<KilnPlugin> requiredPlugins) implements Recipe<KilnRecipe.Input> {
    private static final MapCodec<KilnRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            RequiredInput.CODEC.listOf(1, 4).fieldOf("ingredients").forGetter(KilnRecipe::ingredients),
            Product.CODEC.listOf(1, 2).fieldOf("results").forGetter(KilnRecipe::products),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("cooking_time", 200).forGetter(KilnRecipe::cookingTime),
            Codec.doubleRange(0.0, Integer.MAX_VALUE).optionalFieldOf("experience", 0.0).forGetter(KilnRecipe::experience),
            KilnPlugin.CODEC.listOf(0, 4).optionalFieldOf("required_plugins", List.of()).forGetter(KilnRecipe::requiredPlugins)
    ).apply(instance, KilnRecipe::new));

    @Override
    public boolean matches(Input input, Level level) {
        return this.matchConsumption(input) != null;
    }

    @Nullable
    int[] matchConsumption(Input input) {
        int occupied = 0;
        for (ItemStack stack : input.stacks()) {
            if (!stack.isEmpty()) {
                occupied++;
            }
        }
        if (occupied != this.ingredients.size() || !input.plugins().containsAll(this.requiredPlugins)) {
            return null;
        }

        int[] consumption = new int[input.size()];
        return this.assignIngredient(input, consumption, 0) ? consumption : null;
    }

    private boolean assignIngredient(Input input, int[] consumption, int ingredientIndex) {
        if (ingredientIndex == this.ingredients.size()) {
            return true;
        }

        RequiredInput required = this.ingredients.get(ingredientIndex);
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (consumption[slot] == 0 && stack.getCount() >= required.count() && required.ingredient().test(stack)) {
                consumption[slot] = required.count();
                if (this.assignIngredient(input, consumption, ingredientIndex + 1)) {
                    return true;
                }
                consumption[slot] = 0;
            }
        }
        return false;
    }

    List<ItemStack> makeProducts(boolean bellows) {
        return this.products.stream().map(product -> product.stack().copyWithCount(
                product.stack().getCount() * (bellows && product.bellowsBonus() ? 2 : 1))).toList();
    }

    @Override
    public ItemStack assemble(Input input, HolderLookup.Provider registries) {
        return this.getResultItem(registries).copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= this.ingredients.size();
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.products.getFirst().stack();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> result = NonNullList.create();
        this.ingredients.forEach(input -> result.add(input.ingredient()));
        return result;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<KilnRecipe> getSerializer() {
        return ARRecipeSerializers.KILN.get();
    }

    @Override
    public RecipeType<KilnRecipe> getType() {
        return ARRecipeTypes.KILN.get();
    }

    public record Input(List<ItemStack> stacks, Set<KilnPlugin> plugins) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return this.stacks.get(index);
        }

        @Override
        public int size() {
            return this.stacks.size();
        }
    }

    public record RequiredInput(Ingredient ingredient, int count) {
        private static final Codec<RequiredInput> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(RequiredInput::ingredient),
                Codec.intRange(1, 99).optionalFieldOf("count", 1).forGetter(RequiredInput::count)
        ).apply(instance, RequiredInput::new));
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
        public MapCodec<KilnRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, KilnRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
