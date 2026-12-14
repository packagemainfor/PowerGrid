package com.tterrag.registrate.builders;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

public abstract class AbstractBuilder<R, T extends R, P, S extends AbstractBuilder<R, T, P, S>> implements Builder<R, T, P, S> {

    protected final AbstractRegistrate<?> owner;
    protected final P parent;
    protected final String name;
    protected final BuilderCallback callback;
    protected final ResourceKey<? extends Registry<R>> registryKey;

    private RegistryEntry<R, T> entry;

    protected AbstractBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
                              ResourceKey<? extends Registry<R>> registryKey) {
        this.owner = owner;
        this.parent = parent;
        this.name = name;
        this.callback = callback;
        this.registryKey = registryKey;
    }

    protected abstract T createEntry();

    @Override
    public RegistryEntry<R, T> register() {
        if (entry == null) {
            entry = callback.accept(name, registryKey, this, this::createEntry, this::createEntryWrapper);
        }
        return entry;
    }

    protected RegistryEntry<R, T> createEntryWrapper(com.tterrag.registrate.fabric.RegistryObject<T> object) {
        return new RegistryEntry<>(object);
    }

    @Override
    public NonNullSupplier<T> asSupplier() {
        return () -> getEntry();
    }

    @Override
    public AbstractRegistrate<?> getOwner() {
        return owner;
    }

    @Override
    public P getParent() {
        return parent;
    }

    @Override
    public String getName() {
        return name;
    }

    protected BuilderCallback getCallback() {
        return callback;
    }

    @Override
    public ResourceKey<? extends Registry<R>> getRegistryKey() {
        return registryKey;
    }

    @SuppressWarnings("unchecked")
    public S transform(NonNullUnaryOperator<S> transform) {
        return transform.apply((S) this);
    }

    @SuppressWarnings("unchecked")
    public S lang(String localizedName) {
        return (S) this;
    }
    @SuppressWarnings("unchecked")
    public <X extends com.tterrag.registrate.providers.RegistrateProvider> S addMiscData(com.tterrag.registrate.providers.ProviderType<X> type, com.tterrag.registrate.util.nullness.NonNullConsumer<X> consumer) {
        return (S) this;
    }

    public S tag(TagKey<R>... tags) {
        return (S) this;
    }
}
