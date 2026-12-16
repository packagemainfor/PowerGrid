package org.patryk3211.powergrid.compat.rei;

import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.network.chat.Component;
import org.patryk3211.powergrid.PowerGrid;
import org.patryk3211.powergrid.collections.ModdedBlocks;

import java.util.ArrayList;
import java.util.List;

public class MagnetizingCategory implements DisplayCategory<MagnetizingDisplay> {
    public static final CategoryIdentifier<MagnetizingDisplay> IDENTIFIER =
            CategoryIdentifier.of(PowerGrid.asResource("magnetizing"));

    private final Renderer icon = EntryStacks.of(ModdedBlocks.ELECTROMAGNET);

    @Override
    public CategoryIdentifier<? extends MagnetizingDisplay> getCategoryIdentifier() {
        return IDENTIFIER;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.powergrid.electromagnet");
    }

    @Override
    public Renderer getIcon() {
        return icon;
    }

    @Override
    public int getDisplayWidth(MagnetizingDisplay display) {
        return 177;
    }

    @Override
    public int getDisplayHeight() {
        return 70;
    }

    @Override
    public List<Widget> setupDisplay(MagnetizingDisplay display, Rectangle bounds) {
        List<Widget> widgets = new ArrayList<>();
        widgets.add(Widgets.createRecipeBase(bounds));
        widgets.add(Widgets.createDrawableWidget((graphics, mouseX, mouseY, partialTick) ->
                icon.render(graphics, new Rectangle(bounds.x + 80, bounds.y + 20, 16, 16), mouseX, mouseY, partialTick)));
        widgets.add(Widgets.createSlot(new Point(bounds.x + 27, bounds.y + 51))
                .entries(display.getInputEntries().getFirst()).markInput());
        int index = 0;
        for (var output : display.getOutputEntries()) {
            widgets.add(Widgets.createSlot(new Point(bounds.x + 131 + 19 * index, bounds.y + 50))
                    .entry(output.getFirst()).markOutput());
            index++;
        }
        widgets.add(Widgets.createArrow(new Point(bounds.x + 52, bounds.y + 54)));
        return widgets;
    }
}
