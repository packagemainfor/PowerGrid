package org.patryk3211.powergrid.compat.jei;

import mezz.jei.api.JeiPlugin;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import org.patryk3211.powergrid.PowerGrid;
import org.patryk3211.powergrid.collections.ModdedBlocks;
import org.patryk3211.powergrid.collections.ModdedItems;
import org.patryk3211.powergrid.electricity.electromagnet.recipe.MagnetizingRecipe;
import org.patryk3211.powergrid.equipment.BoostRecipe;

@JeiPlugin
public class PowerGridJEI implements IModPlugin {
    public static final Identifier UID = PowerGrid.asResource("jei");

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var helper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new MagnetizingCategory(helper), new BoostCategory(helper),
                new CircuitDesignCategory(helper), new CircuitAssemblyCategory(helper));
    }

    @Override
    @SuppressWarnings("unchecked")
    public void registerRecipes(IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (level == null || !(level.recipeAccess() instanceof RecipeManager manager))
            return;
        registration.addRecipes(MagnetizingCategory.TYPE,
                manager.getRecipes().stream()
                        .filter(holder -> holder.value() instanceof MagnetizingRecipe)
                        .map(holder -> (RecipeHolder<MagnetizingRecipe>) holder)
                        .toList());
        registration.addRecipes(BoostCategory.TYPE,
                manager.getRecipes().stream()
                        .filter(holder -> holder.value() instanceof BoostRecipe)
                        .map(holder -> (RecipeHolder<BoostRecipe>) holder)
                        .toList());
        // The circuit categories are informational displays, not real recipes.
        registration.addRecipes(CircuitDesignCategory.TYPE, java.util.List.of(new Object()));
        registration.addRecipes(CircuitAssemblyCategory.TYPE, java.util.List.of(new Object()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(MagnetizingCategory.TYPE, ModdedBlocks.ELECTROMAGNET);
        registration.addCraftingStation(BoostCategory.TYPE, ModdedItems.INTEGRATED_CIRCUIT);
        registration.addCraftingStation(CircuitDesignCategory.TYPE, ModdedBlocks.CIRCUIT_DESIGN_TABLE);
        registration.addCraftingStation(CircuitAssemblyCategory.TYPE, com.zurrtum.create.AllBlocks.MECHANICAL_ARM);
    }
}
