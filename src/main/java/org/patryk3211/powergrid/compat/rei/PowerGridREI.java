package org.patryk3211.powergrid.compat.rei;

import com.zurrtum.create.AllBlocks;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.util.EntryStacks;
import org.patryk3211.powergrid.collections.ModdedBlocks;
import org.patryk3211.powergrid.collections.ModdedItems;

public class PowerGridREI implements REIClientPlugin {
    @Override
    public void registerCategories(CategoryRegistry registry) {
        registry.add(new MagnetizingCategory(), new BoostCategory(),
                new CircuitDesignCategory(), new CircuitAssemblyCategory());
        registry.addWorkstations(MagnetizingCategory.IDENTIFIER, EntryStacks.of(ModdedBlocks.ELECTROMAGNET));
        registry.addWorkstations(BoostCategory.IDENTIFIER, EntryStacks.of(ModdedItems.INTEGRATED_CIRCUIT));
        registry.addWorkstations(CircuitDesignCategory.IDENTIFIER, EntryStacks.of(ModdedBlocks.CIRCUIT_DESIGN_TABLE));
        registry.addWorkstations(CircuitAssemblyCategory.IDENTIFIER, EntryStacks.of(AllBlocks.MECHANICAL_ARM));
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        // The circuit categories are informational displays, not real recipes.
        registry.add(new CircuitDesignDisplay());
        registry.add(new CircuitAssemblyDisplay());
    }
}
