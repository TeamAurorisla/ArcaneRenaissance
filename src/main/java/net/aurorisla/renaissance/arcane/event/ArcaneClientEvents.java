package net.aurorisla.renaissance.arcane.event;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.client.AttachmentDebugHud;
import net.aurorisla.renaissance.arcane.client.CastingHud;
import net.aurorisla.renaissance.arcane.client.ClientManaState;
import net.aurorisla.renaissance.arcane.client.ClientSpellbookState;
import net.aurorisla.renaissance.arcane.client.MortarGrindInput;
import net.aurorisla.renaissance.arcane.registry.ARBlockEntityRenderers;
import net.aurorisla.renaissance.arcane.registry.ARMenuScreens;
import net.aurorisla.renaissance.arcane.registry.ARSpellEntities;
import net.aurorisla.renaissance.arcane.registry.ARTooltipComponents;
import net.minecraft.client.renderer.entity.IronGolemRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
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
        event.registerEntityRenderer(ARSpellEntities.PROJECTILE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ARSpellEntities.GUARDIAN.get(), IronGolemRenderer::new);
    }

    @SubscribeEvent
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        if (!CastingHud.onInput(event)) {
            MortarGrindInput.onUse(event);
        }
    }

    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        CastingHud.scroll(event);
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
        CastingHud.tick();
        MortarGrindInput.tick();
    }

    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "attachment_debug"),
                AttachmentDebugHud::render);
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "casting"),
                CastingHud::render);
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        CastingHud.clear();
        AttachmentDebugHud.clear();
        ClientManaState.clear();
        ClientSpellbookState.clear();
        MortarGrindInput.clear();
    }
}
