# Testing record

## Checks run in this workspace

- **Java syntax:** `java-parser` 3.0.1 parsed 129 Java source files with 0 syntax errors after the main implementation pass. Re-run after final edits; this parser does not resolve symbols or validate Minecraft/Fabric methods.
- **Bundled JSON:** Python's standard `json` module can parse each bundled data JSON; included as a repeatable one-shot check below.
- **Module registration:** source scan found 82 `new ...Module()` registrations and no missing registered module source file.
- **Minecraft/Gradle compile:** not run successfully. The root Gradle wrapper exists, but Java is not installed; `./gradlew :pvp-client:build` exits immediately because `JAVA_HOME` and `java` are missing. Fabric Maven/Maven Central were also unreachable in earlier probes. Therefore mapped API symbol errors may remain.
- **In-game/client test:** not performed. No compiled jar or running Minecraft client is available in this environment.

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

Once built, test in a disposable 1.21.1 Fabric instance (single-player first):

1. Open Right Shift GUI at 16:9, 4:3 and small GUI scales; exercise category scrolling/search and module toggles.
2. Expand every module and verify each setting type, custom keybind edge behavior, reset, and profile reload.
3. Verify regular sprint controls, target selection, health-change hit telemetry and attack cooldown display. Confirm no action is delayed when AutoCrit is disabled.
4. In a local test world, test cobweb placement support/range/hand selection and server rejection behavior; do not use a public server for automation testing.
5. Apply/remove effects and check threshold warnings for each configured effect and sorting/filtering in potion timer.
6. Drag/scale/toggle every HUD element and reload the profile.
7. Edit/remove/add a knowledge record; add a video lead; create/remove a kit record; start/stop training and inspect its session metrics.
8. Inspect logs, tick time and memory in a representative client session.

Do not interpret source-only syntax validation as a passed Minecraft build or runtime validation.
