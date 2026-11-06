package com.github.kdgaming0.scaleme.config;

import eu.midnightdust.lib.config.MidnightConfig;

@SuppressWarnings("unused")
public class ScaleMeConfig extends MidnightConfig {
    public static final String SCALE = "scale";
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
    public static Comment Items;

    @Entry(category = SCALE, isSlider = true, min = 0.1f, max = 5.0f)
    public static float droppedItemScale = 1.0f;

    @Comment(category = VIEW, centered = true)
    public static Comment viewSettings;

    @Entry(category = VIEW)
    public static PerspectiveCycle perspectiveCycle = PerspectiveCycle.VANILLA;

    @Entry(category = VIEW)
    public static ThirdPersonCrosshair thirdPersonCrosshair = ThirdPersonCrosshair.OFF;

    @Entry(category = VIEW)
    public static boolean showOwnNameTag = false;

    @Entry(category = VIEW)
    public static boolean hideOtherPlayers = false;

    public enum PerspectiveCycle {VANILLA, SKIP_FRONT, SKIP_BACK}

    public enum ThirdPersonCrosshair {OFF, BACK, FRONT, BOTH}

    @Entry(category = OTHER)
    public static boolean showHypixelNotice = true;
}
