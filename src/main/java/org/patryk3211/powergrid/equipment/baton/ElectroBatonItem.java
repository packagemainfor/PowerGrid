package org.patryk3211.powergrid.equipment.baton;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attribute;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.patryk3211.powergrid.collections.ModdedConfigs;
import org.patryk3211.powergrid.equipment.ItemBoostUtils;
import org.patryk3211.powergrid.equipment.PGToolMaterials;
import org.patryk3211.powergrid.equipment.portablebattery.BatteryUtils;

public class ElectroBatonItem extends Item {
    public ElectroBatonItem(Properties settings) {
        super(PGToolMaterials.ZINC.applySwordProperties(settings, -1, -2.6f));
    }

    public static int energyPerUse() {
        return ModdedConfigs.server().equipment.electroBatonEnergyPerUse.get();
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BatteryUtils.getBarColor(stack, energyPerUse());
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return BatteryUtils.isBarVisible(stack, energyPerUse());
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return BatteryUtils.getBarWidth(stack, energyPerUse());
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player) {
            boolean boosted = ItemBoostUtils.useBoost(stack, attacker);
            float power = BatteryUtils.drawEnergy(player, energyPerUse());
            if (power > 0.3f) {
                // Apply stun
                var health = target.getMaxHealth();
                var stunStrength = (int) Mth.clamp(Math.round((boosted ? 60 : 30) - health) * power, 0, 10);
                if (stunStrength > 0)
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, boosted ? 120 : 60, stunStrength, false, false));
            }
            return;
        }
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
    }
}
