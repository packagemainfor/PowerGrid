package org.patryk3211.powergrid.electricity.wire;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.patryk3211.powergrid.compat.render.WireGeometry;
import org.patryk3211.powergrid.compat.render.WireRenderState;

@Environment(EnvType.CLIENT)
public class BlockWireRenderer extends EntityRenderer<BlockWireEntity, WireRenderState> {
    public BlockWireRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public WireRenderState createRenderState() {
        return new WireRenderState();
    }

    @Override
    public void extractRenderState(BlockWireEntity entity, WireRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.segments.clear();
        if (entity.isOverheated())
            return;

        var currentPos = Vec3.ZERO;
        var pos = org.patryk3211.powergrid.compat.sable.SableCompanion.INSTANCE.projectOutOfSubLevel(entity.level(), entity.position());

        boolean first = true;
        for (var segment : entity.segments) {
            float length = segment.length();
            if (first) {
                currentPos = Vec3.ZERO.relative(segment.direction, -1 / 16f);
                length += 1 / 16f;
                first = false;
            }
            var normal = segment.direction.getUnitVec3i();
            var newPos = currentPos.add(normal.getX() * length, normal.getY() * length, normal.getZ() * length);

            int calcLight = 0;
            for (var dir : Direction.values()) {
                if (dir.getAxis() == segment.direction.getAxis())
                    continue;
                var n = dir.getUnitVec3i();
                var blockPos = BlockPos.containing(
                        newPos.x + pos.x + n.getX() / 16f,
                        newPos.y + pos.y + n.getY() / 16f,
                        newPos.z + pos.z + n.getZ() / 16f
                );
                var blockLight = entity.level().getBrightness(LightLayer.BLOCK, blockPos);
                var skyLight = entity.level().getBrightness(LightLayer.SKY, blockPos);
                var newLight = LightCoordsUtil.pack(blockLight, skyLight);
                if (newLight > calcLight)
                    calcLight = newLight;
            }

            state.segments.add(new WireGeometry.Segment(currentPos, segment.direction, length, calcLight));
            currentPos = newPos;
        }

        state.texture = entity.getWireEntry().texture();
        state.color = entity.getColor() | 0xFF000000;
        state.thickness = entity.getWireEntry().wireThickness();
        state.seed = entity.getId();
    }

    @Override
    public void submit(WireRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.segments.isEmpty() || state.texture == null)
            return;
        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(state.texture), (pose, buffer) -> {
            for (var segment : state.segments) {
                WireGeometry.renderSegment(pose, buffer, segment.light(), state.color,
                        segment.start(), segment.direction(), state.thickness, segment.length(), state.seed);
            }
        });
    }
}
