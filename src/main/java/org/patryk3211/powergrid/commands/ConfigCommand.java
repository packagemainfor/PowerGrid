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
package org.patryk3211.powergrid.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.zurrtum.create.catnip.config.ConfigBase;
import com.zurrtum.create.catnip.config.ConfigValue;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.Permissions;
import org.patryk3211.powergrid.collections.ModdedConfigs;
import org.patryk3211.powergrid.config.CServer;
import org.patryk3211.powergrid.utility.Lang;

import java.lang.reflect.Field;
import java.util.List;

import static net.minecraft.commands.Commands.literal;

public class ConfigCommand {
    public static ArgumentBuilder<CommandSourceStack, ?> reset() {
        return literal("reset_configs")
                .requires(cs -> cs.permissions().hasPermission(Permissions.COMMANDS_ADMIN))
                .executes(ctx -> {
                    resetConfig(ModdedConfigs.server());
                    ctx.getSource().sendSystemMessage(Lang.translateDirect("message.config_reset_ok"));
                    return Command.SINGLE_SUCCESS;
                });
    }

    public static ArgumentBuilder<CommandSourceStack, ?> ignore() {
        return literal("ignore_configs")
                .requires(cs -> cs.permissions().hasPermission(Permissions.COMMANDS_ADMIN))
                .executes(ctx -> {
                    ModdedConfigs.server().version.set(CServer.CONFIG_VERSION);
                    ctx.getSource().sendSystemMessage(Lang.translateDirect("message.config_ignore_ok"));
                    return Command.SINGLE_SUCCESS;
                });
    }

    /**
     * Create's ConfigBase keeps its values in protected lists, so the reset walks them reflectively.
     */
    @SuppressWarnings("unchecked")
    private static void resetConfig(ConfigBase config) {
        try {
            Field allValuesField = ConfigBase.class.getDeclaredField("allValues");
            allValuesField.setAccessible(true);
            Field valueField = ConfigBase.CValue.class.getDeclaredField("value");
            valueField.setAccessible(true);

            for (var cValue : (List<ConfigBase.CValue<?>>) allValuesField.get(config)) {
                if (cValue instanceof ConfigBase.ConfigGroup)
                    continue;
                if ("solverBackend".equals(cValue.getName()))
                    continue;
                var value = (ConfigValue<Object>) valueField.get(cValue);
                if (value != null)
                    ((ConfigBase.CValue<Object>) cValue).set(value.getDefault());
            }

            Field childrenField = ConfigBase.class.getDeclaredField("children");
            childrenField.setAccessible(true);
            for (var child : (List<ConfigBase>) childrenField.get(config))
                resetConfig(child);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to reset PowerGrid config values", e);
        }
    }
}
