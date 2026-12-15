package org.patryk3211.powergrid.electricity.wire;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.theme.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.LightLayer;
import org.patryk3211.powergrid.compat.render.WireGeometry;
import org.patryk3211.powergrid.compat.render.WireRenderState;

@Environment(EnvType.CLIENT)
public class HangingWireRenderer extends EntityRenderer<HangingWireEntity, WireRenderState> {
    public HangingWireRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public WireRenderState createRenderState() {
        return new WireRenderState();
    }

    @Override
    public void extractRenderState(HangingWireEntity entity, WireRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.curvedSegments.clear();
        if (entity.curveParams == null)
            return;
        if (entity.isOverheated())
            return;

        CurveParameters rp = entity.curveParams;
        float thicknessOffset = entity.getId() / 16f;
        int color = Color.mixColors(
                entity.getColor() | 0xFF000000,
                0xFFFF0000,
                (float) Math.max(0, (rp.L - entity.placedLength) * entity.overlayTicks / 20f));

        var world = entity.level();
        var pos = org.patryk3211.powergrid.compat.sable.SableCompanion.INSTANCE.projectOutOfSubLevel(world, entity.position());
        float segmentSize = 0.5f;
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if(player != null && org.patryk3211.powergrid.collections.ModdedConfigs.client().wireLOD.get()) {
            double distanceSqr = player.position().distanceToSqr(pos);
            if(distanceSqr > 64 * 64)
                segmentSize = 3.0f;
            else if(distanceSqr > 32 * 32)
                segmentSize = 1.5f;
        }
        rp.runForSegments((x1, y1, z1, x2, y2, z2, offset, length) -> {
            var blockPos = BlockPos.containing((x1 + x2) * 0.5 + pos.x, (y1 + y2) * 0.5 + pos.y, (z1 + z2) * 0.5 + pos.z);
            var sky = world.getBrightness(LightLayer.SKY, blockPos);
            var block = world.getBrightness(LightLayer.BLOCK, blockPos);
            state.curvedSegments.add(new WireGeometry.CurvedSegment(
                    x1, y1, z1, x2, y2, z2,
                    rp.cross1, rp.cross2,
                    LightCoordsUtil.pack(block, sky),
                    (float) length, (float) offset));
        }, segmentSize);

        state.texture = entity.getWireEntry().texture();
        state.color = color;
        state.thickness = rp.thickness;
        state.thicknessOffset = thicknessOffset;
    }

    @Override
    public void submit(WireRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.curvedSegments.isEmpty() || state.texture == null)
            return;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(state.texture), (pose, buffer) -> {
            for (var segment : state.curvedSegments) {
                WireGeometry.renderCurvedSegment(pose, buffer, segment, state.color, state.thickness, state.thicknessOffset);
            }
        });
    }
}
