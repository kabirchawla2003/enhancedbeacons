package com.example.enhancedbeacons.mixin;

import com.example.enhancedbeacons.bonus.SoulPreservation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class PlayerDeathMixin {
    // This runs after cancellable death handlers. Leave the original stacks in
    // their slots, so neither the world nor a grave receives a second copy.
    @Inject(method = "dropEquipment", at = @At("HEAD"), cancellable = true)
    private void enhancedbeacons$keepEquipment(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player && SoulPreservation.begin(player)) ci.cancel();
    }
}
