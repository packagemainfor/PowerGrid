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
package org.patryk3211.powergrid.collections;
import org.patryk3211.powergrid.equipment.zapper.ElectroZapperS2CPacket;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.codec.StreamCodec;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.patryk3211.powergrid.network.C2SPacket;
import org.patryk3211.powergrid.network.S2CPacket;
import org.patryk3211.powergrid.utility.PlayerLookup;

public class ModdedPackets {
    public static void sendToServer(C2SPacket packet) {
        ModPackets.PACKETS.send(packet);
    }

    public static void sendToClient(S2CPacket packet, ServerPlayer player) {
        ModPackets.PACKETS.sendTo(player, packet);
    }

    public static void sendToClientsTracking(S2CPacket packet, Entity e) {
        for (ServerPlayer player : PlayerLookup.tracking(e)) {
            ModPackets.PACKETS.sendTo(player, packet);
        }
    }

    public static void sendToClientsAround(S2CPacket packet, ServerLevel world, Vec3 position, double radius) {
        for (ServerPlayer player : PlayerLookup.around(world, position, radius)) {
            ModPackets.PACKETS.sendTo(player, packet);
        }
    }
}
