package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.client.AlembicTankTooltip;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;

public final class ARTooltipComponents {
    private ARTooltipComponents() {
    }

    public static void register(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(AlembicTankTooltip.class, tooltip -> tooltip);
    }
}
