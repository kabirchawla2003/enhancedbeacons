# Enhanced Beacons player guide

For All the Mods 10 8.x on Minecraft 1.21.1 with NeoForge.

[Download on CurseForge](https://www.curseforge.com/minecraft/mc-mods/enhanced-beacons-atm-10) · [GitHub releases](https://github.com/kabirchawla2003/enhancedbeacons/releases/latest) · [Report an issue](https://github.com/kabirchawla2003/enhancedbeacons/issues)

## Install

1. Open your ATM10 instance and download the Enhanced Beacons JAR for Minecraft 1.21.1.
2. Put the JAR in the instance's `mods` folder and launch the game.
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

## Activate a beacon

1. Place the beacon outside The Other.
2. Build a complete four-layer pyramid beneath it using the matching Allthemodium, Vibranium or Unobtainium blocks.
3. Open the beacon GUI to see the completed layers and choose primary and secondary effects.
4. Split the four available effect levels between the two selections. Clear a row to put all available levels into the other effect, subject to the tier cap.

The automatic bonuses appear as icons in the GUI and stack as you upgrade. Hover over an icon to see its name.

![Three beacon tiers](screenshots/tiers.png)

![Beacon GUI](screenshots/gui.png)

## Beams and achievements

Each active beacon has its own beam color and particles: gold for Allthemodium, green for Vibranium, and purple with a halo for Unobtainium. Beams only pulse while the pyramid is complete.

Achievements are in the advancements screen under Enhanced Beacons:

- **Enhanced Beacons:** activate any enhanced beacon.
- **Allthemodium Awakened:** activate an Allthemodium Beacon.
- **Vibrant Vigil:** activate a Vibranium Beacon.
- **Beyond the Unobtainable:** activate an Unobtainium Beacon.

## If something looks wrong

- **No beam or bonuses:** Check that all four layers use the matching block and that you are outside The Other.
- **Recipe missing:** Check that the relevant ATM10 dependencies are installed. Vibranium uses AllTheTweaks and Unobtainium uses AllTheCompressed.
- **Multiplayer mismatch:** Check that the server and clients use the same mod version.
- **A bonus or effect is missing from the GUI:** Check `config/enhancedbeacons-common.toml`. Each bonus can be turned off under `[bonuses]`, and the GUI effect list is under `[effects]`.
- **Performance concerns:** Growth effects sample nearby crops and saplings. The highest tier has the largest range. The range multipliers can be adjusted in `config/enhancedbeacons-common.toml` and take effect after restarting.

When reporting a problem, include the Minecraft, NeoForge, ATM10 and Enhanced Beacons versions, plus a relevant log or screenshot if available.
