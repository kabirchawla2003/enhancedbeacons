package com.example.enhancedbeacons.bonus;

import java.util.Locale;

import com.example.enhancedbeacons.EnhancedBeaconsConfig;

import net.neoforged.fml.ModList;

public enum DomainAbility {
    MACHINE_POWER(Domain.INDUSTRY, null),
    ORE_LUCK(Domain.INDUSTRY, TierBonus.ORE_LUCK),
    MINING_FATIGUE_RELIEF(Domain.INDUSTRY, TierBonus.MINING_FATIGUE_RELIEF),
    GROWTH(Domain.VITALITY, TierBonus.GROWTH),
    SAPLING_GROWTH(Domain.VITALITY, TierBonus.SAPLING_GROWTH),
    FERTILITY(Domain.VITALITY, TierBonus.FERTILITY),
    BREEDING(Domain.VITALITY, TierBonus.BREEDING),
    PET_HEALING(Domain.VITALITY, TierBonus.PET_HEALING),
    FEEDING(Domain.VITALITY, TierBonus.FEEDING),
    SUSTENANCE(Domain.VITALITY, null),
    SOUL_PRESERVATION(Domain.PRESERVATION, null),
    SECOND_LIFE(Domain.PRESERVATION, null),
    PROTECTION(Domain.PRESERVATION, null),
    REPAIR_AURA(Domain.PRESERVATION, TierBonus.REPAIR_AURA),
    DECONTAMINATION(Domain.ENVIRONMENT, null),
    NIGHT_VISION(Domain.ENVIRONMENT, TierBonus.NIGHT_VISION),
    HOSTILE_WEAKENING(Domain.ENVIRONMENT, TierBonus.HOSTILE_WEAKENING),
    AQUACULTURE(Domain.ENVIRONMENT, TierBonus.AQUACULTURE),
    CHARGING(Domain.LOGISTICS, null),
    DROPS(Domain.LOGISTICS, null),
    ACCELERATION(Domain.TIME, null),
    XP_BOOST(Domain.TIME, TierBonus.XP_BOOST),
    RELICS(Domain.TIME, null);

    public enum Domain { INDUSTRY, VITALITY, PRESERVATION, ENVIRONMENT, LOGISTICS, TIME }

    public final Domain domain;
    public final TierBonus bonus;
    public final String id = name().toLowerCase(Locale.ROOT);

    DomainAbility(Domain domain, TierBonus bonus) {
        this.domain = domain;
        this.bonus = bonus;
    }

    public boolean adjustable() {
        // Tier four uses a fixed inventory repair budget.
        return bonus != null && bonus.hasStrength() && bonus != TierBonus.REPAIR_AURA;
    }

    public boolean supports(int tier) {
        return tier == 4 || (bonus != null && tier >= bonus.minTier());
    }

    public boolean available(int tier) {
        if (!supports(tier)) return false;
        if (tier < 4) return EnhancedBeaconsConfig.isBonusEnabled(bonus);
        return available();
    }

    public boolean available() {
        return switch (this) {
            case MACHINE_POWER -> EnhancedBeaconsConfig.MACHINE_ENERGY.get() && EnhancedBeaconsConfig.TIER4_ENERGY_PER_TICK.get() > 0;
            case SUSTENANCE -> EnhancedBeaconsConfig.HUNGER_LOCK.get();
            case SECOND_LIFE, SOUL_PRESERVATION -> true;
            case PROTECTION -> EnhancedBeaconsConfig.PET_IMMORTALITY.get();
            case DECONTAMINATION -> EnhancedBeaconsConfig.RADIATION_REMOVAL.get() && ModList.get().isLoaded("mekanism");
            case CHARGING -> EnhancedBeaconsConfig.TIER4_ENERGY_PER_TICK.get() > 0;
            case DROPS -> EnhancedBeaconsConfig.TIER4_DROP_MULTIPLIER.get() > 1;
            case ACCELERATION -> EnhancedBeaconsConfig.FAST_TICK.get();
            case RELICS -> EnhancedBeaconsConfig.RELIC_LEVELING.get() && ModList.get().isLoaded("relics");
            case REPAIR_AURA -> EnhancedBeaconsConfig.isBonusEnabled(bonus) && EnhancedBeaconsConfig.TIER4_REPAIR_PER_TICK.get() > 0;
            default -> EnhancedBeaconsConfig.isBonusEnabled(bonus);
        };
    }
}
