package com.tterrag.registrate.builders;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.ClientRegistrations;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.tterrag.registrate.util.nullness.NonNullBiFunction;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Supplier;

public class BlockBuilder<T extends Block, P> extends AbstractBuilder<Block, T, P, BlockBuilder<T, P>> {

    private final NonNullFunction<BlockBehaviour.Properties, T> factory;
    private BlockBehaviour.Properties properties = BlockBehaviour.Properties.of();
    private ItemBuilder<? extends Item, BlockBuilder<T, P>> itemBuilder;
    private boolean itemRegistered;

    public BlockBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
                        NonNullFunction<BlockBehaviour.Properties, T> factory) {
        super(owner, parent, name, callback, Registries.BLOCK);
        this.factory = factory;
    }

    @Override
    protected T createEntry() {
        properties.setId(ResourceKey.create(Registries.BLOCK, getOwner().asResource(getName())));
        return factory.apply(properties);
    }

    @Override
    protected com.tterrag.registrate.util.entry.RegistryEntry<Block, T> createEntryWrapper(com.tterrag.registrate.fabric.RegistryObject<T> object) {
        return new BlockEntry<>(object);
    }

    @Override
    @SuppressWarnings("unchecked")
    public BlockEntry<T> register() {
        BlockEntry<T> entry = (BlockEntry<T>) super.register();
        if (itemBuilder != null && !itemRegistered) {
            itemBuilder.register();
            itemRegistered = true;
        }
        return entry;
    }

    public BlockBuilder<T, P> initialProperties(NonNullSupplier<? extends Block> block) {
        this.properties = BlockBehaviour.Properties.ofFullCopy(block.get());
        return this;
    }

    public BlockBuilder<T, P> initialProperties(BlockBehaviour.Properties properties) {
        this.properties = properties;
        return this;
    }

    public BlockBuilder<T, P> properties(NonNullUnaryOperator<BlockBehaviour.Properties> func) {
        this.properties = func.apply(this.properties);
        return this;
    }


    public BlockBuilder<T, P> addLayer(Supplier<Supplier<RenderType>> layer) {
        ClientRegistrations.CLIENT_CALLBACKS.add(() ->
                ClientRegistrations.BLOCK_LAYERS.put(this.getEntry(), layer));
        return this;
    }

    public BlockBuilder<T, P> simpleItem() {
        item();
        register();
        return this;
    }

    public BlockBuilder<T, P> defaultLoot() {
        return this;
    }

    public ItemBuilder<BlockItem, BlockBuilder<T, P>> item() {
        return item(BlockItem::new);
    }

    public <I extends Item> ItemBuilder<I, BlockBuilder<T, P>> item(NonNullBiFunction<? super T, Item.Properties, ? extends I> factory) {
        @SuppressWarnings("unchecked")
        ItemBuilder<I, BlockBuilder<T, P>> builder = (ItemBuilder<I, BlockBuilder<T, P>>) (ItemBuilder<?, ?>) new ItemBuilder<>(
                getOwner(), this, getName(), getCallback(), properties -> factory.apply(getEntry(), properties));
        this.itemBuilder = builder;
        return builder;
    }
}
