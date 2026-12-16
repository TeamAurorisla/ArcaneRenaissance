package net.aurorisla.renaissance.arcane.network;

import io.netty.buffer.ByteBuf;
import net.aurorisla.renaissance.arcane.registry.ARSpellRegistries;
import net.aurorisla.renaissance.arcane.spell.cast.CastingSession;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** One server-issued turn id. Non-negative actions confirm a visible slot. */
public record CastIntent(long turn, int action) implements CustomPacketPayload {
    public static final int START = -1;
    public static final int CANCEL = -2;
    public static final Type<CastIntent> TYPE = new Type<>(ARSpellRegistries.id("cast_intent"));
    public static final StreamCodec<ByteBuf, CastIntent> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, CastIntent::turn, ByteBufCodecs.VAR_INT, CastIntent::action, CastIntent::new);

    public static void handle(CastIntent intent, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            CastingSession.of(player).input(player, intent.turn, intent.action);
        }
    }

    @Override
    public Type<CastIntent> type() {
        return TYPE;
    }
}
