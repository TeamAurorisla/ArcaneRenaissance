package net.aurorisla.renaissance.arcane.event;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.registry.ARAttributes;
import net.aurorisla.renaissance.arcane.registry.ARCommands;
import net.aurorisla.renaissance.arcane.registry.ARDataMaps;
import net.aurorisla.renaissance.arcane.registry.ARDataProviders;
import net.aurorisla.renaissance.arcane.registry.ARPayloads;
import net.aurorisla.renaissance.arcane.registry.ARSpellRegistries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

@EventBusSubscriber(modid = ArcaneRenaissance.MODID)
public final class ArcaneEvents {
    private ArcaneEvents() {}

    @SubscribeEvent
    public static void onNewRegistries(NewRegistryEvent event) {
        ARSpellRegistries.newRegistries(event);
    }

    @SubscribeEvent
    public static void onNewDataPackRegistries(DataPackRegistryEvent.NewRegistry event) {
        ARSpellRegistries.newDataPackRegistries(event);
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        ARSpellRegistries.registerContent(event);
    }

    @SubscribeEvent
    public static void onRegisterDataMaps(RegisterDataMapTypesEvent event) {
        ARDataMaps.register(event);
    }

    @SubscribeEvent
    public static void onEntityAttributes(EntityAttributeModificationEvent event) {
        ARAttributes.addPlayerAttributes(event);
    }

    @SubscribeEvent
    public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        ARPayloads.register(event);
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        ARCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        ARDataProviders.register(event);
    }
}
