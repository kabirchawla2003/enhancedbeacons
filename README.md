<div align="center">

# Enhanced Beacons

**Three crafted beacon tiers for All the Mods 10, with their own GUI, beam, and bonuses.**

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A)
![NeoForge](https://img.shields.io/badge/NeoForge-21.1.235-F16436)
![License](https://img.shields.io/badge/License-Apache%202.0-blue)

![Enhanced beacon tiers](docs/screenshots/tiers.png)

</div>

## ✨ Features

- 🟨 **Three tiers:** Allthemodium, Vibranium, and Unobtainium beacons, each crafted from ATM materials.
- 🧱 **Full pyramid required:** a 4-layer pyramid of the matching ATM block. Iron, gold, and other blocks don't count.
- 🎛️ **Separate GUI:** primary and secondary effect pickers, Haste included, with a 4-level budget.
- 🎁 **Tier bonuses:** fixed by tier, cumulative, and shown as read-only icons with tooltips.
- 🔦 **Vanilla still works:** vanilla beacon effects still apply, and vanilla beacons are unchanged.

![Placed Unobtainium beacon](docs/screenshots/placed.png)

![Enhanced beacon GUI](docs/screenshots/gui.png)

## 📦 Installation

1. Install NeoForge 21.1.235 for Minecraft 1.21.1, or use **All the Mods 10 8.x**.
2. Download `enhancedbeacons-<version>.jar` from the Releases page.
3. Drop it into your `mods` folder and launch the game.

## 🏗️ How it works

Each enhanced beacon is a crafted block. It needs a full pyramid (4 layers) made only of its matching base block. If the pyramid is incomplete, the beacon does nothing: no effects, no bonuses, and no growth. The GUI shows how many layers are complete.

Enhanced beacons cannot be placed in The Other (`allthemodium:the_other`).

| Beacon | Base block | Default range | Default max level |
|---|---|---|---|
| Allthemodium Beacon (tier 1) | `allthemodium:allthemodium_block` | 2x | II |
| Vibranium Beacon (tier 2) | `allthemodium:vibranium_block` | 3x | III |
| Unobtainium Beacon (tier 3) | `allthemodium:unobtainium_block` | 5x | IV |

Each beacon has a budget of 4 effect levels split across the primary and secondary vanilla effect choices. Clear either row to put all 4 levels into one effect. Tier bonuses do not use this budget.

## 🎁 Tier bonuses

Bonuses are cumulative: each tier includes the bonuses of the tier below it. They are fixed by tier and can't be picked in the GUI.

| Tier | Bonuses |
|---|---|
| Allthemodium | Night Vision, Growth, Sapling Growth, Aquaculture |
| Vibranium | Allthemodium bonuses, plus Repair Aura, Fertility, Breeding, XP Boost, Mining Fatigue Relief |
| Unobtainium | Vibranium bonuses, plus Feeding, Hostile Weakening, Ore Luck, Pet Healing |

None of the bonuses are status effects on players. The beacon runs them directly. Block checks (Growth and Sapling Growth) reach 10 blocks above and below the beacon. Everything else uses the full height.

<details>
<summary><b>Bonus details</b></summary>

- **Night Vision:** the vanilla effect, hidden, given to players in range.
- **Growth:** randomly samples crops and stems in range and gives them extra random ticks. Each chunk is sampled every 4 seconds, and the work is spread across ticks to avoid lag spikes.
- **Sapling Growth:** the same sampling for saplings.
- **Aquaculture:** while a player in range is fishing, each catch has a chance of an extra copy of the first drop.
- **Repair Aura:** repairs one damaged item in the player's hotbar per pulse.
- **Fertility:** speeds up baby animals in range. It does not affect plants.
- **Breeding:** shortens the breeding cooldown of animals in range.
- **XP Boost:** players in range get extra experience from kills.
- **Mining Fatigue Relief:** removes Mining Fatigue from players in range.
- **Feeding:** restores hunger for players in range.
- **Hostile Weakening:** applies weakness and slowness to hostile mobs in range. It also deals a small magic damage tick, which cannot take a mob below 1 HP.
- **Ore Luck:** breaking an ore in range can give an extra drop.
- **Pet Healing:** heals tamed pets in range.

Bonus strength comes from the tier, not the GUI levels. Tier 1 uses level I, tier 2 uses level II, and tier 3 uses level III, capped by each tier's max level.

</details>

## ⚙️ Configuration

`config/enhancedbeacons-common.toml` is created on first launch. You can change:

- Base block IDs for each tier (`tierN.baseBlock`)
- Range multipliers (`tierN.rangeMultiplier`)
- Max amplifier per tier (`tierN.maxAmplifier`, 0 = I, 1 = II, 2 = III, 3 = IV)

Config changes need a game restart. If you upgrade from an older version, delete the old config file so the new keys are written.

Higher tier 3 ranges make crop and sapling growth more expensive on busy servers.

## 🛠️ Building

Requires JDK 21.

```
gradlew build
```

The jar is written to `build/libs/`.

## 🧩 Compatibility

Built for NeoForge 21.1.235 and Minecraft 1.21.1. Block IDs were checked against Allthemodium 3.0.1 from All the Mods 10 8.0, and the mod has been tested in game in that pack.

## 📜 License

Licensed under the [Apache License 2.0](LICENSE). See [NOTICE](NOTICE) for attribution.

Copyright 2026 [kabirchawla2003](https://github.com/kabirchawla2003). If you redistribute this mod, keep the attribution notices in [NOTICE](NOTICE) in your documentation or credits.

Enhanced Beacons is not affiliated with Mojang, Microsoft, or the Allthemodium authors.
