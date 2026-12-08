package com.example.enhancedbeacons.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class FeedingEffect extends MobEffect {
    public FeedingEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xD69A42);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        int interval = Math.max(20, 200 >> Math.min(amplifier, 3));
        if (entity instanceof Player player && !player.level().isClientSide
                && player.level().getGameTime() % interval == 0L) {
            applyTo(player);
        }
        return true;
    }

    public static void applyTo(Player player) {
        if (player.getFoodData().getFoodLevel() < 20) {
            player.getFoodData().eat(1, 0.2F);
        }
    }
}
