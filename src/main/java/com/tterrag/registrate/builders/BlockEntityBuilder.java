package com.tterrag.registrate.builders;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.ClientRegistrations;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashSet;
import java.util.Set;

public class BlockEntityBuilder<T extends BlockEntity, P> extends AbstractBuilder<BlockEntityType<?>, BlockEntityType<T>, P, BlockEntityBuilder<T, P>> {

    @FunctionalInterface
    public interface BlockEntityFactory<T extends BlockEntity> {
        T create(BlockEntityType<?> type, BlockPos pos, BlockState state);
    }

    private final BlockEntityFactory<T> factory;
    private final Set<Block> validBlocks = new LinkedHashSet<>();
    private final java.util.List<NonNullSupplier<? extends Block>> deferredValidBlocks = new java.util.ArrayList<>();
    private BlockEntityType<T> entry;
    private NonNullSupplier<BlockEntityRendererProvider> renderer;

    public BlockEntityBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
                              BlockEntityFactory<T> factory) {
        super(owner, parent, name, callback, Registries.BLOCK_ENTITY_TYPE);
        this.factory = factory;
    }

    @Override
    protected BlockEntityType<T> createEntry() {
        deferredValidBlocks.forEach(block -> validBlocks.add(block.get()));
        entry = new BlockEntityType<>((pos, state) -> factory.create(entry, pos, state), validBlocks);
        return entry;
    }

    @Override
    protected com.tterrag.registrate.util.entry.RegistryEntry<BlockEntityType<?>, BlockEntityType<T>> createEntryWrapper(com.tterrag.registrate.fabric.RegistryObject<BlockEntityType<T>> object) {
        return new BlockEntityEntry<>(object);
    }

    @Override
    @SuppressWarnings("unchecked")
    public BlockEntityEntry<T> register() {
        return (BlockEntityEntry<T>) super.register();
    }

    public BlockEntityBuilder<T, P> validBlock(NonNullSupplier<? extends Block> block) {
        deferredValidBlocks.add(block);
        return this;
    }

    @SafeVarargs
    public final BlockEntityBuilder<T, P> validBlocks(NonNullSupplier<? extends Block>... blocks) {
        deferredValidBlocks.addAll(java.util.List.of(blocks));
        return this;
    }

    public BlockEntityBuilder<T, P> renderer(NonNullSupplier<BlockEntityRendererProvider> renderer) {
        this.renderer = renderer;
        ClientRegistrations.CLIENT_CALLBACKS.add(() -> {
            if (this.renderer != null) {
                ClientRegistrations.BLOCK_ENTITY_RENDERERS.add(new ClientRegistrations.BlockEntityRendererHolder<>(
                        this.getEntry(), (BlockEntityRendererProvider) this.renderer.get()));
            }
        });
        return this;
    }
}
