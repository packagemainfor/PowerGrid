package org.patryk3211.powergrid.compat.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;

import java.util.ArrayList;
import java.util.List;

/**
 * Records the vertices written by the pre-26.2 renderer bodies so they can be replayed into the
 * 26.2 {@code SubmitNodeCollector} by {@link OldStyleBufferSource}. Positions are already
 * transformed by the caller's pose (the old code applied it when writing the vertex).
 */
public class OldStyleVertexConsumer implements VertexConsumer {
    public record Vertex(float x, float y, float z,
                         boolean hasColor, int r, int g, int b, int a,
                         boolean hasUv, float u, float v,
                         boolean hasOverlay, int overlayU, int overlayV,
                         boolean hasLight, int lightU, int lightV,
                         boolean hasNormal, float nx, float ny, float nz) {
    }

    private final RenderType type;
    private final List<Vertex> vertices = new ArrayList<>();

    private boolean started;
    private float x, y, z;
    private boolean hasColor;
    private int r, g, b, a;
    private boolean hasUv;
    private float u, v;
    private boolean hasOverlay;
    private int overlayU, overlayV;
    private boolean hasLight;
    private int lightU, lightV;
    private boolean hasNormal;
    private float nx, ny, nz;

    public OldStyleVertexConsumer(RenderType type) {
        this.type = type;
    }

    public RenderType type() {
        return type;
    }

    public List<Vertex> vertices() {
        finishVertex();
        return vertices;
    }

    private void finishVertex() {
        if (!started)
            return;
        vertices.add(new Vertex(x, y, z,
                hasColor, r, g, b, a,
                hasUv, u, v,
                hasOverlay, overlayU, overlayV,
                hasLight, lightU, lightV,
                hasNormal, nx, ny, nz));
        started = false;
        hasColor = hasUv = hasOverlay = hasLight = hasNormal = false;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        finishVertex();
        started = true;
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        hasColor = true;
        this.r = r;
        this.g = g;
        this.b = b;
        this.a = a;
        return this;
    }

    @Override
    public VertexConsumer setColor(int color) {
        return setColor(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, color >>> 24);
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        hasUv = true;
        this.u = u;
        this.v = v;
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        hasOverlay = true;
        overlayU = u;
        overlayV = v;
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        hasLight = true;
        lightU = u;
        lightV = v;
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        hasNormal = true;
        nx = x;
        ny = y;
        nz = z;
        return this;
    }

    @Override
    public VertexConsumer setLineWidth(float width) {
        return this;
    }
}
