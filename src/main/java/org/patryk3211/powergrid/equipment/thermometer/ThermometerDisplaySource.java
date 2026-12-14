package org.patryk3211.powergrid.equipment.thermometer;
import org.patryk3211.powergrid.electricity.base.ThermalBehaviour;
import org.patryk3211.powergrid.collections.ModdedPartialModels;
import org.patryk3211.powergrid.collections.ModdedBlocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.RandomSource;
import net.minecraft.client.Minecraft;
import net.minecraft.ChatFormatting;

import com.zurrtum.create.content.redstone.displayLink.DisplayLinkContext;
import com.zurrtum.create.content.redstone.displayLink.source.PercentOrProgressBarDisplaySource;
import com.zurrtum.create.client.foundation.gui.ModularGuiLineBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.patryk3211.powergrid.utility.Lang;
import org.patryk3211.powergrid.utility.Unit;

public class ThermometerDisplaySource extends PercentOrProgressBarDisplaySource {
    @Override
    protected @Nullable Float getProgress(DisplayLinkContext context) {
        if (context.getSourceBlockEntity() instanceof ThermometerBlockEntity thermometer) {
            var temperature = thermometer.temperature();
            var comparisonTarget = getMode(context) % 2 == 0 ? 175 : Math.min(thermometer.maxTemperature, 175);
            return Mth.clamp(temperature / comparisonTarget, 0, 1);
        }
        return 0f;
    }

    @Override
    protected MutableComponent formatNumeric(DisplayLinkContext context, Float currentLevel) {
        if (context.getSourceBlockEntity() instanceof ThermometerBlockEntity thermometer) {
            if (getMode(context) >= 4) {
                var temperature = getMode(context) == 4 ? thermometer.temperature() : thermometer.maxTemperature;
                var temperatureText = Lang.numberConstant(temperature);
                if (temperature > 175) {
                    temperatureText = Lang.text(">175");
                }
                return temperatureText
                        .add(Component.literal(" "))
                        .add(Unit.TEMPERATURE.get())
                        .component();
            }
        }
        return super.formatNumeric(context, currentLevel);
    }

    @Override
    protected boolean progressBarActive(DisplayLinkContext context) {
        return getMode(context) <= 1;
    }

    private int getMode(DisplayLinkContext context) {
        return context.sourceConfig().getIntOr("Mode", 0);
    }

    @Override
    protected boolean allowsLabeling(DisplayLinkContext context) {
        return true;
    }

    @Override
    protected String getTranslationKey() {
        return "thermometer";
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        super.initConfigurationWidgets(context, builder, isFirstLine);
        if (isFirstLine)
            return;

        builder.addSelectionScrollInput(0, 137, (si, l) -> si
                        .forOptions(Lang.translatedOptions("display_source.thermometer",
                                "vs_absolute_max_bar", "vs_measured_max_bar",
                                "vs_absolute_max", "vs_measured_max",
                                "current", "measured_max"))
                        .titled(Lang.translateDirect("display_source.display_information")),
                "Mode");
    }
}
