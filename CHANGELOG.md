# Changelog - Agrarian Reform

## [2.2.32+26.1.2] - 2026-12-20

### Fixed
- **Continuum Retention Window & Odd-Length Array Guard** *(Follow-up to GitHub Issue #3, reported by @humidityorder)*: Corrected the stale-chunk retention window from 30 real days (720 real hours) to 72 real hours (216 Minecraft days / 5,184,000 ticks) so abandoned unloaded chunks actually prune in survival worlds, and added a warning log when decoding an odd-length packed entries array.

### Changed
- **Bounded Chunk Tracking & Lower Memory Usage**: Added a 50,000-entry hard cap with oldest-first eviction (preserving the newest unloaded farm chunks even during early-world chunk pregeneration) and switched internal ContinuumData storage to fastutil Long2LongOpenHashMap to cut boxed heap overhead.

---
## [2.2.31+26.1.2] - 2026-12-19

### Fixed
- **Submerged Dirt Grass Conversion** *(Reported by @ZachHung on GitHub Issue #2)*: Guarded the seed-to-grass interaction so dirt blocks submerged under fluid (or clicked on a submerged face) pass the interaction cleanly instead of consuming seeds and converting to grass, allowing water crops like Farmer's Delight rice to plant normally.

### Added
- **Seed Blacklist Tag (`#agrarian_reform:grass_seed_blacklist`)**: Added an optional data-driven item tag (`data/agrarian_reform/tags/item/grass_seed_blacklist.json`) pre-populated optionally with `farmersdelight:rice` so modpacks and datapacks can exclude additional items from dirt-to-grass conversion.

---

## [2.2.30+26.1.2] - 2026-12-10

### Fixed
- **Continuum World-Load Stall (`ContinuumData`)** *(Reported by @humidityorder on GitHub Issue #3)*: Replaced quadratic O(n²) `Codec.unboundedMap` persistence in `ContinuumData` with a linear O(n) packed long-array codec (`entries`) plus an O(n) legacy NBT map migration path, eliminating multi-minute world-load freezes on large saves.

---

## [2.2.29+26.1.2] - 2026-10-30

### Fixed
- **Mixin Bytecode Cleanliness**: Purged redundant `@Unique` annotations on injector methods (`@Inject`, `@ModifyReturnValue`) across `BlockColorsMixin`, `BlockStateBaseMixin`, `CropBlockMixin`, and `FarmlandBlockMixin`, eliminating Mixin annotation processor compiler warnings and ensuring standard injector bytecode generation.

---

## [2.2.28+26.1.2] - 2026-10-25

### Changed
- **UniversalConfigScreen Integration**: Migrated client configuration GUI to DasikLibrary's centralized `UniversalConfigScreen`, eliminating legacy screen boilerplate while preserving full category and option fidelity.
- **Creator & Community Support**: Integrated direct Ko-fi creator support and Discord community buttons directly into the in-game configuration categories.
- **Dynamic Singleplayer GameRule Synchronization**: Adjusting settings in singleplayer worlds now synchronizes directly with active GameRules in real time.

---

## [2.2.27+26.1.2] - 2026-10-13

### Added
- **Full v2.2.27 Parity Alignment**: Upgraded MC 26.1.2 to complete feature and architectural parity with the v2.2.27 lead, including Dynamic Crop Multipliers (`agrarian_reform:growth_<namespace>_<path>`), Universal Bone Meal mechanics (Sugar Cane, Cactus, Nether Wart, Cocoa, Vines), YACL v3 / ModMenu configuration screen with dynamic crop tab and Ko-fi support integration, German localization (`de_de.json`), data-driven `#agrarian_reform:soft_step_boots` and `#c:boots/soft` tags, and concentric Chebyshev farmland hydration sweeps.
- **30-Day Continuum Pruning & Sub-Chunk Palette Skipping**: Added automatic 30-day stale chunk unload timestamp pruning with early-world underflow protection and section-aware sub-chunk palette skipping during offline crop catch-up.

### Fixed
- **Startup Reflection Guard Removal**: Removed legacy reflection startup guards to guarantee Knot ClassLoader safety across dedicated servers and clients.
- **Thread-Safe Configuration & Saturated Growth Math**: Synchronized concurrent accessors on `AgrarianConfig` and added saturated arithmetic and 8-neighbor 3x3 polyculture checks in `GrowthHelper`.

---

## [1.2.7+R-26.1.2] - 2026-06-12
### Added
- **Right-Click Harvest**: Capability to right-click fully grown crops to harvest and automatically replant them. Gated by `right_click_harvest` GameRule.
- **Modded Crops Compatibility**: Supports all vanilla and modded crops dynamically using block state property queries.
- **Soil Restoration**: Ability to grow grass on Dirt blocks by right-clicking them with seed items. Gated by `seeds_grow_grass` GameRule.

### Changed
- **Dependencies**: Updated DasikLibrary dependency to `1.6.9+build.24`.

## [1.2.0+build.3] - 2026-06-12
### Added
- **Localization**: Added missing translation keys and description tooltips for the `always_wet_farmland` GameRule.

### Fixed
- **Logic**: Fixed rustle sound cooldown being shared across ALL blocks of the same crop type (singleton bug). Cooldown is now tracked per-entity via static map.
- **Dependencies**: Upgraded Fabric API from `0.142.1+26.1` to `0.145.4+26.1.2` (fixes `GlobalAttachmentsProvider` missing class build failure).

### Changed
- **Cleanup**: Removed unused imports from client class.

## [1.2.0+build.2] - 2026-04-17
### Fixed
- **CRITICAL**: Moved `BlockColorsMixin` to client-only mixin array — previously in shared array, causing `ClassNotFoundException` crash on dedicated servers.
- **Trample Logic**: Removed `agrarianreform$forceTrample` HEAD inject which bypassed vanilla's `mob_griefing` GameRule and entity size checks, incorrectly allowing small mobs to trample farmland.
- **Trample Logic**: Cleaned dead comment block inside `agrarianreform$wrapTurnToDirt` — WrapOperation is now the sole soft-step protection mechanism, correctly cooperating with vanilla's trample criteria.
- **Thread Safety**: `ContinuumManager.UPDATE_QUEUE` migrated from `ArrayDeque` (not thread-safe) to `ConcurrentLinkedQueue`.
- **Cleanup**: Removed unused `AgrarianReformFabricClient.java` stub (not referenced by `fabric.mod.json`).
- **Cleanup**: Removed unused `CompoundTag` and `HolderLookup` imports from `ContinuumData.java`.

## [1.2.0+build.1] - 2026-04-13
### Added
- **Hydro-Dynamics**: Implemented the `always_wet_farmland` GameRule to force farmland hydration regardless of water proximity.

### Changed
- **API**: Migrated to Minecraft version `26.1.2` and Fabric Loader `0.18.4`.
- **Dependencies**: Updated to DasikLibrary `1.6.9+build.15`.

## [1.1.0+build.18] - 2026-03-03
### Fixed
- **Continuum**: Fixed "Not a string" serialization crash when saving world data by correctly stringifying map keys.

## [1.1.0+build.17] - 2026-03-02
### Added
- **Continuum**: Full vertical scanning support. Crops in underground farms and multi-story greenhouses now simulate offline growth correctly.
- **Continuum**: Integrated Polyculture/Biodiversity growth bonuses into offline simulation math.

### Changed
- **Optimization**: Optimized Farmland hydration checks with a fast-fail path for vanilla ranges, improving server TPS on large farms.
- **Technical**: Renamed internal GameRule variables (removed `HYDRO_` prefix) for better code maintainability.

### Fixed
- **Logic**: Fixed Rain Growth Spurt bug where vanilla random ticks could overwrite modded growth boosts.
- **Localization**: Updated GameRule descriptions in `en_us.json` to accurately reflect data types (Int vs Boolean).


## [1.0.0+build.16] - 2026-03-02
### Fixed
- **Visuals**: Shortened GameRule prefixes from "Agrarian Reform:" to "AR:" for better UI fit and scannability.

## [1.0.0+build.15] - 2026-03-02
### Fixed
- **Visuals**: Implemented "Visual Refinement" for GameRule UI.
- **Visuals**: Hardcoded `Agrarian Reform: ` prefix in all translations for a premium, namespaced look.
- **Technical**: Renamed Mod ID to `agrarian_reform` (underscore) for cleaner technical fallbacks and standardisation.
- **Technical**: Simplified internal GameRule IDs (removed redundant `hydro_` prefix).
- **Technical**: Renamed mixin config to `agrarian_reform.mixins.json` for consistency.

## [1.0.0+build.14] - 2026-03-02
### Fixed
- **Localization**: Implemented "Nuclear Lang Fix" with dual dot/colon translation variants.
- **Assets**: Standardised asset namespace to `agrarian-reform` (fixed folder name mismatch).
- **Metadata**: Updated `fabric.mod.json` icon path to match the new namespace.

## [1.0.0+build.13] - 2026-03-01
### Fixed
- Corrected GameRule translation keys (switched from colon to dot notation).
- Added `.description` suffix to all GameRule tooltips for Snapshot 10 compatibility.
- Verified custom category key format: `gamerule.category.agrarian-reform.agrarian_reform`.

## [1.0.0+build.12] - 2026-03-01
- **UX**: Implemented detailed, premium tooltips for all GameRules in the UI.
- **FIX**: Added missing translation for the custom "Agrarian Reform" GameRule category.
- **FIX**: Corrected namespaced translation keys for 100% UI visibility in Snapshot 26.1.

## [1.0.0+build.11] - 2026-03-01
- **FIX**: Pivoted GameRule registration to **DasikLibrary API**.
- **FIX**: Added namespaced IDs (`agrarian-reform:`) to all GameRules for Snapshot 26.1 UI visibility.
- **NEW**: Custom "Agrarian Reform" category in the Edit Game Rules menu.
- **REF**: Cleaned up native Registry calls in Mixins for safe retrieval.

## [1.0.0+build.10] - 2026-03-01

### Fixed
- **Rendering API**: Fully migrated to Snapshot 26.1 `BlockColorRegistry` and `BlockAndTintGetter`.
- **Time API**: Updated morning dew effect to use `Level.getOverworldClockTime()`.
- **Data Persistence**: Fixed `SavedDataType` type mismatch in `ContinuumData`.
- **Infrastructure**: Optimized build configuration with Yarn mappings and unified sources for Snapshot compatibility.

## [1.0.0+build.3] - 2026-03-01

### Added
- Integrated "The Farm Plot" (Instant Gratification) features.
- New GameRule: `totalTrampleImmunity` (Toggleable).
- New GameRule: `hydroPolycultureBoost` (Toggleable).

## [1.0.0+build.2] - 2026-03-01

### Fixed
- Major API migration to Minecraft 26.1 Snapshot 10.
- Rewrote GameRules to use native Vanilla registration.
- Fixed `ContinuumManager` chunk load lambda signature.
- Corrected `CropBlock` and `FarmlandBlock` Mixins for Snapshot 10 compatibility.
- Fixed `GRASS_HIT` sound event naming.

### Added
- Functional `The Continuum` offline simulation.
- Polyculture growth bonuses.

## [1.0.0+build.1] - 2026-03-01

### Added
- Initial release (Bootstrap version).
