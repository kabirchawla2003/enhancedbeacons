package com.example.enhancedbeacons.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class RepairAuraEffect extends MobEffect {
    public RepairAuraEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x61C6B0);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        int interval = Math.max(10, 80 >> Math.min(amplifier, 3));
        if (entity instanceof Player player && !player.level().isClientSide
                && player.level().getGameTime() % interval == 0L) {
            applyTo(player);
        }
        return true;
    }

    public static void applyTo(Player player) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isDamageableItem() && stack.getDamageValue() > 0) {
                stack.setDamageValue(stack.getDamageValue() - 1);
                player.getInventory().setChanged();
                break;
            }
        }
    }
}
