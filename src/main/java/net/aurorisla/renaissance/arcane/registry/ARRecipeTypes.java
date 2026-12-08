package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.alembic.AlembicRecipe;
import net.aurorisla.renaissance.arcane.block.utility.codifier.CodifierRecipe;
import net.aurorisla.renaissance.arcane.block.utility.concentrator.ConcentratorRecipe;
import net.aurorisla.renaissance.arcane.block.utility.imbuer.ImbuerRecipe;
import net.aurorisla.renaissance.arcane.block.utility.inscriber.InscriberRecipe;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnRecipe;
import net.aurorisla.renaissance.arcane.block.utility.mortar.MortarRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ARRecipeTypes {
    private static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, ArcaneRenaissance.MOD_ID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<KilnRecipe>> KILN =
            RECIPE_TYPES.register("kiln", RecipeType::simple);
    public static final DeferredHolder<RecipeType<?>, RecipeType<MortarRecipe>> MORTAR =
            RECIPE_TYPES.register("mortar", RecipeType::simple);
    public static final DeferredHolder<RecipeType<?>, RecipeType<AlembicRecipe>> ALEMBIC =
            RECIPE_TYPES.register("alembic", RecipeType::simple);
    public static final DeferredHolder<RecipeType<?>, RecipeType<ImbuerRecipe>> IMBUER =
            RECIPE_TYPES.register("imbuer", RecipeType::simple);
    public static final DeferredHolder<RecipeType<?>, RecipeType<InscriberRecipe>> INSCRIBER =
            RECIPE_TYPES.register("inscriber", RecipeType::simple);
    public static final DeferredHolder<RecipeType<?>, RecipeType<CodifierRecipe>> CODIFIER =
            RECIPE_TYPES.register("codifier", RecipeType::simple);
    public static final DeferredHolder<RecipeType<?>, RecipeType<ConcentratorRecipe>> CONCENTRATOR =
            RECIPE_TYPES.register("concentrator", RecipeType::simple);

    private ARRecipeTypes() {
    }

    public static void register(IEventBus modBus) {
        RECIPE_TYPES.register(modBus);
    }
}
