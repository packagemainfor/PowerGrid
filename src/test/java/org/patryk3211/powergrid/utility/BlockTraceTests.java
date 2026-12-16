/*
 * Copyright 2026 patryk3211
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.patryk3211.powergrid.utility;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class BlockTraceTests {
    @Test
    public void missAlwaysHasAFace() {
        // 26.2 getNearest returns the fallback when the truncated heading is all zero,
        // which happens for the short rays produced by wire tracing on the pixel grid.
        for(var heading : new Vec3[] { Vec3.ZERO, new Vec3(1.0 / 16.0, 0, 0), new Vec3(0, -1.0 / 32.0, 0) }) {
            var miss = BlockTrace.missResult(Vec3.ZERO, heading);
            Assertions.assertEquals(net.minecraft.world.phys.HitResult.Type.MISS, miss.getType());
            Assertions.assertNotNull(miss.getDirection(), "Ray miss must carry a face");
        }
    }

    @Test
    public void missStillPicksTheDominantAxis() {
        var miss = BlockTrace.missResult(Vec3.ZERO, new Vec3(3, 0, 0));
        Assertions.assertEquals(Direction.EAST, miss.getDirection());
    }
}
