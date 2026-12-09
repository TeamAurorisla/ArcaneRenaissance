package net.aurorisla.renaissance.arcane.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.CountedIngredient;
import net.aurorisla.renaissance.arcane.block.utility.codifier.CodifierRecipe;
import net.aurorisla.renaissance.arcane.block.utility.concentrator.ConcentratorRecipe;
import net.aurorisla.renaissance.arcane.block.utility.imbuer.ImbuerRecipe;
import net.aurorisla.renaissance.arcane.block.utility.inscriber.InscriberRecipe;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnRecipe;
import net.aurorisla.renaissance.arcane.block.utility.mortar.MortarRecipe;
import net.aurorisla.renaissance.arcane.registry.ARBlocks;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.aurorisla.renaissance.arcane.registry.ARRecipeTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * JEI integration for the workshop recipes. The plugin only runs on the client; the recipe list is
 * read from the running server's recipe manager so it always matches the loaded datapacks.
 */
@JeiPlugin
public final class ArcaneJeiPlugin implements IModPlugin {
    private static final String NS = ArcaneRenaissance.MOD_ID;
    public static final RecipeType<ArcaneRecipeView> INSCRIBER =
            RecipeType.create(NS, "inscriber", ArcaneRecipeView.class);
    public static final RecipeType<ArcaneRecipeView> CODIFIER =
            RecipeType.create(NS, "codifier", ArcaneRecipeView.class);
    public static final RecipeType<ArcaneRecipeView> KILN =
            RecipeType.create(NS, "kiln", ArcaneRecipeView.class);
    public static final RecipeType<ArcaneRecipeView> MORTAR =
            RecipeType.create(NS, "mortar", ArcaneRecipeView.class);
    public static final RecipeType<ArcaneRecipeView> IMBUER =
            RecipeType.create(NS, "imbuer", ArcaneRecipeView.class);
    public static final RecipeType<ArcaneRecipeView> CONCENTRATOR =
            RecipeType.create(NS, "concentrator", ArcaneRecipeView.class);

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(NS, "jei");
    }

    @Override
    public void registerCategories(@NotNull IRecipeCategoryRegistration registration) {
        IGuiHelper helper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                this.category(INSCRIBER, "inscriber", ARBlocks.INSCRIBER.get(), helper),
                this.category(CODIFIER, "codifier", ARBlocks.CODIFIER.get(), helper),
                this.category(KILN, "kiln", ARBlocks.KILN_CHAMBER.get(), helper),
                this.category(MORTAR, "mortar", ARBlocks.MORTAR.get(), helper),
                this.category(IMBUER, "imbuer", ARBlocks.IMBUER.get(), helper),
                this.category(CONCENTRATOR, "concentrator", ARBlocks.CONCENTRATOR.get(), helper));
    }

    private ArcaneMachineCategory category(RecipeType<ArcaneRecipeView> type, String path,
                                           ItemLike icon, IGuiHelper helper) {
        return new ArcaneMachineCategory(type, Component.translatable("jei.arcane_renaissance." + path), icon, helper);
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        RecipeManager manager = server.getRecipeManager();
        registration.addRecipes(INSCRIBER, manager.getAllRecipesFor(ARRecipeTypes.INSCRIBER.get()).stream()
                .map(ArcaneJeiPlugin::inscriber).toList());
        registration.addRecipes(CODIFIER, manager.getAllRecipesFor(ARRecipeTypes.CODIFIER.get()).stream()
                .map(ArcaneJeiPlugin::codifier).toList());
        registration.addRecipes(KILN, manager.getAllRecipesFor(ARRecipeTypes.KILN.get()).stream()
                .map(ArcaneJeiPlugin::kiln).toList());
        registration.addRecipes(MORTAR, manager.getAllRecipesFor(ARRecipeTypes.MORTAR.get()).stream()
                .map(ArcaneJeiPlugin::mortar).toList());
        registration.addRecipes(IMBUER, manager.getAllRecipesFor(ARRecipeTypes.IMBUER.get()).stream()
                .map(ArcaneJeiPlugin::imbuer).toList());
    }

    @Override
    public void registerRecipeCatalysts(@NotNull IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(ARBlocks.INSCRIBER.get(), INSCRIBER);
        registration.addRecipeCatalyst(ARBlocks.CODIFIER.get(), CODIFIER);
        registration.addRecipeCatalyst(ARBlocks.KILN_CHAMBER.get(), KILN);
        registration.addRecipeCatalyst(ARBlocks.MORTAR.get(), MORTAR);
        registration.addRecipeCatalyst(ARBlocks.IMBUER.get(), IMBUER);
        registration.addRecipeCatalyst(ARBlocks.CONCENTRATOR.get(), CONCENTRATOR);
    }

    private static ArcaneRecipeView inscriber(RecipeHolder<InscriberRecipe> holder) {
        InscriberRecipe recipe = holder.value();
        List<CountedIngredient> inputs = new ArrayList<>();
        inputs.add(new CountedIngredient(recipe.engraved(), 1));
        inputs.addAll(recipe.consumables());
        return new ArcaneRecipeView(holder.id(), inputs, List.of(recipe.result()), recipe.time());
    }

    private static ArcaneRecipeView codifier(RecipeHolder<CodifierRecipe> holder) {
        CodifierRecipe recipe = holder.value();
        List<CountedIngredient> inputs = new ArrayList<>();
        inputs.add(new CountedIngredient(recipe.core(), 1));
        inputs.addAll(recipe.reagents());
        inputs.add(new CountedIngredient(
                Ingredient.of(ARItems.INK_CRYSTAL_PAGE.get()), recipe.pages()));
        return new ArcaneRecipeView(holder.id(), inputs, List.of(recipe.result()), recipe.time());
    }

    private static ArcaneRecipeView kiln(RecipeHolder<KilnRecipe> holder) {
        KilnRecipe recipe = holder.value();
        List<ItemStack> outputs = recipe.products().stream().map(KilnRecipe.Product::stack).toList();
        return new ArcaneRecipeView(holder.id(), recipe.ingredients(), outputs, recipe.cookingTime());
    }

    private static ArcaneRecipeView mortar(RecipeHolder<MortarRecipe> holder) {
        MortarRecipe recipe = holder.value();
        return new ArcaneRecipeView(holder.id(), recipe.ingredients(), List.of(recipe.result()), 0);
    }

    private static ArcaneRecipeView concentrator(RecipeHolder<ConcentratorRecipe> holder) {
        ConcentratorRecipe recipe = holder.value();
        List<CountedIngredient> inputs = List.of(
                new CountedIngredient(recipe.core(), 1),
                new CountedIngredient(recipe.guide(), 1),
                new CountedIngredient(recipe.stabilizer(), 1),
                new CountedIngredient(recipe.activator(), 1));
        return new ArcaneRecipeView(holder.id(), inputs, List.of(recipe.result()), recipe.time());
    }

    private static ArcaneRecipeView imbuer(RecipeHolder<ImbuerRecipe> holder) {
        ImbuerRecipe recipe = holder.value();
        return new ArcaneRecipeView(holder.id(),
                List.of(new CountedIngredient(recipe.ingredient(), 1)), List.of(recipe.result()),
                recipe.imbuingTime());
    }
}
