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

import org.patryk3211.powergrid.utility.PGRenderTypes;

import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.api.behaviour.display.DisplaySource;
import com.zurrtum.create.api.boiler.BoilerHeater;
import com.zurrtum.create.api.connectivity.ConnectivityHandler;
import com.zurrtum.create.api.contraption.BlockMovementChecks;
import com.zurrtum.create.api.contraption.BlockMovementChecks.CheckResult;
import com.zurrtum.create.api.stress.BlockStressValues;
import com.zurrtum.create.content.decoration.encasing.CasingBlock;
import com.zurrtum.create.client.content.decoration.encasing.EncasedCTBehaviour;
import com.zurrtum.create.content.decoration.encasing.EncasingRegistry;
import com.zurrtum.create.content.processing.AssemblyOperatorBlockItem;
import com.zurrtum.create.content.processing.burner.BlazeBurnerBlock;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyCustomDataFunction;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.nbt.ContextNbtProvider;
import org.patryk3211.powergrid.circuits.circuitboard.CircuitBoardBlock;
import org.patryk3211.powergrid.circuits.editor.CircuitDesignTableBlock;
import org.patryk3211.powergrid.config.CResistance;
import org.patryk3211.powergrid.config.CStress;
import org.patryk3211.powergrid.config.CThermal;
import org.patryk3211.powergrid.electricity.basinheater.BasinHeaterBlock;
import org.patryk3211.powergrid.electricity.basinheater.BasinHeaterBlockEntity;
import org.patryk3211.powergrid.electricity.battery.*;
import org.patryk3211.powergrid.electricity.bell.AlarmBellBlock;
import org.patryk3211.powergrid.electricity.carbonpile.CarbonPileBlock;
import org.patryk3211.powergrid.electricity.carbonpile.CarbonPileCoilBlock;
import org.patryk3211.powergrid.electricity.contactor.ContactorBlock;
import org.patryk3211.powergrid.electricity.creative.CreativeResistorBlock;
import org.patryk3211.powergrid.electricity.creative.CreativeSourceBlock;
import org.patryk3211.powergrid.electricity.crt.CRTBlock;
import org.patryk3211.powergrid.electricity.crt.EncasedCRTBlock;
import org.patryk3211.powergrid.electricity.deviceconnector.DeviceConnectorBlock;
import org.patryk3211.powergrid.electricity.electricswitch.*;
import org.patryk3211.powergrid.electricity.electromagnet.ElectromagnetBlock;
import org.patryk3211.powergrid.electricity.fan.ElectricFanBlock;
import org.patryk3211.powergrid.electricity.febridge.FEInverterBlock;
import org.patryk3211.powergrid.electricity.fuse.FuseHolderBlock;
import org.patryk3211.powergrid.electricity.gauge.CurrentGaugeBlock;
import org.patryk3211.powergrid.electricity.gauge.EnergyMeterBlock;
import org.patryk3211.powergrid.electricity.gauge.PowerGaugeBlock;
import org.patryk3211.powergrid.electricity.gauge.VoltageGaugeBlock;
import org.patryk3211.powergrid.electricity.grounding.GroundingRodBlock;
import org.patryk3211.powergrid.electricity.heater.HeaterBlock;
import org.patryk3211.powergrid.electricity.light.factorylight.FactoryLightBlock;
import org.patryk3211.powergrid.electricity.light.factorylight.FactoryLightLightBlock;
import org.patryk3211.powergrid.electricity.light.fixture.LightFixtureBlock;
import org.patryk3211.powergrid.electricity.light.string.StringLightBlock;
import org.patryk3211.powergrid.electricity.modulardisplay.ModularDisplayBlock;
import org.patryk3211.powergrid.electricity.pump.ElectricPumpBlock;
import org.patryk3211.powergrid.electricity.redstoneconverter.RedstoneConverterBlock;
import org.patryk3211.powergrid.electricity.resistor.ResistorBlock;
import org.patryk3211.powergrid.electricity.socket.SocketBlock;
import org.patryk3211.powergrid.electricity.solarpanel.SolarPanelBearingBlock;
import org.patryk3211.powergrid.electricity.solarpanel.SolarPanelBlock;
import org.patryk3211.powergrid.electricity.solarpanel.SolarPanelCTBehaviour;
import org.patryk3211.powergrid.electricity.sparkgap.SparkGapBlock;
import org.patryk3211.powergrid.electricity.transformer.NetherTransformerBlock;
import org.patryk3211.powergrid.electricity.transformer.TransformerCoreBlock;
import org.patryk3211.powergrid.electricity.transformer.TransformerMediumBlock;
import org.patryk3211.powergrid.electricity.transformer.TransformerSmallBlock;
import org.patryk3211.powergrid.electricity.wireconnector.ConnectorBlock;
import org.patryk3211.powergrid.electricity.wireconnector.CordJunctionBlock;
import org.patryk3211.powergrid.electricity.wireconnector.HeavyConnectorBlock;
import org.patryk3211.powergrid.equipment.portablebattery.PortableBatteryBlock;
import org.patryk3211.powergrid.equipment.thermometer.ThermometerBlock;
import org.patryk3211.powergrid.equipment.thermometer.ThermometerItem;

import org.patryk3211.powergrid.general.ceilingtile.CeilingTileBlock;
import org.patryk3211.powergrid.general.ceilingtile.junction.CeilingTileJunctionBlock;
import org.patryk3211.powergrid.general.ceilingtile.lamp.CeilingTileLampBlock;
import org.patryk3211.powergrid.general.ceilingtile.solar.CeilingTileSolarBlock;
import org.patryk3211.powergrid.general.ceilingtile.solar.CeilingTileSolarBlockCTBehaviour;
import org.patryk3211.powergrid.general.ceilingtile.wire.CeilingTileConnectorBlock;
import org.patryk3211.powergrid.kinetics.generator.clutch.GeneratorClutchBlock;
import org.patryk3211.powergrid.kinetics.generator.housing.GeneratorHousing;
import org.patryk3211.powergrid.kinetics.generator.housing.VerticalGeneratorHousing;
import org.patryk3211.powergrid.kinetics.generator.inductionrotor.CommutatorBlock;
import org.patryk3211.powergrid.kinetics.generator.inductionrotor.InductionRotorBlock;
import org.patryk3211.powergrid.kinetics.generator.inductionrotor.LargeInductionRotorBlock;
import org.patryk3211.powergrid.kinetics.generator.inductionrotor.VerticalCommutatorBlock;
import org.patryk3211.powergrid.kinetics.generator.winding.WindingBlock;
import org.patryk3211.powergrid.kinetics.motor.ConstantSpeedMotorBlock;
import org.patryk3211.powergrid.kinetics.motor.ElectricMotorBlock;
import org.patryk3211.powergrid.kinetics.plotter.PlotterBlock;
import org.patryk3211.powergrid.kinetics.punchcard.PunchCardReaderBlock;
import org.patryk3211.powergrid.kinetics.rheostat.RheostatBlock;
import org.patryk3211.powergrid.kinetics.servo.ServoBlock;
import org.patryk3211.powergrid.kinetics.variac.VariacBlock;
import org.patryk3211.powergrid.utility.SharedProperties;
import org.patryk3211.powergrid.utility.VisualCompat;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED;
import static org.patryk3211.powergrid.PowerGrid.REGISTRATE;
import static org.patryk3211.powergrid.utility.VisualCompat.casingConnectivity;
import static org.patryk3211.powergrid.utility.VisualCompat.connectedTextures;

public class ModdedBlocks {
    public static final BlockEntry<BatteryBlock> BATTERY = REGISTRATE.block("battery", BatteryBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            
            .transform(BatteryBlock.setSpec(SimpleBatterySpec.ACID_BATTERY))
            .transform(CThermal.maxPower(100, 1.5f))
            .transform(ModdedDisplaySources.displaySource(ModdedDisplaySources.BATTERY))
            .onRegister(VisualCompat.connectedTextures(BatteryCTBehaviour::new))
            .item(BatteryItem::new)
                
                .build()
            .register();

    public static final BlockEntry<PotatoBatteryBlock> POTATO_BATTERY = REGISTRATE.block("potato_battery", PotatoBatteryBlock::new)
            
            .initialProperties(() -> Blocks.NETHER_WART)
            
            .item()
                
                .build()
            .register();

    public static final BlockEntry<CasingBlock> CONDUCTIVE_CASING = REGISTRATE.block("conductive_casing", CasingBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            
            .onRegister(connectedTextures(() -> new EncasedCTBehaviour(ModdedPartialModels.CONDUCTIVE_CASING)))
            .onRegister(casingConnectivity((block, cc) -> cc.makeCasing(block, ModdedPartialModels.CONDUCTIVE_CASING)))
            .simpleItem()
            .register();
    public static final BlockEntry<CasingBlock> COPPER_PLATING = REGISTRATE.block("copper_plating", CasingBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            
            .onRegister(connectedTextures(() -> new EncasedCTBehaviour(ModdedPartialModels.COPPER_PLATING)))
            .onRegister(casingConnectivity((block, cc) -> cc.makeCasing(block, ModdedPartialModels.COPPER_PLATING)))
            .simpleItem()
            .register();

    public static final BlockEntry<StairBlock> COPPER_PLATING_STAIRS = REGISTRATE.block("copper_plating_stairs", p -> new StairBlock(COPPER_PLATING.getDefaultState(), p))
            
            .initialProperties(SharedProperties.softMetal())
            .onRegister(connectedTextures(() -> new EncasedCTBehaviour(ModdedPartialModels.COPPER_PLATING)))
            .onRegister(casingConnectivity((block, cc) -> cc.make(block, ModdedPartialModels.COPPER_PLATING, (s, f) -> {
                var shape = s.getValue(StairBlock.SHAPE);
                var half = s.getValue(StairBlock.HALF);
                var facing = s.getValue(StairBlock.FACING);
                if(half == Half.TOP && f == Direction.UP)
                    return true;
                if(half == Half.BOTTOM && f == Direction.DOWN)
                    return true;
                if(facing == f)
                    return true;
                if(shape == StairsShape.INNER_LEFT && f == facing.getCounterClockWise())
                    return true;
                if(shape == StairsShape.INNER_RIGHT && f == facing.getClockWise())
                    return true;
                return false;
            })))
            
            .simpleItem()
            .register();

    public static final BlockEntry<SlabBlock> COPPER_PLATING_SLAB = REGISTRATE.block("copper_plating_slab", SlabBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            .onRegister(connectedTextures(() -> new EncasedCTBehaviour(ModdedPartialModels.COPPER_PLATING)))
            .onRegister(casingConnectivity((block, cc) -> cc.make(block, ModdedPartialModels.COPPER_PLATING, (s, f) -> {
                var type = s.getValue(SlabBlock.TYPE);
                if(type == SlabType.TOP && f == Direction.UP)
                    return true;
                if(type == SlabType.BOTTOM && f == Direction.DOWN)
                    return true;
                return false;
            })))
            
            .simpleItem()
            .register();

    public static final BlockEntry<ConnectorBlock> WIRE_CONNECTOR = REGISTRATE.block("wire_connector", ConnectorBlock::new)
            
            .initialProperties(SharedProperties.stone())
            
            .defaultLoot()
            .simpleItem()
            .register();

    public static final BlockEntry<HeavyConnectorBlock> HEAVY_WIRE_CONNECTOR = REGISTRATE.block("heavy_wire_connector", HeavyConnectorBlock::new)
            
            .initialProperties(SharedProperties.stone())
            
            .defaultLoot()
            .simpleItem()
            .register();

    public static final BlockEntry<CordJunctionBlock> CORD_JUNCTION = REGISTRATE.block("cord_junction", CordJunctionBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            
            .simpleItem()
            .register();

    public static final BlockEntry<HeaterBlock> HEATING_COIL = REGISTRATE.block("heating_coil", HeaterBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            .addLayer(() -> PGRenderTypes::cutoutMipped)
            
            .transform(CResistance.setResistance(25))
            .transform(CThermal.maxPower(60, 1.0f))
            .defaultLoot()
            .simpleItem()
            .register();

    public static final BlockEntry<BasinHeaterBlock> BASIN_HEATER = REGISTRATE.block("basin_heater", BasinHeaterBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            .properties(p -> p.lightLevel(state -> {
                BlazeBurnerBlock.HeatLevel heat = state.getValue(BasinHeaterBlock.HEAT_LEVEL);

                if (heat == BlazeBurnerBlock.HeatLevel.NONE)
                    return 0;
                if (heat == BlazeBurnerBlock.HeatLevel.KINDLED)
                    return 12;
                if (heat == BlazeBurnerBlock.HeatLevel.SEETHING)
                    return 15;

                return 0;
            }))
            .addLayer(() -> PGRenderTypes::cutoutMipped)
            
            .transform(CResistance.setResistance(10))
            .onRegister(block -> {
                BoilerHeater.REGISTRY.register(block, BasinHeaterBlockEntity::boilerHeater);
            })
            .simpleItem()
            .register();

    public static final BlockEntry<VoltageGaugeBlock> VOLTAGE_METER = REGISTRATE.block("voltage_gauge", VoltageGaugeBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            
            .transform(CResistance.setResistances("range_2kv", 2e7, "range_200v", 2e6, "range_20v", 2e5, "range_2v", 2e4))
            .transform(ModdedDisplaySources.displaySource(ModdedDisplaySources.ELECTRIC_GAUGE))
            .item()
                
                .build()
            .register();

    public static final BlockEntry<CurrentGaugeBlock> CURRENT_METER = REGISTRATE.block("current_gauge", CurrentGaugeBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            .transform(CResistance.setResistance(0.05f))
            .transform(CThermal.maxPower(35, 2.0f))
            
            .transform(ModdedDisplaySources.displaySource(ModdedDisplaySources.ELECTRIC_GAUGE))
            .item()
                
                .build()
            .register();

    public static final BlockEntry<PowerGaugeBlock> POWER_METER = REGISTRATE.block("power_gauge", PowerGaugeBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            .transform(CResistance.setResistances("series", 0.05f, "shunt_range_20kw", 2e7, "shunt_range_2kw", 2e7, "shunt_range_200w", 2e6, "shunt_range_20w", 2e5))
            .transform(CThermal.maxPower(35, 2.0f))
            
            .transform(ModdedDisplaySources.displaySource(ModdedDisplaySources.ELECTRIC_GAUGE))
            .item()
                
                .build()
            .register();

    public static final BlockEntry<EnergyMeterBlock> ENERGY_METER = REGISTRATE.block("energy_meter", EnergyMeterBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            .addLayer(() -> PGRenderTypes::cutoutMipped)
            .transform(CResistance.setResistances("series", 0.025f, "shunt", 2e6))
            .transform(CThermal.maxPower(100, 2.0f))
            
            .item()
                
                .build()
            .register();

    public static final BlockEntry<PlotterBlock> PLOTTER = REGISTRATE.block("plotter", PlotterBlock::new)
            
            .initialProperties(SharedProperties.wooden())
            .addLayer(() -> PGRenderTypes::translucent)
            .transform(CStress.setImpact(2.0))
            
            .item()
                
                .build()
            .register();

//    public static final BlockEntry<RotorBlock> GENERATOR_ROTOR = REGISTRATE.block("generator_rotor", RotorBlock::new)
//            .blockstate(rotorModel("block/generator/rotor"))
//            .initialProperties(SharedProperties.stone())
//            .properties(BlockBehaviour.Properties::noOcclusion)
//            
//            .transform(CStress.setImpact(32))
//            .defaultLoot()
//            .item()
//                .model(itemWithParent("block/generator/rotor"))
//                .build()
//            .lang("Generator Rotor")
//            .register();

    public static final BlockEntry<InductionRotorBlock> GENERATOR_INDUCTION_ROTOR = REGISTRATE.block("generator_induction_rotor", InductionRotorBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            .properties(BlockBehaviour.Properties::noOcclusion)
            
            .transform(CResistance.setResistance(0.5))
            .transform(CStress.setImpact(32))
            .defaultLoot()
            .item()
                
                .build()
            .register();

    public static final BlockEntry<LargeInductionRotorBlock> GENERATOR_LARGE_INDUCTION_ROTOR = REGISTRATE.block("generator_large_induction_rotor", LargeInductionRotorBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            .properties(BlockBehaviour.Properties::noOcclusion)
            
            .transform(CResistance.setResistance(1.0))
            .transform(CStress.setImpact(128))
            .defaultLoot()
            .item()
                
                .build()
            .register();

    public static final BlockEntry<CommutatorBlock> GENERATOR_COMMUTATOR = REGISTRATE.block("generator_commutator", CommutatorBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            
            .transform(CStress.setImpact(8))
            .defaultLoot()
            .item()
                
                .build()
            .register();

    public static final BlockEntry<VerticalCommutatorBlock> GENERATOR_VERTICAL_COMMUTATOR = REGISTRATE.block("generator_vertical_commutator", VerticalCommutatorBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            
            .transform(CStress.setImpact(8))
            .defaultLoot()
            .lang("Vertical Generator Commutator")
            .item()
            
            .build()
            .register();

    public static final BlockEntry<GeneratorClutchBlock> GENERATOR_CLUTCH = REGISTRATE.block("generator_clutch", GeneratorClutchBlock::new)
            
            .initialProperties(SharedProperties.wooden())
            
            .transform(CStress.setImpact(32))
            .transform(ModdedDisplaySources.displaySource(ModdedDisplaySources.CLUTCH))
            .tag(ModdedTags.Block.IGNORE_IN_ROTOR_ASSEMBLY_SIZE.tag)
            .defaultLoot()
            .item()
                
                .build()
            .register();

    public static final BlockEntry<GeneratorHousing> GENERATOR_HOUSING = REGISTRATE.block("generator_housing", GeneratorHousing::new)
            
            .initialProperties(SharedProperties.softMetal())
            .properties(BlockBehaviour.Properties::noOcclusion)
            
            .addLayer(() -> PGRenderTypes::cutoutMipped)
            .defaultLoot()
            .item()
                
                .build()
            .register();

    public static final BlockEntry<VerticalGeneratorHousing> VERTICAL_GENERATOR_HOUSING = REGISTRATE.block("vertical_generator_housing", VerticalGeneratorHousing::new)
            
            .initialProperties(SharedProperties.softMetal())
            .properties(BlockBehaviour.Properties::noOcclusion)
            
            .addLayer(() -> PGRenderTypes::cutoutMipped)
            .defaultLoot()
            .item()
                
                .build()
            .register();

    public static final BlockEntry<LvSwitchBlock> LV_SWITCH = REGISTRATE.block("lv_switch", LvSwitchBlock::new)
            
            .initialProperties(SharedProperties.wooden())
            
            .transform(CResistance.setResistance(0.15))
            .transform(CThermal.maxPower(38.4, 0.5f))
            .lang("LV Switch")
            .item()
                
                .build()
            .register();

    public static final BlockEntry<LvButtonBlock> LV_BUTTON = REGISTRATE.block("lv_button", LvButtonBlock::new)
            
            .initialProperties(SharedProperties.wooden())
            
            .transform(CResistance.setResistance(0.15))
            .transform(CThermal.maxPower(38.4, 0.5f))
            .lang("LV Button")
            .item()
                
                .build()
            .register();

    public static final BlockEntry<MvSwitchBlock> MV_SWITCH = REGISTRATE.block("mv_switch", MvSwitchBlock::new)
            
            .lang("MV Switch")
            .initialProperties(SharedProperties.wooden())
            
            .transform(CResistance.setResistance(0.05))
            .transform(CThermal.maxPower(51.2, 1.0f))
            .item()
                
                .build()
            .register();

    public static final BlockEntry<HvSwitchBlock> HV_SWITCH = REGISTRATE.block("hv_switch", HvSwitchBlock::new)
            
            .initialProperties(SharedProperties.stone())
            
            .transform(CStress.setImpact(2))
            .transform(CResistance.setResistance(0.1))
            .transform(CThermal.maxPower(1000, 5.0f))
            
            .lang("HV Switch")
            .item()
                
                .build()
            .register();

    public static final BlockEntry<HvBreakerBlock> HV_BREAKER = REGISTRATE.block("hv_breaker", HvBreakerBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            
            .transform(CStress.setImpact(2))
            .transform(CResistance.setResistance(0.1))
            .transform(CThermal.maxPower(102.4, 2.0f))
            .lang("HV Breaker")
            .item()
                
                .build()
            .register();

    public static final BlockEntry<SparkGapBlock> SPARK_GAP = REGISTRATE.block("spark_gap", SparkGapBlock::new)
            
            .initialProperties(SharedProperties.wooden())
            
            .item()
                
                .build()
            .register();

    public static final BlockEntry<ContactorBlock> CONTACTOR = REGISTRATE.block("contactor", ContactorBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            
            .transform(CResistance.setResistances("coil", 12, "switch", 0.05))
            .transform(CThermal.maxPower(252.8, 2.0f))
            .simpleItem()
            .register();

    public static final BlockEntry<CreativeSourceBlock> CREATIVE_VOLTAGE_SOURCE = REGISTRATE.block("creative_voltage_source", CreativeSourceBlock::new)
            
            .initialProperties(SharedProperties.stone())
            
            .defaultLoot()
            .simpleItem()
            .register();
    public static final BlockEntry<CreativeSourceBlock> CREATIVE_CURRENT_SOURCE = REGISTRATE.block("creative_current_source", CreativeSourceBlock::new)
            
            .initialProperties(SharedProperties.stone())
            
            .defaultLoot()
            .simpleItem()
            .register();
    public static final BlockEntry<CreativeResistorBlock> CREATIVE_RESISTOR = REGISTRATE.block("creative_resistor", CreativeResistorBlock::new)
            
            .initialProperties(SharedProperties.stone())
            
            .defaultLoot()
            .item()
                
                .build()
            .register();

    public static final BlockEntry<ResistorBlock> RESISTOR = REGISTRATE.block("power_resistor", ResistorBlock::new)
            
            .initialProperties(SharedProperties.stone())
            
            .addLayer(() -> PGRenderTypes::cutoutMipped)
            .transform(CThermal.maxPower(1000, 2.0f))
            .item()
                
                .build()
            .register();

    public static final BlockEntry<LightFixtureBlock> LIGHT_FIXTURE = REGISTRATE.block("light_fixture", LightFixtureBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            .addLayer(() -> PGRenderTypes::cutoutMipped)
            
            .transform(LightFixtureBlock.setBulbModelOffset(0, 3 / 16f, 0))
            .defaultLoot()
            .item()
                
                .build()
            .register();

    public static final BlockEntry<FactoryLightBlock> FACTORY_LIGHT = REGISTRATE.block("factory_light", FactoryLightBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            
            .item()
                
                .build()
            .register();

    public static final BlockEntry<FactoryLightLightBlock> FACTORY_LIGHT_LIGHT = REGISTRATE.block("factory_light_light", FactoryLightLightBlock::new)
            
            .register();

    public static final BlockEntry<CeilingTileBlock> CEILING_TILE = REGISTRATE.block("ceiling_tile", CeilingTileBlock::new)
            
            .initialProperties(SharedProperties.stone())
            
            .item()
                
                .build()
            .register();

    public static final BlockEntry<CeilingTileLampBlock> CEILING_TILE_LAMP = REGISTRATE.block("ceiling_tile_lamp", CeilingTileLampBlock::new)
            
            .initialProperties(SharedProperties.stone())
            
            .addLayer(() -> PGRenderTypes::cutout)
            
            .register();

    public static final BlockEntry<CeilingTileConnectorBlock> CEILING_TILE_CONNECTOR = REGISTRATE.block("ceiling_tile_connector", CeilingTileConnectorBlock::new)
            
            .initialProperties(SharedProperties.stone())
            
            
            .register();

    public static final BlockEntry<CeilingTileJunctionBlock> CEILING_TILE_JUNCTION = REGISTRATE.block("ceiling_tile_junction", CeilingTileJunctionBlock::new)
            
            .initialProperties(SharedProperties.stone())
            
            
            .register();

    public static final BlockEntry<TransformerCoreBlock> TRANSFORMER_CORE = REGISTRATE.block("transformer_core", TransformerCoreBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            .properties(properties -> properties.sound(SoundType.NETHERITE_BLOCK))
            
            .defaultLoot()
            .simpleItem()
            .register();
    public static final BlockEntry<TransformerSmallBlock> TRANSFORMER_SMALL = REGISTRATE.block("transformer_small", TransformerSmallBlock::new)
            .initialProperties(TRANSFORMER_CORE)
            
            
            .properties(properties -> properties.sound(SoundType.NETHERITE_BLOCK))
            
            .transform(CThermal.maxPower(1000, 4.0f))
            .register();
    public static final BlockEntry<TransformerMediumBlock> TRANSFORMER_MEDIUM = REGISTRATE.block("transformer_medium", TransformerMediumBlock::new)
            .initialProperties(TRANSFORMER_CORE)
            
            
            .properties(properties -> properties.sound(SoundType.NETHERITE_BLOCK))
            
            .transform(CThermal.maxPower(4000, 16.0f))
            .register();
    public static final BlockEntry<NetherTransformerBlock> NETHER_TRANSFORMER = REGISTRATE.block("nether_transformer", NetherTransformerBlock::new)
            .initialProperties(TRANSFORMER_CORE)
            
            
            
            .transform(CThermal.maxPower(4000, 16.0f))
            .register();

    public static final BlockEntry<VariacBlock> VARIAC = REGISTRATE.block("variac", VariacBlock::new)
            .initialProperties(TRANSFORMER_CORE)
            
            
            .transform(CStress.setNoImpact())
            .transform(CThermal.maxPower(1000, 4.0f))
            .item()
                
                .build()
            .register();

    public static final BlockEntry<ElectricMotorBlock> ELECTRIC_MOTOR = REGISTRATE.block("electric_motor", ElectricMotorBlock::new)
            
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .transform(CStress.setCapacity(64))
            .transform(CResistance.setResistance(25.6))
            
            .onRegister(block -> BlockStressValues.setGeneratorSpeed(block, 256))
            .defaultLoot()
            .item()
                
                .build()
            .register();

    public static final BlockEntry<ConstantSpeedMotorBlock> CONSTANT_SPEED_MOTOR = REGISTRATE.block("constant_speed_motor", ConstantSpeedMotorBlock::new)
            
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .transform(CStress.setCapacity(64))
            .transform(CResistance.setResistance(25.6))
            
            .onRegister(block -> BlockStressValues.setGeneratorSpeed(block, 256))
            .defaultLoot()
            .item()
            
            .build()
            .register();

    public static final BlockEntry<ServoBlock> SERVO = REGISTRATE.block("servo", ServoBlock::new)
            
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .transform(CStress.setCapacity(32))
            .transform(CResistance.setResistances("on", 12.8, "idle", 64))
            
            .onRegister(block -> BlockStressValues.setGeneratorSpeed(block, 32))
            .defaultLoot()
            .item()
                
                .build()
            .register();

    public static final BlockEntry<ElectromagnetBlock> ELECTROMAGNET = REGISTRATE.block("electromagnet", ElectromagnetBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            
            .transform(CResistance.setResistance(15))
            .transform(CThermal.maxPower(1500, 4.0f))
            .defaultLoot()
            .item(AssemblyOperatorBlockItem::new)
            .build()
            .register();

    public static final BlockEntry<ElectricFanBlock> ELECTRIC_FAN = REGISTRATE.block("electric_fan", ElectricFanBlock::new)
            
            .initialProperties(SharedProperties.stone())
            
            .transform(CResistance.setResistance(20))
            .addLayer(() -> PGRenderTypes::cutoutMipped)
            .defaultLoot()
            .item()
                
                .build()
            .register();

    public static final BlockEntry<ElectricPumpBlock> ELECTRIC_PUMP = REGISTRATE.block("electric_pump", ElectricPumpBlock::new)
            
            .initialProperties(SharedProperties.copperMetal())
            
            .transform(CResistance.setResistance(480))
            .simpleItem()
            .register();

    public static final BlockEntry<PortableBatteryBlock> PORTABLE_BATTERY = REGISTRATE.block("portable_battery", PortableBatteryBlock::new)
            
            .initialProperties(() -> Blocks.IRON_BLOCK)
            
            .transform(CResistance.setResistance(25))
            .transform(CThermal.maxPower(100, 1.0f))
            
            .register();

    public static final BlockEntry<CircuitDesignTableBlock> CIRCUIT_DESIGN_TABLE = REGISTRATE.block("circuit_design_table", CircuitDesignTableBlock::new)
            
            .initialProperties(() -> Blocks.CRAFTING_TABLE)
            
            .transform(CResistance.setResistance(480))
            .transform(CThermal.maxPower(50, 0.5f))
            .addLayer(() -> PGRenderTypes::cutout)
            .defaultLoot()
            .simpleItem()
            .register();

    public static final BlockEntry<CircuitBoardBlock> CIRCUIT_BOARD = REGISTRATE.block("circuit_board", CircuitBoardBlock::new)
            
            .initialProperties(SharedProperties.stone())
            
            
            .item()
                .defaultModel()
                .tag(ModdedTags.Item.CIRCUIT_SCHEMATIC_HOLDER.tag)
                .build()
            .register();

    public static final BlockEntry<WindingBlock> WINDING = REGISTRATE.block("winding", WindingBlock::new)
            
            .initialProperties(SharedProperties.copperMetal())
            
            .transform(CResistance.setResistance(7.5))
            .transform(CThermal.maxPower(200, 1.5f))
            .addLayer(() -> PGRenderTypes::cutoutMipped)
            
            .register();

    public static final BlockEntry<DeviceConnectorBlock> DEVICE_CONNECTOR = REGISTRATE.block("device_connector", DeviceConnectorBlock::new)
            
            
            .item()
                
                .build()
            .register();

    public static final BlockEntry<SocketBlock> SOCKET = REGISTRATE.block("socket", SocketBlock::new)
            
            
            .item()
                
                .build()
            .register();

    public static final BlockEntry<RedstoneConverterBlock> REDSTONE_CONVERTER = REGISTRATE.block("redstone_converter", RedstoneConverterBlock::new)
            
            
            .transform(CResistance.setResistances("min", 5, "max", 1000))
            .transform(CThermal.maxPower(50, 0.75f))
            .item()
                
                .build()
            .register();

    public static final BlockEntry<FEInverterBlock> FE_INVERTER = REGISTRATE.block("fe_inverter", FEInverterBlock::new)
            
            
            .lang("FE Inverter")
            .item()
                
                .build()
            .register();

    public static final BlockEntry<FuseHolderBlock> FUSE_HOLDER = REGISTRATE.block("fuse_holder", FuseHolderBlock::new)
            
            .initialProperties(SharedProperties.wooden())
            
            .transform(CResistance.setResistance(0.2))
            .item()
                
                .build()
            .register();

    public static final BlockEntry<AlarmBellBlock> ALARM_BELL = REGISTRATE.block("alarm_bell", AlarmBellBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            
            .transform(CResistance.setResistance(20))
            .transform(CThermal.maxPower(50, 1.5f))
            .simpleItem()
            .register();

    public static final BlockEntry<ThermometerBlock> THERMOMETER = REGISTRATE.block("thermometer", ThermometerBlock::new)
            
            .initialProperties(SharedProperties.softMetal())
            
            .transform(ModdedDisplaySources.displaySource(ModdedDisplaySources.THERMOMETER))
            .item(ThermometerItem::new)
                
                
                .build()
            .register();

    public static final BlockEntry<RheostatBlock> RHEOSTAT = REGISTRATE.block("rheostat", RheostatBlock::new)
            .initialProperties(CONDUCTIVE_CASING)
            
            
            .transform(CStress.setNoImpact())
            .transform(CThermal.maxPower(1000, 4.0f))
            .item()
                
                .build()
            .register();

    public static final BlockEntry<GroundingRodBlock> GROUNDING_ROD = REGISTRATE.block("grounding_rod", GroundingRodBlock::new)
            .initialProperties(SharedProperties.copperMetal())
            
            
            .simpleItem()
            .register();

    public static final BlockEntry<CarbonPileCoilBlock> CARBON_PILE_COIL = REGISTRATE.block("carbon_pile_coil", CarbonPileCoilBlock::new)
            .initialProperties(SharedProperties.softMetal())
            
            
            .transform(CResistance.setResistance(50))
            .transform(CThermal.maxPower(100, 2.0f))
            .item()
                
                .build()
            .register();

    public static final BlockEntry<CarbonPileBlock> CARBON_PILE = REGISTRATE.block("carbon_pile", CarbonPileBlock::new)
            .initialProperties(() -> Blocks.COAL_BLOCK)
            
            
            .transform(CResistance.setResistance(20))
            .transform(CThermal.maxPower(1000, 2.0f))
            .register();

    public static final BlockEntry<CRTBlock> CRT = REGISTRATE.block("crt", CRTBlock::new)
            .initialProperties(() -> Blocks.GLASS)
            .lang("Cathode Ray Tube")
            
            .addLayer(() -> PGRenderTypes::translucent)
            
            .transform(CResistance.setResistances("heater", 12, "coils", 40))
            .transform(CThermal.maxPower(100, 3.0f))
            .simpleItem()
            .register();

    public static final BlockEntry<EncasedCRTBlock> ANDESITE_CRT = REGISTRATE.block("andesite_encased_crt", p -> new EncasedCRTBlock(p, () -> AllBlocks.ANDESITE_CASING))
            .initialProperties(SharedProperties.wooden())
            .lang("Andesite Encased CRT")
            
            .addLayer(() -> PGRenderTypes::translucent)
            
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .register();

    public static final BlockEntry<EncasedCRTBlock> BRASS_CRT = REGISTRATE.block("brass_encased_crt", p -> new EncasedCRTBlock(p, () -> AllBlocks.BRASS_CASING))
            .initialProperties(SharedProperties.wooden())
            .lang("Brass Encased CRT")
            
            .addLayer(() -> PGRenderTypes::translucent)
            
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .register();

    public static BlockEntry<PunchCardReaderBlock> PUNCH_CARD_READER = REGISTRATE.block("punch_card_reader", PunchCardReaderBlock::new)
            .initialProperties(SharedProperties.softMetal())
            
            .addLayer(() -> PGRenderTypes::cutoutMipped)
            
            .transform(CStress.setImpact(2))
            .transform(CResistance.setResistance(1f))
            .transform(CThermal.maxPower(10, 0.2f))
            .item()
                
                .build()
            .register();

    public static BlockEntry<SolarPanelBlock> SOLAR_PANEL = REGISTRATE.block("solar_panel", SolarPanelBlock::new)
            .initialProperties(SharedProperties.softMetal())
            
            .onRegister(VisualCompat.connectedTextures(SolarPanelCTBehaviour::new))
            .item()
                
                .build()
            .register();

    public static BlockEntry<SolarPanelBearingBlock> SOLAR_PANEL_BEARING = REGISTRATE.block("solar_panel_bearing", SolarPanelBearingBlock::new)
            .initialProperties(SharedProperties.softMetal())
            .addLayer(() -> PGRenderTypes::cutoutMipped)
            
            .item()
                
                .build()
            .register();

    public static final BlockEntry<CeilingTileSolarBlock> CEILING_TILE_SOLAR = REGISTRATE.block("ceiling_tile_solar", CeilingTileSolarBlock::new)
            
            .initialProperties(SharedProperties.stone())
            
            .onRegister(VisualCompat.connectedTextures(CeilingTileSolarBlockCTBehaviour::new))
            
            .register();

    public static BlockEntry<ModularDisplayBlock> MODULAR_DISPLAY = REGISTRATE.block("modular_display", ModularDisplayBlock::new)
            .initialProperties(SharedProperties.stone())
            
            
            .defaultLoot()
            .item()
            
            .build()
            .register();

    public static BlockEntry<StringLightBlock> STRING_LIGHT_BLOCK = REGISTRATE.block("string_light_block", StringLightBlock::new)
            
            .register();

    static {
        EncasingRegistry.addVariant(CRT.get(), ANDESITE_CRT.get());
        EncasingRegistry.addVariant(CRT.get(), BRASS_CRT.get());
    }

    public static void register() {
        BlockMovementChecks.registerAttachedCheck((BlockState state, Level world, BlockPos pos, Direction direction) -> {
            if (state.getBlock() instanceof BatteryBlock && ConnectivityHandler.isConnected(world, pos, pos.relative(direction)))
                return CheckResult.SUCCESS;

            return CheckResult.PASS;
        });
    }
}
