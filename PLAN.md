# Enhanced Beacons

Status: **Tiers 1 to 3 implemented and in-game tested. ATM Star Beacon (tier 4) in progress: features 1 to 5 done and in-game tested.**

## Goal

Crafted, placeable enhanced beacons for ATM10. Each beacon is a separate block with its own matching pyramid, expanded range, higher effect cap, and automatic cumulative tier bonuses. Vanilla beacons remain unchanged.

## Existing tiers (done)

| Tier | Beacon | Required pyramid | Range | Primary/secondary max |
|---|---|---|---:|---:|
| 1 | Allthemodium | `allthemodium:allthemodium_block` | 2x | II |
| 2 | Vibranium | `allthemodium:vibranium_block` | 3x | III |
| 3 | Unobtainium | `allthemodium:unobtainium_block` | 5x | IV |

Automatic bonuses are cumulative and run directly. Night Vision and Aquaculture start at tier 1. Repair Aura and Fertility start at tier 2. Feeding, Hostile Weakening, and Ore Luck start at tier 3. Each bonus can be turned off in `[bonuses]`.

Config changes need a restart. Upgrading users must delete the old config to get new keys.

---

## Tier 4: ATM Star Beacon

### Design

- **Block:** `enhancedbeacons:enhanced_atm_star_beacon`. Placeholder model for now (reuses the Unobtainium glass). The final 3D design is deferred.
- **Crafting:** shapeless, Unobtainium Beacon + `allthemodium:atm_star`.
- **Pyramid base:** one `allthetweaks:atm_star_block` under the beacon. Only the single block is needed, not a full pyramid. The existing four-layer structure is not used for this tier.
- **Range:** 750 blocks. This equals 3x the Unobtainium range (250 × 3) and 15x the vanilla range (50 × 15). One config value covers both.
- **Tier bonuses:** every tier 1 to 3 passive bonus, plus the new features below.
- **Achievement:** deferred until the block is finalised.

### Features

Status key: `[ ]` not started, `[~]` in progress, `[x]` done and built.

- [x] **1. Block skeleton (placeholder).** Built and tested in game. Block, item, registry, placeholder model and loot table, shapeless recipe (Unobtainium Beacon + ATM Star), base-block, range and amplifier config, and tier switch cases. Tier 4 activates from the single `allthetweaks:atm_star_block` directly below the beacon.
- [x] **2. Passive strength per bonus.** Each Unobtainium passive gets its own strength, for example Fertility from 1 to 8. Default is 4. Shown in a two-column grid in the tier 4 GUI. Built and tested in game.
- [x] **3. Energy transfer.** Fills every FE item in the inventory of players in range, at 16x Powah's highest transfer rate (`nitro` = 2,000,000 FE/t, so 32,000,000 FE/t). Config value is editable. Built and tested in game. Fills every FE item in the inventory of players in range, at 16x Powah's highest transfer rate (`nitro` = 2,000,000 FE/t, so 32,000,000 FE/t). Config value is editable.
- [x] **4. Pet immortality.** Tamed animals of players in range of an active tier 4 beacon take no damage. Void damage is ignored, as agreed. Built and tested in game. Pet Healing was removed at the user's request.
- [x] **5. Hunger lock.** Food level does not drop for players in range. Exhaustion is reset every 10 ticks. Food is capped at 18 so every food is still edible, and saturation is held at max while in range. Toggle: `tier4.hungerLock`. Built and tested in game. Saturation does not heal health in range; accepted as is.
- [x] **6. Very fast inventory repair.** Repairs damaged items across the whole inventory of players in range, at `tier4.repairPerTick` durability per tick (default 20). Replaces the hotbar Repair Aura for tier 4 only. Built and tested in game.
- [x] **7. Drop multiplier.** Extra mob drops and extra ore drops for players in range. Uses the existing ore pattern, with a configurable multiplier (`tier4.dropMultiplier`, default 2.0). Built and tested in game.
- [~] **8. Relics and Artifacts 2x leveling.** Relics done and tested in game: equipped Curios relics get 2x XP for players in range (`tier4.relicLeveling`, `tier4.relicLevelingMultiplier`). Artifacts still open: no leveling code was found in the installed Artifacts jars, so the items it should cover are unconfirmed. Doubles XP gained by Relics and Artifacts items for players in range. Needs the setter or cancel-and-regrant check first. Artifacts has no leveling code in my first scan, so I'll confirm which mod's items it applies to.
- [x] **9. Zero-XP anvils and enchanting.** Removed. Apothic Enchanting charges anvil XP through its own mixin, which NeoForge's cost event cannot reach, and enchanting XP could not be stopped from this mod either.
- [x] **10. Radiation removal.** Clears Mekanism radiation sources within range every 5 ticks, through `RadiationManager.removeRadiationSource`. Toggle: `tier4.radiationRemoval`. Only runs when Mekanism is loaded. Tested in game.
- [x] **11. Five chosen effects up to level 8.** Picked in the GUI from a searchable list of every registered mob effect. Level 1 to 8 per effect. Instant effects are skipped. A blacklist in config hides harmful effects. Tier 4 GUI layout and picker layout fixed and tested in game.
- [~] **12. Fast ticking (3x) for whitelisted machines and bees.** Built, waiting for in-game test. Block entities in range whose mod is in `tier4.fastTickWhitelist` get two extra ticks per game tick. Default whitelist: `mekanism`, `powah`, `productivebees`, `modularbees`. Toggle: `tier4.fastTick`. Unlisted mods are untouched. Bees in ModularBees are entities, not block entities, so they are not covered yet.
- [ ] **13. Docs and achievement.** Lang strings, README, player guide, and an advancement for the new tier.

### Config (planned keys)

- `tier4.baseBlock` = `allthetweaks:atm_star_block`
- `tier4.rangeMultiplier` = 15.0 (of the vanilla range of 50, giving 750)
- `tier4.maxAmplifier` = 3
- `tier4.energyPerTick` = 32000000
- `tier4.repairPerTick` (set when feature 6 is built)
- `tier4.dropMultiplier` (set when feature 7 is built)
- `tier4.blacklist` (effect IDs hidden from the picker; set when feature 11 is built)
- `tier4.fastTick.whitelist` (block entity and entity IDs; set when feature 12 is built)

### Open questions

- Feature 8: which mod's items level up at 2x? Relics has `RelicExperienceChangeEvent`, which I confirmed is cancellable but could not confirm has a setter. Artifacts showed no leveling code.

---

## GUI and selected effects

The separate GUI keeps the primary and secondary vanilla beacon effect pickers, including Haste. They share a four-level budget and obey each tier's configured maximum. Fixed tier bonuses are shown as read-only icons with hover names.

The tier 4 GUI will add a strength slider per passive bonus (feature 2) and a picker for the five chosen effects (feature 11).

## Build and check

Build with JDK 21 and `gradlew.bat build`. Copy the jar into `mods` after the game is closed. Check the GUI, passive effects, and the new tier in ATM10. Confirm the log has no Enhanced Beacons errors.


Feature 11 done: five effect slots on the tier 4 GUI (Effects button opens a searchable picker). Levels 1 to 8 per slot. Config: effects.chosenBlacklist (IDs never offered), effects.hideHarmfulEffects (default true hides every harmful effect). Instant effects are always skipped.
