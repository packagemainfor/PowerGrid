package org.patryk3211.powergrid.electricity.light.factorylight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.patryk3211.powergrid.collections.ModdedPartialModels;
import org.patryk3211.powergrid.collections.ModdedRenderLayers;
import org.patryk3211.powergrid.compat.render.OldStyleBlockEntityRenderer;
import org.patryk3211.powergrid.compat.render.OldStyleBufferSource;

public class FactoryLightRenderer extends OldStyleBlockEntityRenderer<FactoryLightBlockEntity> {
    public FactoryLightRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void render(FactoryLightBlockEntity be, float partialTicks, PoseStack matrices, OldStyleBufferSource consumer, int light, int overlay) {
        var bulbState = be.getBulbState();
        if (bulbState == null || bulbState.isBurned())
            return;

        var state = be.getBlockState();
        var part = state.getValue(FactoryLightBlock.PART);
        int rotation = 0;
        PartialModel lightModel = switch (part) {
            case 0 -> ModdedPartialModels.FL_RAYS_SINGLE;
            case 1 -> ModdedPartialModels.FL_RAYS_FRONT;
            case 2 -> ModdedPartialModels.FL_RAYS_CENTER;
            case 3 -> ModdedPartialModels.FL_RAYS_BACK;
            case 4 -> {
                rotation = 90;
                yield ModdedPartialModels.FL_RAYS_FRONT;
            }
            case 5 -> {
                rotation = 90;
                yield ModdedPartialModels.FL_RAYS_CENTER;
            }
            case 6 -> {
                rotation = 90;
                yield ModdedPartialModels.FL_RAYS_BACK;
            }
            default -> throw new IllegalStateException();
        };
        int a = (int) (bulbState.getAlpha() * 255);
        if (a > 0) {
            var vba = consumer.getBuffer(ModdedRenderLayers.getAdditive());
            var lightBuffer = CachedBuffers.partial(lightModel, state);
            lightBuffer
                    .light(light)
                    .rotateYCenteredDegrees(rotation)
                    .color(a, a, a, 255);
            consumer.defer(lightBuffer, matrices.last(), ModdedRenderLayers.getAdditive());
        }
    }
}
