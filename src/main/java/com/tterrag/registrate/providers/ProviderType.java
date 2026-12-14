package com.tterrag.registrate.providers;

import com.tterrag.registrate.AbstractRegistrate;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

/**
 * Minimal re-implementation of Registrate's provider type. Data generation is not wired up in
 * the PowerGrid 26.2 port; the committed generated resources are used instead.
 */
public class ProviderType<T extends RegistrateProvider> {
    public interface Factory<T extends RegistrateProvider> {
        T create(AbstractRegistrate<?> owner, PackOutput output);
    }

    private final String name;
    private final Factory<T> factory;

    public ProviderType(String name, Factory<T> factory) {
        this.name = name;
        this.factory = factory;
    }

    public String getName() {
        return name;
    }

    public T create(AbstractRegistrate<?> owner, PackOutput output) {
        return factory.create(owner, output);
    }

    public static <T extends RegistrateProvider> ProviderType<T> register(String name, Factory<T> factory) {
        return new ProviderType<>(name, factory);
    }

    public static final ProviderType<RegistrateLangProvider> LANG = new ProviderType<>("lang", RegistrateLangProvider::new);
}
