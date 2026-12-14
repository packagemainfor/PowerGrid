package com.tterrag.registrate.builders;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public class ItemBuilder<T extends Item, P> extends AbstractBuilder<Item, T, P, ItemBuilder<T, P>> {

    private final NonNullFunction<Item.Properties, T> factory;
    private Item.Properties properties = new Item.Properties();

    public ItemBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
                       NonNullFunction<Item.Properties, T> factory) {
        super(owner, parent, name, callback, Registries.ITEM);
        this.factory = factory;
    }

    @Override
    protected T createEntry() {
        properties.setId(ResourceKey.create(Registries.ITEM, getOwner().asResource(getName())));
        if (getParent() instanceof BlockBuilder<?, ?>)
            properties.useBlockDescriptionPrefix();
        return factory.apply(properties);
    }

    @Override
    protected com.tterrag.registrate.util.entry.RegistryEntry<Item, T> createEntryWrapper(com.tterrag.registrate.fabric.RegistryObject<T> object) {
        return new ItemEntry<>(object);
    }

    @Override
    @SuppressWarnings("unchecked")
    public ItemEntry<T> register() {
        return (ItemEntry<T>) super.register();
    }

    @Override
    public P build() {
        // The block's item can only be created once the block itself is in the registry,
        // otherwise getEntry() resolves to the block registry's default (air).
        if (getParent() instanceof BlockBuilder<?, ?> blockBuilder) {
            blockBuilder.register();
            return getParent();
        }
        register();
        return getParent();
    }

    public ItemBuilder<T, P> properties(NonNullUnaryOperator<Item.Properties> func) {
        this.properties = func.apply(this.properties);
        return this;
    }

    public ItemBuilder<T, P> defaultModel() {
        return this;
    }

    public ItemBuilder<T, P> properties(NonNullConsumer<Item.Properties> func) {
        func.accept(this.properties);
        return this;
    }

    @SafeVarargs
    @Override
    public final ItemBuilder<T, P> tag(TagKey<Item>... tags) {
        return this;
    }
}
