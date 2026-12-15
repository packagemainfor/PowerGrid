/*
 * Copyright 2025 patryk3211
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.patryk3211.powergrid.electricity.wire.powercord;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.catnip.theme.Color;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.patryk3211.powergrid.collections.ModdedPartialModels;
import org.patryk3211.powergrid.compat.render.WireGeometry;
import org.patryk3211.powergrid.compat.render.WireRenderState;
import org.patryk3211.powergrid.electricity.wire.IWireEndpoint;

import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public class CordRenderer<T extends CordEntity> extends EntityRenderer<T, CordRenderer.CordRenderState> {
    public CordRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public CordRenderState createRenderState() {
        return new CordRenderState();
    }

    @Override
    public void extractRenderState(T entity, CordRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.curvedSegments.clear();
        state.plugs.clear();
        state.bulbs.clear();
        state.glows.clear();
        state.partialTick = partialTick;
        if(entity.curveParams == null)
            return;
        if(entity.isOverheated())
            return;

        var curve = entity.curveParams;
        float thicknessOffset = entity.getId() / 16f;
        int color = Color.mixColors(
                entity.getColor() | 0xFF000000,
                0xFFFF0000,
                (float) Math.max(0, (curve.L - entity.placedLength) * entity.overlayTicks / 20f));

        var world = entity.level();
        var pos = entity.position();
        float segmentSize = 0.5f;
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if(player != null && org.patryk3211.powergrid.collections.ModdedConfigs.client().wireLOD.get()) {
            double distanceSqr = player.position().distanceToSqr(pos);
            if(distanceSqr > 64 * 64)
                segmentSize = 3.0f;
            else if(distanceSqr > 32 * 32)
                segmentSize = 1.5f;
        }
        curve.runForSegments((x1, y1, z1, x2, y2, z2, offset, length, first, last) -> {
            var blockPos = BlockPos.containing((x1 + x2) * 0.5 + pos.x, (y1 + y2) * 0.5 + pos.y, (z1 + z2) * 0.5 + pos.z);
            var sky = world.getBrightness(LightLayer.SKY, blockPos);
            var block = world.getBrightness(LightLayer.BLOCK, blockPos);
            int light = LightCoordsUtil.pack(block, sky);
            if(first)
                addPlug(state, world, entity.getEndpoint1(), x1, y1, z1, light);
            if(last)
                addPlug(state, world, entity.getEndpoint2(), x2, y2, z2, light);
            segmentRenderHook(entity, state, x1, y1, z1, x2, y2, z2, offset, length, first, last, light);
            state.curvedSegments.add(new WireGeometry.CurvedSegment(
                    x1, y1, z1, x2, y2, z2,
                    curve.cross1, curve.cross2,
                    light, (float) length, (float) offset));
        }, segmentSize);

        state.texture = entity.getWireEntry().texture();
        state.color = color;
        state.thickness = curve.thickness;
        state.thicknessOffset = thicknessOffset;
    }

    private void addPlug(CordRenderState state, Level world, IWireEndpoint endpoint,
                         double x, double y, double z, int light) {
        Direction facing = null;
        BlockPos plugPos = null;
        if(endpoint instanceof SocketEndpoint socket) {
            plugPos = socket.getPosition();
            facing = socket.getFacing(world);
        } else if(endpoint instanceof AutoCordEndpoint auto) {
            plugPos = auto.getPosition();
            var plugFacing = auto.getPlugFacing();
            if(plugFacing != null)
                facing = plugFacing.getOpposite();
        }
        if(facing == null || plugPos == null)
            return;
        switch(facing) {
            case NORTH -> z -= 3 / 16f;
            case SOUTH -> z += 3 / 16f;
            case WEST -> x -= 3 / 16f;
            case EAST -> x += 3 / 16f;
            case DOWN -> y -= 3 / 16f;
            case UP -> y += 3 / 16f;
        }
        var model = CachedBuffers.partial(ModdedPartialModels.PLUG, world.getBlockState(plugPos));
        state.plugs.add(model
                .light(light)
                .translate((float) x, (float) y, (float) z)
                .transform(CachedBuffers.rotateToFace(facing))
                .extractRenderState());
    }

    protected void segmentRenderHook(T entity, CordRenderState state,
                                     double x1, double y1, double z1, double x2, double y2, double z2,
                                     double offset, double length, boolean first, boolean last, int light) {
    }

    @Override
    public void submit(CordRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if(!state.curvedSegments.isEmpty() && state.texture != null) {
            collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(state.texture), (pose, buffer) -> {
                for(var segment : state.curvedSegments) {
                    WireGeometry.renderCurvedSegment(pose, buffer, segment, state.color,
                            state.thickness, state.thicknessOffset);
                }
            });
        }
        for(var plug : state.plugs)
            plug.submit(poseStack, collector);
        submitExtras(state, poseStack, collector);
    }

    protected void submitExtras(CordRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
    }

    public static class CordRenderState extends WireRenderState {
        public final List<SuperByteBufferRenderState> plugs = new ArrayList<>();
        public final List<Bulb> bulbs = new ArrayList<>();
        public final List<Bulb> glows = new ArrayList<>();
        public float partialTick;
    }

    public record Bulb(double x, double y, double z, int light, int color) {
    }
}
