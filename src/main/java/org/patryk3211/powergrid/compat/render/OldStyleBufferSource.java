package org.patryk3211.powergrid.compat.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.zurrtum.create.client.catnip.render.SuperByteBuffer;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Stand-in for the removed {@code MultiBufferSource}: renderer bodies keep calling
 * {@code getBuffer(RenderType)}, and the recorded geometry is submitted in one batch by
 * {@link #flush(PoseStack, SubmitNodeCollector)}. SuperByteBuffer geometry is extracted here and
 * submitted through the 26.2 API instead of the removed {@code renderInto} path.
 */
public class OldStyleBufferSource {
    private sealed interface Draw permits VertexDraw, StateDraw {
    }

    private record VertexDraw(OldStyleVertexConsumer consumer) implements Draw {
    }

    private record StateDraw(SuperByteBufferRenderState state, PoseStack.Pose pose) implements Draw {
    }

    private final Map<RenderType, List<Draw>> buffers = new LinkedHashMap<>();
    private OldStyleVertexConsumer current;
    private RenderType currentType;

    public VertexConsumer getBuffer(RenderType type) {
        if (current == null || currentType != type) {
            current = new OldStyleVertexConsumer(type);
            currentType = type;
            buffers.computeIfAbsent(type, t -> new ArrayList<>()).add(new VertexDraw(current));
        }
        return current;
    }

    /**
     * Records a SuperByteBuffer for submission with {@code type} at flush time.
     */
    public void defer(SuperByteBuffer buffer, PoseStack.Pose pose, RenderType type) {
        current = null;
        currentType = null;
        buffers.computeIfAbsent(type, t -> new ArrayList<>())
                .add(new StateDraw(buffer.extractRenderState(), pose.copy()));
    }

    public void flush(PoseStack poseStack, SubmitNodeCollector collector) {
        for (var entry : buffers.entrySet()) {
            var type = entry.getKey();
            for (var draw : entry.getValue()) {
                switch (draw) {
                    case VertexDraw(OldStyleVertexConsumer consumer) -> {
                        var vertices = consumer.vertices();
                        if (vertices.isEmpty())
                            continue;
                        collector.submitCustomGeometry(poseStack, type, (pose, buffer) -> {
                            for (var vertex : vertices) {
                                buffer.addVertex(vertex.x(), vertex.y(), vertex.z());
                                if (vertex.hasColor())
                                    buffer.setColor(vertex.r(), vertex.g(), vertex.b(), vertex.a());
                                if (vertex.hasUv())
                                    buffer.setUv(vertex.u(), vertex.v());
                                if (vertex.hasOverlay())
                                    buffer.setUv1(vertex.overlayU(), vertex.overlayV());
                                if (vertex.hasLight())
                                    buffer.setUv2(vertex.lightU(), vertex.lightV());
                                if (vertex.hasNormal())
                                    buffer.setNormal(vertex.nx(), vertex.ny(), vertex.nz());
                            }
                        });
                    }
                    case StateDraw(SuperByteBufferRenderState state, PoseStack.Pose pose) -> {
                        poseStack.pushPose();
                        SuperByteBuffer.mul(poseStack.last(), pose);
                        state.submit(type, poseStack, collector);
                        poseStack.popPose();
                    }
                }
            }
        }
        buffers.clear();
        current = null;
        currentType = null;
    }
}
