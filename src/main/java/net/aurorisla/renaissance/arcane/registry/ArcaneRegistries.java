package net.aurorisla.renaissance.arcane.registry;

import com.mojang.brigadier.CommandDispatcher;
import net.aurorisla.renaissance.arcane.client.ClientManaState;
import net.aurorisla.renaissance.arcane.command.ArcaneCommands;
import net.aurorisla.renaissance.arcane.datagen.ArcaneLanguageProvider;
import net.aurorisla.renaissance.arcane.network.ManaStatePayload;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class ArcaneRegistries {
    private ArcaneRegistries() {}

    public static void register(IEventBus modBus) {
        ManaAttributes.register(modBus);
        ManaAttachments.register(modBus);
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("2").playToClient(ManaStatePayload.TYPE, ManaStatePayload.CODEC,
                (payload, context) -> ClientManaState.update(payload.snapshot()));
    }

    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        var arcane = dispatcher.register(ArcaneCommands.root());
        dispatcher.register(Commands.literal("ar").redirect(arcane));
    }

    public static void registerDataProviders(GatherDataEvent event) {
        var generator = event.getGenerator();
        for (ArcaneLanguageProvider.Locale locale : ArcaneLanguageProvider.Locale.values()) {
            generator.addProvider(event.includeClient(), new ArcaneLanguageProvider(generator.getPackOutput(), locale));
        }
    }
}
