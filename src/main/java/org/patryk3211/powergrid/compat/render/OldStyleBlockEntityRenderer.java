package org.patryk3211.powergrid.compat.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Runs the pre-26.2 renderer body at submit time, feeding it the {@link OldStyleBufferSource}
 * bridge. Keeps the ported renderer logic identical to the 1.21.1 originals.
 */
public abstract class OldStyleBlockEntityRenderer<T extends BlockEntity> implements BlockEntityRenderer<T, OldStyleBlockEntityRenderState> {
    public OldStyleBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public OldStyleBlockEntityRenderState createRenderState() {
        return new OldStyleBlockEntityRenderState();
    }

    @Override
    public void extractRenderState(T be, OldStyleBlockEntityRenderState state, float partialTick, Vec3 cameraPos,
                                   ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderState.extractBase(be, state, crumblingOverlay);
        state.blockEntity = be;
        state.partialTick = partialTick;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void submit(OldStyleBlockEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                       CameraRenderState camera) {
        if (state.blockEntity == null)
            return;
        var buffers = new OldStyleBufferSource();
        render((T) state.blockEntity, state.partialTick, poseStack, buffers, state.lightCoords, OverlayTexture.NO_OVERLAY);
        buffers.flush(poseStack, collector);
    }

    protected abstract void render(T be, float partialTick, PoseStack poseStack, OldStyleBufferSource buffer,
                                   int light, int overlay);
}
