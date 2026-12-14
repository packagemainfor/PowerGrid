package org.patryk3211.powergrid.compat.sable;

import net.minecraft.world.phys.AABB;

/**
 * Minimal stand-in for Sable's 3D bounding box. Sable is not present in this build,
 * so only the containment query used by the compat layer is implemented.
 */
public class BoundingBox3d {
    private final double minX, minY, minZ, maxX, maxY, maxZ;

    public BoundingBox3d() {
        this(new AABB(0, 0, 0, 0, 0, 0));
    }

    public BoundingBox3d(AABB box) {
        minX = box.minX;
        minY = box.minY;
        minZ = box.minZ;
        maxX = box.maxX;
        maxY = box.maxY;
        maxZ = box.maxZ;
    }

    public boolean contains(double x, double y, double z) {
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }
}
