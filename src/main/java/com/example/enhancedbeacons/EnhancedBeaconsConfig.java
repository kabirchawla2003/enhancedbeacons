package com.example.enhancedbeacons;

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

    public static final ModConfigSpec.DoubleValue TIER1_RANGE = BUILDER
            .comment("Range multiplier applied to the vanilla range of 4 layers for tier 1.")
            .defineInRange("tier1.rangeMultiplier", 2.0D, 0.1D, 100.0D);
    public static final ModConfigSpec.DoubleValue TIER2_RANGE = BUILDER
            .comment("Range multiplier for tier 2.")
            .defineInRange("tier2.rangeMultiplier", 3.0D, 0.1D, 100.0D);
    public static final ModConfigSpec.DoubleValue TIER3_RANGE = BUILDER
            .comment("Range multiplier for tier 3. Crop and sapling growth cost grows with the square of this value; lower it on busy servers.")
            .defineInRange("tier3.rangeMultiplier", 5.0D, 0.1D, 100.0D);

    public static final ModConfigSpec.IntValue TIER1_MAX_AMPLIFIER = BUILDER
            .comment("Highest effect amplifier allowed on tier 1. 0 = level I, 1 = level II, 2 = level III, 3 = level IV.")
            .defineInRange("tier1.maxAmplifier", 1, 0, 3);
    public static final ModConfigSpec.IntValue TIER2_MAX_AMPLIFIER = BUILDER
            .comment("Highest effect amplifier allowed on tier 2.")
            .defineInRange("tier2.maxAmplifier", 2, 0, 3);
    public static final ModConfigSpec.IntValue TIER3_MAX_AMPLIFIER = BUILDER
            .comment("Highest effect amplifier allowed on tier 3.")
            .defineInRange("tier3.maxAmplifier", 3, 0, 3);

    static final ModConfigSpec SPEC = BUILDER.build();

    private EnhancedBeaconsConfig() {
    }

}
