package com.example.enhancedbeacons.bonus;

import com.example.enhancedbeacons.EnhancedBeaconsConfig;

import it.hurts.sskirillss.relics.api.events.relic.leveling.RelicExperienceChangeEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import top.theillusivec4.curios.api.CuriosApi;

public final class RelicBonuses {
    private RelicBonuses() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(RelicBonuses::onRelicExperience);
    }

    public static void onRelicExperience(RelicExperienceChangeEvent event) {
        if (!(event.getBearer() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        if (!EnhancedBeaconsConfig.RELIC_LEVELING.get() || event.getDelta() <= 0.0D) {
            return;
        }
        if (!isEquipped(player, event.getStack())) {
            return;
        }
        if (BeaconBonuses.isWithinActiveTierFour(player, DomainAbility.RELICS)) {
            event.setDelta(event.getDelta() * EnhancedBeaconsConfig.TIER4_RELIC_LEVELING.get());
        }
    }

    private static boolean isEquipped(Player player, ItemStack stack) {
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.isEquipped(candidate -> candidate == stack || ItemStack.isSameItemSameComponents(candidate, stack)))
                .orElse(false);
    }
}
