package net.aurorisla.renaissance.arcane.block.utility.kiln;

import net.aurorisla.renaissance.arcane.item.KilnPluginItem;
import net.aurorisla.renaissance.arcane.registry.ARMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

public final class KilnMenu extends AbstractContainerMenu {
    private final Container kiln;
    private final ContainerData data;
    private boolean pluginSlotsVisible = true;

    public KilnMenu(int id, Inventory playerInventory) {
        this(id, playerInventory, new SimpleContainer(KilnBlockEntity.SIZE), new SimpleContainerData(KilnBlockEntity.DATA_SIZE));
        this.pluginSlotsVisible = false;
    }

    KilnMenu(int id, Inventory playerInventory, Container kiln, ContainerData data) {
        super(ARMenus.KILN.get(), id);
        checkContainerSize(kiln, KilnBlockEntity.SIZE);
        checkContainerDataCount(data, KilnBlockEntity.DATA_SIZE);
        this.kiln = kiln;
        this.data = data;

        for (int index = 0; index < KilnBlockEntity.INPUTS; index++) {
            this.addSlot(new Slot(kiln, index, 25 + (index % 2) * 18, 20 + (index / 2) * 18) {
                @Override
                public boolean isActive() {
                    return this.getContainerSlot() < KilnBlockEntity.BASIC_INPUTS || KilnMenu.this.hasCrucible();
                }

                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return this.isActive() && !(stack.getItem() instanceof KilnPluginItem);
                }

                @Override
                public boolean mayPickup(@NotNull Player player) {
                    return this.isActive();
                }
            });
        }
        this.addSlot(new Slot(kiln, KilnBlockEntity.FUEL, 34, 75) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return KilnBlockEntity.fuelTime(stack) > 0 || stack.is(Items.BUCKET);
            }

            @Override
            public int getMaxStackSize(@NotNull ItemStack stack) {
                return stack.is(Items.BUCKET) ? 1 : super.getMaxStackSize(stack);
            }
        });
        for (int index = 0; index < 2; index++) {
            this.addSlot(new Slot(kiln, KilnBlockEntity.OUTPUT + index, 117 + index * 18, 30) {
                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return false;
                }

                @Override
                public void onTake(@NotNull Player player, @NotNull ItemStack stack) {
                    super.onTake(player, stack);
                    if (player instanceof ServerPlayer serverPlayer && this.container instanceof KilnBlockEntity kilnEntity) {
                        kilnEntity.awardExperience(serverPlayer.serverLevel(), player.position());
                    }
                }
            });
        }
        for (int index = 0; index < 4; index++) {
            this.addSlot(new Slot(kiln, KilnBlockEntity.PLUGINS + index, 181, 31 + index * 18) {
                @Override
                public boolean isActive() {
                    return KilnMenu.this.pluginSlotsVisible;
                }

                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return KilnBlockEntity.canInstallPlugin(KilnMenu.this.kiln, stack, this.getContainerSlot());
                }

                @Override
                public boolean mayPickup(@NotNull Player player) {
                    return KilnBlockEntity.canRemovePlugin(KilnMenu.this.kiln, this.getContainerSlot());
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(playerInventory, row * 9 + column + 9, 8 + column * 18, 113 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(playerInventory, column, 8 + column * 18, 171));
        }
        this.addDataSlots(data);
    }

    public boolean hasCrucible() {
        return KilnBlockEntity.hasPlugin(this.kiln, KilnPlugin.CRUCIBLE);
    }

    public boolean arePluginSlotsVisible() {
        return this.pluginSlotsVisible;
    }

    public void togglePluginSlots() {
        this.pluginSlotsVisible = !this.pluginSlotsVisible;
    }

    public float burnProgress() {
        return this.fraction(0, 1);
    }

    public float cookProgress() {
        return this.fraction(2, 3);
    }

    public boolean isOutputFull() {
        return this.data.get(4) == KilnBlockEntity.OUTPUT_FULL;
    }

    private float fraction(int value, int max) {
        return this.data.get(max) <= 0 ? 0 : Mth.clamp((float) this.data.get(value) / this.data.get(max), 0, 1);
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return this.kiln.stillValid(player);
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.isActive() || !slot.hasItem() || !slot.mayPickup(player)) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < KilnBlockEntity.SIZE) {
            if (!this.moveItemStackTo(stack, KilnBlockEntity.SIZE, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.getItem() instanceof KilnPluginItem) {
            if (!this.moveItemStackTo(stack, KilnBlockEntity.PLUGINS, KilnBlockEntity.SIZE, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.getSlot(KilnBlockEntity.FUEL).mayPlace(stack)
                || !this.moveItemStackTo(stack, KilnBlockEntity.FUEL, KilnBlockEntity.FUEL + 1, false)) {
            int inputEnd = this.hasCrucible() ? KilnBlockEntity.INPUTS : KilnBlockEntity.BASIC_INPUTS;
            if (!this.moveItemStackTo(stack, 0, inputEnd, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY, original);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }
}
