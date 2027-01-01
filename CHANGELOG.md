## Update 4.0.5
- **Show Your Own Name Tag** can now also display your name tag on the player model in the inventory (choose **Off**, **Third Person**, **Inventory**, or **Both**), fitted inside the preview box with your name tag size and style settings.

## Update 4.0.4
- Fixed players and mobs quickly growing and shrinking on Lunar Client when their size is changed and Lunar's fast entity state option is on.
- Profilers such as spark no longer count much of Minecraft's own drawing (entities, the HUD and your hands) as Scale Me's.

## Update 4.0.3
- Fixed your model being off-centre in the inventory when your size is changed (Minecraft 1.21.11 and newer). The inventory now shows your size on every version, limited so the model stays inside its box.

## Update 4.0.2
- Added **First Swing Only** to **Repeated Swings**: while attack is held, only the first swing plays, like 3.x's "Hide Repeated Swings While Holding Attack". Upgrades from 3.x now pick it instead of **Finish First**.
- Fixed **Swing Speed** not applying to right-click ability swings from Skyblocker's "Swing on Abilities" (Minecraft 26.3 and newer).

## Update 4.0.1
- Added a **Vanilla Swords** option to **Block Pose** (1.8 Sword Blocking) so only vanilla sword items block, ignoring Hypixel SkyBlock sword lore on non-sword items such as Aspect of the Void.

## Update 4.0.0

Scale Me 4.0 is a full rewrite. It brings a new live settings menu, mob and entity scaling, per-player and per-item overrides, many more hand and camera settings, and support for more Minecraft versions.

### New Features and Improvements

#### Live Settings Menu
Type `/scaleme` to open the new settings menu. Every change shows right away in a preview next to the settings, so you no longer have to close the menu to see what a slider does.
- The preview shows players, NPCs, mobs, floating text, dropped items and other entities side by side, your own hands with buttons to swing and switch items, and the camera views.
- Tabs with changes are marked with a dot, and **Done** shows how many changes it saves. **Cancel** throws your changes away, and asks first.
- The live menu needs Minecraft 1.21.10 or newer. On older versions, `/scaleme` opens the classic menu, which `/scaleme config` opens on every version.
- On 1.21.10 and newer the live menu needs UI Lib.

#### Size
In addition to the existing player size and dropped item size, Scale Me 4.0 adds:
- **Mob scaling:** Separate sizes for hostile, neutral and passive mobs and for bosses.
- **Other Entities Size:** Make arrows, tridents, boats, minecarts, item frames, experience orbs and anything else that isn't a player or mob bigger or smaller.
- **Player overrides:** Give specific players their own size, name tag size and held item size, hide them, set them to **Always Show** so they stay visible with Hide Other Players on, or highlight them with a custom outline color (off Hypixel). NPCs can be matched by their name or by the floating text above them. On Hypixel, a **My Party** entry matches everyone in your party, and keeps up as players join or leave (Minecraft 1.21.10 or newer).
- **Entity overrides:** Give one kind of entity, or entities with a certain name, their own size, hide them, or highlight them with a custom outline color (with an option to show through walls off Hypixel; line-of-sight only on Hypixel and disabled in minigames). Names also match the floating text above a mob, as on Hypixel SkyBlock, and that text moves with the mob, even when it has several lines.

#### Name Tags
- You can give name tags one size for all of them, or separate sizes for your own, other players, NPCs, floating text, dropped items and other entities.
- Name tags now stay just above resized entities by default. Turn off **Name Tags Follow Size** to keep them at the default height.
- You can now make the background behind name tags darker or lighter, or remove it, add a text shadow, and choose whether name tags show through walls.
- **Name Tag Max Distance:** Hide name tags and floating text further away than a set number of blocks.
- **Keep Name Tags Readable at Distance:** Stop name tags from shrinking as they get further away, for all tags or separately for each kind.

#### Hand
Your existing hand settings have been improved, and there are new options too.

Improved:
- Swing settings are now set per hand instead of shared by both.
- **Ignore Haste** and **Ignore Mining Fatigue** are now separate settings, so either effect can still change your swing speed.
- **Advanced Swing** (the old Custom Swing Shape) works as before and adds **Swing Angle** to aim the swing.
- **Repeated Swings:** The two settings for clicking again mid-swing are now one choice: start over (vanilla), let the swing finish first, or hold the item at the bottom of the swing while you keep the attack button down.
- **1.8 Sword Blocking** now also shows in third person, and on Hypixel SkyBlock every sword counts, whatever item it is made from. **Swing While Blocking** chooses whether clicking still swings the sword. As before, it only changes how it looks: you don't block any damage and other players don't see it.

New:
- Change the hand field of view, sway and bobbing.
- **Keep Position While Using Items:** Choose whether eating, drinking, bows, shields and other use animations keep your custom position or use the vanilla one.
- Choose a **Swing Style** (Minecraft 1.21.11 or newer). With **Swing Follows Size**, smaller items swing less, so they keep their look at any size. Or use **Swing Strength** and **Swing Movement** to tweak the swing exactly like you want it.
- Move and resize your arm when your hand is empty, or hide it.
- Hide the item in your off-hand (it still shows while you use it, such as when blocking with a shield or eating).
- **Third-person held item size:** Make the items in hands bigger or smaller in third person, for everyone at once or separately for you, other players, NPCs and mobs.
- **Hand presets:** Pick Small, Tiny, Legacy or Steady and see it right away. You can also save your own hand settings as a preset and load them again later.
- **Item overrides:** Give a group of items (such as swords), one item, or items with a certain name their own hand settings and held item size.

#### Sharing
Scale Me 4.0 comes with a new and improved way to share your settings with friends, or copy theirs to your game. You can do it all from the new menu, no commands needed.

- **Share button:** Press **Share** at the bottom of the menu to copy your settings as one code for a friend. Tick what to include: any tab's settings, your item, entity and player overrides, and your own hand presets.
- **Paste Code** shows what a code holds and applies it right away, so you can see it in the preview. Untick anything you don't want, then keep it or discard it.
- **Undo Last Paste** puts back what your last paste changed, even after restarting the game.

#### View
- **Third-person camera distance:** Move the third-person camera closer or further away. It still stops at walls.
- **Alt + Scroll Camera Distance:** In third person, hold Alt and scroll to move the camera closer or further away until you switch back to first person. You can turn this off.
- **Camera Views:** Besides the front view, you can now skip the back view when you press F5.
- **Hide Other Players** can now hide everyone, or only players within a distance you choose.
- **Only on Chosen Islands:** On Hypixel SkyBlock, hide other players only on the islands you pick. Islands show up in the list once you have visited them (Minecraft 1.21.10 or newer).
- **Hidden Players' Particles:** Hide the potion swirls, sprint dust and eating crumbs of players you've hidden, and optionally the particles the server shows where they stand.
- **Screen overlays:** Move the fire you see while burning down the screen or make it see-through, and fade the carved pumpkin view, powder snow frost, nether portal swirl, underwater view and spyglass scope.
- **Totem of Undying animation:** Make it smaller or bigger, shorter or longer, or move it up or down the screen, all the way off it if you like.

#### Dropped Items
- Turn off their spinning or change its speed, turn off their bobbing, or let them lie flat on the ground once they land (**Item Physics**).

#### Hypixel
- Other players' size now works everywhere on Hypixel except minigames and Dungeons, not only on SkyBlock.
- In minigames and Dungeons, settings that could give an advantage are limited. Your settings come back when you leave.
- The third-person camera can't go further back than vanilla anywhere on Hypixel.
- A chat message tells you when your settings are limited, with a link to stop showing it.

#### Commands
- New commands for the classic menu (`/scaleme config`), presets (`/scaleme preset`), sharing (`/scaleme share`, `/scaleme paste`, `/scaleme undo`) and overrides (`/scaleme override`).
- `/scaleme help` lists every command.

#### Keybinds
- New keys to open the settings menu, turn Custom Hand on or off, and turn Hide Other Players on or off. They have no key set, so pick one in Controls under **Scale Me**. A message above the hotbar tells you what changed.

### Fixes
- Fixed enlarged players and name tags disappearing when the entity below them is just off screen.

### Other Changes
- Reduced CPU and memory overhead so Scale Me stays light even in crowded worlds.
- Your settings from Scale Me 3 are carried over when you update. A few may look a little different, so a chat message points you to `/scaleme` to check them. Your old settings file is kept as a backup.
- Added support for Minecraft 1.20.1, 1.21.1 and 26.4. Scale Me now works on 1.20.1, 1.21.1, 1.21.10, 1.21.11, 26.1, 26.2, 26.3 and 26.4. Minecraft 1.21.9 is no longer supported.
- Scale Me now also runs on NeoForge, for Minecraft 26.1, 26.2, 26.3 and 26.4.
- New players get a chat message the first time they join a world, telling them to type `/scaleme`.
- If another mod changes the same part of the game as a Scale Me setting, that setting is turned off instead of crashing the game.
- Hypixel NPC Size is now **NPC Size** and works on any server.
- Villager Size has been removed. Villagers now follow Passive Mob Size, or an entity override for villagers.
- The separate Sword Block key has been removed. Sword blocking now uses your Use Item key (right-click by default).
- **Resize Name Tags Too** is replaced by the new name tag sizes and **Name Tags Follow Size**.
- `/scaleme export` and `/scaleme import <json>` are replaced by share codes: `/scaleme share` and `/scaleme paste`. `/scaleme import` still works as another name for `paste`.
- Hide Players Only on SkyBlock has been removed. Use player overrides with Always Show, or the distance mode, instead. If you had it on, Hide Other Players is off after the update.