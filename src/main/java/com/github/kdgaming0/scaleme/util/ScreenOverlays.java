package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.preset.HandPresets;

/**
 * The rules for the first-person screen overlays and the Totem of Undying animation. In Hypixel minigames the pumpkin
 * and powder snow overlays stay at full strength.
 */
public final class ScreenOverlays {
    private static final float FIRE_TOP = 0.2F;
    private static final float FIRE_DEPTH = 0.5F;
    private static final int TOTEM_TICKS = 40;
    private static final float TOTEM_HALF_SIZE = 0.6F;

    private ScreenOverlays() {
    }

    public static float fireLower() {
        if (!ScaleMeConfig.modEnabled || ScaleMeConfig.fireOverlayLower == 0) return 0.0F;
        float outOfView = FIRE_TOP + FIRE_DEPTH * tanHalfFov();
        return ScaleMeConfig.fireOverlayLower / 100.0F * outOfView;
    }

    public static float fireOpacity() {
        return ScaleMeConfig.modEnabled ? ScaleMeConfig.fireOverlayOpacity / 100.0F : 1.0F;
    }

    public static float pumpkinOpacity() {
        return !ScaleMeConfig.modEnabled || limited() ? 1.0F : ScaleMeConfig.pumpkinOverlayOpacity / 100.0F;
    }

    public static float powderSnowOpacity() {
        return !ScaleMeConfig.modEnabled || limited() ? 1.0F : ScaleMeConfig.powderSnowOverlayOpacity / 100.0F;
    }

    public static float portalOpacity() {
        return ScaleMeConfig.modEnabled ? ScaleMeConfig.portalOverlayOpacity / 100.0F : 1.0F;
    }

    public static float underwaterOpacity() {
        return ScaleMeConfig.modEnabled ? ScaleMeConfig.underwaterOverlayOpacity / 100.0F : 1.0F;
    }

    public static float spyglassOpacity() {
        return ScaleMeConfig.modEnabled ? ScaleMeConfig.spyglassOverlayOpacity / 100.0F : 1.0F;
    }

    public static int withOpacity(int argb, float opacity) {
        int alpha = Math.round((argb >>> 24) * opacity);
        return alpha << 24 | argb & 0xFFFFFF;
    }

    public static float totemSize() {
        return ScaleMeConfig.modEnabled ? ScaleMeConfig.totemAnimationSize / 100.0F : 1.0F;
    }

    public static int totemTicks() {
        return ScaleMeConfig.modEnabled ? Math.max(1, Math.round(TOTEM_TICKS * ScaleMeConfig.totemAnimationDuration / 100.0F)) : TOTEM_TICKS;
    }

    public static boolean totemHidden(int ticksLeft, float partialTick) {
        if (!ScaleMeConfig.modEnabled) return false;
        if (ScaleMeConfig.totemAnimationSize == 0) return true;
        float progress = (totemTicks() - ticksLeft + partialTick) / totemTicks();
        return progress < 0.0F || progress >= 1.0F;
    }

    public static float totemHeight(float depth, float scale) {
        if (!ScaleMeConfig.modEnabled || ScaleMeConfig.totemAnimationHeight == 0) return 0.0F;
        float edge = Math.abs(depth) * tanHalfFov() + TOTEM_HALF_SIZE * scale * totemSize();
        return ScaleMeConfig.totemAnimationHeight / 100.0F * edge;
    }

    // Before 1.21.10 the animation is drawn flat over the screen, in GUI pixels.
    //? if <1.21.10 {
    /*public static float totemHeightOnGui(float screenHeight, float maxScale) {
        if (!ScaleMeConfig.modEnabled || ScaleMeConfig.totemAnimationHeight == 0) return 0.0F;
        float edge = screenHeight / 2.0F + TOTEM_HALF_SIZE * maxScale * totemSize();
        return ScaleMeConfig.totemAnimationHeight / 100.0F * edge;
    }
    *///?}

    private static float tanHalfFov() {
        return (float) Math.tan(Math.toRadians(HandAnimations.handFov(HandPresets.VANILLA_HAND_FOV) / 2.0F));
    }

    public static boolean isLimited() {
        return limited() && (ScaleMeConfig.pumpkinOverlayOpacity != 100 || ScaleMeConfig.powderSnowOverlayOpacity != 100);
    }

    private static boolean limited() {
        return HypixelLocation.zone() == HypixelLocation.Zone.MINIGAME;
    }
}
