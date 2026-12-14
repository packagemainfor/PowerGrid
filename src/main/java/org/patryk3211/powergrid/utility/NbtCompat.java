package org.patryk3211.powergrid.utility;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.Tag;

import java.util.Optional;

/**
 * Replacement for the block position helpers that were removed from NbtUtils in 26.2.
 */
public class NbtCompat {
    public static Tag writeBlockPos(BlockPos pos) {
        return new IntArrayTag(new int[]{pos.getX(), pos.getY(), pos.getZ()});
    }

    public static Optional<BlockPos> readBlockPos(net.minecraft.world.level.storage.ValueInput tag, String name) {
        return tag.getIntArray(name).map(arr -> new BlockPos(arr[0], arr[1], arr[2]));
    }

    public static void storeBlockPos(net.minecraft.world.level.storage.ValueOutput tag, String name, BlockPos pos) {
        tag.putIntArray(name, new int[]{pos.getX(), pos.getY(), pos.getZ()});
    }

    public static Optional<BlockPos> readBlockPos(CompoundTag tag, String name) {
        return tag.getIntArray(name).map(arr -> new BlockPos(arr[0], arr[1], arr[2]));
    }

    public static BlockPos readBlockPosOr(CompoundTag tag, String name, BlockPos fallback) {
        return readBlockPos(tag, name).orElse(fallback);
    }

    public static void storeBlockPos(net.minecraft.world.level.storage.ValueOutput out, String name, BlockPos pos) {
        out.putIntArray(name, new int[]{pos.getX(), pos.getY(), pos.getZ()});
    }

    public static void put(net.minecraft.world.level.storage.ValueOutput out, String name, Tag tag) {
        if (tag instanceof CompoundTag c) out.store(name, CompoundTag.CODEC, c);
        // Lists are not stored yet (needs the 26.2 ValueOutput list API).
        else if (tag instanceof net.minecraft.nbt.IntArrayTag i) out.putIntArray(name, i.getAsIntArray());
        else if (tag instanceof net.minecraft.nbt.ByteArrayTag b) out.putByteArray(name, b.getAsByteArray());
        else if (tag instanceof net.minecraft.nbt.LongArrayTag l) out.putLongArray(name, l.getAsLongArray());
        else if (tag instanceof net.minecraft.nbt.StringTag s) out.putString(name, s.value());
        else if (tag instanceof net.minecraft.nbt.IntTag i) out.putInt(name, i.intValue());
        else if (tag instanceof net.minecraft.nbt.FloatTag f) out.putFloat(name, f.floatValue());
        else if (tag instanceof net.minecraft.nbt.DoubleTag d) out.putDouble(name, d.doubleValue());
    }
}
