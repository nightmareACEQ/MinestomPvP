# PvP research catalog

Research seed records are bundled at `src/main/resources/data/research.json` and loaded locally by `KnowledgeManager`. They are curated, not a live API client. Repository and video URLs are exact, and research notes identify what was actually inspected. The set intentionally distinguishes source-code evidence from tutorial claims.

## GitHub repositories

Repository metadata (license, branch, push timestamp and project version declarations) and relevant file paths were checked through GitHub's API. Relevant source files were fetched through the GitHub Contents API where noted. Current branch version metadata can change; this is a snapshot checked on **2026-12-14**.

| Repository | Purpose and relevant files | License / version / activity | What to learn / boundary |
|---|---|---|---|
| [CCBlueX/LiquidBounce](https://github.com/CCBlueX/LiquidBounce) | Fabric utility client. Inspected `src/main/kotlin/net/ccbluex/liquidbounce/features/module/modules/combat/criticals/ModuleCriticals.kt`, `.../criticals/modes/CriticalsJump.kt`, `.../movement/ModuleSprint.kt`, and `src-theme/src/routes/hud/elements/targethud/TargetHud.svelte`. | GPL-3.0; current `main` declares Minecraft `26.2` to `<26.4`; metadata reported push 2026-12-13 and not archived. | Mode-based feature architecture, event gating, sprint state and separation of target HUD display. It is not a 1.21.1 compatibility source. GPL code was not copied into this project. |
| [clickcrystals-development/ClickCrystals](https://github.com/clickcrystals-development/ClickCrystals) | Fabric crystal-PvP assist. Inspected `src/main/java/io/github/itzispyder/clickcrystals/gui/hud/positionable/ArmorPositionableHud.java`, `.../hud/fixed/EntityIndicatorHud.java`, and entity-indicator simulation classes. | MIT; current `main` declares Minecraft 26.2, Loader 0.19.3 and Fabric API 0.154.2+26.2; reported push 2026-09-02 and not archived. | Positionable HUD components, render gating and simulation/render separation. Its current code is not a 1.21.1 compile reference and does not document general SMP combat behavior. |
| [Lopata12958/PulseVisuals](https://github.com/Lopata12958/PulseVisuals) | PvP visual mod; inspected `src/main/java/com/pulse/visuals/client/visual/TargetHUD.java`. | MIT; `gradle.properties` declares Minecraft 1.21.4, Loader 0.16.9, Fabric API 0.110.0+1.21.4; latest metadata push checked was 2025-12-08, not archived. | Crosshair target acquisition on a short tick interval and exposing health, armor, name and distance. Treat maintenance as inactive for this snapshot; do not rely on it as a 1.21.1 API source. |

These projects were used as architectural/research references, not source dependencies. No GitHub contents or third-party code is copied into the client. No per-project full license text is bundled; consult each exact repository license before reuse.

## YouTube research

The bundled video rows include the title, channel, original URL, topics, summary, mechanics and any supplied timestamps. Pages/transcripts were accessed where available; **video playback is not claimed**. YouTube records can be selected and added to the local knowledge library with the `A` key on the Research screen's YouTube tab. Added records are notes; no media is downloaded.

| Video | Evidence accessed | Useful mechanics / caution |
|---|---|---|
| [How to Stun Slam Consistently in Minecraft (Secret Technique)](https://www.youtube.com/watch?v=ttkeMY68JwU) — Voyeo, 2025-02-24, 5:39 | YouTube page metadata, description and generated transcript; transcript timestamps: 0:24, 1:08, 2:22, 3:21, 3:36, 4:08. | Describes shield stun/follow-up mace timing and a Carpet practice dummy. Description explicitly labels its commands for Minecraft 1.21.4; not assumed safe for 1.21.1. Transcript states a two-input sequence and practice setup. |
| [Sword Advanced Tips & Strategies](https://www.youtube.com/watch?v=bx2PfMev28w) — Only_A_Squid, 2021-08-07, 3:10 | YouTube page metadata, description and generated transcript; timestamps 0:51 sprint resetting, 1:18 and 2:06 strafe patterns. | Creator describes S-tapping, alternating diagonal movement and synchronization with hits in 1.9 combat. Older general technique, not a modern SMP balance test. |
| [INSANE Mace Practice Tutorial with Wind Charge Combo!](https://www.youtube.com/watch?v=8umTAgH356g) — GAMER SMARTNESS, 2026-05-09, 1:19 | Page metadata, description and generated transcript; no timestamps supplied. | Page describes beginner mace/wind-charge training. Transcript is mostly Hindi and appears to describe Pocket Edition. Included as an unverified lead, not Java SMP mechanics evidence. |

The earlier repository/video research leads from discovery searches are not all included in the shipped catalog; only the three repository entries above have source-level inspection notes, and only these three video leads have precise checked metadata. The catalog does not claim to contain a complete survey of all techniques or content.

## Mechanics verification policy

- Client-observed values (health, position, velocity, equipment, active effects) are not the authoritative server simulation.
- Server plugins, latency, combat rules and protection/anti-cheat can change outcomes.
- No external API or YouTube live search is called by the Minecraft client. Users can edit local seed records or add video records.
- The client does not implement reach spoofing or hidden entity inspection. `ReachInspector` reports observed distance only.
- Numeric damage details should not be inferred from tutorial summaries; the current damage estimator is explicitly approximate and the mace smash formula is not implemented.
