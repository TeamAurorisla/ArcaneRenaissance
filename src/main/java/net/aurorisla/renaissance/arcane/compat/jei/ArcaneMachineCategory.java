package net.aurorisla.renaissance.arcane.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.aurorisla.renaissance.arcane.block.utility.CountedIngredient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * One JEI category shared by the workshop machines: a grid of counted inputs, an arrow and the
 * item outputs. Each machine only differs by its recipe type, title and catalyst icon.
 */
public final class ArcaneMachineCategory implements IRecipeCategory<ArcaneRecipeView> {
    private static final int COLUMNS = 4;
    private static final int ROWS = 2;
    private static final int SLOT = 18;
    private static final int ARROW_X = COLUMNS * SLOT + 2;
    private static final int ARROW_Y = 4;
    private static final int OUTPUT_X = ARROW_X + 24;
    private static final int TIME_Y = ROWS * SLOT + 1;

    private final RecipeType<ArcaneRecipeView> type;
    private final Component title;
    private final IDrawable icon;
    private final IDrawable arrow;

    public ArcaneMachineCategory(RecipeType<ArcaneRecipeView> type, Component title, ItemLike icon,
                                 IGuiHelper guiHelper) {
        this.type = type;
        this.title = title;
        this.icon = guiHelper.createDrawableItemLike(icon);
        this.arrow = guiHelper.getRecipeArrow();
    }

    @Override
    public @NotNull RecipeType<ArcaneRecipeView> getRecipeType() {
        return this.type;
    }

    @Override
    public @NotNull Component getTitle() {
        return this.title;
    }

    @Override
    public int getWidth() {
        return OUTPUT_X + SLOT;
    }

    @Override
    public int getHeight() {
        return TIME_Y + 10;
    }

    @Override
    public @NotNull IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, ArcaneRecipeView recipe, @NotNull IFocusGroup focuses) {
        int index = 0;
        for (CountedIngredient input : recipe.inputs()) {
            if (index >= COLUMNS * ROWS) {
                break;
            }
            int column = index % COLUMNS;
            int row = index / COLUMNS;
            builder.addSlot(RecipeIngredientRole.INPUT, 1 + column * SLOT, 1 + row * SLOT)
                    .addItemStacks(withCount(input));
            index++;
        }
        int output = 0;
        for (ItemStack stack : recipe.outputs()) {
            if (output >= ROWS) {
                break;
            }
            builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X, 1 + output * SLOT)
                    .addItemStack(stack);
            output++;
        }
    }

    /**
     * The ingredient shows one stack per required unit so the amount stays visible in the grid.
     */
    private static List<ItemStack> withCount(CountedIngredient input) {
        int count = Math.clamp(input.count(), 1, 64);
        List<ItemStack> stacks = new ArrayList<>();
        for (ItemStack stack : input.ingredient().getItems()) {
            stacks.add(stack.copyWithCount(count));
        }
        return stacks;
    }

    @Override
    public void draw(ArcaneRecipeView recipe, @NotNull IRecipeSlotsView slotsView, @NotNull GuiGraphics graphics,
                     double mouseX, double mouseY) {
        this.arrow.draw(graphics, ARROW_X, ARROW_Y);
        if (recipe.ticks() > 0) {
            graphics.drawString(Minecraft.getInstance().font,
                    Component.translatable("jei.arcane_renaissance.time", recipe.ticks() / 20.0),
                    1, TIME_Y, 0xFF808080, false);
        }
    }
}
