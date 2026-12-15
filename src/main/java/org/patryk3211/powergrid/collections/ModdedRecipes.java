package org.patryk3211.powergrid.collections;

import org.patryk3211.powergrid.PowerGrid;
import org.patryk3211.powergrid.electricity.electromagnet.recipe.MagnetizingRecipe;
import org.patryk3211.powergrid.equipment.BoostRecipe;
import org.patryk3211.powergrid.utility.registries.RegistrySupplier;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public class ModdedRecipes {
    public static final RegistrySupplier<RecipeSerializer<?>> BOOST_SERIALIZER =
            PowerGrid.RECIPE_SERIALIZERS.register("boost_recipe", () -> BoostRecipe.SERIALIZER);
    public static final RegistrySupplier<RecipeSerializer<?>> MAGNETIZING_SERIALIZER =
            PowerGrid.RECIPE_SERIALIZERS.register("magnetization", () -> MagnetizingRecipe.SERIALIZER);
    public static final RegistrySupplier<RecipeSerializer<?>> STRING_LIGHT_CORD_SERIALIZER =
            PowerGrid.RECIPE_SERIALIZERS.register("crafting_special_string_light_cord",
                    () -> org.patryk3211.powergrid.electricity.light.string.StringLightCordRecipe.SERIALIZER);

    public static final RegistrySupplier<RecipeType<?>> BOOST_TYPE =
            PowerGrid.RECIPE_TYPES.register("boost_recipe", () -> BoostRecipe.TYPE);
    public static final RegistrySupplier<RecipeType<?>> MAGNETIZING_TYPE =
            PowerGrid.RECIPE_TYPES.register("magnetization", () -> MagnetizingRecipe.TYPE);

    public static void register() { /* Initialize static fields. */ }
}
