# Version & Artifact Naming Recommendation

## Chosen Formal Version

- **Version**: `1.12.0` (incremented cleanly from published `1.11.1`, with no pre-release suffix).
- **Rationale**: Adds standalone Quilt / Fabric and NeoForge 1.20.1 & 1.20.2 single-core artifacts, consolidates all 12 platform cores into shared templates with deterministic mixin ordering, and fixes startup, dedicated-server, config-directory, null-player, and TaCZ linkage edge cases while remaining 100% backward-compatible with `mod_id=xbob` and existing `config/xbob.json`.

## Artifact Naming Convention

Keep the established `CrosshairBobbing-<version>.jar` base name for the primary universal Forge + Fabric release, and use explicit loader-and-family classifiers for standalone single-core files:

| Distribution Role | Filename | Target Loader(s) | Target Minecraft Versions |
| --- | --- | --- | --- |
| Primary universal release (CurseForge / Modrinth / GitHub) | `CrosshairBobbing-1.12.0.jar` | Forge, Fabric | 1.16.2–1.20.2 (Forge 1.17 unsupported) |
| Standalone Fabric / Quilt (1.16 family) | `CrosshairBobbing-1.12.0-fabric-quilt-1.16.2.jar` | Fabric, Quilt | 1.16.2–1.16.5 |
| Standalone Fabric / Quilt (1.17–1.18 family) | `CrosshairBobbing-1.12.0-fabric-quilt-1.17.jar` | Fabric, Quilt | 1.17–1.18.2 |
| Standalone Fabric / Quilt (1.19–1.19.2 family) | `CrosshairBobbing-1.12.0-fabric-quilt-1.19.jar` | Fabric, Quilt | 1.19–1.19.2 |
| Standalone Fabric / Quilt (1.19.3–1.19.4 family) | `CrosshairBobbing-1.12.0-fabric-quilt-1.19.3.jar` | Fabric, Quilt | 1.19.3–1.19.4 |
| Standalone Fabric / Quilt (1.20–1.20.1 family) | `CrosshairBobbing-1.12.0-fabric-quilt-1.20.jar` | Fabric, Quilt | 1.20–1.20.1 |
| Standalone Fabric / Quilt (1.20.2) | `CrosshairBobbing-1.12.0-fabric-quilt-1.20.2.jar` | Fabric, Quilt | 1.20.2 |
| Standalone NeoForge (1.20.1) | `CrosshairBobbing-1.12.0-neoforge-1.20.1.jar` | NeoForge | 1.20.1 |
| Standalone NeoForge (1.20.2) | `CrosshairBobbing-1.12.0-neoforge-1.20.2.jar` | NeoForge | 1.20.2 |

## Platform Upload Guidance (For Later Human Approval)

- **CurseForge**: Upload `CrosshairBobbing-1.12.0.jar` as the main Release file tagged Forge + Fabric (`1.16.5`, `1.17.1`, `1.18.2`, `1.19`, `1.19.2`, `1.19.3`, `1.19.4`, `1.20`, `1.20.1`, `1.20.2` — note: do NOT tag Forge `1.17`). Upload standalone Quilt / NeoForge variants as additional files tagged strictly to their matching loader and version range (after Phase B real-game QA where applicable).
- **Modrinth**: Upload `CrosshairBobbing-1.12.0.jar` for Forge + Fabric, plus standalone `fabric-quilt-*` (tagged Quilt + Fabric per range) and `neoforge-1.20.1` / `neoforge-1.20.2` (tagged NeoForge for `1.20.1` / `1.20.2`).
- **GitHub Release (`v1.12.0`)**: Attach `CrosshairBobbing-1.12.0.jar` and the standalone variant JARs (do not attach `-dev.jar` or partial `-sources.jar` as player downloads).
