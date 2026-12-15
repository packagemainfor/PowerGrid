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
package org.patryk3211.powergrid;

import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import org.patryk3211.powergrid.collections.ModdedEntities;
import org.patryk3211.powergrid.collections.ModdedPartialModels;
import org.patryk3211.powergrid.collections.ModdedRenderLayers;
import org.patryk3211.powergrid.compat.create.PowerGridGoggleOverlay;
import org.patryk3211.powergrid.electricity.wire.BlockWireRenderer;
import org.patryk3211.powergrid.electricity.wire.HangingWireRenderer;
import org.patryk3211.powergrid.electricity.wire.powercord.CordRenderer;
import org.patryk3211.powergrid.electricity.light.string.StringLightCordRenderer;
import org.patryk3211.powergrid.equipment.zapper.ZapProjectileRenderer;

/**
 * Minimal client entry point for the 26.2 port. The item-in-hand animation handler is stubbed.
 */
public class PowerGridClient {
    public static final ElectroZapperRenderHandler ELECTRO_ZAPPER_RENDER_HANDLER = new ElectroZapperRenderHandler();

    public static void initClient() {
        // Partial models must be created before the model manager resolves, otherwise the
        // first renderer that touches them crashes with "Loading new models after resolve".
        ModdedPartialModels.register();
        ModdedRenderLayers.register();

        // The entity renderers were not ported to the 26.2 render pipeline yet; without a
        // renderer the entity render dispatcher crashes the client when one is in view.
        EntityRenderers.register(ModdedEntities.HANGING_WIRE.get(), HangingWireRenderer::new);
        EntityRenderers.register(ModdedEntities.BLOCK_WIRE.get(), BlockWireRenderer::new);
        EntityRenderers.register(ModdedEntities.CORD_ENTITY.get(), CordRenderer::new);
        EntityRenderers.register(ModdedEntities.STRING_LIGHT_CORD.get(), StringLightCordRenderer::new);
        EntityRenderers.register(ModdedEntities.ZAP_PROJECTILE.get(), ZapProjectileRenderer::new);
        PowerGridGoggleOverlay.register();
    }

    public static void clientTick() {
    }

    public static class ElectroZapperRenderHandler {
        public void shoot(InteractionHand hand, Vec3 location) {
        }

        public void playSound(InteractionHand hand, Vec3 location) {
        }

        public void dontAnimateItem(InteractionHand hand) {
        }

        public void registerListeners() {
        }
    }
}
