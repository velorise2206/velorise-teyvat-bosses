# Changelog

All notable changes to **Velorise: Teyvat Bosses** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [Unreleased]

### Added
- **33 Custom Boss OGG SFX**: Added bespoke mono 44.1 kHz OGG Vorbis sound effects across all 6 remaining bosses (**Goldflame Qucusaur Tyrant**, **Hydro Tulpa**, **Thunder Manifestation**, **Jadeplume Terrorshroom**, **Cryo Regisvine**, and **Anemo Hypostasis**), normalized to `-16.5..-15.2 LUFS` with natural pitch variation across all 3 loaders (`0.44 MB` total).
- **Reactive Damage & Overheat Layers**: Added seamless molten vein overlay (`damage_crack_overheat.png`) scaling with damage/overheat/stun states on **Ruin Guard**, **Ruin Nautilus**, and **Primo Geovishap**, plus dual-layer scrolling energy shells for **Goldflame Qucusaur Tyrant** (`golden_flame_shell.png`) and **Hydro Tulpa** (`hydro_water_shell.png`).
- **Boss Death Dissolve VFX & SFX**: Added a 3-stage obsidian-char and noise-erosion ash disintegration effect with rising dark ash, elemental motes, and subtle dissipation audio across all 9 bosses (**Jadeplume Terrorshroom**, **Goldflame Qucusaur Tyrant**, **Primo Geovishap**, **Cryo Regisvine**, **Hydro Tulpa**, **Thunder Manifestation**, **Anemo Hypostasis**, **Ruin Guard**, and **Ruin Nautilus**).
- **Boss Shield Break Cap**: Added a shared rolling-window shield-break cap (`enableShieldBreakCap`, `minShieldBreakSeconds = 5.0` in `velorise_teyvat_bosses.toml`) preventing rapid-tick elemental weapons from shredding **Cryo Regisvine** and **Goldflame Qucusaur Tyrant** shields instantaneously in both **Velorise's Staves** and vanilla modes.
- **Environmental Lava & Fire Anti-Cheese**: All 9 bosses now ignore passive environmental lava, fire, magma, and campfire hazards while preserving full Pyro combat interactions (**Velorise's Staves**, elemental reactions, Fire Aspect, Flame bows, Fireballs); **Cryo Regisvine** and **Hydro Tulpa** solidify nearby lava into Obsidian/Cobblestone and extinguish fire/campfires.

### Changed & Improved
- **Unified Animation & Secondary Physics Engine**: Converted all 5 oversized `.bbmodel` animation files to compact `.animation.json` (`8.27 MB → 1.41 MB`), expanded `BedrockAnimationLoader` with 14+ easing modes (`Back`, `Expo`, `Elastic`, `Quart`, `Circ`, `step`), unified crossfades onto `SmoothPoseBlender` (C2-Quintic + hysteresis + `IntermittentTrigger` idle variations), added reusable `DynamicBoneChain` physics across 6 bosses and **Goldflame Qucusaur Mount**, and removed dead `BbmodelMeshLoader`.
- **Boss Model, Texture & VFX Overhaul**: Upgraded geometry (`flatPlanes` crests/fins/plumes/wings), crisp quantized pixel-art palettes (`0` alpha bleed on all 9 boss textures), and combat VFX across **Goldflame Qucusaur Tyrant** (+ Mount), **Hydro Tulpa** (+ Half Tulpa), **Thunder Manifestation** (`101` elements, orbiting Electro halo, 12 hitstop triggers), **Anemo Hypostasis** (`68` elements, vacuum/tornado/clap ribbons), **Ruin Nautilus** (`308` elements, `2,019` KF), **Cryo Regisvine**, **Ruin Guard** (`875 KB → 562 KB`, `112` colors), and **Jadeplume Terrorshroom** (`306 KB → 170 KB`, `128` colors).
- **Network Particle Optimization**: Offloaded 31 repeating server→client cosmetic `sendParticles` loops (ambient drifts, bubble wakes, overheat smoke, subdued hearts, running wakes) to client-side `level().addParticle(...)` driven by synced entity state across 6 bosses (`279 → 248` total server call sites).
- **Jadeplume Terrorshroom**: Overhauled animations (forward-gait leg IK, cohesive lotus-fan tail choreography, Fury Pass 2 direct trip-collapse into Exhausted Stun, smooth context-aware crossfades with `idle ↔ walk` hysteresis, `0.70s` stand-up recovery, and damped tail physics), UV-exact painterly HD textures, Scorched destructible Spore Pods, orbital Barrage spears, doubled **Jadeplume Mount** barrage stamina cost, and upgraded **Jadeplume Mount** to 47-bone Pose-Snapshot C2-Quintic blending.

### Fixed
- **Client Renderer Memory Leaks**: Replaced unbounded `HashMap<Integer, ...>` entity-ID state caches in `RuinNautilusRenderer`, `RuinMechRenderer`, `CryoTurretRenderer`, and `PartInstallAnimator` with `WeakHashMap<Entity, ...>` across both `1.21.1` and `1.20.1`.
- **Boss Death Dissolve Lifecycles**: Fixed missing/premature death timers on **Cryo Regisvine**, **Anemo Hypostasis**, **Goldflame Qucusaur Tyrant**, and subdued **Jadeplume Terrorshroom**, removed vanilla white death smoke from **Ruin Guard**, added explicit `dragonExplosionAlpha` batch flush before `entityDecal`, and added `deathTime` fallbacks across all 9 boss renderers.
- **Mount Dash Hit Caps & Rider Saddle Sync**: Capped **Jadeplume Mount** Charge and **Goldflame Qucusaur Mount** Flame Dash to 1 hit per target per dash; welded the rider rigidly to **Jadeplume Mount**'s animated 3D saddle quaternion with corrected hip pivot, yaw cancellation, and 0-latency client banking.
- **Non-Living Entity Fire Overlays**: Marked **Trounce Blossom**, **Boss Respawn Anchor**, and all non-living boss constructs/projectiles as fire-immune across all 3 loaders, and suppressed vanilla fire overlays (`displayFireAnimation() = false`, `clearFire()`) on blossoms and respawn anchors so they no longer appear burning in lava or fire.

---

## [1.0.1-beta] - 2026-12-25

Model, texture, VFX, and animation polish update plus critical **Forge 1.20.1** and client rendering crash fixes across **Minecraft 1.21.1 (Fabric & NeoForge)** and **Minecraft 1.20.1 (Forge 47.3.0)**.

### Changed & Improved
- **Boss Models, Textures & UVs**: Overhauled 3D geometry, 512px HD textures, and UV symmetry across **Primo Geovishap** (v3 model/head/belly/back polish and infusion visuals), **Jadeplume Terrorshroom**, **Goldflame Qucusaur Tyrant** (back-face UV symmetry and wing membranes), **Hydro Tulpa** (articulated hands/grip and cleaner body), **Thunder Manifestation** (redesigned Strike Probes), **Cryo Regisvine**, and **Ruin Guard**.
- **Combat VFX & Animations**:
  - **Hydro Tulpa**: Overhauled `spear_toss` overhead animation, yaw-invariant alignment, exact projectile handoff, ground-embed behavior, and launch/flight/impact water VFX.
  - **Thunder Manifestation**: Fixed inverted wing animations, stretched **Walls of Lightning** `3×`, and upgraded electro combat VFX and layered audio.
  - **Jadeplume Terrorshroom**: Redesigned spore/leaf-dart projectiles, replaced glued-on charge beams/auras with detached world-space running wakes, and added alternating stepping leg keyframes + stride motion for Rapid Pecks.
  - **Cryo Regisvine & Anemo Hypostasis**: Removed blocky `frost_ring` cubes, aligned laser sweep hitboxes, and refined Anemo wing/scissor animations and core spawn alignment.
- **Items, Blocks & Trophies**: Updated textures for **Condensed Redstone Block**, **Hydro Membrane**, **Eternal Storm Battery**, vehicle part icons, and the **Ruin Guard Trophy** angle.

### Fixed
- **Forge 1.20.1 Launcher Crash**: Added missing `refmap` declaration to Forge `velorise_teyvat_bosses.mixins.json` so all mixins resolve cleanly in production launchers.
- **Client Render Crashes**: Fixed stale `VertexConsumer` / `BufferBuilder` crashes in **Thunder Manifestation** VFX (`STATE_SUNDERING_PLUMES`, `STATE_WALLS_OF_LIGHTNING`) and mount rendering.
- **Gameplay & Mount Polish**: Added HP-threshold stun wake-ups for **Anemo Hypostasis** and **Jadeplume Terrorshroom** (`75% / 50% / 25%`), fixed mount camera/rider saddle alignment and shared-model flight animations, and removed separate **Cryo Regisvine** weakpoint core construct models so hitting the root/flower hitbox breaks the Cryo shield directly.

---

## [1.0.0-beta] - 2026-12-19

Initial public beta release for **Minecraft 1.21.1** (**Fabric** & **NeoForge**).

### Added

#### Bosses & Custom Arenas
- **Cryo Regisvine** (`cryo_regisvine_arena`): Multi-phase ice boss housed in a generated underground ice cavern with a surface entrance tunnel. Features root and corolla weakpoints, frost darts, ice pillars, and sweeping beams; drops **Cryo Turret** parts (Root, Stem, Corolla), Trophy, and the *Frostbound Bloom* Music Disc.
- **Anemo Hypostasis** (`anemo_hypostasis_arena`): Floating wind boss with an innate Anemo aura, tornadoes, updraft wind currents, and a Wind Crystal revival phase; drops **Anemo Prism Cubes** (for the **Anemo Cube Companion** and **Anemo Boots**), Trophy, and the *Gale of Beth* Music Disc.
- **Ruin Guard** (`thousand_winds_temple_arena`): Heavy physical boss with an eye-core stun mechanic, 6-missile homing barrage, 3-hit melee combo, cyclone spin, and Phase 2 Overdrive; drops 5 **Ruin Mech** salvage parts, Trophy, and the *Iron Sentinel* Music Disc.
- **Primo Geovishap** (`primo_geovishap_arena`): Multi-part Geo colossus with elemental infusion (Pyro, Hydro, Cryo, or Electro), Primordial Shower, and shield counter-reflect; drops **Primordial Jade** (for **Geovishap Armor** and **Geo Tunnel Driller** parts), Trophy, and the *Sovereign of the Ancient Veins* Music Disc.
- **Goldflame Qucusaur Tyrant** (`goldflame_qucusaur_arena`): Aerial Pyro dragon with a `24 U` Golden Flame Ward (chippable with Snowballs, Tridents, or Hydro), sweeping flame breath, and subdue-to-tame at `1 HP` into a rideable **Goldflame Qucusaur Mount**; drops Trophy and the *Goldflame Tyrant* Music Disc.
- **Jadeplume Terrorshroom** (`jadeplume_terrorshroom_arena`): Dendro boss cycling between Normal, Activated Fury (leading to Exhausted Stun), and Scorched states, with Majestic Dance, Furious Charge, spore volleys, and subdue-to-tame into a rideable **Jadeplume Mount**; drops **Majestic Hooked Beaks** (for the **Verdant Spore Chestplate**), Trophy, and the *Sumeru Fungal Sanctuary* Music Disc.
- **Thunder Manifestation** (`thunder_manifestation_arena`): Floating End-dimension Electro boss with Lightning Strike Probes, Lock-On Enrage, Sundering Plumes, Walls of Lightning, Homing Thunder Cage, and Dive Bomb; drops **Storm Beads** (for **Thunder Surge Elytra**, **Thunder Dash Leggings**, and the **Eternal Storm Battery**), Trophy, and the *Tempest of Amakumo Peak* Music Disc.
- **Hydro Tulpa** (`hydro_tulpa_arena`): Flooded-cavern Hydro colossus featuring 9 combat moves, Half-Tulpa summons, and `1.35×` Enhanced absorption; drops **Water That Failed To Transcend** (for the **Tidebreaker** trident and **Abyssal Diving Helmet**), Trophy, and the *Lament of the Sunken Cavern* Music Disc.
- **Ruin Nautilus *(Ocean Mini-Boss)***: `200 HP` mechanical sentinel patrolling Deep Ocean biomes with torpedo salvos, hydro-jet rams, sonar shockwaves, and a Dorsal Railgun; drops **Abyssal Clockwork Gears** (for **Ruin Submersible** parts) and Trophy.

#### Pilotable Vehicles, Turrets & Tameable Mounts
- **Ruin Mech**: 5-part outdoor-assembled pilotable mech with a 1st-person Khaenri'ah visor HUD, 6-missile magazine, `LMB`/`RMB`/`Space` combat moves, and `MMB` Lock-On targeting.
- **Ruin Submersible**: 3-part underwater vehicle equipped with Hydro Torpedoes and dynamic underwater lighting.
- **Geo Tunnel Driller**: 3-part subterranean boring machine supporting `3×3` to `5×4` digging profiles, Sweeping Edge / Efficiency / Fortune / Silk Touch enchantments, `27`/`54`-slot chest cargo, toggleable auto-paver (`B`), and turbo surge mode.
- **Cryo Turret**: Craftable defensive turret assembled from Cryo Regisvine parts (Root, Stem, Corolla), scaled to `3/4` (`0.75×`, `1.80F` scale / `3.83×6.98` hitbox) of the Cryo Regisvine boss.
- **Goldflame Qucusaur Mount**: Flying Pyro mount with a Phlogiston HUD, heat-scaling flame breath, Flame / Aerial Drill Dash, and Flute & Crest summoning/control items.
- **Jadeplume Mount**: Agile Dendro mount with vertical wall climbing, Spore Nova, Peck, Tail Whip, and Charge attacks.

#### Unified Redstone Energy System & Device Mechanics
- **Power Sources**: Unified Redstone Energy system for mechanical vehicles and devices—**Redstone Block** (`100 Energy`), **Condensed Redstone Block** (`900 Energy`), and **Eternal Storm Battery** (`Infinite Energy`, crafted from `4` Storm Beads + `1` Condensed Redstone Block).
- **Energy Enchantments**: Added **Core Capacity** (`I–III`) and **Energy Conservation** (`I–III`) enchantments for mechanical devices.
- **Machine Destruction & Protection Config**: Added `enableDeviceKeepOneHp` (default `true`) so disabled machines stop at `1 HP` for repair; when set to `false`, hitting `0 HP` triggers an explosion and scatters `1` to `max(1, parts - 1)` random welded parts while preserving chest cargo and any installed **Eternal Storm Battery**.
- **Driller Auto-Pave Inventory Toggle**: Added `enableDrillerPaveFromInventory` (default `false`) so Geo Tunnel Driller auto-paving pulls blocks strictly from its onboard chest by default, with an option to allow pulling from the pilot's inventory.

#### Boss Gear, Progression & Audio
- **Weapons, Armor & Accessories**: Added **Tidebreaker** trident, **Geovishap Armor**, **Verdant Spore Chestplate**, **Thunder Surge Elytra**, **Thunder Dash Leggings**, **Anemo Boots** (double-jump), **Anemo Cube Companion**, and **Abyssal Diving Helmet**.
- **Boss Compasses & Arena Respawn Loop**: Added **Boss Compasses** with a live 360° directional needle, **Trounce Blossoms** for post-kill reward claiming, and **Ley Line Respawn Anchors** enforcing a clean `flower → star → boss` respawn cycle.
- **3D Boss Trophies**: Placeable 3D trophy blocks for all bosses—right-click to toggle between static statue and animated hologram modes.
- **Original Boss Music & Jukebox Discs**: Custom combat themes for each world boss with collectible jukebox music discs.

#### Integrations & Configuration
- **Velorise's Staves Soft Compatibility**: Automatically integrates with [Velorise's Staves](https://github.com/velorise2206/velorise-staves) via `StavesElementBridge` when both mods are installed—enabling elemental reactions, innate boss auras, elemental shields, ambient Pyro/Electro environment effects, and Redstone-style electric arc discharge + contact Electro aura on placed **Condensed Redstone Blocks** and **Eternal Storm Batteries**.
- **Optional Mod Support**: Built-in support for **JEI** (recipes and info pages), **Jade** (boss, turret, and vehicle HUD tooltips), **Mod Menu** (Fabric config screen) / native NeoForge Config screen, and **Curios / Trinkets** tags.
- **In-Game Config & TOML (`config/velorise_teyvat_bosses.toml`)**: Includes Cataclysm-style damage, range, and anti-mob-army caps, global and per-boss HP / damage / drop / XP multipliers, boss block-breaking toggle, music / camera shake / hitstop toggles, `enableMountFireBlockIgnition` (default `false`), `enableDrillerPaveFromInventory` (default `false`), and `enableDeviceKeepOneHp` (default `true`).

### Notes
- **Supported Platforms**: Minecraft `1.21.1` on **Fabric** and **NeoForge**. A `1.20.1` Forge port is planned once the `1.21.1` beta stabilizes.
