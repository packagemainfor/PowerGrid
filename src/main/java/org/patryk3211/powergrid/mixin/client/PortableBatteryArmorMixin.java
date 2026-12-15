package org.patryk3211.powergrid.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.patryk3211.powergrid.equipment.portablebattery.PortableBatteryItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Renders the worn portable battery on the player's back, replacing the removed
 * {@code BatteryArmorLayer}.
 */
@Mixin(HumanoidArmorLayer.class)
public abstract class PortableBatteryArmorMixin<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
    private PortableBatteryArmorMixin(RenderLayerParent<S, M> renderLayerParent) {
        super(renderLayerParent);
    }

    @Inject(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void powergrid$renderBattery(PoseStack poseStack, SubmitNodeCollector collector, ItemStack itemStack,
                                         EquipmentSlot slot, int lightCoords, S state, CallbackInfo ci) {
        if (slot != EquipmentSlot.CHEST || !(itemStack.getItem() instanceof PortableBatteryItem))
            return;
        var mc = Minecraft.getInstance();
        var level = mc.level;
        if (level == null)
            return;

        var itemState = new ItemStackRenderState();
        mc.getItemModelResolver().updateForTopItem(itemState, itemStack, ItemDisplayContext.NONE, level, null, 0);

        M model = getParentModel();
        poseStack.pushPose();
        model.body.translateAndRotate(poseStack);
        poseStack.translate(-0.5f, 0.35f, 0.4f);
        poseStack.scale(0.75f, 0.75f, 0.75f);
        itemState.submit(poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }
}
