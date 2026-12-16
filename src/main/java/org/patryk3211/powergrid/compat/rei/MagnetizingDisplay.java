package org.patryk3211.powergrid.compat.rei;

import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.patryk3211.powergrid.PowerGrid;
import org.patryk3211.powergrid.electricity.electromagnet.recipe.MagnetizingRecipe;

import java.util.ArrayList;
import java.util.List;

public class MagnetizingDisplay extends PowerGridDisplay {
    public static final Identifier ID = PowerGrid.asResource("magnetizing_display");
    public static final DisplaySerializer<MagnetizingDisplay> SERIALIZER =
            serializer(MagnetizingDisplay::new);

    public MagnetizingDisplay(RecipeHolder<MagnetizingRecipe> recipe) {
        this(inputs(recipe.value()), outputs(recipe.value()));
    }

    private MagnetizingDisplay(List<EntryIngredient> inputs, List<EntryIngredient> outputs) {
        super(inputs, outputs);
    }

    private static List<EntryIngredient> inputs(MagnetizingRecipe recipe) {
        return List.of(EntryIngredients.ofIngredient(recipe.ingredient()));
    }

    private static List<EntryIngredient> outputs(MagnetizingRecipe recipe) {
        List<EntryIngredient> outputs = new ArrayList<>();
        for (var output : recipe.results())
            outputs.add(EntryIngredients.of(output.create()));
        return outputs;
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return MagnetizingCategory.IDENTIFIER;
    }

    @Override
    public DisplaySerializer<? extends MagnetizingDisplay> getSerializer() {
        return SERIALIZER;
    }
}
