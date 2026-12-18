package com.example.enhancedbeacons;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.example.enhancedbeacons.bonus.TierBonus;

import net.neoforged.neoforge.common.ModConfigSpec;

public class EnhancedBeaconsConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.ConfigValue<String> TIER1_BASE = BUILDER
            .comment("Base block for the Allthemodium Beacon (tier 1). The full 4-layer pyramid must be made of this block.")
            .define("tier1.baseBlock", "allthemodium:allthemodium_block", o -> o instanceof String);
    public static final ModConfigSpec.ConfigValue<String> TIER2_BASE = BUILDER
            .comment("Base block for the Vibranium Beacon (tier 2).")
            .define("tier2.baseBlock", "allthemodium:vibranium_block", o -> o instanceof String);
    public static final ModConfigSpec.ConfigValue<String> TIER3_BASE = BUILDER
            .comment("Base block for the Unobtainium Beacon (tier 3).")
            .define("tier3.baseBlock", "allthemodium:unobtainium_block", o -> o instanceof String);
    public static final ModConfigSpec.ConfigValue<String> TIER4_BASE = BUILDER
            .comment("Block that must sit directly under the ATM Star Beacon (tier 4). Only this single block is needed.")
            .define("tier4.baseBlock", "allthetweaks:atm_star_block", o -> o instanceof String);

    public static final ModConfigSpec.DoubleValue TIER1_RANGE = BUILDER
            .comment("Range multiplier applied to the vanilla range of 4 layers for tier 1.")
            .defineInRange("tier1.rangeMultiplier", 2.0D, 0.1D, 100.0D);
    public static final ModConfigSpec.DoubleValue TIER2_RANGE = BUILDER
            .comment("Range multiplier for tier 2.")
            .defineInRange("tier2.rangeMultiplier", 3.0D, 0.1D, 100.0D);
    public static final ModConfigSpec.DoubleValue TIER3_RANGE = BUILDER
            .comment("Range multiplier for tier 3. Crop and sapling growth cost grows with the square of this value; lower it on busy servers.")
            .defineInRange("tier3.rangeMultiplier", 5.0D, 0.1D, 100.0D);
    public static final ModConfigSpec.DoubleValue TIER4_RANGE = BUILDER
            .comment("Range multiplier for tier 4 (ATM Star Beacon), applied to the vanilla range of 4 layers. 15 gives 750 blocks, which is 3x the Unobtainium range.")
            .defineInRange("tier4.rangeMultiplier", 15.0D, 0.1D, 100.0D);

    public static final ModConfigSpec.IntValue TIER4_ENERGY_PER_TICK = BUILDER
            .comment("FE per tick that tier 4 can push into the FE items in each player's inventory within range. 32000000 is 16x Powah's nitro transfer rate.")
            .defineInRange("tier4.energyPerTick", 32000000, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.BooleanValue RADIATION_REMOVAL = BUILDER
            .comment("Mekanism radiation sources within range of an active ATM Star Beacon are removed. Needs Mekanism installed.")
            .define("tier4.radiationRemoval", true);

    public static final ModConfigSpec.BooleanValue RELIC_LEVELING = BUILDER
            .comment("Relic XP gain is boosted for players within range of an active ATM Star Beacon. Set to false to turn off the boost.")
            .define("tier4.relicLeveling", true);
    public static final ModConfigSpec.DoubleValue TIER4_RELIC_LEVELING = BUILDER
            .comment("Multiplier on Relic XP gain for players in range of an active ATM Star Beacon. 2.0 is double.")
            .defineInRange("tier4.relicLevelingMultiplier", 2.0D, 1.0D, 10.0D);

    public static final ModConfigSpec.DoubleValue TIER4_DROP_MULTIPLIER = BUILDER
            .comment("Drop multiplier for players in range of an active ATM Star Beacon. Applies to ore drops they mine and mob drops from mobs they kill. 2.0 doubles the drops, 1.5 adds an extra copy half the time.")
            .defineInRange("tier4.dropMultiplier", 2.0D, 1.0D, 10.0D);

    public static final ModConfigSpec.IntValue TIER4_REPAIR_PER_TICK = BUILDER
            .comment("Durability repaired per tick across all damaged items in each player's inventory within range of an active ATM Star Beacon. Replaces the hotbar Repair Aura for tier 4. Set to 0 to turn it off.")
            .defineInRange("tier4.repairPerTick", 20, 0, 100000);

    public static final ModConfigSpec.BooleanValue MACHINE_ENERGY = BUILDER
            .comment("Whitelisted machines (see tier4.fastTickWhitelist) within range of an active ATM Star Beacon receive FE, up to tier4.energyPerTick per tick each. Set to false to turn it off.")
            .define("tier4.machineEnergy", true);
    public static final ModConfigSpec.BooleanValue FAST_TICK = BUILDER
            .comment("Whitelisted machines and bees within range of an active ATM Star Beacon tick 3x as fast. Set to false to turn it off.")
            .define("tier4.fastTick", true);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> FAST_TICK_WHITELIST;

    public static final ModConfigSpec.BooleanValue PET_IMMORTALITY = BUILDER
            .comment("Tamed animals of players within range of an active ATM Star Beacon take no damage.")
            .define("tier4.petImmortality", true);
    public static final ModConfigSpec.BooleanValue PET_VOID_DAMAGE_IGNORED = BUILDER
            .comment("Void damage is also ignored for those pets. Set to false to let pets fall into the void.")
            .define("tier4.petVoidDamageIgnored", true);

    public static final ModConfigSpec.BooleanValue HUNGER_LOCK = BUILDER
            .comment("For players within range of an active ATM Star Beacon: food is held at 18 and saturation at max, so every food can still be eaten.")
            .define("tier4.hungerLock", true);

    public static final ModConfigSpec.IntValue TIER1_MAX_AMPLIFIER = BUILDER
            .comment("Highest effect amplifier allowed on tier 1. 0 = level I, 1 = level II, 2 = level III, 3 = level IV.")
            .defineInRange("tier1.maxAmplifier", 1, 0, 3);
    public static final ModConfigSpec.IntValue TIER2_MAX_AMPLIFIER = BUILDER
            .comment("Highest effect amplifier allowed on tier 2.")
            .defineInRange("tier2.maxAmplifier", 2, 0, 3);
    public static final ModConfigSpec.IntValue TIER3_MAX_AMPLIFIER = BUILDER
            .comment("Highest effect amplifier allowed on tier 3.")
            .defineInRange("tier3.maxAmplifier", 3, 0, 3);
    public static final ModConfigSpec.IntValue TIER4_MAX_AMPLIFIER = BUILDER
            .comment("Highest effect amplifier allowed on tier 4.")
            .defineInRange("tier4.maxAmplifier", 3, 0, 3);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> GUI_EFFECTS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CHOSEN_BLACKLIST;
    public static final ModConfigSpec.BooleanValue HIDE_HARMFUL_EFFECTS;

    static {
        BUILDER.push("effects");
        GUI_EFFECTS = BUILDER
                .comment("Mob effects the player can pick as primary or secondary in the beacon GUI, by ID (for example minecraft:speed).",
                        "Only the first 6 valid entries are used, because the GUI has room for six. Unknown IDs are ignored.")
                .defineListAllowEmpty("guiEffects",
                        () -> List.of("minecraft:speed", "minecraft:haste", "minecraft:resistance", "minecraft:jump_boost", "minecraft:strength", "minecraft:regeneration"),
                        o -> o instanceof String);
        CHOSEN_BLACKLIST = BUILDER
                .comment("Mob effect IDs that the tier 4 effect picker never offers, for example a modded harmful effect (for example examplemod:bleeding).")
                .defineListAllowEmpty("chosenBlacklist",
                        () -> List.of(),
                        o -> o instanceof String);
        HIDE_HARMFUL_EFFECTS = BUILDER
                .comment("Hide every harmful mob effect, from any mod, from the tier 4 effect picker. Set to false to offer them.")
                .define("hideHarmfulEffects", true);
        BUILDER.pop();
        BUILDER.push("tier4");
        FAST_TICK_WHITELIST = BUILDER
                .comment("Mod IDs (for example mekanism) or full block entity IDs (for example powah:energy_cell_nitro) whose machines and bees tick 3x as fast within range of an active ATM Star Beacon. Anything not listed is left alone.")
                .defineListAllowEmpty("fastTickWhitelist",
                        () -> List.of("mekanism", "powah", "productivebees", "modularbees"),
                        o -> o instanceof String);
        BUILDER.pop();
    }

    private static final Map<TierBonus, ModConfigSpec.BooleanValue> BONUS_ENABLED = bonusToggles();

    static final ModConfigSpec SPEC = BUILDER.build();

    private EnhancedBeaconsConfig() {
    }

    private static Map<TierBonus, ModConfigSpec.BooleanValue> bonusToggles() {
        Map<TierBonus, ModConfigSpec.BooleanValue> toggles = new EnumMap<>(TierBonus.class);
        BUILDER.push("bonuses");
        for (TierBonus bonus : TierBonus.values()) {
            toggles.put(bonus, BUILDER
                    .comment("Turn the " + bonus.id() + " tier bonus on or off. Tier " + bonus.minTier() + " and up.")
                    .define(bonus.id(), true));
        }
        BUILDER.pop();
        return toggles;
    }

    public static boolean isBonusEnabled(TierBonus bonus) {
        return BONUS_ENABLED.get(bonus).get();
    }
}
