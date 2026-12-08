package net.aurorisla.renaissance.arcane.registry;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class AREntityRenderers {
    private AREntityRenderers() {
    }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(AREntities.SPELL_PROJECTILE.get(),
                context -> new ThrownItemRenderer<>(context, 1.0F, true));
        event.registerEntityRenderer(AREntities.STAFF_MISSILE.get(),
                context -> new ThrownItemRenderer<>(context, 1.0F, true));
    }
}
