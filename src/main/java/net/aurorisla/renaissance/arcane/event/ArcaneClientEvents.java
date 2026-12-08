package net.aurorisla.renaissance.arcane.event;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.client.CastInput;
import net.aurorisla.renaissance.arcane.client.ClientCastState;
import net.aurorisla.renaissance.arcane.client.ClientManaState;
import net.aurorisla.renaissance.arcane.client.ClientSpellbookState;
import net.aurorisla.renaissance.arcane.client.MortarGrindInput;
import net.aurorisla.renaissance.arcane.client.SpellbookKeys;
import net.aurorisla.renaissance.arcane.registry.ARBlockEntityRenderers;
import net.aurorisla.renaissance.arcane.registry.AREntityRenderers;
import net.aurorisla.renaissance.arcane.registry.ARGuiLayers;
import net.aurorisla.renaissance.arcane.registry.ARMenuScreens;
import net.aurorisla.renaissance.arcane.registry.ARTooltipComponents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = ArcaneRenaissance.MOD_ID, value = Dist.CLIENT)
public final class ArcaneClientEvents {
    private ArcaneClientEvents() {
    }

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        ARMenuScreens.register(event);
    }

    @SubscribeEvent
    public static void onRegisterTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        ARTooltipComponents.register(event);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ARBlockEntityRenderers.register(event);
        AREntityRenderers.register(event);
    }

    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        ARGuiLayers.register(event);
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        SpellbookKeys.register(event);
    }

    @SubscribeEvent
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        MortarGrindInput.onUse(event);
        CastInput.onInteraction(event);
    }

    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        CastInput.onScroll(event);
    }

    @SubscribeEvent
    public static void onMouseRelease(InputEvent.MouseButton.Post event) {
        MortarGrindInput.onMouseRelease(event);
    }

    @SubscribeEvent
    public static void onKeyRelease(InputEvent.Key event) {
        MortarGrindInput.onKeyRelease(event);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        MortarGrindInput.tick();
        SpellbookKeys.tick();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientManaState.clear();
        ClientSpellbookState.clear();
        ClientCastState.clear();
        MortarGrindInput.clear();
    }
}
