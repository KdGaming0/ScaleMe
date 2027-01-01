package com.github.kdgaming0.scaleme.testmod;

//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.compat.HookFeatures;
import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.settings.Page;
import com.github.kdgaming0.scaleme.gui.settings.PreviewTarget;
import com.github.kdgaming0.scaleme.gui.component.preview.LineupGroup;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import com.github.kdgaming0.scaleme.preview.PreviewHeldItem;
import com.github.kdgaming0.scaleme.util.Screens;
import net.minecraft.network.chat.Component;
//?}
import net.minecraft.client.CameraType;
import net.minecraft.world.item.Items;

import java.util.List;

import static com.github.kdgaming0.scaleme.testmod.TestStations.*;
import static com.github.kdgaming0.scaleme.testmod.SceneHelpers.*;

// The live settings menu's layout and preview (1.21.10 and newer).
final class MenuScenes {
    private MenuScenes() {}

    // The live settings menu (/scaleme), opened on one page. Settings changed in the menu are not saved by these scenes.
    static void add(List<Scene> s) {
        s.add(new Scene("Menu", "Size: players", PLAYERS,
                "Settings on the left under the tabs Size / Name Tags / Hand / View, no tab marked with a dot. Reset Page and "
                        + "Cancel fit their text and Done takes the rest of the footer. Click Name Tags: the Floating Text group "
                        + "shows; click Size: Players again. Group buttons Players / Floating Text / Mobs / Items on top, Players selected. "
                        + "You, Player and NPC stand on one floor line with their name tags and reach the dashed Normal size line. "
                        + "The world behind the lineup is blurred, the panel and lineup are sharp. "
                        + "Every ↺ button is greyed out.",
                () -> {}).menu(0));
        s.add(new Scene("Menu", "Preview hook warning", PLAYERS,
                "As Size: players, plus a red ⚠ in the preview's top right corner. Hovering it shows a tooltip saying another "
                        + "mod changes how parts of this preview are drawn and that your settings still work.",
                () -> TestConfig.forceHookOff(MenuPreview.VIEW_HOOK, true)).menu(0));
        s.add(new Scene("Menu", "Size: players changed", PLAYERS,
                "You are twice as tall, Player is half size, the NPC three times as tall. The lineup zooms out so the NPC "
                        + "and its tag fit, ×2.00, ×0.50 and ×3.00 show under the labels, and the three scale ↺ buttons are active.", () -> {
                    ScaleMeConfig.ownerScale = 2.0F;
                    ScaleMeConfig.othersScale = 0.5F;
                    ScaleMeConfig.npcScale = 3.0F;
                }).menu(0));
        s.add(new Scene("Menu", "Name Tags: labels and mobs", PLAYERS,
                "Name Tags tab, Floating Text selected: NPC, Floating Text and Pig. The pig's tag is twice as large, the floating text three times. "
                        + "Passive Mob Size is 3, but the pig itself stays normal size here.", () -> {
                    ScaleMeConfig.passiveMobScale = 3.0F;
                    ScaleMeConfig.splitNameTagScale = true;
                    ScaleMeConfig.otherNameTagScale = 2.0F;
                    ScaleMeConfig.armorStandNameTagScale = 3.0F;
                    ScaleMeState.session().lineupGroup = LineupGroup.LABELS;
                }).menu(1));
        s.add(new Scene("Menu", "Size: items", PLAYERS,
                "Items selected: an apple, an iron sword and a grass block, twice as large and resting still on the floor, "
                        + "with ×2.00 under each and a dashed Normal size line at half their height.", () -> {
                    ScaleMeConfig.droppedItemScale = 2.0F;
                    ScaleMeState.session().lineupGroup = LineupGroup.ITEMS;
                }).menu(0));
        s.add(new Scene("Menu", "Size: override links", PLAYERS,
                "Size tab scrolled to the bottom: an Overrides section with Player Overrides (1) › and Entity Overrides (0) ›, "
                        + "neither with a dot. Hovering one shows a one-line tooltip. Click Player Overrides: its list opens in "
                        + "the Size tab. Press the back arrow: the Size tab again, still scrolled to the bottom.",
                () -> addPlayer("Techno", 2.0F, 1.5F, new PlayerOverride.Entry("Technoblade")))
                .menu(0).menuOpened(TestMenu::scrollToBottom));
        s.add(new Scene("Menu", "Size: changes marked", PLAYERS,
                "Your Size was set to 2 and a player override added after the menu opened: the Size tab has a small gold "
                        + "dot after its title and the other tabs none, Done is the widest footer button and reads "
                        + "Done (2 changed), or Done (2) when it is narrow, with a tooltip saying it saves 2 changes, and at the bottom Player Overrides (1) has a gold dot.",
                () -> {}).menu(0).menuOpened(() -> {
                    ScaleMeConfig.ownerScale = 2.0F;
                    addPlayer("Techno", 2.0F, 1.5F, new PlayerOverride.Entry("Technoblade"));
                    TestMenu.rebuild();
                    TestMenu.scrollToBottom();
                }));
        s.add(new Scene("Menu", "Size: other entities", PLAYERS,
                "Group buttons Players / Floating Text / Mobs / Items / Other, Other selected: an oak boat, a minecart and an arrow, "
                        + "turned side-on, each twice as large with ×2.00 under it. Hover Other Entities Size: the Other frames "
                        + "light up. The Name Tags tab has no Other button.", () -> {
                    ScaleMeConfig.otherEntityScale = 2.0F;
                    ScaleMeState.session().lineupGroup = LineupGroup.OTHER;
                }).menu(0));
        s.add(new Scene("Menu", "Size: bobbing on hover", PLAYERS,
                "Items selected: the apple, iron sword and grass block rest still on the floor line, spinning in place. Hover "
                        + "Bob Dropped Items: they bob up from the floor and back; move off it and they rest again. Turn it off "
                        + "and hover it: they stay still.",
                () -> ScaleMeState.session().lineupGroup = LineupGroup.ITEMS).menu(0));
        s.add(new Scene("Menu", "Cancel asks first", PLAYERS,
                "Your Size was changed after the menu opened, so Done counts 1. Click Cancel: a prompt asks to discard the "
                        + "changes, with Discard Changes and Keep Editing. Keep Editing returns to the menu with the change kept.",
                () -> {}).menu(0).menuOpened(() -> {
                    ScaleMeConfig.ownerScale = 2.0F;
                    TestMenu.rebuild();
                }));
        s.add(new Scene("Menu", "Hand: custom hand off", PLAYERS,
                "Auto Swing / Swing Main / Swing Off on top, none cut short. The hint below asks to turn on Custom Hand, wrapped "
                        + "onto a second line if it doesn't fit; the panel starts at General with no note above it. "
                        + "The view is centred on the area right of the panel: sword and shield both fully visible, crosshair in its middle.",
                () -> {}).hands("iron_sword", "shield").menu(2));
        s.add(new Scene("Menu", "Hand: changed", PLAYERS,
                "The sword is larger and moved outward, the shield smaller and lower; both are fully visible beside the panel.",
                () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemSize = 1.5F;
                    ScaleMeConfig.mainItemX = 0.3F;
                    ScaleMeConfig.offHandSamePosition = false;
                    ScaleMeConfig.offItemSize = 0.7F;
                    ScaleMeConfig.offItemY = -0.2F;
                }).hands("iron_sword", "shield").menu(2));
        s.add(new Scene("Menu", "Hand: third-person items", PLAYERS,
                "Third Person is selected above the item rows, with no Create Override button. Below them, You, Player, NPC and Mob each hold the preset "
                        + "Diamond Pickaxe and Shield: yours half size, the player's twice, the NPC's three times, the "
                        + "zombie's one and a half times. The Mob frame is highlighted and the world behind the lineup is blurred.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.splitHeldItemSize = true;
                    ScaleMeConfig.ownerHeldItemSize = 0.5F;
                    ScaleMeConfig.othersHeldItemSize = 2.0F;
                    ScaleMeConfig.npcHeldItemSize = 3.0F;
                    ScaleMeConfig.mobHeldItemSize = 1.5F;
                    ScaleMeState.session().heldItemView = true;
                    PreviewHeldItem.setSlot(1);
                }).hands("iron_sword", "shield").menu(2).menuOpened(() -> ScaleMeState.session().setTarget(PreviewTarget.HOSTILE_MOB)));
        s.add(new Scene("Menu", "Hand: next item", PLAYERS,
                "Items: Your Hotbar. The Main row shows Empty Hand, your hand is empty, and the hotbar highlight is on "
                        + "slot 2, while the real slot 1 still holds the sword. The HUD is centred beside the panel.",
                () -> {
                    ScaleMeState.session().presetItems = false;
                    PreviewHeldItem.setSlot(1);
                }).hands("iron_sword", "shield").menu(2));
        s.add(new Scene("Menu", "Hand: preset items", PLAYERS,
                "Items: Preset. The hotbar shows sword, pickaxe, bow, crossbow, trident, spear, grass block, apple and "
                        + "an empty slot, with slot 2 highlighted. Main row and hand: Diamond Pickaxe; Off row and off-hand: "
                        + "Shield. No vignette in the preview.",
                () -> PreviewHeldItem.setSlot(1)).hands("iron_sword", "shield").menu(2));
        s.add(new Scene("Menu", "Hand: off-hand picked", PLAYERS,
                "Items: Preset. The Off row, the off-hand and the hotbar's off-hand slot show a Grass Block; the main "
                        + "hand shows the Iron Sword from preset slot 1.",
                () -> {
                    PreviewHeldItem.setSlot(0);
                    PreviewHeldItem.setOffHandSlot(6);
                }).hands("iron_sword", "shield").menu(2));
        s.add(new Scene("Menu", "Hand: only the game's HUD", PLAYERS,
                "A chat line was sent as the menu opened, and this test panel is another mod's HUD element: neither shows "
                        + "in the preview, which has only the hotbar and crosshair, centred beside the panel. Close the menu: "
                        + "the chat line and the test panel are back.",
                () -> {}).hands("iron_sword", "shield").menu(2)
                .menuOpened(() -> Screens.chat(Component.literal("This chat line must not show in the menu's preview"))));
        s.add(new Scene("Menu", "Hand: panel on the right", PLAYERS,
                "Same as the baseline hands, but the panel is on the right and the view is centred in the area left of it.",
                () -> ScaleMeState.session().panelOnRight = true).hands("iron_sword", "shield").menu(2));
        // MidnightLib reloads the config file when its menu opens, so these scenes only show the defaults.
        s.add(new Scene("Menu", "Classic menu: hand tab", PLAYERS,
                "/scaleme config on the Hand tab with defaults: every row below Custom Hand is greyed out, and the "
                        + "Off-Hand size, position and rotation rows are hidden because Mirror is on.",
                () -> {}).classicMenu(1));
        s.add(new Scene("Menu", "View page", PLAYERS,
                "Back view centred beside the panel, crosshair in the middle of that area, your name tag above you. "
                        + "First Person / Back View / Front View buttons on top, Back View pressed in.",
                () -> {
                    ScaleMeConfig.thirdPersonCrosshair = ScaleMeConfig.ThirdPersonCrosshair.BOTH;
                    ScaleMeConfig.showOwnNameTag = ScaleMeConfig.OwnNameTag.THIRD_PERSON;
                }).menu(3));
        s.add(new Scene("Menu", "View page: SkyBlock islands", PLAYERS,
                "On SkyBlock's Hub, with the Dungeon Hub seen before. Under Hide Other Players: Only on Chosen Islands ON, "
                        + "then Hide On with \"Dungeon Hub\" in gold and a ↺, and a grey note that islands show up once "
                        + "visited. Click Hide On: a list opens with Dungeon Hub ticked and Hub not. Click Hub: it gets a tick, "
                        + "the list stays open and Notch disappears. Turn Hide Other Players off: the islands go away.", () -> {
                    ScaleMeConfig.hideOtherPlayersMode = ScaleMeConfig.HideOtherPlayers.EVERYWHERE;
                    ScaleMeConfig.hideOnlyInChosenAreas = true;
                    ScaleMeConfig.hideInSkyblockAreas = List.of("Dungeon Hub");
                    ScaleMeConfig.seenSkyblockAreas = List.of("Dungeon Hub");
                }).skyblockArea("Hub").menu(3));
        s.add(new Scene("Menu", "View page: hovered row", PLAYERS,
                "Opens in First Person. Hover Third-Person Camera Distance: Back View, 8 blocks back. Press First Person and hover "
                        + "it again: Back View again. Press Front View and hover it: stays in Front View. "
                        + "Hover Crosshair in Third Person: Back View.",
                () -> {
                    ScaleMeConfig.thirdPersonDistance = 8.0F;
                    ScaleMeState.session().viewCamera = CameraType.FIRST_PERSON;
                }).menu(3));
        s.add(new Scene("Menu", "View page: setting turned off", PLAYERS,
                "Fire Overlay Opacity is treated as turned off by another mod. Hover it: its tooltip ends with an orange ⚠ note "
                        + "saying another mod changes that part of the game. It can still be changed. Lower Fire Overlay's "
                        + "tooltip has no note.",
                () -> {}).menu(3).hookOff(HookFeatures.FIRE_OVERLAY_OPACITY));
        // The overlays can only be shown in the preview from 26.1.
        //? if >=26.1 {
        s.add(new Scene("Menu", "View page: overlay preview", PLAYERS,
                "As if the Powder Snow row were hovered: faint frost shows in the preview, although you are not frozen. "
                        + "Hover the fire rows: the view switches to First Person and low, faint fire shows. Hover the "
                        + "pumpkin row: a faint pumpkin view. Hover any other row: the overlay goes away.",
                () -> {
                    ScaleMeConfig.fireOverlayLower = 50;
                    ScaleMeConfig.fireOverlayOpacity = 50;
                    ScaleMeConfig.pumpkinOverlayOpacity = 50;
                    ScaleMeConfig.powderSnowOverlayOpacity = 50;
                }).menu(3).menuOpened(() -> ScaleMeState.session().setTarget(PreviewTarget.POWDER_SNOW_OVERLAY)));
        s.add(new Scene("Menu", "View page: totem and overlay preview", PLAYERS,
                "As if a totem row were hovered: a small, lowered totem pops up again and again inside the preview. "
                        + "Hover the portal row: a faint purple swirl. Underwater: a faint dark texture in First Person. "
                        + "Spyglass: a faint scope ring in First Person. Hover any other row: the totem and overlay go away.",
                () -> {
                    ScaleMeConfig.portalOverlayOpacity = 50;
                    ScaleMeConfig.underwaterOverlayOpacity = 50;
                    ScaleMeConfig.spyglassOverlayOpacity = 50;
                    ScaleMeConfig.totemAnimationSize = 50;
                    ScaleMeConfig.totemAnimationHeight = -50;
                }).menu(3).menuOpened(() -> ScaleMeState.session().setTarget(PreviewTarget.TOTEM_ANIMATION))
                .everyTick(TestOverlays::totem));
        //?}
    }
}
//?}
