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

import com.mojang.serialization.MapCodec;
import org.patryk3211.powergrid.utility.registries.DeferredRegister;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.patryk3211.powergrid.PowerGrid;
import org.patryk3211.powergrid.electricity.electromagnet.MagnetizationParticleData;
import org.patryk3211.powergrid.electricity.particles.SparkParticleData;
import org.patryk3211.powergrid.electricity.particles.ZapParticleData;

public class ModdedParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(PowerGrid.MOD_ID, Registries.PARTICLE_TYPE);

    public static final ParticleType<MagnetizationParticleData> MAGNETIZATION =
            register("magnetization", MagnetizationParticleData.MAP_CODEC, MagnetizationParticleData.STREAM_CODEC);
    public static final ParticleType<SparkParticleData> CUBE_SPARK =
            register("spark", SparkParticleData.MAP_CODEC, SparkParticleData.STREAM_CODEC);
    public static final ParticleType<ZapParticleData> ZAP =
            register("zap", ZapParticleData.MAP_CODEC, ZapParticleData.STREAM_CODEC);

    private static <T extends ParticleOptions> ParticleType<T> register(String name, MapCodec<T> codec,
                                                                        StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        var type = new ParticleType<T>(false) {
            @Override
            public MapCodec<T> codec() {
                return codec;
            }

            @Override
            public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
                return streamCodec;
            }
        };
        PARTICLE_TYPES.register(name, () -> type);
        return type;
    }

    @SuppressWarnings("EmptyMethod")
    public static void register() { /* Initialize static fields. */ }
}
