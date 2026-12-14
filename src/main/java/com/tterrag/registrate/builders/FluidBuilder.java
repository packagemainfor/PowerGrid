package com.tterrag.registrate.builders;

import com.tterrag.registrate.AbstractRegistrate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * Placeholder fluid builder for the PowerGrid 26.2 port. The fluid is registered by the
 * platform specific implementation instead.
 */
public class FluidBuilder<T extends FlowingFluid, P> extends AbstractBuilder<net.minecraft.world.level.material.Fluid, T, P, FluidBuilder<T, P>> {

    private T source;
    private T flowing;

    public FluidBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback) {
        super(owner, parent, name, callback, Registries.FLUID);
    }

    @Override
    protected T createEntry() {
        throw new UnsupportedOperationException("Fluid registration is not supported by the compatibility layer");
    }

    public FluidBuilder<T, P> source(java.util.function.Function<java.util.function.Supplier<? extends FlowingFluid>, T> factory) {
        return this;
    }

    public FluidBuilder<T, P> renderType(java.util.function.Supplier<java.util.function.Supplier<net.minecraft.client.renderer.rendertype.RenderType>> renderType) {
        return this;
    }

    public FluidBuilder<T, P> fluidAttributes(java.util.function.Supplier<?> attributes) {
        return this;
    }
}
