package org.patryk3211.powergrid.compat.rei;

import com.zurrtum.create.AllItems;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.patryk3211.powergrid.PowerGrid;
import org.patryk3211.powergrid.collections.ModdedBlocks;
import org.patryk3211.powergrid.utility.GuiCompat;

import java.util.ArrayList;
import java.util.List;

public class CircuitDesignCategory implements DisplayCategory<CircuitDesignDisplay> {
    public static final CategoryIdentifier<CircuitDesignDisplay> IDENTIFIER =
            CategoryIdentifier.of(PowerGrid.asResource("circuit_design"));
    public static final Identifier TEXTURE = PowerGrid.texture("gui/circuit_design_rei_overlay");

    private final Renderer icon = EntryStacks.of(ModdedBlocks.CIRCUIT_DESIGN_TABLE);

    @Override
    public CategoryIdentifier<? extends CircuitDesignDisplay> getCategoryIdentifier() {
        return IDENTIFIER;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("powergrid.recipe.category.circuit_design");
    }

    @Override
    public Renderer getIcon() {
        return icon;
    }

    @Override
    public int getDisplayWidth(CircuitDesignDisplay display) {
        return 150;
    }

    @Override
    public int getDisplayHeight() {
        return 100;
    }

    @Override
    public List<Widget> setupDisplay(CircuitDesignDisplay display, Rectangle bounds) {
        List<Widget> widgets = new ArrayList<>();
        widgets.add(Widgets.createRecipeBase(bounds));
        widgets.add(Widgets.createDrawableWidget((graphics, mouseX, mouseY, partialTick) ->
                GuiCompat.blit(graphics, TEXTURE, bounds.x, bounds.y, 0, 0, getDisplayWidth(display), getDisplayHeight())));
        widgets.add(Widgets.createSlot(new Point(bounds.x + 21, bounds.y + 38))
                .entry(EntryStacks.of(AllItems.EMPTY_SCHEMATIC)).markInput());
        widgets.add(Widgets.createSlot(new Point(bounds.x + 113, bounds.y + 38))
                .entries(display.getOutputEntries().getFirst()).markOutput());
        widgets.add(Widgets.createSlot(new Point(bounds.x + 67, bounds.y + 15))
                .entries(display.getInputEntries().getFirst()).markInput());
        widgets.add(Widgets.createDrawableWidget((graphics, mouseX, mouseY, partialTick) ->
                icon.render(graphics, new Rectangle(bounds.x + 67, bounds.y + 62, 16, 16), mouseX, mouseY, partialTick)));
        return widgets;
    }
}
