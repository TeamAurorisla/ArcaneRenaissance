package net.aurorisla.renaissance.arcane.block.utility.imbuer;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public final class ImbuerPedestalBlock extends Block {
    private static final MapCodec<ImbuerPedestalBlock> CODEC = simpleCodec(ImbuerPedestalBlock::new);
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 7, 16);

    public ImbuerPedestalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull MapCodec<ImbuerPedestalBlock> codec() {
        return CODEC;
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(@NotNull BlockState state, @NotNull Level level, BlockPos pos, @NotNull Player player, @NotNull BlockHitResult hit) {
        return ImbuerBlock.openMenu(level, pos.above(), player);
    }
}
