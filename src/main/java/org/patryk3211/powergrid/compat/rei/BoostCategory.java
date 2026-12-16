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
import org.patryk3211.powergrid.collections.ModdedItems;

import java.util.ArrayList;
import java.util.List;

public class BoostCategory implements DisplayCategory<BoostDisplay> {
    public static final CategoryIdentifier<BoostDisplay> IDENTIFIER =
            CategoryIdentifier.of(PowerGrid.asResource("boost"));

    private final Renderer icon = EntryStacks.of(ModdedItems.INTEGRATED_CIRCUIT);

    @Override
    public CategoryIdentifier<? extends BoostDisplay> getCategoryIdentifier() {
        return IDENTIFIER;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("item.powergrid.integrated_circuit");
    }

    @Override
    public Renderer getIcon() {
        return icon;
    }

    @Override
    public int getDisplayWidth(BoostDisplay display) {
        return 177;
    }

    @Override
    public int getDisplayHeight() {
        return 70;
    }

    @Override
    public List<Widget> setupDisplay(BoostDisplay display, Rectangle bounds) {
        List<Widget> widgets = new ArrayList<>();
        widgets.add(Widgets.createRecipeBase(bounds));
        widgets.add(Widgets.createSlot(new Point(bounds.x + 27, bounds.y + 51))
                .entries(display.getInputEntries().get(0)).markInput());
        widgets.add(Widgets.createSlot(new Point(bounds.x + 48, bounds.y + 51))
                .entries(display.getInputEntries().get(1)).markInput());
        int index = 0;
        for (var output : display.getOutputEntries()) {
            widgets.add(Widgets.createSlot(new Point(bounds.x + 131 + 19 * index, bounds.y + 50))
                    .entry(output.getFirst()).markOutput());
            index++;
        }
        widgets.add(Widgets.createArrow(new Point(bounds.x + 76, bounds.y + 54)));
        return widgets;
    }
}
