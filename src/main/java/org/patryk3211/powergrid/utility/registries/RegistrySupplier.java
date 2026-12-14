package org.patryk3211.powergrid.utility.registries;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

public class RegistrySupplier<T> implements Supplier<T> {
    private final Registry<T> registry;
    private final Identifier id;
    private final Supplier<? extends T> supplier;
    private T value;

    RegistrySupplier(Registry<T> registry, Identifier id, Supplier<? extends T> supplier) {
        this.registry = registry;
        this.id = id;
        this.supplier = supplier;
    }

    void register() {
        value = Registry.register(registry, id, supplier.get());
    }

    public Identifier getId() {
        return id;
    }

    @Override
    public T get() {
        return value != null ? value : registry.getValue(id);
    }
}
