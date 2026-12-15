package org.patryk3211.powergrid.electricity.gauge;

import com.zurrtum.create.client.catnip.gui.element.ScreenElement;
import com.zurrtum.create.client.foundation.gui.AllIcons;
import com.zurrtum.create.client.foundation.gui.menu.AbstractSimiContainerScreen;
import com.zurrtum.create.client.foundation.gui.widget.IconButton;
import com.zurrtum.create.client.foundation.gui.widget.TooltipArea;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.patryk3211.powergrid.PowerGrid;
import org.patryk3211.powergrid.collections.ModIcons;
import org.patryk3211.powergrid.collections.ModdedPackets;
import org.patryk3211.powergrid.network.packets.EnergyMeterInteractionC2SPacket;
import org.patryk3211.powergrid.utility.Lang;
import org.patryk3211.powergrid.utility.Unit;

import java.util.List;

import static org.patryk3211.powergrid.network.packets.EnergyMeterInteractionC2SPacket.Action.*;

public class EnergyMeterScreen extends AbstractSimiContainerScreen<EnergyMeterMenu> {
    private static final Identifier BACKGROUND = PowerGrid.texture("gui/energy_meter");
    private static final int WIDTH = 246;
    private static final int HEIGHT = 98;

    private TooltipArea valueHover;

    private final ItemStack stack;

    public EnergyMeterScreen(EnergyMeterMenu container, Inventory inv, Component title) {
        super(container, inv, title, WIDTH, HEIGHT);
        stack = new ItemStack(menu.contentHolder.getBlockState().getBlock());
    }

    @Override
    protected void init() {
        setWindowOffset(0, 0);
        super.init();

        var wattHours = new CallbackIconButton(leftPos + 7, topPos + 73, ModIcons.I_Wh,
                () -> ModdedPackets.sendToServer(new EnergyMeterInteractionC2SPacket(PRECISION_WH, menu.contentHolder.getBlockPos())));
        wattHours.setToolTip(Lang.translateDirect("gui.energy_meter.wh"));
        var kiloWattHours = new CallbackIconButton(leftPos + 25, topPos + 73, ModIcons.I_kWh,
                () -> ModdedPackets.sendToServer(new EnergyMeterInteractionC2SPacket(PRECISION_KWH, menu.contentHolder.getBlockPos())));
        kiloWattHours.setToolTip(Lang.translateDirect("gui.energy_meter.kwh"));
        var reset = new CallbackIconButton(leftPos + 185, topPos + 73, AllIcons.I_ROTATE_CCW,
                () -> ModdedPackets.sendToServer(new EnergyMeterInteractionC2SPacket(ZERO, menu.contentHolder.getBlockPos())));
        reset.setToolTip(Lang.translateDirect("gui.energy_meter.reset"));
        valueHover = new TooltipArea(leftPos + 11, topPos + 21, 218, 43);
        var close = new CallbackIconButton(leftPos + 213, topPos + 73, AllIcons.I_CONFIRM, this::onClose);

        addRenderableWidgets(wattHours, kiloWattHours, reset, valueHover, close);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        double processedEnergy = Math.round(menu.contentHolder.energy * 10) / 10.0;
        processedEnergy = processedEnergy % 100000;
        valueHover.withTooltip(List.of(
                Lang.translate("gui.energy_meter.measured")
                        .style(ChatFormatting.GRAY)
                        .component(),
                Lang.text(" ")
                        .add(Lang.numberConstant(processedEnergy))
                        .add(Lang.text(menu.contentHolder.measurementPrecision ? " " : " k"))
                        .add(Unit.ENERGY.get())
                        .style(ChatFormatting.AQUA)
                        .component()
        ));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int bgX = getLeftOfCentered(WIDTH);
        org.patryk3211.powergrid.utility.GuiCompat.blit(graphics, BACKGROUND, bgX, topPos, 0, 0, WIDTH, HEIGHT);

        graphics.centeredText(font, title, leftPos + (WIDTH - 8) / 2, topPos + 3, 0xFFFFFF);

        var pose = graphics.pose();
        int x = 0;
        for (int i = 10000; i >= 1; i /= 10) {
            float angle = getDialAngle(menu.contentHolder.energy, menu.contentHolder.lastEnergy, i, partialTick);
            pose.pushMatrix();
            pose.translate(leftPos + 31 + x + 1.5f, topPos + 35 + 5.5f);
            pose.rotate(angle);
            pose.translate(-1.5f, -5.5f);
            org.patryk3211.powergrid.utility.GuiCompat.blit(graphics, BACKGROUND, 0, 0, 21, 101, 3, 8);
            pose.popMatrix();
            x += 40;
        }

        pose.pushMatrix();
        float angle = getDialAngle(menu.contentHolder.energy, menu.contentHolder.lastEnergy, 0.1, partialTick);
        pose.translate(leftPos + 217 + 0.5f, topPos + 53 + 3.5f);
        pose.rotate(angle);
        pose.translate(-0.5f, -3.5f);
        org.patryk3211.powergrid.utility.GuiCompat.blit(graphics, BACKGROUND, 0, 0, 25, 103, 1, 4);
        pose.popMatrix();

        int indicatorOffset = menu.contentHolder.measurementPrecision ? 9 : 27;
        org.patryk3211.powergrid.utility.GuiCompat.blit(graphics, BACKGROUND, leftPos + indicatorOffset, topPos + 69, 4, 104, 15, 4);

        pose.pushMatrix();
        pose.scale(2, 2);
        graphics.item(stack, (bgX + 244) / 2, (topPos + 65) / 2);
        pose.popMatrix();
    }

    public static float getDialAngle(double energy, double lastEnergy, double multiplier, double partialTick) {
        float rotation = (float) ((energy / multiplier / 10) % 1);
        float prevRotation = (float) ((lastEnergy / multiplier / 10) % 1);
        if (energy > lastEnergy && rotation < prevRotation) {
            rotation += 1;
        }
        if (energy < lastEnergy && rotation > prevRotation) {
            rotation -= 1;
        }
        return (float) Mth.lerp(partialTick, prevRotation * Math.PI * 2, rotation * Math.PI * 2);
    }

    private static class CallbackIconButton extends IconButton {
        private final Runnable callback;

        public CallbackIconButton(int x, int y, ScreenElement icon, Runnable callback) {
            super(x, y, icon);
            this.callback = callback;
        }

        @Override
        public void onClick(MouseButtonEvent click, boolean doubled) {
            super.onClick(click, doubled);
            callback.run();
        }
    }
}
