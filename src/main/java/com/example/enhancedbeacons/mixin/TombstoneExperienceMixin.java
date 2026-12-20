package com.example.enhancedbeacons.mixin;

import com.example.enhancedbeacons.bonus.SoulPreservation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "ovh.corail.tombstone.helper.DeathHandler", remap = false)
abstract class TombstoneExperienceMixin {
    // Tombstone 9.5.4 saves XP before the drops event and overwrites it on respawn.
    @Inject(method = "storeExperience", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void enhancedbeacons$skipXp(ServerPlayer player, DamageSource source, boolean preserved,
                                       CompoundTag data, CallbackInfo ci) {
        if (SoulPreservation.applies(player)) ci.cancel();
    }
}
