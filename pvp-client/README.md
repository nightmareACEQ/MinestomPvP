# PvPClient — Fabric client mod

A client-side Minecraft 1.21.1 project focused on modern SMP combat telemetry, inventory awareness, compact HUDs, configurable modules, local profiles, PvP notes, and practice-kit records. The ClickGUI uses the attached reference as its visual target: five narrow dark translucent category panels, pink/purple highlights, small rows, expandable settings, and the world visible behind it.

> **Build status:** source and project configuration are present, but a compiled jar is not included. This sandbox has no Java/Gradle installation and cannot reach Maven Central or Fabric Maven. Java syntax and bundled JSON have been checked separately; Minecraft API compilation and in-game testing remain outstanding. See [LIMITATIONS.md](docs/LIMITATIONS.md).

## Compatibility

| Component | Target |
|---|---|
| Minecraft | 1.21.1 |
| Loader | Fabric Loader 0.16.14 or newer compatible 0.16.x |
| Fabric API | 0.102.0+1.21.1 |
| Mappings | Yarn 1.21.1+build.3 |
| Java | 21 |
| Gradle plugin | Fabric Loom 1.14 |

The client is isolated in `pvp-client`; the repository root remains the separate Minestom PvP library. The `pvp-client` Gradle project is also included in root settings.

## Build

With Java 21 installed, from this directory run:

```sh
./gradlew build
```

The distributable should appear under `build/libs/`. A Gradle 9.2 wrapper is included in this standalone subproject. The first build needs access to Fabric Maven, Gradle Plugin Portal, Maven Central, and Mojang's library repositories. No jar is claimed until the command completes successfully.

## Install

1. Install Minecraft Java Edition **1.21.1**.
2. Install Fabric Loader for 1.21.1 and Fabric API `0.102.0+1.21.1`.
3. Build the project, or obtain a jar from a verified release when one exists.
4. Put the resulting `pvpclient-*.jar` in `.minecraft/mods/`.
5. Launch the Fabric 1.21.1 profile. Press **Right Shift** to open the ClickGUI.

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
