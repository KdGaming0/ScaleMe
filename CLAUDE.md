# CLAUDE.md

Guidance for Claude Code in this repository. This file holds the rules; `docs/ARCHITECTURE.md` explains how each part works. Read its section for a feature before changing that feature.

## graphify

The project has a knowledge graph in `graphify-out/`.

- For codebase questions, first run `graphify query "<question>"` (when `graphify-out/graph.json` exists), `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for one concept. They return a scoped subgraph, usually much smaller than grep output.
- Use `graphify-out/wiki/index.md` for broad navigation if it exists. Read `graphify-out/GRAPH_REPORT.md` only for architecture reviews or when the commands above aren't enough.

## Project

Scale Me is a client-side mod for Fabric and NeoForge that scales player, NPC and mob models, name tags, held and dropped items, and customises the first-person hand, camera, crosshair and screen overlays. One `src/` tree is preprocessed by Stonecutter into one subproject per Minecraft version and loader.

Packages under `com.github.kdgaming0.scaleme`:

| Package | Holds |
|---|---|
| `mixin/` | Render-path hooks. Thin: they call `util/`. |
| `util/` | The game-side rules (sizes, hiding, culling, hands, camera, overlays, Hypixel). |
| `config/` | `ScaleMeConfig`, config files, `HandSettings`, share codes. |
| `config/override/` | The three override lists and their entries. |
| `preset/` | Hand presets. |
| `preview/` | What the menu makes the game show (`MenuPreview`). Game-side, every version. |
| `gui/` | The live settings menu, `>=1.21.10` only. |
| `command/` | `/scaleme` and its subcommands. |
| `compat/` | Optional-hook reporting, MidnightLib hooks. |
| `duck/` | Interfaces for state added to Minecraft objects. |
| `platform/` | The loader layer: `Platform` (config folder, loaded mods), and each loader's entrypoint and events in `platform/fabric/` and `platform/neoforge/`. |

## Build

Versions are declared in `settings.gradle.kts`: Fabric `1.20.1`, `1.21.1`, `1.21.10`, `1.21.11`, `26.1`, `26.2`, `26.3`, `26.4`, and NeoForge `26.1-neoforge`, `26.2-neoforge`, `26.3-neoforge`, `26.4-neoforge`. `26.4` (Fabric) is the active version, so the checked-in source is its variant. Fabric projects use `build.gradle.kts` (Loom), NeoForge projects `neoforge.gradle.kts` (ModDevGradle); the two mirror each other, so a change to one usually needs the other.

- `./gradlew build`: build every version, the mod and the test mod. It is the only automated gate (no unit tests, no lint); CI runs it on JDK 25.
- `./gradlew :26.4:build`: build one version.
- `./gradlew :26.4:runClient`: dev client (DevAuth, Mod Menu) in the shared `run/`; `:26.4-neoforge:runClient` uses `run/neoforge/`. `./gradlew :26.4:runTestWorld` (or `:26.4-neoforge:runTestWorld`): the test instance (see Testing).
- `./gradlew :26.4:buildAndCollect`: copy the jars into `build/libs/<mod.version>/`.
- `./gradlew "Set active project to <ver>"` switches the active version; `./gradlew "Reset active project"` goes back to 26.4. Always reset before committing.
- Never run publish tasks (`publishMods`, `publishToAllPlatforms`) unless asked. They are dry runs without `MODRINTH_TOKEN` and `CURSEFORGE_TOKEN`; changelog text comes from `CHANGELOG.md`.
- Mod and dependency versions live in `stonecutter.properties.toml`, not the build scripts. A Minecraft version's section holds both loaders' values (NeoForge-only keys: `deps.neoforge`, `deps.midnightlib_neoforge`). A new Minecraft version needs `settings.gradle.kts`, `stonecutter.properties.toml` (including `deps.carpet_version`, a Modrinth version id), `releaseVersions` in `stonecutter.gradle.kts`, and `.github/workflows/build.yml`.

## Multi-version

`src/` is written for the active version. Stonecutter generates the others into `versions/<ver>/build/generated/`; never edit anything under `versions/`. The IDE only type-checks the active version.

- `1.20.1` to `1.21.11` are obfuscated and remapped with Mojang mappings (`loomx.applyMojangMappings()`), so names are Mojang's, not Yarn's. `26.x` is unobfuscated. `loom-back-compat` picks the Loom variant.
- Java is 17 on 1.20.1, 21 on 1.21.x and 25 on 26.x. **Shared code must compile on Java 17**: no `getLast()`, pattern-matching `switch` or other Java 21+ API or syntax outside a version branch. Clamp with `Math.clamp(` (26.4 removed `Mth.clamp`, and `stonecutter.gradle.kts` rewrites `Math.clamp(` to `Mth.clamp(` on `<26.4`; keep `import net.minecraft.util.Mth;`).

### Loaders

- Loader differences use the `fabric` and `neoforge` constants, in the same syntax as versions: `//? if neoforge {`. NeoForge exists only from 26.1, so a `neoforge` branch may use 26.x API.
- Shared code never imports `net.fabricmc` or `net.neoforged`. It asks `platform/Platform` (inline loader conditions) or offers plain methods (`ScaleMe.init`, `ScaleMeClient.onJoin`, `ClassicMenuLink.afterInit`, `HypixelLocation.onLocation`) that each loader's entrypoint in `platform/fabric/` or `platform/neoforge/` calls from its own events. The test mod does the same through `ScaleMeTestMod` and `testmod/platform/`.
- `platform/fabric/` and `platform/neoforge/` are whole loader-only folders: each build script disables the other loader's with `sc.files.disable`, so the active version (Fabric 26.4) holds the NeoForge files commented out (`/*!stonecutter-disabled`). To edit them, switch to `26.4-neoforge`, then reset.
- Commands are built for `Object` (`ScaleMeCommands.build()`), since they never read the source; each loader registers the same tree. Command output goes through `Screens.chat`.

### Choosing a mechanism

Pick the first that works:

1. **Version-neutral code**: APIs that are the same in every version.
2. **Inline condition**: the default for any difference confined to one file, including a single renamed token, different logic, signatures or control flow, or a class or method missing in some versions. Put a one-line comment above it saying what changed and when. Bigger differences use the same tool (whole methods, imports or a whole file in a closed block), never a parallel per-version file. Share logic through helpers so branches stay short.
3. **Replacement** in `stonecutter.gradle.kts` (`parameters { replacements { ... } }`), only when the same name, package or token changes across several files.
   - Write the 26.4 form in source and guard on the versions that still use the old one (`current.parsed < "<version that introduced the change>"`).
   - Match whole tokens or full import lines (`Gui` also matches `GuiGraphics`), and check the result in the jar: a loose match can silently corrupt an unrelated descriptor.
   - A replaced name also hits classes that kept it (`submitArmWithItem` was renamed in `ItemInHandRenderer` but not `ItemInHandLayer`), and only a launch shows the failure. Limit such a replacement to the files that need it with `include("**/mixin/<File>.java")`.
   - Regex pairs must be exact inverses. Delete a replacement once nothing in `src/` matches it.

### Condition syntax (Stonecutter 0.10)

```java
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} elif >=1.21 {
/*import ...;
*///?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}
```

- Conditions: `>=1.21.9`, `<26.1`, or `1.21.1` for one version. `{ … }` makes a closed scope; without braces a condition covers only the next non-empty line. Only the **last** branch of a chain may be brace-less (`//?} else`, then the line, with no closing `//?}`). Put the newest version's branch first.
- Leave a blank line between a brace-less condition's line and a `//` comment after it: switching versions back strips that comment's `//`.
- **Never add, move or remove the `/*` `*/` markers by hand.** To edit an inactive branch, switch to its version, edit it as live code, then reset. To add a condition, write every branch as live code, then run `./gradlew "Set active project to 26.4"`.
- IntelliJ's Optimize Imports and reformatting see only the active version. Run `./gradlew build` after them.
- Conditions work in Java, Kotlin, Json5, YAML, `.properties` and access wideners, not plain `.json`. Vary `fabric.mod.json` and lang files through `processResources` `expand(...)` placeholders. `scaleme.mixins.json` holds no placeholders: it lists every mixin with the active version's `JAVA_25` level, and `processResources` drops the version's dropped mixins and sets the level per version.

### Version-sensitive areas

- **Rendering**: 1.21.2+ draws entities from extracted render states; 1.20.1 and 1.21.1 draw from the entity. Those need different hooks, so affected mixins branch on `>=1.21.2`. Render states changed again in 1.21.9 (`AvatarRenderer`, `CameraRenderState`, submit-based rendering).
- **Keybinds**: `KeyMapping.Category` from 1.21.9.
- **Input**: 26.3 replaced GLFW with SDL. Use `InputConstants` for keys, mouse buttons and modifiers, never `org.lwjgl.glfw.GLFW`, and no arithmetic or range checks on key codes. Never compare mouse buttons with literals (left is 0 before 26.3, 1 from it): use `InputConstants.MOUSE_BUTTON_LEFT`/`RIGHT`.
- **First-person hands**: 26.3 split `ItemInHandRenderer` into `FirstPersonHandsAndItems` and its renderer, with a swing per hand; before, one swing is shared and its duration is read every tick. Swing types and spears exist from 1.21.11. Before 1.21.10 the swing's move is drawn apart from its turn, so it is scaled in its own hook.
- **Totem animation**: `GameRenderer` in GUI pixels on 1.20.1 and 1.21.1, `ScreenEffectRenderer` in perspective from 1.21.10, state in `LocalPlayer.itemActivation()` on 26.3.
- **NeoForge patches**: NeoForge rewrites some vanilla methods our hooks target, so check a hook against NeoForge's patched sources (`versions/<ver>-neoforge/build/moddev/artifacts/minecraft-patched-*-sources.jar`) too. Known: 26.1 calls its own `Camera.modifyFovBasedOnDeathOrFluid(FFZ)F`; the water overlay is drawn in NeoForge's `renderFluid`/`submitFluid`.
- **`ResourceLocation`**: public constructor on 1.20.1, factory methods from 1.21, renamed `Identifier` in 1.21.11.
- **Dependencies**: on Fabric declare mods with `modImplementation`, never `implementation` (obfuscated versions skip remapping and fail at launch). On NeoForge use `implementation`, plus `jarJar` for what ships inside the jar. Hypixel's packets come from hm-api on Fabric (only `>=1.21.9`, so Hypixel code needs a `>=1.21.9` branch) and from Hypixel's own `net.hypixel:mod-api` library on NeoForge (`NeoForgeHypixel`). UI Lib is only on `>=1.21.10` and is added to `fabric.mod.json`'s `depends` there; its API differs between 2.x, 19.x and 20+, so check screen code against each version's jar.

### Verifying APIs

Your training data may predate 26.x. Never rely on memory for Minecraft, Fabric or library class names, signatures or injection targets: check them with `javap` on the Loom Minecraft jar or the dependency jar in `~/.gradle/caches`, per version. For API changes, check the Stonecutter wiki's "Minecraft Changes" page first.

## Rules by area

Each area names its single decision point. Change rules there, never in a mixin or the menu. Details are in `docs/ARCHITECTURE.md`.

- **Sizes** (`EntityScales`, `NameTagScales`): model, name tag, held item and other-entity sizes. Read any size or Hypixel-limited setting (`npcScale()`, `mobScale`, `droppedItemScale()`, `labelTagScale()`, ...) through them, never from `ScaleMeConfig`, which isn't limited. Only `<1.21.2` branches may skip the limits, since those versions can't join Hypixel.
- **Gates** (`ScaleGates`): a new setting that changes a size must be added to its gate. A gate may be on when nothing changes, never off when something does.
- **Culling** (`CullingBoxes`): anything drawn outside the vanilla box must grow it.
- **Hiding** (`EntityScales.isHidden`).
- **Hands**: per-item hand settings come from `HandOverrides.forHand` (or `HandAnimations`/`HeldItemTransform`), never `ScaleMeConfig`. Swing rules: `SwingShape`, `SwingTiming`, `SwingRepeats`. Sword blocking: `SwordBlocking`. A new per-item hand field goes into both `ScaleMeConfig` and `HandSettings` under the same name.
- **Camera and overlays**: `ThirdPersonCamera`, `ScreenOverlays`.
- **Override lists** (`config/override/`): call the kind's `changed()` (`ItemOverrides`, `MobOverrides`, `PlayerOverrides`) after editing entries, order or the on/off switch. Field names of the override classes and `HandSettings` are the saved file format; renaming one loses players' data.
- **Share codes**: a new Scale field whose name says name tag must follow `SharePart.of`'s split (a Share scene checks it).
- **Render state values** (`>=1.21.2`): a new value is a `@Unique` field of `EntityRenderStateMixin` plus a getter and setter in `RenderExtrasHolder`. Store only plain values, and write them at every extraction that reads them later.
- **Per-entity state** goes into `EntityFacts`, not a new duck interface.
- **Menu preview**: anything the menu makes the game show goes through `MenuPreview`, and a new preview flag must also be reset in `MenuPreview.clear()`. Rules ask `MenuPreview` and hold no preview state of their own.
- **Config**: settings are `@Entry` fields of `ScaleMeConfig`, labelled by field name in `en_us.json`. Mixins read only plain on/off switches from it directly; everything else goes through a rule in `util/`.

## Mixins

- Mixins live in `mixin/`, are listed alphabetically in `scaleme.mixins.json`, and use the `scaleme$` prefix for handlers, helpers and constants (with `@Unique`). A mixin that needs a loader's API lives in that loader's `platform/<loader>/mixin/` with its own config (`scaleme.fabric.mixins.json`), since shared code never imports a loader.
- Keep them thin hooks: a rule that switches on a config value belongs in `util/`.
- Don't wrap a large vanilla call or method that runs every frame (`@WrapOperation`, `@WrapMethod`): profilers count everything inside it as ours. Inject before it and `shift = AFTER` it, passing state with `@Share`, or use `@WrapWithCondition` to skip it. Wrapping small calls is fine.
- `defaultRequire` is 1, so a missing target crashes at launch, and a passing build doesn't prove a target exists. Only a launch does.
- A mixin whose target exists only in some versions is listed in the `[mixins]` table of `stonecutter.properties.toml` with the versions that keep it, the one place saying which versions drop which mixin; both build scripts read it. Stonecutter comments a dropped file out (`/*!stonecutter-disabled`) and leaves it out of the build, and `processResources` removes it from `scaleme.mixins.json`. Don't wrap the file in a condition. To edit one dropped on 26.4, switch to a version that keeps it. Where 1.20.1 and 1.21.1 need different hooks, the file branches on `>=1.21.2`.
- **Optional hooks**: a hook for a cosmetic feature whose target other mods often rewrite (overlays, fire, totem, camera distance, crosshair, name tag style, hidden players' particles) and every hook that only serves the menu preview gets `require = 0` and `@CompatHook(...)`. Use a `compat/HookFeatures` constant named as a player would name the feature, or one of `MenuPreview`'s hook names. Wrap the feature's settings in `Page.Builder.needsHook`. Hooks for scaling, hiding the model and name tag, culling and the hands stay required.
- **MidnightLib hooks** live in `compat/midnightlib/` with their own non-required mixin config; mark their injectors `@CompatHook` too.

## Settings menu (`gui/`)

- Only `>=1.21.10`; older versions open MidnightLib's menu from `/scaleme`. Game-side behaviour never lives in `gui/`: it goes in `util/`, `preview/` or `config/`.
- Write 26.4's drawing names (`GuiGraphicsExtractor`, `extract*`, `graphics.text/centeredText/fakeItem/entity`, `Identifier`); replacements turn them into the older forms.
- A config field appears only once it is listed in `gui/settings/SettingsPages`. Name a slider so `Setting.unitKey` gives the right unit: `*Pitch/Yaw/Roll` and FOV/angle `°`, `*Distance` blocks, other ints %, float `*Scale`/`*Size` ×.
- Wording: labels say "Size", never "Scale"; floating armor stand text is "Floating Text". Use terms players know from similar mods, never copied text.
- Colours: gold (`ScaleMeStyle.ACCENT`) only marks a value changed from its default, change dots, active frames and an override's ON. Everything else is white or grey. Frames use the dark palette; controls keep vanilla sprites so resource packs apply.
- Buttons extend `ScaleMeButton`, sliders `SliderWidget`, rows are built with `RowParts`. Rows shared by all three override kinds go in `OverrideRows`; a kind's own class adds only what that kind has.
- Everything stays client-side: preview entities never enter the level, preview items never change the selected slot or the inventory. Switch preview modes in `tick()`, never mid-render.
- Check `SettingsList`'s copied scroll loop against each UI Lib version when one changes.

## Testing

`src/testmod` is a dev-only source set, held to the same rules as `main` (Java 17, inline conditions). It never goes into the mod jar, and the shipped mod has no test hooks: reach private state by reflection, as `TestZone` does.

- **New setting or feature**: add a scene to its group's class (`PlayerScenes`, `HandScenes`, ...). Each scene starts from defaults and sets only what it is about. `TestScenes` only orders the groups; shared helpers are in `SceneHelpers`.
- **Scripts**: a scene that needs the player or world to act gets `.script(...)` from `Steps`. Write each step's text as what you see, starting with the action. A script that places or mines blocks cleans up (`clearPlaced`, `repairFloor`).
- **Test entities** go in a station in `TestStations`. Fake player names must be unique. Other players and NPCs come from Carpet, which is Fabric-only: NeoForge test worlds build the stations without them, so player and NPC checks need a Fabric run.
- **Options**: `-Pgroup=<names>`, `-Pscene=<numbers or name parts>` (comma-separated; with both, a scene must match both), `-Psmoke` (unattended, reports `SMOKE PROBLEM`s and quits), `-Pwindow=<w>x<h>`, `-PlegacyConfig=<3.x scaleme.json>`.
- **Which scenes to run**: launches are slow, so always pass `-Pgroup=` or `-Pscene=` with the scenes covering the change, 26.4 first, other versions after approval.
  - A new mixin or changed injection target needs one `-Psmoke` launch per version; a small group is enough.
  - GUI, lang and scene-text changes need only `build`.
  - Run every group only before a release or after changes to shared state (the test world, `TestConfig`, widgets used on several pages).
  - Say which groups and versions were skipped.
- Hypixel zone scenes skip real packets, so limits still need a final run on Hypixel.
- **Profiling** (`TestProfile`, `profileReport`): a new phase goes in `TestProfile.phases()`, `TestProfile.phaseMarker` keeps its name, and changing a phase's settings or length makes it incomparable with older reports.

# Workflow

Investigate → plan → approval → implement → validate → document. Follow the `work-on-problem` skill; this section adds the project specifics.

- **Before approval**: if a requirement is unclear, ask. Stop after the plan and wait. No code before I approve.
- **After approval**: keep going while a step doesn't need my input, with status notes in the same message as the next action.
- **Stop and ask** when you can't continue without me, when the plan turns out wrong or would change existing behaviour, or before anything destructive (deleting files or data outside the plan, `git push`, history rewrites, writing outside this repository).
- Suggest parallel sub-agents only when an investigation splits into independent tasks and it clearly helps.
- For work with many steps, keep a checklist in `TASKS.md` and delete it once the task is documented.
- **Scope**: change only what the request needs. No unrelated formatting, refactoring or reorganising. Keep existing behaviour unless the request changes it; raise trade-offs in the plan.

## Validate

Run `./gradlew build` and report the real result. Most behaviour can only be checked in game: say what to test in the test instance, how, and the expected result, then wait for my report before documenting.

## Report

End every run with these headings, leaving out empty ones:

- **Needs from you**: decisions, approvals, in-game tests
- **Changed**: each file touched and what the change does, in plain language
- **Found**: findings, surprises, and anything you couldn't confirm (say where you looked)

## Document

After testing passes:

- Add a concise entry to `IMPLEMENTATION_LOG.md` (what, why, notable decisions; the file stays under 500 lines).
- Run `graphify update .`.
- For a bug fix or user-visible feature, add a short, non-technical line to `CHANGELOG.md`, only for changes since the last release.
- Update this file when a rule changes, and `docs/ARCHITECTURE.md` when how something works changes.

`IMPLEMENTATION_LOG.md`, `graphify-out/` and `.claude/` are gitignored.
