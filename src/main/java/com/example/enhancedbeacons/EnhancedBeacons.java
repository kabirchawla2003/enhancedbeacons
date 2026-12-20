package com.example.enhancedbeacons;

import org.slf4j.Logger;

import com.example.enhancedbeacons.bonus.BeaconBonuses;
import com.example.enhancedbeacons.bonus.RelicBonuses;
import com.example.enhancedbeacons.bonus.StellarAbilities;
import com.example.enhancedbeacons.bonus.SoulPreservation;
import com.example.enhancedbeacons.network.EnhancedBeaconsNetwork;
import com.mojang.logging.LogUtils;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(EnhancedBeacons.MODID)
public class EnhancedBeacons {
    public static final String MODID = "enhancedbeacons";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EnhancedBeacons(IEventBus modEventBus, ModContainer modContainer) {
        EnhancedBeaconsRegistries.register(modEventBus);
        modEventBus.addListener(EnhancedBeaconsNetwork::register);
        modEventBus.addListener(this::addCreativeTabContents);
        NeoForge.EVENT_BUS.addListener(BeaconBonuses::onItemFished);
        NeoForge.EVENT_BUS.addListener(BeaconBonuses::onBlockDrops);
        NeoForge.EVENT_BUS.addListener(BeaconBonuses::onExperienceDrop);
        NeoForge.EVENT_BUS.addListener(BeaconBonuses::onMobDrops);
        if (ModList.get().isLoaded("relics")) {
            RelicBonuses.register();
        }
        NeoForge.EVENT_BUS.addListener(BeaconBonuses::onPlayerLoggedOut);
        NeoForge.EVENT_BUS.addListener(BeaconBonuses::onPetDamage);
        NeoForge.EVENT_BUS.addListener(StellarAbilities::tick);
        NeoForge.EVENT_BUS.addListener(StellarAbilities::protect);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, StellarAbilities::resurrect);
        SoulPreservation.register();
        modContainer.registerConfig(ModConfig.Type.COMMON, EnhancedBeaconsConfig.SPEC);
    }

    private void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            EnhancedBeaconsRegistries.ITEMS.getEntries().forEach(item -> event.accept(item.get()));
        }
    }
}
