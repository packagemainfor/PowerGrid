package org.patryk3211.powergrid.compat.rei;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;
import java.util.function.BiFunction;

/**
 * Shared base for PowerGrid's REI displays.
 */
public abstract class PowerGridDisplay extends BasicDisplay {
    protected PowerGridDisplay(List<EntryIngredient> inputs, List<EntryIngredient> outputs) {
        super(inputs, outputs);
    }

    /**
     * Builds a serializer that carries the display's input and output entries, so a display
     * registered on the server can be reconstructed on the client.
     */
    protected static <D extends PowerGridDisplay> DisplaySerializer<D> serializer(
            BiFunction<List<EntryIngredient>, List<EntryIngredient>, D> factory) {
        MapCodec<D> codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                EntryIngredient.codec().listOf().fieldOf("inputs").forGetter(Display::getInputEntries),
                EntryIngredient.codec().listOf().fieldOf("outputs").forGetter(Display::getOutputEntries)
        ).apply(instance, (inputs, outputs) -> factory.apply(inputs, outputs)));
        StreamCodec<RegistryFriendlyByteBuf, D> streamCodec = StreamCodec.composite(
                EntryIngredient.streamCodec().apply(ByteBufCodecs.list()), Display::getInputEntries,
                EntryIngredient.streamCodec().apply(ByteBufCodecs.list()), Display::getOutputEntries,
                (inputs, outputs) -> factory.apply(inputs, outputs));
        return DisplaySerializer.of(codec, streamCodec);
    }
}
