package org.patryk3211.powergrid.electricity.electromagnet.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.zurrtum.create.content.processing.recipe.ProcessingOutput;
import com.zurrtum.create.foundation.recipe.CreateSingleStackRollableRecipe;
import com.zurrtum.create.foundation.recipe.TimedRecipe;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import org.patryk3211.powergrid.collections.ModdedRecipes;

import java.util.List;

public record MagnetizingRecipe(int time, List<ProcessingOutput> results,
                                Ingredient ingredient) implements CreateSingleStackRollableRecipe, TimedRecipe {
    public static final MapCodec<MagnetizingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("processing_time").forGetter(MagnetizingRecipe::time),
            ProcessingOutput.CODEC.listOf(1, 3).fieldOf("results").forGetter(MagnetizingRecipe::results),
            Ingredient.CODEC.fieldOf("ingredient").forGetter(MagnetizingRecipe::ingredient)
    ).apply(instance, MagnetizingRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, MagnetizingRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            MagnetizingRecipe::time,
            ProcessingOutput.STREAM_CODEC.apply(ByteBufCodecs.list()),
            MagnetizingRecipe::results,
            Ingredient.CONTENTS_STREAM_CODEC,
            MagnetizingRecipe::ingredient,
            MagnetizingRecipe::new
    );
    public static final RecipeSerializer<MagnetizingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    public static final RecipeType<MagnetizingRecipe> TYPE = new RecipeType<>() {
        @Override
        public String toString() {
            return "powergrid:magnetization";
        }
    };

    public static RecipeType<MagnetizingRecipe> type() {
        return TYPE;
    }

    @Override
    public RecipeSerializer<MagnetizingRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<MagnetizingRecipe> getType() {
        return type();
    }
}
