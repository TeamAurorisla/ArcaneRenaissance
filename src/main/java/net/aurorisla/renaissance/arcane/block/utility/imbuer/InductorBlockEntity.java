package net.aurorisla.renaissance.arcane.block.utility.imbuer;

import net.aurorisla.renaissance.arcane.registry.ARBlockEntities;
import net.aurorisla.renaissance.arcane.registry.ARBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class InductorBlockEntity extends BlockEntity {
    private static final String OWNER_TAG = "Imbuer";
    private static final DustParticleOptions LINK_PARTICLE = new DustParticleOptions(Vec3.fromRGB24(0xBF80FF).toVector3f(), 0.8F);
    private static final int LINK_PARTICLE_INTERVAL = 6;
    private static final double LINK_PARTICLE_SPACING = 0.3;

    @Nullable
    private BlockPos owner;

    public InductorBlockEntity(BlockPos pos, BlockState blockState) {
        super(ARBlockEntities.INDUCTOR.get(), pos, blockState);
    }

    boolean isBoundTo(BlockPos imbuer) {
        return imbuer.equals(this.owner);
    }

    boolean bind(ServerLevel level, BlockPos imbuer) {
        if (this.isBoundTo(imbuer)) {
            return true;
        }
        double distance = this.worldPosition.distSqr(imbuer);
        BlockPos previous = this.owner;
        ImbuerBlockEntity previousImbuer = null;
        if (previous != null) {
            if (!level.hasChunkAt(previous)) {
                return false;
            }
            if (level.getBlockEntity(previous) instanceof ImbuerBlockEntity oldImbuer) {
                if (ImbuerBlock.hasPedestal(level, previous) && distance >= this.worldPosition.distSqr(previous)) {
                    return false;
                }
                previousImbuer = oldImbuer;
            }
        }
        if (this.hasPreferredImbuer(level, imbuer, distance)) {
            return false;
        }
        this.setOwner(imbuer.immutable());
        if (previousImbuer != null) {
            previousImbuer.onInductorReassigned(this.worldPosition);
        }
        return true;
    }

    private boolean hasPreferredImbuer(ServerLevel level, BlockPos imbuer, double distance) {
        // Decide whose turn it is before recording a claim, even if the preferred imbuer scans later.
        for (BlockPos pos : ImbuerBlockEntity.bindingBounds(this.worldPosition)) {
            double otherDistance = pos.distSqr(this.worldPosition);
            if ((otherDistance < distance || (otherDistance == distance && pos.compareTo(imbuer) < 0))
                    && ImbuerBlockEntity.withinBindingRange(this.worldPosition, pos) && level.hasChunkAt(pos)
                    && level.getBlockEntity(pos) instanceof ImbuerBlockEntity other && ImbuerBlock.hasPedestal(level, pos)
                    && other.canAcceptInductor(level, this.worldPosition)) {
                return true;
            }
        }
        return false;
    }

    void unbind(BlockPos imbuer) {
        if (this.isBoundTo(imbuer)) {
            this.setOwner(null);
        }
    }

    private void setOwner(@Nullable BlockPos owner) {
        this.owner = owner;
        this.setChanged();
        if (this.level instanceof ServerLevel level) {
            BlockState state = this.getBlockState();
            level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    void spawnLinkParticles(Level level) {
        BlockPos target = this.owner;
        if (target == null || (level.getGameTime() + this.worldPosition.asLong()) % LINK_PARTICLE_INTERVAL != 0
                || !ImbuerBlockEntity.withinBindingRange(this.worldPosition, target) || !level.hasChunkAt(target)
                || !level.getBlockState(target).is(ARBlocks.IMBUER.get())
                || !ImbuerBlock.hasPedestal(level, target)) {
            return;
        }

        Vec3 start = Vec3.atCenterOf(this.worldPosition);
        Vec3 end = Vec3.atCenterOf(target);
        int segments = (int) Math.ceil(start.distanceTo(end) / LINK_PARTICLE_SPACING);
        for (int point = 1; point < segments; point++) {
            Vec3 position = start.lerp(end, (double) point / segments);
            level.addParticle(LINK_PARTICLE, position.x, position.y, position.z, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        CompoundTag tag = this.saveWithoutMetadata(registries);
        if (tag.isEmpty()) {
            // Empty update tags are ignored by NeoForge's default packet handler.
            tag.putBoolean("Bound", false);
        }
        return tag;
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.owner != null) {
            tag.putLong(OWNER_TAG, this.owner.asLong());
        }
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        this.owner = tag.contains(OWNER_TAG, Tag.TAG_LONG) ? BlockPos.of(tag.getLong(OWNER_TAG)) : null;
    }
}
