package net.aurorisla.renaissance.arcane.network;

import io.netty.buffer.ByteBuf;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.spell.cast.SpellCasting;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

/**
 * Scroll-wheel selection request. The server validates the session before moving the selection.
 */
public record CastSelectPayload(int sessionId, int delta) implements CustomPacketPayload {
    public static final Type<CastSelectPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "cast_select"));

    public static final StreamCodec<ByteBuf, CastSelectPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CastSelectPayload::sessionId,
            ByteBufCodecs.VAR_INT, CastSelectPayload::delta,
            CastSelectPayload::new);

    public static void handle(CastSelectPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            context.enqueueWork(() -> {
                if (SpellCasting.sessionId(player) == payload.sessionId()) {
                    SpellCasting.cycle(player, payload.delta());
                }
            });
        }
    }

    @Override
    public @NotNull Type<CastSelectPayload> type() {
        return TYPE;
    }
}
