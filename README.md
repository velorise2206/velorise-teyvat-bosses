# Velorise: Teyvat Bosses

[![Modrinth](https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fapi.modrinth.com%2Fv2%2Fproject%2Fvelorise-teyvat-bosses%2Fversion&query=%24%5B0%5D.version_type&style=for-the-badge&logo=modrinth&logoColor=white&label=Modrinth&color=00af5c)](https://modrinth.com/mod/velorise-teyvat-bosses) [![CurseForge](https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fapi.cfwidget.com%2F1886338&query=%24.download.type&style=for-the-badge&logo=curseforge&logoColor=white&label=CurseForge&color=f16436)](https://www.curseforge.com/minecraft/mc-mods/velorise-teyvat-bosses) [![GitHub](https://img.shields.io/badge/GitHub-Repository-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/velorise2206/velorise-teyvat-bosses) [![Pairs With](https://img.shields.io/badge/Pairs_With-Velorise%27s_Staves-8b5cf6?style=for-the-badge&logo=curseforge&logoColor=white)](https://www.curseforge.com/minecraft/mc-mods/velorises-staves-elements) [![GitHub Sponsors](https://img.shields.io/badge/Sponsor-GitHub_Sponsors-ea4aaa?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/velorise2206)

[![License: MIT](https://img.shields.io/badge/License-MIT-red.svg)](LICENSE)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1%20%7C%201.20.1-brightgreen.svg)](https://minecraft.net/)
[![Loaders](https://img.shields.io/badge/Modloader-NeoForge%20%7C%20Fabric%20%7C%20Forge-orange.svg)](https://github.com/velorise2206)

An action-focused boss, vehicle, and mount expansion for **Minecraft 1.21.1** (**NeoForge** & **Fabric**) and **1.20.1** (**Forge**). **Velorise: Teyvat Bosses** plays completely **standalone**, or pairs with **[Velorise's Staves](https://www.curseforge.com/minecraft/mc-mods/velorises-staves-elements)** via `StavesElementBridge` for elemental reactions, innate auras, elemental shields, and electric battery discharge.

> **Release Scope (`v1.0.1-beta`):** Available on **Minecraft 1.21.1 (Fabric & NeoForge)** and **Minecraft 1.20.1 (Forge 47.3.0)** with 8 World Bosses, 1 Ocean Mini-Boss, 8 custom arenas, 3 pilotable vehicles, 1 defensive turret, 2 tameable boss mounts, boss gear, 3D trophies, original boss music, and full in-game configuration.

---

## How to Play (Quick Progression Guide)

1. **Locate Boss Arenas:** Craft **Boss Compasses** (live 360° directional needles pointing to the nearest arena within `96` chunks by default) or discover the 8 terrain-blended arenas naturally across the Overworld, underground caverns, and The End. **Ruin Nautilus** patrols Deep Ocean biomes naturally.
2. **Defeat or Subdue Bosses:** Each boss has multi-phase mechanics, weakpoints, or elemental states. For **Goldflame Qucusaur Tyrant** and **Jadeplume Terrorshroom**, reducing them to `1 HP` puts them in a subdued state—right-click to tame them as permanent mounts, or finish them for drops.
3. **Claim Loot & Re-Challenge:** Defeated world bosses spawn a **Trounce Blossom** to claim rewards, which transitions into a **Ley Line Respawn Anchor** (`flower → star → boss`) for clean in-place re-summoning.
4. **Build Vehicles, Turrets & Gear:** Assemble salvaged parts outdoors into the **Ruin Mech**, **Ruin Submersible**, **Geo Tunnel Driller**, or **Cryo Turret**, power them with the unified Redstone Energy system, and craft endgame weapons and armor from boss materials.

---

## Bosses & Current Stats (`1.21.1 & 1.20.1`)

### 3D World Boss Showcase (8 World Bosses)

<table>
  <tr>
    <td align="center"><img src="docs/boss_gifs/cryo_regisvine.gif" width="180" alt="Cryo Regisvine"/><br/><b>Cryo Regisvine</b></td>
    <td align="center"><img src="docs/boss_gifs/anemo_hypostasis.gif" width="180" alt="Anemo Hypostasis"/><br/><b>Anemo Hypostasis</b></td>
    <td align="center"><img src="docs/boss_gifs/ruin_guard.gif" width="180" alt="Ruin Guard"/><br/><b>Ruin Guard</b></td>
    <td align="center"><img src="docs/boss_gifs/primo_geovishap.gif" width="180" alt="Primo Geovishap"/><br/><b>Primo Geovishap</b></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/boss_gifs/goldflame_qucusaur.gif" width="180" alt="Goldflame Qucusaur Tyrant"/><br/><b>Goldflame Qucusaur Tyrant</b></td>
    <td align="center"><img src="docs/boss_gifs/jadeplume_terrorshroom.gif" width="180" alt="Jadeplume Terrorshroom"/><br/><b>Jadeplume Terrorshroom</b></td>
    <td align="center"><img src="docs/boss_gifs/thunder_manifestation.gif" width="180" alt="Thunder Manifestation"/><br/><b>Thunder Manifestation</b></td>
    <td align="center"><img src="docs/boss_gifs/hydro_tulpa.gif" width="180" alt="Hydro Tulpa"/><br/><b>Hydro Tulpa</b></td>
  </tr>
</table>


| Boss                                               | Base Stats (`HP` / `Armor` / `ATK`) | Arena Structure                                                   | Key Mechanics                                                                                                                            | Notable Drops                                                                                                                    |
| :--------------------------------------------------- | :-----------------------------------: | :------------------------------------------------------------------ | :----------------------------------------------------------------------------------------------------------------------------------------- | :--------------------------------------------------------------------------------------------------------------------------------- |
| **Cryo Regisvine**`cryo_regisvine`                 |         `520` / `4` / `22`         | `cryo_regisvine_arena`*(underground ice cavern + surface tunnel)* | Root & corolla weakpoint breaks, frost darts, ice pillars, sweeping beams                                                                | **Cryo Turret** parts (Root, Stem, Corolla), Trophy, *Frostbound Bloom* Disc                                                     |
| **Anemo Hypostasis**`anemo_hypostasis`             |         `420` / `6` / `14`         | `anemo_hypostasis_arena`                                          | Innate Anemo aura, tornadoes, wind updrafts, Wind Crystal revival phase                                                                  | **Anemo Prism Cubes** (Anemo Boots, Anemo Cube Companion), Trophy, *Gale of Beth* Disc                                           |
| **Ruin Guard**`ruin_guard`                         |         `580` / `8` / `14`         | `thousand_winds_temple_arena`                                     | Physical boss, eye-core stun, 6-missile barrage, 3-hit combo, cyclone spin, Phase 2 Overdrive                                            | 5 **Ruin Mech** salvage parts, Trophy, *Iron Sentinel* Disc                                                                      |
| **Primo Geovishap**`primo_geovishap`               |         `680` / `10` / `20`         | `primo_geovishap_arena`                                           | Multi-part Geo colossus, Pyro/Hydro/Cryo/Electro infusion, Primordial Shower, shield counter-reflect                                     | **Primordial Jade** (Geovishap Armor, **Geo Tunnel Driller** parts), Trophy, *Sovereign of the Ancient Veins* Disc               |
| **Goldflame Qucusaur Tyrant**`goldflame_qucusaur`  |         `680` / `10` / `24`         | `goldflame_qucusaur_arena`                                        | Aerial Pyro dragon, `24 U` Golden Flame Ward (chip with Snowballs/Tridents/Hydro), sweeping flame breath, **subdue-to-tame at `1 HP`**   | **Goldflame Qucusaur Mount**, Trophy, *Goldflame Tyrant* Disc                                                                    |
| **Jadeplume Terrorshroom**`jadeplume_terrorshroom` |         `460` / `10` / `14`         | `jadeplume_terrorshroom_arena`                                    | Normal / Activated Fury → Exhausted Stun / Scorched states, Majestic Dance, Furious Charge, spore volleys, **subdue-to-tame at `1 HP`** | **Jadeplume Mount**, **Majestic Hooked Beaks** (Verdant Spore Chestplate), Trophy, *Sumeru Fungal Sanctuary* Disc                |
| **Thunder Manifestation**`thunder_manifestation`   |         `520` / `10` / `15`         | `thunder_manifestation_arena`*(floating End arena)*               | Lightning Strike Probes, Lock-On Enrage, Sundering Plumes, Walls of Lightning, Homing Thunder Cage, Dive Bomb                            | **Storm Beads** (Thunder Surge Elytra, Thunder Dash Leggings, **Eternal Storm Battery**), Trophy, *Tempest of Amakumo Peak* Disc |
| **Hydro Tulpa**`hydro_tulpa`                       |         `580` / `10` / `16`         | `hydro_tulpa_arena`*(flooded cavern sanctuary)*                   | 9 combat moves, Half-Tulpa (`48 HP`) summons & `1.35×` Enhanced absorption                                                              | **Water That Failed To Transcend** (Tidebreaker trident, Abyssal Diving Helmet), Trophy, *Lament of the Sunken Cavern* Disc      |

### Ocean Mini-Boss

<table>
  <tr>
    <td align="center"><img src="docs/boss_gifs/ruin_nautilus.gif" width="180" alt="Ruin Nautilus"/><br/><b>Ruin Nautilus</b> *(Ocean Mini-Boss)*</td>
    <td>
      <b>Entity ID:</b> <code>velorise_teyvat_bosses:ruin_nautilus</code><br/>
      <b>Base Stats:</b> <code>200 HP</code> / <code>6 Armor</code><br/>
      <b>Spawn:</b> Patrolling naturally in Deep Ocean biomes (no fixed arena or respawn anchor; displays Boss Bar).<br/>
      <b>Combat & Drops:</b> Torpedo salvos, hydro-jet rams, sonar shockwaves, and Dorsal Railgun phase; drops <b>Abyssal Clockwork Gears</b> (crafts <b>Ruin Submersible</b> parts) and the <b>Ruin Nautilus Trophy</b>.
    </td>
  </tr>
</table>

---

## Pilotable Vehicles, Turrets & Tameable Mounts

### Unified Redstone Energy & Durability System

All mechanical vehicles (**Ruin Mech**, **Ruin Submersible**, **Geo Tunnel Driller**) share a unified power and protection model:

- **Energy Capacity:** `900` base max energy (`+900` per level of **Core Capacity**). **Energy Conservation** reduces drain by `15%` per level (down to a `25%` minimum drain floor).
- **Fuel Sources:** Right-click with a **Redstone Block** (`+100 Energy`), **Condensed Redstone Block** (`+900 Energy`), or install an **Eternal Storm Battery** (`Infinite Energy`, crafted from `4` Storm Beads + `1` Condensed Redstone Block).
- **Keep 1 HP / Explosion Rule (`enableDeviceKeepOneHp`):** Enabled (`true`) by default—disabled machines halt at `1 HP` so you can repair or dismantle them (`Shift + RMB`). When set to `false`, hitting `0 HP` triggers an explosion and scatters `1` to `max(1, parts - 1)` random welded parts while preserving chest cargo and any installed **Eternal Storm Battery**.

### Ruin Mech (`ruin_mech` — `360 HP` / `14 Armor`)

- **Assembly:** Place `ruin_mech_core` outdoors, then weld `ruin_mech_left_arm`, `ruin_mech_right_arm`, `ruin_mech_left_leg`, and `ruin_mech_right_leg`.
- **Repair:** **Iron Ingot** (`+40 HP`) or **Iron Block** (`+180 HP`).
- **Features & Controls:** 1st-person Khaenri'ah visor HUD, 6-missile magazine (recharged by melee hits), and 3rd-person detached camera.
  - `LMB`: Tap = Double Clap | Double-Tap = 3-Hit Combo | Hold = Cyclone Spin
  - `RMB`: Tap = Stomp Shockwave | Double-Tap = Leap Slam | Hold = Fire Homing Missiles
  - `Space`: Tap = Boost Leap | Hold (`0.45s`) = Super Boost Leap
  - `MMB`: Toggle Hard Lock-On (`[LOCK]` radar)

### Ruin Submersible (`ruin_submersible` — `320 HP` / `12 Armor`)

- **Assembly:** 3 parts crafted from Ruin Nautilus gears (Hull, Propeller, Torpedo Pod).
- **Repair:** **Iron Ingot** or **Iron Block**.
- **Combat & Exploration:** Dynamic underwater lighting, `6`-torpedo magazine (auto-regenerates `1` torpedo every `5s`, or `+1` immediately on Sonar hit), Sonar Shockwave, and Hydro Torpedo fire (`LMB` / `RMB` / `R`).

### Geo Tunnel Driller (`geo_driller` — `340 HP` / `14 Armor`)

- **Assembly:** 3 parts crafted from Primo Geovishap drops. Right-click with up to `2` **Chests** to add `27` / `54` cargo slots (`Shift + RMB` to open cargo).
- **Repair:** **Iron Ingot** (`+45 HP`) or **Iron Block** (`+180 HP`).
- **Excavation & Controls:** Supports `3×3` to `5×4` digging profiles and **Sweeping Edge**, **Efficiency**, **Fortune**, and **Silk Touch** enchantments.
  - `B`: Toggle Auto-Pave (pulls paving blocks from onboard chests by default; set `enableDrillerPaveFromInventory = true` to also allow pilot inventory).
  - `R` / Action: Activate **Turbo Surge** for high-speed boring (higher fuel consumption per block traveled).

### Cryo Turret (`cryo_turret` — `220 HP` / `10 Armor`)

- **Assembly:** Craftable 3-part base defense turret (Root, Stem, Corolla) scaled to `3/4` (`0.75×`, `1.80F` scale / `3.83×6.98` hitbox) of the Cryo Regisvine boss.
- **Combat & Repair:** Fires long-range Frost Darts and close-range Frost Nova pulses at hostile mobs. Repair with **Packed Ice** (`+40 HP`) or **Blue Ice** (`+80 HP`).

### Goldflame Qucusaur Mount (`goldflame_qucusaur_mount` — `320 HP` / `8 Armor`)

- **Taming & Care:** Subdue **Goldflame Qucusaur Tyrant** at `1 HP` and right-click to tame. Heal with normal food or fire items (`Blaze Rod`, `Magma Cream`, `Fire Charge`). Store/summon with **Goldflame Qucusaur Crest**, or recall (`64` blocks) / toggle Follow & Stay (`Shift + RMB`) with the **Phlogiston Flute**.
- **Controls:** `LMB` Hold = heat-scaling Pyro breath (`5 → 15` damage/hit, blue core above `55%` heat), `RMB` Tap = Flame Dash, `RMB` Hold (Mid-Air) = Aerial Drill Dash, `Space` / `C` = Ascend / Descend.

### Jadeplume Mount (`jadeplume_mount` — `300 HP` / `8 Armor`)

- **Taming & Care:** Subdue **Jadeplume Terrorshroom** at `1 HP` and right-click to tame. Heal with Red/Brown Mushrooms, Moss Blocks, Bone Meal, or Sweet Berries.
- **Controls:** Push into vertical surfaces to **Wall Climb**. `LMB` = Rapid Pecks / Tail Whip, `RMB` = Furious Charge / Volatile Spore Nova, `Space` = Jump.

---

## Boss Gear, Trophies & Audio

- **Weapons & Equipment:** **Tidebreaker** (Hydro trident), **Geovishap Armor**, **Verdant Spore Chestplate**, **Thunder Surge Elytra**, **Thunder Dash Leggings**, **Anemo Boots** (double-jump), **Anemo Cube Companion** (`80 HP` / `8 Armor`), and **Abyssal Diving Helmet**.
- **3D Boss Trophies:** Rendered from actual 3D boss models—right-click a placed trophy to toggle between static statue and animated hologram modes.
- **Original Boss Music:** Custom combat themes for all 8 world bosses, also collectible as playable Jukebox Music Discs (`50%` base drop chance, configurable).

---

## Default Keybindings


| Key | Action                                                        |
| :---- | :-------------------------------------------------------------- |
| `C` | Mount Descend / Mount Special                                 |
| `R` | Vehicle Action (Ruin Mech / Submersible / Geo Tunnel Driller) |
| `B` | Toggle Geo Tunnel Driller Auto-Pave                           |

*(Standard combat and utility actions use `LMB` / `RMB` for attacks and abilities, `Space` for jump/ascend, `MMB` for Ruin Mech Lock-On, and `Shift + RMB` for vehicle chests or dismantling.)*

---

## Configuration & Mod Compatibility

Configure in-game via **Mod Menu** (Fabric) or the native **NeoForge Config** screen, or edit `config/velorise_teyvat_bosses.toml`:


| Setting                                             | Default | Description                                                                          |
| :---------------------------------------------------- | :-------: | :------------------------------------------------------------------------------------- |
| `enableDamageCap`                                   | `true` | Cataclysm-style per-hit (`6%` soft / `10%` hard) & DPS (`15%/s`) caps                |
| `enableRangeCap`                                    | `true` | Ranged falloff starting at `22` blocks, immune beyond `30` blocks                    |
| `enableAntiMobArmyCap`                              | `true` | Prevents boss cheesing via massive non-player mob swarms                             |
| `enableBossBlockBreaking`                           | `true` | Allows boss heavy attacks to break terrain                                           |
| `globalHealthMultiplier` / `globalDamageMultiplier` |  `1.0`  | Global & per-boss HP/damage scaling multipliers                                      |
| `enableDeviceKeepOneHp`                             | `true` | `true`: machines stop at `1 HP`; `false`: explode & scatter `1..(parts-1)` parts     |
| `enableDrillerPaveFromInventory`                    | `false` | `false`: auto-pave uses onboard chests only; `true`: also pulls from pilot inventory |
| `enableMountFireBlockIgnition`                      | `false` | Allows Qucusaur fire attacks to ignite blocks when `true`                            |
| `musicDiscDropChance`                               | `0.50` | Base drop chance for boss Music Discs                                                |

- **Velorise's Staves *(Optional)*:** Automatically bridges elemental reactions, innate auras, elemental shields, ambient Pyro/Electro effects, and Redstone-style electric arc discharge + contact Electro aura on placed **Condensed Redstone Blocks** and **Eternal Storm Batteries**.
- **Optional Integrations:** **JEI** (recipes & info pages), **Jade** (boss/turret/vehicle HUD tooltips), **Mod Menu**, and **Curios / Trinkets** tags.

---

## Building from Source

Uses JDK 21 for `1.21.1` (Fabric & NeoForge) and JDK 17 for `1.20.1`:

```powershell
cmd.exe /c "set NONINTERACTIVE=1 && build-all.bat"
```

---

## Project Structure

```text
velorise_teyvat_bosses/
├── 1.20.1/            # Forge 1.20.1 module (47.3.0)
├── 1.21.1/            # Common + NeoForge + Fabric 1.21.1 modules
├── docs/              # Boss showcase GIFs and documentation assets
├── models/            # Blockbench .bbmodel source files
├── shared-resources/  # Shared assets, sounds, textures, structures, loot tables & tags
├── build-all.bat      # Multi-loader build script
├── CHANGELOG.md
└── README.md
```

---

## License & Disclaimer

Copyright (c) 2026 **velorise2206** — **MIT (Code & Documentation Only)**.

- *Velorise: Teyvat Bosses* is an **unofficial, non-commercial fan-made mod** inspired by *Genshin Impact* and is **not affiliated with, endorsed by, or associated with HoYoverse / Cognosphere Pte. Ltd.** (or Mojang / Microsoft). All *Genshin Impact* trademarks, names, and related IP belong to **HoYoverse / Cognosphere Pte. Ltd.**
