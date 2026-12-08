package net.aurorisla.renaissance.arcane.block.utility.imbuer;

import net.aurorisla.renaissance.arcane.block.utility.WorkshopExperience;
import net.aurorisla.renaissance.arcane.registry.ARBlockEntities;
import net.aurorisla.renaissance.arcane.registry.ARRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ImbuerBlockEntity extends BlockEntity implements MenuProvider {
    static final int INPUT = 0;
    static final int OUTPUT = 1;
    static final int INVENTORY_SIZE = 2;
    private static final int HORIZONTAL_RANGE = 4;
    private static final int VERTICAL_RANGE = 2;
    private static final int BIND_INTERVAL = 20;
    private static final int BASE_EFFICIENCY = 100;
    private static final int[] EFFICIENCY = {BASE_EFFICIENCY, 125, 150, 200, 250, 275, 300};
    private static final int MAX_INDUCTORS = EFFICIENCY.length - 1;

    private final SimpleContainer inventory = new SimpleContainer(INVENTORY_SIZE);
    private final WorkshopExperience experience = new WorkshopExperience();
    private final Set<BlockPos> boundPillars = new HashSet<>();
    private final RecipeManager.CachedCheck<SingleRecipeInput, ImbuerRecipe> recipeCheck =
            RecipeManager.createCheck(ARRecipeTypes.IMBUER.get());
    @Nullable
    private ResourceLocation workingRecipe;
    private ItemStack workingInput = ItemStack.EMPTY;
    private long work;
    private long requiredWork;
    private long nextBindCheck;
    private boolean supported;

    public ImbuerBlockEntity(BlockPos pos, BlockState state) {
        super(ARBlockEntities.IMBUER.get(), pos, state);
        this.inventory.addListener(container -> this.setChanged());
    }

    void serverTick(ServerLevel level) {
        boolean hasPedestal = ImbuerBlock.hasPedestal(level, this.worldPosition);
        if (this.supported != hasPedestal || level.getGameTime() >= this.nextBindCheck) {
            this.refreshLinks(level, hasPedestal);
        }
        if (!hasPedestal) {
            this.setActive(false);
            return;
        }

        ItemStack input = this.inventory.getItem(INPUT);
        RecipeHolder<ImbuerRecipe> holder = input.isEmpty() ? null : this.recipeCheck.getRecipeFor(new SingleRecipeInput(input), level).orElse(null);
        if (holder == null) {
            this.clearBatch();
            this.setActive(false);
            return;
        }
        ImbuerRecipe recipe = holder.value();
        long required = (long) recipe.imbuingTime() * BASE_EFFICIENCY;
        if (!holder.id().equals(this.workingRecipe) || !ItemStack.isSameItemSameComponents(this.workingInput, input)
                || this.requiredWork != required) {
            this.workingRecipe = holder.id();
            this.workingInput = input.copyWithCount(1);
            this.requiredWork = required;
            this.work = 0;
            this.setChanged();
        }
        if (!this.canOutput(recipe.result())) {
            this.setActive(false);
            return;
        }

        this.setActive(true);
        this.work += efficiencyFor(this.boundCount());
        while (this.work >= this.requiredWork) {
            this.work -= this.requiredWork;
            this.inventory.removeItem(INPUT, 1);
            ItemStack output = this.inventory.getItem(OUTPUT);
            this.inventory.setItem(OUTPUT, output.isEmpty() ? recipe.result().copy()
                    : output.copyWithCount(output.getCount() + recipe.result().getCount()));
            this.experience.add(recipe.experience());
            if (this.inventory.getItem(INPUT).isEmpty()) {
                this.clearBatch();
                this.setActive(false);
                break;
            }
            if (!this.canOutput(recipe.result())) {
                this.work = 0;
                this.setActive(false);
                break;
            }
        }
        this.setChanged();
    }

    private boolean canOutput(ItemStack result) {
        ItemStack output = this.inventory.getItem(OUTPUT);
        return output.isEmpty() || (ItemStack.isSameItemSameComponents(output, result)
                && output.getCount() + result.getCount() <= this.inventory.getMaxStackSize(output));
    }

    private void clearBatch() {
        if (this.workingRecipe != null) {
            this.workingRecipe = null;
            this.workingInput = ItemStack.EMPTY;
            this.work = 0;
            this.requiredWork = 0;
            this.setChanged();
        }
    }

    private void setActive(boolean active) {
        BlockState state = this.getBlockState();
        if (this.level != null && state.getValue(ImbuerBlock.ACTIVE) != active) {
            this.level.setBlock(this.worldPosition, state.setValue(ImbuerBlock.ACTIVE, active), Block.UPDATE_CLIENTS);
        }
    }

    private void refreshLinks(ServerLevel level, boolean hasPedestal) {
        this.supported = hasPedestal;
        this.nextBindCheck = level.getGameTime() + BIND_INTERVAL;
        this.boundPillars.clear();
        for (InductorBlockEntity pillar : this.nearbyInductors(level)) {
            if (hasPedestal && this.boundPillars.size() < MAX_INDUCTORS && pillar.bind(level, this.worldPosition)) {
                this.boundPillars.add(pillar.getBlockPos());
            } else {
                pillar.unbind(this.worldPosition);
            }
        }
    }

    void onInductorReassigned(BlockPos pillar) {
        this.boundPillars.remove(pillar);
    }

    boolean canAcceptInductor(ServerLevel level, BlockPos candidate) {
        if (this.boundPillars.size() < MAX_INDUCTORS) {
            return true;
        }
        for (BlockPos bound : this.boundPillars) {
            if (this.comparePillars(candidate, bound) < 0 || !level.hasChunkAt(bound)
                    || !(level.getBlockEntity(bound) instanceof InductorBlockEntity pillar)
                    || !pillar.isBoundTo(this.worldPosition)) {
                return true;
            }
        }
        return false;
    }

    private List<InductorBlockEntity> nearbyInductors(ServerLevel level) {
        List<InductorBlockEntity> nearby = new ArrayList<>();
        for (BlockPos pos : bindingBounds(this.worldPosition)) {
            if (withinBindingRange(this.worldPosition, pos) && level.hasChunkAt(pos)
                    && level.getBlockEntity(pos) instanceof InductorBlockEntity pillar) {
                nearby.add(pillar);
            }
        }
        nearby.sort((first, second) -> this.comparePillars(first.getBlockPos(), second.getBlockPos()));
        return nearby;
    }

    private int comparePillars(BlockPos first, BlockPos second) {
        int distance = Double.compare(first.distSqr(this.worldPosition), second.distSqr(this.worldPosition));
        return distance == 0 ? first.compareTo(second) : distance;
    }

    static Iterable<BlockPos> bindingBounds(BlockPos center) {
        return BlockPos.betweenClosed(center.offset(-HORIZONTAL_RANGE, -VERTICAL_RANGE, -HORIZONTAL_RANGE),
                center.offset(HORIZONTAL_RANGE, VERTICAL_RANGE, HORIZONTAL_RANGE));
    }

    static boolean withinBindingRange(BlockPos center, BlockPos pos) {
        double dx = pos.getX() - center.getX();
        double dz = pos.getZ() - center.getZ();
        return Math.abs(pos.getY() - center.getY()) <= VERTICAL_RANGE
                && dx * dx + dz * dz <= HORIZONTAL_RANGE * HORIZONTAL_RANGE;
    }

    void onRemoved(ServerLevel level) {
        this.nearbyInductors(level).forEach(pillar -> pillar.unbind(this.worldPosition));
        Containers.dropContents(level, this.worldPosition, this.inventory);
        this.awardExperience(level, Vec3.atCenterOf(this.worldPosition));
    }

    void awardExperience(ServerLevel level, Vec3 position) {
        if (this.experience.awardPending(level, position)) {
            this.setChanged();
        }
    }

    static int efficiencyFor(int pillars) {
        return EFFICIENCY[Math.clamp(pillars, 0, MAX_INDUCTORS)];
    }

    Container inventory() {
        return this.inventory;
    }

    int boundCount() {
        return this.boundPillars.size();
    }

    int displayProgress() {
        return this.requiredWork == 0 ? 0 : (int) (this.work * 1000 / this.requiredWork);
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("block.arcane_renaissance.imbuer");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory playerInventory, @NotNull Player player) {
        if (this.level instanceof ServerLevel level) {
            this.refreshLinks(level, ImbuerBlock.hasPedestal(level, this.worldPosition));
        }
        return new ImbuerMenu(id, playerInventory, this);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        this.experience.save(tag);
        ContainerHelper.saveAllItems(tag, NonNullList.of(ItemStack.EMPTY, this.inventory.getItem(INPUT),
                this.inventory.getItem(OUTPUT)), registries);
        if (this.workingRecipe != null) {
            tag.putString("Recipe", this.workingRecipe.toString());
            tag.put("WorkingInput", this.workingInput.saveOptional(registries));
            tag.putLong("Work", this.work);
            tag.putLong("RequiredWork", this.requiredWork);
        }
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        this.experience.load(tag);
        NonNullList<ItemStack> items = NonNullList.withSize(INVENTORY_SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
        this.inventory.setItem(INPUT, items.get(INPUT));
        this.inventory.setItem(OUTPUT, items.get(OUTPUT));
        this.workingRecipe = tag.contains("Recipe") ? ResourceLocation.tryParse(tag.getString("Recipe")) : null;
        this.workingInput = ItemStack.parseOptional(registries, tag.getCompound("WorkingInput"));
        this.requiredWork = this.workingRecipe == null ? 0 : Math.max(0, tag.getLong("RequiredWork"));
        this.work = Math.clamp(tag.getLong("Work"), 0, Math.max(0, this.requiredWork - 1));
        this.nextBindCheck = 0;
    }
}
