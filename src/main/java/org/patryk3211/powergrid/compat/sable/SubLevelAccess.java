package org.patryk3211.powergrid.compat.sable;

import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;

/**
 * Stand-in for a Sable sub-level. Sub-levels never exist without Sable, so these are only
 * needed for type compatibility.
 */
public class SubLevelAccess {
    public BoundingBox3d boundingBox() {
        return new BoundingBox3d();
    }

    public Pose3dc logicalPose() {
        return new Pose3dc();
    }

    public Pose3dc lastPose() {
        return new Pose3dc();
    }

    public Vec3 projectOutOfSubLevel(Vec3 pos) {
        return pos;
    }

    public Vector3d projectOutOfSubLevel(Vector3d pos) {
        return pos;
    }
}
