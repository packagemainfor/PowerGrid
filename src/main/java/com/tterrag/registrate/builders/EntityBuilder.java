package com.tterrag.registrate.builders;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.ClientRegistrations;
import com.tterrag.registrate.util.entry.EntityEntry;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;


import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class EntityBuilder<T extends Entity, P> extends AbstractBuilder<EntityType<?>, EntityType<T>, P, EntityBuilder<T, P>> {

    private final EntityType.Builder<T> builder;
    private NonNullSupplier<NonNullFunction<EntityRendererProvider.Context, EntityRenderer>> renderer;

    public EntityBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
                         EntityType.EntityFactory<T> factory, MobCategory classification) {
        super(owner, parent, name, callback, Registries.ENTITY_TYPE);
        this.builder = EntityType.Builder.of(factory, classification);
    }

    @Override
    protected EntityType<T> createEntry() {
        return builder.build(ResourceKey.create(Registries.ENTITY_TYPE, getOwner().asResource(getName())));
    }

    @Override
    protected com.tterrag.registrate.util.entry.RegistryEntry<EntityType<?>, EntityType<T>> createEntryWrapper(com.tterrag.registrate.fabric.RegistryObject<EntityType<T>> object) {
        return new EntityEntry<>(object);
    }

    @Override
    @SuppressWarnings("unchecked")
    public EntityEntry<T> register() {
        return (EntityEntry<T>) super.register();
    }

    public EntityBuilder<T, P> properties(NonNullConsumer<EntityType.Builder<T>> cons) {
        cons.accept(builder);
        return this;
    }

    public EntityBuilder<T, P> renderer(NonNullSupplier<NonNullFunction<EntityRendererProvider.Context, EntityRenderer>> renderer) {
        this.renderer = renderer;
        ClientRegistrations.CLIENT_CALLBACKS.add(() -> {
            if (this.renderer != null) {
                ClientRegistrations.ENTITY_RENDERERS.add(new ClientRegistrations.EntityRendererHolder(
                        this.getEntry(), (EntityRendererProvider) this.renderer.get()::apply));
            }
        });
        return this;
    }

    public EntityBuilder<T, P> attributes(java.util.function.Supplier<net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder> attributes) {
        return this;
    }

    public EntityBuilder<T, P> lang(String name) {
        return this;
    }

    public EntityBuilder<T, P> defaultLang() {
        return this;
    }

    public EntityBuilder<T, P> defaultSpawnEgg(int primaryColor, int secondaryColor) {
        return this;
    }

    public EntityBuilder<T, P> spawnEgg(int primaryColor, int secondaryColor) {
        return this;
    }
}
