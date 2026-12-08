package net.aurorisla.renaissance.arcane.block.utility.kiln;

import com.mojang.serialization.MapCodec;
import net.aurorisla.renaissance.arcane.registry.ARBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class KilnChamberBlock extends Block {
    public static final MapCodec<KilnChamberBlock> CODEC = simpleCodec(KilnChamberBlock::new);
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");

    public KilnChamberBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FORMED, false)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
    }

    @Override
    protected @NotNull MapCodec<KilnChamberBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FORMED, BlockStateProperties.HORIZONTAL_FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,
                context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void onPlace(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, BlockState old, boolean moving) {
        if (!old.is(this) && !level.isClientSide) {
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected void neighborChanged(@NotNull BlockState state, Level level, @NotNull BlockPos pos, @NotNull Block neighbor, @NotNull BlockPos from, boolean moving) {
        if (!level.isClientSide && pos.below().equals(from)) {
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected void tick(@NotNull BlockState state, ServerLevel level, BlockPos pos, @NotNull RandomSource random) {
        BlockPos base = pos.below();
        BlockState lower = level.getBlockState(base);
        if (lower.is(Blocks.FURNACE) && level.getBlockEntity(base) instanceof FurnaceBlockEntity furnace) {
            this.form(level, pos, base, state, lower, furnace);
        } else if (state.getValue(FORMED) != lower.is(ARBlocks.KILN.get())) {
            level.setBlock(pos, state.setValue(FORMED, lower.is(ARBlocks.KILN.get())), UPDATE_ALL);
        }
    }

    private void form(ServerLevel level, BlockPos pos, BlockPos base, BlockState upper, BlockState lower, FurnaceBlockEntity furnace) {
        CompoundTag previous = furnace.saveWithoutMetadata(level.registryAccess());
        ItemStack input = furnace.getItem(0).copy();
        ItemStack fuel = furnace.getItem(1).copy();
        ItemStack output = furnace.getItem(2).copy();
        int burnTime = previous.getInt("BurnTime");
        Direction facing = lower.getValue(BlockStateProperties.HORIZONTAL_FACING);
        BlockState formed = ARBlocks.KILN.get().defaultBlockState().setValue(KilnBlock.FACING, facing)
                .setValue(KilnBlock.LIT, burnTime > 0);

        // Vanilla owns the furnace XP payout when the block is replaced. Transfer the three stacks first.
        furnace.clearContent();
        if (!level.setBlock(base, formed, UPDATE_ALL)) {
            furnace.loadWithComponents(previous, level.registryAccess());
            furnace.setChanged();
            return;
        }

        if (level.getBlockEntity(base) instanceof KilnBlockEntity kiln) {
            previous.remove("Items");
            kiln.loadWithComponents(previous, level.registryAccess());
            kiln.takeFurnaceInventory(input, fuel, output, burnTime);
        }
        level.setBlock(pos, upper.setValue(FORMED, true).setValue(BlockStateProperties.HORIZONTAL_FACING, facing), UPDATE_ALL);
    }

    static boolean isFormed(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(ARBlocks.KILN_CHAMBER.get()) && state.getValue(FORMED);
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull BlockHitResult hit) {
        return state.getValue(FORMED) ? KilnBlock.openKiln(level, pos.below(), player) : InteractionResult.PASS;
    }

    @Override
    @Nullable
    protected MenuProvider getMenuProvider(BlockState state, @NotNull Level level, @NotNull BlockPos pos) {
        return state.getValue(FORMED) && level.getBlockEntity(pos.below()) instanceof KilnBlockEntity kiln ? kiln : null;
    }

    @Override
    protected void onRemove(@NotNull BlockState state, Level level, @NotNull BlockPos pos, @NotNull BlockState next, boolean moving) {
        if (!level.isClientSide && !next.is(this)) {
            BlockPos base = pos.below();
            BlockState lower = level.getBlockState(base);
            if (lower.is(ARBlocks.KILN.get())) {
                CompoundTag furnaceData = level.getBlockEntity(base) instanceof KilnBlockEntity kiln
                        ? kiln.saveWithoutMetadata(level.registryAccess()) : new CompoundTag();
                furnaceData.remove("Items");
                BlockState furnace = Blocks.FURNACE.defaultBlockState()
                        .setValue(BlockStateProperties.HORIZONTAL_FACING, lower.getValue(KilnBlock.FACING));
                if (level.setBlock(base, furnace, UPDATE_ALL) && level.getBlockEntity(base) instanceof FurnaceBlockEntity restored) {
                    restored.loadWithComponents(furnaceData, level.registryAccess());
                    restored.setChanged();
                }
            }
        }
        super.onRemove(state, level, pos, next, moving);
    }
}
