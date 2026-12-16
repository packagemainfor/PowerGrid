package org.patryk3211.powergrid.compat.rei;

import com.mojang.serialization.MapCodec;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.patryk3211.powergrid.collections.ModdedItems;
import org.patryk3211.powergrid.collections.ModdedTags;

import java.util.List;

public class CircuitDesignDisplay extends PowerGridDisplay {
    public static final DisplaySerializer<CircuitDesignDisplay> SERIALIZER = DisplaySerializer.of(
            MapCodec.unit(new CircuitDesignDisplay()),
            StreamCodec.unit(new CircuitDesignDisplay()));

    public CircuitDesignDisplay() {
        super(List.of(circuitComponents()),
                List.of(EntryIngredients.of(ModdedItems.CIRCUIT_SCHEMATIC)));
    }

    static EntryIngredient circuitComponents() {
        return EntryIngredients.ofItemTag(ModdedTags.Item.CIRCUIT_COMPONENT.tag);
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return CircuitDesignCategory.IDENTIFIER;
    }

    @Override
    public DisplaySerializer<? extends CircuitDesignDisplay> getSerializer() {
        return SERIALIZER;
    }
}
