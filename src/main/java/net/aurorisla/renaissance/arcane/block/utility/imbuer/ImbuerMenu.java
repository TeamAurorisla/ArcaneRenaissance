package net.aurorisla.renaissance.arcane.block.utility.imbuer;

import net.aurorisla.renaissance.arcane.registry.ARMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ImbuerMenu extends AbstractContainerMenu {
    @Nullable
    private final ImbuerBlockEntity imbuer;
    private final DataSlot progress = DataSlot.standalone();
    private final DataSlot pillars = DataSlot.standalone();

    public ImbuerMenu(int id, Inventory playerInventory) {
        this(id, playerInventory, null);
    }

    ImbuerMenu(int id, Inventory playerInventory, @Nullable ImbuerBlockEntity imbuer) {
        super(ARMenus.IMBUER.get(), id);
        this.imbuer = imbuer;
        Container inventory = imbuer == null ? new SimpleContainer(ImbuerBlockEntity.INVENTORY_SIZE) : imbuer.inventory();
        this.addSlot(new Slot(inventory, ImbuerBlockEntity.INPUT, 25, 43));
        this.addSlot(new Slot(inventory, ImbuerBlockEntity.OUTPUT, 128, 43) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(@NotNull Player player, @NotNull ItemStack stack) {
                super.onTake(player, stack);
                if (imbuer != null && player instanceof ServerPlayer serverPlayer) {
                    imbuer.awardExperience(serverPlayer.serverLevel(), serverPlayer.position());
                }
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
        this.addDataSlot(this.pillars);
    }

    @Override
    public void broadcastChanges() {
        this.refreshData();
        super.broadcastChanges();
    }

    private void refreshData() {
        if (this.imbuer != null) {
            this.progress.set(this.imbuer.displayProgress());
            this.pillars.set(this.imbuer.boundCount());
        }
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return this.imbuer == null || Container.stillValidBlockEntity(this.imbuer, player);
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = this.getSlot(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        int inventoryStart = ImbuerBlockEntity.INVENTORY_SIZE;
        boolean moved = index < inventoryStart
                ? this.moveItemStackTo(stack, inventoryStart, this.slots.size(), true)
                : this.moveItemStackTo(stack, ImbuerBlockEntity.INPUT, ImbuerBlockEntity.INPUT + 1, false);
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

    public int boundPillars() {
        return this.pillars.get();
    }

    public int efficiency() {
        return ImbuerBlockEntity.efficiencyFor(this.boundPillars());
    }
}
