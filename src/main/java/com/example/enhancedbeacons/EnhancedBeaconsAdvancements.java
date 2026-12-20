package com.example.enhancedbeacons;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class EnhancedBeaconsAdvancements {
    public static final ResourceLocation ROOT = id("root");

    public static final ResourceLocation HEARTLESS = id("heartless_monster");
    public static final ResourceLocation HEROBRINE = id("herobrine");

    private EnhancedBeaconsAdvancements() {
    }

    public static ResourceLocation activation(int tier) {
        return id("activate_tier" + tier);
    }

    public static void award(ServerPlayer player, ResourceLocation advancementId) {
        AdvancementHolder holder = player.server.getAdvancements().get(advancementId);
        if (holder == null) {
            return;
        }
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(holder);
        if (progress.isDone()) {
            return;
        }
        for (String criterion : progress.getRemainingCriteria()) {
            player.getAdvancements().award(holder, criterion);
        }
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(EnhancedBeacons.MODID, path);
    }
}
