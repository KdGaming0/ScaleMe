package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.override.ItemOverride.Entry;
import com.github.kdgaming0.scaleme.config.override.ItemOverride.Type;
import com.github.kdgaming0.scaleme.config.override.MobOverride;
import com.github.kdgaming0.scaleme.config.override.PlayerOverride;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.util.HypixelLocation;

import java.util.List;

//? if >=26.3 {
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.SwingAnimation;
//?}

import static com.github.kdgaming0.scaleme.testmod.Steps.*;
import static com.github.kdgaming0.scaleme.testmod.TestStations.*;
import static com.github.kdgaming0.scaleme.testmod.SceneHelpers.*;

// First-person hand: position, size, rotation, animations, swings, third-person held items and sword blocking.
final class HandScenes {
    private HandScenes() {}

    // First-person hand scenes. Each one turns on the custom hand settings, apart from the vanilla comparisons.
    // Spear and swing style scenes only exist where the game has them (1.21.11 and newer).
    static void add(List<Scene> s) {
        String sword = "iron_sword";
        //? if >=1.21.11
        String spear = "iron_spear";
        String shield = "shield";
        String stone = "stone";
        String pickaxe = "iron_pickaxe";

        // Position
        s.add(new Scene("Hand", "Baseline", PLAYERS,
                "Sword in the right hand, shield in the left, both in the vanilla spot. Click: a normal vanilla swing.",
                () -> {}).hands(sword, shield)
                .script(click("Click: a normal vanilla swing"), pause(20, "a normal vanilla swing")));
        s.add(new Scene("Hand", "Custom hand off", PLAYERS,
                "Every hand setting is changed but Custom Hand is off: everything looks and swings exactly like the baseline.", () -> {
                    ScaleMeConfig.handFov = 40;
                    ScaleMeConfig.mainItemSize = 2.0F;
                    ScaleMeConfig.mainItemX = 0.5F;
                    ScaleMeConfig.mainItemRoll = 90.0F;
                    ScaleMeConfig.mainSwingSpeed = 0;
                    ScaleMeConfig.handSway = 0;
                    ScaleMeConfig.handBobbing = false;
                }).hands(sword, shield)
                .script(click("Click: a vanilla swing, like the baseline"), pause(20, "a vanilla swing, like the baseline")));
        s.add(new Scene("Hand", "Hide off-hand item", PLAYERS,
                "Only the sword shows. Hold right click: the shield appears while you block and goes away when you let go.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.hideOffHandItem = true;
                }).hands(sword, shield)
                .script(holdUse(40, "Hold right-click: the shield appears while you block"), pause(30, "Let go: the shield goes away again")));
        s.add(new Scene("Hand", "Hide off-hand item, Custom Hand off", PLAYERS,
                "Hide Off-Hand Item is on but Custom Hand is off: the sword and the shield both show.",
                () -> ScaleMeConfig.hideOffHandItem = true).hands(sword, shield));
        s.add(new Scene("Hand", "Hide off-hand food", PLAYERS,
                "The sword shows and the bread doesn't. Hold right click to eat: the bread shows while you eat.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.hideOffHandItem = true;
                }).hands(sword, "bread")
                .script(holdUse(40, "Hold right-click to eat: the bread shows while you eat"), pause(30, "Let go: the bread is hidden again")));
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
                }).hands(sword, shield)
                .script(holdUse(40, "Hold right-click: the shield blocks from its vanilla spot"), pause(30, "Let go: it goes back up")));
        s.add(new Scene("Hand", "Keep position while using", PLAYERS,
                "The shield is moved up. Hold right-click: the shield blocks from the moved-up spot.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemY = 0.3F;
                    ScaleMeConfig.keepItemTransformWhileUsing = true;
                }).hands(sword, shield)
                .script(holdUse(40, "Hold right-click: the shield blocks from the moved-up spot"), pause(30, "Let go: it stays up")));
        s.add(new Scene("Hand", "Empty hand", PLAYERS,
                "Your bare right arm is larger than vanilla, higher and closer to the middle of the screen.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.emptyHandSize = 1.5F;
                    ScaleMeConfig.emptyHandX = -0.2F;
                    ScaleMeConfig.emptyHandY = 0.2F;
                }));
        s.add(new Scene("Hand", "Empty hand hidden", PLAYERS,
                "Your main hand is empty and no arm shows in first person.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.hideEmptyHand = true;
                }));
        s.add(new Scene("Hand", "Empty hand hidden, map", PLAYERS,
                "Hide Empty Hand is on, but you hold a map: both arms holding it still show.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.hideEmptyHand = true;
                }).hands("filled_map", "air"));
        s.add(new Scene("Hand", "Hand field of view", PLAYERS,
                "The sword and shield look zoomed in compared with the baseline. The world view is unchanged.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.handFov = 40;
                }).hands(sword, shield));

        // Dips
        s.add(new Scene("Hand", "No equip dip", PLAYERS,
                "Switching hotbar slots: the sword and the bread appear and disappear with no dip.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainEquipAnimation = 0;
                }).hands(sword, shield).hotbar("bread")
                .script(slot(1, "Switch to the bread: it rises with no dip"), pause(20, "No dip"), slot(0, "Switch back to the sword: no dip"), pause(20, "No dip")));
        s.add(new Scene("Hand", "No dip on attack cooldown", PLAYERS,
                "Click: the sword swings but doesn't dip down afterwards while the attack recharges.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.lowerOnAttackCooldown = false;
                }).hands(sword, shield)
                .script(click("Click: the sword swings but doesn't dip down afterwards"), pause(20, "the sword swings but doesn't dip down afterwards")));
        s.add(new Scene("Hand", "No dip after use", PLAYERS,
                "Right-click the floor with the stone in your right hand: it is placed and the hand doesn't dip.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainLowerAfterUse = false;
                }).hands(stone, shield)
                .script(look(0, 60, 10, "Look down at the floor"), use("Right-click the floor: the stone is placed and the hand doesn't dip"), pause(20, "No dip after placing"), clearPlaced("stone"), look(0, 0, 10, "Look back up")));

        // Swing style. Swing types and spears were added in 1.21.11.
        //? if >=1.21.11 {
        s.add(new Scene("Hand", "Spear, vanilla", PLAYERS,
                "Click with the spear: a vanilla stab.",
                () -> {}).hands(spear, shield)
                .script(click("Click: a vanilla stab"), pause(20, "a vanilla stab")));
        s.add(new Scene("Hand", "Whack style", PLAYERS,
                "Click with the spear: it swings like a sword instead of stabbing.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStyle = ScaleMeConfig.SwingStyle.WHACK;
                }).hands(spear, shield)
                .script(click("Click: the spear swings like a sword instead of stabbing"), pause(20, "the spear swings like a sword instead of stabbing")));
        s.add(new Scene("Hand", "Stab style", PLAYERS,
                "Click with the sword: it stabs forward like a spear instead of swinging.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStyle = ScaleMeConfig.SwingStyle.STAB;
                }).hands(sword, shield)
                .script(click("Click: the sword stabs forward like a spear"), pause(20, "the sword stabs forward like a spear")));
        s.add(new Scene("Hand", "No swing style", PLAYERS,
                "Click with the sword: it doesn't swing at all, and hits still land.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStyle = ScaleMeConfig.SwingStyle.NONE;
                }).hands(sword, shield)
                .script(click("Click: the sword doesn't swing at all"), pause(20, "the sword doesn't swing at all")));
        //?}

        // Swing timing
        s.add(new Scene("Hand", "Slow swing", PLAYERS,
                "Click: the swing takes about twice as long and plays smoothly, without jumps.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingSpeed = 50;
                }).hands(sword, shield)
                .script(click("Click: the swing takes about twice as long, smoothly"), pause(30, "Slow, smooth swing")));
        // From 26.3 some mods start a swing on the swing state itself, skipping LivingEntity.swing.
        //? if >=26.3 {
        s.add(new Scene("Hand", "Slow swing, started by another mod", PLAYERS,
                "A swing started the way another mod would: it takes about twice as long, like a clicked one. The log has no SMOKE PROBLEM lines.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingSpeed = 50;
                }).hands(sword, shield)
                .script(run(30, "The sword swings by itself, about twice as long as normal", HandScenes::swingDirectly)));
        //?}
        s.add(new Scene("Hand", "Swing off", PLAYERS,
                "Click: the sword doesn't move at all. Hitting still works.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingSpeed = 0;
                }).hands(sword, shield)
                .script(click("Click: the sword doesn't move at all"), pause(20, "the sword doesn't move at all")));
        // Before 26.3 both hands share one swing, so the off hand can only take over in the second half of a swing.
        s.add(new Scene("Hand", "Finish swing, other hand", PLAYERS,
                //? if >=26.3 {
                "Click fast: each slow sword swing finishes before the next starts. Right-click the floor mid-swing: the left hand still swings.",
                //?} else
                //"Click fast: each slow sword swing finishes before the next starts. Right-click the floor late in a swing: the left hand takes over and swings.",
                () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.repeatedSwings = ScaleMeConfig.RepeatedSwings.FINISH_FIRST;
                    ScaleMeConfig.mainSwingSpeed = 25;
                }).hands(sword, stone)
                .script(clicks(4, 5, "Click fast: each slow swing finishes before the next starts"), pause(40, "Each swing finished first"), look(0, 60, 10, "Look down at the floor"), clicks(1, 8, "Click to start a slow swing"), use("Right-click the floor during the swing: the left hand still swings"), pause(30, "The left hand swung"), clearPlaced("stone"), look(0, 0, 10, "Look back up")));
        s.add(new Scene("Hand", "First swing only", PLAYERS,
                "Hold left click on the floor: the pickaxe swings once, comes back up and stays still while it keeps breaking blocks, until you let go (Home rebuilds them). Click fast in the air instead: every click swings as normal.",
                () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.repeatedSwings = ScaleMeConfig.RepeatedSwings.FIRST_SWING_ONLY;
                }).hands(pickaxe, shield)
                .script(look(0, 60, 10, "Look down at the floor"), holdAttack(60, "Hold left click on the floor: the pickaxe swings once, then stays still while it breaks blocks"), pause(10, "Let go: the next click swings again"), repairFloor(), look(0, 0, 10, "Look back up"), clicks(4, 6, "Click fast in the air: every click swings as normal"), pause(20, "Normal swings")));
        s.add(new Scene("Hand", "Hold at bottom", PLAYERS,
                "Hold left click on the floor: the pickaxe swings down once and stays down while it keeps breaking blocks, until you let go (Home rebuilds them). Click fast in the air instead: every click swings as normal.",
                () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.repeatedSwings = ScaleMeConfig.RepeatedSwings.HOLD_AT_BOTTOM;
                }).hands(pickaxe, shield)
                .script(look(0, 60, 10, "Look down at the floor"), holdAttack(60, "Hold left click on the floor: the pickaxe swings down once and stays down while it breaks blocks"), pause(10, "Let go: the pickaxe comes back up"), repairFloor(), look(0, 0, 10, "Look back up"), clicks(4, 6, "Click fast in the air: every click swings as normal"), pause(20, "Normal swings")));
        s.add(new Scene("Hand", "Haste and Fatigue, vanilla", PLAYERS,
                "With Haste and Mining Fatigue, click: the swing is faster than normal, because Haste wins.",
                () -> {}).hands(sword, shield).effects("haste", "mining_fatigue")
                .script(click("Click: faster than normal, because Haste wins"), pause(20, "faster than normal, because Haste wins")));
        s.add(new Scene("Hand", "Ignore Haste with Fatigue", PLAYERS,
                "With Haste and Mining Fatigue, click: the swing is normal speed, neither faster nor slowed by Fatigue.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainIgnoreHaste = true;
                }).hands(sword, shield).effects("haste", "mining_fatigue")
                .script(click("Click: normal speed, neither faster nor slower"), pause(20, "normal speed, neither faster nor slower")));
        s.add(new Scene("Hand", "Mining Fatigue, vanilla", PLAYERS,
                "With Mining Fatigue, click: the swing is clearly slower than normal.",
                () -> {}).hands(sword, shield).effects("mining_fatigue")
                .script(click("Click: clearly slower than normal"), pause(30, "A slow swing")));
        s.add(new Scene("Hand", "Ignore Mining Fatigue", PLAYERS,
                "With Mining Fatigue, click: the swing is normal speed.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainIgnoreMiningFatigue = true;
                }).hands(sword, shield).effects("mining_fatigue")
                .script(click("Click: normal speed"), pause(20, "normal speed")));

        // Swing shape
        s.add(new Scene("Hand", "No swing turn", PLAYERS,
                "Click: the sword moves forward and back without turning.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStrength = 0;
                }).hands(sword, shield)
                .script(click("Click: the sword moves forward and back without turning"), pause(20, "the sword moves forward and back without turning")));
        s.add(new Scene("Hand", "No swing movement", PLAYERS,
                "Click: the sword turns in place without moving.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingMovement = 0;
                }).hands(sword, shield)
                .script(click("Click: the sword turns in place without moving"), pause(20, "the sword turns in place without moving")));
        s.add(new Scene("Hand", "Swing follows size", PLAYERS,
                "The sword is half size. Click: it moves only half as far across the screen; the turn is unchanged.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemSize = 0.5F;
                    ScaleMeConfig.mainSwingFollowsSize = true;
                    ScaleMeConfig.mainSwingMovement = 200;
                }).hands(sword, shield)
                .script(click("Click: it moves only half as far across the screen; the turn is unchanged"), pause(20, "it moves only half as far across the screen; the turn is unchanged")));
        s.add(new Scene("Hand", "Strong swing", PLAYERS,
                "Click: the sword turns about twice as far as vanilla, with the same timing.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStrength = 200;
                }).hands(sword, shield)
                .script(click("Click: the sword turns about twice as far, same timing"), pause(20, "the sword turns about twice as far, same timing")));
        s.add(new Scene("Hand", "Advanced swing, vanilla values", PLAYERS,
                "Advanced Swing is on with every value at its default, and Swing Strength is 0 but hidden. Click: a normal vanilla swing.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainAdvancedSwing = true;
                    ScaleMeConfig.mainSwingStrength = 0;
                    ScaleMeConfig.mainSwingMovement = 0;
                }).hands(sword, shield)
                .script(click("Click: a normal vanilla swing"), pause(20, "a normal vanilla swing")));
        s.add(new Scene("Hand", "Advanced swing, pitch only", PLAYERS,
                "Click: the sword only tilts forward, with no sideways turn or twist, and doesn't move across the screen.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainAdvancedSwing = true;
                    ScaleMeConfig.mainSwingTurnY = 0;
                    ScaleMeConfig.mainSwingTurnZ = 0;
                    ScaleMeConfig.mainSwingMoveX = 0;
                    ScaleMeConfig.mainSwingMoveY = 0;
                    ScaleMeConfig.mainSwingMoveZ = 0;
                }).hands(sword, shield)
                .script(click("Click: it only tilts forward, no sideways turn, twist or move"), pause(20, "it only tilts forward, no sideways turn, twist or move")));
        s.add(new Scene("Hand", "Advanced swing, flipped sideways", PLAYERS,
                "Click: the sword swings toward the outside of the screen instead of the middle, and moves outward.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainAdvancedSwing = true;
                    ScaleMeConfig.mainSwingTurnY = -100;
                    ScaleMeConfig.mainSwingTurnZ = -100;
                    ScaleMeConfig.mainSwingMoveX = -100;
                }).hands(sword, shield)
                .script(click("Click: it swings toward the outside of the screen and moves outward"), pause(20, "it swings toward the outside of the screen and moves outward")));
        s.add(new Scene("Hand", "Advanced swing, 1.8 angle", PLAYERS,
                "The sword is turned 45° toward the middle at rest. Click: it swings from there and stays turned after the swing.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainAdvancedSwing = true;
                    ScaleMeConfig.mainSwingTurnBack = false;
                }).hands(sword, shield)
                .script(click("Click: it swings from the turned rest and stays turned afterwards"), pause(20, "it swings from the turned rest and stays turned afterwards")));
        s.add(new Scene("Hand", "Advanced swing, straight down", PLAYERS,
                "Swing Angle is 0°. Click: the sword chops straight down instead of diagonally.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainAdvancedSwing = true;
                    ScaleMeConfig.mainSwingAngle = 0;
                }).hands(sword, shield)
                .script(click("Click: it chops straight down"), pause(20, "it chops straight down")));
        s.add(new Scene("Hand", "Advanced swing follows size", PLAYERS,
                "The sword is half size and Up / Down is 0%. Click: it moves half as far sideways and forward and not up at all; the turn is unchanged.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainItemSize = 0.5F;
                    ScaleMeConfig.mainSwingFollowsSize = true;
                    ScaleMeConfig.mainAdvancedSwing = true;
                    ScaleMeConfig.mainSwingMoveY = 0;
                }).hands(sword, shield)
                .script(click("Click: half as far sideways and forward, not up at all"), pause(20, "half as far sideways and forward, not up at all")));
        s.add(new Scene("Hand", "Off-hand advanced swing", PLAYERS,
                "Click: a normal sword swing. Right-click the floor with the stone: the left hand chops straight down, mirrored like the right hand would.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.offHandSameAnimation = false;
                    ScaleMeConfig.offAdvancedSwing = true;
                    ScaleMeConfig.offSwingAngle = 0;
                }).hands(sword, stone)
                .script(click("Click: a normal sword swing"), pause(20, "a normal sword swing"), look(0, 60, 10, "Look down at the floor"), use("Right-click the floor with the stone: the left hand chops straight down, mirrored"), pause(20, "Straight down, mirrored"), clearPlaced("stone"), look(0, 0, 10, "Look back up")));
        //? if >=1.21.11 {
        s.add(new Scene("Hand", "Stab without turn", PLAYERS,
                "Click with the spear: it stabs straight forward, with no tilt during the stab.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.mainSwingStrength = 0;
                }).hands(spear, shield)
                .script(click("Click: it stabs straight forward, with no tilt"), pause(20, "it stabs straight forward, with no tilt")));
        //?}

        // Off-hand animation, kept apart from the main hand
        s.add(new Scene("Hand", "Off-hand swing off", PLAYERS,
                "Click: the sword swings. Right-click the floor with the stone: it is placed, and the left hand doesn't swing.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.offHandSameAnimation = false;
                    ScaleMeConfig.offSwingSpeed = 0;
                }).hands(sword, stone)
                .script(click("Click: the sword swings"), pause(20, "the sword swings"), look(0, 60, 10, "Look down at the floor"), use("Right-click the floor with the stone: it is placed and the left hand doesn't swing"), pause(20, "No left-hand swing"), clearPlaced("stone"), look(0, 0, 10, "Look back up")));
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
                }).hands(sword, stone)
                .script(click("Click: a normal sword swing"), pause(20, "a normal sword swing"), look(0, 60, 10, "Look down at the floor"), use("Right-click the floor with the stone: the left hand moves with no turn and doesn't dip"), pause(20, "No turn, no dip"), clearPlaced("stone"), look(0, 0, 10, "Look back up")));
        s.add(new Scene("Hand", "Main-hand animation only", PLAYERS,
                "The main hand has a slow, strong swing, but the off hand is kept apart. Right-click the floor with the stone: a normal left-hand swing.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.offHandSameAnimation = false;
                    ScaleMeConfig.mainSwingSpeed = 50;
                    ScaleMeConfig.mainSwingStrength = 200;
                }).hands(sword, stone)
                .script(click("Click: a slow, strong sword swing"), pause(30, "Slow and strong"), look(0, 60, 10, "Look down at the floor"), use("Right-click the floor with the stone: a normal left-hand swing"), pause(20, "Normal left-hand swing"), clearPlaced("stone"), look(0, 0, 10, "Look back up")));

        // Movement
        s.add(new Scene("Hand", "No sway", PLAYERS,
                "Turn quickly: the hand stays fixed on screen instead of lagging behind.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.handSway = 0;
                }).hands(sword, shield)
                .script(turn(90, 8, "Turn quickly right: the hand stays fixed on screen"), pause(15, "No lag"), turn(-90, 8, "Turn quickly back: the hand stays fixed"), pause(15, "No lag")));
        s.add(new Scene("Hand", "No bobbing", PLAYERS,
                "Walk: the hand doesn't bob, but the view still does.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.handBobbing = false;
                }).hands(sword, shield)
                .script(walk(40, "Walk forward: the hand doesn't bob, but the view does"), walkBack(40, "Walk back: still no hand bobbing")));

        // Third-person held items, at the station where MumboJumbo, an NPC and a husk hold a sword and a shield.
        s.add(new Scene("Hand", "Held items, Custom Hand off", HELD_ITEMS,
                "Held Item Size is 2 but Custom Hand is off: every sword and shield, yours included, is normal size.",
                () -> ScaleMeConfig.heldItemSize = 2.0F).hands(sword, shield).camera(BACK));
        s.add(new Scene("Hand", "Held item size", HELD_ITEMS,
                "Every sword and shield, yours included, is twice as big and still held at the grip. Press F5 to first "
                        + "person: your sword and shield are normal.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.heldItemSize = 2.0F;
                }).hands(sword, shield).camera(BACK)
                .script(pause(40, "Back view: every sword and shield is twice as big, yours too"), camera(net.minecraft.client.CameraType.FIRST_PERSON, "First person"), pause(40, "Your own sword and shield are normal size here"), camera(BACK, "Back view again")));
        s.add(new Scene("Hand", "Held item swing", HELD_ITEMS,
                "Held Item Size is 2. Your twice-as-big sword swings from your hand's grip, not from its middle.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.heldItemSize = 2.0F;
                }).hands(sword, shield).camera(BACK)
                .script(clicks(3, 15, "Click: the big sword swings from the grip and stays in your hand"),
                        pause(20, "Back at rest in your hand")));
        s.add(new Scene("Hand", "Separate held item sizes", HELD_ITEMS,
                "Yours are half size, MumboJumbo's twice, the NPC's three times and the husk's one and a half times.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.splitHeldItemSize = true;
                    ScaleMeConfig.ownerHeldItemSize = 0.5F;
                    ScaleMeConfig.othersHeldItemSize = 2.0F;
                    ScaleMeConfig.npcHeldItemSize = 3.0F;
                    ScaleMeConfig.mobHeldItemSize = 1.5F;
                }).hands(sword, shield).camera(BACK));
        s.add(new Scene("Hand", "Held item override", HELD_ITEMS,
                "A Swords override sets Held Item Size 3: every sword is three times as big, every shield normal. "
                        + "Hold right click to block: your shield is still normal.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    addItem("Swords", 1.0F, new Entry(Type.GROUP, "swords")).settings.heldItemSize = 3.0F;
                }).hands(sword, shield).camera(BACK)
                .script(holdUse(40, "Hold right-click to block: your shield stays normal size"), pause(20, "Let go")));
        s.add(new Scene("Hand", "Held item player override", HELD_ITEMS,
                "As before, swords are three times as big, but a player override gives MumboJumbo Held Item Size 0.5: "
                        + "his sword and shield are half size.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    addItem("Swords", 1.0F, new Entry(Type.GROUP, "swords")).settings.heldItemSize = 3.0F;
                    addPlayer("Mumbo", 1.0F, 1.0F, new PlayerOverride.Entry("MumboJumbo")).heldItemScale = 0.5F;
                }).hands(sword, shield).camera(BACK));
        s.add(new Scene("Hand", "Held item mob override", HELD_ITEMS,
                "A mob override gives husks Held Item Size 2.5: only the husk's sword and shield are bigger.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    addMob("Husks", 1.0F, new MobOverride.Entry(MobOverride.Type.TYPE, "husk")).heldItemScale = 2.5F;
                }).hands(sword, shield).camera(BACK));
        s.add(new Scene("Hand", "Held spyglass", HELD_ITEMS,
                "Held Item Size is 2. Hold right click with the spyglass, then press F5 twice to see your face: the spyglass "
                        + "at your eye is twice as big.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.heldItemSize = 2.0F;
                }).hands("spyglass", shield).camera(BACK)
                .script(camera(FRONT, "Front view: you see your face"), holdUse(60, "Hold right-click with the spyglass: the spyglass at your eye is twice as big"), camera(BACK, "Back view again")));

        addBlockingScenes(s, sword);
    }

    // The block pose is shown as if right-click were held, through the flag the menu's preview uses. A real
    // right-click still works in each scene.
    private static void addBlockingScenes(List<Scene> s, String sword) {
        Runnable blocking = () -> {
            ScaleMeConfig.customHandEnabled = true;
            ScaleMeConfig.swordBlocking = true;
            TestConfig.showBlockPose(true);
        };

        s.add(new Scene("Hand", "Sword blocking", PLAYERS,
                "The sword is in 1.8's block pose: tilted across the screen towards the middle, blade pointing up and left, "
                        + "lower than usual. Compare with 1.8.9 at FOV 70: it should match. Click: no swing.",
                blocking).hands(sword, "air").blocking(true)
                .script(click("Click: no swing while blocking"), pause(20, "no swing while blocking")));
        s.add(new Scene("Hand", "Sword blocking, right-click", PLAYERS,
                "Sword Blocking is on. Hold right-click in the air or on the floor: the 1.8 block pose, gone as soon as you let go.", () -> {
                    ScaleMeConfig.customHandEnabled = true;
                    ScaleMeConfig.swordBlocking = true;
                }).hands(sword, "air").blocking(false)
                .script(holdUse(40, "Hold right-click: the 1.8 block pose", () -> com.github.kdgaming0.scaleme.util.SwordBlocking.firstPerson(net.minecraft.world.InteractionHand.MAIN_HAND), "holding right-click doesn't show the block pose"), pause(30, "Let go: the pose is gone at once"), look(0, 60, 10, "Look down at the floor"), holdUse(40, "Hold right-click on the floor: the block pose too"), look(0, 0, 10, "Look back up")));
        s.add(new Scene("Hand", "Sword blocking, swing", PLAYERS,
                "Block pose with Swing While Blocking: click and the sword swings from the block pose and comes back to it.", () -> {
                    blocking.run();
                    ScaleMeConfig.swingWhileBlocking = true;
                }).hands(sword, "air").blocking(true)
                .script(click("Click: the sword swings from the block pose and comes back to it"), pause(20, "the sword swings from the block pose and comes back to it")));
        s.add(new Scene("Hand", "Sword blocking, small item", PLAYERS,
                "Item Size is 0.5 and moved up: the sword is in the block pose at half size, and the move up is ignored. "
                        + "Let go of right-click: the half-size sword goes back to its moved-up spot.", () -> {
                    blocking.run();
                    ScaleMeConfig.mainItemSize = 0.5F;
                    ScaleMeConfig.mainItemY = 0.3F;
                }).hands(sword, "air").blocking(true)
                .script(pause(40, "Half size in the block pose; the move up is ignored"), run(40, "Let go of right-click: the half-size sword goes back to its moved-up spot", client -> TestConfig.showBlockPose(false)), run(20, "Right-click again: the block pose", client -> TestConfig.showBlockPose(true))));
        s.add(new Scene("Hand", "Sword blocking, third person", PLAYERS,
                "Front view. Your right arm is raised forward and turned in, the sword held across your body as in 1.8. "
                        + "The arm doesn't follow your head when you look up or down.",
                blocking).hands(sword, "air").camera(FRONT).blocking(true)
                .script(look(0, -40, 20, "Look up: the blocking arm doesn't follow your head"), look(0, 40, 30, "Look down: it still doesn't"), look(0, 0, 20, "Look ahead")));
        s.add(new Scene("Hand", "Sword blocking, stick", PLAYERS,
                "Right-click held with a stick: nothing changes, because only swords block.",
                blocking).hands("stick", "air").blocking(false));
        s.add(new Scene("Hand", "Sword blocking, override Always", PLAYERS,
                "An item override sets the stick to Always: the stick is in the block pose.", () -> {
                    blocking.run();
                    addItem("Sticks", 1.0F, new Entry(Type.ITEM, "minecraft:stick")).settings.blockPose = ScaleMeConfig.BlockPose.ALWAYS;
                }).hands("stick", "air").blocking(true));
        s.add(new Scene("Hand", "Sword blocking, override Never", PLAYERS,
                "An item override sets swords to Never: the sword stays in its normal spot.", () -> {
                    blocking.run();
                    addItem("Swords", 1.0F, new Entry(Type.GROUP, "swords")).settings.blockPose = ScaleMeConfig.BlockPose.NEVER;
                }).hands(sword, "air").blocking(false));
        s.add(new Scene("Hand", "Sword blocking off", PLAYERS,
                "Right-click held but Sword Blocking is off: the sword stays in its normal spot.", () -> {
                    blocking.run();
                    ScaleMeConfig.swordBlocking = false;
                }).hands(sword, "air").blocking(false));
        // Hypixel can only be joined from 1.21.9 here, and lore became a text list in 1.21.5.
        //? if >=1.21.9 {
        String skyBlockSword = "diamond_shovel[lore=[\"Ability: Instant Transmission\",\"LEGENDARY DUNGEON SWORD\"]]";
        s.add(new Scene("Hand", "Sword blocking, SkyBlock sword", PLAYERS,
                "On SkyBlock, a shovel whose tooltip ends with LEGENDARY DUNGEON SWORD is in the block pose.",
                blocking).hands(skyBlockSword, "air").zone(HypixelLocation.Zone.OPEN).blocking(true));
        s.add(new Scene("Hand", "Sword blocking, SkyBlock shovel", PLAYERS,
                "On SkyBlock, a shovel whose tooltip ends with EPIC SHOVEL stays in its normal spot.",
                blocking).hands("diamond_shovel[lore=[\"EPIC SHOVEL\"]]", "air").zone(HypixelLocation.Zone.OPEN).blocking(false));
        s.add(new Scene("Hand", "Sword blocking, sword lore off Hypixel", PLAYERS,
                "Off Hypixel, the same SWORD tooltip on a shovel is ignored: the shovel stays in its normal spot.",
                blocking).hands(skyBlockSword, "air").blocking(false));
        Runnable vanillaBlocking = () -> {
            blocking.run();
            ScaleMeConfig.blockPose = ScaleMeConfig.BlockPose.VANILLA_SWORDS;
        };
        s.add(new Scene("Hand", "Sword blocking, Vanilla Swords on SkyBlock sword", PLAYERS,
                "On SkyBlock with Vanilla Swords, a shovel whose tooltip ends with LEGENDARY DUNGEON SWORD stays in its normal spot.",
                vanillaBlocking).hands(skyBlockSword, "air").zone(HypixelLocation.Zone.OPEN).blocking(false));
        s.add(new Scene("Hand", "Sword blocking, Vanilla Swords on sword", PLAYERS,
                "On SkyBlock with Vanilla Swords, a vanilla sword is still in the block pose.",
                vanillaBlocking).hands(sword, "air").zone(HypixelLocation.Zone.OPEN).blocking(true));
        //?}
    }

    //? if >=26.3 {
    // Starts a swing on the player's swing state, as a mod does when it wants a swing without sending a packet.
    private static void swingDirectly(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null) return;
        SwingAnimation animation = SwingAnimation.DEFAULT;
        try {
            Field field = LivingEntity.class.getDeclaredField("swingState");
            field.setAccessible(true);
            ((LivingEntity.SwingState) field.get(player))
                    .startIfAble(InteractionHand.MAIN_HAND, animation, animation.duration());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        LivingEntity.SwingDescription swing = player.getCurrentSwing();
        int expected = animation.duration() * 2;
        if (swing == null || swing.durationTicks() != expected)
            TestSmoke.problem("direct swing: {} ticks, expected {}", swing == null ? "no swing" : swing.durationTicks(), expected);
    }
    //?}
}
