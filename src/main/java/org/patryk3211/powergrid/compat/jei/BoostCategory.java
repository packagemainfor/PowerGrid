package org.patryk3211.powergrid.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.patryk3211.powergrid.collections.ModdedItems;
import org.patryk3211.powergrid.equipment.BoostRecipe;

public class BoostCategory implements IRecipeCategory<RecipeHolder<BoostRecipe>> {
    public static final IRecipeHolderType<BoostRecipe> TYPE = IRecipeType.create(BoostRecipe.TYPE);

    private final IDrawable icon;
    private final IDrawable background;
    private final IDrawable arrow;

    public BoostCategory(IGuiHelper helper) {
        icon = helper.createDrawableItemLike(ModdedItems.INTEGRATED_CIRCUIT);
        background = helper.createBlankDrawable(177, 70);
        arrow = helper.getRecipeArrow();
    }

    @Override
    public IRecipeType<RecipeHolder<BoostRecipe>> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("item.powergrid.integrated_circuit");
    }

    @Override
    public int getWidth() {
        return 177;
    }

    @Override
    public int getHeight() {
        return 70;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<BoostRecipe> holder, IFocusGroup focuses) {
        var recipe = holder.value();
        builder.addInputSlot(27, 51).add(recipe.target());
        builder.addInputSlot(48, 51).add(recipe.ingredient());
        int i = 0;
        for (var output : recipe.results()) {
            builder.addOutputSlot(131 + 19 * i, 50).addItemStack(output.create());
            i++;
        }
    }

    @Override
    public void draw(RecipeHolder<BoostRecipe> recipe, IRecipeSlotsView recipeSlotsView,
                     GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        background.draw(guiGraphics);
        arrow.draw(guiGraphics, 76, 54);
    }
}
