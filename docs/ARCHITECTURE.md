# Scale Me architecture

How each part of the mod works. `CLAUDE.md` holds the rules and points here; read the section for a feature before changing it.

## Loaders

- Fabric projects (`1.20.1` to `26.3`) build with `build.gradle.kts` (Loom), NeoForge projects (`26.x-neoforge`) with `neoforge.gradle.kts` (ModDevGradle). Both read `stonecutter.properties.toml`; a NeoForge project adds its Minecraft version as a property tag, so it shares that version's section. The `[mixins]` table there says which versions keep each version-specific mixin.
- Shared code reaches the loader only through `platform/Platform` (config folder, loaded mods, development) and plain methods the loader's entrypoint calls. `platform/fabric/ScaleMeFabric` and `platform/neoforge/ScaleMeNeoForge` wire each loader's events to them; each build disables the other loader's folder (`sc.files.disable`).
- Commands are one Brigadier tree built for `Object` (`ScaleMeCommands.build()`): they never read the source, so each loader registers the same tree, and output goes to chat through `Screens.chat`.
- A mixin that needs a loader's API lives in `platform/<loader>/mixin/` with its own config (`scaleme.fabric.mixins.json`, Fabric's `HudElementRootMixin`). The `[mixins]` table covers that folder too, and NeoForge builds leave the Fabric config out.
- On NeoForge MidnightLib registers the mods-list config button itself, and the jar bundles MidnightLib and Hypixel's `mod-api` library.

## Startup and config files

- `ScaleMe.init()` runs `ConfigFiles.prepare` and registers the MidnightLib config, nothing else. On Fabric it runs from the `main` entrypoint, and must stay there: Mod Menu 7.x on 1.20.1 reads config screens during its own client init, so registering from a `client` entrypoint loses the config button. On NeoForge it runs in the mod's constructor.
- `ScaleMeClient.init()` runs at client start; the loader's entrypoint registers the commands, the keys (`ScaleMeKeys.create()`), the Hypixel listeners and `ClassicMenuLink.afterInit`. Every client tick the loader calls `ScaleMeClient.onStartTick` (`HandOverrides.mainChanged()`) and `onEndTick` (`ScaleMeKeys.tick`). On disconnect `onDisconnect` resets the Alt + scroll zoom.
- `MinecraftMixin` refreshes `ScaleGates` once per frame at the start of `Minecraft.runTick`, and fills `LookedAt` each client tick with no screen open (`>=1.21.10`), clearing it when the level changes.
- Everything is kept in `config/scaleme/` (`ConfigFiles.file`). `ScaleMeConfig.getJsonFilePath` points MidnightLib at `settings.json` there. Neither MidnightLib nor `JsonListFile` creates folders, so `ConfigFiles.prepare` creates it on every launch.
- `ConfigFiles.prepare` also turns a 3.x `config/scaleme.json` (recognised by `playerScale`) into 4.0 names when no `settings.json` exists, keeps the old file as `settings-3.x.json` and sets the hidden `showUpdateNotice`. 3.x settings with no 4.0 counterpart are dropped; a bad value loses only that setting.
- On the first join `ScaleMeClient` shows one message: the update message, else the welcome (hidden `showWelcomeNotice`, on by default, so new installs and modpacks get it once). Showing either clears both. The test mod turns the welcome off.
- The open screen and the hidden HUD moved to `Gui` in 26.2, so they are read and set through `util/Screens`, which also sends chat and overlay lines and builds run-command links on every version.

## Commands and keys

- All commands are in `command/ScaleMeCommands`, the override lists in `command/OverrideCommands`.
  - `/scaleme` opens the live menu (`>=1.21.10`; MidnightLib's menu below), `/scaleme config` MidnightLib's menu, `/scaleme help` the list.
  - `/scaleme preset <id>` loads a ready-made hand preset; `preset save|load|delete <name>` handle the player's own.
  - `/scaleme share [parts] [name <text>]` copies a share code, `paste` (alias `import`) applies one from the clipboard, `undo` restores the last paste.
  - `/scaleme override <items|entities|players> list|toggle <name or number>|clear` edits the override lists on every version; `entities` and `players` also support `highlight <name> [on|off|#RRGGBB]` and `throughwalls <name> [on|off]`; clear asks to be run again within 10 seconds.
  - `/scaleme hidehypixelnotice` (`>=1.21.9`) backs the Hypixel chat link.
- `ScaleMeKeys` holds the optional keys (open the menu, toggle Custom Hand, toggle Hide Other Players), all unbound by default.

## Config

- `config/ScaleMeConfig` is a MidnightLib `MidnightConfig` subclass. Every setting is a `public static` field with `@Entry` in one of four categories (`scale`, `hand`, `view`, `other`). MidnightLib resolves labels by field name from `assets/scaleme/lang/en_us.json`.
- Fields shown only for one mode use `@Condition` (`splitNameTagScale` swaps the single `nameTagScale` for per-type sliders). Hand settings are greyed out while `customHandEnabled` is off (`@Condition(..., visibleButLocked = true)`).
- A row may also carry a hiding condition. MidnightLib on its own shows a row greyed if *any* of its conditions is `visibleButLocked`, so `MidnightConfigScreenMixin` makes only the failing conditions decide for Scale Me's rows (hidden if one of them hides).
- MidnightLib's menu reloads the config file when it opens, so unsaved test values don't show there.
- Mod Menu opens MidnightLib's menu. On `>=1.21.10` `gui/ClassicMenuLink` adds Open Live Menu to its footer's right corner, narrowing Cancel and Done only when they would reach it. It saves like Done (`ScaleMeConfig.saveMenuValues`) and is greyed outside a world.

## Sizes

### Scale rules and gates

- `EntityScales.modelScale`: own player → `ownerScale`; NPC → `npcScale`; other players → `othersScale`; a `Mob` → `mobScale`; anything else → `otherEntityScale`.
- `NameTagScales.nameTagScale` follows the same split, plus item, armor stand and other-entity scales. `configuredTagScale` and `configuredDistanceSize` give one `TagKind`'s slider, so other rules don't repeat the split.
- `ScaleGates` decides once per frame, from the settings alone, whether model sizes, other entities, name tags, held items or culling growth can change anything, so the per-entity rules in `EntityScales`, `NameTagScales` and `CullingBoxes` return at once when nothing is set. A gate may be on when nothing changes, never off when something does, so Hypixel limits are left out. It is also refreshed by `OverrideList.changed()`, `HandOverrides.mainChanged()` and `MenuPreview`'s setters.

### Inventory model

`InventoryModels` sizes the model an inventory screen shows (yours, or a mount's in its own screen) and draws your own name tag inside the preview box when `showOwnNameTag` includes the inventory (`OwnNameTag.INVENTORY` / `BOTH`). `InventoryScreenMixin` gives the model its vanilla scale back, suppresses the 3D world tag on the inventory model (`clearOwnNameTag` on `>=1.21.2`, `startDrawing`/`endDrawing` on `<1.21.2`), and changes the size (and `offsetY` on `>=1.21`) of the whole drawing instead. Without the inventory tag, the size is capped at what fits the box at standing height plus a small margin, about 1.12× in the survival inventory and 1.04× in the creative one (1.05× on 1.20.1); smaller sizes aren't limited. With the inventory tag on, `InventoryModels` reserves the tag's exact height at the top of the box, pushes the model down (`offsetY`) so it uses the full height below the tag, and draws a static 2D GUI tag (plus below-name score text when present) scissored to the box, respecting Name Tag Size (clamped), Background, Text Shadow, and Name Tags Follow Size, wrapping multi-word names onto 2 lines when needed and scaling down to fit the box width. Held items aren't part of the cap.

### NPCs and Hypixel

- `EntityScales.isNpc` treats a player whose UUID isn't version 4 as an NPC, because servers give fake players non-random UUIDs. In Hypixel minigames `isResizableNpc` narrows NPC sizing to version 2 UUIDs, so real players are never resized as NPCs.
- `HypixelLocation` turns Hypixel's location packets into a zone (`OFF_HYPIXEL`, `OPEN` for lobbies and SkyBlock, `MINIGAME`, `DUNGEON`). Unknown locations and server switches count as `MINIGAME`. The packets come from hm-api on Fabric (`FabricHypixel`) and from Hypixel's `mod-api` library on NeoForge (`NeoForgeHypixel`), which registers every `hypixel:*` channel as an optional raw-bytes payload and lets the library read the packets and send the event registration after Hypixel's hello.
- `EntityScales` applies the limits to the values it returns and never changes saved config (`npcScale()`, `droppedItemScale()`, `NameTagScales.labelTagScale()`, ...).
- `ThirdPersonCamera` limits the camera distance to vanilla's 4 blocks anywhere on Hypixel, not only in limited zones, and holds Alt + scroll's temporary zoom (`MouseHandlerMixin`; cleared when F5 reaches first person in `MinecraftMixin`, on disconnect and when the menu opens).
- `ScreenOverlays` limits the pumpkin and powder snow overlays (minigames only).
- From 1.21.9 `HypixelLocation` also keeps whether you are on SkyBlock and the island (the location's map), tied to the level it arrived in, so `skyblockArea()` is null on a new world until its location comes. If the location arrives up to 3 s before the world change, `tick()` moves it to the new level. Each island entered is added to `seenSkyblockAreas` by `SkyblockAreas.visited`, saved once no screen is open (so a menu's unconfirmed changes aren't saved with it).
- `HypixelParty` (`>=1.21.9`) holds your Hypixel party's members for My Party entries. It asks only while an enabled override has one: on each location, once a minute, and 1.5 s after a party notice in chat (lines with `": "` are someone typing and are skipped; at most once per 10 s). Each loader sends the request and feeds the answer and chat in (`FabricHypixel` through hm-api, `NeoForgeHypixel`); an answer that changes the members calls `PlayerOverrides.changed()`.
- Inactive `<1.21.2` branches skip the limits because those versions can't join Hypixel.

### Culling

`CullingBoxes.expandCullingBox` grows the box for scaled players and items, riders on resized mobs, armor stand labels, held items (`EntityScales.heldItemReach`) and enlarged name tags on named entities, so they don't vanish at the screen edge. Enlarged tags add both height and width. The text width is measured every 4 ticks and cached in the entity's `EntityFacts`, because this check runs every frame.

### Mobs and other entities

- `MobScales` picks a mob's scale: the enabled `MobOverride` whose entry matches most specifically (name > type, list order breaks ties), else its category slider (boss > neutral > hostile > passive). `EntityScales.mobScale` adds the Hypixel limit.
- Mob overrides are "entity overrides" in the menu: their entries match any entity, not only mobs. Name entries match the custom name and the floating labels `ArmorStandNameTags` found above the entity.
- Players and mobs are scaled in `LivingEntityRendererMixin`, from 1.21.2 where vanilla reads `getScale()` during extraction. Never multiply the state's `scale` afterwards: Lunar Client's fast entity state option reuses a state for several frames, so the size would add up. Before 1.21.2 players are scaled in `AvatarRendererMixin`. The Ender Dragon (own renderer) is scaled in `EnderDragonRendererMixin`. Armor stands are left to `ArmorStandNameTags`.
- Riders on a resized mob are drawn at the scaled seat (`EntityScales.seatOffset`, applied in `EntityRendererMixin` and to the camera in `CameraMixin`), and leads attach to the scaled body (`LeashRendererMixin`). Both only move the drawing, never the entity.
- `EntityScales.otherEntityScale` sizes everything that isn't living or a dropped item (arrows, boats, item frames): an entity override, else the Other Entities slider (display entities and fishing bobbers excluded), 1.0 in minigames and dungeons. It is applied before the renderer's whole draw call in `EntityRenderDispatcherMixin` and undone after it, pivoting on the entity's position rather than the render offset, and stored per render state as `otherScale`, apart from `modelScale`. Name tags undo it in `EntityRendererMixin`, so they keep their own size.

### Player overrides

- `PlayerScales` finds the first enabled `PlayerOverride` (list order only) with an entry matching: a My Party entry (`Entry.type == PARTY`, no text, `>=1.21.9`) matches members of `HypixelParty`; a name entry matches another player's or NPC's name exactly (ignoring case), its display name with rank or team text, or a floating label above an NPC; with regex on, a `find`. Never your own player.
- `PlayerOverrides.anyEnabled()` counts a My Party entry only while you are in a party, so the gates stay off elsewhere; `HypixelParty` therefore checks the entries itself to decide whether to ask.
- `EntityScales` uses its model and name tag size in place of the Other Players/NPC sliders, under the same Hypixel limits.
- `ArmorStandNameTags` records labels on the NPC under them (`Layout.npc`) and sizes an NPC's labels from that NPC.

### Per-entity cache (`EntityFacts`)

One `EntityFacts` per entity (`EntityFactsHolder`, `EntityMixin`, made the first time it is needed) holds the matched override (a `PlayerOverride` for players, a `MobOverride` for anything else, so `MobScales.overrideFor` never answers for a player), the labels found above it (expiring after 20 ticks), the tag width, the cached highlight line-of-sight result, the held-item override matches and a stand's label layout. Override matches and line-of-sight checks refresh every 4 ticks (staggered by entity id) or when the list's `revision()` changes.

### Highlighting

`EntityHighlights.outlineColor` outlines entities matched by an enabled entity or player override with `highlight` on (gated by `ScaleGates.highlights`), skipping your own player, invisible entities and menu previews. On Hypixel, player highlights and through-wall highlights are disabled and entity highlights are disabled in `MINIGAME` (allowed in `OPEN` and `DUNGEON` with line-of-sight). Line-of-sight uses a 2-point `ClipContext.Block.VISUAL`/`Fluid.NONE` raycast (water does not block it), cached per entity in `EntityFacts`. Applied via `state.outlineColor` in `EntityRendererMixin` (`>=1.21.2`) and `MinecraftMixin.shouldEntityAppearGlowing` + `EntityMixin.getTeamColor` (`<1.21.2`), preserving vanilla glow outlines. `ArmorStandNameTags.linkMobs()` stays active for highlighted name-matched mobs even at `1.0x` and in `DUNGEON`.

### Hiding

`EntityScales.isHidden` is applied in `EntityRenderDispatcherMixin.shouldRender`: a player or entity override's `OverrideVisibility` (`ALWAYS_SHOW` beats Hide Other Players), then Hide Other Players' mode for real players, which from 1.21.9 `SkyblockAreas.hidesPlayersHere()` can limit to chosen SkyBlock islands (off SkyBlock it never limits; on an unknown island nobody is hidden). Labels of a hidden NPC or mob are hidden through `ArmorStandNameTags.labelsHiddenOwner`. Not limited on Hypixel.

`HiddenParticles` drops particles of hidden players, set by Hidden Players' Particles: with Hide Theirs, those the client makes for the player (`LivingEntityMixin`: effect swirls in `tickEffects`, crumbs in `spawnItemParticles`; `EntityMixin` cancels `spawnSprintParticle` whole, since NeoForge lets the block spawn its own). With Hide Nearby Too, also server particles (`ClientPacketListenerMixin.handleParticleEvent`, after the thread check) inside a hidden player's box grown by 0.5, since the packet doesn't say whose they are. These hooks are optional (`HookFeatures.HIDDEN_PLAYER_PARTICLES`).

## Name tags

- **Scale** (`>=1.21.2`): tags are drawn from a render state with no entity available, so `EntityRendererMixin` resolves the scale during extraction, stores it on the render state (`nameTagScale`) and applies it around the name tag submit. Older versions' `renderNameTag` hook reads the entity directly.
- **Max distance** clears the tag at extraction (`EntityRendererMixin`, and the score line in `AvatarRendererMixin` before 26.1).
- **Style** (Background, Text Shadow, Through Walls) is decided in `NameTagStyle` and applied where each version draws tags: `SubmitNodeCollectionMixin` (`>=26.2`), `NameTagFeatureRendererMixin` (`>=1.21.10 <26.3`), `NameTagStorageMixin` (background, `>=1.21.10 <26.2`) and `EntityRendererMixin`'s `renderNameTag` (`<1.21.2`). With Through Walls off, the faint see-through copy is drawn like the sneaking tag. All are optional hooks.
- **Armor stand labels**: servers use stacked invisible stands as floating NPC labels. `ArmorStandNameTags.resolve` finds the NPC (or, failing that, the mob) under a stand and the stack below it, counting the NPC's own tag as the stack's bottom when it is visible, and returns a `Layout` with the tag scale and vertical offset, or null when nothing changes. Searches refresh every 4 ticks per stand and are stored in the stand's `EntityFacts`. `ArmorStandNameTags.cullLayout` feeds the culling box and resolves the layout during the culling check, because render extraction only runs after a stand passes culling.

## Dropped items

`DroppedItemPhysics` holds the spin, bob and lie-flat rules, working from the model's bounding box; `itemTop` gives the item's height for its name tag and the menu lineup. 1.21.2 and newer read on-ground and the item's fixed direction from the render state (`onGround`, `restAngle`), because the menu lineup rewrites `bobOffset`. 1.20.1 and 1.21.1 build the box from the item's ground transform (`groundBounds`).

## Render state values (`>=1.21.2`)

Everything Scale Me stores on a render state is a `@Unique` field of `EntityRenderStateMixin`, read and written through `RenderExtrasHolder.of(state).scaleme$…()`. The game builds new render states every frame, so they hold only plain values, written at every extraction that later reads them.

## Hands

### Item overrides

- An `ItemOverride` is a complete `HandSettings` for the items its entries match (`GROUP`, `ITEM` or `NAME`, with an optional regex). `HandOverrides.forHand` picks the enabled override whose entry matches most specifically (name > item > group, list order breaks ties), else the main settings from `ScaleMeConfig`. Custom Hand itself, hand FOV, sway, bobbing and the empty hand stay global.
- Matches are cached per stack, for the game and the menu alike, and refreshed when `ItemOverrides.revision()` changes or after a second.
- While an arm is drawn the match follows the drawn stack (`HandAnimations.startDrawing`, which also applies the equip dip, and `HandOverrides.stopDrawing`, once both arms are done, both hooked in `FirstPersonHandsAndItemsRendererMixin`), so it lags the held one during the equip animation.
- `HandSettings` repeats `ScaleMeConfig`'s per-item hand fields under the same names and copies them by name; a field `ScaleMeConfig` lacks stops the game at launch.

### Third-person held items

- `EntityScales.heldItemScale`: a player or mob override's `heldItemScale` wins, then the item override for that stack, then the main settings (`heldItemSize`, or the per-holder sizes with `splitHeldItemSize`), under the same Hypixel limits as model scale. Your own is never limited, armor stands stay 1.0, and nothing applies while Custom Hand is off. The six fields live in `HandSettings` too.
- The item override match is cached per holder and hand (`HandOverrides.heldOverride`, in the holder's `EntityFacts`), and the main values are read from the config, since this runs for every visible holder each frame.
- From 1.21.2 the size is decided at extraction and stored per arm (`rightHeldItemScale`, `leftHeldItemScale`, written by `ArmedEntityRenderStateMixin`), then applied at the grip in `ItemInHandLayerMixin` and, for a spyglass at the eye, `PlayerItemInHandLayerMixin`. Older versions read the entity there. First person never uses any of this.

### Sword blocking

`SwordBlocking` decides 1.8's visual block pose, own player only, nothing sent to the server. It shows while right-click is held and the last right-click reached `MultiPlayerGameMode.useItem` for the main hand (`MinecraftMixin`), not while really using an item, with Custom Hand and `swordBlocking` on, for items whose `HandSettings.blockPose` allows it (Auto: the swords tag, plus on Hypixel a SkyBlock `SWORD`/`LONGSWORD` type line in the lore; Vanilla Swords: the swords tag only).
- First person is a fixed insert before the item's own display, because modern first-person displays are 1.8's arm and display chain combined. It replaces Custom Hand's item position and rotation but keeps its size, and hides the swing and the cooldown dip unless `swingWhileBlocking`.
- Third person sets 1.8's arm angles in `HumanoidModelMixin` (the arm pose methods are matched by name, since their arguments differ by version), from 1.21.2 read from the `swordBlocking` render state value written in `AvatarRendererMixin`.

### Hand presets (`preset/`)

A `HandPreset` is either a ready-made `HandPresets` or the player's own `UserHandPreset` (saved at once to `config/scaleme/hand-presets.json` by `UserHandPresets`, names unique ignoring case). Loading one overwrites everything and stays linked to nothing: into the main settings (hand view included), or on an override's page only that override's `HandSettings`. Presets read from a share code are repaired and clamped to their `@Entry` ranges (`HandSettings.repair`) and never overwrite an own preset (`addShared` renames).

## Override lists (`config/override/`)

- `OverrideList` is shared by all three kinds: list edits (including `add`), repair, saving, snapshots and restore. `OverrideLists.ALL` holds the three lists for code that treats them alike (saving, commands, Cancel, share codes); `SettingsSnapshot` matches snapshots to lists by their position in it.
- `OverrideList.Listed` is the base class with each override's `name`, `enabled` and `entries`. Entries are built from game objects on the entry classes (`ItemOverride.Entry.of`, `MobOverride.Entry.of`); entry text and regex go through `OverrideEntry`.
- Files: `item-overrides.json`, `mob-overrides.json`, `player-overrides.json` in `config/scaleme/`, written with Gson, so the override classes' and `HandSettings`' field names are the file format. `JsonListFile` reads and writes them (and the preset file) and keeps an unreadable one as `.broken`. `OverrideList` drops entries whose type Gson couldn't read, for files and share codes alike.

## Share codes

- One code holds any mix of `SharePart`s: the four tabs, the three override lists and My Presets. `ShareCode` makes `ScaleMe[Size,Hand]:` + base64 of gzipped `{version, name, parts}`; the label is for people, the parts are read from the JSON.
- Tab parts are built from MidnightLib categories, not `SettingsPages`, so commands work below 1.21.10: Hand, View, and Scale split into Size and Name Tags by field name (`SharePart.of`). Other is never shared. A Share scene checks the split against the tabs.
- A tab part holds only non-default values, and pasting it sets the rest of the tab to defaults. Reading skips unknown fields and clamps sliders, so codes from other versions paste.
- `ShareCode.apply` pastes one part, recording what it replaces in a `PasteBackup`. Overrides append (`OverrideList.addAll`, which drops item, group and type entries another override owns), presets use `addShared`, and a Hand part is also added as a preset under the code's name. The last kept paste is the one backup, `config/scaleme/before-paste.json`; restoring a list puts the whole list back.
- In the menu `ShareChoice` holds the Share page: a paste applies at once, Done saves the kept backup, and Cancel deletes the presets pasted in that menu (the snapshot restores the rest).

## Menu preview (`preview/`)

Every version compiles it; it does nothing below 1.21.10. `MenuPreview` holds everything the menu makes the game show beyond its rules:
- set sizes for preview entities (`show`, read by `MobScales`, `PlayerScales` and `EntityScales.heldItemScale`);
- the stand-in for you (`setOwnerStandIn`, which `EntityScales.isOwner` counts);
- the edited item override (`edited()`; `editedFor(holder)` applies it only to your own player and entities not in the level);
- the block pose (`setBlockPose`, which tests also use), and the faked overlay with the totem replay (`setOverlay`).

Rules ask it first and hold no preview state of their own. The menu calls `clearEntities()` on every rebuild and `clear()` on close, which also clears `PreviewViewport` (fits the 3D view and HUD into the preview area and hides the vignette) and hides `PreviewHeldItem` (the Hand tab's preview items, which never change the selected slot or the inventory).

## Settings menu (`gui/`, `>=1.21.10`)

### Structure
- `ScaleMeScreen` is the screen; `ScaleMeState` the session (page, open list or override, share page, scroll, panel side, held item view). Tabs are Size, Name Tags, Hand and View, in that order (scenes open them by index).
- `gui/settings/SettingsPages` lists every row. Range, label and default come from the field's `@Entry`; the unit comes from its name and type (`Setting.unitKey`: `°` for Pitch/Yaw/Roll, Hand FOV and Swing Angle, blocks for `*Distance`, % for other ints, × for float `*Scale`/`*Size`, none for positions).
- Rows are built with `gui/component/RowParts`. `SettingsList` copies UI Lib's scroll loop so rows out of view aren't drawn. Buttons extend `gui/component/ScaleMeButton`, which bridges 1.21.10's single `renderWidget`; sliders extend `AbstractSliderButton` through `SliderWidget`.
- Settings are written live and Cancel restores them through `SettingsSnapshot` (asking first when it sees changes), overrides included, by replacing each list with new objects. A tab with changes gets a dot, a link row too, and Done shows `SettingsSnapshot.changeCount()`.
- Everything stays client-side: preview entities are never added to the level and swings are local.
- A click that rebuilds the menu leaves focus on the old list, so a name box is focused again after the click (`ScaleMeScreen.focusNameBox`). Anything a page has open is closed through `ScaleMeState.leavePage()`.
- Reset Page shows only its ↺ icon when its text would leave Done too narrow.

### Override pages
- Each list opens from a link row (`SettingRow.OverrideLink`) on its tab (player and entity overrides on Size, item overrides on Hand) and replaces that tab's rows while `ScaleMeState.openList` is set. `Page.links` says which tab holds a kind, ◀ goes back one level, and `pageScroll` restores the tab's scroll.
- The rows all three kinds share (list, name row, entry rows, pickers, copy and delete) are built by `gui/component/overrides/OverrideRows` from an `OverrideKind` (list, lang key prefix, entry icon and text). A kind's own class adds only what that kind has: `OverridePageRows` (items), `MobOverrideRows`, `PlayerOverrideRows`. Shared rows take the kind's lang prefix for texts the kinds word differently and `Rows.KEY` for the rest. `OverrideRows.place` gives greyed widgets the Custom Hand tooltip only when the kind itself is greyed, which only item overrides are.
- The player and entity lists preview the lineup (`ScaleMeScreen.mode()`) and are never greyed out. Their previews show the open override's sizes, held item size included, even while it is off (`MenuPreview.show`), hold a sword and shield, and mark a hiding override "Hidden in game".
- Opening an item override shows its page in the Hand tab (`ScaleMeState.openOverride`). It reuses the Hand tab's rows (`SettingsPages.overridePage()`), which edit the open override because `Setting` writes to `MenuPreview.edited()` when it is set; both hands then show that override whatever they hold.
- + Looked At reads `util/LookedAt`.

### Presets and Share
- The preset dropdown's state lives in `PresetChoice`, including the Save as Preset row's mode. `PresetChoice.matching()` names the preset the edited settings equal (the main settings also need the preset's hand view), which the field shows in place of Choose….
- The SkyBlock island list (`IslandDropdownComponent`, `SettingRow.AreaToggles`) reuses the preset dropdown's field, lines and tray; its open state is `ScaleMeState.islandsOpen`, closed by `leavePage()`. It offers `SkyblockAreas.offered()`: islands seen, then chosen ones not seen (from a share code), without blank names. The Only on Chosen Islands switch and the list show only on SkyBlock with Hide Other Players not Off.
- The footer's Share button replaces the tab's rows with the Share page (`ScaleMeState.share`, `gui/component/share/ShareRows`) until a tab, ◀ or Share is pressed. Hovering a part shows its tab, switched in `tick()`.

### Preview area
- A lineup tab lists its groups (`Page.lineupGroups`; Other, the boat, minecart and arrow, is on Size only). Dropped items bob only while Bob Dropped Items (`PreviewTarget.ITEM_BOBBING`) is hovered.
- The Hand preview has a First Person / Third Person toggle (`ScaleMeState.heldItemView`, shown as `PreviewMode.HELD_ITEMS`, which no page declares). Third person is `LineupSlot.heldItems`: a stand-in for you (`MenuPreview.setOwnerStandIn`, set on each build) and three other holders hold the preview items. Hovering a third-person row switches to it and a hand row back, applied in `tick()`, never mid-render.
- On the View tab, hovering a row shows what it affects (`ScaleMeScreen.showViewPreview`): its `PreviewTarget` picks the camera, switched only when the mouse enters a row, and from 26.1 an overlay faked through `MenuPreview.setOverlay`.
- When a hook the preview needs is off (`OptionalHooks.isOff` on `MenuPreview`'s hook names), a ⚠ in the preview's bottom corner explains that the preview may differ from the game.

## Optional hooks

`compat/OptionalHooks` is the mixin config plugin. It registers a Mixin extension, because MixinExtras injects late, and checks each target class after every extension is done with it: a `@CompatHook` handler the class never calls turns its feature off (`OptionalHooks.isOff`) and is logged (an error naming the hook in development, a plain warning otherwise). `compat/HookFeatures` holds the feature names, shared by the hooks and `Page.Builder.needsHook`, which adds a ⚠ note to the feature's settings while it is off.

## Mixins per version

- `ArmedEntityRenderStateMixin`, `ArmorStandRendererMixin`, `EntityRenderStateMixin`: `>=1.21.2` only.
- `CameraMixin`: every version. The third-person camera is placed in `alignWithEntity` from 26.1 and in `setup` before; its hand FOV hook is `>=26.1` only, and older versions set the hand FOV in `GameRendererMixin`. NeoForge 26.1 calls its own `modifyFovBasedOnDeathOrFluid(FFZ)F` there.
- `ScreenEffectRendererMixin`: on NeoForge the water overlay is drawn in NeoForge's `renderFluid` (26.1) or `submitFluid` (26.2), so the underwater opacity hook targets those, and also affects modded fluid overlays drawn there.
- Preview viewport: `ProjectionMixin` `>=26.1`; `CachedPerspectiveProjectionMatrixBufferMixin` (the hands before 26.1) `>=1.21.10 <26.1`; `GuiGraphicsExtractorMixin`, `WindowMixin` `>=1.21.10` (targeting `GuiGraphics` below 26.1 through the replacement); `PreviewHudPlacementMixin` `>=1.21.10` (moves the HUD into the preview area, before and after the game's call to it); `PreviewHudMixin` `>=1.21.10` (the previewed items and the faked overlay; `HudMixin` keeps the game's own HUD hooks). The preview draws only vanilla HUD parts, without chat or mods' HUD elements: on Fabric `HudElementRootMixin` (`>=1.21.10`, Fabric only) lets Fabric API's root layer draw only the listed vanilla element ids while the preview is up; on NeoForge `PreviewHudMixin` cancels the HUD and calls the vanilla layers itself in NeoForge's order (`Hud.registerVanillaLayers`). Lineup and held-item previews blur the world behind them (`SettingsPanelComponent`).
- `FirstPersonHandsAndItemsMixin`, `FirstPersonHandsAndItemsRendererMixin`: target 26.3's `FirstPersonHandsAndItems` classes, and `ItemInHandRenderer` on older versions through a `>=26.3` branch on `@Mixin`.
- `HumanoidModelMixin`: every version; injects into `poseRightArm`/`poseLeftArm` by name and reads the entity (`<1.21.2`) or the render state (`>=1.21.2`).
- `InventoryScreenMixin`: every version; targets `InventoryScreen`, and `EntityPortraitWidget` from 26.4. Its `extractRenderState` hook needs the full signature, since from 26.1 the screen's own drawing method has the same name.
- `ItemActivationMixin`: 26.3 only (the totem's state moved to `LocalPlayer.itemActivation()`).
- Name tag style: see Name tags.

## Test instance

- `runTestWorld` opens `runs/test/<Minecraft version>` (26.1 is `26.1.2`; NeoForge uses `runs/test/<project>`, such as `26.3-neoforge`), creates or opens the world, builds the stations and shows the first scene. The `TestPanel` in the top-left corner shows the scene's number, group, name, what to look for and its script's current step.
- Keys: right/left change scene, up/down change group, Home rebuilds, P switches the script between auto and manual, Y and N mark the scene passed or failed (N opens chat with `/scenetest fail ` for a note), H hides the panel. Verdicts go to `runs/test/<version>/results.md` (`TestResults`), one section per launch.
- Scripts are built from `Steps`: clicks, holds, walking, turning and looking, hotbar slots (`.hotbar(...)`), F5, Alt + scroll, riding, moving an entity, server commands with `{me}` for you. In auto mode the test mod presses the real key bindings, so the game's own code paths run; in manual mode each step waits until its check sees you do it. `holdUse` can take a check that a smoke run reports while the key is held.
- Stations (`TestStations`): `dx` is positive to the viewer's right. A real account name makes an other player, a name with no account an NPC; `labelledNpc` hides the NPC's own tag, as Hypixel does. These come from Carpet's `/player`, which is Fabric-only: on NeoForge `StationBuilder` leaves them out (logged once) and the rest of each station still shows.
- The test mod is split like the mod: `ScaleMeTestMod` holds the shared entry methods, `testmod/platform/fabric/TestModFabric` and `testmod/platform/neoforge/TestModNeoForge` wire the events (NeoForge mod id `scaleme_testmod`).
- Hypixel zone scenes and `/scaleme testzone <zone>` exist on `>=1.21.9` only and skip real packets.
- `-Psmoke` walks every scene unattended, checks player UUIDs and (`>=1.21.2`) that the values on each render state are the ones `EntityScales` decides, logs the decided scales, saves `runs/test/<version>/screenshots/scene-NN.png` and quits. A scripted scene stays until its script has played once. Failed checks go through `TestSmoke.problem` (`SMOKE PROBLEM`, counted in the final `SMOKE DONE ... problems=N`), as do skipped optional hooks and zero checked hooks. Keys pressed in its window change the scene order, so check the panel in each screenshot.

## Profiling

`Profile World (:<version>)` runs the test world on a fixed route (`TestProfile`): it stands at a crowd of mobs built only for this run, holds each phase's settings for a fixed time, then quits. Run it from IntelliJ with **Profile with IntelliJ Profiler**, then `./gradlew :<version>:profileReport`. The report (`ProfileReport`) reads the newest `Profile_World___<version>__*.jfr` in `~/IdeaSnapshots` (or `-Psnapshot=<file>`), prints each phase's share of render-thread samples that is Scale Me's own, its allocation and the FPS next to the previous report's, and saves it in `runs/test/<Minecraft version>/profiles/`. A sample counts as Scale Me's when a Scale Me frame is on the stack with no wrapped vanilla call below it; shares under about 0.5% are a handful of samples. `./gradlew :<version>:runProfileWorld` runs the route without a profiler and only gives the FPS in `profiles/phases.tsv`.
