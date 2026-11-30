package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ARRecipeTypes {
    private static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, ArcaneRenaissance.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<KilnRecipe>> KILN =
            RECIPE_TYPES.register("kiln", RecipeType::simple);

    private ARRecipeTypes() {}

    public static void register(IEventBus modBus) {
        RECIPE_TYPES.register(modBus);
    }
}
