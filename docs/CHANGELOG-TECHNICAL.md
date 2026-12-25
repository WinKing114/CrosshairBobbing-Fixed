# Changelog (technical)

This is the maintainer-facing engineering record: class names, mixins, tests, hashes and verification scope. Entries are kept verbatim as written at release time and are not rewritten afterwards.

The player-facing record is [../CHANGELOG.md](../CHANGELOG.md). Read that one to learn what changed in game; read this one when you are debugging.

---

# Changelog

All notable changes to **CrosshairBobbing Fixed** are documented here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the version number of each release tracks the upstream Crosshair Bobbing release it forks from.

## [1.12.0] - 2026-12-24

### Added
- **Shared core templates (`game/shared/`)**: consolidated duplicated per-version sources across all 12 Forge and Fabric platform modules via `game/shared/sources.gradle` and `ProjectPlugin.java` `mc` numeric selector bindings, with shared `ConfigStore` semantics.
- **Deterministic Fabric Mixin ordering (`game/fabric-mixin/mixin-order.properties`)**: `MergeMixin` validates and sorts per-version Fabric mixin lists deterministically before rebuilding `fabric-mixin.jar`.
- **Standalone loader variant builds (`game/variants.gradle`, `src/standalone/.../FabricQuiltUtils.java`, `src/test/loader-variants.gradle`)**: `buildLoaderVariants` and `verifyLoaderVariants` package and inspect 6 standalone Fabric/Quilt family JARs (`1.16.2`, `1.17`, `1.19`, `1.19.3`, `1.20`, `1.20.2`) plus 2 standalone NeoForge JARs (`1.20.1` SRG-mapped via Forge 1.20 core, `1.20.2` Mojang-named compiled against NeoForge `20.2.93`).

### Fixed
- **Fabric ZipFS reuse (`modloader/.../FabricQuiltUtils.java`)**: `getFileSystem(URI)` now catches `FileSystemAlreadyExistsException` and falls back to `FileSystems.getFileSystem(uri)`, preventing startup failure on newer Fabric Loader versions where the mod archive filesystem is already mounted. `modloader/.../MixinPlugin.java` also closes its `ZipInputStream` with try-with-resources.
- **Client-only enforcement & metadata**: added `"environment": "client"`, `"license": "GPL-3.0-only"`, and bounded `"minecraft": ">=1.16.2 <=1.20.2"` to all three universal `fabric.mod.json` descriptors (`modloader`, `game/fabric-mixin`, `src/modbase`), aligned `modloader`'s `fabric.mod.json` version to `${MOD_VERSION}`, added `clientSideOnly=true`, bounded `[1.16.2,1.20.3)` / exact single-version `minecraft` ranges, and explicit loader dependencies (`forge [33,49)` in the universal JAR, `forge [47,48)` in `neoforge-1.20.1`, `neoforge [20.2,20.3)` in `neoforge-1.20.2`) in `mods.toml`, mirrored `mod.jar!META-INF/mods.toml` byte-identically to top-level `META-INF/mods.toml` in `BuildMod.java` so static multi-loader inspectors recognize the universal JAR as a native Forge + Fabric archive without interfering with Forge `IModLocator` discovery, and updated `BuildMod.java` to sort Forge core mixin lists and write them under `"client"` instead of `"mixins"`.
- **Clean player JAR packaging**: excluded compiler cache files (`previous-compilation-data.bin`, `*.bin`, `*.tmp`, `*.log`) from all JAR tasks and `BuildMod`, bundled root `LICENSE` (GPL-3.0) and `NOTICE` into the universal JAR and all eight standalone variant JARs, and added positive/negative Fabric SemVer predicate + cleanliness + license/notice assertions to `verifyLoaderVariants`.
- **Config directory creation (`ConfigStore.java`)**: `save()` now creates missing parent directories before writing `config/xbob.json`.
- **Null-player & TaCZ linkage safety**: added `mc.player != null` / `player != null` guards in Fabric and Forge `Player` / `Render` adapters, and wrapped optional Forge TaCZ `IGun` / `CameraSetupEvent` calls with `LinkageError | RuntimeException` fallback via `TacZ.disable()`.
- **Gradle 7.6 + ForgeGradle 5.1 repository filter fix (`game/forge.gradle`, `game/fabric.gradle`)**: replaced `exclusiveContent { ... }` with per-repository `content { includeGroup ... }` blocks so ForgeGradle's dynamic `BUNDELED_*` repository initialization does not fail with `IllegalStateException: Cannot mutate content repository descriptor ... after repository has been used`.

## [1.11.1] - Local candidate

- **`Render.getCenterDepth(float maxDepth)`** uses the camera's visual block shapes with fluids excluded. Forge 1.20 no longer substitutes the interaction hit or caches a cross-frame result. All adapters limit the ray to the existing 128-block effective depth ceiling.
- **`CrosshairTransformPipeline`** follows the hand renderer's equip progress directly with the original translation coefficients. Inverse-depth smoothing remains for depth-dependent camera movement.
- **Ordinary melee feedback**: A 150 ms smoothstep return preserves the original 15–25° and 1.4–2.0× peak ranges. The scale tail is suppressed only while the matching vanilla hand swing is still active; a new swing is not suppressed. The 300 ms critical curve, block-break curve and blocked-hit shake are not retuned.
- **Attack classification**: `PlayerBus.AttackHandler` carries strength, direct-hit origin and a separate critical flag without boxing. The local attack target scopes Forge's resolved `CriticalHitEvent` and Fabric's pre-cooldown vanilla critical criteria. Damage-only fallback remains for feedback outside this path.
- **Rendering hot path**: Skip depth sampling on depth-independent projections and skip identity HUD transforms. Near-wall walking still requires real visual clips and costs more in the tested setup than the former interaction shortcut; no whole-game FPS gain is claimed.
- **Verification**: Gradle `:buildMod` with all 12 platform cores; isolated Minecraft 1.20.1 switch and combat checks. See [../TESTING.md](../TESTING.md) for the measured results and scope.

## [1.11.0] - 2026-11-28

Crosshair transforms reuse buffers instead of allocating per frame, and the animation clocks move from wall-clock milliseconds to `System.nanoTime()`.

### Added
- **`CrosshairConfig`** (`src/main/java/krash220/xbob/CrosshairConfig.java`) holds the eight animation switches — `bob`, `sneak`, `item`, `aim`, `spear`, `xbow`, `eat`, `atk`, all defaulting to `true` — and owns `Config.define` / `load` / `registerGui`. Existing keys in `config/xbob.json` keep working.
- **`CrosshairTransformPipeline`** carries the per-frame transform that used to sit in `MainMod`, and writes position and rotation into reusable `float[4]` buffers.
- **`CrosshairAnimationState`** records attacks and critical hits from `System.nanoTime()`, with `ATTACK_ANIM_NANOS = 200_000_000L` and `CRIT_ANIM_NANOS = 300_000_000L`.
- **`CrosshairEasing`** provides unboxed `sin`, `fract`, `lerp` and `damp` helpers in place of the `Function<Double, Double>` interpolation.
- **`MatrixStack.transformPoint(float x, float y, float z, float w, float[] out4)`** writes the transformed point into a caller-owned array, and is added to every platform copy of `MatrixStack`.
- `mixin.json` in every platform module declares `"minVersion": "0.8"`.

### Changed
- **`MainMod`** drops from 229 lines to 25 and now only wires the pipeline, the attack callback and the config.
- **`Render.getCenterDepth`** returns the depth of `mc.hitResult` when the crosshair already hit something, caches the value per tick, and caps it at `MAX_DEPTH` (128) instead of falling back to 1000.
- **`GuiBus`** keeps one `MatrixStack` and rebinds it through `wrapPose(PoseStack)`, so the crosshair hooks stop building a new stack per frame.

### Fixed
- **Frame-rate independence**: attack and critical-hit animations read `System.nanoTime()` with the frame delta clamped to 0-0.05 s, so a wall-clock adjustment can no longer stretch or skip an animation.
- **`PlayerBus`** re-registered its Forge listener on every `registerAttack` call because `registered` was never set; the flag is now set after the first registration.

## Source publication documentation - 2026-11-11

Documentation-only update, no implementation changes.

### Added
- Maintainer attribution, installation instructions and a separate [../TESTING.md](../TESTING.md).

### Changed
- Clarified that Forge 1.17 is unsupported (the target is 1.17.1), that Quilt functionality is inactive, and that prior game testing covers Minecraft 1.20.1 / Forge 47.4.28 only.

## [1.10.1] - 2026-11-11

First release of this unofficial fix branch, based on upstream 1.10.

### Fixed
- **Startup**: skip unsupported loaders gracefully instead of crashing when Quilt is misdetected or core-class injection fails (upstream issues #11, #18).
- **Attack indicator**: confine the matrix transform to the whole `Gui.renderCrosshair` body on Forge 1.20 / 1.20.1 / 1.20.2, so the vanilla crosshair and its own attack indicator bob and rotate together while health bars, the hotbar, the hotbar attack indicator and third-party HUD elements keep their placement (MC百科 comment #30, issues #3 / #6 / #13). No animation is disabled to hide the problem.
- **Config**: fall back to defaults and rewrite a valid `config/xbob.json` when the file is corrupted or mistyped, instead of disabling the mod.
- **CameraOverhaul**: catch the `LinkageError` instead of linking against the mod directly, so a mismatched version no longer crashes the game.
- **Matrix stack**: restore the stack in a fallback path when the primary restore does not run.
- **Entrypoints**: print the stack trace of a failed entrypoint instead of swallowing it.
- **Build**: drop the dead TaCZ Maven dependency (`maven.modrinth:timeless-and-classics-zero:kjph7s7Y`) that broke `gradle buildMod`.
- **Window title**: remove the leftover `@Overwrite` that appended debug text.

### Changed
- Version metadata set to 1.10.1, and the licence corrected to GPL-3.0-only to match `LICENSE`.
- Unsupported Minecraft versions show a clear error instead of loading the wrong core, and the snapshot version mapping is corrected.
- README gains build instructions and support notes; the `en_us` "Corsshair" typo is fixed.

### Known limitations
- In-game testing covers Minecraft 1.20.1 / Forge 47.4.28 only. The historical build covered the included version modules, and other combinations were not game-tested. See [../TESTING.md](../TESTING.md).
- The precise `renderCrosshair` scope applies to Forge 1.20.x. Fabric builds and older Forge builds keep the earlier behaviour.
- Third-party crosshair and HUD combinations were not tested, and the charge bar (#6) plus upstream issues #12, #13, #14 and #16 remain unresolved.

See [修复记录](archive/修复记录.md) and [测试结果](archive/测试结果.md) for the full record (Chinese).
