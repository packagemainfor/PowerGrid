package org.patryk3211.powergrid.general.ceilingtile.lamp;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.patryk3211.powergrid.collections.ModdedPartialModels;
import org.patryk3211.powergrid.collections.ModdedRenderLayers;
import org.patryk3211.powergrid.compat.render.OldStyleBlockEntityRenderer;
import org.patryk3211.powergrid.compat.render.OldStyleBufferSource;

public class CeilingTileLampRenderer extends OldStyleBlockEntityRenderer<CeilingTileLampBlockEntity> {
    public CeilingTileLampRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void render(CeilingTileLampBlockEntity be, float partialTicks, PoseStack matrices, OldStyleBufferSource consumer, int light, int overlay) {
        var bulbState = be.getBulbState();
        if (bulbState == null)
            return;

        var state = be.getBlockState();
        if (bulbState.isBurned())
            return;

        int a = (int) (bulbState.getAlpha() * 255);
        if (a > 0) {
            var vba = consumer.getBuffer(ModdedRenderLayers.getAdditive());
            var lightBuffer = CachedBuffers.partial(ModdedPartialModels.CEILING_LIGHT, state);
            lightBuffer
                    .light(light)
                    .color(a, a, a, 255);
            consumer.defer(lightBuffer, matrices.last(), ModdedRenderLayers.getAdditive());
        }
    }
}
