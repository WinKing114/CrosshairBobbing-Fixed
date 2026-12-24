# CrosshairBobbing Fixed

<img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/forge_64h.png" alt="Forge" height="44"> <img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/fabric_64h.png" alt="Fabric" height="44"> <a href="https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/available/curseforge_64h.png" alt="Files on CurseForge" height="44"></a>

[简体中文](README.zh-CN.md)

With View Bobbing on, your crosshair follows the camera as you walk. Draw a bow and it flattens. Land a critical hit and it spins.

## In game

- Normal melee hits give a short swing. The crosshair attack indicator follows the animation on the Forge 1.20 family.
- Switching hotbar slots gives the crosshair a small nudge. You can tune the motion, including how far it travels.
- Toggle individual animations in `config/xbob.json`, including crouching, eating and charging a crossbow.

## Screenshots

| Melee swing with attack indicator | Sneaking tilt |
| --- | --- |
| ![Forge 1.20.1 melee swing and attack indicator](docs/screenshots/01_forge_1201_melee_swing_and_attack_indicator.png) | ![Forge 1.20.1 sneaking tilt](docs/screenshots/02_forge_1201_sneak_tilt_meadow.png) |

| Bow draw flatten | In-game configuration screen |
| --- | --- |
| ![Forge 1.20.1 bow draw flatten](docs/screenshots/03_forge_1201_bow_draw_flatten.png) | ![Forge 1.20.1 configuration screen](docs/screenshots/04_forge_1201_config_screen.png) |

## Installation

Install one JAR in your client's `mods/` folder. Remove the original Crosshair Bobbing first because the two share a mod ID. You can play on vanilla servers.

<a href="https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files">The universal JAR</a> includes Forge and Fabric builds targeting Minecraft 1.16.5, 1.17.1, 1.19, 1.19.3, 1.20.1 and 1.20.2 (Forge 1.17 is unsupported). In-game checks cover Minecraft 1.20.1.

For standalone single-version builds, see the [loader and game version table](TESTING.md#local-loader-variants). Use one file per client: Quilt needs a standalone Fabric/Quilt file (the universal JAR skips initialization on Quilt), and NeoForge uses separate 1.20.1 and 1.20.2 files.

<a href="https://github.com/WinKing114/CrosshairBobbing-Fixed">Source</a> · <a href="https://github.com/WinKing114/CrosshairBobbing-Fixed/issues">Report an issue</a> · [Changelog](CHANGELOG.md) · [Testing](TESTING.md) · [Notice](NOTICE)

<a href="https://www.paypal.com/donate/?business=dubole114%40gmail.com"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/donate/paypal-singular_64h.png" alt="Support the project on PayPal" height="44"></a>

An unofficial fork of <a href="https://github.com/Krash220/CrosshairBobbingMod">Crosshair Bobbing by Krash220</a>. GPL-3.0-only.
