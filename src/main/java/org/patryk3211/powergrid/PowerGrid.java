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

import com.zurrtum.create.api.behaviour.movement.MovementBehaviour;
import com.zurrtum.create.api.contraption.BlockMovementChecks;
import com.zurrtum.create.api.registry.CreateRegistries;
import com.zurrtum.create.content.kinetics.fan.processing.FanProcessingType;
import com.zurrtum.create.infrastructure.config.AllConfigs;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.patryk3211.powergrid.utility.registries.DeferredRegister;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.patryk3211.powergrid.advancements.PowerGridTriggers;
import net.minecraft.world.level.block.state.BlockState;
import org.patryk3211.powergrid.circuits.components.Components;
import org.patryk3211.powergrid.collections.*;
import org.patryk3211.powergrid.compat.sable.SableUtils;
import org.patryk3211.powergrid.electricity.GlobalElectricNetworks;
import org.patryk3211.powergrid.electricity.deviceconnector.DeviceConnectorBlockEntity;
import org.patryk3211.powergrid.electricity.fan.ElectricFanBlockEntity;
import org.patryk3211.powergrid.electricity.febridge.FEInverterBlockEntity;
import org.patryk3211.powergrid.electricity.heater.HeaterFanProcessingTypes;
import org.patryk3211.powergrid.electricity.light.string.StringLightCordRecipe;
import org.patryk3211.powergrid.electricity.redstoneconverter.RedstoneConverterRegistry;
import org.patryk3211.powergrid.electricity.sim.ElectricalNetwork;
import org.patryk3211.powergrid.electricity.sim.solver.NativeMNA;
import org.patryk3211.powergrid.electricity.solarpanel.SolarPanelBlock;
import org.patryk3211.powergrid.electricity.wire.EntityWireInteraction;
import org.patryk3211.powergrid.electricity.wire.WireItem;
import org.patryk3211.powergrid.equipment.thunder.LightningRodMovementBehaviour;
import org.patryk3211.powergrid.fabric.PowerGridImpl;
import org.patryk3211.powergrid.equipment.portablebattery.PortableBatteryItem;
import org.patryk3211.powergrid.kinetics.punchcard.PunchCardReaderBlockEntity;
import org.patryk3211.powergrid.network.packets.NegotiateSyncC2SPacket;
import org.patryk3211.powergrid.network.PlayerSelectionImpl;
import org.patryk3211.powergrid.utility.Lang;
import org.patryk3211.powergrid.utility.proxy.SubstituteBlockEntityProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PowerGrid {
	public static final String MOD_ID = "powergrid";

	public static final Logger LOGGER = LoggerFactory.getLogger(PowerGrid.class);

	public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(MOD_ID, Registries.RECIPE_SERIALIZER);
	public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(MOD_ID, Registries.RECIPE_TYPE);
	public static final DeferredRegister<FanProcessingType> FAN_PROCESSING_TYPES = DeferredRegister.create(MOD_ID, CreateRegistries.FAN_PROCESSING_TYPE.key());

	public static AbstractPowerGridRegistrate REGISTRATE;

	public static void init() {
		LOGGER.info("Power grid starting, prepare to be electrocuted");
		ElectricalNetwork.LOGGER = LOGGER;

		NativeMNA.tryLoad();
		if(FabricLoader.getInstance().isModLoaded("sable")) {
			SableUtils.makeFullProxy();
		} else {
			SableUtils.makeDummyProxy();
		}

		ModdedSoundEvents.prepare();

		REGISTRATE = createRegistrate();
		finalizeRegistrate();

		register();

		registerArchitecturyEvents();
		ModPackets.PACKETS.registerC2SListener();
		ModPackets.PACKETS.registerS2CListener();
	}

	public static void registerArchitecturyEvents() {
		ServerLifecycleEvents.SERVER_STARTED.register(PlayerSelectionImpl::setServer);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> PlayerSelectionImpl.setServer(null));
		ServerTickEvents.START_LEVEL_TICK.register(GlobalElectricNetworks::preTick);
		ServerTickEvents.END_LEVEL_TICK.register(GlobalElectricNetworks::postTick);
		ServerTickEvents.END_SERVER_TICK.register(EntityWireInteraction::postTick);
		ServerLevelEvents.UNLOAD.register((server, world) -> GlobalElectricNetworks.unloadWorld(world));
		ServerLifecycleEvents.SERVER_STARTING.register(server -> setup());
		CommandRegistrationCallback.EVENT.register(ModdedCommands::register);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> playerJoin(handler.player));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> playerQuit(handler.player));
		ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) -> playerChangeDimension(player, origin.dimension(), destination.dimension()));
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> WireItem.useOn(player, hand, hitResult.getBlockPos(), hitResult.getDirection()));
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for(var player : server.getPlayerList().getPlayers())
				playerPre(player);
		});
	}

	private static void setup() {
		RedstoneConverterRegistry.init();
		ModdedAdvancements.register();
	}

	private static void playerQuit(ServerPlayer player) {
		NegotiateSyncC2SPacket.SYNC_TYPES.remove(player);
	}

	private static void playerJoin(ServerPlayer player) {
		if(player.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_ADMIN) && !ModdedConfigs.server().isUpToDate()) {
			player.sendSystemMessage(Lang.translateDirect("message.outdated_configs"));
			player.sendSystemMessage(Component.empty()
					.append(Lang.translateDirect("message.reset_configs")
							.withStyle(Style.EMPTY.withColor(ChatFormatting.BLUE)
									.withClickEvent(new ClickEvent.RunCommand("/powergrid reset_configs")))
					).append(Component.literal(" "))
					.append(Lang.translateDirect("message.disable_config_message")
							.withStyle(Style.EMPTY.withColor(ChatFormatting.BLUE)
									.withClickEvent(new ClickEvent.RunCommand("/powergrid ignore_configs")))
					)
			);
		}
	}

	private static void playerPre(Player player) {
		if (player.level().isClientSide())
		return;

		ItemStack chestStack = player.getItemBySlot(EquipmentSlot.CHEST);
		if (!(chestStack.getItem() instanceof PortableBatteryItem battery))
		return;

		battery.onWornTick(chestStack, player);
  }
  
	private static void playerChangeDimension(ServerPlayer player, ResourceKey<Level> oldDim, ResourceKey<Level> newDim) {
		GlobalElectricNetworks.dropTrackers(player, oldDim);
	}

	private static void register() {
		registerRecipes();
		HeaterFanProcessingTypes.register();

		SubstituteBlockEntityProvider.INSTANCE.registerDefault(DeviceConnectorBlockEntity.class, DeviceConnectorBlockEntity::new);
		SubstituteBlockEntityProvider.INSTANCE.registerDefault(PunchCardReaderBlockEntity.class, PunchCardReaderBlockEntity::new);
		SubstituteBlockEntityProvider.INSTANCE.registerDefault(ElectricFanBlockEntity.class, ElectricFanBlockEntity::new);
		SubstituteBlockEntityProvider.INSTANCE.registerDefault(FEInverterBlockEntity.class, FEInverterBlockEntity::new);
		SubstituteBlockEntityProvider.INSTANCE.lock();

		ModdedDisplaySources.register();
		ModdedBlocks.register();
		ModdedItems.register();
		ModdedFluids.register();
		ModdedBlockEntities.register();
		ModdedEntities.register();
		ModdedConfigs.register();
		ModdedMenus.register();
		Components.register();
		ModdedContraptions.register();

		ModdedParticles.register();

		ModdedDataComponents.REGISTER.register();
		RECIPE_SERIALIZERS.register();
		RECIPE_TYPES.register();
		FAN_PROCESSING_TYPES.register();
		ModdedParticles.PARTICLE_TYPES.register();

		MovementBehaviour.REGISTRY.register(Blocks.LIGHTNING_ROD.asList().getFirst(), new LightningRodMovementBehaviour());
		registerBlockMovementChecks();
	}

	public static void onRegister(Registry<?> registry) {
		if(registry == BuiltInRegistries.TRIGGER_TYPES) {
			ModdedAdvancements.register();
			PowerGridTriggers.register();
		}
	}

	public static Identifier asResource(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public static Identifier texture(String path) {
		return asResource("textures/" + path + ".png");
	}

	public static AbstractPowerGridRegistrate createRegistrate() {
		return PowerGridImpl.createRegistrate();
	}

	public static void registerRecipes() {

		RECIPE_SERIALIZERS.register("crafting_special_string_light_cord", () -> StringLightCordRecipe.SERIALIZER);
	}

	public static void registerBlockMovementChecks(){
		BlockMovementChecks.registerAttachedCheck((state, world, pos, direction) -> {
			if (!(state.getBlock() instanceof SolarPanelBlock))
				return BlockMovementChecks.CheckResult.PASS;
			BlockState neighbor = world.getBlockState(pos.relative(direction));
			if (neighbor.getBlock() instanceof SolarPanelBlock)
				return BlockMovementChecks.CheckResult.SUCCESS;

			return BlockMovementChecks.CheckResult.PASS;
		});
	}

	public static void finalizeRegistrate() {
		PowerGridImpl.finalizeRegistrate();
	}

	private static Platform platform = null;

	public enum Platform {
		FABRIC, NEOFORGE
	}

	public static Platform getPlatform() {
		if(platform == null) {
			var str = System.getProperty("powergrid.platform", "auto");
			platform = switch(str.toLowerCase()) {
				case "fabric" -> Platform.FABRIC;
				case "forge" -> Platform.NEOFORGE;
				case "auto" -> Platform.FABRIC;
				default -> throw new IllegalArgumentException("Unknown output platform specified, allowed values: [fabric, forge]");
			};
		}
		return platform;
	}

	public static <T> T forPlatform(T fabric, T forge) {
		return switch(getPlatform()) {
			case FABRIC -> fabric;
			case NEOFORGE -> forge;
		};
	}

	public static int maxRPM() {
		return AllConfigs.server().kinetics.maxRotationSpeed.get();
	}
}