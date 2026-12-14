package org.patryk3211.powergrid.compat.sable;
import org.patryk3211.powergrid.utility.proxy.SubstituteBlockEntityProvider;
import org.patryk3211.powergrid.electricity.fan.ElectricFanBlockEntity;
import net.minecraft.world.phys.Vec3;

import net.minecraft.world.entity.Entity;

public interface SableProxy {
    default void init() {
    }

    default void setSubLevelTracking(Entity entity, Object subLevel) {
    }
}
