package org.patryk3211.powergrid.compat.sable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Sable is not available for Fabric 26.2, so this always uses the dummy proxy.
 */
public class SableUtils {
    public static SableProxy PROXY = new DummySableProxy();

    public static boolean sameSubLevel(Level level, Vec3 pos1, Vec3 pos2) {
        return true;
    }

    public static boolean sameSubLevel(Level level, BlockPos pos1, BlockPos pos2) {
        return true;
    }

    public static double projectedDistance(Level level, Vec3 pos1, Vec3 pos2) {
        return pos1.distanceTo(pos2);
    }

    public static void makeFullProxy() {
        makeDummyProxy();
    }

    public static void makeDummyProxy() {
        PROXY = new DummySableProxy();
    }
}
