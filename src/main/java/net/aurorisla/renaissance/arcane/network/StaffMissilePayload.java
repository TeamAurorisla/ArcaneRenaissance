package net.aurorisla.renaissance.arcane.network;

import io.netty.buffer.ByteBuf;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.item.StaffItem;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

/**
 * Requests one basic staff missile. The server rechecks the held item, the cooldown and durability.
 */
public record StaffMissilePayload() implements CustomPacketPayload {
    public static final Type<StaffMissilePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "staff_missile"));
    public static final StreamCodec<ByteBuf, StaffMissilePayload> CODEC =
            StreamCodec.unit(new StaffMissilePayload());

    public static void handle(StaffMissilePayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            StaffItem.fireMissile(player);
        }
    }

    @Override
    public @NotNull Type<StaffMissilePayload> type() {
        return TYPE;
    }
}
