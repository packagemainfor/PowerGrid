package org.patryk3211.powergrid.equipment.portablebattery;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;

public class PortableBatteryPlaceableItem extends BlockItem {
    public PortableBatteryPlaceableItem(Block block, Properties properties) {
        super(block, properties);
    }

    public Item getActualItem() {
        return getBlock().asItem();
    }
}
