package org.patryk3211.powergrid.utility;

import com.google.common.collect.ImmutableMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Function;

public class ShapeCompat {
    public static ImmutableMap<BlockState, VoxelShape> shapeMap(Block block, Function<BlockState, VoxelShape> mapper) {
        ImmutableMap.Builder<BlockState, VoxelShape> builder = ImmutableMap.builder();
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            builder.put(state, mapper.apply(state));
        }
        return builder.build();
    }
}
