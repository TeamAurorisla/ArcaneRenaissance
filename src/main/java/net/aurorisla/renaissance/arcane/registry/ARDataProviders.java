package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.datagen.ArcaneLanguageProvider;
import net.aurorisla.renaissance.arcane.datagen.KilnData;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class ARDataProviders {
    private ARDataProviders() {}

    public static void register(GatherDataEvent event) {
        var generator = event.getGenerator();
        for (ArcaneLanguageProvider.Locale locale : ArcaneLanguageProvider.Locale.values()) {
            generator.addProvider(event.includeClient(), new ArcaneLanguageProvider(generator.getPackOutput(), locale));
        }
        KilnData.register(event);
    }
}
