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
package org.patryk3211.powergrid.config;
import org.patryk3211.powergrid.electricity.light.string.StringLightCordRecipe;
import org.patryk3211.powergrid.collections.ModdedTags;
import org.patryk3211.powergrid.collections.ModdedItems;
import org.patryk3211.powergrid.collections.ModdedEntities;
import org.patryk3211.powergrid.collections.ModdedBlocks;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.EntityType;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.resources.ResourceKey;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.HolderLookup;
import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.ItemEntry;

import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleOpenHashMap;
import com.zurrtum.create.catnip.config.ConfigBase;
import com.zurrtum.create.catnip.registry.RegisteredObjectsHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import com.zurrtum.create.catnip.config.Builder;
import com.zurrtum.create.catnip.config.DoubleRawValue;
import org.jetbrains.annotations.Nullable;
import org.patryk3211.powergrid.PowerGrid;

import java.util.HashMap;
import java.util.Map;
import java.util.function.DoubleSupplier;

public class CThermal extends ConfigBase implements ThermalValues.Provider {
    private static final int VERSION = 1;

    private static final Object2DoubleMap<Identifier> DEFAULT_THERMAL_MASS = new Object2DoubleOpenHashMap<>();
    private static final Object2DoubleMap<Identifier> DEFAULT_POWERS = new Object2DoubleOpenHashMap<>();

    protected final Map<Identifier, DoubleRawValue> thermalMasses = new HashMap<>();
    protected final Map<Identifier, DoubleRawValue> power = new HashMap<>();

    @Override
    public void registerAll(Builder builder) {
        builder.comment(".", Comments.thermalMass)
                .push("mass");
        DEFAULT_THERMAL_MASS.forEach((id, value) -> this.thermalMasses.put(id, builder.define(id.getPath(), value)));
        builder.pop();

        builder.comment(".", Comments.watt, Comments.power)
                .push("power");
        DEFAULT_POWERS.forEach((id, value) -> this.power.put(id, builder.define(id.getPath(), value)));
        builder.pop();
    }

    @Override
    public String getName() {
        return "thermal-v" + VERSION;
    }

    @Nullable
    @Override
    public DoubleSupplier getMass(Block block) {
        var id = RegisteredObjectsHelper.getKeyOrThrow(block);
        var entry = thermalMasses.get(id);
        return entry == null ? null : entry::get;
    }

    @Nullable
    @Override
    public DoubleSupplier getPower(Block block) {
        var id = RegisteredObjectsHelper.getKeyOrThrow(block);
        var entry = power.get(id);
        return entry == null ? null : entry::get;
    }

    public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> maxPower(double power, double thermalMass) {
        return builder -> {
            assertFromPowerGrid(builder);
            var id = PowerGrid.asResource(builder.getName());
            DEFAULT_THERMAL_MASS.put(id, thermalMass);
            DEFAULT_POWERS.put(id, power);
            return builder;
        };
    }

    private static void assertFromPowerGrid(BlockBuilder<?, ?> builder) {
        if (!builder.getOwner().getModid().equals(PowerGrid.MOD_ID)) {
            throw new IllegalStateException("Non-Power Grid blocks cannot be added to Power Grid's config.");
        }
    }

    private static class Comments {
        static String watt = "[in Watts]";
        static String thermalMass = "Configures the amount of energy needed to raise the temperature of the device (this allows for higher temporary loads)";
        static String power = "Configures the maximum power dissipated by the device";
    }
}
