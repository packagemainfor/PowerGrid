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
package org.patryk3211.powergrid.fabric;
import org.patryk3211.powergrid.PowerGrid;
import org.patryk3211.powergrid.electricity.ClientElectricNetwork;
import org.patryk3211.powergrid.data.recipe.fabric.MixingRecipes;
import org.patryk3211.powergrid.collections.ModdedSoundEvents;
import org.patryk3211.powergrid.collections.ModdedAdvancements;
import org.patryk3211.powergrid.circuits.components.fabric.CircuitBoardModel;
import org.patryk3211.powergrid.circuits.components.ComponentModels;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.data.DataProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import com.tterrag.registrate.providers.ProviderType;

import com.tterrag.registrate.util.ClientRegistrations;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendereregistry.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendereregistry.v1.EntityRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.patryk3211.powergrid.PowerGridClient;
import org.patryk3211.powergrid.collections.ModPackets;
import org.patryk3211.powergrid.collections.fabric.ModdedKeysImpl;
import org.patryk3211.powergrid.network.CustomPayloadWrapper;
import org.patryk3211.powergrid.network.packets.EntityDataS2CPacket;

public class PowerGridClientImpl implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModdedKeysImpl.register();

        PowerGridClient.initClient();

        ClientEntityEvents.ENTITY_LOAD.register((entity, level) -> EntityDataS2CPacket.clientEntityAdded(entity));

        var packets = ModPackets.PACKETS;
        ClientPlayNetworking.registerGlobalReceiver(CustomPayloadWrapper.type(packets.s2cPacket), (payload, context) -> {
            try {
                packets.handleS2CPacket(Minecraft.getInstance(), payload.data());
            } finally {
                payload.release();
            }
        });

        // Run the client registrations collected while the common registries were built.
        ClientRegistrations.CLIENT_CALLBACKS.forEach(Runnable::run);
        ClientRegistrations.ENTITY_RENDERERS.forEach(holder -> EntityRendererRegistry.register(
                (EntityType) holder.type(), (EntityRendererProvider) holder.provider()));
        ClientRegistrations.BLOCK_ENTITY_RENDERERS.forEach(holder -> BlockEntityRendererRegistry.register(
                (BlockEntityType) holder.type(), (BlockEntityRendererProvider) holder.provider()));
    }
}
