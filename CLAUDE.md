# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

- For codebase questions, first run `graphify query "<question>"` when graphify-out/graph.json exists. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).

## Project overview

ScaleMe is a client-side Fabric mod for Minecraft that scales player/NPC models and held/dropped items, plus a few camera/crosshair tweaks. It is a single-source, multi-version project: one `src/` tree is preprocessed by Stonecutter into per-version subprojects.

## Build system

Stonecutter (multi-Minecraft-version Gradle) generates per-version project copies, so tasks can be prefixed with a version — `./gradlew :26.3:runClient` launches a dev client for that version (DevAuth + ModMenu included), against a `run/` directory shared across versions. Versions are declared in `settings.gradle.kts` (currently `1.21.10`, `1.21.11`, `26.1`, `26.2` and `26.3`); `26.3` is the VCS/active version, so the checked-in source is the 26.3 variant.

- `./gradlew build` — build every version. `./gradlew :26.3:build` builds one.
- `./gradlew :26.3:buildAndCollect` — build and copy the mod jar (+ sources jar) into `build/libs/<mod.version>/`. Jars also land in `versions/<version>/build/libs/`.
- `./gradlew "Set active project to 1.21.11"` — switch the active version (rewrites versioned comments in `src/`). `./gradlew "Reset active project"` goes back to 26.3; run it before committing.
- Publishing (`publishMods`, `publishToAllPlatforms`) is a dry run unless `MODRINTH_TOKEN` / `CURSEFORGE_TOKEN` are set. Changelog text comes from `CHANGELOG.md`. Don't invoke publish tasks unless asked.

There is no test suite and no separate lint task — `build` is the correctness gate (compiles, remaps, applies mixins, generates resources). CI (`.github/workflows/build.yml`) runs `./gradlew build` on JDK 25.

Version/mod metadata (mod id, version, per-version dependency versions and `mod.mc_compat` ranges) is centralized in `stonecutter.properties.toml`, not scattered across `build.gradle.kts`. Bump versions there. Adding a Minecraft version means editing `settings.gradle.kts` and `stonecutter.properties.toml`, plus `releaseVersions` in `stonecutter.gradle.kts`.

Java target follows the MC version: 25 for ≥26.1, 21 for ≥1.20.5 (so 1.21.x), 17 below that.

## Multi-version model

`versions/*/` contains only build output — there are no per-version source trees. All version differences live in `src/` in one of two ways:

- **Inline Stonecutter comments**, where the active version decides which branch is uncommented on disk:
  ```java
  //? if >=26.1 {
  import ...KeyMappingHelper;
  //?} else {
  /*import ...KeyBindingHelper;
   *///?}
  ```
  **Never hand-edit the commented-out branch's comment markers** — switch the active version and let Stonecutter rewrite them.
- **Global replacements** in `stonecutter.gradle.kts` `parameters { replacements { ... } }`, which rewrite plain text or regex by version (e.g. `ResourceLocation`→`Identifier` for ≥1.21.11, `classTweaker` naming for ≥26.1, the Fabric API keybinding/command renames below 26.1, the `Gui`→`Hud` split for ≥26.2, the `ItemInHandRenderer` rename and GLFW→`InputConstants` change for ≥26.3). Prefer adding a replacement over scattering inline comments when the same token changes in many files. Each replacement works in both directions, so write the source in either form and keep the pair consistent.

Mappings are Mojang official (`loomx.applyMojangMappings()`), so class names match Mojang names (`AbstractClientPlayer`, `PoseStack`, `LivingEntityRenderer`), not Yarn.

## Architecture

Entry point `ScaleMe.onInitializeClient()` (`kdgaming0`) wires everything: MidnightLib config init, Hypixel Mod API packet registration, the sword-block keybind, the per-tick `FeatureFlags.update()`, and command registration.

Everything else is either a mixin (render-path hook) or a util (state read by mixins). Mixins never read config booleans directly; they read the tick-updated caches. Non-obvious contracts:

- **Config**: `config/ScaleMeConfig.java` is a MidnightLib `MidnightConfig` subclass. All settings are `public static` fields with `@Entry`/`@Comment` annotations, grouped into five categories (`hand_item`, `animation`, `scale`, `view`, `item`). Adding a setting means adding the field and its `en_us.json` lang keys (`assets/scaleme/lang/`); MidnightLib resolves labels and tooltips by field name. A new setting must also be added to `PresetManager`'s per-category defaults (see Presets).
- **Hot-path caching**: `FeatureFlags` collapses every config boolean into one `int` bitmask, recomputed once per client tick. Mixins call `FeatureFlags.isEnabled(MASK)` (all bits) or `anyEnabled(MASK)` (any bit) as their first-line early-out. A new toggle needs a new bit constant and a line in `update()`. `PerTickCache` memoizes entity-id → scale for the current tick/level (delegating to `ScaleResolver`), and `NpcCache` memoizes the Hypixel NPC check per tick.
- **`HandContext`**: the resolved per-hand item transform (translation/rotation/scale). `ItemInHandRendererMixin` populates it and `LayerRenderStateMixin` consumes it; it is only valid while `renderDepth > 0`.
- **Scale resolution**: `ScaleResolver.resolveScale()` is the single decision point. Own player → `playerScale`; Hypixel NPC → `hypixelNpcScale` (forced to 1.0 in dungeons); everyone else → `otherPlayersScale`, but only outside Hypixel or inside SkyBlock. This gating is deliberate anti-advantage behavior on Hypixel; preserve it when touching scale logic.
- **Hypixel integration**: `HypixelLocationState` subscribes to `LocationUpdateS2CPacket` from `hm-api` (Hypixel Mod API) to track server/SkyBlock/dungeon state, and resets on disconnect. `HypixelNpcUtil` detects NPCs heuristically: fake player entities whose scoreboard team has nametag visibility `NEVER`. Both no-op off Hypixel.
- **Presets**: `PresetManager` exports/imports config as compact JSON through the clipboard (no files), scoped by category, with a `SCHEMA_VERSION` and a per-category defaults map that must be kept in sync with `ScaleMeConfig`. Exposed via `/scaleme export [category]` and `/scaleme import <json>` in `command/Commands.java`.

# Mixins

Mixins live in `mixin/` and are declared in `scaleme.mixins.json`. All are client-side and use the prefix `scaleme$`:

- `ItemInHandRendererMixin`: the largest; first-person arm/item transform, swing overrides, sword block pose
- `LayerRenderStateMixin`: applies `HandContext` around item submit
- `AvatarRendererMixin` + `EntityRenderDispatcherMixin`: player scaling, hide-players, own nametag
- `LivingEntityRendererMixin`: villager-as-NPC scale
- `LivingEntityMixin`: swing duration
- `ItemEntityRendererMixin`: dropped items
- `CameraTypeMixin`: selfie cam
- `GuiMixin`: third-person crosshair

Several of these target classes that Minecraft renamed or split between 26.1 and 26.3 (`Gui`→`Hud`, `ItemInHandRenderer`→`FirstPersonHandsAndItemsRenderer`, `render*`→`submit*`). Those renames are handled by replacements in `stonecutter.gradle.kts`, so check there before assuming a target name is wrong.

## Verifying APIs

Your training data may predate MC 26.x. Don't rely on memory for Minecraft, Fabric or third-party class names, signatures, mapping names or injection targets. Verify them against the actual bytecode or source (`javap` on the Loom Minecraft jar or the dependency jar in `~/.gradle/caches`), and do it per target version, since names differ between 1.21.x and 26.x.

Minecraft 26.3 replaces GLFW with SDL. Use `InputConstants` for keys, mouse buttons and modifiers, not `org.lwjgl.glfw.GLFW`, and don't do arithmetic or range checks on key codes. Never compare mouse buttons with literals: left is 0 before 26.3 and 1 from 26.3 on, so use `InputConstants.MOUSE_BUTTON_LEFT`/`RIGHT`.

# Workflow

Investigate → plan → get approval → implement → validate → document. Follow the `work-on-problem` skill if it is installed; this file adds only the project specifics.

## When to keep going and when to stop

- **Before approval**: if any requirement is unclear, stop and ask rather than assume. Then stop after the plan and wait. No code before I approve.
- **After approval**: when a step doesn't need my input, keep going. Put status notes in the same message as your next action. Don't stop just to report progress or offer to continue.
- **Stop and ask** when you can't continue without me, when the approved plan turns out to be wrong or would change existing behavior, or before anything destructive: deleting files or data outside the plan, any `git push` or history rewrite, or writing anywhere outside this repository.
- If an investigation splits into independent tasks (for example tracing a rendering bug and auditing mixin order), suggest parallel sub-agents, one per task, but only when it clearly improves speed or quality.

For work with many steps, keep a checklist in `TASKS.md`, tick items as you finish them, and add anything new you find. Delete it once the task is documented.

## Validate

Run `./gradlew build` before considering the work complete and report the real result. It is the only automated gate and covers every version target.

Most behavior can only be verified in game. When it is, describe what to test, how to reproduce it, and the expected result, then wait for me to report back before documenting.

## Reporting

End every run with these headings, omitting any that are empty:

- **Needs from you**: decisions, approvals, in-game tests to run
- **Changed**: each file touched and what the change does, in plain language
- **Found**: findings, surprises, and anything you couldn't confirm (say where you looked)

## Documentation

After testing has passed:

- Add a concise entry to `IMPLEMENTATION_LOG.md`: what changed, why, and notable decisions. The whole file stays under 500 lines.
- Run `graphify update .` to keep the project graph current.
- If the work fixes a bug or adds a user-visible feature, add a short, non-technical entry to `CHANGELOG.md` for end users, with no implementation details or internal terms.
- Update this file only if a convention or contract changed.

`IMPLEMENTATION_LOG.md`, `graphify-out/` and `.claude/` are gitignored. They are local working context and won't appear in diffs or PRs.

## Principles

- **Scope**: only modify files needed for the requested change. No unrelated formatting, refactoring or reorganization unless asked or required to complete the task safely.
- **Preserve behavior**: unless the request explicitly changes it, keep existing behavior. If a change or trade-off is needed, raise it in the plan and wait for approval.