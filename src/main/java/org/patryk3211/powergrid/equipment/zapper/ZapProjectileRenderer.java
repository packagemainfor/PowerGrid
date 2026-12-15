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
package org.patryk3211.powergrid.equipment.zapper;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.patryk3211.powergrid.PowerGrid;

@Environment(EnvType.CLIENT)
public class ZapProjectileRenderer extends EntityRenderer<ZapProjectileEntity, ZapProjectileRenderer.ZapRenderState> {
    public static final Identifier TEXTURE = PowerGrid.texture("entity/zap_projectile");

    public ZapProjectileRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public ZapRenderState createRenderState() {
        return new ZapRenderState();
    }

    @Override
    public void extractRenderState(ZapProjectileEntity entity, ZapRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yRot = entity.getYRot(partialTick);
        state.xRot = entity.getViewXRot(partialTick);
    }

    @Override
    public void submit(ZapRenderState state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState camera) {
        var transform = new Matrix4f(matrices.last().pose());
        transform.translate(0, 0.125f, 0);
        transform.rotateY((float) Math.toRadians(-state.yRot));
        transform.rotateX((float) Math.toRadians(-state.xRot));
        var normal = new Matrix3f(transform).invert().transpose();
        final int light = LightCoordsUtil.FULL_BRIGHT;

        collector.submitCustomGeometry(matrices, RenderTypes.entitySolid(TEXTURE), (pose, buffer) -> {
            final float UNIT = 1 / 16f;
            final float HALF_UNIT = UNIT / 2f;
            var rotation = new Matrix4f();
            for (int i = 0; i < 4; ++i) {
                rotation.rotateZ((float) (Math.PI / 2));
                var positionMatrix = new Matrix4f(transform).mul(rotation);

                vertex(positionMatrix, normal, buffer, -HALF_UNIT, -HALF_UNIT, -HALF_UNIT * 5, 0, 0, 0, 0, 1, light);
                vertex(positionMatrix, normal, buffer, -HALF_UNIT, -HALF_UNIT, HALF_UNIT * 5, UNIT * 5, 0, 0, 0, 1, light);
                vertex(positionMatrix, normal, buffer, HALF_UNIT, HALF_UNIT, HALF_UNIT * 5, UNIT * 5, UNIT, 0, 0, 1, light);
                vertex(positionMatrix, normal, buffer, HALF_UNIT, HALF_UNIT, -HALF_UNIT * 5, 0, UNIT, 0, 0, 1, light);
            }
        });
    }

    public void vertex(Matrix4f positionMatrix, Matrix3f normalMatrix, VertexConsumer vertexConsumer,
                       float x, float y, float z, float u, float v, float normalX, float normalZ, float normalY, int light) {
        Vector3f normalVector = normalMatrix.transform(new Vector3f(normalX, normalY, normalZ));
        vertexConsumer
                .addVertex(positionMatrix, x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setUv2(light & 65535, light >> 16 & 65535)
                .setNormal(normalVector.x, normalVector.y, normalVector.z);
    }

    public static class ZapRenderState extends EntityRenderState {
        public float yRot;
        public float xRot;
    }
}
