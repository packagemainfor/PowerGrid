package org.patryk3211.powergrid.compat.rei;

import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.patryk3211.powergrid.PowerGrid;
import org.patryk3211.powergrid.equipment.BoostRecipe;

import java.util.ArrayList;
import java.util.List;

public class BoostDisplay extends PowerGridDisplay {
    public static final Identifier ID = PowerGrid.asResource("boost_display");
    public static final DisplaySerializer<BoostDisplay> SERIALIZER = serializer(BoostDisplay::new);

    public BoostDisplay(RecipeHolder<BoostRecipe> recipe) {
        this(inputs(recipe.value()), outputs(recipe.value()));
    }

    private BoostDisplay(List<EntryIngredient> inputs, List<EntryIngredient> outputs) {
        super(inputs, outputs);
    }

    private static List<EntryIngredient> inputs(BoostRecipe recipe) {
        return List.of(EntryIngredients.ofIngredient(recipe.target()),
                EntryIngredients.ofIngredient(recipe.ingredient()));
    }

    private static List<EntryIngredient> outputs(BoostRecipe recipe) {
        List<EntryIngredient> outputs = new ArrayList<>();
        for (var output : recipe.results())
            outputs.add(EntryIngredients.of(output.create()));
        return outputs;
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return BoostCategory.IDENTIFIER;
    }

    @Override
    public DisplaySerializer<? extends BoostDisplay> getSerializer() {
        return SERIALIZER;
    }
}
