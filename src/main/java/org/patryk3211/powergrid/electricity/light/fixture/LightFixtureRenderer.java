package org.patryk3211.powergrid.electricity.light.fixture;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.PonderRenderTypes;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import org.patryk3211.powergrid.collections.ModdedRenderLayers;
import org.patryk3211.powergrid.compat.render.OldStyleBlockEntityRenderer;
import org.patryk3211.powergrid.compat.render.OldStyleBufferSource;

public class LightFixtureRenderer extends OldStyleBlockEntityRenderer<LightFixtureBlockEntity> {
    public LightFixtureRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void render(LightFixtureBlockEntity be, float partialTicks, PoseStack matrices, OldStyleBufferSource consumer, int light, int overlay) {
        var bulbState = be.getBulbState();
        if (bulbState == null)
            return;

        var state = be.getBlockState();
        var facing = state.getValue(LightFixtureBlock.FACING);

        var vb = consumer.getBuffer(PonderRenderTypes.getEntityBlockCutout());
        var model = bulbState.getModel();
        if (model == null)
            return;
        var buffer = CachedBuffers.partial(model, state);
        var rotated = rotateToFacing(buffer, facing)
                .translate(((LightFixtureBlock) state.getBlock()).modelOffset)
                .light(light);
        consumer.defer(rotated, matrices.last(), PonderRenderTypes.getEntityBlockCutout());

        var color = bulbState.getColor();
        int r = 255, g = 255, b = 255;
        if (color != null) {
            vb = consumer.getBuffer(PonderRenderTypes.getEntityBlockTranslucent());
            var bulbBuffer = CachedBuffers.partial(bulbState.getDyedBulb(), state);
            var texDif = color.getTextureDiffuseColor();
            // Basic port of getTextureDiffuseColors
            r = (texDif & 0xFF0000) >> 16;
            g = (texDif & 0xFF00) >> 8;
            b = (texDif & 0xFF) >> 0;
            rotateToFacing(bulbBuffer, facing)
                    .color(r, g, b, 255)
                    .translate(((LightFixtureBlock) state.getBlock()).modelOffset)
                    .light(light);
            consumer.defer(bulbBuffer, matrices.last(), PonderRenderTypes.getEntityBlockTranslucent());
        }

        if (bulbState.isBurned())
            return;

        float a = bulbState.getAlpha();
        if (a > 0) {
            var vba = consumer.getBuffer(ModdedRenderLayers.getAdditive());
            var lightModel = bulbState.getLightModel();
            var lightBuffer = CachedBuffers.partial(lightModel, state);
            rotateToFacing(lightBuffer, facing)
                    .translate(((LightFixtureBlock) state.getBlock()).modelOffset)
                    .light(light)
                    .color((int) (a * r), (int) (a * g), (int) (a * b), 255);
            consumer.defer(lightBuffer, matrices.last(), ModdedRenderLayers.getAdditive());
        }
    }

    public SuperByteBuffer rotateToFacing(SuperByteBuffer buffer, Direction facing) {
        return switch (facing) {
            case UP -> buffer;
            case DOWN -> buffer.rotateCentered((float) Math.PI, Direction.EAST);
            default -> {
                buffer.rotateCentered((float) Math.PI * 0.5f, Direction.EAST);
                yield buffer.rotateCentered((float) ((facing.toYRot()) / 180f * Math.PI), Direction.SOUTH);
            }
        };
    }
}
