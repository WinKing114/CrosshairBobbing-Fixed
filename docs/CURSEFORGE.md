# CrosshairBobbing Fixed

Your camera and hand already move. Now the crosshair moves with them—while your hotbar and health stay still.

| **Melee & Crits** | **Walk & Sneak** | **Bow & Hotbar** |
| :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/WinKing114/CrosshairBobbing-Fixed/main/docs/screenshots/crops/melee_swing_reticle.png" alt="Melee swing crosshair and rotated attack indicator" width="240"> | <img src="https://raw.githubusercontent.com/WinKing114/CrosshairBobbing-Fixed/main/docs/screenshots/crops/sneak_tilt_reticle.png" alt="Tilted crosshair while sneaking" width="240"> | <img src="https://raw.githubusercontent.com/WinKing114/CrosshairBobbing-Fixed/main/docs/screenshots/crops/bow_draw_reticle.png" alt="Flattened crosshair while drawing a bow" width="240"> |
| Short swing on normal hits, spin on crits; attack indicator moves together on Forge 1.20. | Follows View Bobbing and hurt tilt; leans naturally when sneaking. | Flattens on bow draw; brief, bounded nudge when switching items. |

Turn on vanilla View Bobbing and the crosshair follows footsteps, hurt tilt, portal distortion, and optional CameraOverhaul motion. Drawing a bow, sneaking, eating, charging a crossbow, and trident riptide each add restrained feedback, and hotbar switch distance, strength, and duration can be tuned in `config/xbob.json`.

Normal melee hits give a quick swing back to center, while falling critical hits keep their spin; on the Forge 1.20 family, the crosshair attack indicator rotates with the reticle while the rest of the HUD stays put. All 8 animations can be switched off individually in the in-game config screen (Forge config screen / Fabric Mod Menu) or in `config/xbob.json`.

### In-game toggles

<img src="https://raw.githubusercontent.com/WinKing114/CrosshairBobbing-Fixed/main/docs/screenshots/crops/config_toggles.png" alt="In-game configuration screen with 8 individual animation toggles" width="560">

## Installation

Client-only, works on vanilla servers. Put one JAR in your client's `mods/` folder and remove the original Crosshair Bobbing first (same `xbob` mod ID).

| Loader | File to choose | Minecraft range |
| --- | --- | --- |
| Forge / Fabric | [Universal JAR](https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files) | Minecraft 1.16.2–1.20.2 (Forge 1.17 unsupported) |
| Quilt | Standalone Fabric / Quilt JAR | Match your Minecraft version family |
| NeoForge | Standalone NeoForge JAR | Minecraft 1.20.1 or 1.20.2 |

In-game testing covers Minecraft 1.20.1; other targets in the range are build-verified.

---

<img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/forge_64h.png" alt="Forge" height="44"> <img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/supported/fabric_64h.png" alt="Fabric" height="44"> <a href="https://www.curseforge.com/minecraft/mc-mods/crosshairbobbing-fixed/files"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/available/curseforge_64h.png" alt="Files on CurseForge" height="44"></a> <a href="https://www.paypal.com/donate/?business=dubole114%40gmail.com"><img src="https://raw.githubusercontent.com/intergrav/devins-badges/0a3449fd26bf1375d2c5c26f096c8f30aa358766/assets/cozy/donate/paypal-singular_64h.png" alt="Support the project on PayPal" height="44"></a>

<a href="https://github.com/WinKing114/CrosshairBobbing-Fixed">Source</a> · <a href="https://github.com/WinKing114/CrosshairBobbing-Fixed/issues">Report an issue</a>

An unofficial fork of <a href="https://github.com/Krash220/CrosshairBobbingMod">Crosshair Bobbing by Krash220</a>. GPL-3.0-only.
