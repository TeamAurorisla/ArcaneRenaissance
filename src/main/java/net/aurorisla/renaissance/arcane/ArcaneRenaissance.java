package net.aurorisla.renaissance.arcane;

import net.aurorisla.renaissance.arcane.registry.ArcaneRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(ArcaneRenaissance.MODID)
public class ArcaneRenaissance {
    public static final String MODID = "arcane_renaissance";

    public ArcaneRenaissance(IEventBus modBus) {
        ArcaneRegistries.register(modBus);
    }
}
