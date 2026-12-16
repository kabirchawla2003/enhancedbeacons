<div align="center">

# Enhanced Beacons

**Regular beacons went to the gym. Now they're buff. 💪**

Three crafted beacon tiers for All the Mods 10 (ATM10), with custom beams, effect controls and cumulative perks.

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A)
![NeoForge](https://img.shields.io/badge/NeoForge-21.1.235-F16436)
![License](https://img.shields.io/badge/License-Apache%202.0-blue)

[**Download on CurseForge**](https://www.curseforge.com/minecraft/mc-mods/enhanced-beacons-atm-10) · [Latest GitHub release](https://github.com/kabirchawla2003/enhancedbeacons/releases/latest) · [Report a bug](https://github.com/kabirchawla2003/enhancedbeacons/issues)

![Enhanced beacon tiers](docs/screenshots/tiers.png)

</div>

**Minecraft 1.21.1 · NeoForge · ATM10 8.x**

[Installation](#-get-it) · [Beacon tiers](#-build-your-beacon) · [Player guide and recipes](docs/PLAYER_GUIDE.md) · [Configuration](#️-configuration)

## ✨ What's inside

- 🟨 **Three tiers:** Allthemodium, Vibranium, and Unobtainium beacons. Each one is crafted from ATM materials.
- 🧱 **Build the pyramid, get the power:** a 4-layer pyramid of the matching ATM block. Iron and gold? Nice try. 😅
- 🎛️ **Its own GUI:** pick a primary and secondary effect (Haste is in there too!) with a 4-level budget.
- 🎁 **Free perks:** tier bonuses come automatically, stack as you upgrade, and show up as icons with tooltips.
- 🔦 **Vanilla still friends:** normal beacon effects still work, and vanilla beacons are left alone.
- ✨ **Glowing beams:** each tier has its own beam color, a gentle pulse, and particles. Tier 3 adds a halo.
- 🏆 **Achievements:** unlock an advancement for each tier you activate, plus one for maxing out an Unobtainium Beacon.

![Placed Unobtainium beacon](docs/screenshots/placed.png)

![Enhanced beacon GUI](docs/screenshots/gui.png)

## 📦 Get it

1. Open your **All the Mods 10 8.x** instance (Minecraft 1.21.1, NeoForge).
2. Download Enhanced Beacons from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/enhanced-beacons-atm-10) or grab the JAR from [GitHub Releases](https://github.com/kabirchawla2003/enhancedbeacons/releases/latest).
3. Place the JAR in the instance's `mods` folder and launch the game. For multiplayer, install it on both the server and clients.

See the [player guide](docs/PLAYER_GUIDE.md) for recipes and setup.

## 🏗️ Build your beacon

Each enhanced beacon is a crafted block. Build a full 4-layer pyramid out of its matching base block, and it springs to life. If the pyramid is incomplete, the beacon just sits there looking pretty: no effects, no bonuses, no growth.

The GUI tells you how many layers are complete, so no guessing.

🚫 Enhanced beacons can't be placed in The Other (`allthemodium:the_other`). Sorry, The Other has its own rules.

| Beacon | Base block | Range | Max level |
|---|---|---|---|
| 🟨 Allthemodium Beacon (tier 1) | `allthemodium:allthemodium_block` | 2x | II |
| 🟩 Vibranium Beacon (tier 2) | `allthemodium:vibranium_block` | 3x | III |
| 🟪 Unobtainium Beacon (tier 3) | `allthemodium:unobtainium_block` | 5x | IV |

Each beacon gets 4 effect levels to split between its primary and secondary effects. Clear a row to dump all 4 levels into one effect. Tier bonuses don't count against this budget, so they're a free bonus. 🎉

## 🎁 Tier bonuses

Bonuses stack: each tier keeps everything from the tier below it. You can't pick them in the GUI. You just get them.

| Tier | Bonuses |
|---|---|
| 🟨 Allthemodium | Night Vision, Growth, Sapling Growth, Aquaculture |
| 🟩 Vibranium | Everything above, plus Repair Aura, Fertility, Breeding, XP Boost, Mining Fatigue Relief |
| 🟪 Unobtainium | Everything above, plus Feeding, Hostile Weakening, Ore Luck, Pet Healing |

None of these show up as status effects on you. The beacon handles them directly. Growth and Sapling Growth check 10 blocks up and down. Everything else uses the full height.

<details>
<summary><b>🔍 Bonus details (click to peek)</b></summary>

- **Night Vision:** the vanilla effect, hidden, given to players in range.
- **Growth:** randomly samples crops and stems in range and gives them extra random ticks. Each chunk is sampled every 4 seconds, and the work is spread across ticks to avoid lag spikes.
- **Sapling Growth:** the same sampling, for saplings.
- **Aquaculture:** while a player in range is fishing, each catch has a chance of an extra copy of the first drop.
- **Repair Aura:** repairs one damaged item in the player's hotbar per pulse.
- **Fertility:** speeds up baby animals in range. Plants are not affected.
- **Breeding:** shortens the breeding cooldown of animals in range.
- **XP Boost:** players in range get extra experience from kills.
- **Mining Fatigue Relief:** removes Mining Fatigue from players in range.
- **Feeding:** restores hunger for players in range.
- **Hostile Weakening:** applies weakness and slowness to hostile mobs in range. It also deals a small magic damage tick, which can't take a mob below 1 HP.
- **Ore Luck:** breaking an ore in range can give an extra drop.
- **Pet Healing:** heals tamed pets in range.

Bonus strength comes from the tier, not the GUI levels. Tier 1 uses level I, tier 2 uses level II, and tier 3 uses level III, capped by each tier's max level.

</details>

## 🎨 Beam effects

| Beacon | Beam color | Effect |
|---|---|---|
| 🟨 Allthemodium | Gold | Slow pulse, sparkling End Rod particles |
| 🟩 Vibranium | Green | Medium pulse, Happy Villager particles |
| 🟪 Unobtainium | Purple | Fast pulse, a swirling halo and Portal particles |

Beams only animate while the beacon is active (complete pyramid).

## 🏆 Achievements

| Advancement | How to earn it |
|---|---|
| Enhanced Beacons | Activate any enhanced beacon |
| Allthemodium Awakened | Activate an Allthemodium Beacon |
| Vibrant Vigil | Activate a Vibranium Beacon |
| Beyond the Unobtainable | Activate an Unobtainium Beacon |

Higher tiers also count the lower tiers you've already activated.

## ⚙️ Configuration

`config/enhancedbeacons-common.toml` appears on first launch. You can tweak:

- Base block IDs for each tier (`tierN.baseBlock`)
- Range multipliers (`tierN.rangeMultiplier`)
- Max level per tier (`tierN.maxAmplifier`, 0 = I, 1 = II, 2 = III, 3 = IV)

- GUI effects (`effects.guiEffects`): the mob effects you can pick in the beacon GUI, by ID (for example `minecraft:speed`). Up to six are used.
- Tier bonuses (`bonuses.<name>`): turn each automatic bonus on or off, for example `bonuses.pet_healing = false`. Every bonus is on by default.

Config changes need a restart. Upgrading from an older version? Delete the old config so the new keys get written.

⚠️ Tier 3 range makes crop and sapling growth more expensive on busy servers.

## 🛠️ Building

Requires JDK 21.

```
./gradlew build
```

The jar lands in `build/libs/`.

## 🧩 Compatibility

Built for NeoForge 21.1.235 and Minecraft 1.21.1. Block IDs were checked against Allthemodium 3.0.1 from All the Mods 10 8.0, and it's been tested in game in that pack.

## 📜 License

Free and open source under the [Apache License 2.0](LICENSE). Made by [kabirchawla2003](https://github.com/kabirchawla2003).

Feel free to change it and use it as you like! 🎉 Just please mention the original repo: [github.com/kabirchawla2003/enhancedbeacons](https://github.com/kabirchawla2003/enhancedbeacons). If you repost or repackage the mod, please keep the [NOTICE](NOTICE) file with it.

Not affiliated with Mojang, Microsoft, or the Allthemodium team.

## ⭐ Support the project

If you enjoy the mod, consider starring this repository. You can also [report issues or suggest features](https://github.com/kabirchawla2003/enhancedbeacons/issues).

### ☕ Support the author

Enhanced Beacons is free to download and use, and it always will be. If you'd like to say thanks, you can leave an optional one-time tip on Patreon. It goes straight to the author and is completely optional.

👉 [Tip on Patreon](https://www.patreon.com/Anonymous03/posts/tip-3-thanks-for-178247777)

Appreciate it, big thanks! 🙌
