# CrosshairBobbing Fixed

<img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/forge_64h.png" alt="Forge" height="44"> <img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/fabric_64h.png" alt="Fabric" height="44"> <a href="https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/available/curseforge_64h.png" alt="Files on CurseForge" height="44"></a>

With View Bobbing on, your crosshair follows the camera as you walk. Draw a bow and it flattens. Land a critical hit and it spins.

## Features

- **Camera and movement**: follows vanilla View Bobbing, hurt tilt, portal distortion and optional CameraOverhaul motion.
- **Combat feedback**: normal melee hits give a short swing, while falling critical hits spin. On the Forge 1.20 family, the vanilla crosshair attack indicator moves with the crosshair while the hotbar, health bars and third-party HUD elements stay in place.
- **Item switching**: switching hotbar slots gives the crosshair a brief, bounded nudge that you can tune in `config/xbob.json`.
- **Action animations**: toggle view bobbing, sneaking, item switching, aiming, trident riptide, crossbow charging, eating and attack animations individually in `config/xbob.json` (or via the Forge config screen / Fabric Mod Menu).

## Installation & Compatibility

Install one JAR in your client's `mods/` folder. You can join vanilla servers. Remove the original Crosshair Bobbing first because both mods share the `xbob` mod ID.

- **Universal JAR (Forge & Fabric)**: targets Minecraft 1.16.2–1.20.2 (built against 1.16.5, 1.17.1, 1.19, 1.19.3, 1.20.1 and 1.20.2; Forge 1.17 is unsupported).
- **Standalone Quilt / Fabric JARs**: choose the file matching your Minecraft version family if you run Quilt (the universal JAR skips initialization on Quilt) or prefer a single-version Fabric file.
- **Standalone NeoForge JARs**: separate files are available for Minecraft 1.20.1 and 1.20.2.
- **Java**: Java 8+ for 1.16.2–1.16.5, Java 16+ for 1.17–1.18, and Java 17+ for 1.19–1.20.2.

In-game testing covers Minecraft 1.20.1; other targets in the range are build-verified.

## Links & Credits

<a href="https://github.com/WinKing114/CrosshairBobbing-Fixed">Source</a> · <a href="https://github.com/WinKing114/CrosshairBobbing-Fixed/issues">Report an issue</a>

<a href="https://www.paypal.com/donate/?business=dubole114%40gmail.com"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/donate/paypal-singular_64h.png" alt="Support the project on PayPal" height="44"></a>

An unofficial fork of <a href="https://github.com/Krash220/CrosshairBobbingMod">Crosshair Bobbing by Krash220</a>, distributed under GPL-3.0-only.
