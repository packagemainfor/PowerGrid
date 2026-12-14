package com.tterrag.registrate.builders;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.fabric.RegistryObject;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/**
 * Minimal re-implementation of Registrate's builder callback for the PowerGrid 26.2 port.
 */
@FunctionalInterface
public interface BuilderCallback {

    <R, T extends R> RegistryEntry<R, T> accept(String name, ResourceKey<? extends Registry<R>> type,
                                                Builder<R, T, ?, ?> builder, com.tterrag.registrate.util.nullness.NonNullSupplier<? extends T> factory,
                                                NonNullFunction<RegistryObject<T>, ? extends RegistryEntry<R, T>> entryFactory);

    default <R, T extends R> RegistryEntry<R, T> accept(String name, ResourceKey<? extends Registry<R>> type,
                                                       Builder<R, T, ?, ?> builder, com.tterrag.registrate.util.nullness.NonNullSupplier<? extends T> factory) {
        return accept(name, type, builder, factory, object -> new RegistryEntry<>(object));
    }

    default <R> void addRegisterCallback(String name, ResourceKey<? extends Registry<R>> registryType, NonNullConsumer<? super R> callback) {
    }
}
