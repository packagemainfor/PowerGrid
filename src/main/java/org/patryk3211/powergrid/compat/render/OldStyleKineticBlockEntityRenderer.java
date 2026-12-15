package org.patryk3211.powergrid.compat.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.PonderRenderTypes;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Old-style base for kinetic block entity renderers: draws the rotating shaft model that Create's
 * 1.21.1 {@code KineticBlockEntityRenderer} drew, using the 26.2 angle helpers.
 */
public abstract class OldStyleKineticBlockEntityRenderer<T extends KineticBlockEntity> extends OldStyleBlockEntityRenderer<T> {
    public OldStyleKineticBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void render(T be, float partialTick, PoseStack ms, OldStyleBufferSource buffer, int light, int overlay) {
        var axis = KineticBlockEntityRenderer.getRotationAxisOf(be);
        float angle = KineticBlockEntityRenderer.getAngleForBe(be, be.getBlockPos(), axis);
        getRotatedModel(be)
                .rotateCentered(angle, axis.getPositive())
                .light(light)
                .renderInto(ms.last(), buffer.getBuffer(PonderRenderTypes.getEntityBlockSolid()));
    }

    protected BlockState getRenderedBlockState(T be) {
        return be.getBlockState();
    }

    protected SuperByteBuffer getRotatedModel(T be) {
        return CachedBuffers.block(getRenderedBlockState(be));
    }
}
