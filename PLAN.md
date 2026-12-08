# Enhanced Beacons

Status: **implemented; build and in-game check pending.**

## Goal

Three crafted, placeable beacon tiers for ATM10. Each beacon is a separate block with its own matching four-layer pyramid, expanded range, higher effect cap, and automatic cumulative tier bonuses. Vanilla beacons remain unchanged.

## Beacon tiers

| Tier | Beacon | Required pyramid | Range | Primary/secondary max |
|---|---|---|---:|---:|
| 1 | Allthemodium | `allthemodium:allthemodium_block` | 2x | II |
| 2 | Vibranium | `allthemodium:vibranium_block` | 3x | III |
| 3 | Unobtainium | `allthemodium:unobtainium_block` | 5x | IV |

The pyramid must use only that tier's matching block. Iron, gold, diamond, emerald, and other ATM blocks do not count.

## Automatic tier bonuses

Bonuses are cumulative and cannot be picked or cleared in the GUI. The beacon runs them directly: player food, hotbar repair, and fishing bonuses affect eligible players in range; Fertility affects crops near the beacon; Hostile Weakening affects hostile mobs in range. Passive bonuses do not appear as status-effect icons on players.

| Tier | Automatic bonuses |
|---|---|
| Allthemodium | Night Vision, Aquaculture |
| Vibranium | Allthemodium bonuses, plus Repair Aura and Fertility |
| Unobtainium | Vibranium bonuses, plus Feeding and Hostile Weakening |

Aquaculture grants fishing luck while the player has a fishing hook cast. Repair Aura restores damaged hotbar items. Fertility periodically boosts nearby crops and stems. Feeding restores hunger over time. Hostile Weakening applies weakness and slowness to nearby hostile mobs. Passive strength and pulse rates increase with tier, subject to the configured amplifier caps where applicable.

## GUI and selected effects

The separate GUI keeps the primary and secondary vanilla beacon effect pickers, including Haste. They share a four-level budget and obey each tier's configured maximum. Fixed tier bonuses are shown as read-only icons with hover names. There is no bonus-effect picker.

## Crafting

Recipes are shaped and fit a 3x3 crafting grid:

- Allthemodium Beacon: glass, Allthemodium Block, Beacon, and Diamond Blocks.
- Vibranium Beacon: Allthemodium Beacon, Vibranium Block, and three Nether Star Blocks.
- Unobtainium Beacon: Vibranium Beacon, Unobtainium Block, and three Compressed Nether Star 2x Blocks.

## Configuration

The common config sets each tier's matching base block, range multiplier, and primary/secondary amplifier cap. There is no configurable bonus-effect list.

## Build and check

Build with JDK 21 and `gradlew.bat build`. Confirm the updated jar, then check the GUI layout and passive effects in ATM10. Verify that vanilla beacons are unchanged.
