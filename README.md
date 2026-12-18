<div align="center" style="text-align: center">

[![Available on Modrinth](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/modrinth_vector.svg)](https://modrinth.com/mod/scaleme) [![Chat with us on Discord](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/social/discord-plural_vector.svg)](https://discord.gg/FCPP2WPZ3U) [![Supported on Fabric](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/fabric_vector.svg)](https://modrinth.com/mod/scaleme/versions?l=fabric) [![Available for NeoForge](https://raw.githubusercontent.com/cassiancc/Cassians-Badges/refs/heads/main/cozy/NeoForge.svg)](https://modrinth.com/mod/scaleme/versions?l=neoforge)

[![Modrinth Downloads](https://img.shields.io/modrinth/dt/pEGu9f0K?color=00AF5C&label=downloads&logo=modrinth&style=flat-square)](https://modrinth.com/mod/scaleme) [![Join Fluxer](https://img.shields.io/badge/Join-Fluxer-5865F2?style=flat-square)](https://fluxer.gg/3jJy9cp6)

# Scale Me

**Resize players, mobs, and items, and customize your hand (viewmodel), animations, name tags, camera, and overlays. All client side from a live preview menu.**

</div>

<div align="center" style="text-align: center">

<img src="https://raw.githubusercontent.com/KdGaming0/ScaleMe/master/docs/images/hero.webp" alt="Opening /scaleme and adjusting Size, Name Tags, Hand, and View settings while the live preview updates instantly" width="900">

</div>

## Features

- **[Settings Menu](#settings-menu):** Live preview menu to see your changes instantly.
- **[Size](#size):** Make yourself, other players, mobs, and entities bigger or smaller.
- **[Name Tags](#name-tags):** Resize them, restyle them, and keep them readable from far away.
- **[Custom Hand](#custom-hand):** Item position, size, and rotation, plus swing speed, equip animation, sway, and bobbing options.
- **[Hand Presets](#hand-presets):** One-click setups to load your favorite hand configurations. Comes with premade ones, and you can create and save your own.
- **[1.8 Sword Blocking](#18-sword-blocking):** Option to bring back sword blocking for all swords or all items if you want that.
- **[Camera and View](#camera-and-view):** Camera distance, player hider, low fire, and see-through overlays.
- **[Dropped Items](#dropped-items):** Size, spin, bobbing, and item physics.
- **[Overrides](#overrides):** Create different sizes, visibility, or colored highlights for specific players, mobs, entities, or items.
- **[Sharing](#sharing):** Send your setup to a friend with a share code.

Scale Me is **client-side** only. It doesn't change your actual size, and other players don't see your changes. It's all on your screen.

### Settings Menu

Scale Me 4.0 comes with a new **live preview** settings menu, so you see every change instantly without leaving the menu. The preview follows whatever option you're currently editing. Size options show your player, mobs, and items with reference lines, so you can judge how big or small things will look. Hand options show your real first-person view, where you can hold different items and swing your hand to fine-tune the animations. Camera options switch the preview to first person, back view, or front view, and overlay options show the overlay right in the preview, so you don't have to set yourself on fire to check the fire overlay.

The live menu needs Minecraft 1.21.10+ and you need to be in a world. On 1.20.1 and 1.21.1 you get the [classic menu](#older-versions-1201-and-1211) instead.

### Size

<img src="https://raw.githubusercontent.com/KdGaming0/ScaleMe/master/docs/images/size.webp" alt="A tiny player standing next to a normal-size player, a giant zombie and a small cow" width="450" align="right" style="float: right; margin-left: 16px">

Scale the size of various entities in the game. Different entity types get their own slider. Want to be tiny while everyone else stays normal? Go for it.

- **Players:** Yourself, other players, and NPCs. Each with their own size slider.
- **Mobs:** Hostile, neutral, passive, and bosses get their own size slider also.
- **Other Entities:** Arrows, boats, minecarts, item frames, XP orbs, plus everything else.

If that's not enough and you want one specific player or mob to be a different size, just make an [Override](#overrides) for them. Each player, mob, or item can have its own size, name tag size, and held item size.

<br clear="right">

### Name Tags

<img src="https://raw.githubusercontent.com/KdGaming0/ScaleMe/master/docs/images/name-tags.webp" alt="Name tags kept readable at a distance and floating just above resized players" width="450" align="right" style="float: right; margin-left: 16px">

- **Name Tag Size:** Scale all name tags to 0.1–5×, or turn on **Separate Size per Name Tag Type** so each name tag holder gets its own size slider.
- **Name Tags Follow Size:** Keeps name tags right above resized players, mobs, and items, instead of floating in midair or sinking into someone's head when you scale them up.
- **Show Your Own Name Tag:** See your own name in third person.
- **Style:** Make the background darker, lighter, or remove it. Add a text shadow like chat. Choose if name tags show through walls.
- **Max Distance:** Hide name tags past a set number of blocks.
- **Keep Readable at Distance:** Name tags normally shrink the further away they are. This stops that, for all tags or separately per name tag type.

<br clear="right">

### Custom Hand

<img src="https://raw.githubusercontent.com/KdGaming0/ScaleMe/master/docs/images/custom-hand.webp" alt="Switching between hand presets and swinging a sword with a custom hand position" width="450" align="right" style="float: right; margin-left: 16px">

Change how your first-person hand and items look and move.

**Position and Size**

- **Main Hand and Off-Hand:** Each gets its own size, position (left/right, up/down, forward/back), and rotation (pitch, yaw, roll). The off-hand can mirror the main hand or have its own values.
- **Empty Hand:** Move and resize your arm when you're not holding anything, or hide it with **Hide Empty Hand**.
- **Keep Position While Using Items:** Eating, drinking, bows, and shields keep your custom position instead of snapping back to vanilla.
- **Hide Off-Hand Item:** Hides your off-hand item. It still shows when you use it, like blocking with a shield.
- **Hand FOV:** A separate FOV just for your hand. Lower makes it bigger and flatter, higher makes it smaller and more stretched.
- **Hand Sway:** How much the hand lags behind when you turn.
- **Hand Bobbing:** Turn off hand bobbing but keep Minecraft's View Bobbing.

**Animations**

The main hand and off-hand get their own animation settings. The off-hand can mirror the main hand or have its own values.

- **Equip Animation:** How far the hand dips when you switch items. You can also turn off the dip after attacking and after using an item, like throwing a pearl.
- **Swing Style** (1.21.11+): Swing, Stab, None, or whatever the item normally does.
- **Swing Speed:** Faster or slower swings, and choose if Haste and Mining Fatigue affect the swing speed. Only visual. Your attack speed doesn't change.
- **Swing Strength and Movement:** Change how far the item turns and moves when you swing it. The **Swing Follows Size** option makes small items swing a shorter distance in proportion to their size, and large items swing a longer distance.
- **Advanced Swing:** With this on you can set every direction of the swing yourself.
- **Repeated Swings:** What happens when you click mid-swing:
  - **Restart:** Starts over (vanilla).
  - **Finish First:** Finishes the swing before starting the next.
  - **Hold at Bottom:** Holding attack keeps the item at the bottom of the swing.

**Third-Person Held Items**

Change how big held items look in third person. One size for everyone, or turn on **Separate Held Item Sizes** to set yours, other players', NPCs', and mobs' separately.

**Per-Item Settings**

Using [Item Overrides](#overrides) you can also give specific items their own hand settings, with their own size, held item size, and animation settings.

<br clear="right">

### Hand Presets

Hand presets are premade setups you can load with one click. Loading a preset replaces your current hand settings. Changed your mind? Pick **Your Settings** to get yours back, as long as you haven't pressed **Done** yet.

Presets to choose from:
- **Small:** Smaller item, covers less of the screen, slower and smaller swing.
- **Tiny:** Same as Small, just even smaller.
- **Legacy:** Recreates the 1.7 look. Items are held a bit smaller, higher, and closer, and don't dip after attacking.
- **Steady:** No dipping, no sway, no bobbing. Swing stays.

Made a setup you like? Use **Save as Preset** and share it with a [share code](#sharing). If you think it should be one of the built-in presets, share it on the [Discord](#support--community) and I might add it in a future update.

### 1.8 Sword Blocking

<img src="https://raw.githubusercontent.com/KdGaming0/ScaleMe/master/docs/images/sword-blocking.webp" alt="Holding right-click with a sword shows the 1.8 block pose in first person" width="450" align="right" style="float: right; margin-left: 16px">

Hold right-click with a sword to get the 1.8 block pose, in first and third person. It's just visual: it doesn't block damage, and other players can't see it.

- **Swing While Blocking:** Click while blocking to swing on top of the block pose.
- **Block Pose:** Which items use it. By default that's swords, and on Hypixel SkyBlock, anything whose lore says it's a sword. [Item Overrides](#overrides) can turn it on or off for any item.

<br clear="right">

### Camera and View

**Camera**

- **Third-Person Camera Distance:** How far the camera sits behind you.
- **Alt + Scroll:** In third person, hold <kbd>Alt</kbd> and scroll to zoom the camera in and out. Resets when you go back to first person.
- **Camera Views:** Skip the front or back view when pressing <kbd>F5</kbd>.
- **Crosshair in Third Person:** Keep the crosshair in the back view, front view, or both.

**Hide Other Players**

- Hide everyone, or only players close to you. You can keep your friends visible with the **Always Show** option in [Player Overrides](#overrides).
- **Only on Chosen Islands** (Hypixel SkyBlock, 1.21.10+): Hide other players only on the SkyBlock islands you pick. Islands appear in the list once you've visited them.
- **Hidden Players' Particles:** Hide the potion swirls, sprint dust, and eating crumbs of hidden players, and optionally nearby particles the server spawns where they stand.

**Screen Overlays**

Change the opacity of different overlays:

- **Carved pumpkin**, **powder snow**, **nether portal**, **underwater**, and the **spyglass scope**.
- **Fire:** Change the opacity and the height of the fire overlay.

**Totem of Undying**

Change the size, duration, and height of the totem pop.

### Dropped Items

- **Dropped Item Size:** Bigger or smaller items on the ground.
- **Spin Dropped Items:** Turn off the spin or change the speed.
- **Bob Dropped Items:** Turn off the floating up and down.
- **Item Physics (Lie Flat):** Items lie flat on the ground once they land.

### Overrides

<img src="https://raw.githubusercontent.com/KdGaming0/ScaleMe/master/docs/images/overrides.webp" alt="A player override making one friend bigger while everyone else stays normal size" width="450" align="right" style="float: right; margin-left: 16px">

With overrides, you can give specific players, mobs, or items their own settings. Each override type controls different things.

- **Player Overrides:** Controls size, name tag size, and held item size for specific players and NPCs, with options to hide them, make them **Always Show** (so they stay visible with [Hide Other Players](#camera-and-view) on), or **Highlight** them with a custom outline color and optional **Through Walls** toggle (off Hypixel). NPCs can be matched by name or by the floating text above them. On Hypixel (1.21.10+), a **My Party** entry matches everyone in your party and updates as players join or leave.
- **Entity Overrides:** Controls size and held item size for specific mobs and entities, with options to hide them or **Highlight** them with a custom outline color (and an optional **Through Walls** toggle off Hypixel). You can add them by type (like all zombies) or by name. Names also match the floating text above mobs, handy on servers that use armor stand name tags for mob or NPC names.
- **Item Overrides:** Gives you control over items. Each item type can have its own [hand settings](#custom-hand) and held item size. You can add the item you're holding, a whole group (swords, axes, bows, and more), or items by name.

Every override type can also match by name. Names ignore capital letters and colors, but you can turn on regex for more control.

You can turn each override on and off, and copy one as a share code to send to a friend.

<br clear="right">

### Sharing

Friends asking how you got your game to look like that? Just click **Share** and tick what you want to send: size settings, hand settings, overrides, or everything at once. Then click **Copy Code** and send it to them (or keep it as a backup).

Got a code? Click **Share**, then **Paste Code**. You see what's in it before anything is kept, and you can untick what you don't want. Pasted overrides and presets get added to yours, so nothing gets lost. If you regret it, **Undo Last Paste** puts everything back.

### Hypixel

Some settings are limited on Hypixel (1.21.10+) so they can't give anyone an unfair advantage:

- **Everywhere on Hypixel:** The third-person camera can't go past 4 blocks (vanilla). Player highlights and **Through Walls** highlights are turned off — entity highlights only show when you have line of sight (water doesn't block it).
- **In minigames and Dungeons:** Other players, mobs, other entities, dropped items, and items other players and mobs hold stay normal size. In Dungeons, you can still make other players smaller, but not bigger, NPCs stay normal, and entity highlights stay available with line of sight.
- **In minigames:** The pumpkin and powder snow overlays stay fully visible, and entity highlights are turned off.

Your settings don't change. They come back as soon as you leave. The first time a limit kicks in, you get a chat message. Click **[Don't show again]** if you don't want to see it again.

## Keybinds and Commands

| Action                                     | Key / Command                                                             |
| ------------------------------------------ | ------------------------------------------------------------------------- |
| Open the settings menu                     | `/scaleme`                                                                |
| Open the classic settings menu             | `/scaleme config`                                                         |
| Open the settings menu (key)               | Unbound by default (set in Controls)                                      |
| Turn Custom Hand on or off                 | Unbound by default (set in Controls)                                      |
| Turn Hide Other Players on or off          | Unbound by default (set in Controls)                                      |
| Zoom the camera in third person            | <kbd>Alt</kbd> + scroll                                                   |
| Load a hand preset                         | `/scaleme preset <name>`                                                  |
| Save, load, or delete your own preset      | `/scaleme preset save\|load\|delete <name>`                               |
| Copy your settings as a share code         | `/scaleme share`                                                          |
| Paste a share code from your clipboard     | `/scaleme paste`                                                          |
| Undo the last paste                        | `/scaleme undo`                                                           |
| List, turn on or off, or clear overrides   | `/scaleme override <items\|entities\|players> list\|toggle <name>\|clear`                 |
| Toggle or color an override's highlight    | `/scaleme override <entities\|players> highlight\|throughwalls <name> [on\|off\|#RRGGBB]` |
| Show all commands                          | `/scaleme help`                                                           |

`/scaleme share` can also take the parts to include, like `/scaleme share hand presets`, and a name with `name <text>`.

## Installation

Client-side only. Putting it on a server does nothing.

**Fabric:** You need [Fabric Loader](https://fabricmc.net/use/installer/) and [Fabric API](https://modrinth.com/mod/fabric-api). On 1.21.10+, you also need [UI Lib](https://modrinth.com/mod/ui-lib) for the live menu. [Mod Menu](https://modrinth.com/mod/modmenu) is optional.

**NeoForge** (26.1+): You need [NeoForge](https://neoforged.net/) and [UI Lib](https://modrinth.com/mod/ui-lib).

Drop those and the [latest Scale Me](https://modrinth.com/mod/scaleme/versions) in your `mods` folder, and you are ready to play. MidnightLib (and HM API on Fabric / Hypixel Mod API on NeoForge) are included in the mod, so you don't need to download them.

As of writing this, Scale Me supports Minecraft 1.20.1, 1.21.1, 1.21.10, 1.21.11, 26.1, 26.2, 26.3, and 26.4 on Fabric, and 26.1, 26.2, 26.3, and 26.4 on NeoForge. All supported Minecraft versions are on the [versions page](https://modrinth.com/mod/scaleme/versions).

If you want a complete modpack for Hypixel SkyBlock, you can use my [SkyBlock Enhanced modpack](https://modrinth.com/modpack/skyblock-enhanced). It comes with many SkyBlock mods, giving you everything you may need in one download.

### Older Versions (1.20.1 and 1.21.1)

These use the classic config menu, so no live preview. Everything else still works, some of it through commands:

- **Settings:** `/scaleme` opens the classic menu.
- **Overrides:** You can't make them in game, but you can paste them from a share code. `/scaleme override` lists them and turns them on or off.
- **Hand Presets:** `/scaleme preset`.
- **Sharing:** `/scaleme share` and `/scaleme paste`.

## Compatibility

Should work with most mods. If another mod changes the same part of the game, just that one setting gets turned off so nothing crashes, and a ⚠ shows up next to it in the menu. Found a conflict? [Report it](https://github.com/KdGaming0/ScaleMe/issues).

## FAQ

**Is this allowed on Hypixel?**

It's client-side and only changes what's drawn on your screen, and settings that could give you an advantage are limited on Hypixel (see [Hypixel](#hypixel)). As with any mod, use it at your own discretion.

**Can other players see my size?**

No. It's all on your screen. Everyone else sees you at normal size.

**How do I open the settings?**

Type `/scaleme` in a world, or bind a key in Controls.

**I'm updating from Scale Me 3. Will I lose my settings?**

Nope. They're carried over automatically, and your old file is kept as a backup. 4.0 is a full rewrite, so a few things might look a little different. You'll get a chat message pointing you to `/scaleme` to check. The main changes are:

- **Hypixel NPC Size** is now **NPC Size** and works on any server. **Villager Size** has been removed; villagers now follow Passive Mob Size, or an entity override for villagers.
- The separate Sword Block key is gone. Sword blocking now uses your Use Item key (right-click by default).
- **Resize Name Tags Too** is replaced by the new name tag sizes and **Name Tags Follow Size**.
- `/scaleme export` and `/scaleme import <json>` are replaced by [share codes](#sharing) (`/scaleme share` and `/scaleme paste`).
- **Hide Players Only on SkyBlock** is gone. Use **Always Show** in [Player Overrides](#overrides) or the **Only Close By** mode of Hide Other Players instead.

## Support & Community

Found a bug, have a feature request, or made a hand preset you think should be built in? Come say hi.

- **Chat:** [Discord](https://discord.gg/FCPP2WPZ3U) or [Fluxer](https://fluxer.gg/3jJy9cp6)
- **Bug reports:** [GitHub Issues](https://github.com/KdGaming0/ScaleMe/issues)
- **Source code:** [GitHub](https://github.com/KdGaming0/ScaleMe)

If you'd like to support development, you can do so on [Ko-fi](https://ko-fi.com/kdgaming1). Every contribution is appreciated.

## Need a Minecraft Server?

[![Bisect Hosting Banner](https://www.bisecthosting.com/partners/custom-banners/8a1e1ba8-343f-4e31-a276-a1eba99388f3.webp)](https://www.bisecthosting.com/SBE)

Scale Me is partnered with **Bisect Hosting**. They're great for modded Minecraft, set up fast, and their support actually answers. Use code **SBE** for **25% off** your first month.

👉 [Get a server here](https://www.bisecthosting.com/SBE). Every server bought through this link supports Scale Me's development.

## Credits & Attribution

**Libraries**

- [UI Lib](https://modrinth.com/mod/ui-lib) by daqem: the live settings menu framework.
- [MidnightLib](https://modrinth.com/mod/midnightlib) by MidnightDust: configuration and the classic settings menu.
- [HM API](https://github.com/AzureAaron/hm-api) by AzureAaron: Hypixel Mod API client on Fabric.
- [Hypixel Mod API](https://github.com/HypixelDev/ModAPI) by Hypixel: Hypixel Mod API client on NeoForge.
