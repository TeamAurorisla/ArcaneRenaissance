package net.aurorisla.renaissance.arcane.block.utility.alembic;

import net.aurorisla.renaissance.arcane.ArcaneRenaissance;
import net.aurorisla.renaissance.arcane.block.utility.WorkshopExperience;
import net.aurorisla.renaissance.arcane.registry.ARBlockEntities;
import net.aurorisla.renaissance.arcane.registry.ARDataMaps;
import net.aurorisla.renaissance.arcane.registry.ARRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.PlayerMainInvWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class AlembicBlockEntity extends BlockEntity implements MenuProvider {
    public static final int INPUT_CAPACITY = 64;
    public static final int SOLVENT_CAPACITY = 2_000;
    private static final int BOTTLE_VOLUME = 250;
    private static final PotionContents WATER_BOTTLE_CONTENTS = new PotionContents(Potions.WATER);
    private static final int TICKS_PER_DRAIN = 40;
    private static final int DRAIN_AMOUNT = 10;
    private static final int RECOVERY_TICKS = 40;
    private static final TagKey<Item> MATERIALS = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(ArcaneRenaissance.MOD_ID, "alembic_inputs"));

    private final List<ItemStack> materials = new ArrayList<>();
    private final WorkshopExperience experience = new WorkshopExperience();
    private final SimpleContainer inputSlot = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            AlembicBlockEntity.this.setChanged();
        }
    };
    private final SimpleContainer outputs = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            AlembicBlockEntity.this.setChanged();
        }
    };
    private final FluidTank tank = new FluidTank(SOLVENT_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            AlembicBlockEntity.this.viewVersion++;
            AlembicBlockEntity.this.setChanged();
        }
    };

    private Status status = Status.IDLE;
    @Nullable
    private ResourceLocation recipeId;
    @Nullable
    private Batch batch;
    private int progress;
    private int duration;
    private int solventTicks;
    private long viewVersion;
    private long recoveryCheckedVersion = -1;

    public AlembicBlockEntity(BlockPos pos, BlockState state) {
        super(ARBlockEntities.ALEMBIC.get(), pos, state);
    }

    FluidActionResult transferSolvent(Player player, ItemStack container) {
        if (containsSolvent(container)) {
            return this.pourSolvent(player, container);
        }
        if (container.is(Items.GLASS_BOTTLE)) {
            FluidStack water = new FluidStack(Fluids.WATER, BOTTLE_VOLUME);
            if (this.tank.drain(water, FluidAction.SIMULATE).getAmount() != BOTTLE_VOLUME) {
                return FluidActionResult.FAILURE;
            }
            ItemStack bottle = new ItemStack(Items.POTION);
            bottle.set(DataComponents.POTION_CONTENTS, WATER_BOTTLE_CONTENTS);
            this.tank.drain(water, FluidAction.EXECUTE);
            return new FluidActionResult(ItemUtils.createFilledResult(container.copy(), player, bottle));
        }
        if (container.isEmpty()) {
            return FluidActionResult.FAILURE;
        }
        PlayerMainInvWrapper inventory = new PlayerMainInvWrapper(player.getInventory());
        return FluidUtil.tryFillContainerAndStow(container, this.tank, inventory, Integer.MAX_VALUE, player, true);
    }

    private FluidActionResult pourSolvent(@Nullable Player player, ItemStack container) {
        if (isWaterBottle(container)) {
            int filled = this.tank.fill(new FluidStack(Fluids.WATER, BOTTLE_VOLUME), FluidAction.EXECUTE);
            return filled == 0 ? FluidActionResult.FAILURE
                    : replacePouredContainer(player, container, new ItemStack(Items.GLASS_BOTTLE));
        }
        IFluidHandlerItem handler = FluidUtil.getFluidHandler(container.copyWithCount(1)).orElse(null);
        if (handler == null) {
            return FluidActionResult.FAILURE;
        }
        FluidStack available = handler.drain(Integer.MAX_VALUE, FluidAction.SIMULATE);
        int room = this.tank.fill(available, FluidAction.SIMULATE);
        if (room == 0) {
            return FluidActionResult.FAILURE;
        }

        FluidStack request = available.copyWithAmount(room);
        if (room < available.getAmount() && handler.drain(request, FluidAction.SIMULATE).isEmpty()) {
            // Fixed-volume containers empty as a unit. Only the amount that fits is stored.
            request = available;
        }
        FluidStack drained = handler.drain(request, FluidAction.EXECUTE);
        if (drained.isEmpty() || this.tank.fill(drained, FluidAction.EXECUTE) == 0) {
            return FluidActionResult.FAILURE;
        }
        if (player != null) {
            SoundEvent sound = drained.getFluidType().getSound(drained, SoundActions.BUCKET_EMPTY);
            if (sound != null) {
                player.level().playSound(null, player.getX(), player.getY() + 0.5, player.getZ(), sound, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            if (player.hasInfiniteMaterials()) {
                return new FluidActionResult(container);
            }
        }
        return replacePouredContainer(player, container, handler.getContainer());
    }

    private static FluidActionResult replacePouredContainer(@Nullable Player player, ItemStack source, ItemStack result) {
        return new FluidActionResult(player == null ? result
                : ItemUtils.createFilledResult(source.copy(), player, result));
    }

    Container outputs() {
        return this.outputs;
    }

    Container inputSlot() {
        return this.inputSlot;
    }

    boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    static boolean containsSolvent(ItemStack stack) {
        return isWaterBottle(stack) || FluidUtil.getFluidContained(stack).isPresent();
    }

    private static boolean isWaterBottle(ItemStack stack) {
        return stack.is(Items.POTION) && WATER_BOTTLE_CONTENTS.equals(stack.get(DataComponents.POTION_CONTENTS));
    }

    private void feedTower() {
        ItemStack stack = this.inputSlot.getItem(0);
        if (stack.isEmpty()) {
            return;
        }
        if (containsSolvent(stack)) {
            if (stack.getCount() == 1) {
                FluidActionResult transfer = this.pourSolvent(null, stack);
                if (transfer.isSuccess()) {
                    this.inputSlot.setItem(0, transfer.getResult());
                }
            }
            return;
        }
        if (stack.is(MATERIALS)) {
            int added = this.deposit(stack);
            if (added > 0) {
                this.inputSlot.removeItem(0, added);
            }
        }
    }

    private int deposit(ItemStack incoming) {
        if (incoming.isEmpty()) {
            return 0;
        }
        Integer configuredLimit = incoming.getItemHolder().getData(ARDataMaps.ALEMBIC_MATERIAL_LIMIT);
        int itemLimit = Math.min(incoming.getMaxStackSize(), configuredLimit == null ? INPUT_CAPACITY : configuredLimit);
        int total = 0;
        int itemCount = 0;
        ItemStack merge = ItemStack.EMPTY;
        for (ItemStack stack : this.materials) {
            total += stack.getCount();
            if (stack.is(incoming.getItem())) {
                itemCount += stack.getCount();
                if (ItemStack.isSameItemSameComponents(stack, incoming)) {
                    merge = stack;
                }
            }
        }
        int added = Math.min(incoming.getCount(),
                Math.min(INPUT_CAPACITY - total, itemLimit - itemCount));
        if (added <= 0) {
            return 0;
        }
        if (merge.isEmpty()) {
            this.materials.add(incoming.copyWithCount(added));
        } else {
            merge.grow(added);
        }
        this.materialsChanged();
        return added;
    }

    boolean retrieveFromDryTank(Player player) {
        if (!this.tank.isEmpty() || this.materials.isEmpty() || this.status.isOpen()) {
            return false;
        }
        PlayerMainInvWrapper inventory = new PlayerMainInvWrapper(player.getInventory());
        for (ItemStack material : this.materials) {
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(inventory, material.copy(), false);
            material.setCount(remainder.getCount());
        }
        this.materials.removeIf(ItemStack::isEmpty);
        this.materialsChanged();
        return true;
    }

    boolean toggleValve() {
        if (!(this.level instanceof ServerLevel server)) {
            return false;
        }
        if (this.status.isOpen()) {
            this.finish(Status.IDLE);
            return true;
        }
        this.feedTower();
        Batch next = this.findBatch(server);
        if (next != null) {
            this.startBatch(next);
        } else if (this.status == Status.NO_RECIPE && !this.materials.isEmpty()) {
            this.progress = 0;
            this.duration = RECOVERY_TICKS;
            this.setStatus(Status.RECOVERING);
        } else {
            this.finish(this.materials.isEmpty() ? Status.NO_MATERIALS : this.tank.isEmpty() ? Status.NO_SOLVENT : Status.NO_RECIPE);
        }
        return true;
    }

    static void serverTick(ServerLevel level, AlembicBlockEntity alembic) {
        alembic.feedTower();
        if (alembic.status == Status.DISTILLING) {
            alembic.distill(level);
        } else if (alembic.status == Status.RECOVERING) {
            alembic.recover(level);
        }
    }

    private void distill(ServerLevel level) {
        if (this.tank.isEmpty()) {
            this.finish(Status.NO_SOLVENT);
            return;
        }
        RecipeHolder<?> current = this.recipeId == null ? null : level.getRecipeManager().byKey(this.recipeId).orElse(null);
        if (current == null || !(current.value() instanceof AlembicRecipe recipe)
                || !recipe.matchesSolvent(this.tank.getFluid()) || recipe.cookingTime() != this.duration) {
            this.finish(Status.NO_RECIPE);
            return;
        }
        if (this.batch == null || this.batch.holder().value() != recipe) {
            if (this.batch != null && !this.batch.holder().value().sameProcessingAs(recipe)) {
                this.finish(Status.NO_RECIPE);
                return;
            }
            int[] consumption = recipe.matchConsumption(this.input());
            if (consumption == null) {
                this.finish(Status.NO_RECIPE);
                return;
            }
            this.batch = new Batch(new RecipeHolder<>(current.id(), recipe), consumption);
        }
        SimpleContainer plannedOutputs = this.planOutputs(recipe.results());
        if (plannedOutputs == null) {
            this.finish(Status.OUTPUT_FULL);
            return;
        }
        if (this.solventTicks == TICKS_PER_DRAIN - 1) {
            if (this.tank.getFluidAmount() < DRAIN_AMOUNT) {
                this.finish(Status.NO_SOLVENT);
                return;
            }
            this.tank.drain(DRAIN_AMOUNT, FluidAction.EXECUTE);
            this.solventTicks = 0;
        } else {
            this.solventTicks++;
        }
        this.progress++;
        if (this.progress >= this.duration) {
            this.completeBatch(plannedOutputs, this.batch.consumption(), recipe.experience());
            if (this.tank.isEmpty()) {
                this.finish(Status.NO_SOLVENT);
            } else {
                Batch next = this.findBatch(level);
                if (next == null) {
                    this.finish(this.materials.isEmpty() ? Status.IDLE : Status.NO_RECIPE);
                } else {
                    this.startBatch(next);
                }
            }
        } else if (this.tank.isEmpty()) {
            this.finish(Status.NO_SOLVENT);
        }
        this.setChanged();
    }

    private void startBatch(Batch next) {
        if (this.planOutputs(next.holder().value().results()) == null) {
            this.finish(Status.OUTPUT_FULL);
            return;
        }
        this.batch = next;
        this.recipeId = next.holder().id();
        this.duration = next.holder().value().cookingTime();
        this.progress = 0;
        this.setStatus(Status.DISTILLING);
    }

    private void completeBatch(SimpleContainer plannedOutputs, int[] consumption, double experience) {
        for (int slot = 0; slot < consumption.length; slot++) {
            this.materials.get(slot).shrink(consumption[slot]);
        }
        this.materials.removeIf(ItemStack::isEmpty);
        this.applyOutputs(plannedOutputs);
        this.experience.add(experience);
        this.materialsChanged();
    }

    private void recover(ServerLevel level) {
        if (this.materials.isEmpty()) {
            this.finish(Status.IDLE);
            return;
        }
        // New inputs or solvent can make a recipe eligible. Recheck before every return to also pick up recipe reloads.
        if (this.recoveryCheckedVersion != this.viewVersion || this.progress + 1 >= RECOVERY_TICKS) {
            this.recoveryCheckedVersion = this.viewVersion;
            Batch next = this.findBatch(level);
            if (next != null) {
                this.startBatch(next);
                return;
            }
        }
        ItemStack recovered = this.materials.getFirst().copyWithCount(1);
        SimpleContainer plannedOutputs = this.planOutputs(List.of(recovered));
        if (plannedOutputs == null) {
            this.finish(Status.OUTPUT_FULL);
            return;
        }
        if (++this.progress >= RECOVERY_TICKS) {
            this.applyOutputs(plannedOutputs);
            this.materials.getFirst().shrink(1);
            this.materials.removeIf(ItemStack::isEmpty);
            this.progress = 0;
            this.materialsChanged();
            if (this.materials.isEmpty()) {
                this.finish(Status.IDLE);
            }
        }
        this.setChanged();
    }

    @Nullable
    private SimpleContainer planOutputs(List<ItemStack> results) {
        SimpleContainer planned = new SimpleContainer(this.outputs.getItem(0).copy(), this.outputs.getItem(1).copy());
        for (ItemStack result : results) {
            if (!planned.addItem(result).isEmpty()) {
                return null;
            }
        }
        return planned;
    }

    private void applyOutputs(SimpleContainer planned) {
        for (int slot = 0; slot < this.outputs.getContainerSize(); slot++) {
            ItemStack stack = planned.getItem(slot);
            if (!ItemStack.matches(this.outputs.getItem(slot), stack)) {
                this.outputs.setItem(slot, stack);
            }
        }
    }

    void dropContents(ServerLevel level) {
        Containers.dropContents(level, this.worldPosition, this.inputSlot);
        Containers.dropContents(level, this.worldPosition, this.outputs);
        for (ItemStack stack : this.materials) {
            Containers.dropItemStack(level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), stack);
        }
        this.materials.clear();
        this.awardExperience(level, Vec3.atCenterOf(this.worldPosition));
    }

    void awardExperience(ServerLevel level, Vec3 position) {
        if (this.experience.awardPending(level, position)) {
            this.setChanged();
        }
    }

    private void materialsChanged() {
        this.viewVersion++;
        this.setChanged();
    }

    private void finish(Status status) {
        this.batch = null;
        this.recipeId = null;
        this.progress = 0;
        this.duration = 0;
        this.setStatus(status);
    }

    private void setStatus(Status status) {
        this.status = status;
        BlockState state = this.getBlockState();
        if (this.level != null && state.getValue(AlembicBlock.ACTIVE) != status.isOpen()) {
            this.level.setBlock(this.worldPosition, state.setValue(AlembicBlock.ACTIVE, status.isOpen()), Block.UPDATE_CLIENTS);
        }
        this.setChanged();
    }

    private AlembicRecipe.Input input() {
        return new AlembicRecipe.Input(this.materials, this.tank.getFluid());
    }

    @Nullable
    private Batch findBatch(ServerLevel level) {
        if (this.materials.isEmpty() || this.tank.isEmpty()) {
            return null;
        }
        AlembicRecipe.Input input = this.input();
        Batch best = null;
        for (RecipeHolder<AlembicRecipe> holder : level.getRecipeManager().getAllRecipesFor(ARRecipeTypes.ALEMBIC.get())) {
            int[] consumption = holder.value().matchConsumption(input);
            if (consumption != null) {
                Batch candidate = new Batch(holder, consumption);
                if (best == null || candidate.precedes(best)) {
                    best = candidate;
                }
            }
        }
        return best;
    }

    long viewVersion() {
        return this.viewVersion;
    }

    int displayProgress() {
        return this.duration > 0 ? (int) ((long) this.progress * 1000 / this.duration) : 0;
    }

    Status status() {
        return this.status;
    }

    AlembicMenu.View view() {
        Batch preview = this.level instanceof ServerLevel server ? this.findBatch(server) : null;
        return new AlembicMenu.View(this.tank.getFluid().copy(), this.materials.stream().map(ItemStack::copy).toList(),
                preview == null ? List.of() : preview.holder().value().results().stream().map(ItemStack::copy).toList());
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("container.arcane_renaissance.alembic");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory inventory, @NotNull Player player) {
        return new AlembicMenu(id, inventory, this);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        this.experience.save(tag);
        ListTag inputs = new ListTag();
        for (ItemStack stack : this.materials) {
            inputs.add(stack.save(registries));
        }
        tag.put("Materials", inputs);
        tag.put("Input", this.inputSlot.getItem(0).saveOptional(registries));
        NonNullList<ItemStack> outputStacks = NonNullList.of(ItemStack.EMPTY, this.outputs.getItem(0), this.outputs.getItem(1));
        ContainerHelper.saveAllItems(tag, outputStacks, registries);
        tag.put("Solvent", this.tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Status", this.status.ordinal());
        if (this.recipeId != null) {
            tag.putString("Recipe", this.recipeId.toString());
        }
        tag.putInt("Progress", this.progress);
        tag.putInt("Duration", this.duration);
        tag.putInt("SolventTicks", this.solventTicks);
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        this.experience.load(tag);
        this.materials.clear();
        this.inputSlot.setItem(0, ItemStack.parseOptional(registries, tag.getCompound("Input")));
        for (Tag entry : tag.getList("Materials", Tag.TAG_COMPOUND)) {
            ItemStack.parse(registries, entry).ifPresent(this.materials::add);
        }
        NonNullList<ItemStack> outputStacks = NonNullList.withSize(2, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, outputStacks, registries);
        for (int slot = 0; slot < outputStacks.size(); slot++) {
            this.outputs.setItem(slot, outputStacks.get(slot));
        }
        this.tank.readFromNBT(registries, tag.getCompound("Solvent"));
        this.status = Status.byId(tag.getInt("Status"));
        this.recipeId = ResourceLocation.tryParse(tag.getString("Recipe"));
        this.duration = Math.max(0, tag.getInt("Duration"));
        this.progress = Math.clamp(tag.getInt("Progress"), 0, Math.max(0, this.duration - 1));
        this.solventTicks = Math.clamp(tag.getInt("SolventTicks"), 0, TICKS_PER_DRAIN - 1);
        this.viewVersion++;
        this.batch = null;
    }

    public enum Status {
        IDLE, DISTILLING, RECOVERING, NO_RECIPE, NO_SOLVENT, OUTPUT_FULL, NO_MATERIALS;

        public boolean isOpen() {
            return this == DISTILLING || this == RECOVERING;
        }

        public static Status byId(int id) {
            return id >= 0 && id < values().length ? values()[id] : IDLE;
        }
    }

    private record Batch(RecipeHolder<AlembicRecipe> holder, int[] consumption) {
        boolean precedes(Batch other) {
            AlembicRecipe recipe = this.holder.value();
            AlembicRecipe otherRecipe = other.holder.value();
            if (recipe.weight() != otherRecipe.weight()) {
                return recipe.weight() > otherRecipe.weight();
            }
            if (recipe.ingredients().size() != otherRecipe.ingredients().size()) {
                return recipe.ingredients().size() > otherRecipe.ingredients().size();
            }
            for (int slot = 0; slot < this.consumption.length; slot++) {
                if ((this.consumption[slot] > 0) != (other.consumption[slot] > 0)) {
                    return this.consumption[slot] > 0;
                }
            }
            return this.holder.id().compareTo(other.holder.id()) < 0;
        }
    }
}
