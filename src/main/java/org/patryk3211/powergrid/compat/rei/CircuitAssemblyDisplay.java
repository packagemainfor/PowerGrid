package org.patryk3211.powergrid.compat.rei;

import com.mojang.serialization.MapCodec;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.patryk3211.powergrid.collections.ModdedBlocks;
import org.patryk3211.powergrid.collections.ModdedItems;

import java.util.List;

public class CircuitAssemblyDisplay extends PowerGridDisplay {
    public static final DisplaySerializer<CircuitAssemblyDisplay> SERIALIZER = DisplaySerializer.of(
            MapCodec.unit(new CircuitAssemblyDisplay()),
            StreamCodec.unit(new CircuitAssemblyDisplay()));

    public CircuitAssemblyDisplay() {
        super(List.of(EntryIngredients.of(ModdedItems.INCOMPLETE_CIRCUIT),
                        CircuitDesignDisplay.circuitComponents()),
                List.of(EntryIngredients.of(ModdedBlocks.CIRCUIT_BOARD)));
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return CircuitAssemblyCategory.IDENTIFIER;
    }

    @Override
    public DisplaySerializer<? extends CircuitAssemblyDisplay> getSerializer() {
        return SERIALIZER;
    }
}
