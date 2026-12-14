# BetterClearGlass

**Borderless glass, stained glass, tinted glass, panes, and ice—with zero dependencies.**

BetterClearGlass strips the harsh pixel borders and diagonal streaks off glass and ice textures dynamically at load time. Because it processes sprites directly in memory instead of shipping static PNG overrides, it works out of the box with vanilla textures and third-party resource packs alike—no OptiFine, Continuity, Indium, or Fabric API required.

Built for **Minecraft 26.1 – 26.4** (including full Deep Freeze ice support) on **any Fabric Loader (`>=0.15.0`)**, with or without Fabric API installed.

---

## Requirements & Compatibility

| Requirement | Supported |
| :--- | :--- |
| **Minecraft** | `26.1` – `26.4` (Unobfuscated / Deep Freeze ready) |
| **Mod Loader** | Fabric Loader `>=0.15.0` (all versions supported) |
| **Fabric API** | Optional (not required; fully compatible if installed) |
| **Environment** | Client-side only (safe on any vanilla or modded server) |
| **Java** | Java 25+ |

---

## Features (24 Built-In)

### Borderless & Optical Clarity
1. **Zero-Dependency Border Stripping** — Dynamically removes 1px or 2px borders on clear glass, all 16 stained glass colors, tinted glass, panes, and ice without external CTM libraries.
2. **Inner Streak & Noise Scrubbing** — Cleans out the harsh diagonal highlight pixels inside glass and ice textures.
3. **Per-Material Opacity Sliders** — Independently tune opacity (0%–100%) for clear glass, stained glass, tinted glass, and ice.
4. **Cross-Block Seamless Face Culling** — Hides internal seams between adjacent glass, multi-color stained glass, tinted glass, and ice blocks.
5. **Pane-to-Block Seamless Joining** — Eliminates overlapping seam lines where glass panes meet full glass blocks.
6. **Deep Freeze Ice Suite (26.4)** — Full border removal and seamless culling for `ice`, `packed_ice`, `blue_ice`, `frosted_ice`, `brittle_ice`, `packed_ice_bricks`, and `chiseled_packed_ice`.
7. **Micro Corner Glint** — Optional subtle 1px corner highlight (configurable alpha) so ultra-clear windows stay readable.

### Vision & Utility Modes
8. **Glass-Piercing Optical Zoom (`V`)** — Hold `V` to zoom in smoothly (scroll wheel adjusts magnification from `1.5x` to `12x`) while temporarily piercing through glass and ice walls.
9. **Ghost Glass / X-Ray Toggle (`X`)** — One-tap hotkey that makes glass and ice completely invisible while preserving hitboxes—ideal for inspecting redstone, farms, and interior framing.
10. **Aquarium Mode** — Clears underwater fog whenever you stand near or look through glass/ice underwater, turning ocean domes into crystal-clear observation rooms.
11. **One-Way Mirror Mode** — Keeps glass clear when viewed from darker interiors (below a configurable light threshold) while remaining visible from bright exteriors.
12. **Anti-Walk-In Proximity Pulse** — Displays a soft cyan screen-edge cue when walking close to ultra-clear or invisible glass walls so you don't walk into them.
13. **Night Contrast Mode** — Automatically flags low-light environments so glass remains easy to track in dark caves and Deep Freeze caverns.
14. **Architectural Color Harmonizer** — Unify glass palettes with built-in themes: *Vanilla*, *Nordic Frost*, *Warm Amber*, *Obsidian Smoke*, *Emerald Lab*, and *Prism Shift*.

### Creative Visual Modes
15. **Prismatic Edge Shimmer** — Replaces harsh borders with a thin iridescent rainbow edge.
16. **Dynamic Frost Edges** — Adds delicate procedural frost crystals along glass edges (and detects nearby heat sources).
17. **Raindrop Shimmer Indicator** — Tracks rain exposure overhead and activates subtle rain-shimmer status.
18. **Tinted Glass Light-Lock Overlay** — Adds a subtle violet micro-grid to tinted glass so mob-farm builders can distinguish light-blocking glass at a glance.
19. **Enhanced Mining Cracks** — Boosts crack contrast on `destroy_stage_*` sprites so breaking ultra-clear glass is always visible.
20. **Neon Blueprint / Wireframe Mode** — Converts glass and ice into crisp cyan architectural wireframes for planning domes, spheres, and megabases.

### Builder Tools & Configuration
21. **Silk Touch Safety Guard** — Protects glass and ice from accidental breaking without a Silk Touch tool (*Off*, *HUD Warn*, *Sneak to Break*, or *Strict Block*).
22. **Glass Cluster Scanner HUD (`K`)** — Looking at any glass or ice block shows its name, connected cluster block count (up to `256+`), light level behind the block, and Silk Touch safety status.
23. **Instant Texture Hot-Reload** — Texture changes apply automatically when closing the settings screen—no restart needed.
24. **Native Zero-Dependency Config GUI (`G`) + 6 Presets (`B`)** — Built with vanilla Minecraft UI widgets (no Cloth Config or YACL required). Cycle between *Vanilla Clean*, *Ultra Invisible*, *Architect Blueprint*, *Aquarium Dome*, *Arctic Frost*, and *Prismatic Chaos* with `B`.

---

## Default Keybinds

All keybinds can be customized in **Options → Controls → Key Binds → BetterClearGlass**:

| Key | Action |
| :---: | :--- |
| `G` | Open BetterClearGlass Settings |
| `V` (hold) | Glass-Piercing Optical Zoom (scroll to adjust) |
| `X` | Toggle Ghost Glass (X-Ray) |
| `B` | Cycle Visual Preset |
| `K` | Toggle Glass Cluster Scanner HUD |

---

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) (`0.15.0` or newer) for Minecraft `26.1`–`26.4`.
2. Drop `betterclearglass-1.0.0.jar` into your `.minecraft/mods/` folder.
3. Launch the game—no additional library mods needed.

Configuration is saved automatically to `.minecraft/config/betterclearglass.json`.

---

## Building from Source

```bash
./gradlew build
```

Compiled jars are output to `build/libs/betterclearglass-1.0.0.jar` (Requires Java 25).

## License

MIT License. Free to include in Modrinth and CurseForge modpacks.
