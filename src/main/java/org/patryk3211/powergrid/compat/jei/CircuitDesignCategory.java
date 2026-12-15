package org.patryk3211.powergrid.compat.jei;

import com.zurrtum.create.AllItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;
import org.patryk3211.powergrid.PowerGrid;
import org.patryk3211.powergrid.collections.ModdedBlocks;
import org.patryk3211.powergrid.collections.ModdedItems;
import org.patryk3211.powergrid.collections.ModdedTags;
import org.patryk3211.powergrid.utility.GuiCompat;

public class CircuitDesignCategory implements IRecipeCategory<Object> {
    public static final IRecipeType<Object> TYPE = IRecipeType.create(PowerGrid.asResource("circuit_design"), Object.class);
    public static final net.minecraft.resources.Identifier TEXTURE = PowerGrid.texture("gui/circuit_design_rei_overlay");

    private final IDrawable icon;

    public CircuitDesignCategory(IGuiHelper helper) {
        icon = helper.createDrawableItemLike(ModdedBlocks.CIRCUIT_DESIGN_TABLE);
    }

    @Override
    public IRecipeType<Object> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Circuit Design");
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return 150;
    }

    @Override
    public int getHeight() {
        return 100;
    }

    private static Ingredient circuitComponentIngredient() {
        var items = new java.util.ArrayList<net.minecraft.world.item.Item>();
        for (var holder : net.minecraft.core.registries.BuiltInRegistries.ITEM.getTagOrEmpty(ModdedTags.Item.CIRCUIT_COMPONENT.tag))
            items.add(holder.value());
        return Ingredient.of(items.stream());
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Object recipe, IFocusGroup focuses) {
        builder.addInputSlot(21, 38).addItemLike(AllItems.EMPTY_SCHEMATIC);
        builder.addOutputSlot(113, 38).addItemLike(ModdedItems.CIRCUIT_SCHEMATIC);
        builder.addInputSlot(67, 15).addIngredients(circuitComponentIngredient());
    }

    @Override
    public void draw(Object recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor guiGraphics,
                     double mouseX, double mouseY) {
        GuiCompat.blit(guiGraphics, TEXTURE, 0, 0, 0, 0, getWidth(), getHeight());
        icon.draw(guiGraphics, 48, 62);
    }
}
