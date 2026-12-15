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
package org.patryk3211.powergrid.circuits.circuitboard;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.zurrtum.create.client.flywheel.lib.transform.TransformStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;
import org.patryk3211.powergrid.circuits.components.ComponentRegistry;
import org.patryk3211.powergrid.circuits.components.IRenderedComponent;
import org.patryk3211.powergrid.circuits.components.properties.Orientation;
import org.patryk3211.powergrid.circuits.schematic.CircuitSchematic;
import org.patryk3211.powergrid.compat.render.OldStyleBufferSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Environment(EnvType.CLIENT)
public class CircuitBoardRenderer implements BlockEntityRenderer<CircuitBoardBlockEntity, CircuitBoardRenderer.State> {
    private static final Map<Identifier, ItemModel> MODEL_CACHE = new HashMap<>();

    public CircuitBoardRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ItemModel getModel(Identifier id) {
        var model = MODEL_CACHE.get(id);
        if (model == null) {
            model = Minecraft.getInstance().getModelManager().getItemModel(id);
            if (model != null)
                MODEL_CACHE.put(id, model);
        }
        return model;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CircuitBoardBlockEntity be, State state, float partialTick, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderState.extractBase(be, state, crumblingOverlay);
        state.buffers = new OldStyleBufferSource();
        state.items.clear();

        var blockState = be.getBlockState();
        var poseStack = new PoseStack();
        var stack = TransformStack.of(poseStack);
        var mc = Minecraft.getInstance();
        var level = be.getLevel() instanceof ClientLevel clientLevel ? clientLevel : null;
        var resolver = mc.getItemModelResolver();

        // Component models.
        if (level != null) {
            for (var placed : be.getSchematic().components()) {
                if (placed.destroyed)
                    continue;
                var modelId = placed.component.getModelId(placed);
                if (modelId == null)
                    continue;
                var model = getModel(modelId);
                if (model == null)
                    continue;
                var item = ComponentRegistry.getItem(placed.component);
                if (item == null)
                    continue;

                poseStack.pushPose();
                stack.center()
                        .rotateYDegrees(CircuitBoardBlock.getAngleY(blockState))
                        .rotateXDegrees(CircuitBoardBlock.getAngleX(blockState))
                        .uncenter()
                        .translate(placed.x / 16f - 0.5f, 2 / 16f - 0.5f, placed.y / 16f - 0.5f);
                if (placed.has(Orientation.PROPERTY)) {
                    var orientation = placed.get(Orientation.PROPERTY);
                    float angle = switch (orientation) {
                        case DOWN -> (float) (Math.PI / 2);
                        case LEFT -> (float) Math.PI;
                        case UP -> (float) (Math.PI * 1.5);
                        default -> 0;
                    };
                    poseStack.rotateAround(new Quaternionf().rotationY(angle), 0.5f, 0.5f, 0.5f);
                }
                var renderState = new ItemStackRenderState();
                model.update(renderState, new ItemStack(item), resolver, ItemDisplayContext.NONE, level, null, 0);
                state.items.add(new SubmittedItem(renderState, new Matrix4f(poseStack.last().pose())));
                poseStack.popPose();
            }
        }

        // Traces and pads.
        var traceSprite = getSprite("block/circuit_board_trace");
        var padSprite = getSprite("block/circuit_board_pad");
        if (traceSprite != null) {
            var vb = state.buffers.getBuffer(RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS));
            poseStack.pushPose();
            poseStack.translate(0.5f, 0.5f, 0.5f);
            poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(CircuitBoardBlock.getAngleY(blockState)));
            poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(CircuitBoardBlock.getAngleX(blockState)));
            var pose = poseStack.last();
            for (var area : be.getSchematic().calculateAreas(CircuitSchematic.Layer.FRONT)) {
                emitFlatQuad(vb, pose, area.x1() / 16f, area.y1() / 16f, area.x2() / 16f, area.y2() / 16f,
                        traceSprite, state.lightCoords);
            }
            if (padSprite != null) {
                for (var point : be.getSchematic().pads().calculatePoints()) {
                    emitFlatQuad(vb, pose, point.x() / 16f, point.y() / 16f, (point.x() + 1) / 16f, (point.y() + 1) / 16f,
                            padSprite, state.lightCoords);
                }
            }
            poseStack.popPose();
        }

        // Component glow layers.
        var components = be.getComponents(IRenderedComponent.class);
        if (!components.isEmpty()) {
            for (var placed : components) {
                if (placed.destroyed)
                    continue;
                var rendered = (IRenderedComponent) placed.component;
                stack.pushPose()
                        .center()
                        .rotateYDegrees(CircuitBoardBlock.getAngleY(blockState))
                        .rotateXDegrees(CircuitBoardBlock.getAngleX(blockState))
                        .uncenter()
                        .translate(placed.x / 16f, 2 / 16f, placed.y / 16f);
                rendered.render(be, placed, partialTick, poseStack, state.buffers, state.lightCoords, OverlayTexture.NO_OVERLAY);
                stack.popPose();
            }
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.buffers != null)
            state.buffers.flush(poseStack, collector);
        for (var item : state.items) {
            poseStack.pushPose();
            poseStack.last().pose().mul(item.pose());
            item.state().submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }

    public record SubmittedItem(ItemStackRenderState state, Matrix4f pose) {
    }

    private static final float TRACE_Y = 14f / 16f - 0.0025f;

    private static TextureAtlasSprite getSprite(String path) {
        var atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(TextureAtlas.LOCATION_BLOCKS);
        var sprite = atlas.getSprite(org.patryk3211.powergrid.PowerGrid.asResource(path));
        return sprite == atlas.missingSprite() ? null : sprite;
    }

    private static void emitFlatQuad(VertexConsumer vb, PoseStack.Pose pose, float x1, float z1, float x2, float z2,
                                     TextureAtlasSprite sprite, int light) {
        // Mirrors the 1.21.1 emitter.square coordinates (the model transform is a 0.5 centre offset).
        float y = TRACE_Y + 0.5f;
        float px1 = x1 - 0.5f, pz1 = 1 - z2 + 0.5f;
        float px2 = x2 - 0.5f, pz2 = 1 - z1 + 0.5f;
        vertex(vb, pose, px1, y, pz1, sprite.getU(x1), sprite.getV(z1), light);
        vertex(vb, pose, px1, y, pz2, sprite.getU(x1), sprite.getV(z2), light);
        vertex(vb, pose, px2, y, pz2, sprite.getU(x2), sprite.getV(z2), light);
        vertex(vb, pose, px2, y, pz1, sprite.getU(x2), sprite.getV(z1), light);
    }

    private static void vertex(VertexConsumer vb, PoseStack.Pose pose, float x, float y, float z,
                               float u, float v, int light) {
        vb.addVertex(pose, x, y, z)
                .setUv(u, v)
                .setColor(-1)
                .setLight(light)
                .setNormal(pose, 0, 1, 0);
    }

    public static class State extends BlockEntityRenderState {
        public OldStyleBufferSource buffers;
        public final List<SubmittedItem> items = new ArrayList<>();
    }
}
