package org.patryk3211.powergrid.compat.sable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;


import java.util.List;

/**
 * No-op stand-in for Sable's companion API, which is not available for Fabric 26.2.
 * Without sub-levels every position is already in world space.
 */
public class SableCompanion {
    public static final SableCompanion INSTANCE = new SableCompanion();

    public SubLevelAccess getContaining(Entity entity) {
        return null;
    }

    public SubLevelAccess getContaining(Level level, BlockPos pos) {
        return null;
    }

    public SubLevelAccess getContaining(Level level, Vec3 pos) {
        return null;
    }

    public ClientSubLevelAccess getContainingClient(Vec3 pos) {
        return null;
    }

    public Vec3 projectOutOfSubLevel(Level level, Vec3 pos) {
        return pos;
    }

    public Vector3d projectOutOfSubLevel(Level level, Vector3d pos) {
        return pos;
    }

    public List<SubLevelAccess> getAllIntersecting(Level level, BoundingBox3d box) {
        return List.of();
    }
}
