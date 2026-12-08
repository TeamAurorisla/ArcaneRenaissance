package net.aurorisla.renaissance.arcane.block.utility.archive;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

/**
 * Archive table. The spellbook state lives on the player, so the block only asks the server to open
 * the archive screen.
 */
public final class ArchiveBlock extends Block {
    public ArchiveBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(@NotNull BlockState state, @NotNull Level level,
                                                        @NotNull BlockPos pos, @NotNull Player player,
                                                        @NotNull BlockHitResult hit) {
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider((id, inventory, owner) -> new ArchiveMenu(id, inventory, pos),
                    Component.translatable("container.arcane_renaissance.archive")));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
