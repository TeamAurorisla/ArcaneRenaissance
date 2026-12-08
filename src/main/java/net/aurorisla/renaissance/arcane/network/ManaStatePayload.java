package net.aurorisla.renaissance.arcane.network;

import io.netty.buffer.ByteBuf;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.mana.ManaSnapshot;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

public record ManaStatePayload(ManaSnapshot snapshot) implements CustomPacketPayload {
    public static final Type<ManaStatePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "mana_state"));
    private static final StreamCodec<ByteBuf, ManaSnapshot> SNAPSHOT_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, ManaSnapshot::stable,
            ByteBufCodecs.DOUBLE, ManaSnapshot::dynamic,
            ByteBufCodecs.DOUBLE, ManaSnapshot::maxStable,
            ByteBufCodecs.DOUBLE, ManaSnapshot::maxDynamic,
            ByteBufCodecs.VAR_INT, ManaSnapshot::overloadSecondsRemaining,
            ManaSnapshot::new);
    public static final StreamCodec<ByteBuf, ManaStatePayload> CODEC =
            SNAPSHOT_CODEC.map(ManaStatePayload::new, ManaStatePayload::snapshot);

    public static void sendTo(ServerPlayer player, ManaSnapshot snapshot) {
        PacketDistributor.sendToPlayer(player, new ManaStatePayload(snapshot));
    }

    @Override
    public @NotNull Type<ManaStatePayload> type() {
        return TYPE;
    }
}
