package net.aurorisla.renaissance.arcane.network;

import io.netty.buffer.ByteBuf;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.client.ClientSpellbookState;
import net.aurorisla.renaissance.arcane.spell.SpellMastery;
import net.aurorisla.renaissance.arcane.spellbook.SpellGroup;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookData;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookSnapshot;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public record SpellbookStatePayload(SpellbookSnapshot snapshot) implements CustomPacketPayload {
    public static final Type<SpellbookStatePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "spellbook_state"));

    private static final StreamCodec<ByteBuf, SpellMastery> MASTERY =
            ByteBufCodecs.STRING_UTF8.map(SpellMastery::fromName, SpellMastery::getSerializedName);
    private static final StreamCodec<ByteBuf, SpellGroup> GROUP =
            ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC).apply(ByteBufCodecs.list(SpellGroup.SLOTS))
                    .map(SpellGroup::new, SpellGroup::slots);
    private static final StreamCodec<ByteBuf, SpellbookSnapshot> SNAPSHOT = StreamCodec.composite(
            ByteBufCodecs.<ByteBuf, ResourceLocation, SpellMastery, Map<ResourceLocation, SpellMastery>>map(
                    HashMap::new, ResourceLocation.STREAM_CODEC, MASTERY), SpellbookSnapshot::unlocks,
            GROUP.apply(ByteBufCodecs.list(SpellbookData.MAX_GROUPS)), SpellbookSnapshot::groups,
            ByteBufCodecs.VAR_INT, SpellbookSnapshot::currentGroup,
            SpellbookSnapshot::new);

    public static final StreamCodec<ByteBuf, SpellbookStatePayload> CODEC =
            SNAPSHOT.map(SpellbookStatePayload::new, SpellbookStatePayload::snapshot);

    public static void sendTo(ServerPlayer player, SpellbookSnapshot snapshot) {
        PacketDistributor.sendToPlayer(player, new SpellbookStatePayload(snapshot));
    }

    public static void handle(SpellbookStatePayload payload, IPayloadContext context) {
        ClientSpellbookState.update(payload.snapshot());
    }

    @Override
    public @NotNull Type<SpellbookStatePayload> type() {
        return TYPE;
    }
}
