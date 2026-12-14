package com.tterrag.registrate.util.entry;

import com.tterrag.registrate.fabric.RegistryObject;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class EntityEntry<T extends Entity> extends RegistryEntry<EntityType<?>, EntityType<T>> {
    public EntityEntry(RegistryObject<EntityType<T>> object) {
        super(object);
    }

    public EntityEntry(net.minecraft.resources.Identifier id, EntityType<T> value) {
        super(id, value);
    }

    public T create(Level world) {
        return get().create(world, net.minecraft.world.entity.EntitySpawnReason.EVENT);
    }

    public boolean is(Entity entity) {
        return entity != null && entity.getType() == get();
    }
}
