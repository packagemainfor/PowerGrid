package org.patryk3211.powergrid.electricity.gauge;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Minimal container screen for the energy meter; the custom widgets of the original screen are
 * not yet ported to 26.2.
 */
public class EnergyMeterScreen extends AbstractContainerScreen<EnergyMeterMenu> {
    public EnergyMeterScreen(EnergyMeterMenu container, Inventory inv, Component title) {
        super(container, inv, title);
    }
}
