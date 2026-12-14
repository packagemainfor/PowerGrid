package com.tterrag.registrate.util.entry;

import com.tterrag.registrate.fabric.RegistryObject;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public class BlockEntityEntry<T extends BlockEntity> extends RegistryEntry<BlockEntityType<?>, BlockEntityType<T>> {
    public BlockEntityEntry(RegistryObject<BlockEntityType<T>> object) {
        super(object);
    }

    public BlockEntityEntry(net.minecraft.resources.Identifier id, BlockEntityType<T> value) {
        super(id, value);
    }

    public T create(BlockPos pos, BlockState state) {
        return get().create(pos, state);
    }

    public boolean is(BlockEntity entity) {
        return entity != null && entity.getType() == get();
    }

    @SuppressWarnings("unchecked")
    public Optional<T> get(BlockGetter world, BlockPos pos) {
        BlockEntity be = world.getBlockEntity(pos);
        return is(be) ? Optional.of((T) be) : Optional.empty();
    }
}
