package net.aurorisla.renaissance.arcane.network;

import io.netty.buffer.ByteBuf;
import net.aurorisla.renaissance.arcane.client.CastingHud;
import net.aurorisla.renaissance.arcane.registry.ARSpellRegistries;
import net.aurorisla.renaissance.arcane.spell.cast.SpellCandidates;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CastView(long turn, SpellCandidates deal, long startedAt, int confirmed, int momentum) implements CustomPacketPayload {
    public static final Type<CastView> TYPE = new Type<>(ARSpellRegistries.id("cast_view"));
    private static final StreamCodec<ByteBuf, SpellCandidates> DEAL = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list(SpellCandidates.SIZE)), SpellCandidates::cards,
            ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), SpellCandidates::preview, SpellCandidates::new);
    public static final StreamCodec<ByteBuf, CastView> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, CastView::turn, DEAL, CastView::deal,
            ByteBufCodecs.VAR_LONG, CastView::startedAt, ByteBufCodecs.VAR_INT, CastView::confirmed,
            ByteBufCodecs.VAR_INT, CastView::momentum, CastView::new);

    public static void handle(CastView view, IPayloadContext context) {
        CastingHud.update(view);
    }

    @Override
    public Type<CastView> type() {
        return TYPE;
    }
}
