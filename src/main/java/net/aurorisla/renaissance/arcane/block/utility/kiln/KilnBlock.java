package net.aurorisla.renaissance.arcane.block.utility.kiln;

import com.mojang.serialization.MapCodec;
import net.aurorisla.renaissance.arcane.registry.ARBlockEntities;
import net.aurorisla.renaissance.arcane.registry.ARBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class KilnBlock extends BaseEntityBlock {
    public static final MapCodec<KilnBlock> CODEC = simpleCodec(KilnBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public KilnBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected @NotNull MapCodec<KilnBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    protected @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new KilnBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ARBlockEntities.KILN.get(), KilnBlockEntity::serverTick);
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull BlockHitResult hit) {
        return openKiln(level, pos, player);
    }

    static InteractionResult openKiln(Level level, BlockPos base, Player player) {
        if (!KilnChamberBlock.isFormed(level, base.above()) || !level.getBlockState(base).is(ARBlocks.KILN.get())) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level.getBlockEntity(base) instanceof KilnBlockEntity kiln) {
            player.openMenu(kiln);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    public static BlockPos findBase(Level level, BlockPos clicked) {
        BlockPos base = level.getBlockState(clicked).is(ARBlocks.KILN.get()) ? clicked : clicked.below();
        return (clicked.equals(base) || KilnChamberBlock.isFormed(level, clicked))
                && level.getBlockState(base).is(ARBlocks.KILN.get())
                && KilnChamberBlock.isFormed(level, base.above()) ? base : null;
    }

    @Override
    @Nullable
    protected MenuProvider getMenuProvider(@NotNull BlockState state, @NotNull Level level, BlockPos pos) {
        return KilnChamberBlock.isFormed(level, pos.above()) ? super.getMenuProvider(state, level, pos) : null;
    }

    @Override
    protected void onRemove(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, BlockState next, boolean moving) {
        if (!next.is(this) && level instanceof ServerLevel serverLevel && level.getBlockEntity(pos) instanceof KilnBlockEntity kiln) {
            Containers.dropContents(level, pos, kiln);
            kiln.awardExperience(serverLevel, Vec3.atCenterOf(pos));
        }
        super.onRemove(state, level, pos, next, moving);
    }
}
