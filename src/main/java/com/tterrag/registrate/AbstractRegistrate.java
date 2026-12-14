package com.tterrag.registrate;

import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.builders.BlockEntityBuilder;
import com.tterrag.registrate.builders.Builder;
import com.tterrag.registrate.builders.BuilderCallback;
import com.tterrag.registrate.builders.EntityBuilder;
import com.tterrag.registrate.builders.FluidBuilder;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.builders.MenuBuilder;
import com.tterrag.registrate.fabric.RegistryObject;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.providers.RegistrateProvider;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Minimal re-implementation of Registrate's central registry helper for the PowerGrid 26.2 port.
 * Entries are registered immediately instead of through loader-specific registry events.
 */
public abstract class AbstractRegistrate<S extends AbstractRegistrate<S>> implements BuilderCallback {

    private final String modid;
    private final Map<String, Map<ResourceKey<? extends Registry<?>>, List<NonNullConsumer<?>>>> registerCallbacks = new HashMap<>();
    private final Map<ResourceKey<? extends Registry<?>>, List<Runnable>> registryCallbacks = new HashMap<>();
    private final Set<ResourceKey<? extends Registry<?>>> registeredRegistries = new HashSet<>();

    protected AbstractRegistrate(String modid) {
        this.modid = modid;
    }

    public String getModid() {
        return modid;
    }

    public Identifier asResource(String path) {
        return Identifier.fromNamespaceAndPath(modid, path);
    }

    @SuppressWarnings("unchecked")
    public S self() {
        return (S) this;
    }

    @SuppressWarnings("unchecked")
    public <R> Registry<R> getRegistry(ResourceKey<? extends Registry<R>> type) {
        Registry<?> registry = BuiltInRegistries.REGISTRY.getValue(type.identifier());
        if (registry == null) {
            throw new IllegalStateException("Registry is not available: " + type.identifier());
        }
        return (Registry<R>) registry;
    }

    @SuppressWarnings("unchecked")
    public <R> Registry<R> getRegistryOrNull(ResourceKey<? extends Registry<R>> type) {
        return (Registry<R>) BuiltInRegistries.REGISTRY.getValue(type.identifier());
    }

    @Override
    public <R, T extends R> RegistryEntry<R, T> accept(String name, ResourceKey<? extends Registry<R>> type,
                                                       Builder<R, T, ?, ?> builder, NonNullSupplier<? extends T> factory,
                                                       NonNullFunction<RegistryObject<T>, ? extends RegistryEntry<R, T>> entryFactory) {
        Registry<R> registry = getRegistry(type);
        Identifier id = asResource(name);
        T object = factory.get();
        Registry.register(registry, id, object);

        RegistryObject<T> registryObject = new RegistryObject<>(id, object);
        RegistryEntry<R, T> entry = entryFactory.apply(registryObject);

        registeredRegistries.add(type);

        Map<ResourceKey<? extends Registry<?>>, List<NonNullConsumer<?>>> byName = registerCallbacks.get(id.toString());
        if (byName != null) {
            List<NonNullConsumer<?>> callbacks = byName.remove(type);
            if (callbacks != null) {
                for (NonNullConsumer<?> callback : callbacks) {
                    ((NonNullConsumer<T>) callback).accept(object);
                }
            }
        }

        List<Runnable> registryCallbacks = this.registryCallbacks.remove(type);
        if (registryCallbacks != null) {
            registryCallbacks.forEach(Runnable::run);
        }
        return entry;
    }

    @Override
    public <R> void addRegisterCallback(String name, ResourceKey<? extends Registry<R>> registryType, NonNullConsumer<? super R> callback) {
        Identifier id = asResource(name);
        registerCallbacks.computeIfAbsent(id.toString(), $ -> new HashMap<>())
                .computeIfAbsent(registryType, $ -> new ArrayList<>())
                .add(callback);
    }

    public <R> S addRegisterCallback(ResourceKey<? extends Registry<R>> registryType, Runnable callback) {
        if (isRegistered(registryType)) {
            callback.run();
        } else {
            registryCallbacks.computeIfAbsent(registryType, $ -> new ArrayList<>()).add(callback);
        }
        return self();
    }

    public <R> boolean isRegistered(ResourceKey<? extends Registry<R>> registryType) {
        return registeredRegistries.contains(registryType) || getRegistryOrNull(registryType) != null;
    }

    public <R, T extends R> RegistryEntry<R, T> get(String name, ResourceKey<? extends Registry<R>> type) {
        Registry<R> registry = getRegistry(type);
        R value = registry.getValue(asResource(name));
        if (value == null) {
            throw new IllegalArgumentException("No entry '" + name + "' in registry " + type.identifier());
        }
        return new RegistryEntry<>(asResource(name), (T) value);
    }

    public <R, T extends R> RegistryEntry<R, T> get(ResourceKey<? extends Registry<R>> type) {
        return null;
    }

    public <R, T extends R> Collection<RegistryEntry<R, ? extends R>> getAll(ResourceKey<? extends Registry<R>> type) {
        Registry<R> registry = getRegistry(type);
        List<RegistryEntry<R, ? extends R>> entries = new ArrayList<>();
        for (Identifier id : registry.keySet()) {
            if (id.getNamespace().equals(modid)) {
                entries.add(new RegistryEntry<>(id, registry.getValue(id)));
            }
        }
        return entries;
    }

    public <R, T extends R, P, S2 extends Builder<R, T, P, S2>> S2 entry(String name, NonNullFunction<BuilderCallback, S2> factory) {
        return factory.apply(this);
    }

    public <R, T extends R, P, S2 extends Builder<R, T, P, S2>> S2 entry(NonNullFunction<String, BuilderCallback> name, NonNullFunction<BuilderCallback, S2> factory) {
        return factory.apply(this);
    }

    public <T extends Block> BlockBuilder<T, S> block(String name, NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return new BlockBuilder<>(this, self(), name, this, factory);
    }

    public <T extends Block, P> BlockBuilder<T, P> block(P parent, String name, NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return new BlockBuilder<>(this, parent, name, this, factory);
    }

    public <T extends Item> ItemBuilder<T, S> item(String name, NonNullFunction<Item.Properties, T> factory) {
        return new ItemBuilder<>(this, self(), name, this, factory);
    }

    public <T extends Item, P> ItemBuilder<T, P> item(P parent, String name, NonNullFunction<Item.Properties, T> factory) {
        return new ItemBuilder<>(this, parent, name, this, factory);
    }

    public <T extends Entity> EntityBuilder<T, S> entity(String name, net.minecraft.world.entity.EntityType.EntityFactory<T> factory, MobCategory classification) {
        return new EntityBuilder<>(this, self(), name, this, factory, classification);
    }

    public <T extends BlockEntity> BlockEntityBuilder<T, S> blockEntity(String name, BlockEntityBuilder.BlockEntityFactory<T> factory) {
        return new BlockEntityBuilder<>(this, self(), name, this, factory);
    }

    public <T extends BlockEntity, P> BlockEntityBuilder<T, P> blockEntity(P parent, String name, BlockEntityBuilder.BlockEntityFactory<T> factory) {
        return new BlockEntityBuilder<>(this, parent, name, this, factory);
    }

    public <T extends net.minecraft.world.inventory.AbstractContainerMenu, SC extends net.minecraft.client.gui.screens.Screen & net.minecraft.client.gui.screens.inventory.MenuAccess<T>>
    MenuBuilder<T, SC, S> menu(String name, MenuBuilder.ForgeMenuFactory<T> factory, NonNullSupplier<MenuBuilder.ScreenFactory<T, SC>> screenFactory) {
        return new MenuBuilder<>(this, self(), name, this, factory, screenFactory);
    }

    public FluidBuilder<net.minecraft.world.level.material.FlowingFluid, S> fluid(String name, Identifier stillTexture, Identifier flowingTexture) {
        return new FluidBuilder<>(this, self(), name, this);
    }

    public void register() {
    }

    public MutableComponent addLang(String type, Identifier id, String localizedName) {
        return Component.translatable(type + "." + id.getNamespace() + "." + id.getPath());
    }

    public MutableComponent addLang(String type, Identifier id, String suffix, String localizedName) {
        return Component.translatable(type + "." + id.getNamespace() + "." + id.getPath() + "." + suffix);
    }

    public <P extends RegistrateProvider, R> S setDataGenerator(Builder<R, ?, ?, ?> builder, ProviderType<? extends P> type, NonNullConsumer<? extends P> cons) {
        return self();
    }

    public <T extends RegistrateProvider> S addDataGenerator(ProviderType<? extends T> type, NonNullConsumer<? extends T> cons) {
        return self();
    }

    public <T extends RegistrateProvider> void genData(ProviderType<? extends T> type, T gen) {
    }

    protected static ResourceKey<Registry<Block>> blockRegistryKey() {
        return Registries.BLOCK;
    }
}
