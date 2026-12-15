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
package org.patryk3211.powergrid.kinetics.generator.clutch;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.PonderRenderTypes;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.patryk3211.powergrid.collections.ModdedPartialModels;
import org.patryk3211.powergrid.compat.render.OldStyleBufferSource;
import org.patryk3211.powergrid.compat.render.OldStyleKineticBlockEntityRenderer;

import static org.patryk3211.powergrid.kinetics.generator.rotor.RotorRenderer.getRotorAngle;

public class GeneratorClutchRenderer extends OldStyleKineticBlockEntityRenderer<GeneratorClutchBlockEntity> {
    public GeneratorClutchRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void render(GeneratorClutchBlockEntity be, float partialTicks, PoseStack ms, OldStyleBufferSource buffer, int light, int overlay) {
        super.render(be, partialTicks, ms, buffer, light, overlay);

        var state = be.getBlockState();
        var facing = state.getValue(BlockStateProperties.FACING);
        var axis = facing.getAxis();

        var rotorModel = CachedBuffers.partialFacing(ModdedPartialModels.CLUTCH_SHAFT, state, facing.getOpposite());
        var rotorAngle = getRotorAngle(be, partialTicks);

        rotorModel.light(light);
        rotorModel.rotateCentered(rotorAngle, Direction.get(Direction.AxisDirection.POSITIVE, axis));
        rotorModel.renderInto(ms.last(), buffer.getBuffer(PonderRenderTypes.getEntityBlockSolid()));
    }

    @Override
    protected SuperByteBuffer getRotatedModel(GeneratorClutchBlockEntity be) {
        var state = be.getBlockState();
        var facing = state.getValue(GeneratorClutchBlock.FACING);
        return CachedBuffers.partialFacing(ModdedPartialModels.SHAFT_BIT, state, facing);
    }
}
