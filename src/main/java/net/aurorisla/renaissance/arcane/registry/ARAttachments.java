package net.aurorisla.renaissance.arcane.registry;

import com.mojang.serialization.Codec;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.combat.Momentum;
import net.aurorisla.renaissance.arcane.mana.ManaData;
import net.aurorisla.renaissance.arcane.spell.cast.CastingSession;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Map;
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

    public static final Supplier<AttachmentType<Integer>> MOMENTUM = ATTACHMENTS.register("momentum",
            () -> AttachmentType.builder(() -> 0).serialize(Codec.intRange(0, Momentum.MAX)).build());

    public static final Supplier<AttachmentType<Map<ResourceLocation, Long>>> CARD_COOLDOWNS =
            ATTACHMENTS.register("card_cooldowns", () -> AttachmentType.builder(() -> Map.<ResourceLocation, Long>of())
                    .serialize(Codec.unboundedMap(ResourceLocation.CODEC, Codec.LONG)).copyOnDeath().build());

    public static final Supplier<AttachmentType<Map<ResourceLocation, Integer>>> SPELL_CASTS =
            ATTACHMENTS.register("spell_casts", () -> AttachmentType.builder(() -> Map.<ResourceLocation, Integer>of())
                    .serialize(Codec.unboundedMap(ResourceLocation.CODEC, Codec.intRange(0, Integer.MAX_VALUE)))
                    .copyOnDeath().build());

    // Per-player runtime state, deliberately excluded from saves.
    public static final Supplier<AttachmentType<CastingSession>> CASTING = ATTACHMENTS.register("casting",
            () -> AttachmentType.builder(CastingSession::new).build());

    private ARAttachments() {
    }

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }
}
