package org.patryk3211.powergrid.utility;

import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;

public class DirectionCompat {
    public static Direction fromDelta(int x, int y, int z) {
        return Direction.getNearest(new Vec3i(x, y, z), Direction.NORTH);
    }
}
