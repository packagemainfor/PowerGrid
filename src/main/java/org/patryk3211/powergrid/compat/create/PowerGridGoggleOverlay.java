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
package org.patryk3211.powergrid.compat.create;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.client.api.goggles.IHaveGoggleInformation;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.patryk3211.powergrid.collections.ModdedBlockEntities;

/**
 * Create 26.2 only queries goggle information from a {@code TooltipBehaviour} attached to a block
 * entity, so every PowerGrid block entity that implements {@code IHaveGoggleInformation} needs one
 * registered on the client.
 */
@Environment(EnvType.CLIENT)
public class PowerGridGoggleOverlay {
    public static void register() {
        register(ModdedBlockEntities.VOLTAGE_METER.get());
        register(ModdedBlockEntities.CURRENT_METER.get());
        register(ModdedBlockEntities.POWER_METER.get());
        register(ModdedBlockEntities.CIRCUIT_BOARD.get());
        register(ModdedBlockEntities.CARBON_PILE_COIL.get());
        register(ModdedBlockEntities.CREATIVE_RESISTOR.get());
        register(ModdedBlockEntities.CREATIVE_SOURCE.get());
        register(ModdedBlockEntities.DEVICE_CONNECTOR.get());
        register(ModdedBlockEntities.SWITCH.get());
        register(ModdedBlockEntities.HV_BREAKER.get());
        register(ModdedBlockEntities.HEATING_COIL.get());
        register(ModdedBlockEntities.ELECTRIC_PUMP.get());
        register(ModdedBlockEntities.TRANSFORMER_SMALL.get());
        register(ModdedBlockEntities.TRANSFORMER_MEDIUM.get());
        register(ModdedBlockEntities.THERMOMETER.get());
        register(ModdedBlockEntities.RHEOSTAT.get());
        register(ModdedBlockEntities.VARIAC.get());
    }

    private static <T extends SmartBlockEntity & IHaveGoggleInformation> void register(BlockEntityType<T> type) {
        BlockEntityBehaviour.addClient(type, PowerGridTooltipBehaviour::new);
    }
}
