# Configuration and controls

## Module settings

Each registered module owns a `Keybind` setting (default: unbound) plus module-specific typed settings. The ClickGUI renders settings inline after right-click expansion:

- **Boolean:** left-click to toggle.
- **Number:** click on the slider track to set the value; values are clamped and quantized to their declared step.
- **Mode:** left-click to cycle the declared mode list.
- **Color:** click to cycle the bundled accent palette.
- **String:** click the row, type to append, Backspace to delete, Escape to stop editing.
- **Keybind:** click the row and press a key. Custom module binds are polled only while the player is not in a screen.
- **Reset:** press `R` in ClickGUI to reset settings for all expanded modules.

Setting changes are serialized to JSON and marked dirty by the GUI. A debounced writer saves shortly after a change; `ConfigManager` also exposes explicit save, import and export operations through its API.

## Profiles

Profiles are named JSON files in `config/pvpclient/profiles/`. `ProfileManager` switches to its configured name when activated. `ConfigManagerModule` supports an Export/Import operation; exported JSON files are written under `config/pvpclient/exports/`, and imports are limited to a sanitized JSON filename in that directory. The loader sanitizes profile paths before creating files. The default profile cannot be deleted.

The profile stores module enable states, all module settings, theme palette/colors/scale and registered HUD layout. A malformed individual setting is logged and skipped rather than aborting the entire profile load.

## HUD

HUD element positions, scale and visibility are stored in the active profile. The HUD editor supports drag movement, mouse-wheel scaling, right-click visibility, and an approximate reset layout. Target HUD width, height, accent and visible data are module settings. Other element settings are exposed by their Render modules and HUD element classes.

## Knowledge, research and kits

- Bundled read-only seeds live under `src/main/resources/data/`.
- User knowledge edits persist separately to `config/pvpclient/knowledge.json`; deleted seed IDs are stored as tombstones.
- User kit records persist to `config/pvpclient/kits.json`.
- Research repository and video records are bundled and searchable in the Research screen. Opening a record delegates to the operating system browser. Adding a video makes a knowledge record; it does not download the video.

## GUI navigation

Right Shift opens the five-category panel GUI. Bottom navigation opens Knowledge, Kits and Research. Module search filters names and descriptions across the visible category lists. Mouse wheel over a panel scrolls its module list. The GUI does not pause single-player gameplay.
