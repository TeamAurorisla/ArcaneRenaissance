package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.datagen.*;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class ARDataProviders {
    private ARDataProviders() {
    }

    public static void register(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        for (ArcaneLanguageProvider.Locale locale : ArcaneLanguageProvider.Locale.values()) {
            generator.addProvider(event.includeClient(), new ArcaneLanguageProvider(output, locale));
        }
        generator.addProvider(event.includeServer(), new ArcaneSpellProvider(output, event.getLookupProvider()));
        generator.addProvider(event.includeServer(), new ArcaneResourceProvider(output, event.getLookupProvider()));
        ArcaneDamageTypeProvider damageTypes = new ArcaneDamageTypeProvider(output, event.getLookupProvider());
        generator.addProvider(event.includeServer(), damageTypes);
        generator.addProvider(event.includeServer(), new ArcaneDamageTypeTagsProvider(output,
                damageTypes.getRegistryProvider(), event.getExistingFileHelper()));
        WorkshopData.register(event);
    }
}
