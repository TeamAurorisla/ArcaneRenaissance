package net.aurorisla.renaissance.arcane.block.utility.concentrator;

import net.aurorisla.renaissance.arcane.registry.ARBlockEntities;
import net.aurorisla.renaissance.arcane.registry.ARRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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

import java.util.List;

/**
 * Concentrator in its automatic mode: lava drives the cycle, the four role slots feed one recipe and
 * the product lands in the output slot. The manual rhythm mode is not implemented yet.
 */
public final class ConcentratorBlockEntity extends BlockEntity implements MenuProvider {
    public static final int CORE = 0;
    public static final int GUIDE = 1;
    public static final int STABILIZER = 2;
    public static final int ACTIVATOR = 3;
    public static final int OUTPUT = 4;
    public static final int FUEL = 5;
    public static final int INVENTORY_SIZE = 6;
    public static final int FUEL_CAPACITY = 4000;
    public static final int FUEL_PER_CYCLE = 5;
    public static final int FUEL_CYCLE_TICKS = 40;

    private final SimpleContainer inventory = new SimpleContainer(INVENTORY_SIZE);
    private int lavaMb;
    private int progress;
    private int fuelTicks;

    public ConcentratorBlockEntity(BlockPos pos, BlockState state) {
        super(ARBlockEntities.CONCENTRATOR.get(), pos, state);
        this.inventory.addListener(container -> this.setChanged());
    }

    void serverTick(ServerLevel level) {
        boolean changed = this.fillFuel();
        ConcentratorRecipe recipe = this.findRecipe(level);
        if (recipe == null) {
            if (this.progress != 0) {
                this.progress = 0;
                changed = true;
            }
            this.fuelTicks = 0;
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
    private ConcentratorRecipe findRecipe(ServerLevel level) {
        for (int slot = CORE; slot <= ACTIVATOR; slot++) {
            if (this.inventory.getItem(slot).isEmpty()) {
                return null;
            }
        }
        ConcentratorRecipe.Input input = this.input();
        List<RecipeHolder<ConcentratorRecipe>> matches = level.getRecipeManager()
                .getAllRecipesFor(ARRecipeTypes.CONCENTRATOR.get());
        for (RecipeHolder<ConcentratorRecipe> holder : matches) {
            if (holder.value().matches(input, level)) {
                return holder.value();
            }
        }
        return null;
    }

    private ConcentratorRecipe.Input input() {
        return new ConcentratorRecipe.Input(this.inventory.getItem(CORE), this.inventory.getItem(GUIDE),
                this.inventory.getItem(STABILIZER), this.inventory.getItem(ACTIVATOR));
    }

    private void craft(ConcentratorRecipe recipe) {
        for (int slot = CORE; slot <= ACTIVATOR; slot++) {
            this.inventory.removeItem(slot, 1);
        }
        ItemStack result = recipe.result().copy();
        ItemStack output = this.inventory.getItem(OUTPUT);
        if (output.isEmpty()) {
            this.inventory.setItem(OUTPUT, result);
        } else {
            output.grow(result.getCount());
        }
    }

    private boolean canOutput(ItemStack result) {
        ItemStack output = this.inventory.getItem(OUTPUT);
        return output.isEmpty() || (ItemStack.isSameItemSameComponents(output, result)
                && output.getCount() + result.getCount() <= this.inventory.getMaxStackSize(output));
    }

    private void setActive(boolean active) {
        if (this.level == null) {
            return;
        }
        BlockState state = this.getBlockState();
        if (state.getValue(ConcentratorBlock.ACTIVE) != active) {
            this.level.setBlock(this.worldPosition, state.setValue(ConcentratorBlock.ACTIVE, active),
                    Block.UPDATE_CLIENTS);
        }
    }

    Container inventory() {
        return this.inventory;
    }

    int displayProgress() {
        ConcentratorRecipe recipe = this.level instanceof ServerLevel server ? this.findRecipe(server) : null;
        int total = recipe == null ? 200 : recipe.time();
        return (int) Math.min(1000L, (long) this.progress * 1000L / total);
    }

    int lavaMb() {
        return this.lavaMb;
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("container.arcane_renaissance.concentrator");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new ConcentratorMenu(id, playerInventory, this);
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
    }
}
