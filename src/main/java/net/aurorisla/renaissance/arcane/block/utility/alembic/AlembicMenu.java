package net.aurorisla.renaissance.arcane.block.utility.alembic;

import net.aurorisla.renaissance.arcane.network.AlembicViewPayload;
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
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class AlembicMenu extends AbstractContainerMenu {
    public static final int TOGGLE_VALVE = 0;
    public static final int RETRIEVE_DRY_MATERIALS = 1;
    public static final int TRANSFER_SOLVENT = 2;
    private static final int INPUT = 0;
    private static final int PLAYER_INVENTORY_START = 3;

    @Nullable
    private final AlembicBlockEntity alembic;
    private final Player viewer;
    private final DataSlot progress = DataSlot.standalone();
    private final DataSlot status = DataSlot.standalone();
    private View view = new View(FluidStack.EMPTY, List.of(), List.of());
    private long lastVersion = -1;
    private long nextViewCheck;

    public AlembicMenu(int id, Inventory inventory) {
        this(id, inventory, null);
    }

    AlembicMenu(int id, Inventory inventory, @Nullable AlembicBlockEntity alembic) {
        super(ARMenus.ALEMBIC.get(), id);
        this.alembic = alembic;
        this.viewer = inventory.player;

        Container input = alembic == null ? new SimpleContainer(1) : alembic.inputSlot();
        this.addSlot(new Slot(input, 0, 15, 29) {
            @Override
            public int getMaxStackSize(@NotNull ItemStack stack) {
                return AlembicBlockEntity.containsSolvent(stack) ? 1 : super.getMaxStackSize(stack);
            }
        });
        Container output = alembic == null ? new SimpleContainer(2) : alembic.outputs();
        for (int slot = 0; slot < 2; slot++) {
            this.addSlot(new Slot(output, slot, 111 + slot * 18, 66) {
                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return false;
                }

                @Override
                public void onTake(@NotNull Player player, @NotNull ItemStack stack) {
                    super.onTake(player, stack);
                    if (alembic != null && player instanceof ServerPlayer serverPlayer) {
                        alembic.awardExperience(serverPlayer.serverLevel(), serverPlayer.position());
                    }
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, 113 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 171));
        }
        this.addDataSlot(this.progress);
        this.addDataSlot(this.status);
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return this.alembic == null || this.alembic.stillValid(player);
    }

    @Override
    public boolean clickMenuButton(@NotNull Player player, int button) {
        if (this.alembic == null || !this.stillValid(player)) {
            return false;
        }
        return switch (button) {
            case TOGGLE_VALVE -> this.alembic.toggleValve();
            case RETRIEVE_DRY_MATERIALS -> this.getCarried().isEmpty() && this.alembic.retrieveFromDryTank(player);
            case TRANSFER_SOLVENT -> {
                FluidActionResult transfer = this.alembic.transferSolvent(player, this.getCarried());
                if (transfer.isSuccess()) {
                    this.setCarried(transfer.getResult());
                }
                yield transfer.isSuccess();
            }
            default -> false;
        };
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        if (!this.stillValid(player) || index < INPUT || index >= this.slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = this.getSlot(index);
        ItemStack stack = slot.getItem();
        if (stack.isEmpty() || !slot.mayPickup(player)) {
            return ItemStack.EMPTY;
        }
        ItemStack original = stack.copy();
        boolean moved = index >= PLAYER_INVENTORY_START
                ? this.moveItemStackTo(stack, INPUT, INPUT + 1, false)
                : this.moveItemStackTo(stack, PLAYER_INVENTORY_START, this.slots.size(), true);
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

    @Override
    public void broadcastChanges() {
        if (this.alembic != null && this.viewer instanceof ServerPlayer player) {
            this.progress.set(this.alembic.displayProgress());
            this.status.set(this.alembic.status().ordinal());
            long version = this.alembic.viewVersion();
            long time = player.level().getGameTime();
            if (version != this.lastVersion || time >= this.nextViewCheck) {
                View current = this.alembic.view();
                if (this.lastVersion < 0 || !this.view.matches(current)) {
                    this.view = current;
                    PacketDistributor.sendToPlayer(player, new AlembicViewPayload(this.containerId, current));
                }
                this.lastVersion = version;
                this.nextViewCheck = time + 20;
            }
        }
        super.broadcastChanges();
    }

    public void updateView(View view) {
        this.view = view;
    }

    public View view() {
        return this.view;
    }

    public float progress() {
        return this.progress.get() / 1000.0F;
    }

    public AlembicBlockEntity.Status status() {
        return AlembicBlockEntity.Status.byId(this.status.get());
    }

    public record View(FluidStack solvent, List<ItemStack> materials, List<ItemStack> results) {
        boolean matches(View other) {
            return FluidStack.matches(this.solvent, other.solvent)
                    && ItemStack.listMatches(this.materials, other.materials)
                    && ItemStack.listMatches(this.results, other.results);
        }
    }
}
