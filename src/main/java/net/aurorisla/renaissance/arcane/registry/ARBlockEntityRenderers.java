package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.client.MortarRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class ARBlockEntityRenderers {
    private ARBlockEntityRenderers() {
    }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ARBlockEntities.MORTAR.get(), MortarRenderer::new);
    }
}
