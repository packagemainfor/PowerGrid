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
package org.patryk3211.powergrid.collections.fabric;
import net.minecraft.world.item.Item;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.registries.Registries;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;
import com.tterrag.registrate.builders.ItemBuilder;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.WaterFluid;
import org.patryk3211.powergrid.PowerGrid;

import static net.minecraft.world.level.material.FlowingFluid.LEVEL;

public class ModdedFluidsImpl {
    public static final AcidFluid.Source ACID_SOURCE = new AcidFluid.Source();
    public static final AcidFluid.Flowing ACID_FLOWING = new AcidFluid.Flowing();

    public abstract static class AcidFluid extends WaterFluid {
        @Override
        public Fluid getFlowing() {
            return ACID_FLOWING;
        }

        @Override
        public Fluid getSource() {
            return ACID_SOURCE;
        }

        public static class Source extends AcidFluid {
            @Override
            public int getAmount(FluidState state) {
                return 8;
            }

            @Override
            public boolean isSource(FluidState state) {
                return true;
            }
        }

        public static class Flowing extends AcidFluid {
            @Override
            protected void createFluidStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Fluid, FluidState> builder) {
                super.createFluidStateDefinition(builder);
                builder.add(LEVEL);
            }

            @Override
            public int getAmount(FluidState state) {
                return state.getValue(LEVEL);
            }

            @Override
            public boolean isSource(FluidState state) {
                return false;
            }
        }
    }

    public static Fluid acid() {
        return ACID_SOURCE;
    }

    public static Fluid acidFlowing() {
        return ACID_FLOWING;
    }

    public static void platformInit() {
        Registry.register(BuiltInRegistries.FLUID, PowerGrid.asResource("acid"), ACID_SOURCE);
        Registry.register(BuiltInRegistries.FLUID, PowerGrid.asResource("acid_flowing"), ACID_FLOWING);
    }
}
