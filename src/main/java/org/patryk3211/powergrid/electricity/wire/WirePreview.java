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
package org.patryk3211.powergrid.electricity.wire;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.AllSpecialTextures;
import com.zurrtum.create.client.catnip.animation.AnimationTickHolder;
import com.zurrtum.create.client.catnip.outliner.Outliner;
import com.zurrtum.create.catnip.data.Pair;
import com.zurrtum.create.catnip.theme.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.patryk3211.powergrid.collections.ModdedDataComponents;
import org.patryk3211.powergrid.compat.render.OldStyleBufferSource;
import org.patryk3211.powergrid.compat.render.WireGeometry;
import org.patryk3211.powergrid.compat.sable.SableCompanion;
import org.patryk3211.powergrid.compat.sable.SableUtils;
import org.patryk3211.powergrid.electricity.base.IElectric;
import org.patryk3211.powergrid.electricity.base.ITerminalPlacement;
import org.patryk3211.powergrid.electricity.wire.powercord.ICordEndpoint;
import org.patryk3211.powergrid.electricity.wire.registry.WireItemEntry;
import org.patryk3211.powergrid.electricity.wire.registry.WireRegistry;
import org.patryk3211.powergrid.utility.BlockTrace;
import org.patryk3211.powergrid.utility.Lang;
import org.patryk3211.powergrid.utility.PlacementOverlay;

@Environment(EnvType.CLIENT)
public class WirePreview {
    private static final boolean DEBUG_BLOCK_TRACING = false;
    public static final Object outlineSlot = new Object();

    private static int renderPath = 0;
    private static ICordEndpoint renderedCordEndpoint;
    private static WireItemEntry renderedItem;
    private static Pair<BlockTrace.TraceState, BlockTrace.TraceResult> renderedTrace;
    private static Vec3 renderedPos1, renderedPos2;
    private static int renderedColor;

    @Nullable
    public static ItemStack getUsedWireStack(Player player) {
        var stack1 = player.getMainHandItem();
        var stack2 = player.getOffhandItem();
        if (stack1 != null && IWire.isWire(player.level(), stack1.getItem()) && stack1.has(ModdedDataComponents.CONNECTION_DATA.get())) {
            return stack1;
        } else if (stack2 != null && IWire.isWire(player.level(), stack2.getItem()) && stack2.has(ModdedDataComponents.CONNECTION_DATA.get())) {
            return stack2;
        } else {
            return null;
        }
    }

    public static void tick() {
        renderPath = 0;
        var player = Minecraft.getInstance().player;
        if (player == null)
            return;
        ItemStack wireStack = getUsedWireStack(player);
        if (wireStack == null)
            return;
        if (!IWire.isWire(player.level(), wireStack.getItem()))
            return;
        renderedItem = WireRegistry.forItem(player.level(), wireStack.getItem());
        if (IWire.isCord(player.level(), wireStack.getItem())) {
            var endpoint = wireStack.getOrDefault(ModdedDataComponents.CONNECTION_DATA.get(), WireConnection.EMPTY).endpoint();
            if (!(endpoint instanceof ICordEndpoint cordEndpoint))
                return;
            renderedCordEndpoint = cordEndpoint;
            renderPath = 3;
            return;
        }
        var target = Minecraft.getInstance().hitResult;
        if (target == null)
            return;
        if (target.getType() != HitResult.Type.BLOCK) {
            if (target.getType() == HitResult.Type.ENTITY) {
                var entityHit = (EntityHitResult) target;
                if (!(entityHit.getEntity() instanceof BlockWireEntity)) {
                    return;
                }
            } else {
                return;
            }
        }

        var endpoint = wireStack.getOrDefault(ModdedDataComponents.CONNECTION_DATA.get(), WireConnection.EMPTY).endpoint();
        if (endpoint == null)
            return;

        var world = Minecraft.getInstance().level;
        var currentPos = endpoint.getExactPosition(world);
        Direction continueDir = null;
        if (endpoint instanceof BlockWireEntityEndpoint bwe) {
            var entity = bwe.getEntity(world);
            if (entity != null) {
                var segments = entity.segments;
                if (segments.isEmpty())
                    return;
                if (bwe.getEnd()) {
                    var last = segments.get(segments.size() - 1);
                    continueDir = last.direction;
                } else {
                    var first = segments.get(0);
                    continueDir = first.direction.getOpposite();
                }
            }
        }

        var hitPoint = target.getLocation();
        ITerminalPlacement hitTerminal = null;
        if (target.getType() == HitResult.Type.BLOCK) {
            var blockTarget = (BlockHitResult) target;
            var state = world.getBlockState(blockTarget.getBlockPos());
            var electric = IElectric.getAt(world, blockTarget.getBlockPos());
            if (electric != null) {
                var pos = blockTarget.getBlockPos();
                var terminal = electric.terminalAt(state, hitPoint.subtract(pos.getX(), pos.getY(), pos.getZ()));
                if (terminal != null) {
                    hitPoint = terminal.getOrigin().add(pos.getX(), pos.getY(), pos.getZ());
                    hitTerminal = terminal;
                } else {
                    hitPoint = hitPoint.relative(blockTarget.getDirection(), 1 / 32f);
                }
            } else {
                hitPoint = hitPoint.relative(blockTarget.getDirection(), 1 / 32f);
            }
        }

        var projCurrentPos = SableCompanion.INSTANCE.projectOutOfSubLevel(world, currentPos);
        var projHitPos = SableCompanion.INSTANCE.projectOutOfSubLevel(world, hitPoint);
        float length = (float) projCurrentPos.distanceTo(projHitPos);
        // Stop rendering the preview above a thousand blocks to stop the game from freezing
        if (length > 1000)
            return;

        if (WireItem.alternateWirePlacement(player)) {
            if (!SableUtils.sameSubLevel(world, currentPos, hitPoint))
                return;
            length = 0;
            currentPos = BlockTrace.alignPosition(currentPos);
            renderedPos1 = projCurrentPos;
            renderedPos2 = currentPos;
            renderedTrace = Pair.of(null, BlockTrace.alternatePath(currentPos, hitPoint));
            for (var p : renderedTrace.getSecond().points()) {
                length += p.length();
            }
            renderPath = 2;
            return;
        }

        boolean isBlockWire = endpoint.type() != WireEndpointType.BLOCK;
        if (isBlockWire || hitTerminal == null) {
            if (!SableUtils.sameSubLevel(world, currentPos, hitPoint))
                return;
            length = 0;
            currentPos = BlockTrace.alignPosition(currentPos);
            renderedPos1 = projCurrentPos;
            renderedPos2 = currentPos;
            renderedTrace = BlockTrace.findPathWithState(world, currentPos, hitPoint, hitTerminal, continueDir);
            if (renderedTrace != null) {
                renderPath = 2;
                var points = renderedTrace.getSecond();
                if (points != null) {
                    for (var p : points.points()) {
                        length += p.length();
                    }
                }
            }
        } else {
            renderedColor = length < renderedItem.maximumLength() ? 0x80AAFFAA : 0x80FFAAAA;
            renderedPos1 = projCurrentPos;
            renderedPos2 = projHitPos;
            renderPath = 1;
        }

        if (!player.isCreative()) {
            int requiredItemCount = Math.max(Math.round(length * renderedItem.itemsPerMeter()), 1);
            PlacementOverlay.setItemRequirement(wireStack.getItem(), requiredItemCount, wireStack.getCount() >= requiredItemCount);
        }
    }

    public static void render(LevelRenderContext context) {
        if (renderPath == 0)
            return;
        var poseStack = context.poseStack();
        var collector = context.submitNodeCollector();
        var cameraPos = context.levelState().cameraRenderState.pos;

        var buffers = new OldStyleBufferSource();
        poseStack.pushPose();
        var pose = poseStack.last();
        switch (renderPath) {
            case 1 -> {
                poseStack.translate(renderedPos1.x - cameraPos.x, renderedPos1.y - cameraPos.y, renderedPos1.z - cameraPos.z);
                var consumer = buffers.getBuffer(RenderTypes.entityTranslucent(renderedItem.texture()));
                pose = poseStack.last();
                renderCurve(pose, consumer, Vec3.ZERO, renderedPos2.subtract(renderedPos1), renderedItem.wireThickness(), renderedColor);
            }
            case 2 -> {
                if (renderedTrace != null) {
                    poseStack.translate(renderedPos1.x - cameraPos.x, renderedPos1.y - cameraPos.y, renderedPos1.z - cameraPos.z);
                    var sublevel = SableCompanion.INSTANCE.getContainingClient(renderedPos2);
                    if (sublevel != null) {
                        var subPose = sublevel.renderPose(AnimationTickHolder.getPartialTicks());
                        poseStack.rotateAround(subPose.orientationJOML(), 0, 0, 0);
                    }
                    pose = poseStack.last();
                    var currentPos = Vec3.ZERO;
                    var points = renderedTrace.getSecond();
                    float thickness = renderedItem.wireThickness();
                    var consumer = buffers.getBuffer(RenderTypes.entityTranslucent(renderedItem.texture()));
                    if (points != null) {
                        for (var p : points.points()) {
                            int color = points.reachedTarget() ? 0x80AAFFAA : 0x80FFAAAA;
                            WireGeometry.renderSegment(pose, consumer, LightCoordsUtil.FULL_BRIGHT, color,
                                    currentPos, p.direction, thickness, p.length(), 0);
                            currentPos = currentPos.add(p.vector());
                        }
                    }
                }
            }
            case 3 -> {
                var player = Minecraft.getInstance().player;
                if (player == null)
                    return;
                var holdPos = player.getRopeHoldPosition(AnimationTickHolder.getPartialTicks());
                var start = renderedCordEndpoint.getExactPosition(player.level());
                poseStack.translate(start.x - cameraPos.x, start.y - cameraPos.y, start.z - cameraPos.z);
                pose = poseStack.last();
                var consumer = buffers.getBuffer(RenderTypes.entityTranslucent(renderedItem.texture()));
                renderCurve(pose, consumer, Vec3.ZERO, holdPos.subtract(start), renderedItem.wireThickness(), 0xFF413C31);
            }
        }
        poseStack.popPose();
        buffers.flush(poseStack, collector);
    }

    private static void renderCurve(PoseStack.Pose pose, com.mojang.blaze3d.vertex.VertexConsumer consumer,
                                    Vec3 start, Vec3 end, float thickness, int color) {
        var direction = end.subtract(start);
        if (direction.lengthSqr() < 1e-6)
            return;
        var perpendicular = Math.abs(direction.normalize().y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        var cross1 = perpendicular.cross(direction).normalize().scale(thickness * 0.5);
        var cross2 = cross1.cross(direction).normalize().scale(thickness * 0.5);
        WireGeometry.renderCurvedSegment(pose, consumer,
                new WireGeometry.CurvedSegment(start.x, start.y, start.z, end.x, end.y, end.z,
                        cross1, cross2, LightCoordsUtil.FULL_BRIGHT, (float) direction.length(), 0),
                color, thickness, 0);
    }

    public static Component distanceOverlay(Player player) {
        ItemStack wireStack = getUsedWireStack(player);
        if (wireStack == null)
            return null;
        if (!IWire.isWire(player.level(), wireStack.getItem()))
            return null;
        var wireEntry = WireRegistry.forItem(player.level(), wireStack.getItem());

        var endpoint = wireStack.getOrDefault(ModdedDataComponents.CONNECTION_DATA.get(), WireConnection.EMPTY).endpoint();
        if (endpoint == null)
            return null;

        var currentPos = endpoint.getExactPosition(player.level());
        var target = Minecraft.getInstance().hitResult;
        if (target == null || target.getType() != HitResult.Type.BLOCK)
            return null;
        var hitPoint = target.getLocation();
        var distance = SableUtils.projectedDistance(player.level(), currentPos, hitPoint);
        var msg = Lang.translate("gui.endpoint_distance")
                .add(Lang.numberConstant(distance).style(distance < wireEntry.maximumLength() ? ChatFormatting.GREEN : ChatFormatting.RED))
                .style(ChatFormatting.WHITE);
        if (!endpoint.isValid(player.level())) {
            msg.add(Component.literal(" "))
                    .add(Lang.translate("message.no_original_connector")
                            .style(ChatFormatting.YELLOW)
                            .style(ChatFormatting.ITALIC));
        }

        return msg.component();
    }

    public static void notifyOfBlock(BlockPos pos) {
        Outliner.getInstance().showAABB(outlineSlot, new AABB(pos), 50)
                .colored(Color.RED.brighter())
                .withFaceTexture(AllSpecialTextures.CHECKERED)
                .lineWidth(0.05f);
        Minecraft.getInstance().getSoundManager()
                .play(SimpleSoundInstance.forUI(com.zurrtum.create.AllSoundEvents.DENY.getMainEvent(), 1));
    }
}
