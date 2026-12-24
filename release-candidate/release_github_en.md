Adds standalone Quilt / Fabric and NeoForge 1.20.1–1.20.2 builds alongside the universal Forge + Fabric JAR, and fixes startup and server-side edge cases.

- **Standalone loader builds**: choose a single-version Fabric / Quilt file if you play on Quilt, or the dedicated NeoForge 1.20.1 / 1.20.2 file for NeoForge.
- **Fabric startup**: opening an already-mounted mod archive on newer Fabric Loader versions no longer aborts launch.
- **Client-only safety**: dropping the universal JAR onto a dedicated server no longer triggers client-side startup crashes.
- **Edge-case hardening**: creates `config/` automatically on fresh profiles, guards null player states during transitions, and falls back safely if TaCZ camera hooks mismatch.
