<!-- 自动生成：正本是同目录的 CURSEFORGE.html，改文案请改 HTML 再跑
     python tools/cf_html_to_md.py 重新生成本文件。不要手改这里。 -->

![Minecraft 1.16.2-1.20.2](https://img.shields.io/badge/Minecraft-1.16.2--1.20.2-5b9c51?style=flat)
  ![Forge + Fabric](https://img.shields.io/badge/Loader-Forge_%2B_Fabric-5b9c51?style=flat)
  ![Client side](https://img.shields.io/badge/Side-Client-5b9c51?style=flat)
  ![GPL-3.0-only](https://img.shields.io/badge/License-GPL--3.0--only-5b9c51?style=flat)

**CrosshairBobbing Fixed** keeps the crosshair on the block or mob you are aiming at while View Bobbing moves the world around you, and keeps the original swing, spin and tilt animations. Vanilla draws the crosshair at the centre of the screen, so with bobbing on the point you aim at drifts away from it. This mod applies the same camera motion to the crosshair instead. It is an unofficial fork of Krash220's Crosshair Bobbing, for players who want the animation without the aim drift.

## What it changes

Every animation the original mod had is still here. What changes is where the crosshair sits while the camera moves: it follows the view instead of the screen, and the vanilla attack indicator follows it. No animation is turned off to hide the problem.

- **View bobbing**: the crosshair used to stay at the screen centre while the world moved; it now tracks the camera.
- **Field of view**: a FOV change or a sprint used to push the crosshair off the target; it now stays on it.
- **Sneaking**: the crosshair tilts while you crouch.
- **Item animations**: it shifts when you switch hotbar slots, spins while a crossbow charges, and tilts while you eat.
- **Aiming**: it flattens while you draw a bow or trident, and returns when you release.
- **Trident**: the crosshair turns with the trident's spin attack.
- **Attacks**: it swings on every hit and spins on a critical, and the attack indicator rotates and scales with it instead of staying behind.
- **TaCZ**: the transform runs inside TaCZ's own crosshair overlay; if a TaCZ update changes those internals, the integration switches itself off with one log line instead of crashing.

## Configuration

Settings live in `config/xbob.json` and are written with defaults on first launch. Every switch is a boolean and defaults to `true`; the same values are editable in the in-game config screen.

- `bob`: the view bobbing correction.
- `sneak`: the tilt while crouching.
- `item`: the shift while switching hotbar slots.
- `aim`: the narrowing while drawing a bow or trident.
- `spear`: the spin during the trident's spin attack.
- `xbow`: the spin while a crossbow charges.
- `eat`: the tilt while eating.
- `atk`: the swing on hits and the spin on critical hits.

## Compatibility and safety

The mod runs on Minecraft 1.16.2–1.20.2 with Forge or Fabric, client side only; a vanilla player can join the same server. On Quilt it loads but stays inactive and writes the reason to the log. A Minecraft version outside that range is refused with a clear message instead of loading the wrong core. If `config/xbob.json` is corrupted or mistyped, the mod rewrites it with defaults instead of switching itself off, and a CameraOverhaul version mismatch is skipped instead of crashing the game.

## Installation

Drop the JAR into your `mods` folder and remove the original Crosshair Bobbing first. Nothing is needed on the server. Settings are written to `config/xbob.json` on first launch and can be changed in the in-game config screen.

## Links

Version-by-version changes are in the [changelog](https://github.com/WinKing114/CrosshairBobbing-Fixed/blob/HEAD/CHANGELOG.md). If the mod refuses to load, stays inactive or draws the crosshair in the wrong place, open an issue on [GitHub Issues](https://github.com/WinKing114/CrosshairBobbing-Fixed/issues) with your `latest.log`, your loader and version, and the crosshair or HUD mods you run.

## License and credits

Licensed under the **GNU GPL v3** (`GPL-3.0-only`), the same licence as upstream Crosshair Bobbing; see the [LICENSE](https://github.com/WinKing114/CrosshairBobbing-Fixed/blob/HEAD/LICENSE) and [NOTICE](https://github.com/WinKing114/CrosshairBobbing-Fixed/blob/HEAD/NOTICE) files. This is an unofficial modified fork of Krash220's Crosshair Bobbing, not affiliated with, endorsed by or maintained by the original author.
