package net.aurorisla.renaissance.arcane.registry;

import java.util.function.Supplier;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.mana.ManaData;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ManaAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ArcaneRenaissance.MODID);

    public static final Supplier<AttachmentType<ManaData>> MANA = ATTACHMENTS.register("mana",
            () -> AttachmentType.builder(holder -> new ManaData(holder instanceof ServerPlayer player
                    ? player.getAttributeValue(ManaAttributes.MAX_STABLE) : 0.0, 0.0))
                    .serialize(ManaData.CODEC)
                    .build());

    private ManaAttachments() {}

    static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }
}
