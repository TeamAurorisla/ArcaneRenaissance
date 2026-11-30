package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.client.ManaHud;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

public final class ArcaneClientRegistries {
    private ArcaneClientRegistries() {}

    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MODID, "mana_hud"), ManaHud::render);
    }
}
