package net.aurorisla.renaissance.arcane.network;

import io.netty.buffer.ByteBuf;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.client.ClientCastState;
import net.aurorisla.renaissance.arcane.spell.cast.CastSession;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/**
 * Current candidate set, preview, selection and momentum for one player.
 */
public record CastStatePayload(int sessionId, List<ResourceLocation> candidates,
                               Optional<ResourceLocation> preview, int selected,
                               int momentum) implements CustomPacketPayload {
    public static final Type<CastStatePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "cast_state"));

    private static final StreamCodec<ByteBuf, Optional<ResourceLocation>> OPTIONAL_SPELL =
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs::optional);

    public static final StreamCodec<ByteBuf, CastStatePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CastStatePayload::sessionId,
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list(CastSession.CANDIDATES)),
            CastStatePayload::candidates,
            OPTIONAL_SPELL, CastStatePayload::preview,
            ByteBufCodecs.VAR_INT, CastStatePayload::selected,
            ByteBufCodecs.VAR_INT, CastStatePayload::momentum,
            CastStatePayload::new);

    public CastStatePayload {
        candidates = List.copyOf(candidates);
    }

    public static void sendTo(ServerPlayer player, CastStatePayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void handle(CastStatePayload payload, IPayloadContext context) {
        ClientCastState.update(payload);
    }

    @Override
    public @NotNull Type<CastStatePayload> type() {
        return TYPE;
    }
}
