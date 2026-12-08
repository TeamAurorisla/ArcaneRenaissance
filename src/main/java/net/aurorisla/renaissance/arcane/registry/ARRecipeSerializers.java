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
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ARRecipeSerializers {
    private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, ArcaneRenaissance.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, KilnRecipe.Serializer> KILN =
            RECIPE_SERIALIZERS.register("kiln", KilnRecipe.Serializer::new);
    public static final DeferredHolder<RecipeSerializer<?>, MortarRecipe.Serializer> MORTAR =
            RECIPE_SERIALIZERS.register("mortar", MortarRecipe.Serializer::new);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AlembicRecipe>> ALEMBIC =
            RECIPE_SERIALIZERS.register("alembic", AlembicRecipe.Serializer::new);
    public static final DeferredHolder<RecipeSerializer<?>, ImbuerRecipe.Serializer> IMBUER =
            RECIPE_SERIALIZERS.register("imbuer", ImbuerRecipe.Serializer::new);
    public static final DeferredHolder<RecipeSerializer<?>, InscriberRecipe.Serializer> INSCRIBER =
            RECIPE_SERIALIZERS.register("inscriber", InscriberRecipe.Serializer::new);
    public static final DeferredHolder<RecipeSerializer<?>, CodifierRecipe.Serializer> CODIFIER =
            RECIPE_SERIALIZERS.register("codifier", CodifierRecipe.Serializer::new);
    public static final DeferredHolder<RecipeSerializer<?>, ConcentratorRecipe.Serializer> CONCENTRATOR =
            RECIPE_SERIALIZERS.register("concentrator", ConcentratorRecipe.Serializer::new);

    private ARRecipeSerializers() {
    }

    public static void register(IEventBus modBus) {
        RECIPE_SERIALIZERS.register(modBus);
    }
}
