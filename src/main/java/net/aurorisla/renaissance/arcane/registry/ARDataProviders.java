package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.datagen.ArcaneLanguageProvider;
import net.aurorisla.renaissance.arcane.datagen.ArcaneResourceProvider;
import net.aurorisla.renaissance.arcane.datagen.ArcaneSpellProvider;
import net.aurorisla.renaissance.arcane.datagen.WorkshopData;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class ARDataProviders {
    private ARDataProviders() {}

    public static void register(GatherDataEvent event) {
        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        for (ArcaneLanguageProvider.Locale locale : ArcaneLanguageProvider.Locale.values()) {
            generator.addProvider(event.includeClient(), new ArcaneLanguageProvider(output, locale));
        }
        generator.addProvider(event.includeServer(), new ArcaneSpellProvider(output, event.getLookupProvider()));
        generator.addProvider(event.includeServer(), new ArcaneResourceProvider(output, event.getLookupProvider()));
        WorkshopData.register(event);
    }
}
