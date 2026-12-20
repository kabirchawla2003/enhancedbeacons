# Enhanced Beacons player guide

For All the Mods 10 8.x on Minecraft 1.21.1 with NeoForge.

[Download on CurseForge](https://www.curseforge.com/minecraft/mc-mods/enhanced-beacons-atm-10) · [GitHub releases](https://github.com/kabirchawla2003/enhancedbeacons/releases/latest) · [Report an issue](https://github.com/kabirchawla2003/enhancedbeacons/issues)

## Install

1. Open your ATM10 instance and download the Enhanced Beacons JAR for Minecraft 1.21.1.
2. Replace any older Enhanced Beacons JAR with the new JAR in the instance's `mods` folder and launch the game.
3. For multiplayer, install the same version on the server and on each client.

## Craft the beacons

Each grid is shown from top to bottom. A dash denotes an empty slot.

### Allthemodium

| Glass | Allthemodium Block | Glass |
|---|---|---|
| Diamond Block | Beacon | Diamond Block |
| Glass | Diamond Block | Glass |

### Vibranium

| Empty | Vibranium Block | Empty |
|---|---|---|
| Nether Star Block | Allthemodium Beacon | Nether Star Block |
| Empty | Nether Star Block | Empty |

### Unobtainium

| Empty | Unobtainium Block | Empty |
|---|---|---|
| 2x Compressed Nether Star Block | Vibranium Beacon | 2x Compressed Nether Star Block |
| Empty | 2x Compressed Nether Star Block | Empty |

The higher-tier recipes use items from AllTheTweaks and AllTheCompressed in ATM10.

### Starry

Craft one Unobtainium Beacon with one ATM Star in any arrangement. Keep a separate ATM Star Block for the base.

## Activate a beacon

Place your beacon outside The Other. Tiers 1–3 require a four-layer pyramid of matching metal blocks. Use **Beacon Powers** to split four levels between primary and secondary powers, up to the tier cap.

For Tier 4, place the beacon directly on one ATM Star Block. Open **Potion Effects** to search, select up to five effects and cycle each level. Use **Overview** to bind or unbind your soul and check Second Life.

Across all four tiers, select a Domain to toggle passives. Hover over names for descriptions. Changes save immediately. See the [Domain table](../README.md#six-domains) for the full list.

![First three beacon tiers](screenshots/tiers.png)

## Advancements

Activate a beacon to unlock Enhanced Beacons and the corresponding milestones. Higher tiers grant earlier milestones too.

- Allthemodium Awakened
- Vibrant Vigil
- Beyond the Unobtainable
- Starry Bee(con)

<details>
<summary>Two hidden pet advancements</summary>

- **Heartless monster** — lower or disable Pet Healing.
- **Herobrine is afraid of you...** — disable Pet Immunity.

</details>

## If something looks wrong

- **No beam or bonuses:** Check the matching four layers for Tiers 1–3 or the single ATM Star Block for Tier 4.
- **Recipe missing:** Check that the relevant ATM10 dependencies are installed. Vibranium uses AllTheTweaks and Unobtainium uses AllTheCompressed.
- **Multiplayer mismatch:** Check that the server and clients use the same mod version.
- **A bonus or effect is missing from the GUI:** Check `config/enhancedbeacons-common.toml`. Check inherited passives under `[bonuses]`, Starry settings under `[tier4]` and picker filters under `[effects]`.
- **Performance concerns:** Growth effects sample nearby crops and saplings. The highest tier has the largest range. The range multipliers can be adjusted in `config/enhancedbeacons-common.toml` and take effect after restarting.

When reporting a problem, include the Minecraft, NeoForge, ATM10 and Enhanced Beacons versions, plus a relevant log or screenshot if available.
