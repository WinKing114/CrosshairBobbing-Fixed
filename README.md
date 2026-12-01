# CrosshairBobbing Fixed

<img alt="Minecraft 1.16.2-1.20.2" src="https://img.shields.io/badge/Minecraft-1.16.2--1.20.2-5b9c51?style=flat"> <img alt="Forge + Fabric" src="https://img.shields.io/badge/Loader-Forge_%2B_Fabric-5b9c51?style=flat"> <a href="https://github.com/WinKing114/CrosshairBobbing-Fixed"><img alt="GitHub Source" src="https://img.shields.io/badge/GitHub-Source-5b9c51?style=flat"></a> <a href="https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files"><img alt="CurseForge" src="https://img.shields.io/badge/CurseForge-Download-5b9c51?style=flat"></a>

[简体中文](README.zh-CN.md)

Turn on View Bobbing and the world moves under a crosshair that stays pinned to the screen centre, so the point you are aiming at slides away from it. This mod moves the crosshair with the camera instead, so it stays on the block or mob you are aiming at, and keeps the original swing, spin and tilt animations.

It is an unofficial fork of Krash220's Crosshair Bobbing. This branch fixes the loader crashes, the detached attack indicator and the TaCZ conflict, and publishes the result as CrosshairBobbing Fixed.

## Features

- **View bobbing**: with View Bobbing on, the crosshair tracks the camera instead of sitting at the screen centre.
- **Field of view**: a FOV change or a sprint no longer pushes the crosshair off the target.
- **Sneaking**: the crosshair tilts while you crouch.
- **Item use**: it shifts when you switch hotbar slots, spins while a crossbow charges, and tilts while you eat.
- **Aiming**: it flattens while you draw a bow or trident, and comes back when you release.
- **Attacks**: it swings on a hit and spins on a critical, and the attack indicator turns with it.
- **Trident**: the spin attack turns the crosshair with the weapon.
- **TaCZ**: the transform runs inside TaCZ's own crosshair overlay; if a TaCZ update changes those internals, the integration switches itself off with one log line instead of crashing.
- **Configuration**: `config/xbob.json` holds one switch per animation (`bob`, `sneak`, `item`, `aim`, `spear`, `xbow`, `eat`, `atk`), all on by default.
- **Client only**: only the client needs the JAR, and vanilla players can join the same server.

## Compatibility and safety

The mod runs on Minecraft 1.16.2–1.20.2 with Forge or Fabric, and nothing is needed on the server. On Quilt it loads but stays inactive and writes the reason to the log. A Minecraft version outside that range is refused with a clear message instead of loading the wrong core.

If `config/xbob.json` is corrupted or mistyped, the mod rewrites it with defaults instead of switching itself off. A CameraOverhaul version mismatch is skipped instead of crashing the game.

## Installation

Drop the JAR into your `mods` folder and remove the original Crosshair Bobbing, which uses the same mod ID. Only the client needs the mod; the server does not. Settings live in `config/xbob.json` and are also editable in the in-game config screen. The fork keeps the upstream GPL-3.0-only licence; see [NOTICE](NOTICE).

[Download on CurseForge](https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files) · [Changelog](CHANGELOG.md) · [Report an issue](https://github.com/WinKing114/CrosshairBobbing-Fixed/issues)

<a href="https://www.paypal.com/cgi-bin/webscr?cmd=_donations&amp;business=dubole114@gmail.com"><img alt="Donate via PayPal" src="https://img.shields.io/badge/PayPal-Donate-5b9c51?style=flat"></a>
