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
package org.patryk3211.powergrid.electricity.solarpanel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.PonderRenderTypes;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import com.zurrtum.create.content.contraptions.bearing.IBearingBlockEntity;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import com.zurrtum.create.catnip.math.AngleHelper;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import org.patryk3211.powergrid.collections.ModdedPartialModels;
import org.patryk3211.powergrid.compat.render.OldStyleBufferSource;
import org.patryk3211.powergrid.compat.render.OldStyleKineticBlockEntityRenderer;

public class SolarPanelBearingRenderer<T extends KineticBlockEntity & IBearingBlockEntity> extends OldStyleKineticBlockEntityRenderer<T> {
    public SolarPanelBearingRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void render(T be, float partialTicks, PoseStack ms, OldStyleBufferSource buffer, int light, int overlay) {
        super.render(be, partialTicks, ms, buffer, light, overlay);

        final Direction facing = be.getBlockState().getValue(SolarPanelBearingBlock.FACING);
        PartialModel top = ModdedPartialModels.SOLAR_PANEL_BEARING_ROTOR;
        SuperByteBuffer superBuffer = CachedBuffers.partial(top, be.getBlockState());

        float interpolatedAngle = be.getInterpolatedAngle(partialTicks - 1);
        superBuffer.rotateCentered((float) (interpolatedAngle / 180 * Math.PI), facing.getAxis());

        if (facing.getAxis().isHorizontal())
            superBuffer.rotateCentered(AngleHelper.rad(AngleHelper.horizontalAngle(facing.getOpposite())), Direction.UP);
        if (be.getBlockState().getValue(SolarPanelBearingBlock.FACING).getAxis().isVertical()) {
            if (facing == Direction.UP) {
                superBuffer.rotateCentered(AngleHelper.rad(-90 + AngleHelper.verticalAngle(facing)), Direction.EAST);
            } else {
                superBuffer.rotateCentered(AngleHelper.rad(90 + AngleHelper.verticalAngle(facing)), Direction.EAST);
            }
        } else {
            superBuffer.rotateCentered(AngleHelper.rad(AngleHelper.verticalAngle(facing)), Direction.EAST);
        }
        superBuffer.rotateCentered(AngleHelper.rad(AngleHelper.verticalAngle(facing)), Direction.EAST);
        superBuffer.renderInto(ms.last(), buffer.getBuffer(PonderRenderTypes.getEntityBlockSolid()));
    }

    @Override
    protected SuperByteBuffer getRotatedModel(T be) {
        var state = be.getBlockState();
        return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, state
                .getValue(SolarPanelBearingBlock.FACING)
                .getOpposite());
    }
}
