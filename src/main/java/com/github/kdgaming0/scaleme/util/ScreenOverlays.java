package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;

/**
 * The rules for the first-person fire, pumpkin and powder snow overlays. In Hypixel minigames the pumpkin and powder
 * snow overlays stay at full strength.
 */
public final class ScreenOverlays {
    private static final float FIRE_TOP = 0.2F;
    private static final float FIRE_DEPTH = 0.5F;

    public enum Preview {NONE, FIRE, PUMPKIN, POWDER_SNOW}

    private static Preview preview = Preview.NONE;

    private ScreenOverlays() {
    }

    public static float fireLower() {
        if (ScaleMeConfig.fireOverlayLower == 0) return 0.0F;
        float halfFov = (float) Math.toRadians(HandAnimations.handFov(HandPresets.VANILLA_HAND_FOV) / 2.0F);
        float outOfView = FIRE_TOP + FIRE_DEPTH * (float) Math.tan(halfFov);
        return ScaleMeConfig.fireOverlayLower / 100.0F * outOfView;
    }

    public static float fireOpacity() {
        return ScaleMeConfig.fireOverlayOpacity / 100.0F;
    }

    public static float pumpkinOpacity() {
        return limited() ? 1.0F : ScaleMeConfig.pumpkinOverlayOpacity / 100.0F;
    }

    public static float powderSnowOpacity() {
        return limited() ? 1.0F : ScaleMeConfig.powderSnowOverlayOpacity / 100.0F;
    }

    public static boolean isLimited() {
        return limited() && (ScaleMeConfig.pumpkinOverlayOpacity != 100 || ScaleMeConfig.powderSnowOverlayOpacity != 100);
    }

    private static boolean limited() {
        return HypixelLocation.zone() == HypixelLocation.Zone.MINIGAME;
    }

    public static Preview preview() {
        return preview;
    }

    public static void setPreview(Preview shown) {
        preview = shown;
    }
}
