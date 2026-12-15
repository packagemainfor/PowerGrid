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
package org.patryk3211.powergrid.electricity.electricswitch;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import com.zurrtum.create.client.catnip.render.PonderRenderTypes;
import net.minecraft.util.Mth;
import org.patryk3211.powergrid.collections.ModdedPartialModels;
import org.patryk3211.powergrid.compat.render.OldStyleBufferSource;
import org.patryk3211.powergrid.compat.render.OldStyleKineticBlockEntityRenderer;

public class HvBreakerRenderer extends OldStyleKineticBlockEntityRenderer<HvBreakerBlockEntity> {
    public HvBreakerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void render(HvBreakerBlockEntity be, float partialTicks, PoseStack ms, OldStyleBufferSource buffer, int light, int overlay) {
        super.render(be, partialTicks, ms, buffer, light, overlay);

        var state = be.getBlockState();
        var facing = state.getValue(HvBreakerBlock.HORIZONTAL_FACING);

        var signalOpen = CachedBuffers.partial(ModdedPartialModels.HV_BREAKER_SIGNAL1, state);
        signalOpen
                .light(light)
                .center()
                .rotateToFace(facing)
                .uncenter()
                .translate(Mth.lerp(partialTicks, be.prevState ? 1 : 0, be.state ? 1 : 0) * 2 / 16f, 0, 0)
                .renderInto(ms.last(), buffer.getBuffer(PonderRenderTypes.getEntityBlockSolid()));

        var signalCharge = CachedBuffers.partial(ModdedPartialModels.HV_BREAKER_SIGNAL2, state);
        signalCharge
                .light(light)
                .center()
                .rotateToFace(facing)
                .uncenter()
                .translate((1 - be.charge.getValue(partialTicks)) * 2 / 16f, 0, 0)
                .renderInto(ms.last(), buffer.getBuffer(PonderRenderTypes.getEntityBlockSolid()));
    }

    @Override
    protected SuperByteBuffer getRotatedModel(HvBreakerBlockEntity be) {
        var state = be.getBlockState();
        return CachedBuffers.partialFacingVertical(AllPartialModels.COGWHEEL_SHAFT, state, state.getValue(HvSwitchBlock.HORIZONTAL_FACING).getClockWise());
    }
}
