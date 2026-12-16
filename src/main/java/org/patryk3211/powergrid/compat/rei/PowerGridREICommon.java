package org.patryk3211.powergrid.compat.rei;

import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry;
import me.shedaniel.rei.api.common.plugins.REICommonPlugin;
import me.shedaniel.rei.api.common.registry.display.ServerDisplayRegistry;
import org.patryk3211.powergrid.electricity.electromagnet.recipe.MagnetizingRecipe;
import org.patryk3211.powergrid.equipment.BoostRecipe;

/**
 * Registers the recipe-backed displays on the (integrated) server; REI syncs them to the client.
 */
public class PowerGridREICommon implements REICommonPlugin {
    @Override
    public void registerDisplays(ServerDisplayRegistry registry) {
        registry.beginRecipeFiller(MagnetizingRecipe.class).fill(MagnetizingDisplay::new);
        registry.beginRecipeFiller(BoostRecipe.class).fill(BoostDisplay::new);
    }

    @Override
    public void registerDisplaySerializer(DisplaySerializerRegistry registry) {
        registry.register(MagnetizingDisplay.ID, MagnetizingDisplay.SERIALIZER);
        registry.register(BoostDisplay.ID, BoostDisplay.SERIALIZER);
    }
}
