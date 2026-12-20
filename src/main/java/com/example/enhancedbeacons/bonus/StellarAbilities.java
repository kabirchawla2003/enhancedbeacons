package com.example.enhancedbeacons.bonus;

import com.example.enhancedbeacons.block.StellarLinks;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class StellarAbilities {
    private static final String REVIVE = "enhancedbeacons:resurrection_ready";
    private static final String SHIELD = "enhancedbeacons:protected_until";

    private StellarAbilities() {}

    public static void tick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.isAlive() && !player.isSpectator()) {
            StellarLinks.get(player.serverLevel()).apply(player);
        }
    }

    private static CompoundTag timers(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(Player.PERSISTED_NBT_TAG)) data.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return data.getCompound(Player.PERSISTED_NBT_TAG);
    }

    public static int cooldownSeconds(ServerPlayer player) {
        long remaining = timers(player).getLong(REVIVE) - player.level().getGameTime();
        return (int) Math.max(0, (remaining + 19) / 20);
    }

    public static void protect(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && timers(player).getLong(SHIELD) > player.level().getGameTime()) {
            event.setCanceled(true);
        }
    }

    public static void resurrect(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || !StellarLinks.grants(player, DomainAbility.SECOND_LIFE)) return;
        long now = player.level().getGameTime();
        CompoundTag timers = timers(player);
        if (timers.getLong(REVIVE) > now) return;
        event.setCanceled(true);
        timers.putLong(REVIVE, now + 6000);
        timers.putLong(SHIELD, now + 200);
        player.setHealth(player.getMaxHealth());
        player.clearFire();
        player.fallDistance = 0;
        player.setAirSupply(player.getMaxAirSupply());
        player.serverLevel().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1, player.getZ(), 48, 0.5, 0.7, 0.5, 0.15);
        player.level().playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.7F, 1.3F);
        player.displayClientMessage(Component.translatable("stellar.enhancedbeacons.resurrected"), true);
    }
}
