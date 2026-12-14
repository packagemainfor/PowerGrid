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
package org.patryk3211.powergrid.equipment;
import org.patryk3211.powergrid.PowerGrid;
import net.minecraft.world.item.crafting.Ingredient;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;
import java.util.Map;

public class ZincArmorMaterial {
    private static final Map<ArmorType, Integer> defenses = new EnumMap<>(ArmorType.class);

    static {
        defenses.put(ArmorType.HELMET, 1);
        defenses.put(ArmorType.CHESTPLATE, 3);
        defenses.put(ArmorType.LEGGINGS, 2);
        defenses.put(ArmorType.BOOTS, 1);
        defenses.put(ArmorType.BODY, 3);
    }

    public static final Holder<ArmorMaterial> INSTANCE = BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(
            new ArmorMaterial(
                    12,
                    defenses,
                    12,
                    SoundEvents.ARMOR_EQUIP_GENERIC,
                    0, 0,
                    ItemTags.IRON_TOOL_MATERIALS,
                    EquipmentAssets.IRON)
    );
}
