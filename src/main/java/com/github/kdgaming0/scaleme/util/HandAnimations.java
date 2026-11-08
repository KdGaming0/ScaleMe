package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.world.InteractionHand;

//? if >=1.21.11
import net.minecraft.world.item.SwingAnimationType;

public final class HandAnimations {
    private HandAnimations() {
    }

    public static float equipStrength(InteractionHand hand) {
        int percent = usesMainHandAnimation(hand) ? ScaleMeConfig.mainEquipAnimation : ScaleMeConfig.offEquipAnimation;
        return percent / 100.0F;
    }

    public static boolean lowerAfterUse(InteractionHand hand) {
        return usesMainHandAnimation(hand) ? ScaleMeConfig.mainLowerAfterUse : ScaleMeConfig.offLowerAfterUse;
    }

    // Swing types were added in 1.21.11, so older versions have no swing style option.
    //? if >=1.21.11 {
    public static SwingAnimationType swingType(InteractionHand hand, SwingAnimationType itemDefault) {
        ScaleMeConfig.SwingStyle style = usesMainHandAnimation(hand) ? ScaleMeConfig.mainSwingStyle : ScaleMeConfig.offSwingStyle;
        return switch (style) {
            case ITEM_DEFAULT -> itemDefault;
            case WHACK -> SwingAnimationType.WHACK;
            case STAB -> SwingAnimationType.STAB;
            case NONE -> SwingAnimationType.NONE;
        };
    }
    //?}

    public static float swingSpeed(InteractionHand hand) {
        int percent = usesMainHandAnimation(hand) ? ScaleMeConfig.mainSwingSpeed : ScaleMeConfig.offSwingSpeed;
        return percent / 100.0F;
    }

    // A swing speed of 0 turns the swing animation off for that hand.
    public static boolean swingHidden(InteractionHand hand) {
        return ScaleMeConfig.customHandEnabled && swingSpeed(hand) <= 0.0F;
    }

    public static boolean ignoreHaste(InteractionHand hand) {
        return usesMainHandAnimation(hand) ? ScaleMeConfig.mainIgnoreHaste : ScaleMeConfig.offIgnoreHaste;
    }

    public static boolean ignoreMiningFatigue(InteractionHand hand) {
        return usesMainHandAnimation(hand) ? ScaleMeConfig.mainIgnoreMiningFatigue : ScaleMeConfig.offIgnoreMiningFatigue;
    }

    public static float swingStrength(InteractionHand hand) {
        int percent = usesMainHandAnimation(hand) ? ScaleMeConfig.mainSwingStrength : ScaleMeConfig.offSwingStrength;
        return percent / 100.0F;
    }

    public static float swingMovement(InteractionHand hand) {
        int percent = usesMainHandAnimation(hand) ? ScaleMeConfig.mainSwingMovement : ScaleMeConfig.offSwingMovement;
        return percent / 100.0F;
    }

    private static boolean usesMainHandAnimation(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND || ScaleMeConfig.offHandSameAnimation;
    }
}