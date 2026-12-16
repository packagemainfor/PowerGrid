package org.patryk3211.powergrid.electricity.sparkgap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import com.zurrtum.create.client.catnip.render.PonderRenderTypes;
import net.minecraft.core.Direction;
import org.patryk3211.powergrid.collections.ModdedPartialModels;
import org.patryk3211.powergrid.compat.render.OldStyleBlockEntityRenderer;
import org.patryk3211.powergrid.compat.render.OldStyleBufferSource;

public class SparkGapRenderer extends OldStyleBlockEntityRenderer<SparkGapBlockEntity> {
    public SparkGapRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void render(SparkGapBlockEntity be, float partialTicks, PoseStack ms, OldStyleBufferSource bufferSource, int light, int overlay) {
        var state = be.getBlockState();
        var buffer = CachedBuffers.partial(ModdedPartialModels.SPARK_GAP_ARM, state);
        var facing = Direction.fromAxisAndDirection(state.getValue(SparkGapBlock.HORIZONTAL_AXIS), Direction.AxisDirection.POSITIVE);
        float offset = be.setting.getValue() / 18f * (1.5f / 18f);

        var consumer = bufferSource.getBuffer(PonderRenderTypes.getEntityBlockSolid());
        buffer
                .light(light)
                .center()
                .rotateToFace(facing)
                .uncenter()
                .translate(0, 0, -offset);
        bufferSource.defer(buffer, ms.last(), PonderRenderTypes.getEntityBlockSolid());
        buffer
                .light(light)
                .center()
                .rotateToFace(facing)
                .rotateYDegrees(180)
                .uncenter()
                .translate(0, 0, -offset);
        bufferSource.defer(buffer, ms.last(), PonderRenderTypes.getEntityBlockSolid());
    }
}
