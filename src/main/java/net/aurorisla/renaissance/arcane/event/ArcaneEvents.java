package net.aurorisla.renaissance.arcane.event;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.registry.ArcaneRegistries;
import net.aurorisla.renaissance.arcane.registry.ManaAttributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = ArcaneRenaissance.MODID)
public final class ArcaneEvents {
    private ArcaneEvents() {}

    @SubscribeEvent
    public static void onEntityAttributes(EntityAttributeModificationEvent event) {
        ManaAttributes.addPlayerAttributes(event);
    }

    @SubscribeEvent
    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        ArcaneRegistries.registerPayloads(event);
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        ArcaneRegistries.registerCommands(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        ArcaneRegistries.registerDataProviders(event);
    }
}
