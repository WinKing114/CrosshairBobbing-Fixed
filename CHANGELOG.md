# Changelog

All notable changes to **CrosshairBobbing Fixed** are listed here, newest first. Each entry says what changed for you in game; the engineering record lives in [docs/CHANGELOG-TECHNICAL.md](docs/CHANGELOG-TECHNICAL.md).

## [1.12.0] - 2026-12-24

- **More loader options** — Adds standalone single-version packages for Quilt / Fabric across 1.16.2–1.20.2 and for NeoForge on 1.20.1 and 1.20.2, alongside the universal Forge + Fabric JAR.
- **Fabric startup** — Fixes a startup failure when the mod JAR archive is already mounted by newer Fabric Loader versions.
- **Dedicated servers** — Marks the mod and its hooks as client-only so leaving the JAR in a server's `mods/` folder no longer crashes startup.
- **Fresh profiles and edge cases** — Creates the `config/` directory automatically on first save, guards against transient empty player states during world transitions, and safely disables TaCZ camera integration if a version mismatch occurs.

## [1.11.1] - 2026-12-06

- **Switching items** — Uses a short, configurable crosshair animation with reduced sideways drift and a cap on screen movement. Nearby glass uses the scene's visual depth.
- **Normal melee hits** — Return to center sooner and avoid repeating the same swing animation. Enchanted normal hits use the normal animation and falling critical hits retain the spin.
- **Rendering** — Skips depth checks and transforms when they cannot affect the crosshair.

Minecraft 1.20.1 on Forge and Fabric was tested with an earlier build of the melee changes. The final build includes the revised item-switch animation and all 12 platform cores. Other versions and combat mod combinations remain pending.

## [1.11.0] - 2026-11-28

The crosshair reuses its drawing buffers instead of building new ones every frame, and attack animations now run on a frame-rate-independent clock.

### Changed

- **Frame rate**: attack and critical-hit animations follow real elapsed frame time, so the same swing plays the same at any frame rate.
- **Less work per frame**: the transform reuses its buffers instead of building new ones on every frame, so the mod does less work on busy frames.
- **Config**: your existing `config/xbob.json` keys keep working, and the in-game config screen is unchanged.

### Fixed

- **Clock changes**: a system clock adjustment, such as a time sync or waking the PC, can no longer stretch or skip an attack animation.
- **Attacks**: the mod used to re-register its attack handler on every hit, so long sessions piled up duplicate copies; it now registers once.

## Documentation update - 2026-11-11

Documentation only: installation notes, a separate testing page and clearer support limits, with no mod files changed.

## [1.10.1] - 2026-11-11

First release of this unofficial fix branch, based on upstream 1.10: the game no longer crashes at startup, and the crosshair and its attack indicator move together again.

### Fixed

- **Startup**: the mod no longer crashes when the loader is misdetected or core injection fails; it skips and logs the reason.
- **Attack indicator**: the vanilla crosshair and its own attack indicator now bob and rotate together, while health bars, the hotbar and third-party HUD elements keep their place.
- **Config**: a corrupted or mistyped `config/xbob.json` falls back to defaults and is rewritten, instead of the mod disabling itself.
- **CameraOverhaul**: a version mismatch no longer crashes the game; the integration is skipped.
- **Unsupported versions**: a Minecraft version outside the supported range shows a clear error instead of loading the wrong core.
- **Window title**: the mod no longer appends debug text to the window title.
