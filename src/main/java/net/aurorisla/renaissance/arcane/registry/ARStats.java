package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.Stats;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ARStats {
    private static final DeferredRegister<ResourceLocation> STATS =
            DeferredRegister.create(Registries.CUSTOM_STAT, ArcaneRenaissance.MOD_ID);
    public static final Supplier<ResourceLocation> CAST = STATS.register("spells_cast", id -> id);
    public static final Supplier<ResourceLocation> MASTERED = STATS.register("spells_mastered", id -> id);

    private ARStats() {
    }

    public static void register(IEventBus bus) {
        STATS.register(bus);
        bus.addListener(ARStats::setup);
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            Stats.CUSTOM.get(CAST.get());
            Stats.CUSTOM.get(MASTERED.get());
        });
    }
}
