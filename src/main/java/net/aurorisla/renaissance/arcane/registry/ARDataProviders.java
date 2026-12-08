package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.datagen.ArcaneLanguageProvider;
import net.aurorisla.renaissance.arcane.datagen.ArcaneSpellProvider;
import net.aurorisla.renaissance.arcane.datagen.WorkshopData;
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
        WorkshopData.register(event);
    }
}
