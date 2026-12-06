# Testing and build verification

Updated: 2026-12-05. Compilation, loading and gameplay are separate evidence levels.

## 1.11.1 verification

On **Minecraft 1.20.1 / Forge 47.4.29**, an isolated test world compared iron/diamond sword switches against upstream 1.10 and Fixed 1.11.0. At a 120 FPS cap (960 × 540, GUI scale 2, FOV 70), the median near-glass peak was 9 / 95 / 9 px, respectively; the one-block solid-wall peak was 95 / 94 / 95 px. The 30 FPS-cap check also restored the 9 px near-glass peak. Turning off `item` removed the switch-induced displacement in four tested scenes.

The final candidate keeps the one-block solid-wall and glass switch results (94 and 9 px). In the Forge setup, normal melee hits returned to neutral in a median 138 ms vs 302 ms on the switch-only candidate at a 120 FPS cap (151 vs 302 ms at a 30 FPS cap). The same swing no longer repeats its scale animation. On Forge and Fabric Loader 0.14.14, Sharpness V normal hits and falling critical hits took their distinct animation paths; whiff and block break kept their feedback.

The local build includes all 12 platform cores. Only Minecraft 1.20.1 on Forge 47.4.29 and Fabric Loader 0.14.14 was launched; full-modpack combinations and other game versions remain untested. Earlier candidate used for the isolated tests above, SHA-256: `0a5fe50adc05baddcde9e7897502d126593b782e921c6e780b1ddabdf36ba080`.

The release includes a revised item-switch pulse. Its SHA-256 is `3047be73dea5ba6f86b747cba7d7fb53de1c4d57648fe388f11ca8d92f7fac89`. The measurements above apply to the earlier candidate.

## Previous in-game evidence

The 1.10.1 gameplay tests used **Minecraft 1.20.1 / Forge 47.4.28**. See [the historical report](docs/测试结果.md), especially section 9 for the final attack-indicator fix.

The report covers loading/world entry, crosshair animation, the vanilla CROSSHAIR attack indicator following the crosshair, HOTBAR/HUD isolation, and the recorded configuration combinations. It is not a test of every third-party mod combination, multiplayer, or a dedicated server.

The final previously tested binary is `CrosshairBobbing-1.10.1.jar`, 302088 bytes, SHA-256:

```text
f1d9ed3dcf42f909636f44e89bd24850a91c83abd52494502e449ba2565e5e79
```

Older binaries/hashes in the historical report refer to superseded iterations.

## Compilation is not gameplay verification

The prior report records a successful `buildMod` across the version modules. These are build targets, not a list of game-tested versions:

| Loader | Module / mapping targets | In-game status |
| --- | --- | --- |
| Forge | 1.16.5, **1.17.1**, 1.19, 1.19.3, 1.20.1, 1.20.2 | Only Minecraft 1.20.1: Forge 47.4.28 for 1.10.1 and 47.4.29 for the 1.11.1 candidate |
| Fabric | See `game/fabric*/gradle.properties` for the exact pinned targets | Only Minecraft 1.20.1 / Fabric Loader 0.14.14 for the 1.11.1 candidate |
| Quilt | Functionality inactive; loader skip implemented | Not gameplay tested |
| NeoForge | No separately validated target | Not tested |

**Forge 1.17 is unsupported.** The internal `game/forge1.17` directory builds against Minecraft **1.17.1 / Forge 37.1.1**. Directory names are implementation selectors and are not a precise support matrix. Likewise, the 1.20.1 Forge compile dependency is 47.0.34, while the previous game test used 47.4.28.

The refined HUD scope applies to the Forge 1.20 / 1.20.1 / 1.20.2 adapter family. Fabric and older Forge adapters retain earlier injection behavior. Third-party crosshair/HUD combinations and unresolved upstream issues are listed in [CHANGELOG.md](CHANGELOG.md).

## Build verification (2026-11-11)

The dated result is recorded in [docs/BUILD-2026-11-11.md](docs/BUILD-2026-11-11.md). Use **Gradle 7.6** with **JDK 17** to run:

```text
gradle buildMod --no-daemon
```

Install Gradle under an ASCII-only path. The existing build provisions additional Java toolchains for older modules. It downloads dependencies and uses dynamic plugin versions, so a successful local build does not establish an offline or byte-for-byte reproducible build. Generated `build/` trees, caches and game instances are excluded; their source templates and custom Gradle build logic are included.

## Source provenance

The initial 1.10.1 publication came from the existing modified project, not a renamed upstream release or reconstructed decompilation. Its local source history is:

- Upstream base: `67608daea2e8c2c24cee91a595412f8b295c4f91` in [Krash220/CrosshairBobbingMod](https://github.com/Krash220/CrosshairBobbingMod/commit/67608daea2e8c2c24cee91a595412f8b295c4f91).
- Local first fix: `d257c7df8f4272300c8eebd37cd2cfc8f794bcd6`.
- Local final implementation: `a8ae9e915749a19f7647b89ef3d1658aefcec4d6`.

The initial source publication updated documentation and ignore rules only. The GitHub repository imported a source snapshot; its publication commit IDs differ from the pre-existing local history. Original authorship and GPL-3.0-only notices remain intact.
