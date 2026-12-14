package org.patryk3211.powergrid.compat.sable;

import net.minecraft.world.phys.AABB;
import org.joml.primitives.AABBd;

public class BoundingBox3d extends AABBd {
    public BoundingBox3d(AABB box) {
        super(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
    }
}
