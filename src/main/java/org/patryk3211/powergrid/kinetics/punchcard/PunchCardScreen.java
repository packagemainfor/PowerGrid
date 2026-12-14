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
package org.patryk3211.powergrid.kinetics.punchcard;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * Minimal container screen for the punch card; the punch card editor widgets are not yet
 * ported to 26.2.
 */
public class PunchCardScreen extends AbstractContainerScreen<PunchCardMenu> {
    public static final Identifier BACKGROUND = org.patryk3211.powergrid.PowerGrid.texture("gui/punch_card_edit");
    public PunchCardScreen(PunchCardMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }
}
