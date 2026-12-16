package com.example.enhancedbeacons.bonus;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.example.enhancedbeacons.EnhancedBeacons;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public enum TierBonus {
    NIGHT_VISION("night_vision", 1, vanilla("textures/mob_effect/night_vision.png"), 18),
    GROWTH("growth", 1, own("growth"), 18),
    SAPLING_GROWTH("sapling_growth", 1, vanilla("textures/block/oak_sapling.png"), 16),
    AQUACULTURE("aquaculture", 1, own("aquaculture"), 18),
    REPAIR_AURA("repair_aura", 2, own("repair_aura"), 18),
    FERTILITY("fertility", 2, own("fertility"), 18),
    BREEDING("breeding", 2, own("fertility"), 18),
    XP_BOOST("xp_boost", 2, vanilla("textures/item/experience_bottle.png"), 16),
    MINING_FATIGUE_RELIEF("mining_fatigue_relief", 2, vanilla("textures/mob_effect/mining_fatigue.png"), 18),
    FEEDING("feeding", 3, own("feeding"), 18),
    HOSTILE_WEAKENING("hostile_weakening", 3, own("hostile_weakening"), 18),
    ORE_LUCK("ore_luck", 3, vanilla("textures/mob_effect/luck.png"), 18),
    PET_HEALING("pet_healing", 3, vanilla("textures/mob_effect/regeneration.png"), 18);

    private static final Set<TierBonus> STRENGTH_BONUSES = EnumSet.of(GROWTH, SAPLING_GROWTH, AQUACULTURE, REPAIR_AURA, FERTILITY,
            BREEDING, XP_BOOST, FEEDING, HOSTILE_WEAKENING, ORE_LUCK, PET_HEALING);

    private final String id;
    private final int minTier;
    private final ResourceLocation icon;
    private final int iconSize;

    TierBonus(String id, int minTier, ResourceLocation icon, int iconSize) {
        this.id = id;
        this.minTier = minTier;
        this.icon = icon;
        this.iconSize = iconSize;
    }

    private static ResourceLocation vanilla(String path) {
        return ResourceLocation.withDefaultNamespace(path);
    }

    private static ResourceLocation own(String name) {
        return ResourceLocation.fromNamespaceAndPath(EnhancedBeacons.MODID, "textures/bonus/" + name + ".png");
    }

    public String id() {
        return this.id;
    }

    public int minTier() {
        return this.minTier;
    }

    public Component displayName() {
        return Component.translatable("bonus." + EnhancedBeacons.MODID + "." + this.id);
    }

    public ResourceLocation icon() {
        return this.icon;
    }

    public int iconSize() {
        return this.iconSize;
    }

    public static List<TierBonus> forTier(int tier) {
        return Arrays.stream(values()).filter(bonus -> bonus.minTier <= tier).toList();
    }

    public boolean hasStrength() {
        return STRENGTH_BONUSES.contains(this);
    }

    public static List<TierBonus> withStrength() {
        return Arrays.stream(values()).filter(TierBonus::hasStrength).toList();
    }
}
