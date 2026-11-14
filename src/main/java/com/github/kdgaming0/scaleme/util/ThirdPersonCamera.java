package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.util.Mth;

public final class ThirdPersonCamera {
    public static final float VANILLA_DISTANCE = 4.0F;
    private static final float MIN_DISTANCE = 1.0F;
    private static final float MAX_DISTANCE = 20.0F;
    private static final float ZOOM_STEP = 0.5F;
    private static float zoom;

    private ThirdPersonCamera() {
    }

    public static float distance() {
        float distance = clamp(ScaleMeConfig.thirdPersonDistance + zoom);
        return EntityScales.isLimitedZone() ? Math.min(distance, VANILLA_DISTANCE) : distance;
    }

    public static boolean isLimited() {
        return EntityScales.isLimitedZone() && ScaleMeConfig.thirdPersonDistance > VANILLA_DISTANCE;
    }

    public static void scroll(double amount) {
        float from = ScaleMeConfig.thirdPersonDistance;
        zoom = clamp(from + zoom - (float) amount * ZOOM_STEP) - from;
    }

    public static void resetZoom() {
        zoom = 0.0F;
    }

    private static float clamp(float distance) {
        return Mth.clamp(distance, MIN_DISTANCE, MAX_DISTANCE);
    }
}
