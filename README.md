<div align="center">

# Enhanced Beacons

**Regular beacons went to the gym. Now they're buff. 💪**

**v2.0.0 — The Starry Update**

Four beacon tiers for All the Mods 10. Grow crops, protect pets, speed up machines and take personal bonuses across dimensions.

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A)
![NeoForge](https://img.shields.io/badge/NeoForge-21.1.235-F16436)
![License](https://img.shields.io/badge/License-Apache%202.0-blue)

[**Download on CurseForge**](https://www.curseforge.com/minecraft/mc-mods/enhanced-beacons-atm-10) · [Latest GitHub release](https://github.com/kabirchawla2003/enhancedbeacons/releases/latest) · [Report a bug](https://github.com/kabirchawla2003/enhancedbeacons/issues)

![The first three beacon tiers](docs/screenshots/tiers.png)

</div>

**Minecraft 1.21.1 · NeoForge · ATM10 8.x**

[What's new](CHANGELOG.md) | [Recipes and player guide](docs/PLAYER_GUIDE.md) | [Configuration](#configuration)

## Start here

Already have an Unobtainium Beacon? Craft it with **one ATM Star**, then place the Starry Beacon on **one ATM Star Block**. Open **Overview** and choose **Bind Soul** to carry personal bonuses with you. Open **Potion Effects** to fill five slots, or pick a Domain to tune individual bonuses.

For a new game, start with Allthemodium and upgrade one tier at a time. Vanilla beacons still work as usual. Enhanced beacons cannot be placed in The Other.

| Tier | Activation base | Default range | Powers |
|---|---|---:|---|
| 1. Allthemodium | Allthemodium Block pyramid | 100 blocks | Up to II |
| 2. Vibranium | Vibranium Block pyramid | 150 blocks | Up to III |
| 3. Unobtainium | Unobtainium Block pyramid | 250 blocks | Up to IV |
| 4. Starry | One ATM Star Block | 750 blocks | Five slots, each up to VIII |

For Tiers 1–3, build four solid layers, 9×9 at the bottom through 3×3 at the top. Split four levels between two different powers within the tier cap. A Tier 3 beacon can run Haste IV alone or Haste II and Speed II together.

## Six Domains

Each tier inherits the previous bonuses. Open a Domain to toggle an ability, or hover over its name for details. Changes save immediately for that beacon. Tier 4 also lets you adjust supported bonus strengths from 1 to 8. An unavailable control can indicate a server setting or missing integration.

| Domain | Available before Tier 4 | Starry additions |
|---|---|---|
| Industry | Ore Luck, Fatigue Relief | Wireless Power for supported machines |
| Vitality | Crop Growth, Sapling Growth, Fertility, Breeding, Feeding, **Pet Healing** | Sustenance keeps you fed with room for dessert |
| Preservation | Hotbar repair | Inventory-wide Restoration, Pet Immunity, Second Life, Soul Preservation |
| Environment | Night Vision, Hostile Weakening, Aquaculture | Decontamination clears Mekanism radiation |
| Logistics | — | Inventory Charging and extra ore and mob drops |
| Time | XP Boost | Accelerated machines and hives, faster Relic leveling |

### What follows you?

**Soul Binding** lets multiple players share a Starry Beacon. Each player can bind to one beacon. Your personal benefits, including selected potion effects, inventory charging and repairs, follow you across dimensions even when the beacon chunk unloads. Machine acceleration, crop growth and radiation cleanup stay at the base. Removing the ATM Star Block suspends the link. Breaking the beacon ends it.

**Second Life** saves you from a lethal hit, restores full health and protects you for ten seconds. Check the five-minute cooldown in Overview. **Soul Preservation** covers actual deaths, keeping inventory, armor, offhand equipment, Curios and XP. It includes handling for Corail Tombstone. Both abilities require a binding and can be switched off separately.

### Beams and advancements

The first three tiers pulse gold, green and violet. The Starry Beacon keeps the classic core behind peach glass. Look for the glint around the edge and the three beams converging into a five-point starburst every six seconds.

Activate each tier to progress through the Enhanced Beacons advancement tree. Two hidden challenges involve pet settings. Your wolf would prefer you skip those.

## Install or upgrade

1. Download the matching JAR from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/enhanced-beacons-atm-10) or [GitHub Releases](https://github.com/kabirchawla2003/enhancedbeacons/releases).
2. Close Minecraft and stop the server. Replace the previous Enhanced Beacons JAR in the instance's `mods` directory. Keep one version installed.
3. Use the same version on the server and every client. Launch the pack and review the config if you have custom settings.

## Configuration

Edit `config/enhancedbeacons-common.toml` and restart. Keep your existing overrides when upgrading.

| Setting | Purpose |
|---|---|
| `tierN.baseBlock`, `tierN.rangeMultiplier`, `tierN.maxAmplifier` | Replace N with the tier number. Range uses a 50-block base. The Starry picker has its own level VIII cap. |
| `effects.guiEffects` | Up to six valid choices for the first three tiers |
| `effects.chosenBlacklist`, `effects.hideHarmfulEffects` | Filter the Starry picker. Instant effects are always excluded. |
| `bonuses.<id>` | Enable or disable inherited passives globally |
| `tier4.fastTickWhitelist`, `fastTick`, `machineEnergy` | Shared list for acceleration and wireless power. Defaults include Mekanism, Powah, Productive Bees and Modular Bees. |
| `tier4.energyPerTick`, `repairPerTick` | Defaults of 32,000,000 FE/t and 20 durability/t |
| `tier4.dropMultiplier`, `relicLeveling`, `relicLevelingMultiplier` | Ore, mob and equipped Relic bonuses |
| `tier4.petImmortality`, `petVoidDamageIgnored`, `hungerLock`, `radiationRemoval` | Pet Immunity, Sustenance and Decontamination |

Growth samples crops and saplings within ten blocks vertically. On busy servers, reduce range or narrow the machine allowlist to limit work per tick.

## Building

Use JDK 21. The current [Gradle build](build.gradle) looks for Mekanism, Relics and Curios in a local ATM10 8.0 installation. Point those compile-only paths at your installation before building.

```sh
./gradlew build
```

The mod JAR is written to `build/libs/enhancedbeacons-2.0.0.jar`.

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
