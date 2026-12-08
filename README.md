# Enhanced Beacons

A NeoForge 1.21.1 mod for All the Mods 10 (ATM10) that unlocks beacon upgrades using Allthemodium materials.

## How it works

Each enhanced beacon is a crafted block. It needs a full pyramid (4 layers) made only of its matching base block:

| Beacon | Base block | Default range | Default max level |
|---|---|---|---|
| Allthemodium Beacon (tier 1) | `allthemodium:allthemodium_block` | 2x | II |
| Vibranium Beacon (tier 2) | `allthemodium:vibranium_block` | 3x | III |
| Unobtainium Beacon (tier 3) | `allthemodium:unobtainium_block` | 5x | IV |

Each beacon has a budget of 4 effect levels split across the primary and secondary vanilla effect choices. Fixed tier bonuses apply automatically and do not use this budget. Haste remains available in the primary/secondary picker.

| Tier | Automatic bonuses |
|---|---|
| Allthemodium | Night Vision, Aquaculture |
| Vibranium | Allthemodium bonuses, plus Repair Aura and Fertility |
| Unobtainium | Vibranium bonuses, plus Feeding and Hostile Weakening |

Bonuses are run directly by the beacon rather than applied as passive status effects to the player. Aquaculture grants fishing luck to players with a hook cast. Repair Aura repairs one damaged hotbar item per pulse; Feeding restores hunger for players in range. Fertility periodically boosts crops near the beacon, and Hostile Weakening affects hostile mobs in its range. The GUI shows read-only bonus icons with tooltips.

Upgrades are checked every 80 ticks, the same as vanilla beacon effects.

Haste is available as a regular beacon effect. The extra-effect list includes five QoL options:

- **Fertility:** periodically boosts nearby crops and stems.
- **Feeding:** restores hunger over time.
- **Hostile Weakening:** weakens and slows hostile mobs near affected players.
- **Repair Aura:** repairs one damaged item in the player's hotbar per pulse.
- **Aquaculture:** improves fishing luck while a fishing hook is cast.

Their strength or pulse rate scales with the selected effect level and the tier's amplifier cap. Vanilla beacons are unchanged.

## Configuration

`config/enhancedbeacons-common.toml` is created on first launch. You can change:

- Base block IDs for each tier (`tierN.baseBlock`)
- Range multipliers (`tierN.rangeMultiplier`)
- Max amplifier per tier (`tierN.maxAmplifier`, 0 = I, 1 = II, 2 = III, 3 = IV)
If a config file was created by an older version, remove the obsolete `extraEffectOptions` entry; bonus effects are fixed by tier now.

## Building

Requires JDK 21.

```
gradlew build
```

The jar is written to `build/libs/`.

## Compatibility

Built for NeoForge 21.1.235 and Minecraft 1.21.1. Block IDs were checked against Allthemodium 3.0.1 from All the Mods 10 8.0. Not yet tested in-game.
