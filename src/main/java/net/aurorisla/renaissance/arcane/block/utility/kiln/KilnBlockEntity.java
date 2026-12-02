package net.aurorisla.renaissance.arcane.block.utility.kiln;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.aurorisla.renaissance.arcane.item.KilnPluginItem;
import net.aurorisla.renaissance.arcane.registry.ARBlockEntities;
import net.aurorisla.renaissance.arcane.registry.ARRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class KilnBlockEntity extends BaseContainerBlockEntity {
    static final int BASIC_INPUTS = 2;
    static final int INPUTS = 4;
    static final int FUEL = INPUTS;
    static final int OUTPUT = FUEL + 1;
    static final int PLUGINS = OUTPUT + 2;
    static final int SIZE = PLUGINS + 4;
    static final int DATA_SIZE = 5;
    static final int READY = 0;
    static final int OUTPUT_FULL = 1;

    private final RecipeManager.CachedCheck<KilnRecipe.Input, KilnRecipe> recipes =
            RecipeManager.createCheck(ARRecipeTypes.KILN.get());
    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private int burnTime;
    private int fuelTime;
    private int progress;
    private int duration;
    private int status;
    private double pendingExperience;
    @Nullable
    private ResourceLocation recipeId;
    @Nullable
    private KilnRecipe lastDefinition;

    public KilnBlockEntity(BlockPos pos, BlockState state) {
        super(ARBlockEntities.KILN.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, KilnBlockEntity kiln) {
        if (!KilnChamberBlock.isFormed(level, pos.above())) {
            return;
        }

        boolean wasLit = kiln.burnTime > 0;
        int previousProgress = kiln.progress;
        if (wasLit) {
            kiln.burnTime--;
        }
        ItemStack fuel = kiln.getItem(FUEL);
        EnumSet<KilnPlugin> plugins = kiln.installedPlugins();
        int inputCount = plugins.contains(KilnPlugin.CRUCIBLE) ? INPUTS : BASIC_INPUTS;
        KilnRecipe.Input input = new KilnRecipe.Input(kiln.items.subList(0, inputCount), plugins);
        RecipeHolder<KilnRecipe> recipe = kiln.recipes.getRecipeFor(input, level).orElse(null);
        List<ItemStack> products = recipe == null ? List.of()
                : recipe.value().makeProducts(plugins.contains(KilnPlugin.BELLOWS));
        int[] consumption = recipe == null ? null : recipe.value().matchConsumption(input);
        int output = consumption == null ? -1 : kiln.findOutputSlot(products);
        boolean canCook = output >= 0;
        kiln.status = consumption != null && !canCook ? OUTPUT_FULL : READY;
        boolean lined = plugins.contains(KilnPlugin.REFRACTORY_LINING);
        boolean completed = false;

        if (kiln.burnTime > 0 || !fuel.isEmpty() && !input.isEmpty()) {
            if (canCook && kiln.burnTime == 0) {
                kiln.ignite(fuel, lined);
            }

            if (canCook && kiln.burnTime > 0) {
                int time = recipe.value().cookingTime();
                int duration = lined ? time - time / 4 : time;
                if (!recipe.id().equals(kiln.recipeId) || duration != kiln.duration
                        || kiln.lastDefinition != null && kiln.lastDefinition != recipe.value()) {
                    kiln.progress = 0;
                }
                kiln.recipeId = recipe.id();
                kiln.lastDefinition = recipe.value();
                kiln.duration = duration;
                if (++kiln.progress >= duration) {
                    kiln.finish(consumption, products, output, recipe.value().experience());
                    kiln.progress = 0;
                    completed = true;
                }
            } else {
                kiln.resetProgress();
            }
        } else if (kiln.progress > 0) {
            kiln.progress = Mth.clamp(kiln.progress - 2, 0, kiln.duration);
        }

        boolean lit = kiln.burnTime > 0;
        if (wasLit != lit) {
            level.setBlock(pos, state.setValue(KilnBlock.LIT, lit), Block.UPDATE_ALL);
        }
        if (completed || wasLit != lit) {
            kiln.setChanged();
        } else if (lit || previousProgress != kiln.progress) {
            level.blockEntityChanged(pos);
        }
    }

    private void ignite(ItemStack fuel, boolean lined) {
        int duration = fuelTime(fuel);
        if (duration == 0) {
            return;
        }
        if (lined) {
            duration = (int) Math.min(Integer.MAX_VALUE, (long) duration + duration / 4);
        }
        this.burnTime = duration;
        this.fuelTime = duration;
        ItemStack remaining = fuel.getCraftingRemainingItem();
        if (remaining.isEmpty()) {
            fuel.shrink(1);
        } else {
            this.items.set(FUEL, remaining);
        }
    }

    private int findOutputSlot(List<ItemStack> products) {
        ItemStack first = products.getFirst();
        if (products.size() == 1) {
            if (this.canFit(OUTPUT, first)) {
                return OUTPUT;
            }
            return this.canFit(OUTPUT + 1, first) ? OUTPUT + 1 : -1;
        }
        return this.canFit(OUTPUT, first) && this.canFit(OUTPUT + 1, products.get(1)) ? OUTPUT : -1;
    }

    private boolean canFit(int slot, ItemStack product) {
        ItemStack present = this.items.get(slot);
        return present.isEmpty() || (ItemStack.isSameItemSameComponents(present, product)
                && present.getCount() + product.getCount() <= present.getMaxStackSize());
    }

    private void finish(int[] consumption, List<ItemStack> products, int output, double experience) {
        List<ItemStack> overflow = new ArrayList<>();
        for (int slot = 0; slot < consumption.length; slot++) {
            if (consumption[slot] == 0) {
                continue;
            }
            ItemStack input = this.items.get(slot);
            ItemStack remainder = input.getCraftingRemainingItem();
            input.shrink(consumption[slot]);
            for (int count = 0; !remainder.isEmpty() && count < consumption[slot]; count++) {
                this.returnRemainder(slot, remainder.copy(), overflow);
            }
        }
        for (int index = 0; index < products.size(); index++) {
            int slot = output + index;
            ItemStack present = this.items.get(slot);
            ItemStack product = products.get(index);
            if (present.isEmpty()) {
                this.items.set(slot, product);
            } else {
                present.grow(product.getCount());
            }
        }
        this.pendingExperience = Math.min(Integer.MAX_VALUE, this.pendingExperience + experience);
        if (this.level != null) {
            for (ItemStack remainder : overflow) {
                Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(),
                        this.worldPosition.getZ(), remainder);
            }
        }
    }

    void awardExperience(ServerLevel level, Vec3 position) {
        double experience = this.pendingExperience;
        if (experience <= 0.0) {
            return;
        }

        this.pendingExperience = 0.0;
        this.setChanged();
        int points = (int) experience;
        if (level.random.nextDouble() < experience - points) {
            points++;
        }
        ExperienceOrb.award(level, position, points);
    }

    private void returnRemainder(int slot, ItemStack remainder, List<ItemStack> overflow) {
        ItemStack present = this.items.get(slot);
        if (present.isEmpty()) {
            this.items.set(slot, remainder);
        } else if (ItemStack.isSameItemSameComponents(present, remainder)
                && present.getCount() + remainder.getCount() <= present.getMaxStackSize()) {
            present.grow(remainder.getCount());
        } else {
            overflow.add(remainder);
        }
    }

    void takeFurnaceInventory(ItemStack input, ItemStack fuel, ItemStack output, int remainingBurnTime) {
        this.items.set(0, input);
        this.items.set(FUEL, fuel);
        this.items.set(OUTPUT, output);
        this.burnTime = remainingBurnTime;
        this.fuelTime = Math.max(remainingBurnTime, fuelTime(fuel));
        this.setChanged();
    }

    static int fuelTime(ItemStack stack) {
        return Math.max(0, stack.getBurnTime(RecipeType.SMELTING));
    }

    public boolean installPlugin(ItemStack stack) {
        if (!canInstallPlugin(this, stack, -1)) {
            return false;
        }
        for (int slot = PLUGINS; slot < SIZE; slot++) {
            if (this.items.get(slot).isEmpty()) {
                this.setItem(slot, stack.copyWithCount(1));
                return true;
            }
        }
        return false;
    }

    static boolean hasPlugin(Container inventory, KilnPlugin plugin) {
        for (int slot = PLUGINS; slot < SIZE; slot++) {
            if (pluginType(inventory.getItem(slot)) == plugin) {
                return true;
            }
        }
        return false;
    }

    static boolean canInstallPlugin(Container inventory, ItemStack stack, int slot) {
        KilnPlugin plugin = pluginType(stack);
        return plugin != null && (slot < 0 || canRemovePlugin(inventory, slot))
                && !hasPlugin(inventory, plugin);
    }

    static boolean canRemovePlugin(Container inventory, int slot) {
        return pluginType(inventory.getItem(slot)) != KilnPlugin.CRUCIBLE
                || inventory.getItem(BASIC_INPUTS).isEmpty() && inventory.getItem(BASIC_INPUTS + 1).isEmpty();
    }

    @Nullable
    private static KilnPlugin pluginType(ItemStack stack) {
        return stack.getItem() instanceof KilnPluginItem item ? item.plugin() : null;
    }

    private EnumSet<KilnPlugin> installedPlugins() {
        EnumSet<KilnPlugin> result = EnumSet.noneOf(KilnPlugin.class);
        for (int slot = PLUGINS; slot < SIZE; slot++) {
            KilnPlugin plugin = pluginType(this.items.get(slot));
            if (plugin != null) {
                result.add(plugin);
            }
        }
        return result;
    }

    private void resetProgress() {
        this.progress = 0;
        this.recipeId = null;
        this.lastDefinition = null;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if ((slot < INPUTS || slot >= PLUGINS) && !ItemStack.isSameItemSameComponents(this.getItem(slot), stack)) {
            this.resetProgress();
        }
        super.setItem(slot, stack);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack removed = super.removeItem(slot, count);
        if (slot >= PLUGINS && !removed.isEmpty()) {
            this.resetProgress();
        }
        return removed;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.level != null && KilnChamberBlock.isFormed(this.level, this.worldPosition.above())
                && this.level.getBlockEntity(this.worldPosition) == this
                && (player.canInteractWithBlock(this.worldPosition, 1.0)
                        || player.canInteractWithBlock(this.worldPosition.above(), 1.0));
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.arcane_renaissance.kiln");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new KilnMenu(containerId, inventory, this, new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> KilnBlockEntity.this.burnTime;
                    case 1 -> KilnBlockEntity.this.fuelTime;
                    case 2 -> KilnBlockEntity.this.progress;
                    case 3 -> KilnBlockEntity.this.duration;
                    case 4 -> KilnBlockEntity.this.status;
                    default -> throw new IndexOutOfBoundsException(index);
                };
            }

            @Override
            public void set(int index, int value) {
                // The server supplies all processing values.
            }

            @Override
            public int getCount() {
                return DATA_SIZE;
            }
        });
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items, registries);
        this.burnTime = tag.getInt("FuelRemaining");
        this.fuelTime = tag.getInt("FuelDuration");
        this.progress = tag.getInt("CookingProgress");
        this.duration = tag.getInt("CookingDuration");
        double savedExperience = tag.getDouble("PendingExperience");
        this.pendingExperience = savedExperience > 0.0 ? Math.min(savedExperience, Integer.MAX_VALUE) : 0.0;
        this.recipeId = ResourceLocation.tryParse(tag.getString("KilnRecipe"));
        this.lastDefinition = null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
        tag.putInt("FuelRemaining", this.burnTime);
        tag.putInt("FuelDuration", this.fuelTime);
        tag.putInt("CookingProgress", this.progress);
        tag.putInt("CookingDuration", this.duration);
        if (this.pendingExperience > 0.0) {
            tag.putDouble("PendingExperience", this.pendingExperience);
        }
        if (this.recipeId != null) {
            tag.putString("KilnRecipe", this.recipeId.toString());
        }
    }
}
