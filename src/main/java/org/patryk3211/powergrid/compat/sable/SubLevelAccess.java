package org.patryk3211.powergrid.compat.sable;

import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.joml.primitives.AABBd;

/**
 * Stand-in for a Sable sub-level. Sub-levels never exist without Sable, so these are only
 * needed for type compatibility.
 */
public class SubLevelAccess {
    public AABBd boundingBox() {
        return new AABBd();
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
