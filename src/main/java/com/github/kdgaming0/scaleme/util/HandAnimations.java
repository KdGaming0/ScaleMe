package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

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
        if (!ScaleMeConfig.customHandEnabled) return equipProgress;
        return equipProgress * pick(hand, settings -> settings.mainEquipAnimation, settings -> settings.offEquipAnimation) / 100.0F;
    }

    public static boolean lowerAfterUse(InteractionHand hand) {
        return pick(hand, settings -> settings.mainLowerAfterUse, settings -> settings.offLowerAfterUse);
    }

    // Swing types were added in 1.21.11, so older versions have no swing style option.
    //? if >=1.21.11 {
    public static SwingAnimationType swingType(InteractionHand hand, SwingAnimationType itemDefault) {
        return switch (pick(hand, settings -> settings.mainSwingStyle, settings -> settings.offSwingStyle)) {
            case ITEM_DEFAULT -> itemDefault;
            case WHACK -> SwingAnimationType.WHACK;
            case STAB -> SwingAnimationType.STAB;
            case NONE -> SwingAnimationType.NONE;
        };
    }
    //?}

    public static float swingSpeed(InteractionHand hand) {
        return pick(hand, settings -> settings.mainSwingSpeed, settings -> settings.offSwingSpeed) / 100.0F;
    }

    // A swing speed of 0 turns the swing animation off for that hand.
    public static boolean swingHidden(InteractionHand hand) {
        return ScaleMeConfig.customHandEnabled && swingSpeed(hand) <= 0.0F;
    }

    public static boolean ignoreHaste(InteractionHand hand) {
        return pick(hand, settings -> settings.mainIgnoreHaste, settings -> settings.offIgnoreHaste);
    }

    public static boolean ignoreMiningFatigue(InteractionHand hand) {
        return pick(hand, settings -> settings.mainIgnoreMiningFatigue, settings -> settings.offIgnoreMiningFatigue);
    }

    public static float swingStrength(InteractionHand hand) {
        return pick(hand, settings -> settings.mainSwingStrength, settings -> settings.offSwingStrength) / 100.0F;
    }

    public static float swingMovement(InteractionHand hand) {
        if (pick(hand, settings -> settings.mainSwingFollowsSize, settings -> settings.offSwingFollowsSize)) {
            HandSettings settings = HandOverrides.forHand(hand);
            return hand == InteractionHand.MAIN_HAND || settings.offHandSamePosition ? settings.mainItemSize : settings.offItemSize;
        }
        return pick(hand, settings -> settings.mainSwingMovement, settings -> settings.offSwingMovement) / 100.0F;
    }

    public static boolean finishSwingBeforeRestart(InteractionHand hand) {
        return ScaleMeConfig.customHandEnabled && HandOverrides.forHand(hand).finishSwingBeforeRestart;
    }

    // The attack cooldown isn't tied to one hand, so it follows the main hand's item.
    public static boolean lowerOnAttackCooldown() {
        return !ScaleMeConfig.customHandEnabled || HandOverrides.forHand(InteractionHand.MAIN_HAND).lowerOnAttackCooldown;
    }

    public static int handSway() {
        return ScaleMeConfig.customHandEnabled ? ScaleMeConfig.handSway : 100;
    }

    public static boolean handBobbing() {
        return !ScaleMeConfig.customHandEnabled || ScaleMeConfig.handBobbing;
    }

    public static float handFov(float baseFov) {
        return ScaleMeConfig.customHandEnabled ? ScaleMeConfig.handFov : baseFov;
    }

    private static <T> T pick(InteractionHand hand, Function<HandSettings, T> main, Function<HandSettings, T> off) {
        HandSettings settings = HandOverrides.forHand(hand);
        return (hand == InteractionHand.MAIN_HAND || settings.offHandSameAnimation ? main : off).apply(settings);
    }
}
