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

import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import org.patryk3211.powergrid.circuits.components.properties.PropertyEntry;

import static org.patryk3211.powergrid.circuits.gui.ComponentPropertiesWidget.PROPERTIES;

public class TextFieldPropertyWidget<T, P extends PropertyEntry<T>> extends PropertyWidget<T, P> {
    private final EditBox widget;
    private final Runnable changeMadeCallback;

    public TextFieldPropertyWidget(Font textRenderer, int x, int y, P property, Runnable changeMadeCallback) {
        super(textRenderer, x, y, property);

        this.changeMadeCallback = changeMadeCallback;

        widget = new EditBox(textRenderer, x + 8, y + 6, 46, 12, Component.empty());
        widget.setValue(property.stringValue());
        widget.setTextColor(-1);
        widget.setTextColorUneditable(-1);
        widget.setBordered(false);
        widget.setMaxLength(20);
        widget.setEditable(true);
    }

    @Override
    protected void doRender(@NotNull GuiGraphicsExtractor ctx, int mouseX, int mouseY, float partialTicks) {
        int x = getX();
        int y = getY();

        GuiCompat.blit(ctx, PROPERTIES, x, y, 0, 57, 60, 20);
        widget.extractRenderState(ctx, mouseX, mouseY, partialTicks);
    }

    public void acceptInput() {
        if (!property.get().toString().equals(widget.getValue())) {
            changeMadeCallback.run();
        }
        property.setValue(widget.getValue());
        widget.setFocused(false);
        widget.setValue(property.stringValue());
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return widget.isMouseOver(mouseX, mouseY);
    }

    
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        var clicked = widget.mouseClicked(new net.minecraft.client.input.MouseButtonEvent(mouseX, mouseY, new net.minecraft.client.input.MouseButtonInfo(button, 0)), false);
        if(widget.isFocused() && !clicked) {
            acceptInput();
        }
        setFocused(clicked);
        return clicked;
    }

    
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER) {
            acceptInput();
            return true;
        }
        return widget.keyPressed(new net.minecraft.client.input.KeyEvent(keyCode, scanCode, modifiers));
    }

    
    public boolean charTyped(char chr, int modifiers) {
        return widget.charTyped(new net.minecraft.client.input.CharacterEvent(chr));
    }

    @Override
    public void setFocused(boolean newFocused) {
        if (widget.isFocused() && !newFocused) {
            acceptInput();
        }
        widget.setFocused(newFocused);
    }

    @Override
    public @Nullable ComponentPath nextFocusPath(FocusNavigationEvent navigation) {
        return widget.nextFocusPath(navigation);
    }
}
