package com.example.enhancedbeacons.bonus;

import com.example.enhancedbeacons.EnhancedBeaconsConfig;

import mekanism.api.radiation.IRadiationSource;
import mekanism.api.radiation.capability.IRadiationEntity;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.lib.radiation.PlayerExposure;
import mekanism.common.lib.radiation.RadiationManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class MekanismBonuses {
    private MekanismBonuses() {
    }

    public static void clearRadiation(ServerLevel level, BlockPos beaconPos, double range) {
        if (!EnhancedBeaconsConfig.RADIATION_REMOVAL.get()) {
            return;
        }
        Vec3 center = Vec3.atCenterOf(beaconPos);
        double rangeSq = range * range;
        List<BlockPos> sources = new ArrayList<>();
        for (IRadiationSource source : RadiationManager.get().getRadiationSources().values()) {
            if (!source.getPos().dimension().equals(level.dimension())) {
                continue;
            }
            BlockPos sourcePos = source.getPosition();
            if (Vec3.atCenterOf(sourcePos).distanceToSqr(center) <= rangeSq) {
                sources.add(sourcePos);
            }
        }
        for (BlockPos sourcePos : sources) {
            RadiationManager.get().removeRadiationSource(level, sourcePos);
        }
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(center) <= rangeSq) {
                IRadiationEntity radiation = player.getCapability(Capabilities.RADIATION_ENTITY);
                if (radiation != null) {
                    radiation.set(0);
                }
                PlayerExposure.resetPlayer(player.getUUID());
            }
        }
    }
}
