package net.aurorisla.renaissance.arcane.block.utility.assembler;

import net.aurorisla.renaissance.arcane.registry.ARBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;

/**
 * Holds the four part slots and the preview slot used by the staff assembler.
 */
public final class StaffAssemblerBlockEntity extends BlockEntity implements MenuProvider {
    public static final int PART_COUNT = 4;
    public static final int STAFF = 4;
    public static final int RUNE_FIRST = 5;
    public static final int RUNE_COUNT = 3;
    public static final int OUTPUT = 8;
    public static final int INVENTORY_SIZE = 9;

    private final SimpleContainer inventory = new SimpleContainer(INVENTORY_SIZE);

    public StaffAssemblerBlockEntity(BlockPos pos, BlockState state) {
        super(ARBlockEntities.STAFF_ASSEMBLER.get(), pos, state);
        this.inventory.addListener(container -> this.setChanged());
    }

    Container inventory() {
        return this.inventory;
    }

    void dropContents(ServerLevel level) {
        Containers.dropContents(level, this.worldPosition, this.inventory);
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("container.arcane_renaissance.staff_assembler");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new StaffAssemblerMenu(id, playerInventory, this);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        NonNullList<ItemStack> items = NonNullList.withSize(INVENTORY_SIZE, ItemStack.EMPTY);
        for (int slot = 0; slot < INVENTORY_SIZE; slot++) {
            items.set(slot, this.inventory.getItem(slot));
        }
        ContainerHelper.saveAllItems(tag, items, registries);
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        NonNullList<ItemStack> items = NonNullList.withSize(INVENTORY_SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
        for (int slot = 0; slot < INVENTORY_SIZE; slot++) {
            this.inventory.setItem(slot, items.get(slot));
        }
    }
}
