package com.example.enhancedbeacons;

import com.example.enhancedbeacons.block.EnhancedBeaconBlock;
import com.example.enhancedbeacons.block.EnhancedBeaconBlockEntity;
import com.example.enhancedbeacons.effect.FertilityEffect;
import com.example.enhancedbeacons.effect.FeedingEffect;
import com.example.enhancedbeacons.effect.HostileWeakeningEffect;
import com.example.enhancedbeacons.effect.RepairAuraEffect;
import com.example.enhancedbeacons.effect.AquacultureEffect;
import com.example.enhancedbeacons.menu.EnhancedBeaconMenu;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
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
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, EnhancedBeacons.MODID);

    public static final DeferredHolder<MobEffect, FertilityEffect> FERTILITY = MOB_EFFECTS.register("fertility", FertilityEffect::new);
    public static final DeferredHolder<MobEffect, FeedingEffect> FEEDING = MOB_EFFECTS.register("feeding", FeedingEffect::new);
    public static final DeferredHolder<MobEffect, HostileWeakeningEffect> HOSTILE_WEAKENING = MOB_EFFECTS.register("hostile_weakening", HostileWeakeningEffect::new);
    public static final DeferredHolder<MobEffect, RepairAuraEffect> REPAIR_AURA = MOB_EFFECTS.register("repair_aura", RepairAuraEffect::new);
    public static final DeferredHolder<MobEffect, AquacultureEffect> AQUACULTURE = MOB_EFFECTS.register("aquaculture", AquacultureEffect::new);

    public static final DeferredBlock<EnhancedBeaconBlock> ALLTHEMODIUM_ENHANCED_BEACON = registerBeacon("enhanced_allthemodium_beacon", 1);
    public static final DeferredBlock<EnhancedBeaconBlock> VIBRANIUM_ENHANCED_BEACON = registerBeacon("enhanced_vibranium_beacon", 2);
    public static final DeferredBlock<EnhancedBeaconBlock> UNOBTAINIUM_ENHANCED_BEACON = registerBeacon("enhanced_unobtainium_beacon", 3);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnhancedBeaconBlockEntity>> ENHANCED_BEACON_BLOCK_ENTITY = BLOCK_ENTITY_TYPES.register("enhanced_beacon",
            () -> BlockEntityType.Builder.of(EnhancedBeaconBlockEntity::new,
                    ALLTHEMODIUM_ENHANCED_BEACON.get(),
                    VIBRANIUM_ENHANCED_BEACON.get(),
                    UNOBTAINIUM_ENHANCED_BEACON.get()).build(null));

    public static final DeferredHolder<MenuType<?>, MenuType<EnhancedBeaconMenu>> ENHANCED_BEACON_MENU = MENU_TYPES.register("enhanced_beacon",
            () -> IMenuTypeExtension.create((containerId, inventory, data) -> new EnhancedBeaconMenu(containerId, data.readBlockPos(), ContainerLevelAccess.NULL)));

    private EnhancedBeaconsRegistries() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITY_TYPES.register(modEventBus);
        MENU_TYPES.register(modEventBus);
        MOB_EFFECTS.register(modEventBus);
    }

    private static DeferredBlock<EnhancedBeaconBlock> registerBeacon(String name, int tier) {
        DeferredBlock<EnhancedBeaconBlock> block = BLOCKS.register(name, () -> new EnhancedBeaconBlock(beaconProperties(), tier));
        ITEMS.registerSimpleBlockItem(name, block);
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
