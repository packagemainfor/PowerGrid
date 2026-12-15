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

import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import org.patryk3211.powergrid.collections.ModdedBlockEntities;
import org.patryk3211.powergrid.collections.ModdedEntities;
import org.patryk3211.powergrid.collections.ModdedPartialModels;
import org.patryk3211.powergrid.collections.ModdedRenderLayers;
import org.patryk3211.powergrid.compat.create.PowerGridGoggleOverlay;
import org.patryk3211.powergrid.circuits.circuitboard.CircuitBoardRenderer;
import org.patryk3211.powergrid.circuits.editor.CircuitDesignTableRenderer;
import org.patryk3211.powergrid.electricity.crt.CRTRenderer;
import org.patryk3211.powergrid.electricity.electricswitch.HvBreakerRenderer;
import org.patryk3211.powergrid.electricity.electricswitch.HvSwitchRenderer;
import org.patryk3211.powergrid.electricity.fan.ElectricFanRenderer;
import org.patryk3211.powergrid.electricity.gauge.EnergyMeterRenderer;
import org.patryk3211.powergrid.electricity.gauge.GaugeRenderer;
import org.patryk3211.powergrid.electricity.light.factorylight.FactoryLightRenderer;
import org.patryk3211.powergrid.electricity.light.fixture.LightFixtureRenderer;
import org.patryk3211.powergrid.electricity.modulardisplay.ModularDisplayBlockEntityRenderer;
import org.patryk3211.powergrid.electricity.solarpanel.SolarPanelBearingRenderer;
import org.patryk3211.powergrid.electricity.sparkgap.SparkGapRenderer;
import org.patryk3211.powergrid.electricity.wire.BlockWireRenderer;
import org.patryk3211.powergrid.electricity.wire.WirePreview;
import org.patryk3211.powergrid.electricity.wire.HangingWireRenderer;
import org.patryk3211.powergrid.electricity.wire.powercord.CordRenderer;
import org.patryk3211.powergrid.electricity.light.string.StringLightCordRenderer;
import org.patryk3211.powergrid.equipment.thermometer.ThermometerRenderer;
import org.patryk3211.powergrid.equipment.zapper.ZapProjectileRenderer;
import org.patryk3211.powergrid.general.ceilingtile.lamp.CeilingTileLampRenderer;
import org.patryk3211.powergrid.kinetics.base.TunedBlockRenderer;
import org.patryk3211.powergrid.kinetics.generator.clutch.GeneratorClutchRenderer;
import org.patryk3211.powergrid.kinetics.generator.inductionrotor.CommutatorRenderer;
import org.patryk3211.powergrid.kinetics.generator.rotor.RotorRenderer;
import org.patryk3211.powergrid.kinetics.motor.ElectricMotorRenderer;
import org.patryk3211.powergrid.kinetics.plotter.PlotterRenderer;
import org.patryk3211.powergrid.kinetics.punchcard.PunchCardReaderRenderer;
import org.patryk3211.powergrid.kinetics.servo.ServoRenderer;

/**
 * Client entry point for the 26.2 port.
 */
public class PowerGridClient {
    public static final ElectroZapperRenderHandler ELECTRO_ZAPPER_RENDER_HANDLER = new ElectroZapperRenderHandler();

    public static void initClient() {
        // Partial models must be created before the model manager resolves, otherwise the
        // first renderer that touches them crashes with "Loading new models after resolve".
        ModdedPartialModels.register();
        ModdedRenderLayers.register();
        net.minecraft.client.renderer.item.ItemModels.ID_MAPPER.put(
                org.patryk3211.powergrid.equipment.OverlayItemModel.ID,
                org.patryk3211.powergrid.equipment.OverlayItemModel.Unbaked.CODEC);

        EntityRenderers.register(ModdedEntities.HANGING_WIRE.get(), HangingWireRenderer::new);
        EntityRenderers.register(ModdedEntities.BLOCK_WIRE.get(), BlockWireRenderer::new);
        EntityRenderers.register(ModdedEntities.CORD_ENTITY.get(), CordRenderer::new);
        EntityRenderers.register(ModdedEntities.STRING_LIGHT_CORD.get(), StringLightCordRenderer::new);
        EntityRenderers.register(ModdedEntities.ZAP_PROJECTILE.get(), ZapProjectileRenderer::new);

        BlockEntityRenderers.register(ModdedBlockEntities.VOLTAGE_METER.get(), GaugeRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.CURRENT_METER.get(), GaugeRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.POWER_METER.get(), GaugeRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.ENERGY_METER.get(), EnergyMeterRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.PLOTTER.get(), PlotterRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.GENERATOR_INDUCTION_ROTOR.get(), RotorRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.GENERATOR_LARGE_INDUCTION_ROTOR.get(), RotorRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.GENERATOR_COMMUTATOR.get(), CommutatorRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.GENERATOR_CLUTCH.get(), GeneratorClutchRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.HV_SWITCH.get(), HvSwitchRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.SPARK_GAP.get(), SparkGapRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.HV_BREAKER.get(), HvBreakerRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.LIGHT_FIXTURE.get(), LightFixtureRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.VARIAC.get(), TunedBlockRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.RHEOSTAT.get(), TunedBlockRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.ELECTRIC_MOTOR.get(), ElectricMotorRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.CONSTANT_SPEED_MOTOR.get(), ElectricMotorRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.SERVO.get(), ServoRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.ELECTRIC_FAN.get(), ElectricFanRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.CIRCUIT_DESIGN_TABLE.get(), CircuitDesignTableRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.CIRCUIT_BOARD.get(), CircuitBoardRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.THERMOMETER.get(), ThermometerRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.CRT.get(), CRTRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.PUNCH_CARD_READER.get(), PunchCardReaderRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.FACTORY_LIGHT.get(), FactoryLightRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.CEILING_TILE_LAMP.get(), CeilingTileLampRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.SOLAR_PANEL_BEARING.get(), SolarPanelBearingRenderer::new);
        BlockEntityRenderers.register(ModdedBlockEntities.MODULAR_DISPLAY.get(), ModularDisplayBlockEntityRenderer::new);

        PowerGridGoggleOverlay.register();
        org.patryk3211.powergrid.utility.PlacementOverlay.init();
        net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.COLLECT_SUBMITS.register(WirePreview::render);
        com.zurrtum.create.client.ponder.foundation.PonderIndex.addPlugin(new org.patryk3211.powergrid.ponder.PowerGridPonderPlugin());
    }

    public static void clientTick() {
        WirePreview.tick();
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
