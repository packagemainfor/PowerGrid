package org.patryk3211.powergrid.electricity.particles;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.particle.SingleQuadParticle.Layer;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class ZapRenderState extends QuadParticleRenderState {
    public record Segment(float x1, float y1, float z1, float x2, float y2, float z2,
                          Vec3 cross1, Vec3 cross2, int color) {
    }

    private final List<Segment> segments = new ArrayList<>();

    public ZapRenderState() {
        // Register the layer so the particle group submits it; the storage itself stays empty
        // because the geometry is written by buildLayer below.
        add(ZapParticleGroup.LAYER, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
    }

    public void addSegment(float x1, float y1, float z1, float x2, float y2, float z2,
                           Vec3 cross1, Vec3 cross2, int color) {
        segments.add(new Segment(x1, y1, z1, x2, y2, z2, cross1, cross2, color));
    }

    @Override
    public void clear() {
        super.clear();
        segments.clear();
    }

    @Override
    public void buildLayer(Layer layer, VertexConsumer buffer) {
        if (layer != ZapParticleGroup.LAYER) {
            super.buildLayer(layer, buffer);
            return;
        }
        for (var segment : segments) {
            renderQuad(buffer, segment, segment.cross1());
            renderQuad(buffer, segment, segment.cross2());
        }
    }

    private static void renderQuad(VertexConsumer buffer, Segment segment, Vec3 cross) {
        vertex(buffer, segment.x1() + (float) cross.x, segment.y1() + (float) cross.y, segment.z1() + (float) cross.z, segment.color());
        vertex(buffer, segment.x1() - (float) cross.x, segment.y1() - (float) cross.y, segment.z1() - (float) cross.z, segment.color());
        vertex(buffer, segment.x2() - (float) cross.x, segment.y2() - (float) cross.y, segment.z2() - (float) cross.z, segment.color());
        vertex(buffer, segment.x2() + (float) cross.x, segment.y2() + (float) cross.y, segment.z2() + (float) cross.z, segment.color());
    }

    private static void vertex(VertexConsumer buffer, float x, float y, float z, int color) {
        buffer.addVertex(x, y, z)
                .setUv(0.5f, 0.5f)
                .setColor(color)
                .setLight(LightCoordsUtil.FULL_BRIGHT);
    }
}
