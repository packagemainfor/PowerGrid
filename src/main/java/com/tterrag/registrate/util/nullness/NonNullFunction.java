package com.tterrag.registrate.util.nullness;

import java.util.function.Function;

@FunctionalInterface
public interface NonNullFunction<@NonnullType T, @NonnullType R> extends Function<T, R> {
    @Override
    R apply(T t);
}
