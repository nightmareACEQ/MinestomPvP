# Testing record

## Checks run in this workspace

- **Java syntax:** `java-parser` 3.0.1 parsed 129 Java source files with 0 syntax errors after the main implementation pass. Re-run after final edits; this parser does not resolve symbols or validate Minecraft/Fabric methods.
- **Bundled JSON:** Python's standard `json` module can parse each bundled data JSON; included as a repeatable one-shot check below.
- **Module registration:** source scan found 82 `new ...Module()` registrations and no missing registered module source file.
- **Minecraft/Gradle compile:** passed in GitHub Actions workflow run [49411525908](https://github.com/nightmareACEQ/MinestomPvP/actions/runs/49411525908) using Java 25, Loom 1.19.7, Minecraft 26.4, and Fabric API 0.169.3+26.4. The published jar is [pvpclient-1.1.0.jar](https://github.com/nightmareACEQ/MinestomPvP/releases/download/pvpclient-26.4-1.1.0/pvpclient-1.1.0.jar). Local compilation is unavailable because this workspace has no Java installation.
- **In-game/client test:** not performed. Compilation does not verify GUI appearance, input ordering, runtime performance, or server behavior.

Run local checks from the project root:

```sh
python3 - <<'PY'
import json
from pathlib import Path
for path in Path('pvp-client/src/main/resources/data').glob('*.json'):
    json.loads(path.read_text())
    print('valid JSON:', path)
PY

gradle :pvp-client:build
```

Test in a disposable Minecraft 26.4 Fabric instance (single-player first):

1. Open Right Shift GUI at 16:9, 4:3 and small GUI scales; exercise category scrolling/search and module toggles.
2. Expand every module and verify each setting type, custom keybind edge behavior, reset, and profile reload.
3. Verify regular sprint controls, target selection, health-change hit telemetry and attack cooldown display. Confirm no action is delayed when AutoCrit is disabled.
4. In a local test world, test cobweb placement support/range/hand selection and server rejection behavior; do not use a public server for automation testing.
5. Apply/remove effects and check threshold warnings for each configured effect and sorting/filtering in potion timer.
6. Drag/scale/toggle every HUD element and reload the profile.
7. Edit/remove/add a knowledge record; add a video lead; create/remove a kit record; start/stop training and inspect its session metrics.
8. Inspect logs, tick time and memory in a representative client session.

Do not interpret source-only syntax validation as a passed Minecraft build or runtime validation.
