package net.aurorisla.renaissance.arcane.registry;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.mana.ManaData;
import net.aurorisla.renaissance.arcane.momentum.MomentumData;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookData;
import net.aurorisla.renaissance.arcane.spellstats.SpellStatsData;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ARAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ArcaneRenaissance.MOD_ID);

    public static final Supplier<AttachmentType<ManaData>> MANA = ATTACHMENTS.register("mana",
            () -> AttachmentType.builder(holder -> new ManaData(holder instanceof ServerPlayer player
                            ? player.getAttributeValue(ARAttributes.MAX_STABLE) : 0.0, 0.0))
                    .serialize(ManaData.CODEC)
                    .build());

    public static final Supplier<AttachmentType<SpellbookData>> SPELLBOOK = ATTACHMENTS.register("spellbook",
            () -> AttachmentType.builder(holder -> new SpellbookData())
                    .serialize(SpellbookData.CODEC)
                    .build());

    public static final Supplier<AttachmentType<MomentumData>> MOMENTUM = ATTACHMENTS.register("momentum",
            () -> AttachmentType.builder(holder -> new MomentumData())
                    .serialize(MomentumData.CODEC)
                    .build());

    public static final Supplier<AttachmentType<SpellStatsData>> SPELL_STATS = ATTACHMENTS.register("spell_stats",
            () -> AttachmentType.builder(holder -> new SpellStatsData())
                    .serialize(SpellStatsData.CODEC)
                    .build());

    private ARAttachments() {
    }

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }
}
