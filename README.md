# Velorise: Teyvat Bosses

[![License: MIT](https://img.shields.io/badge/License-MIT-red.svg)](LICENSE)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1%20%7C%201.20.1-brightgreen.svg)](https://minecraft.net/)
[![Loaders](https://img.shields.io/badge/Modloader-NeoForge%20%7C%20Fabric%20%7C%20Forge-orange.svg)](https://github.com/velorise2206)
[![Addon For](https://img.shields.io/badge/Addon%20For-Velorise's%20Staves-8b5cf6.svg)](https://github.com/velorise2206/velorise-staves)

An action-focused Overworld boss & mecha expansion mod across **NeoForge 1.21.1**, **Fabric 1.21.1**, and **Forge 1.20.1**. **Velorise: Teyvat Bosses** works standalone or pairs with **[Velorise's Staves](https://github.com/velorise2206/velorise-staves)** via `StavesElementBridge` for elemental reactions, innate auras, and shield counters.

> **Release Scope Note:** This release focuses on **Minecraft 1.21.1 (Fabric & NeoForge)** (8 World Bosses — 7 Genshin Elements + Physical Ruin Guard — plus the patrolling **Ruin Nautilus** Ocean Mini-Boss, Boss Compasses with live 360° needles, Pilotable Mechs & Mounts, Modpack Config, and 8 Overworld/Underground/End Boss Arenas). The `1.20.1/forge` module is currently an initialization stub (WIP).

---

## Implemented Bosses (`1.21.1`)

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



| Boss                          | Entity ID                                   | Arena Structure                                                    | Key Mechanics & Drops                                                                                                                                                                                                       |
| :------------------------------ | :-------------------------------------------- | :------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Cryo Regisvine**            | `velorise_teyvat_bosses:cryo_regisvine`     | `cryo_regisvine_arena` *(underground ice cavern + surface tunnel)* | Root & corolla weakpoint breaks, frost darts, ice pillars; drops Cryo Trophy & *Frostbound Bloom* Music Disc.                                                                                                               |
| **Anemo Hypostasis**          | `velorise_teyvat_bosses:anemo_hypostasis`   | `anemo_hypostasis_arena`                                           | Innate Anemo aura (Swirl-reactive), tornadoes, wind currents, Wind Crystal revival phase; drops Anemo Trophy, Anemo Cube Companion & *Gale of Beth* Music Disc.                                                             |
| **Ruin Guard**                | `velorise_teyvat_bosses:ruin_guard`         | `thousand_winds_temple_arena`                                      | Physical boss (mutation-immune), eye-core stun, 6-missile barrage, 3-hit alternating-arm combo, cyclone spin, Phase 2 Overdrive; drops Ruin Mech salvage parts, Ruin Guard Trophy & *Iron Sentinel* Music Disc.             |
| **Primo Geovishap**           | `velorise_teyvat_bosses:primo_geovishap`    | `primo_geovishap_arena`                                            | Multi-part Geo colossus with elemental infusion (Pyro/Hydro/Cryo/Electro), Primordial Shower blast zones, and shield counter-reflect; drops Geo Tunnel Driller parts, Trophy & *Sovereign of the Ancient Veins* Music Disc. |
| **Goldflame Qucusaur Tyrant** | `velorise_teyvat_bosses:goldflame_qucusaur` | `goldflame_qucusaur_arena`                                         | Aerial Pyro dragon boss with Golden Flame shield phase, sweeping particle flame breath, and subdue-to-tame at `1 HP` (`STATE_SUBDUED`); drops Trophy & *Goldflame Tyrant* Music Disc.                                       |
| **Jadeplume Terrorshroom**    | `velorise_teyvat_bosses:jadeplume_terrorshroom` | `jadeplume_terrorshroom_arena`                                     | Sumeru Dendro boss with 3 elemental states (Normal / Activated Fury -> Exhausted Stun / Scorched), leaping Majestic Dance, Furious Charge & spore volleys; drops Majestic Hooked Beak (Verdant Spore Chestplate infusion), Trophy & *Sumeru Fungal Sanctuary* Music Disc. |
| **Thunder Manifestation**     | `velorise_teyvat_bosses:thunder_manifestation` | `thunder_manifestation_arena` *(floating End arena)*               | Aerial Electro boss in The End with Lightning Strike Probes, Lock-On Enrage, Sundering Plumes, Walls of Lightning, Homing Thunder Cage & Dive Bomb; drops Storm Beads (Thunder Surge Elytra), Trophy & *Tempest of Amakumo Peak* Music Disc. |
| **Hydro Tulpa**               | `velorise_teyvat_bosses:hydro_tulpa`           | `hydro_tulpa_arena` *(flooded cavern sanctuary)*                   | Fontaine Hydro colossus with 9 combat moves (Spear Toss, Hammer Whirl, Sword Combo, Triple Lancestrike), Half-Tulpa summons & absorption (`1.35×` Enhanced state); drops Water That Failed To Transcend (Abyssal Diving Helmet infusion), Trophy & *Lament of the Sunken Cavern* Music Disc. |

### Ocean Mini-Boss

<table>
  <tr>
    <td align="center"><img src="docs/boss_gifs/ruin_nautilus.gif" width="180" alt="Ruin Nautilus"/><br/><b>Ruin Nautilus</b> *(Ocean Mini-Boss)*</td>
    <td>
      <b>Entity ID:</b> <code>velorise_teyvat_bosses:ruin_nautilus</code><br/>
      <b>Spawn:</b> Patrolling naturally in Deep Ocean biomes (no fixed arena or respawn cycle; displays Boss Bar).<br/>
      <b>Combat &amp; Drops:</b> Scaled aquatic mini-boss (`200 HP`) with torpedo salvos, hydro-jet rams, sonar shockwaves, and Dorsal Railgun phase; drops <b>1–2 Abyssal Clockwork Gears</b> (crafts pilotable <b>Ruin Submersible</b> parts) and the <b>Ruin Nautilus Trophy</b>.
    </td>
  </tr>
</table>

---

## Pilotable Mechs, Vehicles & Mounts

### Pilotable Ruin Mech (`velorise_teyvat_bosses:ruin_mech`)

Assemble your own ancient war machine outdoors from 5 salvage parts dropped by **Ruin Guard**:

1. **Outdoor Assembly**: Right-click the ground with `ruin_mech_core` to deploy the chassis, then weld `ruin_mech_left_arm`, `ruin_mech_right_arm`, `ruin_mech_left_leg`, and `ruin_mech_right_leg` directly onto it.
2. **Maintenance & Power**:
   - **Hull & Armor Repair**: Right-click with **Iron Ingot** (`+40 HP / +15% Armor`) or **Iron Block** (`+180 HP / +60% Armor`).
   - **Reactor Recharge**: Right-click with **Redstone Block** to trigger the rear-hatch animation and restore `+100` energy (up to `1000` max / 10 HUD cells).
3. **Cockpit HUD, Camera & Missile Magazine**:
   - 1st-person Khaenri'ah visor overlay with startup seal animation, armor-crack damage states, 2×3 skill grid, 10-cell energy bar, and a **6-missile magazine** recharged by landing melee hits.
   - 3rd-person detached camera (`7.2` blocks) with stride-synced walk bob/roll and impact shudder.
   - **Controls**:
     - `LMB` **Tap (`L1`)**: Double Clap | **Double-Tap (`L2`)**: 3-Hit Combo | **Hold (`L+`)**: Cyclone Spin
     - `RMB` **Tap (`R1`)**: Stomp Shockwave | **Double-Tap (`R2`)**: Leap Slam / Terrain Leap | **Hold (`R+`)**: Fire Loaded Homing Missiles
     - `Space` **Tap**: Boost Leap (`~14` blocks) | **Hold (`0.45s`)**: Super Boost Leap (`~36` blocks)
     - `MMB` (Middle Mouse): Toggle Hard Lock-On (`[LOCK]` radar)

### Goldflame Qucusaur Mount (`velorise_teyvat_bosses:goldflame_qucusaur_mount`)

- **Subdue-to-Tame**: Reduce the **Goldflame Qucusaur Tyrant** boss to `1 HP` (`STATE_SUBDUED`), then right-click it to immediately tame and mount a full `320 HP` saddled **Goldflame Qucusaur**.
- **Flight & Phlogiston HUD**: Free aerial flight and gliding with a sleek bottom-center Phlogiston bar, camera roll, and smooth landing physics.
- **Controls**:
  - `LMB` **Hold**: Continuous heat-scaling Pyro particle breath (`heatFactor` ramps `0% -> 100%` over `4s`: `5 -> 15` damage/hit, `17 -> 21` block range, `1.6 -> 2.1` block radius, `3s -> 6s` burn, plus `SOUL_FIRE_FLAME` blue core above `55%` heat).
  - `RMB` **Tap**: Flame Dash | **Hold (Mid-Air)**: Aerial Drill Dash along aim direction.
  - `Space` / `Ctrl`: Ascend / Boost & Descend.
- **Phlogiston Flute / Saddle & Crest**: Right-click to recall your Qucusaur (`64`-block radius), `Shift + Right-Click` to toggle **Follow / Stay**, right-click a mob to command a fireball strike, or store/summon via **Goldflame Qucusaur Crest**. Heal with normal food or fire items (`Blaze Rod`, `Magma Cream`, `Fire Charge`).

### Ruin Submersible & Geo Tunnel Driller

- **Ruin Submersible (`velorise_teyvat_bosses:ruin_submersible`)**: Aquatic exploration & combat vehicle with Hydro Torpedo fire and underwater steering.
- **Geo Tunnel Driller (`velorise_teyvat_bosses:geo_driller`)**: Underground tunneling vehicle for rapid subterranean excavation.

---

## Overworld Arenas, Rewards & Original Audio

- **Natural-Blended Boss Arenas**: 8 World Boss structure arenas (`cryo_regisvine_arena`, `anemo_hypostasis_arena`, `thousand_winds_temple_arena`, `primo_geovishap_arena`, `goldflame_qucusaur_arena`, `jadeplume_terrorshroom_arena`, `thunder_manifestation_arena`, `hydro_tulpa_arena`) with terrain-hugging perimeter blending and safe `/locate` surface coordinates.
- **Trounce Blossom & Respawn Anchor**: Defeated bosses spawn a **Trounce Blossom** (`trounce_blossom`) for reward claims, followed by a **Ley Line Respawn Blossom** (`boss_respawn_anchor`) for in-place re-summoning.
- **Collectible 3D Boss Trophies**: Boss trophies rendered from the bosses' actual 3D models (right-click placed trophies to toggle static statue vs. animated hologram mode).
- **Original Boss Themes & Mech SFX**: Original `.ogg` boss themes playable in-combat and via Jukebox Music Discs (`music_disc_*`), plus synthesized mechanical servo/joint/clank/reactor/radar SFX.

---

## Building from Source

Supports **NeoForge 1.21.1**, **Fabric 1.21.1**, and **Forge 1.20.1** (uses JDK 17 for `1.20.1` and JDK 21 for `1.21.1`):

```powershell
cmd.exe /c "set NONINTERACTIVE=1 && build-all.bat"
```

---

## Project Structure

```text
velorise_teyvat_bosses/
├── 1.20.1/            # Forge 1.20.1 module
├── 1.21.1/            # Common + NeoForge + Fabric 1.21.1 modules
├── models/            # Blockbench .bbmodel source files
├── shared-resources/  # Shared assets, sounds, textures, structures, loot tables & tags
├── build-all.bat      # Multi-loader build script
└── README.md
```

---

## License & Disclaimer

Copyright (c) 2026 **velorise2206** — **MIT (Code & Documentation Only)**.

- *Velorise: Teyvat Bosses* is an **unofficial, non-commercial fan-made mod** inspired by *Genshin Impact* and is **not affiliated with, endorsed by, or associated with HoYoverse / Cognosphere Pte. Ltd.** (or Mojang / Microsoft). All *Genshin Impact* trademarks, names, and related IP belong to **HoYoverse / Cognosphere Pte. Ltd.**
