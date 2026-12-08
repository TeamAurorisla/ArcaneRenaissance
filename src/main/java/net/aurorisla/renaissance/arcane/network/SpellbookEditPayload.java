package net.aurorisla.renaissance.arcane.network;

import io.netty.buffer.ByteBuf;
import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.spellbook.GroupEditResult;
import net.aurorisla.renaissance.arcane.spellbook.SpellGroup;
import net.aurorisla.renaissance.arcane.spellbook.SpellbookManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

/**
 * Client request to edit saved spell groups. The server revalidates against its own spellbook state.
 */
public record SpellbookEditPayload(Action action, int groupIndex, SpellGroup group) implements CustomPacketPayload {
    public enum Action {
        SAVE,
        SELECT,
        CREATE
    }

    public static final Type<SpellbookEditPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "spellbook_edit"));

    public static final StreamCodec<ByteBuf, SpellbookEditPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT.map(id -> Action.values()[Math.clamp(id, 0, Action.values().length - 1)],
                    Action::ordinal),
            SpellbookEditPayload::action,
            ByteBufCodecs.VAR_INT, SpellbookEditPayload::groupIndex,
            SpellGroup.STREAM_CODEC, SpellbookEditPayload::group,
            SpellbookEditPayload::new);

    public static void handle(SpellbookEditPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        context.enqueueWork(() -> {
            GroupEditResult result = switch (payload.action()) {
                case SAVE -> SpellbookManager.saveGroup(player, payload.groupIndex(), payload.group());
                case SELECT -> SpellbookManager.selectGroup(player, payload.groupIndex());
                case CREATE -> SpellbookManager.createGroup(player);
            };
            if (result.messageKey() != null) {
                player.displayClientMessage(Component.translatable(
                        "spellbook.arcane_renaissance.error." + result.messageKey()), true);
            }
            SpellbookManager.requestSnapshot(player);
        });
    }

    @Override
    public @NotNull Type<SpellbookEditPayload> type() {
        return TYPE;
    }
}
