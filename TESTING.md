# Testing and build verification

Compilation, client startup, and in-game combat testing are separate evidence levels; never claim gameplay verification from a build or startup check.

## Build & Evidence Caveats

- Local builds require **Gradle 7.6** (incompatible with Gradle 8.x) installed under an **ASCII-only path**, plus **JDK 17** (with Gradle auto-provisioned JDK 8 / JDK 16 toolchains for legacy cores).
- Directory `game/forge1.17` builds against Minecraft **1.17.1** (`Forge 37.1.1`); **Forge 1.17 is unsupported**. Directory names are implementation selectors, not a verified support matrix.
- The refined `Gui.renderCrosshair` HUD scope applies to the Forge 1.20 / 1.20.1 / 1.20.2 adapter family (and NeoForge 1.20.1 / 1.20.2 standalone builds). Fabric and older Forge adapters retain earlier injection behavior.

## Local loader variants

Use **one** JAR per client. Never install the universal JAR and a standalone variant together.

| Variant classifier | Loader(s) | Minecraft range | Java | Notes |
| --- | --- | --- | --- | --- |
| *(none — universal JAR)* | Forge, Fabric | 1.16.2–1.20.2 (Forge 1.17 unsupported) | 8 / 16 / 17+ | Skips initialization safely on Quilt |
| `fabric-quilt-1.16.2` | Fabric, Quilt | 1.16.2–1.16.5 | 8+ | Single-core standalone; works on Quilt |
| `fabric-quilt-1.17` | Fabric, Quilt | 1.17–1.18.2 | 16+ | Single-core standalone; works on Quilt |
| `fabric-quilt-1.19` | Fabric, Quilt | 1.19–1.19.2 | 17+ | Single-core standalone; works on Quilt |
| `fabric-quilt-1.19.3` | Fabric, Quilt | 1.19.3–1.19.4 | 17+ | Single-core standalone; works on Quilt |
| `fabric-quilt-1.20` | Fabric, Quilt | 1.20–1.20.1 | 17+ | Single-core standalone; works on Quilt |
| `fabric-quilt-1.20.2` | Fabric, Quilt | 1.20.2 | 17+ | Single-core standalone; works on Quilt |
| `neoforge-1.20.1` | NeoForge | 1.20.1 | 17+ | SRG-mapped standalone build |
| `neoforge-1.20.2` | NeoForge | 1.20.2 | 17+ | Mojang-named standalone build (NeoForge 20.2.93 API) |

Automated verification command:

```text
gradle buildMod verifyOptionA verifyLoaderVariants --no-daemon
```

## Verification status

| Loader | Module / mapping targets | Real-game status |
| --- | --- | --- |
| Forge | 1.16.5, **1.17.1**, 1.19, 1.19.3, 1.20.1, 1.20.2 | Minecraft 1.20.1 client & dedicated server verified in isolated runs; other MC versions build-verified only |
| Fabric | 1.16.5, 1.17.1, 1.19, 1.19.3, 1.20.1, 1.20.2 | Minecraft 1.20.1 client & dedicated server (universal + standalone) verified in isolated runs; other MC versions see release QA report |
| Quilt | Standalone `fabric-quilt-*` variants built; universal JAR skips init | See release QA report for exact runtime coverage |
| NeoForge | Standalone `neoforge-1.20.1` and `neoforge-1.20.2` built | See release QA report for exact runtime coverage |

## Historical in-game evidence

### 1.11.1 verification (2026-12-05)

On **Minecraft 1.20.1 / Forge 47.4.29**, an isolated test world compared iron/diamond sword switches against upstream 1.10 and Fixed 1.11.0. At a 120 FPS cap (960 × 540, GUI scale 2, FOV 70), the median near-glass peak was 9 / 95 / 9 px, respectively; the one-block solid-wall peak was 95 / 94 / 95 px. The 30 FPS-cap check also restored the 9 px near-glass peak. Turning off `item` removed the switch-induced displacement in four tested scenes.

In the Forge setup, normal melee hits returned to neutral in a median 138 ms vs 302 ms on the switch-only build at a 120 FPS cap (151 vs 302 ms at a 30 FPS cap). The same swing no longer repeats its scale animation. On Forge and Fabric Loader 0.14.14, Sharpness V normal hits and falling critical hits took their distinct animation paths; whiff and block break kept their feedback.

### 1.10.1 verification (2026-11-11)

The 1.10.1 gameplay tests used **Minecraft 1.20.1 / Forge 47.4.28**. See [the archived historical report](docs/archive/测试结果.md), especially section 9 for the final attack-indicator fix.

## Source provenance

The initial 1.10.1 publication came from the existing modified project, not a renamed upstream release or reconstructed decompilation:

- Upstream base: `67608daea2e8c2c24cee91a595412f8b295c4f91` in [Krash220/CrosshairBobbingMod](https://github.com/Krash220/CrosshairBobbingMod/commit/67608daea2e8c2c24cee91a595412f8b295c4f91).
- Local first fix: `d257c7df8f4272300c8eebd37cd2cfc8f794bcd6`.
- Local final implementation: `a8ae9e915749a19f7647b89ef3d1658aefcec4d6`.

Original authorship and GPL-3.0-only notices remain intact.
