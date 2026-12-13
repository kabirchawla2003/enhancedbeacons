# Enhanced Beacons

A NeoForge 1.21.1 mod for All the Mods 10 (ATM10) that adds crafted enhanced beacons made from Allthemodium materials.

## How it works

Each enhanced beacon is a crafted block. It needs a full pyramid (4 layers) made only of its matching base block:

| Beacon | Base block | Default range | Default max level |
|---|---|---|---|
| Allthemodium Beacon (tier 1) | `allthemodium:allthemodium_block` | 2x | II |
| Vibranium Beacon (tier 2) | `allthemodium:vibranium_block` | 3x | III |
| Unobtainium Beacon (tier 3) | `allthemodium:unobtainium_block` | 5x | IV |

Each beacon has a budget of 4 effect levels split across the primary and secondary vanilla effect choices. Haste remains available in the picker. Tier bonuses apply automatically and do not use this budget.

## Tier bonuses

Bonuses are cumulative. They are fixed by the tier and cannot be picked in the GUI. The GUI shows them as read-only icons with tooltips.

| Tier | Bonuses |
|---|---|
| Allthemodium | Night Vision, Growth, Sapling Growth |
| Vibranium | Allthemodium bonuses, plus Aquaculture, Repair Aura, Fertility, Breeding, XP Boost, Mining Fatigue Relief |
| Unobtainium | Vibranium bonuses, plus Feeding, Hostile Weakening, Ore Luck, Pet Healing |

None of the bonuses are status effects on players. The beacon runs them directly:

- **Night Vision:** the vanilla effect, given to players in range.
- **Growth:** every 2 seconds, randomly samples blocks in each loaded chunk in range (within 10 blocks above and below the beacon) and random-ticks any crops or stems it hits. Higher tiers tick each hit crop more often.
- **Sapling Growth:** the same sampling, with a smaller sample count, for saplings.
- **Aquaculture:** while a player in range is fishing, each catch has a chance of an extra drop.
- **Repair Aura:** repairs one damaged item in the player's hotbar per pulse.
- **Fertility:** speeds up baby animals within range. It does not affect plants.
- **Feeding:** restores hunger for players in range.
- **Hostile Weakening:** applies weakness and slowness to hostile mobs in range.

Each bonus scales with the tier's amplifier cap where it applies.

Upgrades are checked every 80 ticks, the same as vanilla beacon effects. Vanilla beacons are unchanged.

## Configuration

`config/enhancedbeacons-common.toml` is created on first launch. You can change:

- Base block IDs for each tier (`tierN.baseBlock`)
- Range multipliers (`tierN.rangeMultiplier`)
- Max amplifier per tier (`tierN.maxAmplifier`, 0 = I, 1 = II, 2 = III, 3 = IV)

If a config file was created by an older version, remove it so the new keys are written.

## Building

Requires JDK 21.

```
gradlew build
```

The jar is written to `build/libs/`.

## Compatibility

Built for NeoForge 21.1.235 and Minecraft 1.21.1. Block IDs were checked against Allthemodium 3.0.1 from All the Mods 10 8.0. Not yet tested in-game.
