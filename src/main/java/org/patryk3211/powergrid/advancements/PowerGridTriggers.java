package org.patryk3211.powergrid.advancements;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import org.patryk3211.powergrid.PowerGrid;

import java.util.LinkedList;
import java.util.List;

public class PowerGridTriggers {
    private static final List<CriterionTriggerBase<?>> triggers = new LinkedList<>();
    private static boolean registered;

    /**
     * Advancement ids that use the built-in trigger. The trigger types are registered at mod init,
     * before {@code ModdedAdvancements} can be initialized safely (it builds item stacks, which need
     * the item registry to be bound), so the ids are listed here.
     */
    private static final List<String> BUILTIN_ADVANCEMENTS = List.of(
            "blow_up", "lightning", "electric_motor", "boosting_chip", "transformer",
            "nether_transformer", "potato_battery", "wire_cut", "sheep_cut", "electric_damage",
            "energy_meter_rollover");

    public static SimplePowerGridTrigger addSimple(String id) {
        var resource = PowerGrid.asResource(id);
        for (var trigger : triggers) {
            if (trigger.getId().equals(resource))
                return (SimplePowerGridTrigger) trigger;
        }
        var trigger = new SimplePowerGridTrigger(id);
        triggers.add(trigger);
        return trigger;
    }

    private static <T extends CriterionTriggerBase<?>> T add(T instance) {
        triggers.add(instance);
        return instance;
    }

    public static void register() {
        if (!registered) {
            for (var id : BUILTIN_ADVANCEMENTS)
                addSimple(id + "_builtin");
            registered = true;
        }
        triggers.forEach(trigger -> {
            if (BuiltInRegistries.TRIGGER_TYPES.getKey(trigger) == null)
                Registry.register(BuiltInRegistries.TRIGGER_TYPES, trigger.getId(), trigger);
        });
    }
}
