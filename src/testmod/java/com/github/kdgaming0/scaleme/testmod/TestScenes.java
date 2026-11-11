package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ItemOverride;
import com.github.kdgaming0.scaleme.config.ItemOverride.Entry;
import com.github.kdgaming0.scaleme.config.ItemOverride.Type;
import com.github.kdgaming0.scaleme.config.ItemOverrides;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.HandPresets;
//? if >=1.21.10 {
import com.github.kdgaming0.scaleme.gui.ScaleMeState;
import com.github.kdgaming0.scaleme.gui.component.preview.LineupGroup;
import com.github.kdgaming0.scaleme.util.PreviewHeldItem;
//?}
import com.github.kdgaming0.scaleme.util.HypixelLocation;
import net.minecraft.client.CameraType;

import java.util.ArrayList;
import java.util.List;

import static com.github.kdgaming0.scaleme.testmod.TestStations.*;

// The steps of the test, in order. To test a new setting, add a line here. Each scene starts from default
// settings, so it only sets what it is about. Nothing here is saved to the config file.
public final class TestScenes {
    private static final CameraType BACK = CameraType.THIRD_PERSON_BACK;
    private static final CameraType FRONT = CameraType.THIRD_PERSON_FRONT;

    private TestScenes() {}

    public static List<Scene> all() {
        List<Scene> s = new ArrayList<>();

        s.add(new Scene("Players", "Baseline", PLAYERS,
                "Notch on the left and the NPC on the right are normal size.", () -> {}));
        s.add(new Scene("Players", "Own model, large", PLAYERS,
                "You are twice as tall, your shadow is larger, and the others are normal.",
                () -> ScaleMeConfig.ownerScale = 2.0F).camera(BACK));
        s.add(new Scene("Players", "Own model, small", PLAYERS,
                "You are half size, and the others are normal.",
                () -> ScaleMeConfig.ownerScale = 0.5F).camera(BACK));
        s.add(new Scene("Players", "Other players", PLAYERS,
                "Notch is twice as tall, with the name tag above the head. The NPC is normal.",
                () -> ScaleMeConfig.othersScale = 2.0F));
        s.add(new Scene("Players", "NPCs", PLAYERS,
                "The NPC is twice as tall, with the name tag above the head. Notch is normal.",
                () -> ScaleMeConfig.npcScale = 2.0F));
        s.add(new Scene("Players", "Tag stays put", PLAYERS,
                "Both are twice as tall, but their name tags stay at normal height, inside the models.", () -> {
                    ScaleMeConfig.othersScale = 2.0F;
                    ScaleMeConfig.npcScale = 2.0F;
                    ScaleMeConfig.moveNameTagWithScale = false;
                }));
        s.add(new Scene("Players", "One tag scale", PLAYERS,
                "Both name tags are twice as large.",
                () -> ScaleMeConfig.nameTagScale = 2.0F));
        s.add(new Scene("Players", "Split tag scales", PLAYERS,
                "Your tag is small, Notch's is twice as large, and the NPC's is three times as large.", () -> {
                    ScaleMeConfig.splitNameTagScale = true;
                    ScaleMeConfig.ownerNameTagScale = 0.5F;
                    ScaleMeConfig.othersNameTagScale = 2.0F;
                    ScaleMeConfig.npcNameTagScale = 3.0F;
                    ScaleMeConfig.showOwnNameTag = true;
                }).camera(BACK));

        s.add(new Scene("Armor stands", "Baseline", ARMOR_STANDS,
                "Two NPC labels, three stacked labels, and a lone stand, all at normal size. The NPC's own name is hidden.", () -> {}));
        s.add(new Scene("Armor stands", "NPC label follows NPC", ARMOR_STANDS,
                "The NPC is twice as tall and both NPC labels moved up with it. The stack has not moved.",
                () -> ScaleMeConfig.npcScale = 2.0F));
        s.add(new Scene("Armor stands", "Stacked labels", ARMOR_STANDS,
                "All stand labels are twice as large, and the stacked labels stay apart without overlapping.", () -> {
                    ScaleMeConfig.splitNameTagScale = true;
                    ScaleMeConfig.armorStandNameTagScale = 2.0F;
                }));
        s.add(new Scene("Armor stands", "NPC label vs stands", ARMOR_STANDS,
                "Both NPC labels are three times as large and don't overlap. The stack and lone stand stay normal.", () -> {
                    ScaleMeConfig.splitNameTagScale = true;
                    ScaleMeConfig.npcNameTagScale = 3.0F;
                }));
        s.add(new Scene("Armor stands", "NPC tags, baseline", NPC_LABELS,
                "Left NPC: two stand labels, no own name. Right NPC: its own name with two stand labels above it.", () -> {}));
        s.add(new Scene("Armor stands", "NPC tags, split scale", NPC_LABELS,
                "Every tag on both NPCs is three times as large, and none overlap. The right NPC's own name is the bottom line.", () -> {
                    ScaleMeConfig.splitNameTagScale = true;
                    ScaleMeConfig.npcNameTagScale = 3.0F;
                }));
        s.add(new Scene("Armor stands", "NPC tags, one scale", NPC_LABELS,
                "Every tag on both NPCs is twice as large, and none overlap.",
                () -> ScaleMeConfig.nameTagScale = 2.0F));
        s.add(new Scene("Armor stands", "NPC tags, large NPCs", NPC_LABELS,
                "Both NPCs are twice as tall and their tags are twice as large. All tags sit above the heads without overlapping.", () -> {
                    ScaleMeConfig.npcScale = 2.0F;
                    ScaleMeConfig.nameTagScale = 2.0F;
                }));

        s.add(new Scene("Items and mobs", "Baseline", ITEMS_AND_MOBS,
                "Three items and a pig at normal size. The iron ingot has no tag.", () -> {}));
        s.add(new Scene("Items and mobs", "Large items", ITEMS_AND_MOBS,
                "All items are three times as large, and their tags sit above them. The pig is normal.",
                () -> ScaleMeConfig.droppedItemScale = 3.0F));
        s.add(new Scene("Items and mobs", "Item tag stays put", ITEMS_AND_MOBS,
                "Items are three times as large, but their tags stay low, inside the items.", () -> {
                    ScaleMeConfig.droppedItemScale = 3.0F;
                    ScaleMeConfig.moveNameTagWithScale = false;
                }));
        s.add(new Scene("Items and mobs", "Item tags", ITEMS_AND_MOBS,
                "Item tags are twice as large. The pig's tag is normal.", () -> {
                    ScaleMeConfig.splitNameTagScale = true;
                    ScaleMeConfig.itemNameTagScale = 2.0F;
                }));
        s.add(new Scene("Items and mobs", "Other entity tags", ITEMS_AND_MOBS,
                "The pig's tag is twice as large. Item tags are normal.", () -> {
                    ScaleMeConfig.splitNameTagScale = true;
                    ScaleMeConfig.otherNameTagScale = 2.0F;
                }));

        s.add(new Scene("Dropped items", "Baseline", DROPPED_ITEMS,
                "Every item floats, bobs and slowly turns, as in vanilla.", () -> {}));
        s.add(new Scene("Dropped items", "No spin", DROPPED_ITEMS,
                "Items bob but don't turn, each facing its own random direction.",
                () -> ScaleMeConfig.droppedItemSpin = false));
        s.add(new Scene("Dropped items", "Fast spin", DROPPED_ITEMS,
                "Items turn three times as fast as vanilla.",
                () -> ScaleMeConfig.droppedItemSpinSpeed = 300));
        s.add(new Scene("Dropped items", "No bobbing", DROPPED_ITEMS,
                "Items turn but stay at their lowest height without moving up and down.",
                () -> ScaleMeConfig.droppedItemBobbing = false));
        s.add(new Scene("Dropped items", "Lie flat", DROPPED_ITEMS,
                "Flat items lie face up on the ground, and the iron ingots form a low pile. Blocks, the slab and the head sit on the ground "
                        + "without sinking in, and the stone stack's extra blocks sit on or above it. Nothing bobs or turns.",
                () -> ScaleMeConfig.droppedItemsLieFlat = true));
        s.add(new Scene("Dropped items", "Lie flat, large", DROPPED_ITEMS,
                "As Lie flat, with items twice as large and still on the ground. The Flat item and Block tags sit just above their items.", () -> {
                    ScaleMeConfig.droppedItemsLieFlat = true;
                    ScaleMeConfig.droppedItemScale = 2.0F;
                }));
        s.add(new Scene("Dropped items", "Lie flat, falling", DROPPED_ITEMS,
                "Press Home to rebuild: items keep turning while they drop and lie flat once they land.",
                () -> ScaleMeConfig.droppedItemsLieFlat = true));

        s.add(new Scene("Culling", "Giant at screen edge", CULLING,
                "Look up and turn slowly sideways until jeb_'s feet leave the screen. The giant and all tags must not pop out while any part is visible.", () -> {
                    ScaleMeConfig.othersScale = 5.0F;
                    ScaleMeConfig.nameTagScale = 3.0F;
                }));
        s.add(new Scene("Culling", "Raised labels at screen edge", CULLING,
                "Look up, then turn slowly sideways until the stands leave the screen. Their wide tags must not pop out while any part is visible.",
                () -> ScaleMeConfig.nameTagScale = 5.0F));

        addHandScenes(s);
        addOverrideScenes(s);

        s.add(new Scene("View", "Skip front view", PLAYERS,
                "Press F5 a few times: first person, then back view, with no front view.",
                () -> ScaleMeConfig.perspectiveCycle = ScaleMeConfig.PerspectiveCycle.SKIP_FRONT));
        s.add(new Scene("View", "Skip back view", PLAYERS,
                "Press F5 a few times: first person, then front view, with no back view.",
                () -> ScaleMeConfig.perspectiveCycle = ScaleMeConfig.PerspectiveCycle.SKIP_BACK));
        s.add(new Scene("View", "Crosshair: off", PLAYERS,
                "No crosshair in either third-person view.", () -> {}).camera(BACK));
        s.add(new Scene("View", "Crosshair: back view", PLAYERS,
                "Press F5: crosshair in back view, none in front view.",
                () -> ScaleMeConfig.thirdPersonCrosshair = ScaleMeConfig.ThirdPersonCrosshair.BACK).camera(BACK));
        s.add(new Scene("View", "Crosshair: front view", PLAYERS,
                "Press F5: crosshair in front view, none in back view.",
                () -> ScaleMeConfig.thirdPersonCrosshair = ScaleMeConfig.ThirdPersonCrosshair.FRONT).camera(FRONT));
        s.add(new Scene("View", "Crosshair: both", PLAYERS,
                "Press F5: crosshair in both third-person views.",
                () -> ScaleMeConfig.thirdPersonCrosshair = ScaleMeConfig.ThirdPersonCrosshair.BOTH).camera(BACK));
        s.add(new Scene("View", "Camera far", PLAYERS,
                "The back-view camera is 10 blocks behind you.",
                () -> ScaleMeConfig.thirdPersonDistance = 10.0F).camera(BACK));
        s.add(new Scene("View", "Camera close", PLAYERS,
                "The back-view camera is 2 blocks behind you, closer than vanilla.",
                () -> ScaleMeConfig.thirdPersonDistance = 2.0F).camera(BACK));
        s.add(new Scene("View", "Side offset", PLAYERS,
                "The camera sits 1.5 blocks to your right, so you appear left of the crosshair.",
                () -> ScaleMeConfig.thirdPersonSideOffset = 1.5F).camera(BACK));
        s.add(new Scene("View", "Side offset, front view", PLAYERS,
                "In the front view you still appear left of the screen centre.",
                () -> ScaleMeConfig.thirdPersonSideOffset = 1.5F).camera(FRONT));
        s.add(new Scene("View", "Camera far, wall behind", CAMERA_WALLS,
                "The camera is set to 10 blocks back but stops in front of the wall behind you. No inside of blocks shows.",
                () -> ScaleMeConfig.thirdPersonDistance = 10.0F).camera(BACK));
        s.add(new Scene("View", "Side offset, wall beside", CAMERA_WALLS,
                "The camera moves right until just before the wall on your right, then back until just before the wall behind. "
                        + "No inside of blocks shows, and the camera isn't pulled in close to you.",
                () -> ScaleMeConfig.thirdPersonSideOffset = 3.0F).camera(BACK));
        s.add(new Scene("View", "Own name tag", PLAYERS,
                "Your name tag shows above you in third person, and is gone in first person.",
                () -> ScaleMeConfig.showOwnNameTag = true).camera(BACK));
        s.add(new Scene("View", "Hide other players", PLAYERS,
                "Notch is gone, while the NPC and you are still visible.",
                () -> ScaleMeConfig.hideOtherPlayers = true).camera(BACK));
        s.add(new Scene("View", "Config menu", PLAYERS,
                "Type /scaleme config: the config menu opens with its Entity Scale, Hand, Camera & Crosshair and Other tabs. Also check the Mod Menu config button.", () -> {}));

        //? if >=1.21.10 {
        addMenuScenes(s);
        //?}

        // Hypixel code only exists on 1.21.9 and newer.
        //? if >=1.21.9 {
        addZoneScenes(s);
        //?}

        return s;
    }

    // The live settings menu (/scaleme), opened on one page. Settings changed in the menu are not saved by these scenes.
    //? if >=1.21.10 {
    private static void addMenuScenes(List<Scene> s) {
        s.add(new Scene("Menu", "Scale: players", PLAYERS,
                "Settings on the left. Group buttons Players / Labels & Mobs / Items on top, Players selected. "
                        + "You, Player and NPC stand on one floor line with their name tags and reach the dashed Normal size line. "
                        + "Every ↺ button is greyed out.",
                () -> {}).menu(0));
        s.add(new Scene("Menu", "Scale: players changed", PLAYERS,
                "You are twice as tall, Player is half size, the NPC three times as tall. The lineup zooms out so the NPC "
                        + "and its tag fit, ×2.00, ×0.50 and ×3.00 show under the labels, and the three scale ↺ buttons are active.", () -> {
                    ScaleMeConfig.ownerScale = 2.0F;
                    ScaleMeConfig.othersScale = 0.5F;
                    ScaleMeConfig.npcScale = 3.0F;
                }).menu(0));
        s.add(new Scene("Menu", "Scale: labels and mobs", PLAYERS,
                "Labels & Mobs selected: NPC, Floating Text and Pig. The pig's tag is twice as large, the floating text three times.", () -> {
                    ScaleMeConfig.splitNameTagScale = true;
                    ScaleMeConfig.otherNameTagScale = 2.0F;
                    ScaleMeConfig.armorStandNameTagScale = 3.0F;
                    ScaleMeState.session().lineupGroup = LineupGroup.LABELS;
                }).menu(0));
        s.add(new Scene("Menu", "Scale: items", PLAYERS,
                "Items selected: an apple, an iron sword and a grass block, twice as large and resting still on the floor, "
                        + "with ×2.00 under each and a dashed Normal size line at half their height.", () -> {
                    ScaleMeConfig.droppedItemScale = 2.0F;
                    ScaleMeState.session().lineupGroup = LineupGroup.ITEMS;
                }).menu(0));
        s.add(new Scene("Menu", "Hand: custom hand off", PLAYERS,
                "Auto Swing / Swing Main Hand / Swing Off-Hand on top, a hint below asks to turn on Custom Hand. "
                        + "The view is centred on the area right of the panel: sword and shield both fully visible, crosshair in its middle.",
                () -> {}).hands("iron_sword", "shield").menu(1));
        s.add(new Scene("Menu", "Hand: changed", PLAYERS,
                "The sword is larger and moved outward, the shield smaller and lower; both are fully visible beside the panel.",
                () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemSize = 1.5F;
                    ScaleMeConfig.mainItemX = 0.3F;
                    ScaleMeConfig.offHandSamePosition = false;
                    ScaleMeConfig.offItemSize = 0.7F;
                    ScaleMeConfig.offItemY = -0.2F;
                }).hands("iron_sword", "shield").menu(1));
        s.add(new Scene("Menu", "Hand: next item", PLAYERS,
                "Items: Your Hotbar. The Main row shows Empty Hand, your hand is empty, and the hotbar highlight is on "
                        + "slot 2, while the real slot 1 still holds the sword. The HUD is centred beside the panel.",
                () -> {
                    ScaleMeState.session().presetItems = false;
                    PreviewHeldItem.setSlot(1);
                }).hands("iron_sword", "shield").menu(1));
        s.add(new Scene("Menu", "Hand: preset items", PLAYERS,
                "Items: Preset. The hotbar shows sword, pickaxe, bow, crossbow, trident, spear, grass block, apple and "
                        + "an empty slot, with slot 2 highlighted. Main row and hand: Diamond Pickaxe; Off row and off-hand: "
                        + "Shield. No vignette in the preview.",
                () -> PreviewHeldItem.setSlot(1)).hands("iron_sword", "shield").menu(1));
        s.add(new Scene("Menu", "Hand: off-hand picked", PLAYERS,
                "Items: Preset. The Off row, the off-hand and the hotbar's off-hand slot show a Grass Block; the main "
                        + "hand shows the Iron Sword from preset slot 1.",
                () -> {
                    PreviewHeldItem.setSlot(0);
                    PreviewHeldItem.setOffHandSlot(6);
                }).hands("iron_sword", "shield").menu(1));
        s.add(new Scene("Menu", "Hand: panel on the right", PLAYERS,
                "Same as the baseline hands, but the panel is on the right and the view is centred in the area left of it.",
                () -> ScaleMeState.session().panelOnRight = true).hands("iron_sword", "shield").menu(1));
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
                    ScaleMeConfig.showOwnNameTag = true;
                }).menu(3));
    }
    //?}

    // First-person hand scenes. Each one turns on the custom hand settings, apart from the vanilla comparisons.
    // Spear and swing style scenes only exist where the game has them (1.21.11 and newer).
    private static void addHandScenes(List<Scene> s) {
        String sword = "iron_sword";
        //? if >=1.21.11
        String spear = "iron_spear";
        String shield = "shield";
        String stone = "stone";

        // Position
        s.add(new Scene("Hand", "Baseline", PLAYERS,
                "Sword in the right hand, shield in the left, both in the vanilla spot. Click: a normal vanilla swing.",
                () -> {}).hands(sword, shield));
        s.add(new Scene("Hand", "Custom hand off", PLAYERS,
                "Every hand setting is changed but Custom Hand is off: everything looks and swings exactly like the baseline.", () -> {
                    ScaleMeConfig.handFov = 40;
                    ScaleMeConfig.mainItemSize = 2.0F;
                    ScaleMeConfig.mainItemX = 0.5F;
                    ScaleMeConfig.mainItemRoll = 90.0F;
                    ScaleMeConfig.mainSwingSpeed = 0;
                    ScaleMeConfig.handSway = 0;
                    ScaleMeConfig.handBobbing = false;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Hide off-hand item", PLAYERS,
                "Only the sword shows, with Custom Hand off. Hold right click: the shield appears while you block and goes away when you let go.",
                () -> ScaleMeConfig.hideOffHandItem = true).hands(sword, shield));
        s.add(new Scene("Hand", "Hide off-hand food", PLAYERS,
                "The sword shows and the bread doesn't. Hold right click to eat: the bread shows while you eat.",
                () -> ScaleMeConfig.hideOffHandItem = true).hands(sword, "bread"));
        s.add(new Scene("Hand", "Item size and sideways", PLAYERS,
                "The sword and the shield are both larger and moved outward, mirrored.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemSize = 1.5F;
                    ScaleMeConfig.mainItemX = 0.3F;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Item height and depth", PLAYERS,
                "The sword and the shield both sit higher and further from you than in the baseline.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemY = 0.3F;
                    ScaleMeConfig.mainItemZ = 0.4F;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Item rotation", PLAYERS,
                "The sword is tilted forward, turned and rolled. The shield is turned the mirrored way.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemPitch = 30.0F;
                    ScaleMeConfig.mainItemYaw = 45.0F;
                    ScaleMeConfig.mainItemRoll = 45.0F;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Separate off-hand position", PLAYERS,
                "The sword is in the vanilla spot. The shield is half size, lower and rolled.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.offHandSamePosition = false;
                    ScaleMeConfig.offItemSize = 0.5F;
                    ScaleMeConfig.offItemY = -0.2F;
                    ScaleMeConfig.offItemRoll = 45.0F;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Vanilla position while using", PLAYERS,
                "The shield is moved up. Hold right-click: the shield blocks from its vanilla spot, and goes back up when you let go.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemY = 0.3F;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Keep position while using", PLAYERS,
                "The shield is moved up. Hold right-click: the shield blocks from the moved-up spot.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemY = 0.3F;
                    ScaleMeConfig.keepItemTransformWhileUsing = true;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Empty hand", PLAYERS,
                "Your bare right arm is larger than vanilla, higher and closer to the middle of the screen.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.emptyHandSize = 1.5F;
                    ScaleMeConfig.emptyHandX = -0.2F;
                    ScaleMeConfig.emptyHandY = 0.2F;
                }));
        s.add(new Scene("Hand", "Hand field of view", PLAYERS,
                "The sword and shield look zoomed in compared with the baseline. The world view is unchanged.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.handFov = 40;
                }).hands(sword, shield));

        // Dips
        s.add(new Scene("Hand", "No equip dip", PLAYERS,
                "Scroll the hotbar: the sword appears and disappears with no dip.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainEquipAnimation = 0;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "No dip on attack cooldown", PLAYERS,
                "Click: the sword swings but doesn't dip down afterwards while the attack recharges.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.lowerOnAttackCooldown = false;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "No dip after use", PLAYERS,
                "Right-click the floor with the stone in your right hand: it is placed and the hand doesn't dip.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainLowerAfterUse = false;
                }).hands(stone, shield));

        // Swing style. Swing types and spears were added in 1.21.11.
        //? if >=1.21.11 {
        s.add(new Scene("Hand", "Spear, vanilla", PLAYERS,
                "Click with the spear: a vanilla stab.",
                () -> {}).hands(spear, shield));
        s.add(new Scene("Hand", "Whack style", PLAYERS,
                "Click with the spear: it swings like a sword instead of stabbing.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStyle = ScaleMeConfig.SwingStyle.WHACK;
                }).hands(spear, shield));
        s.add(new Scene("Hand", "Stab style", PLAYERS,
                "Click with the sword: it stabs forward like a spear instead of swinging.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStyle = ScaleMeConfig.SwingStyle.STAB;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "No swing style", PLAYERS,
                "Click with the sword: it doesn't swing at all, and hits still land.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStyle = ScaleMeConfig.SwingStyle.NONE;
                }).hands(sword, shield));
        //?}

        // Swing timing
        s.add(new Scene("Hand", "Slow swing", PLAYERS,
                "Click: the swing takes about twice as long and plays smoothly, without jumps.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingSpeed = 50;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Swing off", PLAYERS,
                "Click: the sword doesn't move at all. Hitting still works.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingSpeed = 0;
                }).hands(sword, shield));
        // Before 26.3 both hands share one swing, so the off hand can only take over in the second half of a swing.
        s.add(new Scene("Hand", "Finish swing, other hand", PLAYERS,
                //? if >=26.3 {
                "Click fast: each slow sword swing finishes before the next starts. Right-click the floor mid-swing: the left hand still swings.",
                //?} else
                //"Click fast: each slow sword swing finishes before the next starts. Right-click the floor late in a swing: the left hand takes over and swings.",
                () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.finishSwingBeforeRestart = true;
                    ScaleMeConfig.mainSwingSpeed = 25;
                }).hands(sword, stone));
        s.add(new Scene("Hand", "Haste and Fatigue, vanilla", PLAYERS,
                "With Haste and Mining Fatigue, click: the swing is faster than normal, because Haste wins.",
                () -> {}).hands(sword, shield).effects("haste", "mining_fatigue"));
        s.add(new Scene("Hand", "Ignore Haste with Fatigue", PLAYERS,
                "With Haste and Mining Fatigue, click: the swing is normal speed, neither faster nor slowed by Fatigue.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainIgnoreHaste = true;
                }).hands(sword, shield).effects("haste", "mining_fatigue"));
        s.add(new Scene("Hand", "Mining Fatigue, vanilla", PLAYERS,
                "With Mining Fatigue, click: the swing is clearly slower than normal.",
                () -> {}).hands(sword, shield).effects("mining_fatigue"));
        s.add(new Scene("Hand", "Ignore Mining Fatigue", PLAYERS,
                "With Mining Fatigue, click: the swing is normal speed.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainIgnoreMiningFatigue = true;
                }).hands(sword, shield).effects("mining_fatigue"));

        // Swing shape
        s.add(new Scene("Hand", "No swing turn", PLAYERS,
                "Click: the sword moves forward and back without turning.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStrength = 0;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "No swing movement", PLAYERS,
                "Click: the sword turns in place without moving.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingMovement = 0;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Swing follows size", PLAYERS,
                "The sword is half size. Click: it moves only half as far across the screen; the turn is unchanged.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemSize = 0.5F;
                    ScaleMeConfig.mainSwingFollowsSize = true;
                    ScaleMeConfig.mainSwingMovement = 200;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "Strong swing", PLAYERS,
                "Click: the sword turns about twice as far as vanilla, with the same timing.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStrength = 200;
                }).hands(sword, shield));
        //? if >=1.21.11 {
        s.add(new Scene("Hand", "Stab without turn", PLAYERS,
                "Click with the spear: it stabs straight forward, with no tilt during the stab.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStrength = 0;
                }).hands(spear, shield));
        //?}

        // Off-hand animation, kept apart from the main hand
        s.add(new Scene("Hand", "Off-hand swing off", PLAYERS,
                "Click: the sword swings. Right-click the floor with the stone: it is placed, and the left hand doesn't swing.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.offHandSameAnimation = false;
                    ScaleMeConfig.offSwingSpeed = 0;
                }).hands(sword, stone));
        s.add(new Scene("Hand", "Off-hand animation apart", PLAYERS,
                //? if >=1.21.11 {
                "Click: a normal sword swing. Right-click the floor with the stone: the left hand stabs with no turn and doesn't dip after placing.",
                //?} else
                //"Click: a normal sword swing. Right-click the floor with the stone: the left hand swings with no turn and doesn't dip after placing.",
                () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.offHandSameAnimation = false;
                    //? if >=1.21.11
                    ScaleMeConfig.offSwingStyle = ScaleMeConfig.SwingStyle.STAB;
                    ScaleMeConfig.offSwingStrength = 0;
                    ScaleMeConfig.offLowerAfterUse = false;
                }).hands(sword, stone));
        s.add(new Scene("Hand", "Main-hand animation only", PLAYERS,
                "The main hand has a slow, strong swing, but the off hand is kept apart. Right-click the floor with the stone: a normal left-hand swing.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.offHandSameAnimation = false;
                    ScaleMeConfig.mainSwingSpeed = 50;
                    ScaleMeConfig.mainSwingStrength = 200;
                }).hands(sword, stone));

        // Movement
        s.add(new Scene("Hand", "No sway", PLAYERS,
                "Turn quickly: the hand stays fixed on screen instead of lagging behind.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.handSway = 0;
                }).hands(sword, shield));
        s.add(new Scene("Hand", "No bobbing", PLAYERS,
                "Walk: the hand doesn't bob, but the view still does.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.handBobbing = false;
                }).hands(sword, shield));
    }

    // Item overrides and presets. A fresh config has no overrides, so each scene adds what it is about.
    private static void addOverrideScenes(List<Scene> s) {
        String sword = "iron_sword";
        String shield = "shield";
        // Item components replaced NBT in 1.20.5, and text components became SNBT in 1.21.5.
        //? if >=1.21.10 {
        String staff = "iron_sword[custom_name=\"Mage Staff\"]";
        //?} elif >=1.21 {
        /*String staff = "iron_sword[custom_name='\"Mage Staff\"']";
        *///?} else {
        /*String staff = "iron_sword{display:{Name:'\"Mage Staff\"'}}";
        *///?}

        s.add(new Scene("Overrides", "Group", PLAYERS,
                "The sword is much larger. The shield is unchanged.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                }).hands(sword, shield));
        s.add(new Scene("Overrides", "Off-hand item", PLAYERS,
                "The shield is about half size. The sword is unchanged.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Shields", 0.5F, new Entry(Type.GROUP, "shields"));
                }).hands(sword, shield));
        s.add(new Scene("Overrides", "Switched off", PLAYERS,
                "The Swords override is off: the sword sits in the vanilla spot at normal size.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Swords", 1.6F, new Entry(Type.GROUP, "swords")).enabled = false;
                }).hands(sword, shield));
        s.add(new Scene("Overrides", "Name contains", PLAYERS,
                "The sword named Mage Staff is small, matched by the word \"staff\" in its name.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Staffs", 0.6F, new Entry(Type.NAME, "staff"));
                }).hands(staff, shield));
        s.add(new Scene("Overrides", "Name regex", PLAYERS,
                "The sword named Mage Staff is small, matched by the regex ^mage (staff|wand)$.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Staffs", 0.6F, Entry.regex("^mage (staff|wand)$"));
                }).hands(staff, shield));
        s.add(new Scene("Overrides", "Broken regex", PLAYERS,
                "The regex staff( has a mistake, so it matches nothing: the sword is normal size and nothing crashes.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Staffs", 0.6F, Entry.regex("staff("));
                }).hands(staff, shield));
        s.add(new Scene("Overrides", "Most specific wins", PLAYERS,
                "Three overrides match the Mage Staff: Swords (huge), Iron sword (large) and Staffs (small). The name match "
                        + "wins although it is last in the list, so the sword is small.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Swords", 2.5F, new Entry(Type.GROUP, "swords"));
                    add("Iron sword", 1.8F, new Entry(Type.ITEM, "minecraft:iron_sword"));
                    add("Staffs", 0.5F, new Entry(Type.NAME, "staff"));
                }).hands(staff, shield));
        s.add(new Scene("Overrides", "Item beats group", PLAYERS,
                "Swords (huge) and Iron sword (small) both match; the exact item wins, so the sword is small.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Swords", 2.5F, new Entry(Type.GROUP, "swords"));
                    add("Iron sword", 0.5F, new Entry(Type.ITEM, "minecraft:iron_sword"));
                }).hands(sword, shield));
        s.add(new Scene("Overrides", "List order breaks ties", PLAYERS,
                "Two overrides match the Mage Staff by name; the one higher in the list (small) wins, so the sword is small, not huge.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Mage", 0.5F, new Entry(Type.NAME, "mage"));
                    add("Staffs", 2.5F, new Entry(Type.NAME, "staff"));
                }).hands(staff, shield));
        s.add(new Scene("Overrides", "Preset: Small", PLAYERS,
                "Like Tiny, but larger: the sword sits in the same spot. Click: a slow swing that moves only a little.",
                HandPresets.SMALL::applyToMain).hands(sword, shield));
        s.add(new Scene("Overrides", "Preset: Tiny", PLAYERS,
                "The sword and shield are about half size and fully on screen. Click: a slow swing that moves only a little.",
                HandPresets.TINY::applyToMain).hands(sword, shield));
        s.add(new Scene("Overrides", "Preset: Legacy", PLAYERS,
                "The sword is a little smaller, higher, closer and nearer the middle, turned slightly. Attack: no cooldown dip.",
                HandPresets.LEGACY::applyToMain).hands(sword, shield));
        s.add(new Scene("Overrides", "Preset: Steady", PLAYERS,
                "Vanilla size. Switch items: no dip. Turn and walk: the hand neither lags nor bobs. Click: a normal swing.",
                HandPresets.STEADY::applyToMain).hands(sword, shield));
        s.add(new Scene("Overrides", "Preset: Still", PLAYERS,
                "Like Steady, but clicking doesn't swing either.",
                HandPresets.STILL::applyToMain).hands(sword, shield));
        //? if >=1.21.10 {
        s.add(new Scene("Overrides", "Menu: preset closed", PLAYERS,
                "Hand & Items page. Under Custom Hand is a dark Presets field reading Choose… in grey, with a down arrow.",
                () -> ScaleMeConfig.customHandEnabled = true).hands(sword, shield).menu(1));
        s.add(new Scene("Overrides", "Menu: preset open", PLAYERS,
                "Hand & Items page. The Presets field reads Small with an up arrow, and a gold frame runs around it and the dark "
                        + "tray below: Your Settings, a thin line, then the six presets. Small has a gold check mark at "
                        + "its right end. The hands in the preview are smaller and lower.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeState.session().presets.load(HandPresets.SMALL);
                    ScaleMeState.session().presets.open = true;
                }).hands(sword, shield).menu(1));
        s.add(new Scene("Overrides", "Menu: create button", PLAYERS,
                "Hand & Items page. Under the item picker a button reads Create Override for This Item; the picker says Uses: Main Settings.",
                () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    PreviewHeldItem.setSlot(0);
                }).hands(sword, shield).menu(1));
        s.add(new Scene("Overrides", "Menu: empty list", PLAYERS,
                "Overrides page: a note explaining item overrides and a New Override button. Reset Page is greyed out.",
                () -> ScaleMeConfig.customHandEnabled = true).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: list", PLAYERS,
                "Overrides page: Swords (sword icon, ON), Iron sword (sword icon, OFF, greyed name) and Staffs (name tag icon, ON), "
                        + "each with up and down arrows and a ✕; the first up and last down are greyed out. The preview's button "
                        + "reads Open Override: Swords and the sword in the preview is large.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                    add("Iron sword", 0.5F, new Entry(Type.ITEM, "minecraft:iron_sword")).enabled = false;
                    add("Staffs", 0.6F, new Entry(Type.NAME, "staff"));
                    PreviewHeldItem.setSlot(0);
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: Custom Hand off", PLAYERS,
                "Overrides page with Custom Hand off: the Swords row and New Override are greyed out, and hovering one says to "
                        + "turn on Custom Hand. The preview has no override button under the item picker.",
                () -> add("Swords", 1.6F, new Entry(Type.GROUP, "swords"))).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: override page", PLAYERS,
                "Overrides page with the Swords override open: a small back arrow, the name box and an ON button in one row, Applies To "
                        + "with a Swords row and a name box reading staff, + Held / + Group / + Name, then Hand Settings "
                        + "with the Presets field and Copy From Hand & Items, then the Main Hand sliders with Size 1.60. The preview "
                        + "holds a large Iron Sword and has no override button.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeState.session().openOverride = add("Swords", 1.6F, new Entry(Type.GROUP, "swords"), new Entry(Type.NAME, "staff"));
                    PreviewHeldItem.setSlot(0);
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: group picker", PLAYERS,
                "The Tools override is open with the group picker showing: a dark tray in a gold frame under the + buttons, "
                        + "with two rows of item icons. The pickaxe has a gold check mark (already added); hovering the "
                        + "sword says it is used by Swords.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    add("Swords", 1.6F, new Entry(Type.GROUP, "swords"));
                    ScaleMeState.session().openOverride = add("Tools", 0.8F, new Entry(Type.GROUP, "pickaxes"));
                    ScaleMeState.session().groupPickerOpen = true;
                    PreviewHeldItem.setSlot(1);
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: regex entries", PLAYERS,
                "The Staffs override is open with two name boxes, both with a yellow .* button: ^mage (staff|wand)$ in white "
                        + "and staff( in red. The hint under the preview says the item doesn't use this override in game.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeState.session().openOverride = add("Staffs", 0.6F, Entry.regex("^mage (staff|wand)$"), Entry.regex("staff("));
                    PreviewHeldItem.setSlot(0);
                }).hands(sword, shield).menu(2));
        s.add(new Scene("Overrides", "Menu: off-hand override", PLAYERS,
                "The Shields override is open. The preview's shield is about half size and there is no hint saying the "
                        + "item doesn't use this override.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    HandSettings settings = new HandSettings();
                    settings.offHandSamePosition = false;
                    settings.offItemSize = 0.5F;
                    ItemOverride shields = new ItemOverride("Shields", true, settings, new Entry(Type.GROUP, "shields"));
                    ItemOverrides.all().add(shields);
                    ItemOverrides.changed();
                    ScaleMeState.session().openOverride = shields;
                    PreviewHeldItem.setSlot(0);
                }).hands(sword, shield).menu(2));
        //?}
    }

    // Added below the overrides already there, with only the main-hand item size changed.
    private static ItemOverride add(String name, float size, Entry... entries) {
        HandSettings settings = new HandSettings();
        settings.mainItemSize = size;
        ItemOverride override = new ItemOverride(name, true, settings, entries);
        ItemOverrides.all().add(override);
        ItemOverrides.changed();
        return override;
    }

    //? if >=1.21.9 {
    private static void addZoneScenes(List<Scene> s) {
        Runnable everythingChanged = () -> {
            ScaleMeConfig.othersScale = 2.0F;
            ScaleMeConfig.npcScale = 2.0F;
            ScaleMeConfig.droppedItemScale = 3.0F;
            ScaleMeConfig.nameTagScale = 2.0F;
        };

        s.add(new Scene("Hypixel zones", "Lobby / SkyBlock", ZONES,
                "No limits: Dream and the NPC are twice as tall, the item is three times as large, tags are large. No chat notice.",
                everythingChanged).zone(HypixelLocation.Zone.OPEN));
        s.add(new Scene("Hypixel zones", "Minigame", ZONES,
                "Dream, the NPC, the item and all tags are normal. A chat notice with a hide link appears.",
                everythingChanged).zone(HypixelLocation.Zone.MINIGAME));
        s.add(new Scene("Hypixel zones", "Dungeon, large players", ZONES,
                "Dream is capped to normal size but keeps a large tag. The NPC, its label and the item are normal.",
                everythingChanged).zone(HypixelLocation.Zone.DUNGEON));
        s.add(new Scene("Hypixel zones", "Dungeon, small players", ZONES,
                "Dream stays small, because shrinking is allowed in Dungeons.",
                () -> ScaleMeConfig.othersScale = 0.5F).zone(HypixelLocation.Zone.DUNGEON));
        s.add(new Scene("Hypixel zones", "Camera in a lobby", ZONES,
                "No limits: the camera is 10 blocks back and 1.5 blocks to your right.", () -> {
                    ScaleMeConfig.thirdPersonDistance = 10.0F;
                    ScaleMeConfig.thirdPersonSideOffset = 1.5F;
                }).camera(BACK).zone(HypixelLocation.Zone.OPEN));
        s.add(new Scene("Hypixel zones", "Camera in a minigame", ZONES,
                "The camera is at the vanilla 4 blocks, straight behind you. A chat notice appears.", () -> {
                    ScaleMeConfig.thirdPersonDistance = 10.0F;
                    ScaleMeConfig.thirdPersonSideOffset = 1.5F;
                }).camera(BACK).zone(HypixelLocation.Zone.MINIGAME));
        s.add(new Scene("Hypixel zones", "Close camera in a dungeon", ZONES,
                "The camera stays 2 blocks back, because a closer camera is allowed, and straight behind you.", () -> {
                    ScaleMeConfig.thirdPersonDistance = 2.0F;
                    ScaleMeConfig.thirdPersonSideOffset = 1.5F;
                }).camera(BACK).zone(HypixelLocation.Zone.DUNGEON));
        s.add(new Scene("Hypixel zones", "Own size in a minigame", ZONES,
                "You stay twice as tall, because your own size is never limited.",
                () -> ScaleMeConfig.ownerScale = 2.0F).camera(BACK).zone(HypixelLocation.Zone.MINIGAME));
    }
    //?}
}
