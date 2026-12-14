package com.tterrag.registrate.util.entry;

import com.tterrag.registrate.fabric.RegistryObject;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.inventory.MenuType;

public class MenuEntry<T extends AbstractContainerMenu> extends RegistryEntry<MenuType<?>, MenuType<T>> {
    public MenuEntry(RegistryObject<MenuType<T>> object) {
        super(object);
    }

    public MenuEntry(net.minecraft.resources.Identifier id, MenuType<T> value) {
        super(id, value);
    }

    public T create(int windowId, Inventory playerInv) {
        return get().create(windowId, playerInv);
    }

    public MenuConstructor asProvider() {
        return (window, playerInv, $) -> create(window, playerInv);
    }

    public void open(ServerPlayer player, Component displayName) {
        player.openMenu(new SimpleMenuProvider(asProvider(), displayName));
    }
}
