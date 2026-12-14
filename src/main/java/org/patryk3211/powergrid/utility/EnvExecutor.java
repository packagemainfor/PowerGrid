package org.patryk3211.powergrid.utility;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Fabric-backed replacement for Architectury's environment helpers.
 */
public final class EnvExecutor {
    public enum Env { CLIENT, SERVER }

    private EnvExecutor() {
    }

    private static boolean is(Env env) {
        return (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) == (env == Env.CLIENT);
    }

    public static void runInEnv(Env env, Runnable runnable) {
        if(is(env))
            runnable.run();
    }

    public static <T> Optional<T> getInEnv(Env env, Supplier<T> supplier) {
        return is(env) ? Optional.ofNullable(supplier.get()) : Optional.empty();
    }

    public static <T> T getEnvSpecific(Supplier<Supplier<T>> client, Supplier<Supplier<T>> server) {
        return is(Env.CLIENT) ? client.get().get() : server.get().get();
    }
}
