package net.aurorisla.renaissance.arcane;

import net.aurorisla.renaissance.arcane.registry.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(ArcaneRenaissance.MOD_ID)
public class ArcaneRenaissance {
    public static final String MOD_ID = "arcane_renaissance";

    public ArcaneRenaissance(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, ARConfig.SPEC);
        ARStats.register(modBus);
        ARAttributes.register(modBus);
        ARAttachments.register(modBus);
        ARBlocks.register(modBus);
        ARItems.register(modBus);
        ARSpellEntities.register(modBus);
        ARDataComponents.register(modBus);
        ARCreativeTabs.register(modBus);
        ARBlockEntities.register(modBus);
        ARMenus.register(modBus);
        ARRecipeTypes.register(modBus);
        ARRecipeSerializers.register(modBus);
        ARSpellEffects.register(modBus);
    }
}
