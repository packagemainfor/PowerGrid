package com.tterrag.registrate.providers;

import com.tterrag.registrate.AbstractRegistrate;
import net.minecraft.data.PackOutput;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import com.mojang.datafixers.util.Pair;

public class RegistrateLangProvider implements RegistrateProvider {
    private final AbstractRegistrate<?> owner;
    private final PackOutput output;
    private final Map<String, String> entries = new java.util.HashMap<>();

    public RegistrateLangProvider(AbstractRegistrate<?> owner, PackOutput output) {
        this.owner = owner;
        this.output = output;
    }

    public void add(String key, String value) {
        entries.put(key, value);
    }

    public String getName() {
        return "Language";
    }

    @Override
    public CompletableFuture<?> run(net.minecraft.data.CachedOutput cache) {
        return CompletableFuture.completedFuture(null);
    }
}
