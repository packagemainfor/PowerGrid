package org.patryk3211.powergrid.electricity.particles;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.patryk3211.powergrid.compat.sable.SableCompanion;

import java.util.ArrayList;
import java.util.List;

public class ZapParticle extends Particle {
    private final Vec3 delta;
    private final Vec3 cross1;
    private final Vec3 cross2;
    private final boolean anchorEnd;
    private final int segmentCount;
    private final float factorMultiplier;

    private final List<Segment> segments = new ArrayList<>();
    private final float red = 0.5f, green = 0.5f, blue = 0.5f, alpha = 1.0f;

    @Nullable
    private final Object sublevel;

    public record Segment(Vec3 a, Vec3 b) {
    }

    public ZapParticle(ZapParticleData data, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
        super(world, x, y, z, velocityX, velocityY, velocityZ);
        sublevel = SableCompanion.INSTANCE.getContainingClient(new Vec3(x, y, z));
        Vec3 end = data.getEnd();
        anchorEnd = data.isAnchored();
        lifetime = data.getLife();
        segmentCount = data.getSegmentCount();
        factorMultiplier = data.getFactor();

        delta = new Vec3(end.x - this.x, end.y - this.y, end.z - this.z);
        var vec = new Vec3(1 - delta.x, 1 - delta.y, 1 - delta.z);
        cross1 = vec.cross(delta).normalize().scale(0.02);
        cross2 = cross1.cross(delta).normalize().scale(0.02);

        double radius = delta.length();
        setBoundingBox(AABB.ofSize(new Vec3(x, y, z), radius, radius, radius));

        makeNewSegments();
    }

    public void addSegment(Vec3 pos1, Vec3 pos2) {
        segments.add(new Segment(pos1, pos2));
    }

    public void addSegment(double x1, double y1, double z1, double x2, double y2, double z2) {
        segments.add(new Segment(new Vec3(x1, y1, z1), new Vec3(x2, y2, z2)));
    }

    public void makeNewSegments() {
        segments.clear();
        var pos = new Vec3(this.x, this.y, this.z);
        var straightPos = pos;
        var segmentCount = this.segmentCount == -1 ? Math.max((int) (delta.length() / 0.5f), 3) : this.segmentCount;
        var segmentVector = delta.scale(1.0 / segmentCount);
        var segmentLength = delta.length() / segmentCount;
        double totalLength = delta.length();
        for (int i = 0; i < segmentCount; ++i) {
            var straightEndPos = segmentVector.add(straightPos);
            var endPos = segmentVector.add(pos);
            endPos = endPos
                    .add(cross1.scale((random.nextFloat() - 0.5f) * totalLength * 50))
                    .add(cross2.scale((random.nextFloat() - 0.5f) * totalLength * 50));
            var middle = segmentCount / 2;
            double factor;
            if (anchorEnd) {
                factor = 1.0 - ((double) Math.abs(middle - i - 1) / (middle + 1));
            } else {
                factor = (double) i / middle;
            }
            factor *= factorMultiplier;
            double invFactor = 1.0f - factor;
            endPos = endPos.scale(factor).add(straightEndPos.x * invFactor, straightEndPos.y * invFactor, straightEndPos.z * invFactor);

            addSegment(pos, endPos);
            if (i != 0 && random.nextFloat() < 0.2f) {
                var x = (random.nextFloat() - 0.5) * segmentLength * 2;
                var y = (random.nextFloat() - 0.5) * segmentLength * 2;
                var z = (random.nextFloat() - 0.5) * segmentLength * 2;
                addSegment(pos.x, pos.y, pos.z, pos.x + x, pos.y + y, pos.z + z);
                if (random.nextFloat() < 0.2f) {
                    var x2 = x + (random.nextFloat() - 0.5);
                    var y2 = y + (random.nextFloat() - 0.5);
                    var z2 = z + (random.nextFloat() - 0.5);
                    addSegment(pos.x + x, pos.y + y, pos.z + z, pos.x + x2, pos.y + y2, pos.z + z2);
                }
            }
            straightPos = straightEndPos;
            pos = endPos;
        }
    }

    @Override
    public void tick() {
        if (age++ >= lifetime) {
            remove();
        } else {
            makeNewSegments();
        }
    }

    public void extract(ZapRenderState state, Camera camera, float tickDelta) {
        var camPos = camera.position();
        var pose = sublevel != null
                ? ((org.patryk3211.powergrid.compat.sable.ClientSubLevelAccess) sublevel).renderPose(tickDelta)
                : null;
        int argbColor = ((int) (alpha * 255) << 24) | ((int) (red * 255) << 16) | ((int) (green * 255) << 8) | (int) (blue * 255);
        for (var segment : segments) {
            var a = segment.a();
            var b = segment.b();
            if (pose != null) {
                a = pose.transformPosition(a);
                b = pose.transformPosition(b);
            }
            state.addSegment(
                    (float) (a.x - camPos.x), (float) (a.y - camPos.y), (float) (a.z - camPos.z),
                    (float) (b.x - camPos.x), (float) (b.y - camPos.y), (float) (b.z - camPos.z),
                    cross1, cross2, argbColor);
        }
    }

    @Override
    public ParticleRenderType getGroup() {
        return ZapParticleGroup.SHEET;
    }

    public static class Factory implements ParticleProvider<ZapParticleData> {
        @Override
        public Particle createParticle(ZapParticleData data, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, RandomSource random) {
            return new ZapParticle(data, world, x, y, z, velocityX, velocityY, velocityZ);
        }
    }
}
