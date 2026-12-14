package com.tterrag.registrate.util;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Collects client-side registration callbacks (renderers, render layers) so the platform
 * client initializer can execute them after the common registries were populated.
 */
public final class ClientRegistrations {
    public record EntityRendererHolder<T extends Entity>(EntityType<T> type,
                                                         EntityRendererProvider provider) {
    }

    public record BlockEntityRendererHolder<T extends net.minecraft.world.level.block.entity.BlockEntity>(
            net.minecraft.world.level.block.entity.BlockEntityType<T> type,
            net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider provider) {
    }

    public static final List<EntityRendererHolder<?>> ENTITY_RENDERERS = new ArrayList<>();
    public static final List<BlockEntityRendererHolder<?>> BLOCK_ENTITY_RENDERERS = new ArrayList<>();
    public static final Map<Block, Supplier<Supplier<RenderType>>> BLOCK_LAYERS = new LinkedHashMap<>();
    public static final List<Runnable> CLIENT_CALLBACKS = new ArrayList<>();

    private ClientRegistrations() {
    }
}
