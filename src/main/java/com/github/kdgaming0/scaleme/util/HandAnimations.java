package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

//? if >=1.21.11
import net.minecraft.world.item.SwingAnimationType;

public final class HandAnimations {
    private HandAnimations() {
    }

    /**
     * An arm is about to be drawn holding the stack, which lags the held one while the equip animation swaps items.
     * Returns how far the arm is lowered, so each item dips by its own setting.
     */
    public static float startDrawing(InteractionHand hand, ItemStack stack, float equipProgress) {
        HandOverrides.startDrawing(hand, stack);
        if (!ScaleMeConfig.customHandActive()) return equipProgress;
        HandSettings settings = HandOverrides.forHand(hand);
        return equipProgress * (usesMain(hand, settings) ? settings.mainEquipAnimation : settings.offEquipAnimation) / 100.0F;
    }

    public static boolean lowerAfterUse(InteractionHand hand) {
        HandSettings settings = HandOverrides.forHand(hand);
        return usesMain(hand, settings) ? settings.mainLowerAfterUse : settings.offLowerAfterUse;
    }

    // Swing types were added in 1.21.11, so older versions have no swing style option.
    //? if >=1.21.11 {
    public static SwingAnimationType swingType(InteractionHand hand, SwingAnimationType itemDefault) {
        if (!ScaleMeConfig.customHandActive()) return itemDefault;
        HandSettings settings = HandOverrides.forHand(hand);
        return switch (usesMain(hand, settings) ? settings.mainSwingStyle : settings.offSwingStyle) {
            case ITEM_DEFAULT -> itemDefault;
            case WHACK -> SwingAnimationType.WHACK;
            case STAB -> SwingAnimationType.STAB;
            case NONE -> SwingAnimationType.NONE;
        };
    }
    //?}

    public static float swingSpeed(InteractionHand hand) {
        HandSettings settings = HandOverrides.forHand(hand);
        return (usesMain(hand, settings) ? settings.mainSwingSpeed : settings.offSwingSpeed) / 100.0F;
    }

    public static boolean swingHidden(InteractionHand hand) {
        return ScaleMeConfig.customHandActive() && swingSpeed(hand) <= 0.0F;
    }

    public static boolean ignoreHaste(InteractionHand hand) {
        HandSettings settings = HandOverrides.forHand(hand);
        return usesMain(hand, settings) ? settings.mainIgnoreHaste : settings.offIgnoreHaste;
    }

    public static boolean ignoreMiningFatigue(InteractionHand hand) {
        HandSettings settings = HandOverrides.forHand(hand);
        return usesMain(hand, settings) ? settings.mainIgnoreMiningFatigue : settings.offIgnoreMiningFatigue;
    }

    public static float swingStrength(InteractionHand hand) {
        HandSettings settings = HandOverrides.forHand(hand);
        return (usesMain(hand, settings) ? settings.mainSwingStrength : settings.offSwingStrength) / 100.0F;
    }

    public static float swingMovement(InteractionHand hand) {
        HandSettings settings = HandOverrides.forHand(hand);
        boolean main = usesMain(hand, settings);
        float scale = sizeMovement(hand, settings, main);
        if (scale >= 0.0F) return scale;
        return (main ? settings.mainSwingMovement : settings.offSwingMovement) / 100.0F;
    }

    public static boolean advancedSwing(InteractionHand hand) {
        if (!ScaleMeConfig.customHandActive()) return false;
        HandSettings settings = HandOverrides.forHand(hand);
        return usesMain(hand, settings) ? settings.mainAdvancedSwing : settings.offAdvancedSwing;
    }

    public static float swingTurn(InteractionHand hand, Direction.Axis axis) {
        HandSettings settings = HandOverrides.forHand(hand);
        boolean main = usesMain(hand, settings);
        return switch (axis) {
            case X -> main ? settings.mainSwingTurnX : settings.offSwingTurnX;
            case Y -> main ? settings.mainSwingTurnY : settings.offSwingTurnY;
            case Z -> main ? settings.mainSwingTurnZ : settings.offSwingTurnZ;
        } / 100.0F;
    }

    public static float swingMove(InteractionHand hand, Direction.Axis axis) {
        if (!ScaleMeConfig.customHandActive()) return 1.0F;
        HandSettings settings = HandOverrides.forHand(hand);
        boolean main = usesMain(hand, settings);
        if (!(main ? settings.mainAdvancedSwing : settings.offAdvancedSwing)) return swingMovement(hand);
        float size = sizeMovement(hand, settings, main);
        float move = switch (axis) {
            case X -> main ? settings.mainSwingMoveX : settings.offSwingMoveX;
            case Y -> main ? settings.mainSwingMoveY : settings.offSwingMoveY;
            case Z -> main ? settings.mainSwingMoveZ : settings.offSwingMoveZ;
        } / 100.0F;
        return size >= 0.0F ? move * size : move;
    }

    public static float swingAngle(InteractionHand hand) {
        HandSettings settings = HandOverrides.forHand(hand);
        return usesMain(hand, settings) ? settings.mainSwingAngle : settings.offSwingAngle;
    }

    public static boolean swingTurnBack(InteractionHand hand) {
        HandSettings settings = HandOverrides.forHand(hand);
        return usesMain(hand, settings) ? settings.mainSwingTurnBack : settings.offSwingTurnBack;
    }

    public static ScaleMeConfig.RepeatedSwings repeatedSwings(InteractionHand hand) {
        if (!ScaleMeConfig.customHandActive()) return ScaleMeConfig.RepeatedSwings.RESTART;
        return HandOverrides.forHand(hand).repeatedSwings;
    }

    private static float sizeMovement(InteractionHand hand, HandSettings settings, boolean main) {
        if (!(main ? settings.mainSwingFollowsSize : settings.offSwingFollowsSize)) return -1.0F;
        return hand == InteractionHand.MAIN_HAND || settings.offHandSamePosition ? settings.mainItemSize : settings.offItemSize;
    }

    public static boolean lowerOnAttackCooldown() {
        return !ScaleMeConfig.customHandActive() || HandOverrides.forHand(InteractionHand.MAIN_HAND).lowerOnAttackCooldown;
    }

    public static int handSway() {
        return ScaleMeConfig.customHandActive() ? ScaleMeConfig.handSway : 100;
    }

    public static boolean handBobbing() {
        return !ScaleMeConfig.customHandActive() || ScaleMeConfig.handBobbing;
    }

    public static float handFov(float baseFov) {
        return ScaleMeConfig.customHandActive() ? ScaleMeConfig.handFov : baseFov;
    }

    private static boolean usesMain(InteractionHand hand, HandSettings settings) {
        return hand == InteractionHand.MAIN_HAND || settings.offHandSameAnimation;
    }
}
