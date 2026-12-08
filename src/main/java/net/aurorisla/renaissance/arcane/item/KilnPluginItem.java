package net.aurorisla.renaissance.arcane.item;

import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnBlock;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnBlockEntity;
import net.aurorisla.renaissance.arcane.block.utility.kiln.KilnPlugin;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import org.jetbrains.annotations.NotNull;

public final class KilnPluginItem extends Item {
    private final KilnPlugin plugin;

    public KilnPluginItem(KilnPlugin plugin, Properties properties) {
        super(properties);
        this.plugin = plugin;
    }

    public KilnPlugin plugin() {
        return this.plugin;
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }

        BlockPos base = KilnBlock.findBase(context.getLevel(), context.getClickedPos());
        if (base == null) {
            return InteractionResult.PASS;
        }
        if (!context.getLevel().isClientSide) {
            if (context.getLevel().getBlockEntity(base) instanceof KilnBlockEntity kiln
                    && kiln.canOpen(player) && kiln.installPlugin(context.getItemInHand())) {
                if (!player.getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
            } else {
                player.displayClientMessage(Component.translatable("container.arcane_renaissance.kiln.plugin_unavailable"), true);
            }
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }
}
