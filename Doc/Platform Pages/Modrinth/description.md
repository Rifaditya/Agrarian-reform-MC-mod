<p align="center">
  <a href="https://discord.gg/EV99bgAFqb"><img src="https://img.shields.io/badge/Discord-Join_Community-5865F2?style=for-the-badge&logo=discord&logoColor=white" alt="Join Discord"></a>
  <a href="https://modrinth.com/mod/fabric-api"><img src="https://img.shields.io/badge/Requires-Fabric_API-blue?style=for-the-badge&logo=fabric" alt="Requires Fabric API"></a>
  <a href="https://modrinth.com/mod/dasik-library"><img src="https://img.shields.io/badge/Requires-Dasik_Library-purple?style=for-the-badge" alt="Requires Dasik Library"></a>
  <img src="https://img.shields.io/badge/Environment-Server_&_Client-success?style=for-the-badge" alt="Server & Client">
  <img src="https://img.shields.io/badge/Language-Java_17_to_25-orange?style=for-the-badge&logo=java" alt="Java 17 to 25">
  <a href="https://rifaditya.github.io/DSRL/license.html"><img src="https://img.shields.io/badge/License-DSRL_v1.0-green?style=for-the-badge" alt="License DSRL v1.0"></a>
  <img src="https://img.shields.io/badge/Minecraft-1.20.1_to_26.3-brightgreen?style=for-the-badge" alt="Minecraft 1.20.1 to 26.3">
</p>

# Agrarian Reform

> **"Farming overhaul with right-click harvesting, expanded hydration, trample protection, and offline crop catch-up."**

Vanilla Minecraft farming relies on fixed 4-block irrigation boxes, breaking crops just to replant them, accidental soil trampling, and frozen growth whenever chunks unload.

**Agrarian Reform** expands agriculture cleanly without adding custom blocks or items: right-click mature crops to harvest and replant, hydrate larger fields from still sources or flowing streams, protect farmland with soft-step boots or trample rules, bone-meal desert/nether flora, grow grass from seeds on dirt, and catch up unloaded fields using **The Continuum** offline chunk simulation.

Part of the **Vanilla Outsider Collection** — mods that refine vanilla mechanics.

> [!NOTE]
> **1 Jar 1 Version Policy & Dependencies:**
> - **1 Jar 1 Version Policy:** I build **1 dedicated JAR for each Minecraft version** (`1.20.1`, `1.21.1`, `1.21.11`, `26.1.2`, `26.2`, `26.3`). Download the build matching your Minecraft installation.
> - **Required Dependencies:** Requires **[Fabric API](https://modrinth.com/mod/fabric-api)** and **[Dasik Library](https://modrinth.com/mod/dasik-library)** (`>=1.1.0` / `>=1.3.0` on `1.20.1`–`1.21.11`, `>=1.11.0` on `26.x`).
> - **Dedicated Server Ready:** Server-side compatible (`vanilla` clients can connect and harvest normally without downloading Agrarian Reform).

---

## Features

### Right-Click Quick Harvest & Replanting
- **One-Click Harvesting:** Right-click mature crops (Wheat, Carrots, Potatoes, Beetroot, Nether Wart, Cocoa, age-based bush crops excluding stems, and upper Sugar Cane columns) to drop harvest items and reset crop age to `0`.
- **Main-Hand Debounce & Tool Fortune:** Prevents duplicate clicks and calculates Fortune enchantments (`Block.getDrops`) without consuming tool durability.
- **Sugar Cane Harvesting:** Right-clicking a tall Sugar Cane stalk harvests upper blocks cleanly while leaving the base block planted.

### Extended Hydration & Capillary Action
- **Still Source Radius:** Expands farmland hydration from vanilla's `4`-block box to `8` blocks by default (`agrarian_reform:hydration_source_range`).
- **Flowing Water Capillary Range:** Flowing streams hydrate farmland up to `4` blocks away by default (`agrarian_reform:hydration_flowing_range`).
- **Moisture & Water Filters:** Toggle permanent moisture (`always_wet_farmland`) or strict vanilla water checks (`pure_water_hydration_only`).

### Polyculture, Rain Acceleration & Feedback
- **Biodiversity Bonus:** Mixed adjacent crop types add a `+10%` (`+0.10f`) growth probability boost (`growth_biodiversity_bonus`).
- **Rain Spurt:** Sky-exposed crops gain bonus growth acceleration during rain (`rain_growth_acceleration`).
- **Particles & Audio:** Subtle vitality particles (`ambient_vitality_particles`) and rustling sounds (`ambient_crop_rustle`) when enabled.

### Soft-Step Boots & Farmland Trample Protection
- **Soft-Step Protection:** Leather boots, boots in `#agrarian_reform:soft_step_boots` or `#c:boots/soft`, and **Feather Falling** boots avoid trampling tilled soil.
- **Trample Rules:** Configure full trample immunity (`total_trample_immunity`) or limit immunity strictly to players and pets (`trample_immunity_players_only`).

### The Continuum: Offline Chunk Catch-Up
- **Time-Delta Catch-Up:** When unloaded chunks reload, `ContinuumManager` calculates elapsed time and advances eligible plants (standard crops, Sugar Cane, Cactus, Nether Wart, Cocoa, Sweet Berries, Vines, and Saplings).
- **Throttled Processing:** Processes offline catch-up in throttled batches (`5` crops per tick) to limit tick spikes on chunk load.

### Universal Bone Meal, Seeds-to-Grass & Per-Crop Rules
- **Universal Bone Meal:** Enables bone-meal growth on Cactus, Sugar Cane, Nether Wart, Cocoa, and Vines (`universal_bonemeal`).
- **Seeds Grow Grass:** Right-clicking dirt with `#minecraft:chicken_food` seeds consumes a seed to turn dirt into a Grass Block (`seeds_grow_grass`).
- **Dynamic Per-Crop GameRules:** Automatically registers `agrarian_reform:growth_<namespace>_<path>` GameRules across registered blocks (`0` inherits global, `100` = `1x`, `-1` freezes growth), alongside `global_growth_multiplier`.

### Compatibility & Client Configuration
- **Server-Side Compatible:** Full server-side mechanics work for connecting `vanilla` clients.
- **Optional Client GUI:** Newer builds integrate **ModMenu + YACL v3** (powered by Dasik Library's `UniversalConfigScreen`) in singleplayer to edit config defaults. *(Note: Agrarian Reform does not include Jade/WTHIT tooltip plugins or Cloth Config hooks.)*

---

## Quick Reference Matrix

| Gameplay Feature | Vanilla Minecraft | Agrarian Reform |
| :--- | :--- | :--- |
| **Harvesting** | Break crop & manually replant | Right-click mature crop to harvest and replant |
| **Still Water Hydration** | `4`-block Chebyshev box | `8`-block radius default (configurable) |
| **Flowing Water Hydration** | `0` blocks | `4`-block capillary range default |
| **Companion Planting** | No effect | `+10%` growth boost (`growth_biodiversity_bonus`) |
| **Trample Protection** | Breaks soil on jump | Leather, Feather Falling, `#c:boots/soft`, or trample rules |
| **Offline Crop Catch-Up** | Paused when chunk unloads | Throttled catch-up on chunk load (`5` crops/tick) |
| **Bone Meal Flora** | Excludes Cactus, Sugar Cane, Wart | Works across Sugar Cane, Cactus, Nether Wart, Cocoa, Vines |
| **Dirt Conversion** | Grass spread / Silk Touch | Right-click dirt with `#minecraft:chicken_food` seeds |

---

## Configuration & Native GameRules

> [!IMPORTANT]
> **Config vs. In-Game GameRules:** `config/agrarian-reform.json` defines defaults for newly created worlds. In existing worlds, adjust settings live via the **Edit Game Rules** screen or vanilla `/gamerule`.

Example `/gamerule` commands:

```text
/gamerule agrarian_reform:hydration_source_range 12
/gamerule agrarian_reform:total_trample_immunity true
/gamerule agrarian_reform:global_growth_multiplier 150
/gamerule agrarian_reform:growth_minecraft_sugar_cane -1
```

| GameRule Name | Type | Default | Native Range (YACL GUI Cap) | Description |
| :--- | :---: | :---: | :--- | :--- |
| `agrarian_reform:hydration_source_range` | `Integer` | `8` | Unbounded (`0–32` YACL) | Still water farmland hydration radius. |
| `agrarian_reform:hydration_flowing_range` | `Integer` | `4` | Unbounded (`0–32` YACL) | Flowing water hydration radius. |
| `agrarian_reform:pure_water_hydration_only` | `Boolean` | `false` | `true` / `false` | Restricts hydration to vanilla water blocks only. |
| `agrarian_reform:growth_biodiversity_bonus` | `Boolean` | `true` | `true` / `false` | Adds `+10%` growth probability near distinct crop types. |
| `agrarian_reform:rain_growth_acceleration` | `Integer` | `1` | Unbounded (`0–10` YACL) | Bonus growth stages for sky-exposed crops in rain. |
| `agrarian_reform:total_trample_immunity` | `Boolean` | `false` | `true` / `false` | Prevents farmland trampling across entities. |
| `agrarian_reform:trample_immunity_players_only` | `Boolean` | `false` | `true` / `false` | Restricts trample protection to players and pets. |
| `agrarian_reform:always_wet_farmland` | `Boolean` | `false` | `true` / `false` | Keeps farmland hydrated without nearby water. |
| `agrarian_reform:seeds_grow_grass` | `Boolean` | `true` | `true` / `false` | Enables dirt-to-grass conversion with seeds. |
| `agrarian_reform:right_click_harvest` | `Boolean` | `true` | `true` / `false` | Enables one-click harvest and auto-replant. |
| `agrarian_reform:universal_bonemeal` | `Boolean` | `true` | `true` / `false` | Allows bone meal on Cactus, Sugar Cane, Wart, Cocoa, Vines. |
| `agrarian_reform:global_growth_multiplier` | `Integer` | `100` | Unbounded (`0–10000` YACL) | Global crop growth speed percentage (`100` = `1x`). |
| `agrarian_reform:ambient_crop_rustle` | `Boolean` | `true` | `true` / `false` | Enables brush audio feedback on mature crops. |
| `agrarian_reform:ambient_vitality_particles` | `Boolean` | `true` | `true` / `false` | Emits green sparkle cues when crops grow. |
| `agrarian_reform:debug_mode` | `Boolean` | `false` | `true` / `false` | Enables per-feature diagnostic logs. |
| `agrarian_reform:growth_<ns>_<path>` | `Integer` | `0` | Per-crop dynamic rule | Multiplies specific crop growth (`0` = global, `-1` = freeze). |

---

## Operational Playbook

1. **Install:** Place `agrarian-reform-*.jar` with **Fabric API** and **Dasik Library** into your `mods/` folder.
2. **Design Wider Fields:** With `hydration_source_range = 8`, a single water source covers a `17x17` field, and `4`-block stream irrigation supports natural hillside terraces.
3. **Alternate Crop Rows:** Plant alternating crops side-by-side (e.g., Wheat next to Carrots and Potatoes) to trigger the `+10%` polyculture bonus.
4. **Right-Click with Fortune:** Harvest mature crops with a Fortune tool to boost drops without tool wear.
5. **Protect Fields:** Equip Leather / Feather Falling boots or enable `total_trample_immunity` via `/gamerule`.

---

## Support & Credits

<p align="center">
  <a href="https://ko-fi.com/dasikigaijin/tip"><img src="https://img.shields.io/badge/Ko--fi-Support%20Me-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white" alt="Ko-fi"></a>
  <a href="https://sociabuzz.com/dasikigaijin/tribe"><img src="https://img.shields.io/badge/SocioBuzz-Local_Support-7BB32E?style=for-the-badge" alt="SocioBuzz"></a>
  <a href="https://saweria.co/DasikIgaijinn"><img src="https://img.shields.io/badge/Saweria-Local_Support-FFA500?style=for-the-badge" alt="Saweria"></a>
</p>

> [!NOTE]
> **Indonesian Users:** SocioBuzz and Saweria support local payment methods (Gopay, OVO, Dana, etc.) if you want to support me without using PayPal or Ko-fi.

| Role / Property | Author / Link |
| :--- | :--- |
| **Creator / Author** | **Dasik** (Rifaditya) |
| **Community** | [Official Discord](https://discord.gg/EV99bgAFqb) |
| **Collection** | Vanilla Outsider Collection |
| **License** | [Dasik Source-on-Request License (DSRL v1.0)](https://rifaditya.github.io/DSRL/license.html) |
| **Documentation** | [Official Studio Docs](https://dasik-mc-studio.pages.dev/vanilla-outsider-agrarian-reform/) |

> [!IMPORTANT]
> **Modpack Permissions & Distribution:**<br>
> You are welcome to include this mod in any modpack on active official platforms. However, the mod file must be downloaded directly through official distribution channels (**Modrinth** or **CurseForge**). Re-uploading, mirroring, or redistributing the original mod JAR to third-party mirror sites, scraper portals, or unauthorized launchers is prohibited.
> <br><br>
> **License & Fork Guidelines (DSRL v1.0):**<br>
> This project is licensed under [**DSRL v1.0**](https://rifaditya.github.io/DSRL/license.html). Substantial forks or community ports must credit Dasik (Rifaditya), remain under **DSRL v1.0**, and use a distinct name, ID, and icon.<br>
> **Zero-change 1:1 re-uploads or clone forks without meaningful functional changes are not permitted.**

---

<p align="center">
  <strong>Made for the Minecraft community</strong><br>
  <em>Part of the Vanilla Outsider Collection</em><br>
  <em>Last updated: December 9, 2026</em><br>
  <em>Description last updated: December 9, 2026</em>
</p>
