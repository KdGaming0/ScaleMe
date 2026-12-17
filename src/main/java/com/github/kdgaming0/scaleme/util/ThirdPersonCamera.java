package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.client.CameraType;
import net.minecraft.util.Mth;

import java.util.function.UnaryOperator;

public final class ThirdPersonCamera {
    public static final float VANILLA_DISTANCE = 4.0F;
    private static final float MIN_DISTANCE = 1.0F;
    private static final float MAX_DISTANCE = 20.0F;
    private static final float ZOOM_STEP = 0.5F;
    private static float zoom;

    private ThirdPersonCamera() {
    }

    public static float distance() {
        if (!ScaleMeConfig.modEnabled) return VANILLA_DISTANCE;
        float distance = clamp(ScaleMeConfig.thirdPersonDistance + zoom);
        return onHypixel() ? Math.min(distance, VANILLA_DISTANCE) : distance;
    }

    public static boolean isLimited() {
        return onHypixel() && ScaleMeConfig.thirdPersonDistance > VANILLA_DISTANCE;
    }

    // A farther camera is never allowed on Hypixel, lobbies and SkyBlock included.
    private static boolean onHypixel() {
        return HypixelLocation.zone() != HypixelLocation.Zone.OFF_HYPIXEL;
    }

    public static void scroll(double amount) {
        float from = ScaleMeConfig.thirdPersonDistance;
        zoom = clamp(from + zoom - (float) amount * ZOOM_STEP) - from;
    }

    /**
     * The view F5 moves to: vanilla's next one, past the one Perspective Cycle skips. First person ends the zoom.
     */
    public static CameraType next(CameraType cycled, UnaryOperator<CameraType> cycle) {
        if (!ScaleMeConfig.modEnabled) {
            if (cycled.isFirstPerson()) resetZoom();
            return cycled;
        }
        CameraType skipped = switch (ScaleMeConfig.perspectiveCycle) {
            case VANILLA -> null;
            case SKIP_FRONT -> CameraType.THIRD_PERSON_FRONT;
            case SKIP_BACK -> CameraType.THIRD_PERSON_BACK;
        };
        CameraType shown = cycled == skipped ? cycle.apply(cycled) : cycled;
        if (shown.isFirstPerson()) resetZoom();
        return shown;
    }

    // Whether the crosshair shows in third person, seen from the front or the back.
    public static boolean showsCrosshair(boolean front) {
        if (!ScaleMeConfig.modEnabled) return false;
        return switch (ScaleMeConfig.thirdPersonCrosshair) {
            case OFF -> false;
            case BACK -> !front;
            case FRONT -> front;
            case BOTH -> true;
        };
    }

    public static void resetZoom() {
        zoom = 0.0F;
    }

    private static float clamp(float distance) {
        return Math.clamp(distance, MIN_DISTANCE, MAX_DISTANCE);
    }
}
