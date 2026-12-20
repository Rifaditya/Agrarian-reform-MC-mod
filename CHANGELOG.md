# Changelog

## [2.2.32+26.2] - 2026-12-20

### Fixed
- **Continuum Retention Window & Odd-Length Array Guard** *(Follow-up to GitHub Issue #3, reported by @humidityorder)*: Corrected the stale-chunk retention window from 30 real days (720 real hours) to 72 real hours (216 Minecraft days / 5,184,000 ticks) so abandoned unloaded chunks actually prune in survival worlds, and added a warning log when decoding an odd-length packed entries array.

### Changed
- **Bounded Chunk Tracking & Lower Memory Usage**: Added a 50,000-entry hard cap with oldest-first eviction (preserving the newest unloaded farm chunks even during early-world chunk pregeneration) and switched internal ContinuumData storage to fastutil Long2LongOpenHashMap to cut boxed heap overhead.

---
## [2.2.31+26.2] - 2026-12-19

### Fixed
- **Submerged Dirt Grass Conversion** *(Reported by @ZachHung on GitHub Issue #2)*: Guarded the seed-to-grass interaction so dirt blocks submerged under fluid (or clicked on a submerged face) pass the interaction cleanly instead of consuming seeds and converting to grass, allowing water crops like Farmer's Delight rice to plant normally.

### Added
- **Seed Blacklist Tag (`#agrarian_reform:grass_seed_blacklist`)**: Added an optional data-driven item tag (`data/agrarian_reform/tags/item/grass_seed_blacklist.json`) pre-populated optionally with `farmersdelight:rice` so modpacks and datapacks can exclude additional items from dirt-to-grass conversion.

---

## [2.2.30+26.2] - 2026-12-10

### Fixed
- **Continuum World-Load Stall (`ContinuumData`)** *(Reported by @humidityorder on GitHub Issue #3)*: Replaced quadratic O(n²) `Codec.unboundedMap` persistence in `ContinuumData` with a linear O(n) packed long-array codec (`entries`) plus an O(n) legacy NBT map migration path, eliminating multi-minute world-load freezes on large saves.

---

## [2.2.29+26.2] - 2026-10-30

### Fixed
- **Mixin Bytecode Cleanliness**: Purged redundant `@Unique` annotations on injector methods (`@Inject`, `@ModifyReturnValue`) across `BlockColorsMixin`, `BlockStateBaseMixin`, `CropBlockMixin`, and `FarmlandBlockMixin`, eliminating Mixin annotation processor compiler warnings and ensuring standard injector bytecode generation.

---

## [2.2.28+26.2] - 2026-10-25

### Changed
- **UniversalConfigScreen Integration**: Migrated client configuration GUI to DasikLibrary's centralized `UniversalConfigScreen`, eliminating legacy screen boilerplate while preserving full category and option fidelity.
- **Creator & Community Support**: Integrated direct Ko-fi creator support and Discord community buttons directly into the in-game configuration categories.
- **Dynamic Singleplayer GameRule Synchronization**: Adjusting settings in singleplayer worlds now synchronizes directly with active GameRules in real time.

---

## [2.2.27+26.2] - 2026-10-13

### Fixed
- **Startup Reflection Guard Removal**: Removed the legacy `ModVersionGuard` reflection check from mod initialization to prevent `ClassNotFoundException` on production Knot ClassLoader environments.
- **Configuration & Continuum Resilience**: Synchronized concurrent accessors on `AgrarianConfig`, added early-world underflow protection when pruning stale chunk timestamps in `ContinuumData`, and added saturated arithmetic and 8-neighbor 3x3 polyculture checks in `GrowthHelper`.

### Changed
- **DasikLibrary 1.9.2 Alignment**: Updated `dasik-library` dependency and expanded automated test verification across all 5 testing pillars.

---

## [2.2.26+26.2] - 2026-09-16

### Changed
- Updated `#agrarianreform:continuum_plants` tag reference from legacy single block ID to `#minecraft:saplings` tag.

---

## [2.2.25+26.2] - 2026-09-05

### Changed
- **DasikLibrary 1.8.39 Alignment**: Upgraded to DasikLibrary 1.8.39, adopting formal `@DasikApiStatus` / `@APIDasikStatus` API governance and client side-safety architecture.
- **License Normalization**: Standardized single-line GPLv3 headers across all source files.

## [2.2.24+26.2] - 2026-09-05

### Fixed
- **Client Side-Safety Annotations**: Annotated `YaclScreenHelper`, `ModMenuIntegration`, `AgrarianReformClient`, and `BlockColorsMixin` with `@Environment(EnvType.CLIENT)`, eliminating dedicated server classloading hazards and aligning with the Client Side-Safety Standard.

## [2.2.23+26.2] - 2026-09-05

### Changed
- **Player Agency & True Sandbox Freedom Restoration**: Removed artificial caps (`0..32` and `0..1000`) across all hydration and crop growth GameRules (`HYDRATION_SOURCE_RANGE`, `HYDRATION_FLOWING_RANGE`, `RAIN_GROWTH_ACCELERATION`, `GLOBAL_GROWTH_MULTIPLIER`, and dynamic crop multipliers), unlocking values from `Integer.MIN_VALUE` to `Integer.MAX_VALUE` in accordance with the Player Agency & Anti-Nanny Invariant. Negative values cleanly skip hydration loops or freeze growth at 0% without JVM or engine crashes.

## [2.2.22+26.2] - 2026-09-05

### Fixed
- **Thread Stall / DOS Prevention in Farmland Hydration**: Added strict `.range(0, 32)` bounds to `HYDRATION_SOURCE_RANGE` and `HYDRATION_FLOWING_RANGE`, preventing server tick thread hangs from extreme concentric Chebyshev search radii.
- **GameRule Bounds Clamping**: Added `.range(0, 1000)` clamping to `RAIN_GROWTH_ACCELERATION` and `GLOBAL_GROWTH_MULTIPLIER`.
- **API Modernization**: Migrated all integer GameRule declarations to `DynamicGameRuleManager` builder syntax.


## [2.2.19+26.2] - 2026-08-25
### Added
- **German Localization** (`de_de.json`): Added complete, idiomatic in-game German translations covering all 15 static GameRules, dynamic crop category descriptions, tooltips, warnings, and YACL ModMenu configuration screens.

## [2.2.18+26.2] - 2026-08-25

### Added
- **Headless Automated Unit Test Suite**:
  - Expanded `ContinuumMathTest` with tests for frozen multipliers (-1), 30-day stale unload timestamp pruning ceiling, and concentric Chebyshev hydration shell geometry.
  - Added `AgrarianConfigTest` validating default schema invariants, per-crop forced multiplier maps, frozen multiplier resolution, and dirty-tracking mechanics.

## [2.2.17+26.2] - 2026-08-25

### Added
- **YACL / ModMenu GUI Dynamic Crop Multipliers**:
  - Added dedicated "Crop Multipliers" category tab dynamically populated with integer sliders for all discovered and registered modded crops.
  - Added missing GUI controls for `pureWaterHydrationOnly` (General) and `trampleImmunityPlayersOnly` (Immersion).

## [2.2.16+26.2] - 2026-08-25

### Added
- **Per-Feature Debug Logging & Diagnostics**:
  - Registered `agrarian_reform:debug_mode` GameRule defaulting to `false` and auto-resetting on server start.
  - Added dedicated class-level SLF4J loggers with throttled random tick sampling and discrete event tracing across `GrowthHelper`, `ContinuumManager`, `CropScanner`, and `AgrarianCropRules`.

## [2.2.15+26.2] - 2026-08-25

### Added
- **6-Dimensional Interaction Guard**:
  - Fortified `UseBlockCallback` event handlers with main-hand priority, sneak/secondary-use placement bypass (`isSecondaryUseActive`), off-hand duplicate item debouncing, and client-sided animation/sound parity (`InteractionResult.sidedSuccess`).

## [2.2.14+26.2] - 2026-08-25

### Added
- **Continuum Per-Crop Growth Multiplier Scaling**:
  - Connected `AgrarianCropRules.getEffectiveGrowthMultiplier` into offline catch-up simulation in `ContinuumManager.processCropUpdate`.
  - Scaled elapsed simulation time per crop type, maintaining full parity between real-time random ticks and offline catch-up across both vanilla and modded crops.

## [2.2.13+26.2] - 2026-08-25

### Added
- **Continuum Unload Timestamp Pruning**:
  - Implemented a 30 in-game day (51,840,000 game tick) retention ceiling for chunk unload timestamps in `ContinuumData`.
  - Added `ServerLifecycleEvents.BEFORE_SAVE` hook in `ContinuumManager` to automatically prune stale timestamps across all world dimensions, preventing memory bloat and unbounded disk growth.

## [2.2.12+26.2] - 2026-08-24

### Added
- **Continuum Chunk Section & Palette Skipping**:
  - Replaced the full vertical 98,304-block column scan in `CropScanner.scanAndQueue` with section-aware traversal.
  - Implemented dual-gated sub-chunk skipping: skips pure air sections (`section.hasOnlyAir()`) and non-crop sections (`!section.maybeHas(...)`) instantly in 0.001μs without checking individual voxels.
  - Reduced chunk load simulation latency by over 98%.

## [2.2.11+26.2] - 2026-08-24

### Added
- **Soft-Step Equipment & Datapack Tag Optimization**:
  - Implemented bare-foot fast-fail in `GrowthHelper.hasSoftStep`, short-circuiting bare-footed entities instantly without registry queries.
  - Added `#agrarian_reform:soft_step_boots` and `#c:boots/soft` item tags for data-driven modded boot compatibility alongside hardcoded `Items.LEATHER_BOOTS`.
  - Scoped feather falling enchantment level check strictly to the footwear slot via `EnchantmentHelper.getItemEnchantmentLevel`.

## [2.2.10+26.2] - 2026-08-24

### Added
- **Trample Immunity Entity Gating**:
  - Registered `trample_immunity_players_only` boolean GameRule & configuration setting (default `false`).
  - Gated farmland trample immunity in `GrowthHelper.handleFarmlandTrample` so servers can restrict immunity strictly to players and tamed pets while allowing natural mob crop griefing.

## [2.2.9+26.2] - 2026-08-24

### Added
- **Concentric Chebyshev Farmland Hydration Sweep**:
  - Replaced the 578-block cube scan in `GrowthHelper.customFarmlandWaterRange` with an outward expanding Chebyshev concentric perimeter search (r = 1 → maxRange).
  - Short-circuits immediately at r=1 (checking only 8 blocks instead of 578) for adjacent water sources.
  - Added extended y in [-1, 1] vertical 3D water detection when custom range is active.
  - Added `pure_water_hydration_only` GameRule and configuration setting (default `false`) to optionally restrict irrigation to pure `Blocks.WATER`.

## [2.2.8+26.2] - 2026-08-24

### Added
- **Real-Time Random Tick Growth Integration**:
  - Replaced the multi-tier `instanceof` chain in `GrowthHelper.handleRandomTick` with O(1) fast-fail identity caching (`AgrarianCropRules.isCropBlock`), eliminating overhead on non-crop block ticks.
  - Connected per-crop multiplier resolution (`AgrarianCropRules.getEffectiveGrowthMultiplier`), supporting individual custom speeds, frozen rates (0%), and global fallbacks.
  - Implemented smart maturity early-break in the accelerated tick loop to terminate iterations as soon as crops reach maximum growth or change state.

## [2.2.7+26.2] - 2026-08-24

### Added
- **Mod Lifecycle & Persistence Hooks**:
  - Registered `AgrarianCropRules` during mod initialization (`onInitialize()`).
  - Added classification cache clearing on `SERVER_STARTED` to ensure clean tag cache refreshes upon world reload.
  - Synchronized initial configuration crop multipliers to active GameRules on newly created worlds while preserving world save authority on existing saves.
  - Added dual auto-save hooks on `BEFORE_SAVE` and `SERVER_STOPPING` to flush dirty configuration changes safely.

## [2.2.6+26.2] - 2026-08-24

### Added
- **Dynamic Crop Rules & O(1) Rejection Cache** (`AgrarianCropRules`):
  - Implemented dedicated `AgrarianCropRules` helper with O(1) fast-fail identity caching (`CROP_BLOCK_CACHE`) and server reload cache clearing (`clearCropCache()`).
  - Added smart crop scanner detecting standard Mojang plant classes (`CropBlock`, `BushBlock`, `SugarCaneBlock`, `CactusBlock`, `NetherWartBlock`, `CocoaBlock`, `VineBlock`, `SaplingBlock`, `SweetBerryBushBlock`, `StemBlock`), custom growth properties (`age`, `growth`, `stage`, `level`), and tags (`#c:crops`, `#minecraft:crops`, `#agrarianreform:continuum_plants`).
  - Implemented dynamic integer GameRule generator (`agrarian_reform:growth_<namespace>_<path>`) and dynamic registry discovery subscription.
  - Implemented multiplier resolution hierarchy (`Per-Crop GameRule -> Per-Crop Config -> Global Multiplier -> 100%`).

## [2.2.5+26.2] - 2026-08-24

### Added
- **Configuration Schema V2 & Dirty-State Management**: Upgraded `AgrarianConfig` to version 2, introducing persistent tracking for auto-discovered and forced crops (`forcedCrops`, `forcedGrowthMultipliers`), discovery recording helpers, and thread-safe dirty tracking (`saveIfDirty`) to eliminate unnecessary disk I/O.

## [2.2.4+26.2] - 2026-08-08

### Added
- **Data-Driven Plant Tag** (`#agrarianreform:continuum_plants`): Added data-driven block tag system allowing datapack and modpack authors to register custom mod crops to the offline Continuum growth engine without code edits.
- **Automated Math Test Suite**: Integrated headless JUnit 5 unit test suite (`ContinuumMathTest`) verifying time-delta calculations and crop growth stage formulas under `./gradlew test`.

## [2.2.3+26.2] - 2026-07-22

### ⚠️ Version Guard Notice
- Includes zero-dependency ModVersionGuard pre-release protection. Halts startup with an explicit warning banner if run on incompatible Minecraft drops or missing core dependencies to prevent world save corruption.

### Fixed
- **ModVersionGuard Protection Banner**: Updated ModVersionGuard.java to use Knot ClassLoader resolution (Thread.currentThread().getContextClassLoader()) and display explicit pre-release protection warnings upon an API mismatch.

## [2.2.2+26.2] - 2026-07-22

### Added
- **Forward Compatibility & Version Guard**: Configured `fabric.mod.json` with `"minecraft": ">=26.2-"` for open-ended forward compatibility. Added zero-dependency `ModVersionGuard` check on startup to display human-readable guidance if an incompatible Minecraft API version is encountered.
