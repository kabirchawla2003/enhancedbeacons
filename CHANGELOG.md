# Enhanced Beacons changelog

## v2.0.0 — The Starry Update

Changes since [v1.0.0](https://github.com/kabirchawla2003/enhancedbeacons/releases/tag/v1.0.0) for Minecraft 1.21.1, NeoForge 21.1.235 and ATM10 8.x.

### Starry Beacon

- Craft an Unobtainium Beacon and an ATM Star together in any arrangement. Activate the result on one ATM Star Block. The default range is 750 blocks.
- Choose up to five effects independently at levels I–VIII. Search vanilla and modded effects, page through results and clear individual slots. Instant effects are excluded. Harmful effects are hidden by default.
- Bind your soul to one Starry Beacon at a time. Multiple players can share a beacon. Personal bonuses follow you across dimensions, through death and relogs, even when the source chunk unloads. The beacon saves its settings without forcing the chunk to stay loaded.
- Move or remove your binding from the overview. Removing the base suspends linked benefits. Breaking the beacon clears its links. Farms, machines and radiation cleanup remain local.

### Domains and controls

- All tiers now use the same menu layout with tier colors, status, hover descriptions and immediate saving. Toggle individual passives per beacon. Earlier tiers retain their primary and secondary powers, tier caps and shared four-level budget.
- Tier 4 adds individual level controls from 1 to 8 for adjustable passives. Fixed abilities use toggles. Server restrictions take precedence.
- **Industry** adds Wireless Power for allowlisted machines, including sided and unsided FE connections. Ore Luck and Fatigue Relief are grouped here.
- **Vitality** adds Sustenance, which maintains 18 hunger points and full saturation so players can still eat. Crop and sapling growth have independent controls. Fertility, Breeding, Feeding and **Pet Healing** remain available.
- **Preservation** upgrades hotbar repairs to inventory-wide Restoration, with a default budget of 20 durability per player per tick. Pet Immunity protects tamed companions, with a separate server option for void damage.
- **Second Life** restores full health and grants 10 seconds of protection with a five-minute cooldown. The overview shows the remaining time. Damage that bypasses invulnerability is excluded.
- **Soul Preservation** keeps inventory, armor, offhand, Curios and XP when a bound player dies. Retained stacks stay out of the normal grave drops. The integration uses Curios keep rules and skips Corail Tombstone's separate XP save for protected deaths.
- **Environment** adds Mekanism Decontamination for radiation sources and exposed players. Hostile Weakening now scales beyond level III. Night Vision and Aquaculture also live here.
- **Logistics** adds Inventory Charging and Extra Drops. The default energy budget is 32 million FE/t per player, shared across inventory items, and a separate 32 million FE/t per eligible machine. Player-mined ores and player mob kills yield double drops by default.
- **Time** adds 3× Acceleration for supported machines and hives in loaded chunks and 2× experience for equipped Relics by default. XP Boost remains available for mob kills.

### Visuals and advancements

- Added pulsing beams, dust spirals and expanding rings. Unobtainium has a purple halo and end-rod sparks. Updated the glass textures and their resource names.
- The Starry Beacon uses a vanilla core, obsidian base and peach glass with a traveling glint. Three colored beams orbit a white-gold core and converge every six seconds. Five-point particles spawn up to 4.5 blocks out and 24 blocks above the beacon.
- Added the Enhanced Beacons advancement tree, four tier milestones and two hidden pet challenges. Higher tiers grant earlier activation milestones too.
- Added jokes to passive tooltips while keeping the gameplay descriptions.

### Configuration and upgrading

- Added per-bonus switches, a configurable lower-tier effect list, Tier 4 effect exclusions and harmful-effect filtering, machine and hive allowlists, energy and repair budgets, drop and Relics multipliers, pet protection, hunger and radiation settings.
- Replace the old JAR on both clients and servers. Existing tier IDs and config keys are retained. Review the new settings in `config/enhancedbeacons-common.toml` after launch.
- Added the player guide, issue templates and support links. Updated build dependencies for ATM10 integrations and made the Unix Gradle wrapper executable.

## v1.0.0 — December 13, 2026

Initial release with Allthemodium, Vibranium and Unobtainium beacons, matching four-layer pyramids, configurable range and level caps, primary and secondary powers, and cumulative tier bonuses.
