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

public final class ImbuerPedestalBlock extends Block {
    private static final MapCodec<ImbuerPedestalBlock> CODEC = simpleCodec(ImbuerPedestalBlock::new);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 7, 16);

    public ImbuerPedestalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<ImbuerPedestalBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return ImbuerBlock.openMenu(level, pos.above(), player);
    }
}
