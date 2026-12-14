package com.tterrag.registrate.util.entry;

import com.tterrag.registrate.fabric.RegistryObject;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BlockEntry<T extends Block> extends ItemProviderEntry<Block, T> {
    public BlockEntry(RegistryObject<T> object) {
        super(object);
    }

    public BlockEntry(net.minecraft.resources.Identifier id, T value) {
        super(id, value);
    }

    public BlockState getDefaultState() {
        return get().defaultBlockState();
    }

    public boolean has(BlockState state) {
        return state.is(get());
    }

    public static <T extends Block> BlockEntry<T> cast(RegistryEntry<Block, T> entry) {
        return new BlockEntry<>(new RegistryObject<>(entry.getId(), entry.get()));
    }
}
