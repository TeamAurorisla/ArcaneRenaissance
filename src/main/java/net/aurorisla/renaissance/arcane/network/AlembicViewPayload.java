package net.aurorisla.renaissance.arcane.network;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.alembic.AlembicBlockEntity;
import net.aurorisla.renaissance.arcane.block.utility.alembic.AlembicMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record AlembicViewPayload(int menuId, AlembicMenu.View view) implements CustomPacketPayload {
    public static final Type<AlembicViewPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "alembic_view"));
    private static final StreamCodec<RegistryFriendlyByteBuf, AlembicMenu.View> VIEW_CODEC = StreamCodec.composite(
            FluidStack.OPTIONAL_STREAM_CODEC, AlembicMenu.View::solvent,
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list(AlembicBlockEntity.INPUT_CAPACITY)), AlembicMenu.View::materials,
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list(2)), AlembicMenu.View::results,
            AlembicMenu.View::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, AlembicViewPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, AlembicViewPayload::menuId,
            VIEW_CODEC, AlembicViewPayload::view,
            AlembicViewPayload::new);

    public static void handle(AlembicViewPayload payload, IPayloadContext context) {
        if (context.player().containerMenu instanceof AlembicMenu menu && menu.containerId == payload.menuId()) {
            menu.updateView(payload.view());
        }
    }

    @Override
    public @NotNull Type<AlembicViewPayload> type() {
        return TYPE;
    }
}
