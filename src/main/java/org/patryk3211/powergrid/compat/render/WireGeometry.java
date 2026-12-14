package org.patryk3211.powergrid.compat.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/**
 * Drawing helpers for wire entities, ported from the pre-26.2 entity renderers.
 */
public final class WireGeometry {
    public record Segment(Vec3 start, Direction direction, float length, int light) {
    }

    public record CurvedSegment(double x1, double y1, double z1, double x2, double y2, double z2,
                                Vec3 cross1, Vec3 cross2, int light, float uvLength, float lengthOffset) {
    }

    private WireGeometry() {
    }

    private static void vertex(PoseStack.Pose matrix, VertexConsumer buffer,
                               double x, double y, double z,
                               float u, float v,
                               float xn, float yn, float zn,
                               int color, int light) {
        buffer.addVertex(matrix, (float) x, (float) y, (float) z)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                .setUv2(light & 65535, light >> 16 & 65535)
                .setNormal(matrix, xn, yn, zn);
    }

    public static void renderSegment(PoseStack.Pose pose, VertexConsumer buffer, int light, int color,
                                     Vec3 start, Direction dir, float thickness, float length, int uvOffset) {
        thickness *= 1.01f;
        if (dir.getAxisDirection() == Direction.AxisDirection.NEGATIVE) {
            length *= -1;
            thickness *= -1;
        }

        uvOffset = uvOffset % 16;
        float u0 = uvOffset / 16f, v0 = uvOffset / 16f, t0 = uvOffset / 16f;
        float u1 = thickness + uvOffset / 16f, v1 = thickness + uvOffset / 16f, t1 = thickness + uvOffset / 16f;

        var matrix = pose.copy();
        double x1 = start.x - thickness / 2;
        double y1 = start.y - thickness / 2;
        double z1 = start.z - thickness / 2;
        matrix.translate((float) x1, (float) y1, (float) z1);
        x1 = y1 = z1 = 0;

        double x2 = 0, y2 = 0, z2 = 0;
        switch (dir.getAxis()) {
            case X -> {
                thickness *= 0.995;
                x1 += thickness;
                x2 = length - thickness;
                u0 = 0;
                u1 = Math.abs(length);
            }
            case Y -> {
                y1 += thickness;
                y2 = length - thickness;
                v0 = 0;
                v1 = Math.abs(length);
            }
            case Z -> {
                thickness *= 1.005;
                z1 += thickness;
                z2 = length - thickness;
                t0 = 0;
                t1 = Math.abs(length);
            }
        }

        x2 += x1 + thickness;
        y2 += y1 + thickness;
        z2 += z1 + thickness;

        if (dir.getAxisDirection() == Direction.AxisDirection.NEGATIVE) {
            double xb = x1, yb = y1, zb = z1;
            x1 = x2;
            y1 = y2;
            z1 = z2;
            x2 = xb;
            y2 = yb;
            z2 = zb;
        }

        // Bottom face
        vertex(matrix, buffer, x1, y1, z1, t1, u0, 0, -1, 0, color, light);
        vertex(matrix, buffer, x2, y1, z1, t1, u1, 0, -1, 0, color, light);
        vertex(matrix, buffer, x2, y1, z2, t0, u1, 0, -1, 0, color, light);
        vertex(matrix, buffer, x1, y1, z2, t0, u0, 0, -1, 0, color, light);

        // Top face
        vertex(matrix, buffer, x1, y2, z1, t0, u1, 0, 1, 0, color, light);
        vertex(matrix, buffer, x1, y2, z2, t1, u1, 0, 1, 0, color, light);
        vertex(matrix, buffer, x2, y2, z2, t1, u0, 0, 1, 0, color, light);
        vertex(matrix, buffer, x2, y2, z1, t0, u0, 0, 1, 0, color, light);

        // West face
        vertex(matrix, buffer, x1, y1, z1, t0, v1, -1, 0, 0, color, light);
        vertex(matrix, buffer, x1, y1, z2, t1, v1, -1, 0, 0, color, light);
        vertex(matrix, buffer, x1, y2, z2, t1, v0, -1, 0, 0, color, light);
        vertex(matrix, buffer, x1, y2, z1, t0, v0, -1, 0, 0, color, light);

        // East face
        vertex(matrix, buffer, x2, y1, z1, t1, v0, 1, 0, 0, color, light);
        vertex(matrix, buffer, x2, y2, z1, t1, v1, 1, 0, 0, color, light);
        vertex(matrix, buffer, x2, y2, z2, t0, v1, 1, 0, 0, color, light);
        vertex(matrix, buffer, x2, y1, z2, t0, v0, 1, 0, 0, color, light);

        // North face
        vertex(matrix, buffer, x1, y1, z1, u0, v0, 0, 0, -1, color, light);
        vertex(matrix, buffer, x1, y2, z1, u0, v1, 0, 0, -1, color, light);
        vertex(matrix, buffer, x2, y2, z1, u1, v1, 0, 0, -1, color, light);
        vertex(matrix, buffer, x2, y1, z1, u1, v0, 0, 0, -1, color, light);

        // South face
        vertex(matrix, buffer, x1, y1, z2, u0, v0, 0, 0, 1, color, light);
        vertex(matrix, buffer, x2, y1, z2, u1, v0, 0, 0, 1, color, light);
        vertex(matrix, buffer, x2, y2, z2, u1, v1, 0, 0, 1, color, light);
        vertex(matrix, buffer, x1, y2, z2, u0, v1, 0, 0, 1, color, light);
    }

    public static void renderCurvedSegment(PoseStack.Pose pose, VertexConsumer buffer, CurvedSegment segment,
                                           int color, float thickness, float thicknessOffset) {
        double x1 = segment.x1(), y1 = segment.y1(), z1 = segment.z1();
        double x2 = segment.x2(), y2 = segment.y2(), z2 = segment.z2();
        var cross1 = segment.cross1();
        var cross2 = segment.cross2();
        int light = segment.light();
        float uvLength = segment.uvLength();
        float lengthOffset = segment.lengthOffset();

        quad(pose, buffer, light, color,
                x1 + cross1.x, y1 + cross1.y, z1 + cross1.z,
                x1 - cross2.x, y1 - cross2.y, z1 - cross2.z,
                x2 + cross1.x, y2 + cross1.y, z2 + cross1.z,
                x2 - cross2.x, y2 - cross2.y, z2 - cross2.z,
                cross1.x - cross2.x, cross1.y - cross2.y, cross1.z - cross2.z,
                thickness, thicknessOffset, uvLength, lengthOffset);
        quad(pose, buffer, light, color,
                x1 - cross1.x, y1 - cross1.y, z1 - cross1.z,
                x1 + cross2.x, y1 + cross2.y, z1 + cross2.z,
                x2 - cross1.x, y2 - cross1.y, z2 - cross1.z,
                x2 + cross2.x, y2 + cross2.y, z2 + cross2.z,
                cross2.x - cross1.x, cross2.y - cross1.y, cross2.z - cross1.z,
                thickness, thicknessOffset, uvLength, lengthOffset);
        quad(pose, buffer, light, color,
                x1 + cross2.x, y1 + cross2.y, z1 + cross2.z,
                x1 + cross1.x, y1 + cross1.y, z1 + cross1.z,
                x2 + cross2.x, y2 + cross2.y, z2 + cross2.z,
                x2 + cross1.x, y2 + cross1.y, z2 + cross1.z,
                cross1.x + cross2.x, cross1.y + cross2.y, cross1.z + cross2.z,
                thickness, thicknessOffset, uvLength, lengthOffset);
        quad(pose, buffer, light, color,
                x1 - cross2.x, y1 - cross2.y, z1 - cross2.z,
                x1 - cross1.x, y1 - cross1.y, z1 - cross1.z,
                x2 - cross2.x, y2 - cross2.y, z2 - cross2.z,
                x2 - cross1.x, y2 - cross1.y, z2 - cross1.z,
                -cross1.x - cross2.x, -cross1.y - cross2.y, -cross1.z - cross2.z,
                thickness, thicknessOffset, uvLength, lengthOffset);
        quad(pose, buffer, light, color,
                x1 + cross1.x, y1 + cross1.y, z1 + cross1.z,
                x1 + cross2.x, y1 + cross2.y, z1 + cross2.z,
                x1 - cross2.x, y1 - cross2.y, z1 - cross2.z,
                x1 - cross1.x, y1 - cross1.y, z1 - cross1.z,
                x1 - x2, y1 - y2, z1 - z2,
                thickness, thicknessOffset, thickness, thicknessOffset);
        quad(pose, buffer, light, color,
                x2 + cross1.x, y2 + cross1.y, z2 + cross1.z,
                x2 - cross2.x, y2 - cross2.y, z2 - cross2.z,
                x2 + cross2.x, y2 + cross2.y, z2 + cross2.z,
                x2 - cross1.x, y2 - cross1.y, z2 - cross1.z,
                x2 - x1, y2 - y1, z2 - z1,
                thickness, thicknessOffset, thickness, thicknessOffset);
    }

    private static void quad(PoseStack.Pose matrix, VertexConsumer buffer, int light, int color,
                             double x1, double y1, double z1, double x2, double y2, double z2,
                             double x3, double y3, double z3, double x4, double y4, double z4,
                             double nX, double nY, double nZ,
                             float vLen, float v0, float uLen, float u0) {
        var nLen = Math.sqrt(nX * nX + nY * nY + nZ * nZ);
        float nx = (float) (nX / nLen), ny = (float) (nY / nLen), nz = (float) (nZ / nLen);
        quadVertex(matrix, buffer, x1, y1, z1, u0, v0, nx, ny, nz, light, color);
        quadVertex(matrix, buffer, x2, y2, z2, u0, v0 + vLen, nx, ny, nz, light, color);
        quadVertex(matrix, buffer, x4, y4, z4, u0 + uLen, v0 + vLen, nx, ny, nz, light, color);
        quadVertex(matrix, buffer, x3, y3, z3, u0 + uLen, v0, nx, ny, nz, light, color);
    }

    private static void quadVertex(PoseStack.Pose matrix, VertexConsumer buffer,
                                   double x, double y, double z,
                                   float u, float v, float nx, float ny, float nz,
                                   int light, int color) {
        buffer.addVertex(matrix.pose(), (float) x, (float) y, (float) z)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                .setUv2(light & 65535, light >> 16 & 65535)
                .setNormal(matrix, nx, ny, nz);
    }
}
