package com.github.kdgaming0.scaleme.config;

import com.github.kdgaming0.scaleme.ScaleMe;
import eu.midnightdust.lib.config.MidnightConfig;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public class ScaleMeConfig extends MidnightConfig {
    public static final String SCALE = "scale";
    public static final String HAND = "hand";
    public static final String VIEW = "view";
    public static final String OTHER = "other";

    @Comment(category = SCALE, centered = true)
    public static Comment avatarScale;

    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float ownerScale = 1.0f;

    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float othersScale = 1.0f;

    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float npcScale = 1.0f;

    @Comment(category = SCALE, centered = true)
    public static Comment mobSize;

    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float hostileMobScale = 1.0f;

    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float neutralMobScale = 1.0f;

    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float passiveMobScale = 1.0f;

    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float bossMobScale = 1.0f;

    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float otherEntityScale = 1.0f;

    @Comment(category = SCALE, centered = true)
    public static Comment nameTags;

    @Entry(category = SCALE)
    public static boolean moveNameTagWithScale = true;

    @Entry(category = SCALE)
    public static boolean splitNameTagScale = false;

    @Condition(requiredOption = "splitNameTagScale", requiredValue = "false")
    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float nameTagScale = 1.0f;

    @Condition(requiredOption = "splitNameTagScale", requiredValue = "true")
    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float ownerNameTagScale = 1.0f;

    @Condition(requiredOption = "splitNameTagScale", requiredValue = "true")
    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float othersNameTagScale = 1.0f;

    @Condition(requiredOption = "splitNameTagScale", requiredValue = "true")
    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float npcNameTagScale = 1.0f;

    @Condition(requiredOption = "splitNameTagScale", requiredValue = "true")
    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float armorStandNameTagScale = 1.0f;

    @Condition(requiredOption = "splitNameTagScale", requiredValue = "true")
    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float itemNameTagScale = 1.0f;

    @Condition(requiredOption = "splitNameTagScale", requiredValue = "true")
    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float otherNameTagScale = 1.0f;

    @Comment(category = SCALE, centered = true)
    public static Comment nameTagLook;

    @Entry(category = SCALE, isSlider = true, min = 0, max = 400)
    public static int nameTagBackground = 100;

    @Entry(category = SCALE)
    public static boolean nameTagShadow = false;

    @Entry(category = SCALE)
    public static boolean nameTagsThroughWalls = true;

    @Entry(category = SCALE)
    public static OwnNameTag showOwnNameTag = OwnNameTag.OFF;

    @Entry(category = SCALE, isSlider = true, min = 1, max = 64)
    public static int nameTagMaxDistance = 64;

    @Entry(category = SCALE)
    public static boolean splitNameTagDistanceSize = false;

    @Condition(requiredOption = "splitNameTagDistanceSize", requiredValue = "false")
    @Entry(category = SCALE, isSlider = true, min = 0, max = 100)
    public static int nameTagDistanceSize = 0;

    @Condition(requiredOption = "splitNameTagDistanceSize", requiredValue = "true")
    @Entry(category = SCALE, isSlider = true, min = 0, max = 100)
    public static int ownerTagDistanceSize = 0;

    @Condition(requiredOption = "splitNameTagDistanceSize", requiredValue = "true")
    @Entry(category = SCALE, isSlider = true, min = 0, max = 100)
    public static int othersTagDistanceSize = 0;

    @Condition(requiredOption = "splitNameTagDistanceSize", requiredValue = "true")
    @Entry(category = SCALE, isSlider = true, min = 0, max = 100)
    public static int npcTagDistanceSize = 0;

    @Condition(requiredOption = "splitNameTagDistanceSize", requiredValue = "true")
    @Entry(category = SCALE, isSlider = true, min = 0, max = 100)
    public static int otherTagDistanceSize = 0;

    @Condition(requiredOption = "splitNameTagDistanceSize", requiredValue = "true")
    @Entry(category = SCALE, isSlider = true, min = 0, max = 100)
    public static int armorStandTagDistanceSize = 0;

    @Condition(requiredOption = "splitNameTagDistanceSize", requiredValue = "true")
    @Entry(category = SCALE, isSlider = true, min = 0, max = 100)
    public static int itemTagDistanceSize = 0;

    @Comment(category = SCALE, centered = true)
    public static Comment Items;

    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float droppedItemScale = 1.0f;

    @Entry(category = SCALE)
    public static boolean droppedItemSpin = true;

    @Condition(requiredOption = "droppedItemSpin", requiredValue = "true")
    @Entry(category = SCALE, isSlider = true, min = 0, max = 300)
    public static int droppedItemSpinSpeed = 100;

    @Entry(category = SCALE)
    public static boolean droppedItemBobbing = true;

    @Entry(category = SCALE)
    public static boolean droppedItemsLieFlat = false;

    @Comment(category = HAND, centered = true)
    public static Comment handGeneral;

    @Entry(category = HAND)
    public static boolean customHandEnabled = false;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND)
    public static boolean hideOffHandItem = false;

    @Comment(category = HAND, centered = true)
    public static Comment mainHand;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND, isSlider = true, min = 0.1f, max = 3.0f)
    public static float mainItemSize = 1.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND, isSlider = true, min = -1.0f, max = 1.0f)
    public static float mainItemX = 0.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND, isSlider = true, min = -1.0f, max = 1.0f)
    public static float mainItemY = 0.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND, isSlider = true, min = -1.0f, max = 1.0f)
    public static float mainItemZ = 0.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND, isSlider = true, min = -180.0f, max = 180.0f, precision = 1)
    public static float mainItemPitch = 0.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND, isSlider = true, min = -180.0f, max = 180.0f, precision = 1)
    public static float mainItemYaw = 0.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND, isSlider = true, min = -180.0f, max = 180.0f, precision = 1)
    public static float mainItemRoll = 0.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND)
    public static boolean keepItemTransformWhileUsing = false;

    @Comment(category = HAND, centered = true)
    public static Comment offHand;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND)
    public static boolean offHandSamePosition = true;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSamePosition", requiredValue = "false")
    @Entry(category = HAND, isSlider = true, min = 0.1f, max = 3.0f)
    public static float offItemSize = 1.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSamePosition", requiredValue = "false")
    @Entry(category = HAND, isSlider = true, min = -1.0f, max = 1.0f)
    public static float offItemX = 0.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSamePosition", requiredValue = "false")
    @Entry(category = HAND, isSlider = true, min = -1.0f, max = 1.0f)
    public static float offItemY = 0.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSamePosition", requiredValue = "false")
    @Entry(category = HAND, isSlider = true, min = -1.0f, max = 1.0f)
    public static float offItemZ = 0.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSamePosition", requiredValue = "false")
    @Entry(category = HAND, isSlider = true, min = -180.0f, max = 180.0f, precision = 1)
    public static float offItemPitch = 0.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSamePosition", requiredValue = "false")
    @Entry(category = HAND, isSlider = true, min = -180.0f, max = 180.0f, precision = 1)
    public static float offItemYaw = 0.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSamePosition", requiredValue = "false")
    @Entry(category = HAND, isSlider = true, min = -180.0f, max = 180.0f, precision = 1)
    public static float offItemRoll = 0.0f;

    @Comment(category = HAND, centered = true)
    public static Comment emptyHand;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND)
    public static boolean hideEmptyHand = false;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND, isSlider = true, min = 0.1f, max = 3.0f)
    public static float emptyHandSize = 1.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND, isSlider = true, min = -1.0f, max = 1.0f)
    public static float emptyHandX = 0.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND, isSlider = true, min = -1.0f, max = 1.0f)
    public static float emptyHandY = 0.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND, isSlider = true, min = -1.0f, max = 1.0f)
    public static float emptyHandZ = 0.0f;

    @Comment(category = HAND, centered = true)
    public static Comment handView;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND, isSlider = true, min = 30, max = 110)
    public static int handFov = 70;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND, isSlider = true, min = 0, max = 100)
    public static int handSway = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND)
    public static boolean handBobbing = true;

    @Comment(category = HAND, centered = true)
    public static Comment mainHandAnimation;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND, isSlider = true, min = 0, max = 100)
    public static int mainEquipAnimation = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND)
    public static boolean lowerOnAttackCooldown = true;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND)
    public static boolean mainLowerAfterUse = true;

    // Swing types were added in 1.21.11.
    //? if >=1.21.11 {
    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND)
    public static SwingStyle mainSwingStyle = SwingStyle.ITEM_DEFAULT;
    //?}

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND, isSlider = true, min = 0, max = 300)
    public static int mainSwingSpeed = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND)
    public static boolean mainIgnoreHaste = false;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND)
    public static boolean mainIgnoreMiningFatigue = false;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND)
    public static boolean mainAdvancedSwing = false;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "mainAdvancedSwing", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = -200, max = 200)
    public static int mainSwingTurnX = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "mainAdvancedSwing", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = -200, max = 200)
    public static int mainSwingTurnY = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "mainAdvancedSwing", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = -200, max = 200)
    public static int mainSwingTurnZ = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "mainAdvancedSwing", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = -200, max = 200)
    public static int mainSwingMoveX = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "mainAdvancedSwing", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = -200, max = 200)
    public static int mainSwingMoveY = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "mainAdvancedSwing", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = -200, max = 200)
    public static int mainSwingMoveZ = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "mainAdvancedSwing", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = -180, max = 180)
    public static int mainSwingAngle = 45;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "mainAdvancedSwing", requiredValue = "true")
    @Entry(category = HAND)
    public static boolean mainSwingTurnBack = true;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "mainAdvancedSwing", requiredValue = "false")
    @Entry(category = HAND, isSlider = true, min = 0, max = 200)
    public static int mainSwingStrength = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND)
    public static boolean mainSwingFollowsSize = false;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "mainSwingFollowsSize", requiredValue = "false")
    @Condition(requiredOption = "mainAdvancedSwing", requiredValue = "false")
    @Entry(category = HAND, isSlider = true, min = 0, max = 200)
    public static int mainSwingMovement = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND)
    public static RepeatedSwings repeatedSwings = RepeatedSwings.RESTART;

    @Comment(category = HAND, centered = true)
    public static Comment offHandAnimation;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND)
    public static boolean offHandSameAnimation = true;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Entry(category = HAND, isSlider = true, min = 0, max = 100)
    public static int offEquipAnimation = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Entry(category = HAND)
    public static boolean offLowerAfterUse = true;

    //? if >=1.21.11 {
    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Entry(category = HAND)
    public static SwingStyle offSwingStyle = SwingStyle.ITEM_DEFAULT;
    //?}

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Entry(category = HAND, isSlider = true, min = 0, max = 300)
    public static int offSwingSpeed = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Entry(category = HAND)
    public static boolean offIgnoreHaste = false;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Entry(category = HAND)
    public static boolean offIgnoreMiningFatigue = false;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Entry(category = HAND)
    public static boolean offAdvancedSwing = false;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Condition(requiredOption = "offAdvancedSwing", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = -200, max = 200)
    public static int offSwingTurnX = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Condition(requiredOption = "offAdvancedSwing", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = -200, max = 200)
    public static int offSwingTurnY = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Condition(requiredOption = "offAdvancedSwing", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = -200, max = 200)
    public static int offSwingTurnZ = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Condition(requiredOption = "offAdvancedSwing", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = -200, max = 200)
    public static int offSwingMoveX = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Condition(requiredOption = "offAdvancedSwing", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = -200, max = 200)
    public static int offSwingMoveY = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Condition(requiredOption = "offAdvancedSwing", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = -200, max = 200)
    public static int offSwingMoveZ = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Condition(requiredOption = "offAdvancedSwing", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = -180, max = 180)
    public static int offSwingAngle = 45;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Condition(requiredOption = "offAdvancedSwing", requiredValue = "true")
    @Entry(category = HAND)
    public static boolean offSwingTurnBack = true;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Condition(requiredOption = "offAdvancedSwing", requiredValue = "false")
    @Entry(category = HAND, isSlider = true, min = 0, max = 200)
    public static int offSwingStrength = 100;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Entry(category = HAND)
    public static boolean offSwingFollowsSize = false;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "offHandSameAnimation", requiredValue = "false")
    @Condition(requiredOption = "offSwingFollowsSize", requiredValue = "false")
    @Condition(requiredOption = "offAdvancedSwing", requiredValue = "false")
    @Entry(category = HAND, isSlider = true, min = 0, max = 200)
    public static int offSwingMovement = 100;

    @Comment(category = HAND, centered = true)
    public static Comment swordBlockingTitle;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND)
    public static boolean swordBlocking = false;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "swordBlocking", requiredValue = "true")
    @Entry(category = HAND)
    public static BlockPose blockPose = BlockPose.AUTO;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "swordBlocking", requiredValue = "true")
    @Entry(category = HAND)
    public static boolean swingWhileBlocking = false;

    @Comment(category = HAND, centered = true)
    public static Comment thirdPersonItems;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Entry(category = HAND)
    public static boolean splitHeldItemSize = false;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "splitHeldItemSize", requiredValue = "false")
    @Entry(category = HAND, isSlider = true, min = 0.1f, max = 3.0f)
    public static float heldItemSize = 1.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "splitHeldItemSize", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = 0.1f, max = 3.0f)
    public static float ownerHeldItemSize = 1.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "splitHeldItemSize", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = 0.1f, max = 3.0f)
    public static float othersHeldItemSize = 1.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "splitHeldItemSize", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = 0.1f, max = 3.0f)
    public static float npcHeldItemSize = 1.0f;

    @Condition(requiredOption = "customHandEnabled", requiredValue = "true", visibleButLocked = true)
    @Condition(requiredOption = "splitHeldItemSize", requiredValue = "true")
    @Entry(category = HAND, isSlider = true, min = 0.1f, max = 3.0f)
    public static float mobHeldItemSize = 1.0f;

    @Comment(category = VIEW, centered = true)
    public static Comment viewSettings;

    @Entry(category = VIEW)
    public static PerspectiveCycle perspectiveCycle = PerspectiveCycle.VANILLA;

    @Entry(category = VIEW)
    public static ThirdPersonCrosshair thirdPersonCrosshair = ThirdPersonCrosshair.OFF;

    @Entry(category = VIEW, isSlider = true, min = 1.0f, max = 20.0f)
    public static float thirdPersonDistance = 4.0f;

    @Entry(category = VIEW)
    public static boolean scrollZoom = true;

    @Entry(category = VIEW)
    public static HideOtherPlayers hideOtherPlayersMode = HideOtherPlayers.OFF;

    @Condition(requiredOption = "hideOtherPlayersMode", requiredValue = "WITHIN")
    @Entry(category = VIEW, isSlider = true, min = 1, max = 64)
    public static int hideOtherPlayersDistance = 8;

    // The SkyBlock area filter only exists where Hypixel's location is known, 1.21.9 and newer. Hidden from the
    // classic menu, since the live menu shows it only while you are on SkyBlock.
    //? if >=1.21.9 {
    @Hidden
    @Entry(category = VIEW)
    public static boolean hideOnlyInChosenAreas = false;

    @Hidden
    @Entry(category = VIEW)
    public static List<String> hideInSkyblockAreas = new ArrayList<>();
    //?}

    @Entry(category = VIEW)
    public static HiddenPlayerParticles hiddenPlayerParticles = HiddenPlayerParticles.THEIRS;

    @Comment(category = VIEW, centered = true)
    public static Comment overlays;

    @Entry(category = VIEW, isSlider = true, min = 0, max = 100)
    public static int fireOverlayLower = 0;

    @Entry(category = VIEW, isSlider = true, min = 0, max = 100)
    public static int fireOverlayOpacity = 100;

    @Entry(category = VIEW, isSlider = true, min = 0, max = 100)
    public static int pumpkinOverlayOpacity = 100;

    @Entry(category = VIEW, isSlider = true, min = 0, max = 100)
    public static int powderSnowOverlayOpacity = 100;

    @Entry(category = VIEW, isSlider = true, min = 0, max = 100)
    public static int portalOverlayOpacity = 100;

    @Entry(category = VIEW, isSlider = true, min = 0, max = 100)
    public static int underwaterOverlayOpacity = 100;

    @Entry(category = VIEW, isSlider = true, min = 0, max = 100)
    public static int spyglassOverlayOpacity = 100;

    @Entry(category = VIEW, isSlider = true, min = 0, max = 200)
    public static int totemAnimationSize = 100;

    @Entry(category = VIEW, isSlider = true, min = 10, max = 200)
    public static int totemAnimationDuration = 100;

    @Entry(category = VIEW, isSlider = true, min = -100, max = 100)
    public static int totemAnimationHeight = 0;

    public enum OwnNameTag {
        OFF, THIRD_PERSON, INVENTORY, BOTH;

        public boolean inThirdPerson() {
            return this == THIRD_PERSON || this == BOTH;
        }

        public boolean inInventory() {
            return this == INVENTORY || this == BOTH;
        }
    }

    public enum PerspectiveCycle {VANILLA, SKIP_FRONT, SKIP_BACK}

    public enum ThirdPersonCrosshair {OFF, BACK, FRONT, BOTH}

    public enum HideOtherPlayers {OFF, EVERYWHERE, WITHIN}

    public enum HiddenPlayerParticles {SHOW, THEIRS, NEARBY}

    public enum BlockPose {AUTO, VANILLA_SWORDS, ALWAYS, NEVER}

    public enum RepeatedSwings {RESTART, FINISH_FIRST, FIRST_SWING_ONLY, HOLD_AT_BOTTOM}

    //? if >=1.21.11
    public enum SwingStyle {ITEM_DEFAULT, WHACK, STAB, NONE}

    // Hypixel code only exists on 1.21.9 and newer, so older versions have no Hypixel category.
    //? if >=1.21.9 {
    @Entry(category = OTHER)
    public static boolean showHypixelNotice = true;

    // The SkyBlock areas visited so far, offered in the area filter. Other, so share codes leave it out.
    @Hidden
    @Entry(category = OTHER)
    public static List<String> seenSkyblockAreas = new ArrayList<>();
    //?}

    @Hidden
    @Entry(category = OTHER)
    public static boolean modEnabled = true;

    @Hidden
    @Entry(category = OTHER)
    public static boolean showUpdateNotice = false;

    @Hidden
    @Entry(category = OTHER)
    public static boolean showWelcomeNotice = true;

    @Hidden
    @Entry(category = OTHER)
    public static int noticeShown = 0;

    public static boolean customHandActive() {
        return modEnabled && customHandEnabled;
    }

    @Override
    public Path getJsonFilePath() {
        return ConfigFiles.file("settings");
    }

    /**
     * Saves what is typed into MidnightLib's menu for Scale Me, the way its Done button does.
     */
    public static void saveMenuValues() {
        entries.values().forEach(info -> {
            if (ScaleMe.MOD_ID.equals(info.modid)) info.updateFieldValue();
        });
        write(ScaleMe.MOD_ID);
    }
}
