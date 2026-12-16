package org.patryk3211.powergrid.compat.rei;

import com.zurrtum.create.AllBlocks;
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
import org.patryk3211.powergrid.utility.GuiCompat;

import java.util.ArrayList;
import java.util.List;

public class CircuitAssemblyCategory implements DisplayCategory<CircuitAssemblyDisplay> {
    public static final CategoryIdentifier<CircuitAssemblyDisplay> IDENTIFIER =
            CategoryIdentifier.of(PowerGrid.asResource("circuit_assembly"));
    public static final Identifier TEXTURE = PowerGrid.texture("gui/circuit_assembly_rei_overlay");

    private final Renderer icon = EntryStacks.of(AllBlocks.MECHANICAL_ARM);
    private final Renderer arm = EntryStacks.of(AllBlocks.MECHANICAL_ARM);
    private final Renderer depot = EntryStacks.of(AllBlocks.DEPOT);

    @Override
    public CategoryIdentifier<? extends CircuitAssemblyDisplay> getCategoryIdentifier() {
        return IDENTIFIER;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("powergrid.recipe.category.circuit_assembly");
    }

    @Override
    public Renderer getIcon() {
        return icon;
    }

    @Override
    public int getDisplayWidth(CircuitAssemblyDisplay display) {
        return 150;
    }

    @Override
    public int getDisplayHeight() {
        return 90;
    }

    @Override
    public List<Widget> setupDisplay(CircuitAssemblyDisplay display, Rectangle bounds) {
        List<Widget> widgets = new ArrayList<>();
        widgets.add(Widgets.createRecipeBase(bounds));
        widgets.add(Widgets.createDrawableWidget((graphics, mouseX, mouseY, partialTick) ->
                GuiCompat.blit(graphics, TEXTURE, bounds.x, bounds.y, 0, 0, getDisplayWidth(display), getDisplayHeight())));
        widgets.add(Widgets.createDrawableWidget((graphics, mouseX, mouseY, partialTick) ->
                arm.render(graphics, new Rectangle(bounds.x + 46, bounds.y + 34, 16, 16), mouseX, mouseY, partialTick)));
        widgets.add(Widgets.createDrawableWidget((graphics, mouseX, mouseY, partialTick) ->
                depot.render(graphics, new Rectangle(bounds.x + 80, bounds.y + 30, 16, 16), mouseX, mouseY, partialTick)));
        widgets.add(Widgets.createSlot(new Point(bounds.x + 12, bounds.y + 36))
                .entries(display.getInputEntries().get(1)).markInput());
        widgets.add(Widgets.createSlot(new Point(bounds.x + 95, bounds.y + 26))
                .entries(display.getInputEntries().getFirst()).markInput());
        widgets.add(Widgets.createSlot(new Point(bounds.x + 95, bounds.y + 64))
                .entries(display.getOutputEntries().getFirst()).markOutput());
        return widgets;
    }
}
