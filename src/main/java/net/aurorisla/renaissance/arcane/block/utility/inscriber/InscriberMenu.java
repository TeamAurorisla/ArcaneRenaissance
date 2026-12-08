package net.aurorisla.renaissance.arcane.block.utility.inscriber;

import net.aurorisla.renaissance.arcane.item.InscriberMoldItem;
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

public final class InscriberMenu extends AbstractContainerMenu {
    private static final int PLAYER_START = InscriberBlockEntity.INVENTORY_SIZE;
    @Nullable
    private final InscriberBlockEntity inscriber;
    private final DataSlot progress = DataSlot.standalone();
    private final DataSlot lava = DataSlot.standalone();
    private final DataSlot conflict = DataSlot.standalone();

    public InscriberMenu(int id, Inventory playerInventory) {
        this(id, playerInventory, null);
    }

    InscriberMenu(int id, Inventory playerInventory, @Nullable InscriberBlockEntity inscriber) {
        super(ARMenus.INSCRIBER.get(), id);
        this.inscriber = inscriber;
        Container inventory = inscriber == null ? new SimpleContainer(InscriberBlockEntity.INVENTORY_SIZE)
                : inscriber.inventory();
        this.addSlot(new Slot(inventory, InscriberBlockEntity.MOLD, 26, 24) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getItem() instanceof InscriberMoldItem;
            }
        });
        for (int index = 0; index < InscriberBlockEntity.CONSUMABLE_COUNT; index++) {
            this.addSlot(new Slot(inventory, InscriberBlockEntity.CONSUMABLE_FIRST + index, 62 + index * 18, 24));
        }
        this.addSlot(new Slot(inventory, InscriberBlockEntity.ENGRAVED, 62, 52));
        this.addSlot(new Slot(inventory, InscriberBlockEntity.FUEL, 134, 24) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.is(Items.LAVA_BUCKET) && stack.getCount() == 1;
            }
        });
        this.addSlot(new Slot(inventory, InscriberBlockEntity.OUTPUT, 134, 52) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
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
        this.addDataSlot(this.conflict);
    }

    @Override
    public void broadcastChanges() {
        this.refreshData();
        super.broadcastChanges();
    }

    private void refreshData() {
        if (this.inscriber != null) {
            this.progress.set(this.inscriber.displayProgress());
            this.lava.set(this.inscriber.lavaMb());
            this.conflict.set(this.inscriber.hasConflict() ? 1 : 0);
        }
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return this.inscriber == null || Container.stillValidBlockEntity(this.inscriber, player);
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
        } else if (stack.getItem() instanceof InscriberMoldItem) {
            moved = this.moveItemStackTo(stack, InscriberBlockEntity.MOLD, InscriberBlockEntity.MOLD + 1, false);
        } else if (stack.is(Items.LAVA_BUCKET)) {
            moved = this.moveItemStackTo(stack, InscriberBlockEntity.FUEL, InscriberBlockEntity.FUEL + 1, false);
        } else {
            moved = this.moveItemStackTo(stack, InscriberBlockEntity.CONSUMABLE_FIRST,
                    InscriberBlockEntity.CONSUMABLE_FIRST + InscriberBlockEntity.CONSUMABLE_COUNT, false)
                    || this.moveItemStackTo(stack, InscriberBlockEntity.ENGRAVED,
                    InscriberBlockEntity.ENGRAVED + 1, false);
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

    public boolean conflict() {
        return this.conflict.get() != 0;
    }

    public int fuelCapacity() {
        return InscriberBlockEntity.FUEL_CAPACITY;
    }
}
