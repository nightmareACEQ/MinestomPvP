# PvPClient — Fabric client mod

A client-side Minecraft 26.4 project focused on SMP combat telemetry, inventory awareness, compact HUDs, configurable modules, local profiles, PvP notes, and practice-kit records. The ClickGUI uses five narrow dark translucent category panels, pink/purple highlights, expandable settings, and the world visible behind it.

> **Build status:** verified on GitHub Actions run [49411525908](https://github.com/nightmareACEQ/MinestomPvP/actions/runs/49411525908). Download the compiled [PvPClient 1.1.0 jar for Minecraft 26.4](https://github.com/nightmareACEQ/MinestomPvP/releases/download/pvpclient-26.4-1.1.0/pvpclient-1.1.0.jar).

## Compatibility

| Component | Target |
|---|---|
| Minecraft | 26.4 (and 26.4.x) |
| Loader | Fabric Loader 0.20.1 or newer |
| Fabric API | 0.169.3+26.4 |
| Mappings | Mojang names (Minecraft 26.x is unobfuscated) |
| Java | 25 |
| Gradle plugin | Fabric Loom 1.19.7 |

The client is isolated in `pvp-client`; the repository root remains the separate Minestom PvP library. The `pvp-client` Gradle project is also included in root settings.

## Build

With Java 25 installed, from this directory run:

```sh
./gradlew build
```

The distributable appears under `build/libs/`. This subproject includes a Gradle 9.8.2 wrapper and requires access to Fabric Maven, Gradle Plugin Portal, Maven Central, and Mojang's library repositories.

## Install

1. Install Minecraft Java Edition **26.4**.
2. Install Fabric Loader 0.20.1 and Fabric API `0.169.3+26.4`.
3. Download the 26.4 jar from GitHub Releases.
4. Put `pvpclient-1.1.0.jar` in `.minecraft/mods/`.
5. Launch the Fabric 26.4 profile. Press **Right Shift** to open the ClickGUI.

No server plugin or server installation is required. Modules that place/interact with blocks still depend on ordinary vanilla interaction and server acceptance. Do not assume any module bypasses server-side reach, permissions, anti-cheat, or custom combat rules.

## Controls

- **Right Shift:** open/close ClickGUI.
- **Left-click a module row:** enable/disable.
- **Right-click a module row:** expand/collapse its settings.
- **Click setting rows:** toggle booleans, cycle modes/colors, edit text, bind a key, or set a numeric slider.
- **Mouse wheel over a category:** scroll its module list.
- **Module keybinds:** polled on key-down edges while no screen is open.
- **Knowledge / Kits / Research:** bottom navigation in ClickGUI.
- **HUD Editor:** enable `HudEditor` in Render, or open its module keybind.
- In the HUD editor, drag an element, right-click to hide it, mouse-wheel to resize, `R` to reset approximate positions, and Escape to close.
- In ClickGUI, `R` resets settings for expanded modules; keybind capture is handled by clicking its setting row.

## Configuration and data

- Auto-saved profiles: `.minecraft/config/pvpclient/profiles/*.json`.
- Knowledge edits: `.minecraft/config/pvpclient/knowledge.json`.
- User kits: `.minecraft/config/pvpclient/kits.json`.
- Bundled reference data: `src/main/resources/data/{knowledge,research,kits}.json`.
- The ClickGUI's setting values, module states, theme colors, profile name and HUD layout are written through the debounced config manager.

See [STRUCTURE.md](docs/STRUCTURE.md), [MODULES.md](docs/MODULES.md), [CONFIGURATION.md](docs/CONFIGURATION.md), [RESEARCH.md](docs/RESEARCH.md), [TESTING.md](docs/TESTING.md), and [LIMITATIONS.md](docs/LIMITATIONS.md) for details.
