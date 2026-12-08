package net.aurorisla.renaissance.arcane.block.utility.mortar;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public final class MortarBlock extends BaseEntityBlock {
    private static final MapCodec<MortarBlock> CODEC = simpleCodec(MortarBlock::new);
    private static final VoxelShape BOWL = Shapes.or(box(2, 0, 2, 14, 3, 14),
            box(2, 3, 2, 14, 7, 4), box(2, 3, 12, 14, 7, 14),
            box(2, 3, 4, 4, 7, 12), box(12, 3, 4, 14, 7, 12));

    public MortarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull MapCodec<MortarBlock> codec() {
        return CODEC;
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return BOWL;
    }

    @Override
    protected @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new MortarBlockEntity(pos, state);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(@NotNull ItemStack stack, @NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player,
                                                       @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND || stack.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof MortarBlockEntity mortar) {
            if (mortar.insert(stack, player.hasInfiniteMaterials())) {
                server.playSound(null, pos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.55F, 1.15F);
            } else {
                player.displayClientMessage(Component.translatable("block.arcane_renaissance.mortar.full"), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, Player player, @NotNull BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof MortarBlockEntity mortar) {
            if (player.isSecondaryUseActive()) {
                mortar.returnInputs(player);
            } else {
                mortar.grind(server);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, BlockState next, boolean moving) {
        if (!next.is(this) && level instanceof ServerLevel && level.getBlockEntity(pos) instanceof MortarBlockEntity mortar) {
            mortar.dropInputs();
        }
        super.onRemove(state, level, pos, next, moving);
    }
}
