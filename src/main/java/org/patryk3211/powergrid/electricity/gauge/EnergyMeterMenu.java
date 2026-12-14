package org.patryk3211.powergrid.electricity.gauge;

import com.zurrtum.create.foundation.gui.menu.MenuBase;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

public class EnergyMeterMenu extends MenuBase<EnergyMeterBlockEntity> {
    public EnergyMeterMenu(MenuType<?> type, int id, Inventory inv, RegistryFriendlyByteBuf extraData) {
        super((menuId, playerInv, data) -> null, id, inv, (EnergyMeterBlockEntity) null);
    }

    public EnergyMeterMenu(MenuType<?> type, int id, Inventory inv, EnergyMeterBlockEntity contentHolder) {
        super((menuId, playerInv, holder) -> null, id, inv, contentHolder);
    }

    
    protected EnergyMeterBlockEntity createOnClient(RegistryFriendlyByteBuf extraData) {
        var world = Minecraft.getInstance().level;
        var be = world.getBlockEntity(extraData.readBlockPos());
        if(be instanceof EnergyMeterBlockEntity meter) {
            return meter;
        }
        return null;
    }

    @Override
    protected void initAndReadInventory(EnergyMeterBlockEntity energyMeterBlockEntity) {

    }

    @Override
    protected void addSlots() {

    }

    @Override
    protected void saveData(EnergyMeterBlockEntity energyMeterBlockEntity) {

    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
