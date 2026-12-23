<p align="center">
  <a href="https://discord.gg/EV99bgAFqb"><img src="https://img.shields.io/badge/Discord-Join_Community-5865F2?style=for-the-badge&amp;logo=discord&amp;logoColor=white" alt="Join Discord"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/fabric-api"><img src="https://img.shields.io/badge/Requires-Fabric_API-blue?style=for-the-badge&amp;logo=fabric" alt="Requires Fabric API"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/dasik-libary"><img src="https://img.shields.io/badge/Requires-Dasik_Library-purple?style=for-the-badge" alt="Requires Dasik Library"></a>
  <img src="https://img.shields.io/badge/Environment-Server_&amp;_Client-success?style=for-the-badge" alt="Server &amp; Client">
  <img src="https://img.shields.io/badge/Language-Java_17_to_25-orange?style=for-the-badge&amp;logo=java" alt="Java 17 to 25">
  <a href="https://rifaditya.github.io/DSRL/license.html"><img src="https://img.shields.io/badge/License-DSRL_v1.0-green?style=for-the-badge" alt="License DSRL v1.0"></a>
  <img src="https://img.shields.io/badge/Minecraft-1.20.1_to_26.3-brightgreen?style=for-the-badge" alt="Minecraft 1.20.1 to 26.3">
</p>
<h2>Agrarian Reform</h2>
<blockquote><p><strong>"Farming overhaul with right-click harvesting, expanded hydration, trample protection, and offline crop catch-up."</strong></p></blockquote>
<p>Vanilla Minecraft farming relies on fixed 4-block irrigation boxes, breaking crops just to replant them, accidental soil trampling, and frozen growth whenever chunks unload.</p>
<p><strong>Agrarian Reform</strong> expands agriculture cleanly without adding custom blocks or items: right-click mature crops to harvest and replant, hydrate larger fields from still sources or flowing streams, protect farmland with soft-step boots or trample rules, bone-meal desert/nether flora, grow grass from seeds on dirt, and catch up unloaded fields using <strong>The Continuum</strong> offline chunk simulation.</p>
<p>Part of the <strong>Vanilla Outsider Collection</strong> — mods that refine vanilla mechanics.</p>
<blockquote><p><strong>1 Jar 1 Version Policy &amp; Dependencies:</strong> - <strong>1 Jar 1 Version Policy:</strong> I build <strong>1 dedicated JAR for each Minecraft version</strong> (<code>1.20.1</code>, <code>1.21.1</code>, <code>1.21.11</code>, <code>26.1.2</code>, <code>26.2</code>, <code>26.3</code>). Download the build matching your Minecraft installation. - <strong>Required Dependencies:</strong> Requires <strong><a href="https://www.curseforge.com/minecraft/mc-mods/fabric-api">Fabric API</a></strong> and <strong><a href="https://www.curseforge.com/minecraft/mc-mods/dasik-libary">Dasik Library</a></strong> (<code>&gt;=1.1.0</code> / <code>&gt;=1.3.0</code> on <code>1.20.1</code>–<code>1.21.11</code>, <code>&gt;=1.11.0</code> on <code>26.x</code>). - <strong>Dedicated Server Ready:</strong> Server-side compatible (<code>vanilla</code> clients can connect and harvest normally without downloading Agrarian Reform).</p></blockquote>
<hr>
<h2>Features</h2>
<h3>Right-Click Quick Harvest &amp; Replanting</h3>
<ul>
  <li><strong>One-Click Harvesting:</strong> Right-click mature crops (Wheat, Carrots, Potatoes, Beetroot, Nether Wart, Cocoa, age-based bush crops excluding stems, and upper Sugar Cane columns) to drop harvest items and reset crop age to <code>0</code>.</li>
  <li><strong>Main-Hand Debounce &amp; Tool Fortune:</strong> Prevents duplicate clicks and calculates Fortune enchantments (<code>Block.getDrops</code>) without consuming tool durability.</li>
  <li><strong>Sugar Cane Harvesting:</strong> Right-clicking a tall Sugar Cane stalk harvests upper blocks cleanly while leaving the base block planted.</li>
</ul>
<h3>Extended Hydration &amp; Capillary Action</h3>
<ul>
  <li><strong>Still Source Radius:</strong> Expands farmland hydration from vanilla's <code>4</code>-block box to <code>8</code> blocks by default (<code>agrarian_reform:hydration_source_range</code>).</li>
  <li><strong>Flowing Water Capillary Range:</strong> Flowing streams hydrate farmland up to <code>4</code> blocks away by default (<code>agrarian_reform:hydration_flowing_range</code>).</li>
  <li><strong>Moisture &amp; Water Filters:</strong> Toggle permanent moisture (<code>always_wet_farmland</code>) or strict vanilla water checks (<code>pure_water_hydration_only</code>).</li>
</ul>
<h3>Polyculture, Rain Acceleration &amp; Feedback</h3>
<ul>
  <li><strong>Biodiversity Bonus:</strong> Mixed adjacent crop types add a <code>+10%</code> (<code>+0.10f</code>) growth probability boost (<code>growth_biodiversity_bonus</code>).</li>
  <li><strong>Rain Spurt:</strong> Sky-exposed crops gain bonus growth acceleration during rain (<code>rain_growth_acceleration</code>).</li>
  <li><strong>Particles &amp; Audio:</strong> Subtle vitality particles (<code>ambient_vitality_particles</code>) and rustling sounds (<code>ambient_crop_rustle</code>) when enabled.</li>
</ul>
<h3>Soft-Step Boots &amp; Farmland Trample Protection</h3>
<ul>
  <li><strong>Soft-Step Protection:</strong> Leather boots, boots in <code>#agrarian_reform:soft_step_boots</code> or <code>#c:boots/soft</code>, and <strong>Feather Falling</strong> boots avoid trampling tilled soil.</li>
  <li><strong>Trample Rules:</strong> Configure full trample immunity (<code>total_trample_immunity</code>) or limit immunity strictly to players and pets (<code>trample_immunity_players_only</code>).</li>
</ul>
<h3>The Continuum: Offline Chunk Catch-Up</h3>
<ul>
  <li><strong>Time-Delta Catch-Up:</strong> When unloaded chunks reload, <code>ContinuumManager</code> calculates elapsed time and advances eligible plants (standard crops, Sugar Cane, Cactus, Nether Wart, Cocoa, Sweet Berries, Vines, and Saplings).</li>
  <li><strong>Throttled Processing:</strong> Processes offline catch-up in throttled batches (<code>5</code> crops per tick) to limit tick spikes on chunk load.</li>
</ul>
<h3>Universal Bone Meal, Seeds-to-Grass &amp; Per-Crop Rules</h3>
<ul>
  <li><strong>Universal Bone Meal:</strong> Enables bone-meal growth on Cactus, Sugar Cane, Nether Wart, Cocoa, and Vines (<code>universal_bonemeal</code>).</li>
  <li><strong>Seeds Grow Grass:</strong> Right-clicking dirt with <code>#minecraft:chicken_food</code> seeds consumes a seed to turn dirt into a Grass Block (<code>seeds_grow_grass</code>).</li>
  <li><strong>Dynamic Per-Crop GameRules:</strong> Automatically registers <code>agrarian_reform:growth_&lt;namespace&gt;_&lt;path&gt;</code> GameRules across registered blocks (<code>0</code> inherits global, <code>100</code> = <code>1x</code>, <code>-1</code> freezes growth), alongside <code>global_growth_multiplier</code>.</li>
</ul>
<h3>Compatibility &amp; Client Configuration</h3>
<ul>
  <li><strong>Server-Side Compatible:</strong> Full server-side mechanics work for connecting <code>vanilla</code> clients.</li>
  <li><strong>Optional Client GUI:</strong> Newer builds integrate <strong>ModMenu + YACL v3</strong> (powered by Dasik Library's <code>UniversalConfigScreen</code>) in singleplayer to edit config defaults. <em>(Note: Agrarian Reform does not include Jade/WTHIT tooltip plugins or Cloth Config hooks.)</em></li>
</ul>
<hr>
<h2>Quick Reference Matrix</h2>
<table>
  <thead>
    <tr>
      <th>Gameplay Feature</th>
      <th>Vanilla Minecraft</th>
      <th>Agrarian Reform</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>Harvesting</strong></td>
      <td>Break crop &amp; manually replant</td>
      <td>Right-click mature crop to harvest and replant</td>
    </tr>
    <tr>
      <td><strong>Still Water Hydration</strong></td>
      <td><code>4</code>-block Chebyshev box</td>
      <td><code>8</code>-block radius default (configurable)</td>
    </tr>
    <tr>
      <td><strong>Flowing Water Hydration</strong></td>
      <td><code>0</code> blocks</td>
      <td><code>4</code>-block capillary range default</td>
    </tr>
    <tr>
      <td><strong>Companion Planting</strong></td>
      <td>No effect</td>
      <td><code>+10%</code> growth boost (<code>growth_biodiversity_bonus</code>)</td>
    </tr>
    <tr>
      <td><strong>Trample Protection</strong></td>
      <td>Breaks soil on jump</td>
      <td>Leather, Feather Falling, <code>#c:boots/soft</code>, or trample rules</td>
    </tr>
    <tr>
      <td><strong>Offline Crop Catch-Up</strong></td>
      <td>Paused when chunk unloads</td>
      <td>Throttled catch-up on chunk load (<code>5</code> crops/tick)</td>
    </tr>
    <tr>
      <td><strong>Bone Meal Flora</strong></td>
      <td>Excludes Cactus, Sugar Cane, Wart</td>
      <td>Works across Sugar Cane, Cactus, Nether Wart, Cocoa, Vines</td>
    </tr>
    <tr>
      <td><strong>Dirt Conversion</strong></td>
      <td>Grass spread / Silk Touch</td>
      <td>Right-click dirt with <code>#minecraft:chicken_food</code> seeds</td>
    </tr>
  </tbody>
</table>
<hr>
<h2>Configuration &amp; Native GameRules</h2>
<blockquote><p><strong>Config vs. In-Game GameRules:</strong> <code>config/agrarian-reform.json</code> defines defaults for newly created worlds. In existing worlds, adjust settings live via the <strong>Edit Game Rules</strong> screen or vanilla <code>/gamerule</code>.</p></blockquote>
<p>Example <code>/gamerule</code> commands:</p>
<pre><code>/gamerule agrarian_reform:hydration_source_range 12
/gamerule agrarian_reform:total_trample_immunity true
/gamerule agrarian_reform:global_growth_multiplier 150
/gamerule agrarian_reform:growth_minecraft_sugar_cane -1</code></pre>
<table>
  <thead>
    <tr>
      <th>GameRule Name</th>
      <th>Type</th>
      <th>Default</th>
      <th>Native Range (YACL GUI Cap)</th>
      <th>Description</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><code>agrarian_reform:hydration_source_range</code></td>
      <td><code>Integer</code></td>
      <td><code>8</code></td>
      <td>Unbounded (<code>0–32</code> YACL)</td>
      <td>Still water farmland hydration radius.</td>
    </tr>
    <tr>
      <td><code>agrarian_reform:hydration_flowing_range</code></td>
      <td><code>Integer</code></td>
      <td><code>4</code></td>
      <td>Unbounded (<code>0–32</code> YACL)</td>
      <td>Flowing water hydration radius.</td>
    </tr>
    <tr>
      <td><code>agrarian_reform:pure_water_hydration_only</code></td>
      <td><code>Boolean</code></td>
      <td><code>false</code></td>
      <td><code>true</code> / <code>false</code></td>
      <td>Restricts hydration to vanilla water blocks only.</td>
    </tr>
    <tr>
      <td><code>agrarian_reform:growth_biodiversity_bonus</code></td>
      <td><code>Boolean</code></td>
      <td><code>true</code></td>
      <td><code>true</code> / <code>false</code></td>
      <td>Adds <code>+10%</code> growth probability near distinct crop types.</td>
    </tr>
    <tr>
      <td><code>agrarian_reform:rain_growth_acceleration</code></td>
      <td><code>Integer</code></td>
      <td><code>1</code></td>
      <td>Unbounded (<code>0–10</code> YACL)</td>
      <td>Bonus growth stages for sky-exposed crops in rain.</td>
    </tr>
    <tr>
      <td><code>agrarian_reform:total_trample_immunity</code></td>
      <td><code>Boolean</code></td>
      <td><code>false</code></td>
      <td><code>true</code> / <code>false</code></td>
      <td>Prevents farmland trampling across entities.</td>
    </tr>
    <tr>
      <td><code>agrarian_reform:trample_immunity_players_only</code></td>
      <td><code>Boolean</code></td>
      <td><code>false</code></td>
      <td><code>true</code> / <code>false</code></td>
      <td>Restricts trample protection to players and pets.</td>
    </tr>
    <tr>
      <td><code>agrarian_reform:always_wet_farmland</code></td>
      <td><code>Boolean</code></td>
      <td><code>false</code></td>
      <td><code>true</code> / <code>false</code></td>
      <td>Keeps farmland hydrated without nearby water.</td>
    </tr>
    <tr>
      <td><code>agrarian_reform:seeds_grow_grass</code></td>
      <td><code>Boolean</code></td>
      <td><code>true</code></td>
      <td><code>true</code> / <code>false</code></td>
      <td>Enables dirt-to-grass conversion with seeds.</td>
    </tr>
    <tr>
      <td><code>agrarian_reform:right_click_harvest</code></td>
      <td><code>Boolean</code></td>
      <td><code>true</code></td>
      <td><code>true</code> / <code>false</code></td>
      <td>Enables one-click harvest and auto-replant.</td>
    </tr>
    <tr>
      <td><code>agrarian_reform:universal_bonemeal</code></td>
      <td><code>Boolean</code></td>
      <td><code>true</code></td>
      <td><code>true</code> / <code>false</code></td>
      <td>Allows bone meal on Cactus, Sugar Cane, Wart, Cocoa, Vines.</td>
    </tr>
    <tr>
      <td><code>agrarian_reform:global_growth_multiplier</code></td>
      <td><code>Integer</code></td>
      <td><code>100</code></td>
      <td>Unbounded (<code>0–10000</code> YACL)</td>
      <td>Global crop growth speed percentage (<code>100</code> = <code>1x</code>).</td>
    </tr>
    <tr>
      <td><code>agrarian_reform:ambient_crop_rustle</code></td>
      <td><code>Boolean</code></td>
      <td><code>true</code></td>
      <td><code>true</code> / <code>false</code></td>
      <td>Enables brush audio feedback on mature crops.</td>
    </tr>
    <tr>
      <td><code>agrarian_reform:ambient_vitality_particles</code></td>
      <td><code>Boolean</code></td>
      <td><code>true</code></td>
      <td><code>true</code> / <code>false</code></td>
      <td>Emits green sparkle cues when crops grow.</td>
    </tr>
    <tr>
      <td><code>agrarian_reform:debug_mode</code></td>
      <td><code>Boolean</code></td>
      <td><code>false</code></td>
      <td><code>true</code> / <code>false</code></td>
      <td>Enables per-feature diagnostic logs.</td>
    </tr>
    <tr>
      <td><code>agrarian_reform:growth_&lt;ns&gt;_&lt;path&gt;</code></td>
      <td><code>Integer</code></td>
      <td><code>0</code></td>
      <td>Per-crop dynamic rule</td>
      <td>Multiplies specific crop growth (<code>0</code> = global, <code>-1</code> = freeze).</td>
    </tr>
  </tbody>
</table>
<hr>
<h2>Operational Playbook</h2>
<ol>
  <li><strong>Install:</strong> Place <code>agrarian-reform-*.jar</code> with <strong>Fabric API</strong> and <strong>Dasik Library</strong> into your <code>mods/</code> folder.</li>
  <li><strong>Design Wider Fields:</strong> With <code>hydration_source_range = 8</code>, a single water source covers a <code>17x17</code> field, and <code>4</code>-block stream irrigation supports natural hillside terraces.</li>
  <li><strong>Alternate Crop Rows:</strong> Plant alternating crops side-by-side (e.g., Wheat next to Carrots and Potatoes) to trigger the <code>+10%</code> polyculture bonus.</li>
  <li><strong>Right-Click with Fortune:</strong> Harvest mature crops with a Fortune tool to boost drops without tool wear.</li>
  <li><strong>Protect Fields:</strong> Equip Leather / Feather Falling boots or enable <code>total_trample_immunity</code> via <code>/gamerule</code>.</li>
</ol>
<hr>
<h2>Support &amp; Credits</h2>
<p align="center">
  <a href="https://ko-fi.com/dasikigaijin/tip"><img src="https://img.shields.io/badge/Ko--fi-Support%20Me-FF5E5B?style=for-the-badge&amp;logo=ko-fi&amp;logoColor=white" alt="Ko-fi"></a>
  <a href="https://sociabuzz.com/dasikigaijin/tribe"><img src="https://img.shields.io/badge/SocioBuzz-Local_Support-7BB32E?style=for-the-badge" alt="SocioBuzz"></a>
  <a href="https://saweria.co/DasikIgaijinn"><img src="https://img.shields.io/badge/Saweria-Local_Support-FFA500?style=for-the-badge" alt="Saweria"></a>
</p>
<blockquote><p><strong>Indonesian Users:</strong> SocioBuzz and Saweria support local payment methods (Gopay, OVO, Dana, etc.) if you want to support me without using PayPal or Ko-fi.</p></blockquote>
<table>
  <thead>
    <tr>
      <th>Role / Property</th>
      <th>Author / Link</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>Creator / Author</strong></td>
      <td><strong>Dasik</strong> (Rifaditya)</td>
    </tr>
    <tr>
      <td><strong>Community</strong></td>
      <td><a href="https://discord.gg/EV99bgAFqb">Official Discord</a></td>
    </tr>
    <tr>
      <td><strong>Collection</strong></td>
      <td>Vanilla Outsider Collection</td>
    </tr>
    <tr>
      <td><strong>License</strong></td>
      <td><a href="https://rifaditya.github.io/DSRL/license.html">Dasik Source-on-Request License (DSRL v1.0)</a></td>
    </tr>
    <tr>
      <td><strong>Documentation</strong></td>
      <td><a href="https://dasik-mc-studio.pages.dev/vanilla-outsider-agrarian-reform/">Official Studio Docs</a></td>
    </tr>
  </tbody>
</table>
<blockquote><p><strong>Modpack Permissions &amp; Distribution:</strong><br> You are welcome to include this mod in any modpack on active official platforms. However, the mod file must be downloaded directly through official distribution channels (<strong>Modrinth</strong> or <strong>CurseForge</strong>). Re-uploading, mirroring, or redistributing the original mod JAR to third-party mirror sites, scraper portals, or unauthorized launchers is prohibited. <br><br> <strong>License &amp; Fork Guidelines (DSRL v1.0):</strong><br> This project is licensed under <a href="https://rifaditya.github.io/DSRL/license.html"><strong>DSRL v1.0</strong></a>. Substantial forks or community ports must credit Dasik (Rifaditya), remain under <strong>DSRL v1.0</strong>, and use a distinct name, ID, and icon.<br> <strong>Zero-change 1:1 re-uploads or clone forks without meaningful functional changes are not permitted.</strong></p></blockquote>
<hr>
<p align="center">
  <strong>Made for the Minecraft community</strong><br>
  <em>Part of the Vanilla Outsider Collection</em><br><em>Last updated: December 9, 2026</em><br><em>Description last updated: December 9, 2026</em></p>