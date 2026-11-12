package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;

public final class ThirdPersonCamera {
    public static final float VANILLA_DISTANCE = 4.0F;

    private ThirdPersonCamera() {
    }

    public static float distance() {
        float distance = ScaleMeConfig.thirdPersonDistance;
        return EntityScales.isLimitedZone() ? Math.min(distance, VANILLA_DISTANCE) : distance;
    }

    public static boolean isLimited() {
        return distance() != ScaleMeConfig.thirdPersonDistance;
    }
}
