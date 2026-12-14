package org.patryk3211.powergrid.utility.registries;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Minimal local stand-in for Architectury's deferred registry helper.
 * Entries are registered into the target registry when {@link #register()} is called.
 */
public class DeferredRegister<T> {
    private final String modId;
    private final ResourceKey<? extends Registry<T>> registryKey;
    private final List<RegistrySupplier<T>> entries = new ArrayList<>();

    private DeferredRegister(String modId, ResourceKey<? extends Registry<T>> registryKey) {
        this.modId = modId;
        this.registryKey = registryKey;
    }

    public static <T> DeferredRegister<T> create(String modId, ResourceKey<? extends Registry<T>> registryKey) {
        return new DeferredRegister<>(modId, registryKey);
    }

    @SuppressWarnings("unchecked")
    private Registry<T> registry() {
        return (Registry<T>) BuiltInRegistries.REGISTRY.getValue(registryKey.identifier());
    }

    public RegistrySupplier<T> register(String name, Supplier<? extends T> supplier) {
        var entry = new RegistrySupplier<>(registry(), Identifier.fromNamespaceAndPath(modId, name), supplier);
        entries.add(entry);
        return entry;
    }

    public void register() {
        for(var entry : entries)
            entry.register();
    }
}
