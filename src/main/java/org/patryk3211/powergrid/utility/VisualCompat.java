package org.patryk3211.powergrid.utility;

import com.tterrag.registrate.util.nullness.NonNullConsumer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Supplier;

/**
 * No-op replacements for Create's connected texture registration helpers, which are not part of
 * Create-Fly's public API. Connected textures are a client-side visual feature only.
 */
public class VisualCompat {
    public static class CasingConnectivity {
        public void make(Block block, Object model, BiPredicate<BlockState, Direction> predicate) {
        }

        public void makeCasing(Block block, Object model) {
        }
    }

    public static <T> NonNullConsumer<T> connectedTextures(Supplier<?> supplier) {
        return t -> {
        };
    }

    public static <T> NonNullConsumer<T> casingConnectivity(BiConsumer<Block, CasingConnectivity> consumer) {
        return t -> {
        };
    }
}
