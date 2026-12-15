/*
 * Copyright 2025 patryk3211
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
package org.patryk3211.powergrid.kinetics.base;

import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.PonderRenderTypes;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import org.patryk3211.powergrid.collections.ModdedPartialModels;
import org.patryk3211.powergrid.compat.render.OldStyleBufferSource;
import org.patryk3211.powergrid.compat.render.OldStyleKineticBlockEntityRenderer;
import org.patryk3211.powergrid.kinetics.variac.VariacBlock;

public class TunedBlockRenderer<T extends TunedBlockEntity> extends OldStyleKineticBlockEntityRenderer<T> {
    public TunedBlockRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void render(T be, float partialTicks, com.mojang.blaze3d.vertex.PoseStack ms, OldStyleBufferSource provider, int light, int overlay) {
        super.render(be, partialTicks, ms, provider, light, overlay);

        var state = be.getBlockState();
        var buffer = CachedBuffers.partialFacing(ModdedPartialModels.VARIAC_ARMATURE, state, state.getValue(VariacBlock.HORIZONTAL_FACING).getOpposite());

        float angle = be.arm.getValue(partialTicks) * (float) Math.PI * 1.75f;
        buffer
                .rotateCentered(angle, Direction.UP)
                .light(light)
                .renderInto(ms.last(), provider.getBuffer(PonderRenderTypes.getEntityBlockSolid()));
    }

    @Override
    protected SuperByteBuffer getRotatedModel(T be) {
        var state = be.getBlockState();
        if (state.getValue(TunedBlock.BASE)) {
            return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, Direction.UP);
        } else {
            return CachedBuffers.partialFacing(AllPartialModels.SHAFT, state, Direction.NORTH);
        }
    }
}
