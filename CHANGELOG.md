# Changelog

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