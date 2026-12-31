# Changelog

## [0.2.4] - 2026-12-31

### Changed
- Blade Thrust: dropped the invulnerability-frame bypass that was added to the first thrust in 0.2.3. Activating the skill consumes the left click before it reaches vanilla combat, so no ordinary attack precedes the thrust. The follow-up thrust keeps its bypass, since the target is still invulnerable from the first thrust when it lands.

## [0.2.3] - 2026-12-31

### Fixed
- Aerial Slash: hover now properly ends and deactivates the skill on both sides. Previously the hover timer reached zero before deactivation was requested, so the skill was never cleaned up: the air movement factor stayed at the hover value permanently and no deactivation was synchronized.
- Horizon Cut: the recovery phase no longer restarts itself forever when the target dies, disappears, or leaves reach while recovering. Previously this could leave the skill permanently active and unusable.
- Horizon Cut: being struck now properly deactivates the skill on the client as well as the server, so the animation stops and the dual-wield follow-up slash can no longer go through while immobilized. This also removes the repeated "still active after onDeactivated" error log and the extra server-side attack lockout tick.

### Changed
- Minor cleanup: Aerial Slash tooltip keys derive from the skill's translation key, magic device detection uses a constant-first comparison, Blade Thrust shares one null-safe locked-target lookup, and the skill orb model registration uses the generated mod id.


## [0.2.2] - 2026-12-18

### Fixed
- Removed the stale `MixinConfigs` manifest attribute. The jar declared `mixins.moreswordarts.json` which does not exist; MixinBooter 12+ treats a declared-but-missing config as fatal and refused to launch the game. The mod never shipped mixin functionality, so this changes nothing at runtime.


## [0.2.1] - 2026-12-11

### Changed
- Blade Thrust base exhaustion changed from 3 to 6.
- Horizon Cut base exhaustion changed from 3 to 12.

## [0.2.0] - 2026-12-11

### Added
- New skill: Horizon Cut, an enhanced ordinary attack with a brief wind-up and recovery. Lock on to a target within melee reach and double-click left-click to activate.
- Single sword deals 100% of attack damage per level in one slash. Dual wield splits it into two quick slashes of 50% per level each, with the second following half a second later.
- Being struck during the execution interrupts the skill and locks the player out of attacking for about 2.5 seconds via DSS's own attack cooldown, while movement is suppressed on the server for the same duration.
- Matching skill orb, 16x16 icons, Chinese and English localization, and a configurable `horizen_cut` config category.

## [0.1.9] - 2026-12-11

### Fixed
- The dual-wield follow-up thrust now recalculates its heading toward the target's current position instead of continuing along the first thrust's original direction, which could carry the player past the target and make the second thrust miss.

## [0.1.8] - 2026-12-11

### Fixed
- Aerial Slash beams no longer vanish from the client's view immediately after being fired while still dealing damage. The range and origin were saved to NBT but never sent in the entity spawn packet, so the client read them as zero and culled the beam on its first tick. These values are now synchronized through `IEntityAdditionalSpawnData`.

## [0.1.7] - 2026-12-11

### Changed
- Aerial Slash beams now have a defined range instead of travelling until they hit something. A normal beam reaches 6 blocks and a magic device beam reaches 12 blocks, both measured from the caster.
- New config options `beamRange` and `magicBeamRange` in the `aerial_slash` category to tune both ranges.
- The skill information line now lists the beam range and the magic device range.

### Fixed
- A sword beam could outlive its intended range and keep travelling far past the caster. Its lifetime is now derived from its range, so a beam always disappears once it has covered its range.

## [0.1.6] - 2026-12-11

### Fixed
- Blade Thrust no longer turns the view away from the target. The facing angle was derived from the reversed vector, which pointed the player 180 degrees off.
- The dual wield follow-up thrust now lands reliably: its hit is checked every tick while the follow-up runs instead of once after the wind-up, by which point the target had already been left behind.

### Changed
- Blade Thrust now opens with a short wind-up (5 ticks by default) that lowers the blade into the striking pose, mirroring the base mod's spin attack charge. The dual wield follow-up has its own wind-up as well.
- Thrust speed is now split into a fixed base value and a movement speed contribution: the base thrust is faster, while the bonus granted by movement speed is smaller than before. Movement speed still makes the thrust faster.
- Blade Thrust plays the base mod's sword swing sound on activation and its sword hit sound on impact.
- Skill icons were redrawn from the original game art: a golden blade edge pointing into an orange fan with a dark red core.
- Skill descriptions now use formal wording (preparation and recovery) instead of informal terms, and the information lines were split for readability.

### Changed
- `blade_thrust` config keys renamed: `thrustSpeedMultiplier` to `thrustBaseSpeed`, `secondThrustDelay` to `secondWindupTicks`, `singleRecovery` to `singleRecoveryTicks`, `dualRecovery` to `dualRecoveryTicks`. New keys: `thrustSpeedFromMoveSpeed`, `secondThrustSpeedRatio`, `windupTicks`, `secondDashTicks`.

## [0.1.5] - 2026-12-10

### Added
- New skill: Blade Thrust (Sword Thrust). Lock on to a target, hold right-click, then press left-click to charge at it, passing through before stopping. Damage scales with level and movement speed, including the excess-speed flat bonus. Dual wielding adds a shorter second thrust with its own multiplier and slightly longer recovery.
- Matching skill orb, 16x16 skill/item icons, Chinese and English localization, and a configurable `blade_thrust` config category.

### Fixed
- Numeric placeholders in the skill info lines now use `%s`, which is the only numeric form supported by Minecraft 1.12 translation components. Previously the Aerial Slash damage line rendered as a raw translation key.

## [0.1.4] - 2026-12-07

### Fixed
- Register the skill's default tooltip so Aerial Slash shows its description in the Dynamic Sword Skills manual (P key) and on the skill orb, matching the behaviour of the base mod's skills.
- Skill copies no longer inherit runtime state, so a freshly created instance can never report itself as already active.
- Resolve the beam's owner without an unguarded cast, avoiding a crash if the thrower is not a player.

### Changed
- Extract the shared beam damage calculation and drop the unused yaw offset parameter.
- Share a single namespace check between the skill orb's creative entries and its model registration.

## [0.1.3] - 2026-12-05

### Fixed
- Aerial Slash beams now retain damage, magic status, and lifespan across chunk save/load.
- Guard against a missing skill capability when applying the attack cooldown after an aerial slash.

### Changed
- Use a leaner vertex format for the beam renderer (no lighting data is used).
- Use the generated mod id tag for config registration and synchronization.

## [1.0.0] - 2023-09-15

### Added
- This is a default template changelog that follows the [KeepAChangelog Convention](https://keepachangelog.com/en/1.1.0/)
