package net.aurorisla.renaissance.arcane;

import net.aurorisla.renaissance.arcane.registry.ARAttachments;
import net.aurorisla.renaissance.arcane.registry.ARAttributes;
import net.aurorisla.renaissance.arcane.registry.ARBlockEntities;
import net.aurorisla.renaissance.arcane.registry.ARBlocks;
import net.aurorisla.renaissance.arcane.registry.ARCreativeTabs;
import net.aurorisla.renaissance.arcane.registry.ARDataComponents;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.aurorisla.renaissance.arcane.registry.ARMenus;
import net.aurorisla.renaissance.arcane.registry.ARRecipeSerializers;
import net.aurorisla.renaissance.arcane.registry.ARRecipeTypes;
import net.aurorisla.renaissance.arcane.registry.ARSpellEffects;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(ArcaneRenaissance.MODID)
public class ArcaneRenaissance {
    public static final String MODID = "arcane_renaissance";

    public ArcaneRenaissance(IEventBus modBus) {
        ARAttributes.register(modBus);
        ARAttachments.register(modBus);
        ARBlocks.register(modBus);
        ARItems.register(modBus);
        ARDataComponents.register(modBus);
        ARCreativeTabs.register(modBus);
        ARBlockEntities.register(modBus);
        ARMenus.register(modBus);
        ARRecipeTypes.register(modBus);
        ARRecipeSerializers.register(modBus);
        ARSpellEffects.register(modBus);
    }
}
