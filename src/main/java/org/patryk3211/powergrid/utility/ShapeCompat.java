package org.patryk3211.powergrid.utility;

import com.google.common.collect.ImmutableMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Function;

public class ShapeCompat {
    public static Function<BlockState, VoxelShape> shapeMap(Block block, Function<BlockState, VoxelShape> mapper) {
        return mapper;
    }
}
