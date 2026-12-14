package org.patryk3211.powergrid.utility;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Local replacement for Create's SharedProperties, which is no longer part of Create's API.
 */
public class SharedProperties {
    public static BlockBehaviour.Properties stone() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(1.5f, 6.0f)
                .sound(SoundType.STONE)
                .requiresCorrectToolForDrops();
    }

    public static BlockBehaviour.Properties softMetal() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(1.5f, 6.0f)
                .sound(SoundType.COPPER)
                .requiresCorrectToolForDrops();
    }

    public static BlockBehaviour.Properties copperMetal() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_ORANGE)
                .strength(2.0f, 6.0f)
                .sound(SoundType.COPPER)
                .requiresCorrectToolForDrops();
    }

    public static BlockBehaviour.Properties wooden() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.0f, 3.0f)
                .sound(SoundType.WOOD);
    }
}
