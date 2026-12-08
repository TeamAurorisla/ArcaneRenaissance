package net.aurorisla.renaissance.arcane.network;

import io.netty.buffer.ByteBuf;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.spellbook.MasteryResult;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

/**
 * Request to advance one spell by one mastery stage at the archive table.
 */
public record MasteryUpgradePayload(ResourceLocation spell) implements CustomPacketPayload {
    public static final Type<MasteryUpgradePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "mastery_upgrade"));

    public static final StreamCodec<ByteBuf, MasteryUpgradePayload> CODEC = ResourceLocation.STREAM_CODEC
            .map(MasteryUpgradePayload::new, MasteryUpgradePayload::spell);

    public static void handle(MasteryUpgradePayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        context.enqueueWork(() -> {
            MasteryResult result = SpellbookManager.upgrade(player, payload.spell());
            if (result.messageKey() != null) {
                player.displayClientMessage(Component.translatable(
                        "mastery.arcane_renaissance.error." + result.messageKey()), true);
            }
            SpellbookManager.requestSnapshot(player);
        });
    }

    @Override
    public @NotNull Type<MasteryUpgradePayload> type() {
        return TYPE;
    }
}
