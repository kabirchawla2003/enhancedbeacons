package com.example.enhancedbeacons.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class AquacultureEffect extends MobEffect {
    public AquacultureEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x4CA6C8);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player && !player.level().isClientSide
                && player.level().getGameTime() % 20L == 0L && player.fishing != null) {
            applyTo(player, amplifier);
        }
        return true;
    }

    public static void applyTo(Player player, int amplifier) {
        if (player.fishing != null) {
            player.addEffect(new MobEffectInstance(MobEffects.LUCK, 40, Math.min(amplifier, 2), false, false, false));
        }
    }
}
