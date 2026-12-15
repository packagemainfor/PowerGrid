package org.patryk3211.powergrid.compat.jei;

import com.zurrtum.create.AllBlocks;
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

public class CircuitAssemblyCategory implements IRecipeCategory<Object> {
    public static final IRecipeType<Object> TYPE = IRecipeType.create(PowerGrid.asResource("circuit_assembly"), Object.class);
    public static final net.minecraft.resources.Identifier TEXTURE = PowerGrid.texture("gui/circuit_assembly_rei_overlay");

    private final IDrawable icon;
    private final IDrawable arm;
    private final IDrawable depot;

    public CircuitAssemblyCategory(IGuiHelper helper) {
        icon = helper.createDrawableItemLike(AllBlocks.MECHANICAL_ARM);
        arm = helper.createDrawableItemLike(AllBlocks.MECHANICAL_ARM);
        depot = helper.createDrawableItemLike(AllBlocks.DEPOT);
    }

    @Override
    public IRecipeType<Object> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Circuit Assembly");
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
        return 90;
    }

    private static Ingredient circuitComponentIngredient() {
        var items = new java.util.ArrayList<net.minecraft.world.item.Item>();
        for (var holder : net.minecraft.core.registries.BuiltInRegistries.ITEM.getTagOrEmpty(ModdedTags.Item.CIRCUIT_COMPONENT.tag))
            items.add(holder.value());
        return Ingredient.of(items.stream());
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Object recipe, IFocusGroup focuses) {
        builder.addInputSlot(12, 4 + 32)
                .setStandardSlotBackground()
                .addIngredients(circuitComponentIngredient());
        builder.addInputSlot(95, 4 + 30 - 8).addItemLike(ModdedItems.INCOMPLETE_CIRCUIT);
        builder.addOutputSlot(95, 4 + 60).addItemLike(ModdedBlocks.CIRCUIT_BOARD);
    }

    @Override
    public void draw(Object recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor guiGraphics,
                     double mouseX, double mouseY) {
        GuiCompat.blit(guiGraphics, TEXTURE, 0, 0, 0, 0, getWidth(), getHeight());
        arm.draw(guiGraphics, 46, 34);
        depot.draw(guiGraphics, 80, 30);
    }
}
