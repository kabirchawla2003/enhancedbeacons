package com.example.enhancedbeacons.bonus;

import com.example.enhancedbeacons.block.StellarLinks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import top.theillusivec4.curios.api.event.DropRulesEvent;
import top.theillusivec4.curios.api.type.capability.ICurio;

public final class SoulPreservation {
    private static final String KEEP = "enhancedbeacons:keep_on_respawn";

    private SoulPreservation() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, SoulPreservation::experience);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, SoulPreservation::respawn);
        if (ModList.get().isLoaded("curios")) Curios.register();
    }

    public static boolean applies(ServerPlayer player) {
        return !player.isSpectator() && StellarLinks.grants(player, DomainAbility.SOUL_PRESERVATION);
    }

    public static boolean begin(ServerPlayer player) {
        if (!applies(player)) return false;
        player.getPersistentData().putBoolean(KEEP, true);
        return true;
    }

    private static void experience(LivingExperienceDropEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.getPersistentData().getBoolean(KEEP)) {
            event.setCanceled(true);
        }
    }

    private static void respawn(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;
        var original = event.getOriginal();
        if (!original.getPersistentData().getBoolean(KEEP)) return;
        original.getPersistentData().remove(KEEP);
        var player = event.getEntity();
        // Vanilla has already copied these slots when keepInventory is enabled.
        if (!player.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY) && !original.isSpectator()) {
            player.getInventory().replaceWith(original.getInventory());
        }
        player.experienceLevel = original.experienceLevel;
        player.experienceProgress = original.experienceProgress;
        player.totalExperience = original.totalExperience;
    }

    private static final class Curios {
        static void register() {
            // Curios evaluates every matching override and uses the last one.
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Curios::keep);
        }

        private static void keep(DropRulesEvent event) {
            if (event.getEntity() instanceof ServerPlayer player && player.getPersistentData().getBoolean(KEEP)) {
                event.addOverride(stack -> true, ICurio.DropRule.ALWAYS_KEEP);
            }
        }
    }
}
