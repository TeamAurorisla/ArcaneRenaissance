package net.aurorisla.renaissance.arcane.block.utility.imbuer;

import com.mojang.serialization.MapCodec;
import net.aurorisla.renaissance.arcane.registry.ARBlockEntities;
import net.aurorisla.renaissance.arcane.registry.ARBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ImbuerBlock extends BaseEntityBlock {
    private static final MapCodec<ImbuerBlock> CODEC = simpleCodec(ImbuerBlock::new);
    private static final VoxelShape SHAPE = box(2, 2, 2, 14, 14, 14);
    public static final BooleanProperty ACTIVE = BlockStateProperties.LIT;

    public ImbuerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, false));
    }

    @Override
    protected @NotNull MapCodec<ImbuerBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    @Override
    protected boolean canSurvive(@NotNull BlockState state, @NotNull LevelReader level, @NotNull BlockPos pos) {
        return hasPedestal(level, pos);
    }

    static boolean hasPedestal(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos.below()).is(ARBlocks.IMBUER_PEDESTAL.get());
    }

    @Override
    protected @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new ImbuerBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        return level instanceof ServerLevel server ? createTickerHelper(type, ARBlockEntities.IMBUER.get(),
                (ignored, pos, current, imbuer) -> imbuer.serverTick(server)) : null;
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull BlockHitResult hit) {
        return openMenu(level, pos, player);
    }

    static InteractionResult openMenu(Level level, BlockPos pos, Player player) {
        if (!(level.getBlockEntity(pos) instanceof ImbuerBlockEntity imbuer)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            player.openMenu(imbuer);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, BlockState replacement, boolean moving) {
        if (!replacement.is(this) && level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof ImbuerBlockEntity imbuer) {
            imbuer.onRemoved(server);
        }
        super.onRemove(state, level, pos, replacement, moving);
    }
}
