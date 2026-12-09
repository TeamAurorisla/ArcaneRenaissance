package net.aurorisla.renaissance.arcane.block.utility.inscriber;

import net.aurorisla.renaissance.arcane.item.InscriberMoldItem;
import net.aurorisla.renaissance.arcane.registry.ARBlockEntities;
import net.aurorisla.renaissance.arcane.registry.ARRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Inscriber: one mold, three consumable slots, the engraved item, a lava tank and one output.
 * Recipes match loosely on consumables; several matches put the machine into a conflict state.
 */
public final class InscriberBlockEntity extends BlockEntity implements MenuProvider {
    public static final int MOLD = 0;
    public static final int CONSUMABLE_FIRST = 1;
    public static final int CONSUMABLE_COUNT = 3;
    public static final int ENGRAVED = 4;
    public static final int FUEL = 5;
    public static final int OUTPUT = 6;
    public static final int INVENTORY_SIZE = 7;
    public static final int FUEL_CAPACITY = 4000;
    public static final int FUEL_PER_CYCLE = 5;
    public static final int FUEL_CYCLE_TICKS = 60;

    private final SimpleContainer inventory = new SimpleContainer(INVENTORY_SIZE);
    private int lavaMb;
    private int progress;
    private int requiredTime;
    private int fuelTicks;
    private boolean conflict;
    @Nullable
    private ResourceLocation workingRecipe;

    public InscriberBlockEntity(BlockPos pos, BlockState state) {
        super(ARBlockEntities.INSCRIBER.get(), pos, state);
        this.inventory.addListener(container -> this.setChanged());
    }

    void serverTick(ServerLevel level) {
        boolean changed = this.fillFuel();
        InscriberRecipe recipe = this.findRecipe(level);
        if (recipe == null) {
            if (this.progress != 0) {
                this.progress = 0;
                changed = true;
            }
            this.fuelTicks = 0;
            this.workingRecipe = null;
            this.setActive(false);
            if (changed) {
                this.setChanged();
            }
            return;
        }
        if (!this.canOutput(recipe.result()) || this.lavaMb < FUEL_PER_CYCLE) {
            this.setActive(false);
            if (changed) {
                this.setChanged();
            }
            return;
        }

        this.setActive(true);
        if (++this.fuelTicks >= FUEL_CYCLE_TICKS) {
            this.fuelTicks = 0;
            this.lavaMb -= FUEL_PER_CYCLE;
            changed = true;
        }
        if (++this.progress >= recipe.time()) {
            this.craft(recipe);
            this.progress = 0;
            changed = true;
        }
        if (changed) {
            this.setChanged();
        }
    }

    private boolean fillFuel() {
        if (this.lavaMb >= FUEL_CAPACITY) {
            return false;
        }
        ItemStack fuel = this.inventory.getItem(FUEL);
        if (!fuel.is(Items.LAVA_BUCKET)) {
            return false;
        }
        this.lavaMb = Math.min(FUEL_CAPACITY, this.lavaMb + 1000);
        this.inventory.setItem(FUEL, new ItemStack(Items.BUCKET));
        return true;
    }

    @Nullable
    private InscriberRecipe findRecipe(ServerLevel level) {
        this.conflict = false;
        ItemStack mold = this.inventory.getItem(MOLD);
        if (mold.isEmpty() || !(mold.getItem() instanceof InscriberMoldItem) || InscriberMoldItem.usesLeft(mold) <= 0) {
            return null;
        }
        ResourceLocation pattern = InscriberMoldItem.patternOf(mold);
        if (pattern == null || this.inventory.getItem(ENGRAVED).isEmpty()) {
            return null;
        }
        InscriberInput input = new InscriberInput(pattern, this.inventory.getItem(ENGRAVED), this.consumableStacks());
        List<RecipeHolder<InscriberRecipe>> matching = new ArrayList<>();
        for (RecipeHolder<InscriberRecipe> holder : level.getRecipeManager().getAllRecipesFor(ARRecipeTypes.INSCRIBER.get())) {
            if (holder.value().matches(input, level)) {
                matching.add(holder);
            }
        }
        if (matching.size() > 1) {
            this.conflict = true;
            return null;
        }
        if (matching.isEmpty()) {
            return null;
        }
        ResourceLocation id = matching.getFirst().id();
        if (!id.equals(this.workingRecipe)) {
            this.workingRecipe = id;
            this.progress = 0;
        }
        this.requiredTime = matching.getFirst().value().time();
        return matching.getFirst().value();
    }

    private void craft(InscriberRecipe recipe) {
        int[] used = recipe.consumption(this.consumableStacks());
        if (used == null) {
            return;
        }
        this.inventory.removeItem(ENGRAVED, 1);
        for (int slot = 0; slot < used.length; slot++) {
            if (used[slot] > 0) {
                this.inventory.removeItem(CONSUMABLE_FIRST + slot, used[slot]);
            }
        }
        ItemStack result = recipe.result().copy();
        ItemStack output = this.inventory.getItem(OUTPUT);
        if (output.isEmpty()) {
            this.inventory.setItem(OUTPUT, result);
        } else {
            output.grow(result.getCount());
        }
        this.inventory.setItem(MOLD, InscriberMoldItem.wear(this.inventory.getItem(MOLD)));
    }

    private boolean canOutput(ItemStack result) {
        ItemStack output = this.inventory.getItem(OUTPUT);
        return output.isEmpty() || (ItemStack.isSameItemSameComponents(output, result)
                && output.getCount() + result.getCount() <= this.inventory.getMaxStackSize(output));
    }

    private List<ItemStack> consumableStacks() {
        List<ItemStack> stacks = new ArrayList<>(CONSUMABLE_COUNT);
        for (int slot = 0; slot < CONSUMABLE_COUNT; slot++) {
            stacks.add(this.inventory.getItem(CONSUMABLE_FIRST + slot));
        }
        return stacks;
    }

    private void setActive(boolean active) {
        BlockState state = this.getBlockState();
        if (this.level != null && state.getValue(InscriberBlock.ACTIVE) != active) {
            this.level.setBlock(this.worldPosition, state.setValue(InscriberBlock.ACTIVE, active), Block.UPDATE_CLIENTS);
        }
    }

    Container inventory() {
        return this.inventory;
    }

    int displayProgress() {
        return this.requiredTime <= 0 ? 0 : (int) Math.min(1000L, (long) this.progress * 1000L / this.requiredTime);
    }

    int lavaMb() {
        return this.lavaMb;
    }

    boolean hasConflict() {
        return this.conflict;
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("container.arcane_renaissance.inscriber");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new InscriberMenu(id, playerInventory, this);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        NonNullList<ItemStack> items = NonNullList.withSize(INVENTORY_SIZE, ItemStack.EMPTY);
        for (int slot = 0; slot < INVENTORY_SIZE; slot++) {
            items.set(slot, this.inventory.getItem(slot));
        }
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("LavaMb", this.lavaMb);
        tag.putInt("Progress", this.progress);
        tag.putInt("FuelTicks", this.fuelTicks);
        if (this.workingRecipe != null) {
            tag.putString("Recipe", this.workingRecipe.toString());
        }
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        NonNullList<ItemStack> items = NonNullList.withSize(INVENTORY_SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
        for (int slot = 0; slot < INVENTORY_SIZE; slot++) {
            this.inventory.setItem(slot, items.get(slot));
        }
        this.lavaMb = Math.clamp(tag.getInt("LavaMb"), 0, FUEL_CAPACITY);
        this.progress = Math.max(0, tag.getInt("Progress"));
        this.fuelTicks = Math.clamp(tag.getInt("FuelTicks"), 0, FUEL_CYCLE_TICKS);
        this.workingRecipe = tag.contains("Recipe") ? ResourceLocation.tryParse(tag.getString("Recipe")) : null;
    }
}
