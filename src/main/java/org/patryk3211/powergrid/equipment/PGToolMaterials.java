package org.patryk3211.powergrid.equipment;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.tags.TagKey;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ToolMaterial;

public class PGToolMaterials {
    public static final ToolMaterial ZINC = new ToolMaterial(
            BlockTags.INCORRECT_FOR_IRON_TOOL, 150, 6.0f, 1.5f, 12, ItemTags.IRON_TOOL_MATERIALS);

    public static final ToolMaterial ZINC_DRILL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 250, 8.0f, 3.0f, 12, ItemTags.IRON_TOOL_MATERIALS);
}
