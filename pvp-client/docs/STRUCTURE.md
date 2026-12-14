# Project structure

`pvp-client` is an independent Fabric subproject. The repository root remains the MinestomPvP server-side combat library.

```text
pvp-client/
├── build.gradle.kts                 Loom/Fabric dependencies and Java 21 build
├── gradle.properties                Minecraft, Yarn, Loader, Fabric API versions
├── settings.gradle.kts              Standalone project plugin repositories
├── README.md                        Build, install and controls
├── docs/
│   ├── CONFIGURATION.md             Profiles, settings and keybind controls
│   ├── LIMITATIONS.md               Explicit implementation/verification boundaries
│   ├── MODULES.md                   Catalog of the 82 registered modules
│   ├── RESEARCH.md                  Verified GitHub and YouTube research notes
│   ├── STRUCTURE.md                 This map
│   └── TESTING.md                   Checks run and manual test plan
└── src/main/
    ├── java/com/pvpclient/
    │   ├── PvPClient.java           Fabric client entrypoint and event wiring
    │   ├── combat/                  Combat telemetry and combat-specific modules
    │   ├── config/                  Profile persistence and theme palette
    │   ├── gui/                     ClickGUI, HUD editor, knowledge, kit, research views
    │   ├── hud/                     Movable render components and manager
    │   ├── knowledge/               Local retrieval, repository/video records
    │   ├── kits/                    Item-ID loadout presets and practice metrics
    │   ├── misc/                    Notifications, search, theme, profiles, diagnostics
    │   ├── module/                  Base module, category and registration manager
    │   ├── movement/                Sprint controls and movement telemetry
    │   ├── player/                  Potion timers/warnings and player information
    │   ├── potion/                  Active-effect sampling and expiry tracking
    │   ├── render/                  HUD controls, target HUD config, crosshair, scale
    │   ├── setting/                 Typed settings and JSON codecs
    │   └── util/                    Rendering, combat math, target and state helpers
    └── resources/
        ├── assets/pvpclient/lang/en_us.json
        ├── data/knowledge.json      Seed PvP mechanics notes
        ├── data/kits.json           Bundled reference loadouts
        ├── data/research.json       Verified repo/video catalog
        └── fabric.mod.json          Fabric metadata and dependency bounds
```

The full source directory contains 129 Java files at the final syntax-validation pass. The `build` output is intentionally not checked in; no successful compile was possible in this environment.
