package net.aurorisla.renaissance.arcane.block.utility.assembler;

import com.mojang.serialization.MapCodec;
import net.aurorisla.renaissance.arcane.registry.ARBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

public final class StaffAssemblerBlock extends BaseEntityBlock {
    private static final MapCodec<StaffAssemblerBlock> CODEC = simpleCodec(StaffAssemblerBlock::new);

    public StaffAssemblerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull MapCodec<StaffAssemblerBlock> codec() {
        return CODEC;
    }

    @Override
    protected @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new StaffAssemblerBlockEntity(pos, state);
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(@NotNull BlockState state, @NotNull Level level,
                                                        @NotNull BlockPos pos, @NotNull Player player,
                                                        @NotNull BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof StaffAssemblerBlockEntity assembler) {
            if (!level.isClientSide) {
                player.openMenu(assembler);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void onRemove(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                            @NotNull BlockState replacement, boolean moving) {
        if (!replacement.is(this) && level instanceof ServerLevel server
                && level.getBlockEntity(pos) instanceof StaffAssemblerBlockEntity assembler) {
            assembler.dropContents(server);
        }
        super.onRemove(state, level, pos, replacement, moving);
    }
}
