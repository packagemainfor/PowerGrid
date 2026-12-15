package org.patryk3211.powergrid.equipment;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.zurrtum.create.client.flywheel.lib.model.baked.ItemModelRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import org.patryk3211.powergrid.PowerGrid;
import org.patryk3211.powergrid.equipment.multimeter.MultimeterItem;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * 26.2 replacement for Create's removed custom item renderer: renders the base item model
 * plus extra partial-model layers with per-item animations.
 */
public class OverlayItemModel implements ItemModel {
    public static final Identifier ID = PowerGrid.asResource("overlay");

    public enum Animation {
        NONE,
        MULTIMETER_DIAL,
        THERMOMETER,
        DRILL,
        ZAPPER_COG,
        BOOSTING_CHIP;

        public static final Codec<Animation> CODEC = Codec.STRING.xmap(s -> Animation.valueOf(s.toUpperCase(java.util.Locale.ROOT)), a -> a.name().toLowerCase(java.util.Locale.ROOT));
    }

    public record OverlaySpec(Identifier model, Animation animation, List<Float> pivot,
                              List<Float> postTranslate) {
        public static final Codec<OverlaySpec> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Identifier.CODEC.fieldOf("model").forGetter(OverlaySpec::model),
                Animation.CODEC.optionalFieldOf("animation", Animation.NONE).forGetter(OverlaySpec::animation),
                Codec.FLOAT.listOf(3, 3).optionalFieldOf("pivot", List.of(0f, 0f, 0f)).forGetter(OverlaySpec::pivot),
                Codec.FLOAT.listOf(3, 3).optionalFieldOf("post_translate", List.of(0f, 0f, 0f)).forGetter(OverlaySpec::postTranslate)
        ).apply(instance, OverlaySpec::new));
    }

    private record Overlay(QuadCollection quads, Animation animation,
                           org.joml.Vector3f pivot, org.joml.Vector3f postTranslate) {
    }

    private final QuadCollection baseQuads;
    private final ModelRenderProperties properties;
    private final Matrix4fc transformation;
    private final List<Overlay> overlays;
    private final Animation baseAnimation;
    private final Supplier<Vector3fc[]> extents;

    private OverlayItemModel(QuadCollection baseQuads, ModelRenderProperties properties, Matrix4fc transformation,
                             List<Overlay> overlays, Animation baseAnimation) {
        this.baseQuads = baseQuads;
        this.properties = properties;
        this.transformation = transformation;
        this.overlays = overlays;
        this.baseAnimation = baseAnimation;
        this.extents = com.google.common.base.Suppliers.memoize(() -> CuboidItemModelWrapper.computeExtents(baseQuads.getAll()));
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver,
                       ItemDisplayContext displayContext, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        output.appendModelIdentityElement(this);
        var base = ItemModelRenderHelper.submitQuads(output, properties, displayContext, baseQuads.getAll());
        if (item.hasFoil()) {
            base.setFoilType(FoilType.STANDARD);
            output.setAnimated();
            output.appendModelIdentityElement(FoilType.STANDARD);
        }
        base.setExtents(extents);
        base.setLocalTransform(transformation);

        var baseTransform = animationTransform(baseAnimation, item, displayContext);
        if (baseTransform != null)
            base.setLocalTransform(compose(transformation, baseTransform));

        for (var overlay : overlays) {
            var layer = ItemModelRenderHelper.submitQuads(output, properties, displayContext, overlay.quads().getAll());
            var transform = animationTransform(overlay.animation(), item, displayContext);
            if (transform != null)
                layer.setLocalTransform(transform);
        }
    }

    private static Matrix4fc compose(Matrix4fc first, Matrix4f second) {
        return new Matrix4f(first).mul(second);
    }

    @Nullable
    private static Matrix4f animationTransform(Animation animation, ItemStack stack, ItemDisplayContext context) {
        return switch (animation) {
            case NONE -> null;
            case MULTIMETER_DIAL -> {
                if (!context.firstPerson())
                    yield null;
                var level = Minecraft.getInstance().level;
                if (level == null || !(stack.getItem() instanceof MultimeterItem multimeter))
                    yield null;
                float dial = multimeter.getDial(level, stack);
                float angle = (float) (-Math.PI / 4 + Math.PI / 2 * dial);
                yield pivotRotate(0, -2.25f / 16f, 0, angle);
            }
            case THERMOMETER -> {
                if (!context.firstPerson())
                    yield null;
                float angle = 0;
                var mc = Minecraft.getInstance();
                if (mc.player != null && mc.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit && mc.level != null) {
                    var behaviour = com.zurrtum.create.api.behaviour.BlockEntityBehaviour.get(
                            mc.level, hit.getBlockPos(), org.patryk3211.powergrid.electricity.base.ThermalBehaviour.TYPE);
                    if (behaviour != null) {
                        float progress = Mth.clamp((behaviour.getTemperature() - 22f) / (175f - 22f), 0, 1.125f);
                        angle = (float) (135 * Math.PI / 180) * -progress;
                    }
                }
                yield pivotRotate(0, -2f / 16f, 0, angle);
            }
            case DRILL -> {
                float angle = 0;
                var player = Minecraft.getInstance().player;
                if (player instanceof org.patryk3211.powergrid.equipment.drill.PlayerDrillExtensions ext)
                    angle = -ext.powerGrid$animation(com.zurrtum.create.client.catnip.animation.AnimationTickHolder.getPartialTicks());
                var matrix = pivotRotate(0, -3f / 16f, 0, angle);
                matrix.translate(0, 0, -0.5f / 16f);
                yield matrix;
            }
            case ZAPPER_COG -> {
                float worldTime = com.zurrtum.create.client.catnip.animation.AnimationTickHolder.getRenderTime() / 10;
                yield pivotRotate(0, -2.5f / 16f, 0, worldTime * -25);
            }
            case BOOSTING_CHIP -> {
                if (!context.firstPerson())
                    yield null;
                var player = Minecraft.getInstance().player;
                if (player == null || player.getUseItemRemainingTicks() <= 0 || !player.isUsingItem())
                    yield null;
                int modifier = context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? -1 : 1;
                var matrix = new Matrix4f();
                matrix.translate(modifier * -0.4f, 0.0f, -0.25f);
                matrix.rotate(Axis.ZP.rotationDegrees(modifier * 40));
                matrix.rotate(Axis.XP.rotationDegrees(modifier * 10));
                matrix.rotate(Axis.YP.rotationDegrees(modifier * 90));
                yield matrix;
            }
        };
    }

    private static Matrix4f pivotRotate(float x, float y, float z, float angleRadians) {
        return new Matrix4f()
                .translate(x, y, z)
                .rotateZ(angleRadians)
                .translate(-x, -y, -z);
    }

    public record Unbaked(Identifier base, List<OverlaySpec> overlays, Animation baseAnimation,
                          Optional<Transformation> transformation) implements ItemModel.Unbaked {
        public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Identifier.CODEC.fieldOf("base").forGetter(Unbaked::base),
                OverlaySpec.CODEC.listOf().optionalFieldOf("overlays", List.of()).forGetter(Unbaked::overlays),
                Animation.CODEC.optionalFieldOf("base_animation", Animation.NONE).forGetter(Unbaked::baseAnimation),
                Transformation.EXTENDED_CODEC.optionalFieldOf("transformation").forGetter(Unbaked::transformation)
        ).apply(instance, Unbaked::new));

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(base);
            for (var overlay : overlays)
                resolver.markDependency(overlay.model());
        }

        @Override
        public ItemModel bake(BakingContext context, Matrix4fc transformation) {
            ModelBaker baker = context.blockModelBaker();
            ResolvedModel resolvedBase = baker.getModel(base);
            TextureSlots slots = resolvedBase.getTopTextureSlots();
            QuadCollection quads = resolvedBase.bakeTopGeometry(slots, baker, BlockModelRotation.IDENTITY);
            ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolvedBase, slots);
            var overlays = this.overlays.stream().map(spec -> {
                ResolvedModel resolved = baker.getModel(spec.model());
                QuadCollection overlayQuads = resolved.bakeTopGeometry(resolved.getTopTextureSlots(), baker, BlockModelRotation.IDENTITY);
                var pivot = spec.pivot();
                var post = spec.postTranslate();
                return new Overlay(overlayQuads, spec.animation(),
                        new org.joml.Vector3f(pivot.get(0), pivot.get(1), pivot.get(2)),
                        new org.joml.Vector3f(post.get(0), post.get(1), post.get(2)));
            }).toList();
            Matrix4fc modelTransform = Transformation.compose(transformation, this.transformation);
            return new OverlayItemModel(quads, properties, modelTransform, overlays, baseAnimation);
        }

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }
    }
}
