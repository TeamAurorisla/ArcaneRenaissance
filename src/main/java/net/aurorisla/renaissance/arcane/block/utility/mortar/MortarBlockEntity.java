package net.aurorisla.renaissance.arcane.block.utility.mortar;

import net.aurorisla.renaissance.arcane.block.utility.WorkshopExperience;
import net.aurorisla.renaissance.arcane.registry.ARBlockEntities;
import net.aurorisla.renaissance.arcane.registry.ARRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public final class MortarBlockEntity extends BlockEntity {
    public static final int INPUT_SLOTS = 4;
    private final NonNullList<ItemStack> inputs = NonNullList.withSize(INPUT_SLOTS, ItemStack.EMPTY);
    private final RecipeManager.CachedCheck<MortarRecipe.Input, MortarRecipe> recipes =
            RecipeManager.createCheck(ARRecipeTypes.MORTAR.get());
    private int recentSlot = -1;

    public MortarBlockEntity(BlockPos pos, BlockState state) {
        super(ARBlockEntities.MORTAR.get(), pos, state);
    }

    public ItemStack getInput(int slot) {
        return this.inputs.get(slot);
    }

    public ItemStack recentInput() {
        if (this.recentSlot >= 0 && this.recentSlot < INPUT_SLOTS && !this.inputs.get(this.recentSlot).isEmpty()) {
            return this.inputs.get(this.recentSlot);
        }
        for (int slot = INPUT_SLOTS - 1; slot >= 0; slot--) {
            if (!this.inputs.get(slot).isEmpty()) {
                return this.inputs.get(slot);
            }
        }
        return ItemStack.EMPTY;
    }

    boolean insert(ItemStack held, boolean infiniteMaterials) {
        if (held.isEmpty()) {
            return false;
        }

        int slot = -1;
        for (int index = 0; index < INPUT_SLOTS; index++) {
            ItemStack stack = this.inputs.get(index);
            if (ItemStack.isSameItemSameComponents(stack, held)) {
                slot = index;
                break;
            }
            if (slot < 0 && stack.isEmpty()) {
                slot = index;
            }
        }
        if (slot < 0) {
            return false;
        }

        ItemStack stored = this.inputs.get(slot);
        int count = Math.min(held.getCount(), held.getMaxStackSize() - stored.getCount());
        if (count <= 0) {
            return false;
        }
        if (stored.isEmpty()) {
            this.inputs.set(slot, held.copyWithCount(count));
        } else {
            stored.grow(count);
        }
        if (!infiniteMaterials) {
            held.shrink(count);
        }
        this.recentSlot = slot;
        this.contentsChanged();
        return true;
    }

    public boolean canGrind() {
        return this.level != null && this.recipes.getRecipeFor(new MortarRecipe.Input(this.inputs), this.level).isPresent();
    }

    boolean grind(ServerLevel server) {
        MortarRecipe.Input input = new MortarRecipe.Input(this.inputs);
        RecipeHolder<MortarRecipe> holder = this.recipes.getRecipeFor(input, server).orElse(null);
        if (holder == null) {
            return false;
        }

        MortarRecipe recipe = holder.value();
        int[] consumption = recipe.matchConsumption(input);
        if (consumption == null) {
            return false;
        }

        ItemStack result = recipe.assemble(input, server.registryAccess());
        ItemStack ground = this.recentInput().copyWithCount(1);
        List<ItemStack> remainders = new ArrayList<>();
        for (int slot = 0; slot < INPUT_SLOTS; slot++) {
            int count = consumption[slot];
            if (count > 0) {
                ItemStack stack = this.inputs.get(slot);
                ItemStack remainder = stack.getCraftingRemainingItem();
                for (int index = 0; !remainder.isEmpty() && index < count; index++) {
                    remainders.add(remainder.copy());
                }
                stack.shrink(count);
            }
        }
        this.contentsChanged();
        Vec3 center = Vec3.atBottomCenterOf(this.worldPosition);
        ItemEntity product = new ItemEntity(server, center.x, center.y + 0.75, center.z, result);
        product.setDeltaMovement(0.0, 0.08, 0.0);
        product.setDefaultPickUpDelay();
        server.addFreshEntity(product);
        WorkshopExperience.award(server, product.position(), recipe.experience());
        for (ItemStack remainder : remainders) {
            this.drop(remainder, 1.0);
        }
        server.playSound(null, this.worldPosition, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.65F, 1.1F);
        server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, ground),
                this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.45, this.worldPosition.getZ() + 0.5,
                6, 0.13, 0.08, 0.13, 0.025);
        return true;
    }

    void returnInputs(Player player) {
        for (ItemStack input : this.drainInputs()) {
            player.getInventory().add(input);
            this.drop(input, 0.5);
        }
    }

    void dropInputs() {
        for (ItemStack input : this.drainInputs()) {
            this.drop(input, 0.5);
        }
    }

    private List<ItemStack> drainInputs() {
        List<ItemStack> stored = this.inputs.stream().filter(stack -> !stack.isEmpty()).toList();
        this.inputs.clear();
        this.recentSlot = -1;
        if (!stored.isEmpty()) {
            this.contentsChanged();
        }
        return stored;
    }

    private void drop(ItemStack stack, double height) {
        if (!stack.isEmpty() && this.level != null) {
            Containers.dropItemStack(this.level, this.worldPosition.getX(),
                    this.worldPosition.getY() + height, this.worldPosition.getZ(), stack);
        }
    }

    private void contentsChanged() {
        this.setChanged();
        if (this.level instanceof ServerLevel server) {
            BlockState state = this.getBlockState();
            server.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        this.inputs.clear();
        ContainerHelper.loadAllItems(tag, this.inputs, registries);
        this.recentSlot = tag.contains("RecentSlot") ? tag.getInt("RecentSlot") : -1;
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.inputs, registries);
        tag.putInt("RecentSlot", this.recentSlot);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        return this.saveWithoutMetadata(registries);
    }
}
