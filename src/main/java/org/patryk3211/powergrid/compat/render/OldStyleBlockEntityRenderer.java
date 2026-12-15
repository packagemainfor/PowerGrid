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
 * Runs the pre-26.2 renderer body during render-state extraction, feeding it the
 * {@link OldStyleBufferSource} bridge, and submits the recorded geometry afterwards.
 * This mirrors the 26.2 split so SuperByteBuffer usage stays in the intended phase.
 */
public abstract class OldStyleBlockEntityRenderer<T extends BlockEntity> implements BlockEntityRenderer<T, OldStyleBlockEntityRenderState> {
    public OldStyleBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public OldStyleBlockEntityRenderState createRenderState() {
        return new OldStyleBlockEntityRenderState();
    }

    @Override
    @SuppressWarnings("unchecked")
    public void extractRenderState(T be, OldStyleBlockEntityRenderState state, float partialTick, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderState.extractBase(be, state, crumblingOverlay);
        state.blockEntity = be;
        state.partialTick = partialTick;
        var buffers = new OldStyleBufferSource();
        render((T) state.blockEntity, partialTick, new PoseStack(), buffers, state.lightCoords, OverlayTexture.NO_OVERLAY);
        state.buffers = buffers;
    }

    @Override
    public void submit(OldStyleBlockEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
                       CameraRenderState camera) {
        if (state.buffers == null)
            return;
        state.buffers.flush(poseStack, collector);
        state.buffers = null;
    }

    protected abstract void render(T be, float partialTick, PoseStack poseStack, OldStyleBufferSource buffer,
                                   int light, int overlay);
}
