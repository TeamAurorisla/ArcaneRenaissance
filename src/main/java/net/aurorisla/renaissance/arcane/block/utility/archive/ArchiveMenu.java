package net.aurorisla.renaissance.arcane.block.utility.archive;

import net.aurorisla.renaissance.arcane.registry.ARMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Empty container for the archive screen; the spellbook data lives on the player.
 */
public final class ArchiveMenu extends AbstractContainerMenu {
    private final BlockPos pos;

    public ArchiveMenu(int id, Inventory playerInventory) {
        this(id, playerInventory, BlockPos.ZERO);
    }

    public ArchiveMenu(int id, Inventory playerInventory, BlockPos pos) {
        super(ARMenus.ARCHIVE.get(), id);
        this.pos = pos;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return player.distanceToSqr(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) <= 64.0;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        return ItemStack.EMPTY;
    }
}
