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
package org.patryk3211.powergrid.network.packets;
import org.patryk3211.powergrid.PowerGrid;
import org.patryk3211.powergrid.kinetics.variac.VariacBlockEntity;
import org.patryk3211.powergrid.kinetics.rheostat.RheostatBlockEntity;
import org.patryk3211.powergrid.kinetics.rheostat.RheostatBlock;
import org.patryk3211.powergrid.kinetics.punchcard.PunchCardReaderBlockEntity;
import org.patryk3211.powergrid.kinetics.plotter.PlotterBlockEntity;
import org.patryk3211.powergrid.kinetics.generator.winding.WindingBlock;
import org.patryk3211.powergrid.kinetics.generator.housing.GeneratorHousing;
import org.patryk3211.powergrid.kinetics.generator.clutch.GeneratorClutchBlockEntity;
import org.patryk3211.powergrid.electricity.wire.powercord.SplitCordEndpoint;
import org.patryk3211.powergrid.electricity.wire.powercord.SocketEndpoint;
import org.patryk3211.powergrid.electricity.wire.powercord.ICordEndpoint;
import org.patryk3211.powergrid.electricity.wire.powercord.CordEntity;
import org.patryk3211.powergrid.electricity.wire.powercord.AutoCordEndpoint;
import org.patryk3211.powergrid.electricity.wire.IWireEndpoint;
import org.patryk3211.powergrid.electricity.wire.HangingWireEntity;
import org.patryk3211.powergrid.electricity.wire.BlockWireEndpoint;
import org.patryk3211.powergrid.electricity.wire.BaseWireEntity;
import org.patryk3211.powergrid.electricity.transformer.TransformerSmallBlock;
import org.patryk3211.powergrid.electricity.transformer.TransformerMediumBlock;
import org.patryk3211.powergrid.electricity.transformer.NetherTransformerBlock;
import org.patryk3211.powergrid.electricity.solarpanel.SolarPanelBlockEntity;
import org.patryk3211.powergrid.electricity.solarpanel.SolarPanelBlock;
import org.patryk3211.powergrid.electricity.sim.node.VoltageSourceCoupling;
import org.patryk3211.powergrid.electricity.redstoneconverter.RedstoneConverterBlockEntity;
import org.patryk3211.powergrid.electricity.modulardisplay.modules.ZeroToNineNumberModule;
import org.patryk3211.powergrid.electricity.modulardisplay.modules.AlphabetLetterModule;
import org.patryk3211.powergrid.electricity.modulardisplay.ModularDisplayBlockEntity;
import org.patryk3211.powergrid.electricity.modulardisplay.DisplayModuleType;
import org.patryk3211.powergrid.electricity.light.string.StringLightCordEntity;
import org.patryk3211.powergrid.electricity.light.string.PatternData;
import org.patryk3211.powergrid.electricity.light.fixture.LightFixtureBlockEntity;
import org.patryk3211.powergrid.electricity.light.fixture.LightFixtureBlock;
import org.patryk3211.powergrid.electricity.heater.HeaterBlockEntity;
import org.patryk3211.powergrid.electricity.GlobalElectricNetworks;
import org.patryk3211.powergrid.electricity.gauge.CurrentGaugeBlockEntity;
import org.patryk3211.powergrid.electricity.fuse.FuseState;
import org.patryk3211.powergrid.electricity.fuse.FuseHolderBlock;
import org.patryk3211.powergrid.electricity.electromagnet.ElectromagnetBlockEntity;
import org.patryk3211.powergrid.electricity.electricswitch.SurfaceSwitchBlock;
import org.patryk3211.powergrid.electricity.electricswitch.HvSwitchBlockEntity;
import org.patryk3211.powergrid.electricity.electricswitch.HvBreakerBlockEntity;
import org.patryk3211.powergrid.electricity.crt.CRTBlock;
import org.patryk3211.powergrid.electricity.creative.CreativeSourceBlockEntity;
import org.patryk3211.powergrid.electricity.creative.CreativeResistorBlockEntity;
import org.patryk3211.powergrid.electricity.carbonpile.CarbonPileCoilBlockEntity;
import org.patryk3211.powergrid.electricity.carbonpile.CarbonPileCoilBlock;
import org.patryk3211.powergrid.electricity.carbonpile.CarbonPileBlock;
import org.patryk3211.powergrid.electricity.battery.MultiBlockBatteryEntity;
import org.patryk3211.powergrid.electricity.battery.BatteryBlockEntity;
import org.patryk3211.powergrid.electricity.basinheater.BasinHeaterBlock;
import org.patryk3211.powergrid.electricity.base.ThermalBehaviour;
import org.patryk3211.powergrid.electricity.base.ElectricBehaviour;
import org.patryk3211.powergrid.collections.ModdedItems;
import org.patryk3211.powergrid.collections.ModdedDataComponents;
import org.patryk3211.powergrid.collections.ModdedBlocks;
import org.patryk3211.powergrid.circuits.circuitboard.CircuitBoardBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.util.Mth;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import org.joml.Math;
import org.joml.Vector3f;
import org.patryk3211.powergrid.electricity.particles.SparkParticleData;
import org.patryk3211.powergrid.electricity.particles.ZapParticleData;
import org.patryk3211.powergrid.network.S2CPacket;
import org.patryk3211.powergrid.utility.ClientSideAccess;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class ZapProjectileS2CPacket implements S2CPacket {
    private enum Type {
        BLOCK_HIT,
        ENTITY_HIT
    }

    private final Type type;
    private Vector3f pos;
    private Direction dir;

    private int targetEntity;
    private List<Integer> affectedEntities;

    public ZapProjectileS2CPacket(BlockHitResult hit) {
        type = Type.BLOCK_HIT;
        pos = hit.getLocation().toVector3f();
        dir = hit.getDirection();
    }

    public ZapProjectileS2CPacket(Entity target, Collection<Entity> affected) {
        type = Type.ENTITY_HIT;
        targetEntity = target.getId();
        affectedEntities = affected.stream().map(Entity::getId).collect(Collectors.toList());
    }

    public ZapProjectileS2CPacket(FriendlyByteBuf buf) {
        type = buf.readEnum(Type.class);
        switch(type) {
            case BLOCK_HIT -> {
                pos = buf.readVector3f();
                dir = buf.readEnum(Direction.class);
            }
            case ENTITY_HIT -> {
                targetEntity = buf.readInt();

                int len = buf.readInt();
                affectedEntities = new ArrayList<>();
                for(int i = 0; i < len; ++i) {
                    affectedEntities.add(buf.readInt());
                }
            }
        }
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeEnum(type);
        switch(type) {
            case BLOCK_HIT -> {
                buf.writeVector3f(pos);
                buf.writeEnum(dir);
            }
            case ENTITY_HIT -> {
                buf.writeInt(targetEntity);
                buf.writeInt(affectedEntities.size());
                for(var i : affectedEntities) {
                    buf.writeInt(i);
                }
            }
        }
    }

    @Override
    public void handle(Minecraft mc) {
        var world = ClientSideAccess.world();
        switch(type) {
            case BLOCK_HIT -> SparkParticleData.explodeParticles(world, pos.x, pos.y, pos.z, dir, 20);
            case ENTITY_HIT -> {
                var target = world.getEntity(targetEntity);
                if(target == null)
                    return;
                var origin = target.getBoundingBox().getCenter();
                for(var id : affectedEntities) {
                    var entity = world.getEntity(id);
                    if(entity == null)
                        continue;
                    var end = entity.getBoundingBox().getCenter();
                    world.addAlwaysVisibleParticle(new ZapParticleData(end, true), true, origin.x, origin.y, origin.z, 0, 0, 0);
                    var r = world.getRandom();
                    for(int i = 0; i < 10; ++i) {
                        float pos = r.nextFloat();
                        var x = Math.lerp(pos, origin.x, end.x);
                        var y = Math.lerp(pos, origin.y, end.y);
                        var z = Math.lerp(pos, origin.z, end.z);
                        world.addParticle(SparkParticleData.INSTANCE, x, y, z,
                                r.nextFloat() - 0.5f, r.nextFloat() - 0.5f, r.nextFloat() - 0.5f);
                    }
                }
            }
        }
    }
}