package net.aurorisla.renaissance.arcane.block.utility.alembic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.aurorisla.renaissance.arcane.block.utility.CountedIngredient;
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
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import org.jetbrains.annotations.Nullable;

public record AlembicRecipe(List<CountedIngredient> ingredients, Optional<FluidIngredient> solvent,
                            List<ItemStack> results, int cookingTime, int weight, double experience)
        implements Recipe<AlembicRecipe.Input> {
    private static final MapCodec<AlembicRecipe> CODEC = RecordCodecBuilder.<AlembicRecipe>mapCodec(instance -> instance.group(
            CountedIngredient.CODEC.listOf(1, 64).fieldOf("ingredients").forGetter(AlembicRecipe::ingredients),
            FluidIngredient.CODEC_NON_EMPTY.optionalFieldOf("solvent").forGetter(AlembicRecipe::solvent),
            ItemStack.STRICT_CODEC.listOf(1, 2).fieldOf("results").forGetter(AlembicRecipe::results),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("cooking_time", 120).forGetter(AlembicRecipe::cookingTime),
            Codec.INT.optionalFieldOf("weight", 0).forGetter(AlembicRecipe::weight),
            WorkshopExperience.CODEC.optionalFieldOf("experience", 0.0).forGetter(AlembicRecipe::experience)
    ).apply(instance, AlembicRecipe::new)).validate(recipe ->
            recipe.ingredients.stream().mapToInt(CountedIngredient::count).sum() <= AlembicBlockEntity.INPUT_CAPACITY
                    ? DataResult.success(recipe) : DataResult.error(() -> "Alembic recipe exceeds the material capacity"));

    boolean matchesSolvent(FluidStack liquid) {
        return !liquid.isEmpty() && (this.solvent.isEmpty() || this.solvent.get().test(liquid));
    }

    boolean sameProcessingAs(AlembicRecipe other) {
        return this.cookingTime == other.cookingTime && this.ingredients.equals(other.ingredients)
                && this.solvent.equals(other.solvent) && ItemStack.listMatches(this.results, other.results);
    }

    @Override
    public boolean matches(Input input, Level level) {
        return this.matchConsumption(input) != null;
    }

    @Nullable
    int[] matchConsumption(Input input) {
        if (!this.matchesSolvent(input.solvent())) {
            return null;
        }
        List<Ingredient> demands = new ArrayList<>();
        for (CountedIngredient ingredient : this.ingredients) {
            for (int unit = 0; unit < ingredient.count(); unit++) {
                demands.add(ingredient.ingredient());
            }
        }
        List<Integer> supplySlots = new ArrayList<>();
        for (int slot = 0; slot < input.size(); slot++) {
            for (int unit = 0; unit < input.getItem(slot).getCount(); unit++) {
                supplySlots.add(slot);
            }
        }
        if (supplySlots.size() < demands.size()) {
            return null;
        }

        boolean[][] compatible = new boolean[demands.size()][supplySlots.size()];
        for (int demand = 0; demand < demands.size(); demand++) {
            for (int unit = 0; unit < supplySlots.size(); unit++) {
                compatible[demand][unit] = demands.get(demand).test(input.getItem(supplySlots.get(unit)));
            }
        }
        int[] owners = new int[supplySlots.size()];
        Arrays.fill(owners, -1);
        for (int demand = 0; demand < demands.size(); demand++) {
            if (!assign(demand, compatible, owners, new boolean[owners.length])) {
                return null;
            }
        }
        int[] consumption = new int[input.size()];
        for (int unit = 0; unit < owners.length; unit++) {
            if (owners[unit] >= 0) {
                consumption[supplySlots.get(unit)]++;
            }
        }
        return consumption;
    }

    // An overlapping tag can claim a unit only if its previous owner can use another one.
    private static boolean assign(int demand, boolean[][] compatible, int[] owners, boolean[] visited) {
        for (int unit = 0; unit < owners.length; unit++) {
            if (!visited[unit] && compatible[demand][unit]) {
                visited[unit] = true;
                if (owners[unit] < 0 || assign(owners[unit], compatible, owners, visited)) {
                    owners[unit] = demand;
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public ItemStack assemble(Input input, HolderLookup.Provider registries) {
        return this.getResultItem(registries).copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.results.getFirst();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> result = NonNullList.create();
        this.ingredients.forEach(ingredient -> result.add(ingredient.ingredient()));
        return result;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ARItems.ALEMBIC.get());
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<AlembicRecipe> getSerializer() {
        return ARRecipeSerializers.ALEMBIC.get();
    }

    @Override
    public RecipeType<AlembicRecipe> getType() {
        return ARRecipeTypes.ALEMBIC.get();
    }

    public record Input(List<ItemStack> materials, FluidStack solvent) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return this.materials.get(index);
        }

        @Override
        public int size() {
            return this.materials.size();
        }
    }

    public static final class Serializer implements RecipeSerializer<AlembicRecipe> {
        private static final StreamCodec<RegistryFriendlyByteBuf, AlembicRecipe> STREAM_CODEC =
                ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

        @Override
        public MapCodec<AlembicRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AlembicRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
