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
package org.patryk3211.powergrid.circuits.editor;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Minimal circuit design table editor screen. The custom editing widgets are not yet ported to
 * 26.2; the menu still provides the slots so the table remains usable.
 */
public class CircuitDesignTableEditScreen<T extends CircuitEditMenu<?>> extends AbstractContainerScreen<T> {
    public static final int TRACE_PADDING = 1;

    public CircuitDesignTableEditScreen(T menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }
}
