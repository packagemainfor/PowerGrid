package org.patryk3211.powergrid.compat.sable;

import net.minecraft.world.phys.Vec3;

public class Pose3dc {
    public Vec3 transformPosition(Vec3 pos) {
        return pos;
    }

    public Vec3 transformPositionInverse(Vec3 pos) {
        return pos;
    }

    public Vec3 transformNormal(Vec3 normal) {
        return normal;
    }
    public Orientation3dc orientation() {
        return new Orientation3dc();
    }
}
