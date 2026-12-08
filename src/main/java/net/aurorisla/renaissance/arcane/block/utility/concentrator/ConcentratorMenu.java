package net.aurorisla.renaissance.arcane.block.utility.concentrator;

import net.aurorisla.renaissance.arcane.registry.ARMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Concentrator menu: four role slots around the inner circle, the output, the lava fuel slot and the
 * synced progress and fuel values.
 */
public final class ConcentratorMenu extends AbstractContainerMenu {
    private static final int PLAYER_START = ConcentratorBlockEntity.INVENTORY_SIZE;
    @Nullable
    private final ConcentratorBlockEntity concentrator;
    private final DataSlot progress = DataSlot.standalone();
    private final DataSlot lava = DataSlot.standalone();

    public ConcentratorMenu(int id, Inventory playerInventory) {
        this(id, playerInventory, null);
    }

    ConcentratorMenu(int id, Inventory playerInventory, @Nullable ConcentratorBlockEntity concentrator) {
        super(ARMenus.CONCENTRATOR.get(), id);
        this.concentrator = concentrator;
        Container inventory = concentrator == null ? new SimpleContainer(ConcentratorBlockEntity.INVENTORY_SIZE)
                : concentrator.inventory();
        this.addSlot(new Slot(inventory, ConcentratorBlockEntity.CORE, 80, 35));
        this.addSlot(new Slot(inventory, ConcentratorBlockEntity.GUIDE, 80, 17));
        this.addSlot(new Slot(inventory, ConcentratorBlockEntity.STABILIZER, 62, 35));
        this.addSlot(new Slot(inventory, ConcentratorBlockEntity.ACTIVATOR, 98, 35));
        this.addSlot(new Slot(inventory, ConcentratorBlockEntity.OUTPUT, 152, 35) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
            }
        });
        this.addSlot(new Slot(inventory, ConcentratorBlockEntity.FUEL, 134, 35) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.is(Items.LAVA_BUCKET) && stack.getCount() == 1;
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(playerInventory, 9 + row * 9 + column, 8 + column * 18, 113 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(playerInventory, column, 8 + column * 18, 171));
        }
        this.refreshData();
        this.addDataSlot(this.progress);
        this.addDataSlot(this.lava);
    }

    @Override
    public void broadcastChanges() {
        this.refreshData();
        super.broadcastChanges();
    }

    private void refreshData() {
        if (this.concentrator != null) {
            this.progress.set(this.concentrator.displayProgress());
            this.lava.set(this.concentrator.lavaMb());
        }
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return this.concentrator == null || Container.stillValidBlockEntity(this.concentrator, player);
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = this.getSlot(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved;
        if (index < PLAYER_START) {
            moved = this.moveItemStackTo(stack, PLAYER_START, this.slots.size(), true);
        } else if (stack.is(Items.LAVA_BUCKET)) {
            moved = this.moveItemStackTo(stack, ConcentratorBlockEntity.FUEL, ConcentratorBlockEntity.FUEL + 1,
                    false);
        } else {
            moved = this.moveItemStackTo(stack, ConcentratorBlockEntity.CORE, ConcentratorBlockEntity.ACTIVATOR + 1,
                    false);
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY, original);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, stack);
        return original;
    }

    public float progress() {
        return this.progress.get() / 1000.0F;
    }

    public int lavaMb() {
        return this.lava.get();
    }

    public int fuelCapacity() {
        return ConcentratorBlockEntity.FUEL_CAPACITY;
    }
}
