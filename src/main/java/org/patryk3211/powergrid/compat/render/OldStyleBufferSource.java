package org.patryk3211.powergrid.compat.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Stand-in for the removed {@code MultiBufferSource}: renderer bodies keep calling
 * {@code getBuffer(RenderType)}, and the recorded geometry is submitted in one batch by
 * {@link #flush(PoseStack, SubmitNodeCollector)}.
 */
public class OldStyleBufferSource {
    private final Map<RenderType, OldStyleVertexConsumer> buffers = new LinkedHashMap<>();

    public VertexConsumer getBuffer(RenderType type) {
        return buffers.computeIfAbsent(type, OldStyleVertexConsumer::new);
    }

    public void flush(PoseStack poseStack, SubmitNodeCollector collector) {
        for (OldStyleVertexConsumer consumer : buffers.values()) {
            var vertices = consumer.vertices();
            if (vertices.isEmpty())
                continue;
            collector.submitCustomGeometry(poseStack, consumer.type(), (pose, buffer) -> {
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
        buffers.clear();
    }
}
