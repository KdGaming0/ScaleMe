package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.ScaleMeConfig;

public final class NameTagStyle {
    private static final int MAIN_TEXT_COLOR = -1;

    private NameTagStyle() {
    }

    public static float backgroundOpacity(float vanilla) {
        return Math.min(1.0F, vanilla * ScaleMeConfig.nameTagBackground / 100.0F);
    }

    public static boolean shadow(int textColor) {
        return ScaleMeConfig.nameTagShadow && textColor == MAIN_TEXT_COLOR;
    }

    public static boolean throughWalls() {
        return ScaleMeConfig.nameTagsThroughWalls;
    }
}
