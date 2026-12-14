package org.patryk3211.powergrid.compat.sable;

import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

/**
 * Local replacement for Sable's JOMLConversion helper.
 */
public class JOMLConversion {
    public static Vector3d toJOML(Vec3 vec) {
        return new Vector3d(vec.x, vec.y, vec.z);
    }

    public static Vec3 toMojang(Vector3d vec) {
        return new Vec3(vec.x, vec.y, vec.z);
    }

    public static org.joml.Vector3f toJOMLf(Vec3 vec) {
        return new org.joml.Vector3f((float) vec.x, (float) vec.y, (float) vec.z);
    }
}
