/*
 * Copyright 2025 patryk3211
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.patryk3211.powergrid.circuits.gui;

import org.patryk3211.powergrid.utility.GuiCompat;

import com.mojang.blaze3d.systems.RenderSystem;
import com.zurrtum.create.client.foundation.gui.AllGuiTextures;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jetbrains.annotations.NotNull;
import org.patryk3211.powergrid.circuits.components.properties.PropertyEntry;
import org.patryk3211.powergrid.collections.ModIcons;

import static org.patryk3211.powergrid.circuits.gui.ComponentPropertiesWidget.PROPERTIES;

public class BooleanPropertyWidget extends PropertyWidget<Boolean, PropertyEntry<Boolean>> {
    private final Runnable changeMadeCallback;

    protected BooleanPropertyWidget(Font textRenderer, int x, int y,
                                    PropertyEntry<Boolean> property, Runnable changeMadeCallback) {
        super(textRenderer, x, y, property);
        this.changeMadeCallback = changeMadeCallback;
    }

    @Override
    protected void doRender(@NotNull GuiGraphicsExtractor ctx, int mouseX, int mouseY, float partialTicks) {
        int x = getX();
        int y = getY();

        GuiCompat.blit(ctx, PROPERTIES, x, y, 0, 78, 60, 20);
        if(property.get()) {
            GuiCompat.blit(ctx, PROPERTIES, x + 48, y + 1, 60, 79, 6, 18);
        }

        isHovered = mouseX >= x + 29 && mouseY >= y + 1 && mouseX < x + 29 + 18 && mouseY < y + 1 + 18;

        var bg = isHovered ? AllGuiTextures.BUTTON_HOVER : AllGuiTextures.BUTTON;
        GuiCompat.blit(ctx, bg.location, x + 29, y + 1, bg.getStartX(), bg.getStartY(), bg.getWidth(), bg.getHeight());
        ModIcons.I_TOGGLE.extractRenderState(ctx, x + 30, y + 2);
    }

    
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = getX();
        int y = getY();
        if(mouseX >= x + 29 && mouseY >= y + 1 && mouseX < x + 29 + 18 && mouseY < y + 1 + 18) {
            property.set(!property.get());
            changeMadeCallback.run();
            return super.mouseClicked(new net.minecraft.client.input.MouseButtonEvent(mouseX, mouseY, new net.minecraft.client.input.MouseButtonInfo(button, 0)), false);
        } else {
            return false;
        }
    }
}
