package com.tterrag.registrate.providers;

import com.tterrag.registrate.builders.Builder;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public final class DataGenContext<R, E extends R> implements NonNullSupplier<E> {
    private final NonNullSupplier<E> entry;
    private final String name;
    private final Identifier id;

    public DataGenContext(NonNullSupplier<E> entry, String name, Identifier id) {
        this.entry = entry;
        this.name = name;
        this.id = id;
    }

    public static <R, E extends R> DataGenContext<R, E> from(Builder<R, E, ?, ?> builder) {
        return new DataGenContext<>(builder::getEntry, builder.getName(), builder.getOwner().asResource(builder.getName()));
    }

    public static <R, E extends R> DataGenContext<R, E> from(Builder<R, E, ?, ?> builder, ResourceKey<? extends Registry<R>> type) {
        return from(builder);
    }

    public E getEntry() {
        return entry.get();
    }

    @Override
    public E get() {
        return entry.get();
    }

    public String getName() {
        return name;
    }

    public Identifier getId() {
        return id;
    }

    public NonNullSupplier<E> lazy() {
        return this;
    }
}
