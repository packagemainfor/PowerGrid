package org.patryk3211.powergrid.compat.sable;
import org.patryk3211.powergrid.electricity.redstoneconverter.RedstoneConverterRegistry;
import org.patryk3211.powergrid.electricity.redstoneconverter.BlockEntityRedstoneConverterBehaviour;
import org.patryk3211.powergrid.electricity.fan.ElectricFanBlockEntity;
import org.patryk3211.powergrid.electricity.fan.ElectricFanBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.util.Mth;
import net.minecraft.core.Direction;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public class SubLevelAssemblyHelper {
    public static class AssemblyTransform {
        public BlockPos apply(BlockPos pos) {
            return pos;
        }

        public Vec3 apply(Vec3 pos) {
            return pos;
        }
    }
}
