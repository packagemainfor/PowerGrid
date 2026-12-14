package com.tterrag.registrate.builders;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/**
 * Minimal re-implementation of Registrate's builder API for the PowerGrid 26.2 port.
 */
public interface Builder<R, T extends R, P, S extends Builder<R, T, P, S>> extends NonNullSupplier<RegistryEntry<R, T>> {

    RegistryEntry<R, T> register();

    AbstractRegistrate<?> getOwner();

    P getParent();

    String getName();

    ResourceKey<? extends Registry<R>> getRegistryKey();

    @Override
    default RegistryEntry<R, T> get() {
        return getOwner().get(getName(), getRegistryKey());
    }

    default T getEntry() {
        return get().get();
    }

    NonNullSupplier<T> asSupplier();

    @SuppressWarnings("unchecked")
    default S onRegister(NonNullConsumer<? super T> callback) {
        ((AbstractRegistrate) getOwner()).addRegisterCallback(getName(), getRegistryKey(), (com.tterrag.registrate.util.nullness.NonNullConsumer) callback);
        return (S) this;
    }

    @SuppressWarnings("unchecked")
    default <OR> S onRegisterAfter(ResourceKey<? extends Registry<OR>> dependencyType, NonNullConsumer<? super T> callback) {
        getOwner().addRegisterCallback(dependencyType, () -> callback.accept(getEntry()));
        return (S) this;
    }

    @SuppressWarnings("unchecked")
    default <R2, T2 extends R2, P2, S2 extends Builder<R2, T2, P2, S2>> S2 transform(NonNullFunction<S, S2> func) {
        return func.apply((S) this);
    }

    default P build() {
        register();
        return getParent();
    }
}
