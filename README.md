# CrosshairBobbing Fixed

<img alt="Minecraft 1.20.1" src="https://img.shields.io/badge/Minecraft-1.20.1-5b9c51?style=flat"> <img alt="Forge 47.x" src="https://img.shields.io/badge/Forge-47.x-5b9c51?style=flat"> <a href="https://github.com/WinKing114/CrosshairBobbing-Fixed"><img alt="GitHub Source" src="https://img.shields.io/badge/GitHub-Source-5b9c51?style=flat"></a> <a href="https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files"><img alt="CurseForge" src="https://img.shields.io/badge/CurseForge-Download-5b9c51?style=flat"></a>

[简体中文](README.zh-CN.md)

Turn on View Bobbing and the world moves under a crosshair that stays pinned to the screen centre, so the point you are aiming at slides away from it. This mod moves the crosshair with the camera instead, so it stays on the block or mob you are aiming at, and keeps the original swing, spin and tilt animations. It is an unofficial fork of Krash220's Crosshair Bobbing, which stopped receiving updates in 2024: this branch fixes the loader crashes, the detached attack indicator and the TaCZ conflict, and is published as CrosshairBobbing Fixed.

- **View bobbing**: with View Bobbing on, the crosshair tracks the camera instead of staying at the screen centre.
- **Field of view**: the offset is rebuilt from the camera matrix every frame, so a FOV change or a sprint does not shift the crosshair off the target.
- **Sneaking**: the crosshair tilts while you crouch.
- **Item animations**: it shifts when you switch hotbar slots, spins while a crossbow charges, and tilts while you eat.
- **Aiming**: it stretches wide and flat while you draw a bow or trident, and returns when you release.
- **Trident**: the crosshair spins with the trident's spin attack.
- **Attacks**: it swings on every hit and spins on a critical hit.
- **Attack indicator**: the indicator rotates and scales with the crosshair instead of staying behind.
- **TaCZ**: the transform runs inside TaCZ's own crosshair overlay; if a TaCZ update changes those internals, the integration switches itself off with one log line instead of crashing.
- **Configuration**: `config/xbob.json` holds one switch per animation (`bob`, `sneak`, `item`, `aim`, `spear`, `xbow`, `eat`, `atk`), all on by default.
- **Client only**: only the client needs the JAR, and vanilla players can join the same server.

## Installation

Drop the JAR into your `mods` folder and remove the original Crosshair Bobbing, which uses the same mod ID. The mod runs on Minecraft 1.16.2–1.20.2 with Forge or Fabric, and nothing is needed on the server. On Quilt it loads but stays inactive and writes the reason to the log; a Minecraft version outside that range is refused with a clear message instead of loading the wrong core. The fork keeps the upstream GPL-3.0-only licence; see [NOTICE](NOTICE).

[Download on CurseForge](https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files) · [Changelog](CHANGELOG.md) · [Report an issue](https://github.com/WinKing114/CrosshairBobbing-Fixed/issues)

<a href="https://www.paypal.com/cgi-bin/webscr?cmd=_donations&amp;business=dubole114@gmail.com"><img alt="Donate via PayPal" src="https://img.shields.io/badge/PayPal-Donate-5b9c51?style=flat"></a>
