package com.example.enhancedbeacons.network;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

import com.example.enhancedbeacons.block.EnhancedBeaconBlockEntity;
import com.example.enhancedbeacons.bonus.TierBonus;
import com.example.enhancedbeacons.menu.EnhancedBeaconMenu;

import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class EnhancedBeaconsNetwork {
    private EnhancedBeaconsNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(SetEnhancedBeaconPayload.TYPE, SetEnhancedBeaconPayload.STREAM_CODEC, EnhancedBeaconsNetwork::handle);
        event.registrar("1").playToServer(SetChosenEffectsPayload.TYPE, SetChosenEffectsPayload.STREAM_CODEC, EnhancedBeaconsNetwork::handleChosen);
    }

    private static void handleChosen(SetChosenEffectsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            BlockPos pos = payload.pos();
            if (!(player.containerMenu instanceof EnhancedBeaconMenu menu) || !menu.getPos().equals(pos) || !menu.stillValid(player)) return;
            if (!(player.level().getBlockEntity(pos) instanceof EnhancedBeaconBlockEntity beacon) || beacon.getTier() < 4) {
                return;
            }
            if (player.distanceToSqr(Vec3.atCenterOf(pos)) > 64.0D) {
                return;
            }
            Set<Holder<MobEffect>> allowed = EnhancedBeaconBlockEntity.allowedChosen();
            @SuppressWarnings("unchecked")
            Holder<MobEffect>[] effects = (Holder<MobEffect>[]) new Holder[payload.effects().length];
            for (int i = 0; i < effects.length; i++) {
                effects[i] = validEffect(payload.effects()[i], allowed);
            }
            beacon.updateChosenEffects(effects, payload.levels());
        });
    }

    private static void handle(SetEnhancedBeaconPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            BlockPos pos = payload.pos();
            Level level = player.level();
            if (!(level.getBlockEntity(pos) instanceof EnhancedBeaconBlockEntity beacon) || beacon.getTier() == 4) {
                return;
            }
            if (player.distanceToSqr(Vec3.atCenterOf(pos)) > 64.0D) {
                return;
            }
            Set<Holder<MobEffect>> allowed = EnhancedBeaconBlockEntity.allowedEffects();
            Map<TierBonus, Integer> strengths = new EnumMap<>(TierBonus.class);
            TierBonus[] tunable = TierBonus.withStrength().toArray(new TierBonus[0]);
            for (int i = 0; i < tunable.length && i < payload.strengths().length; i++) {
                strengths.put(tunable[i], payload.strengths()[i]);
            }
            beacon.updateSettings(
                    validEffect(payload.primary(), allowed),
                    payload.primaryLevel(),
                    validEffect(payload.secondary(), allowed),
                    payload.secondaryLevel(),
                    strengths);
        });
    }

    private static Holder<MobEffect> validEffect(int encoded, Set<Holder<MobEffect>> allowed) {
        Holder<MobEffect> effect = BeaconMenu.decodeEffect(encoded);
        return effect != null && allowed.contains(effect) ? effect : null;
    }
}
