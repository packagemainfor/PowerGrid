package org.patryk3211.powergrid.compat.jei;

import com.zurrtum.create.content.processing.recipe.ProcessingOutput;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.patryk3211.powergrid.collections.ModdedBlocks;
import org.patryk3211.powergrid.electricity.electromagnet.recipe.MagnetizingRecipe;

public class MagnetizingCategory implements IRecipeCategory<RecipeHolder<MagnetizingRecipe>> {
    public static final IRecipeHolderType<MagnetizingRecipe> TYPE = IRecipeType.create(MagnetizingRecipe.TYPE);

    private final IDrawable icon;
    private final IDrawable background;
    private final IDrawable arrow;

    public MagnetizingCategory(IGuiHelper helper) {
        icon = helper.createDrawableItemLike(ModdedBlocks.ELECTROMAGNET);
        background = helper.createBlankDrawable(177, 70);
        arrow = helper.getRecipeArrow();
    }

    @Override
    public IRecipeType<RecipeHolder<MagnetizingRecipe>> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.powergrid.electromagnet");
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
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<MagnetizingRecipe> holder, IFocusGroup focuses) {
        var recipe = holder.value();
        builder.addInputSlot(27, 51).add(recipe.ingredient());
        int i = 0;
        for (ProcessingOutput output : recipe.results()) {
            builder.addOutputSlot(131 + 19 * i, 50).addItemStack(output.create());
            i++;
        }
    }

    @Override
    public void draw(RecipeHolder<MagnetizingRecipe> recipe, IRecipeSlotsView recipeSlotsView,
                     GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        background.draw(guiGraphics);
        arrow.draw(guiGraphics, 52, 54);
    }
}
