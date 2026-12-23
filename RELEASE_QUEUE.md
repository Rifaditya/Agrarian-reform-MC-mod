# 📋 Agrarian Reform Release Queue & Backlog (MC 1.21.11)

- [ ] **`1.0.8+1.21.11`** (2026-12-20) - Fix ContinuumData 72-real-hour retention window (5,184,000 ticks), add 50,000-chunk oldest-first cap, switch to Long2LongOpenHashMap, and warn on odd-length packed arrays [BL-AR-015].
- [ ] **`1.0.7+1.21.11`** (2026-12-19) - Prevent submerged dirt-to-grass conversion and add #agrarian_reform:grass_seed_blacklist exclusion tag [BL-AR-014].
- [ ] **`1.0.6+1.21.11`** (2026-12-10) - Replace O(n^2) Codec.unboundedMap in ContinuumData with O(n) packed codec and legacy migration [BL-AR-013].
- [x] **`1.0.5+1.21.11`** (2026-10-30) - Multi-era bytecode parity alignment and mixin injector cleanliness [BL-AR-009].
- [SUPERSEDED] **`1.0.4+1.21.11`** (2026-10-25) - Migrate client config GUI to UniversalConfigScreen with Ko-fi & Discord support buttons and singleplayer GameRule sync.
- [SUPERSEDED] **`1.0.3+1.21.11`** (2026-10-18) - Fixes FarmlandBlockMixin fallOn MixinApplyError during client bootstrap.
- [x] **`1.0.2+1.21.11`** (2026-10-13) - SUPERSEDED (crashed on client startup due to FarmlandBlockMixin fallOn MixinApplyError; superseded by 1.0.3+1.21.11)
- [x] **`1.0.1+1.21.11`** (2026-10-10) - SUPERSEDED (crashed on client startup due to FarmlandBlockMixin fallOn MixinApplyError; superseded by 1.0.3+1.21.11)
