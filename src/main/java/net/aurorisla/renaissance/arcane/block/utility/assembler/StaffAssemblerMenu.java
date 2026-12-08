package net.aurorisla.renaissance.arcane.block.utility.assembler;

import net.aurorisla.renaissance.arcane.item.DamagedStaffItem;
import net.aurorisla.renaissance.arcane.item.RuneItem;
import net.aurorisla.renaissance.arcane.item.StaffItem;
import net.aurorisla.renaissance.arcane.registry.ARDataComponents;
import net.aurorisla.renaissance.arcane.registry.ARItems;
import net.aurorisla.renaissance.arcane.registry.ARMenus;
import net.aurorisla.renaissance.arcane.staff.StaffMaterials;
import net.aurorisla.renaissance.arcane.staff.StaffPart;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Two modes in one menu: with no staff in the staff slot the four part slots assemble a new staff;
 * with a staff present the three rune slots socket runes into it.
 */
public final class StaffAssemblerMenu extends AbstractContainerMenu {
    private static final int PLAYER_START = StaffAssemblerBlockEntity.INVENTORY_SIZE;
    @Nullable
    private final StaffAssemblerBlockEntity assembler;
    private final Container inventory;
    private final HolderLookup.Provider registries;
    private boolean updating;

    public StaffAssemblerMenu(int id, Inventory playerInventory) {
        this(id, playerInventory, null);
    }

    StaffAssemblerMenu(int id, Inventory playerInventory, @Nullable StaffAssemblerBlockEntity assembler) {
        super(ARMenus.STAFF_ASSEMBLER.get(), id);
        this.assembler = assembler;
        this.registries = playerInventory.player.registryAccess();
        this.inventory = assembler == null ? new SimpleContainer(StaffAssemblerBlockEntity.INVENTORY_SIZE)
                : assembler.inventory();
        for (int index = 0; index < StaffAssemblerBlockEntity.PART_COUNT; index++) {
            StaffPart part = StaffPart.values()[index];
            this.addSlot(new Slot(this.inventory, index, 26, 17 + index * 18) {
                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return StaffMaterials.validFor(stack, part);
                }
            });
        }
        this.addSlot(new Slot(this.inventory, StaffAssemblerBlockEntity.STAFF, 80, 17) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return stack.getItem() instanceof StaffItem || stack.getItem() instanceof DamagedStaffItem;
            }
        });
        for (int index = 0; index < StaffAssemblerBlockEntity.RUNE_COUNT; index++) {
            this.addSlot(new Slot(this.inventory, StaffAssemblerBlockEntity.RUNE_FIRST + index, 80,
                    39 + index * 18) {
                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return stack.getItem() instanceof RuneItem;
                }
            });
        }
        this.addSlot(new Slot(this.inventory, StaffAssemblerBlockEntity.OUTPUT, 134, 44) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(@NotNull Player player, @NotNull ItemStack stack) {
                super.onTake(player, stack);
                StaffAssemblerMenu.this.consumeInputs(player);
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
        this.updateResult();
    }

    @Override
    public void slotsChanged(@NotNull Container container) {
        super.slotsChanged(container);
        this.updateResult();
    }

    private void updateResult() {
        if (this.updating) {
            return;
        }
        this.updating = true;
        try {
            ItemStack result = this.staffMode() ? this.enhancementResult() : this.assemblyResult();
            if (!ItemStack.matches(this.inventory.getItem(StaffAssemblerBlockEntity.OUTPUT), result)) {
                this.inventory.setItem(StaffAssemblerBlockEntity.OUTPUT, result);
            }
        } finally {
            this.updating = false;
        }
    }

    private boolean staffMode() {
        return !this.inventory.getItem(StaffAssemblerBlockEntity.STAFF).isEmpty();
    }

    private ItemStack assemblyResult() {
        List<ItemStack> parts = new ArrayList<>(StaffAssemblerBlockEntity.PART_COUNT);
        for (int index = 0; index < StaffAssemblerBlockEntity.PART_COUNT; index++) {
            ItemStack stack = this.inventory.getItem(index);
            if (!StaffMaterials.validFor(stack, StaffPart.values()[index])) {
                return ItemStack.EMPTY;
            }
            parts.add(stack);
        }
        return StaffItem.assemble(parts);
    }

    private ItemStack enhancementResult() {
        ItemStack staff = this.inventory.getItem(StaffAssemblerBlockEntity.STAFF);
        if (staff.getItem() instanceof DamagedStaffItem) {
            return new ItemStack(ARItems.STAFF_REMNANT.get());
        }
        if (staff.get(ARDataComponents.STAFF_RUNES.get()) != null) {
            return ItemStack.EMPTY;
        }
        List<ResourceLocation> runes = new ArrayList<>();
        for (int index = 0; index < StaffAssemblerBlockEntity.RUNE_COUNT; index++) {
            ItemStack stack = this.inventory.getItem(StaffAssemblerBlockEntity.RUNE_FIRST + index);
            if (stack.isEmpty()) {
                continue;
            }
            ResourceLocation rune = RuneItem.runeOf(stack);
            if (rune == null) {
                return ItemStack.EMPTY;
            }
            runes.add(rune);
        }
        return runes.isEmpty() ? ItemStack.EMPTY : StaffItem.enhance(staff, runes, this.registries);
    }

    private void consumeInputs(Player player) {
        this.updating = true;
        try {
            if (this.staffMode()) {
                ItemStack staff = this.inventory.getItem(StaffAssemblerBlockEntity.STAFF);
                if (staff.getItem() instanceof DamagedStaffItem) {
                    this.dismantle(player, staff);
                }
                this.inventory.removeItem(StaffAssemblerBlockEntity.STAFF, 1);
                for (int index = 0; index < StaffAssemblerBlockEntity.RUNE_COUNT; index++) {
                    this.inventory.removeItem(StaffAssemblerBlockEntity.RUNE_FIRST + index, 1);
                }
            } else {
                for (int index = 0; index < StaffAssemblerBlockEntity.PART_COUNT; index++) {
                    this.inventory.removeItem(index, 1);
                }
            }
        } finally {
            this.updating = false;
        }
        this.updateResult();
    }

    /**
     * Dismantles a damaged staff: returns one shaft material, grants the tier experience and leaves
     * the souvenir to the output slot. The runes are stored as ids, so they cannot come back as items.
     */
    private void dismantle(Player player, ItemStack staff) {
        ItemStack shaft = DamagedStaffItem.recoveredShaft(staff);
        if (!shaft.isEmpty()) {
            if (!player.getInventory().add(shaft)) {
                player.drop(shaft, false);
            }
        }
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.giveExperiencePoints(DamagedStaffItem.dismantleExperience(staff, serverPlayer.getRandom()));
        }
    }

    /**
     * True while a damaged staff sits in the staff slot, so the screen can label the dismantle mode.
     */
    public boolean dismantling() {
        return this.inventory.getItem(StaffAssemblerBlockEntity.STAFF).getItem() instanceof DamagedStaffItem;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return this.assembler == null || Container.stillValidBlockEntity(this.assembler, player);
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
        } else if (stack.getItem() instanceof StaffItem || stack.getItem() instanceof DamagedStaffItem) {
            moved = this.moveItemStackTo(stack, StaffAssemblerBlockEntity.STAFF,
                    StaffAssemblerBlockEntity.STAFF + 1, false);
        } else if (stack.getItem() instanceof RuneItem) {
            moved = this.moveItemStackTo(stack, StaffAssemblerBlockEntity.RUNE_FIRST,
                    StaffAssemblerBlockEntity.RUNE_FIRST + StaffAssemblerBlockEntity.RUNE_COUNT, false);
        } else {
            moved = false;
            for (int part = 0; part < StaffAssemblerBlockEntity.PART_COUNT && !moved; part++) {
                if (StaffMaterials.validFor(stack, StaffPart.values()[part])) {
                    moved = this.moveItemStackTo(stack, part, part + 1, false);
                }
            }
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
}
