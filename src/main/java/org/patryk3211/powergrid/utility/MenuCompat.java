package org.patryk3211.powergrid.utility;

import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import java.util.function.Consumer;

/**
 * Fabric-backed replacement for Architectury's MenuRegistry extended menu helper.
 */
public final class MenuCompat {
    private MenuCompat() {
    }

    public static void openExtendedMenu(ServerPlayer player, MenuProvider provider, Consumer<RegistryFriendlyByteBuf> writer) {
        player.openMenu(new ExtendedScreenHandlerFactory<RegistryFriendlyByteBuf>() {
            public Component getDisplayName() {
                return provider.getDisplayName();
            }

            public AbstractContainerMenu createMenu(int syncId, Inventory inventory, Player p) {
                return provider.createMenu(syncId, inventory, p);
            }

            public RegistryFriendlyByteBuf getScreenOpeningData(ServerPlayer p) {
                var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), p.registryAccess());
                writer.accept(buf);
                return buf;
            }
        });
    }
}
