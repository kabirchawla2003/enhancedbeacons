package com.example.enhancedbeacons;

import com.example.enhancedbeacons.block.EnhancedBeaconBlock;
import com.example.enhancedbeacons.block.EnhancedBeaconBlockEntity;
import com.example.enhancedbeacons.block.EnhancedBeaconItem;
import com.example.enhancedbeacons.menu.EnhancedBeaconMenu;

import com.example.enhancedbeacons.particle.StarParticleOptions;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class EnhancedBeaconsRegistries {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EnhancedBeacons.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EnhancedBeacons.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, EnhancedBeacons.MODID);
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(BuiltInRegistries.MENU, EnhancedBeacons.MODID);
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, EnhancedBeacons.MODID);
    public static final DeferredHolder<ParticleType<?>, ParticleType<StarParticleOptions>> STAR_PARTICLE = PARTICLE_TYPES.register("star", () -> new ParticleType<StarParticleOptions>(false) {
        @Override
        public MapCodec<StarParticleOptions> codec() {
            return StarParticleOptions.CODEC;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, StarParticleOptions> streamCodec() {
            return StarParticleOptions.STREAM_CODEC;
        }
    });
    public static final DeferredBlock<EnhancedBeaconBlock> ALLTHEMODIUM_ENHANCED_BEACON = registerBeacon("enhanced_allthemodium_beacon", 1);
    public static final DeferredBlock<EnhancedBeaconBlock> VIBRANIUM_ENHANCED_BEACON = registerBeacon("enhanced_vibranium_beacon", 2);
    public static final DeferredBlock<EnhancedBeaconBlock> UNOBTAINIUM_ENHANCED_BEACON = registerBeacon("enhanced_unobtainium_beacon", 3);
    public static final DeferredBlock<EnhancedBeaconBlock> ATM_STAR_ENHANCED_BEACON = registerBeacon("enhanced_atm_star_beacon", 4);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnhancedBeaconBlockEntity>> ENHANCED_BEACON_BLOCK_ENTITY = BLOCK_ENTITY_TYPES.register("enhanced_beacon",
            () -> BlockEntityType.Builder.of(EnhancedBeaconBlockEntity::new,
                    ALLTHEMODIUM_ENHANCED_BEACON.get(),
                    VIBRANIUM_ENHANCED_BEACON.get(),
                    UNOBTAINIUM_ENHANCED_BEACON.get(),
                    ATM_STAR_ENHANCED_BEACON.get()).build(null));

    public static final DeferredHolder<MenuType<?>, MenuType<EnhancedBeaconMenu>> ENHANCED_BEACON_MENU = MENU_TYPES.register("enhanced_beacon",
            () -> IMenuTypeExtension.create((containerId, inventory, data) -> new EnhancedBeaconMenu(containerId, data.readBlockPos(), ContainerLevelAccess.NULL)));

    private EnhancedBeaconsRegistries() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITY_TYPES.register(modEventBus);
        MENU_TYPES.register(modEventBus);
        PARTICLE_TYPES.register(modEventBus);
    }

    private static DeferredBlock<EnhancedBeaconBlock> registerBeacon(String name, int tier) {
        DeferredBlock<EnhancedBeaconBlock> block = BLOCKS.register(name, () -> new EnhancedBeaconBlock(beaconProperties(), tier));
        ITEMS.register(name, () -> new EnhancedBeaconItem(block.get(), new Item.Properties()));
        return block;
    }

    private static BlockBehaviour.Properties beaconProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.DIAMOND)
                .strength(3.0F)
                .lightLevel(state -> 15)
                .noOcclusion();
    }
}
