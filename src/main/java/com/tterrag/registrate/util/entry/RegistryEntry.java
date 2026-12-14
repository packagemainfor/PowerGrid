package com.tterrag.registrate.util.entry;

import com.tterrag.registrate.fabric.RegistryObject;
import net.minecraft.resources.Identifier;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class RegistryEntry<R, S extends R> implements com.tterrag.registrate.util.nullness.NonNullSupplier<S> {
    private final Identifier id;
    private final RegistryObject<S> object;

    public RegistryEntry(RegistryObject<S> object) {
        this.object = object;
        this.id = object.getId();
    }

    public RegistryEntry(Identifier id, S value) {
        this(new RegistryObject<>(id, value));
    }

    @Override
    public S get() {
        return object.get();
    }

    public Identifier getId() {
        return id;
    }

    public com.tterrag.registrate.util.nullness.NonNullSupplier<S> asSupplier() {
        return this;
    }

    public boolean isPresent() {
        return true;
    }

    public Optional<RegistryEntry<R, S>> filter(Predicate<R> predicate) {
        return predicate.test(get()) ? Optional.of(this) : Optional.empty();
    }

    public <X> boolean is(X entry) {
        return get() == entry;
    }

    public Supplier<S> lazy() {
        return this;
    }
}
