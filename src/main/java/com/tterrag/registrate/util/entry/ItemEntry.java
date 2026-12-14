package com.tterrag.registrate.util.entry;

import com.tterrag.registrate.fabric.RegistryObject;
import net.minecraft.world.item.Item;

public class ItemEntry<T extends Item> extends ItemProviderEntry<Item, T> {
    public ItemEntry(RegistryObject<T> object) {
        super(object);
    }

    public ItemEntry(net.minecraft.resources.Identifier id, T value) {
        super(id, value);
    }

    public static <T extends Item> ItemEntry<T> cast(RegistryEntry<Item, T> entry) {
        return new ItemEntry<>(new RegistryObject<>(entry.getId(), entry.get()));
    }
}
