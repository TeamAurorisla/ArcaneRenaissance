package net.aurorisla.renaissance.arcane.block.utility.codifier;

import net.aurorisla.renaissance.arcane.registry.ARBlockEntities;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.aurorisla.renaissance.arcane.registry.ARRecipeTypes;
import net.aurorisla.renaissance.arcane.registry.ARTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Codifier core state. Interactions are direct block clicks: items go into the matching slot, an
 * empty hand toggles the glass cover, sneaking with an empty hand ejects the contents.
 */
public final class CodifierBlockEntity extends BlockEntity {
    public static final int CORE = 0;
    public static final int REAGENT_FIRST = 1;
    public static final int REAGENT_COUNT = 6;
    public static final int PAGE = 7;
    public static final int INVENTORY_SIZE = 8;

    private final SimpleContainer inventory = new SimpleContainer(INVENTORY_SIZE);
    private int progress;
    private boolean conflict;
    private int validityCheck;

    public CodifierBlockEntity(BlockPos pos, BlockState state) {
        super(ARBlockEntities.CODIFIER.get(), pos, state);
        this.inventory.addListener(container -> this.setChanged());
    }

    void serverTick(ServerLevel level) {
        BlockState state = this.getBlockState();
        if (!(state.getBlock() instanceof CodifierCoreBlock)) {
            return;
        }
        if (state.getValue(CodifierCoreBlock.OPEN)) {
            this.resetProgress();
            return;
        }
        if (!CodifierStructure.isValid(level, this.worldPosition)) {
            this.fail(state, level);
            return;
        }
        CodifierRecipe recipe = this.findRecipe(level);
        if (recipe == null || this.conflict) {
            this.fail(state, level);
            return;
        }
        if (this.progress == 0) {
            level.setBlock(this.worldPosition, state.setValue(CodifierCoreBlock.CRAFTING, true), Block.UPDATE_CLIENTS);
        }
        if (++this.progress >= recipe.time()) {
            this.finish(level, recipe);
            this.progress = 0;
            BlockState current = this.getBlockState();
            level.setBlock(this.worldPosition, current
                    .setValue(CodifierCoreBlock.CRAFTING, false)
                    .setValue(CodifierCoreBlock.OPEN, true), Block.UPDATE_CLIENTS);
        }
        this.setChanged();
    }

    private void fail(BlockState state, ServerLevel level) {
        this.resetProgress();
        if (level.getGameTime() - this.validityCheck > 20) {
            this.validityCheck = (int) level.getGameTime();
            level.setBlock(this.worldPosition, state.setValue(CodifierCoreBlock.OPEN, true)
                    .setValue(CodifierCoreBlock.CRAFTING, false), Block.UPDATE_CLIENTS);
        }
    }

    private void resetProgress() {
        if (this.progress != 0) {
            this.progress = 0;
            this.setChanged();
        }
    }

    @Nullable
    private CodifierRecipe findRecipe(ServerLevel level) {
        CodifierInput input = new CodifierInput(this.inventory.getItem(CORE), this.inventory.getItem(PAGE),
                this.reagentStacks());
        List<CodifierRecipe> matches = new ArrayList<>();
        for (RecipeHolder<CodifierRecipe> holder : level.getRecipeManager().getAllRecipesFor(ARRecipeTypes.CODIFIER.get())) {
            if (holder.value().matches(input, level)) {
                matches.add(holder.value());
            }
        }
        this.conflict = matches.size() > 1;
        return matches.isEmpty() ? null : matches.getFirst();
    }

    private void finish(ServerLevel level, CodifierRecipe recipe) {
        List<ItemStack> reagents = this.reagentStacks();
        int[] used = recipe.consumption(reagents);
        this.inventory.removeItem(CORE, 1);
        this.inventory.removeItem(PAGE, recipe.pages());
        if (used != null) {
            for (int slot = 0; slot < used.length; slot++) {
                if (used[slot] > 0) {
                    this.inventory.removeItem(REAGENT_FIRST + slot, used[slot]);
                }
            }
        }
        ItemStack result = recipe.result().copy();
        Containers.dropItemStack(level, this.worldPosition.getX() + 0.5,
                this.worldPosition.getY() + 1.1, this.worldPosition.getZ() + 0.5, result);
        this.setChanged();
    }

    boolean insert(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(ARTags.CODIFIER_CORE)) {
            if (!this.inventory.getItem(CORE).isEmpty()) {
                return false;
            }
            this.inventory.setItem(CORE, stack.copyWithCount(1));
            stack.shrink(1);
            return true;
        }
        if (stack.is(ARItems.INK_CRYSTAL_PAGE.get())) {
            return this.insertInto(PAGE, stack);
        }
        for (int slot = REAGENT_FIRST; slot < REAGENT_FIRST + REAGENT_COUNT; slot++) {
            if (this.insertInto(slot, stack)) {
                return true;
            }
        }
        return false;
    }

    private boolean insertInto(int slot, ItemStack stack) {
        ItemStack current = this.inventory.getItem(slot);
        if (current.isEmpty()) {
            this.inventory.setItem(slot, stack.copy());
            stack.setCount(0);
            return true;
        }
        if (ItemStack.isSameItemSameComponents(current, stack)
                && current.getCount() < this.inventory.getMaxStackSize(current)) {
            int moved = Math.min(stack.getCount(), this.inventory.getMaxStackSize(current) - current.getCount());
            current.grow(moved);
            stack.shrink(moved);
            return moved > 0;
        }
        return false;
    }

    void eject(ServerLevel level) {
        Containers.dropContents(level, this.worldPosition, this.inventory);
        this.inventory.clearContent();
    }

    List<ItemStack> reagentStacks() {
        List<ItemStack> stacks = new ArrayList<>(REAGENT_COUNT);
        for (int slot = 0; slot < REAGENT_COUNT; slot++) {
            stacks.add(this.inventory.getItem(REAGENT_FIRST + slot));
        }
        return stacks;
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        NonNullList<ItemStack> items = NonNullList.withSize(INVENTORY_SIZE, ItemStack.EMPTY);
        for (int slot = 0; slot < INVENTORY_SIZE; slot++) {
            items.set(slot, this.inventory.getItem(slot));
        }
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("Progress", this.progress);
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        NonNullList<ItemStack> items = NonNullList.withSize(INVENTORY_SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
        for (int slot = 0; slot < INVENTORY_SIZE; slot++) {
            this.inventory.setItem(slot, items.get(slot));
        }
        this.progress = Math.max(0, tag.getInt("Progress"));
    }
}
