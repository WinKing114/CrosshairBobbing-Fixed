## [1.12.0] - 2026-12-24

- **More loader options**: adds standalone single-version packages for Quilt / Fabric across 1.16.2–1.20.2 and for NeoForge on 1.20.1 and 1.20.2, alongside the universal Forge + Fabric JAR.
- **Fabric startup**: fixes a startup failure when the mod JAR archive is already mounted by newer Fabric Loader versions.
- **Dedicated servers**: marks the mod and its hooks as client-only so leaving the JAR in a server's `mods/` folder no longer crashes startup.
- **Fresh profiles and edge cases**: creates the `config/` directory automatically on first save, guards against transient empty player states during world transitions, and safely disables TaCZ camera integration if a version mismatch occurs.
