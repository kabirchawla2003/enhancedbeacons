package com.example.enhancedbeacons.client;

import com.example.enhancedbeacons.EnhancedBeacons;
import com.example.enhancedbeacons.EnhancedBeaconsRegistries;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(modid = EnhancedBeacons.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class EnhancedBeaconsClient {
    private EnhancedBeaconsClient() {
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(EnhancedBeaconsRegistries.ATM_STAR_ENHANCED_BEACON.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(EnhancedBeaconsRegistries.ALLTHEMODIUM_ENHANCED_BEACON.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(EnhancedBeaconsRegistries.VIBRANIUM_ENHANCED_BEACON.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(EnhancedBeaconsRegistries.UNOBTAINIUM_ENHANCED_BEACON.get(), RenderType.translucent());
        });
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(EnhancedBeaconsRegistries.ENHANCED_BEACON_MENU.get(), EnhancedBeaconScreen::new);
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(EnhancedBeaconsRegistries.STAR_PARTICLE.get(), StarParticle.Provider::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(EnhancedBeaconsRegistries.ENHANCED_BEACON_BLOCK_ENTITY.get(), EnhancedBeaconRenderer::new);
    }
}
