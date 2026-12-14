package com.tterrag.registrate.fabric;

import com.tterrag.registrate.util.nullness.NonNullSupplier;
import net.minecraft.resources.Identifier;

/**
 * Minimal replacement for the Fabric Registrate registry object wrapper.
 */
public class RegistryObject<T> implements NonNullSupplier<T> {
    private final Identifier id;
    private final T value;

    public RegistryObject(Identifier id, T value) {
        this.id = id;
        this.value = value;
    }

    public Identifier getId() {
        return id;
    }

    @Override
    public T get() {
        return value;
    }
}
