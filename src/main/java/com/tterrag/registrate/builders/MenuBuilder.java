package com.tterrag.registrate.builders;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.MenuEntry;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public class MenuBuilder<T extends AbstractContainerMenu, S extends Screen & MenuAccess<T>, P>
        extends AbstractBuilder<MenuType<?>, MenuType<T>, P, MenuBuilder<T, S, P>> {

    public interface MenuFactory<T extends AbstractContainerMenu> {
        T create(MenuType<T> type, int windowId, Inventory inv);
    }

    public interface ForgeMenuFactory<T extends AbstractContainerMenu> {
        T create(MenuType<T> type, int windowId, Inventory inv, RegistryFriendlyByteBuf buf);
    }

    public interface ScreenFactory<M extends AbstractContainerMenu, T extends Screen & MenuAccess<M>> {
        T create(M menu, Inventory inv, net.minecraft.network.chat.Component title);
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, RegistryFriendlyByteBuf> BUFFER_CODEC = new StreamCodec<>() {
        @Override
        public RegistryFriendlyByteBuf decode(RegistryFriendlyByteBuf buf) {
            return buf;
        }

        @Override
        public void encode(RegistryFriendlyByteBuf out, RegistryFriendlyByteBuf value) {
            int readable = value.readableBytes();
            if (readable > 0) {
                out.writeBytes(value, value.readerIndex(), readable);
            }
        }
    };

    private final ForgeMenuFactory<T> factory;
    private final NonNullSupplier<ScreenFactory<T, S>> screenFactory;

    public MenuBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
                       MenuFactory<T> factory, NonNullSupplier<ScreenFactory<T, S>> screenFactory) {
        this(owner, parent, name, callback, (type, windowId, inv, $) -> factory.create(type, windowId, inv), screenFactory);
    }

    public MenuBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
                       ForgeMenuFactory<T> factory, NonNullSupplier<ScreenFactory<T, S>> screenFactory) {
        super(owner, parent, name, callback, Registries.MENU);
        this.factory = factory;
        this.screenFactory = screenFactory;
    }

    @Override
    protected MenuType<T> createEntry() {
        ExtendedMenuType<T, RegistryFriendlyByteBuf> type =
                new ExtendedMenuType<>((windowId, inv, buf) -> factory.create(null, windowId, inv, buf), BUFFER_CODEC);
        return type;
    }

    @Override
    protected com.tterrag.registrate.util.entry.RegistryEntry<MenuType<?>, MenuType<T>> createEntryWrapper(com.tterrag.registrate.fabric.RegistryObject<MenuType<T>> object) {
        return new MenuEntry<>(object);
    }

    @Override
    @SuppressWarnings("unchecked")
    public MenuEntry<T> register() {
        return (MenuEntry<T>) super.register();
    }

    public NonNullSupplier<ScreenFactory<T, S>> getScreenFactory() {
        return screenFactory;
    }
}
