package org.patryk3211.powergrid.kinetics.punchcard;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.PonderRenderTypes;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import org.patryk3211.powergrid.collections.ModdedPartialModels;
import org.patryk3211.powergrid.compat.render.OldStyleBufferSource;
import org.patryk3211.powergrid.compat.render.OldStyleKineticBlockEntityRenderer;

public class PunchCardReaderRenderer extends OldStyleKineticBlockEntityRenderer<PunchCardReaderBlockEntity> {
    public PunchCardReaderRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void render(PunchCardReaderBlockEntity be, float partialTicks, PoseStack ms, OldStyleBufferSource buffer, int light, int overlay) {
        super.render(be, partialTicks, ms, buffer, light, overlay);
        if (be.currentItem().isEmpty())
            return;

        var state = be.getBlockState();
        var facing = state.getValue(PunchCardReaderBlock.HORIZONTAL_FACING);
        var card = CachedBuffers.partial(ModdedPartialModels.PUNCH_CARD, state);

        card
                .light(light)
                .center()
                .rotateToFace(facing)
                .uncenter()
                .translate(0, 0, -Mth.lerp(partialTicks, be.prevAngle, be.angle) * 6 / 16f / 16f)
                .renderInto(ms.last(), buffer.getBuffer(PonderRenderTypes.getEntityBlockSolid()));
    }

    @Override
    protected BlockState getRenderedBlockState(PunchCardReaderBlockEntity be) {
        return KineticBlockEntityRenderer.shaft(be.getBlockState().getValue(PunchCardReaderBlock.HORIZONTAL_FACING).getClockWise().getAxis());
    }
}
