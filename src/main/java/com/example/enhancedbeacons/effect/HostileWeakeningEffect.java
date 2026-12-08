package com.example.enhancedbeacons.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

public class HostileWeakeningEffect extends MobEffect {
    public HostileWeakeningEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x927A6B);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player && !player.level().isClientSide
                && player.level().getGameTime() % 20L == 0L) {
            int radius = 8 + Math.min(amplifier, 3) * 2;
            AABB area = player.getBoundingBox().inflate(radius);
            applyInArea(player.level(), area, amplifier);
        }
        return true;
    }

    public static void applyAround(Level level, BlockPos center, double radius, int amplifier) {
        applyInArea(level, new AABB(center).inflate(radius).expandTowards(0.0D, level.getHeight(), 0.0D), amplifier);
    }

    private static void applyInArea(Level level, AABB area, int amplifier) {
        int strength = Math.min(amplifier, 2);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                living -> living.getType().getCategory() == MobCategory.MONSTER)) {
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, strength, false, true));
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, strength, false, true));
        }
    }
}
