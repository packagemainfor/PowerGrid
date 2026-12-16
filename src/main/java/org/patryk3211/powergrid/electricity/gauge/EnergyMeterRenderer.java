package org.patryk3211.powergrid.electricity.gauge;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import com.zurrtum.create.client.catnip.render.PonderRenderTypes;
import org.patryk3211.powergrid.collections.ModdedPartialModels;
import org.patryk3211.powergrid.compat.render.OldStyleBlockEntityRenderer;
import org.patryk3211.powergrid.compat.render.OldStyleBufferSource;

public class EnergyMeterRenderer extends OldStyleBlockEntityRenderer<EnergyMeterBlockEntity> {

    public EnergyMeterRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void render(EnergyMeterBlockEntity be, float pt, PoseStack ms, OldStyleBufferSource bufferSource, int light, int overlay) {
        int index = 4;
        var state = be.getBlockState();
        var facing = state.getValue(EnergyMeterBlock.HORIZONTAL_FACING);
        var consumer = bufferSource.getBuffer(PonderRenderTypes.getEntityBlockSolid());
        for (int i = 10000; i >= 1; i /= 10) {
            float angle = EnergyMeterScreen.getDialAngle(be.energy, be.lastEnergy, i, pt);
            var model = CachedBuffers.partial(ModdedPartialModels.ENERGY_METER_NEEDLE, state);

            double y = index % 2 == 0 ? 11.5 / 16 : 7.5 / 16;
            double x = (12.0 - index * 2) / 16;

            model
                    .rotateYCenteredDegrees(-facing.toYRot() - 180)
                    .translate(x, y, 0)
                    .rotateZ(-angle)
                    .light(light);
            bufferSource.defer(model, ms.last(), PonderRenderTypes.getEntityBlockSolid());
            --index;
        }
    }
}
