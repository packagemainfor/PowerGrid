package org.patryk3211.powergrid.utility;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;

/**
 * DyeItem no longer exposes its DyeColor in 26.2, so derive it from the registry name.
 */
public class ColorCompat {
    public static int argb(org.joml.Vector3f color) {
        int r = (int) (color.x * 255) & 255;
        int g = (int) (color.y * 255) & 255;
        int b = (int) (color.z * 255) & 255;
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    public static DyeColor getDyeColor(DyeItem item) {
        var id = BuiltInRegistries.ITEM.getKey(item);
        return DyeColor.byName(id.getPath().replace("_dye", ""), DyeColor.WHITE);
    }
}
