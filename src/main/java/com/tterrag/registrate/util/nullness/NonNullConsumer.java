package com.tterrag.registrate.util.nullness;

import java.util.function.Consumer;

@FunctionalInterface
public interface NonNullConsumer<@NonnullType T> extends Consumer<T> {
    @Override
    void accept(T t);
}
