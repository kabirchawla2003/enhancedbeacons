package com.example.enhancedbeacons.effect;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;

public class FertilityEffect extends MobEffect {
    private static final int RADIUS = 4;
    private static final int INTERVAL = 40;

    public FertilityEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x6BBF2E);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level() instanceof ServerLevel level && level.getGameTime() % INTERVAL == 0L) {
            applyAround(level, entity.blockPosition(), amplifier);
        }
        return true;
    }

    public static void applyAround(ServerLevel level, BlockPos origin, int amplifier) {
        RandomSource random = level.getRandom();
        for (int i = 0; i <= amplifier; i++) {
            BlockPos pos = origin.offset(
                    random.nextInt(RADIUS * 2 + 1) - RADIUS,
                    random.nextInt(3) - 1,
                    random.nextInt(RADIUS * 2 + 1) - RADIUS);
            BlockState state = level.getBlockState(pos);
            if ((state.getBlock() instanceof CropBlock || state.getBlock() instanceof StemBlock) && state.isRandomlyTicking()) {
                state.randomTick(level, pos, random);
            }
        }
    }
}
