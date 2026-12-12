package com.github.kdgaming0.scaleme.config.override;

import java.util.Locale;

/**
 * Hex color parsing, validation and preset cycling for entity and player override highlights.
 */
public final class HighlightColors {
    public static final String DEFAULT = "#55FF55";
    public static final int DEFAULT_RGB = 0x55FF55;

    private static final String[] PRESETS = {
            "#55FF55", // Green
            "#55FFFF", // Aqua
            "#FFFF55", // Yellow
            "#FFAA00", // Gold
            "#FF5555", // Red
            "#FF55FF", // Light Purple
            "#5555FF", // Blue
            "#FFFFFF"  // White
    };

    private HighlightColors() {
    }

    /**
     * Parses a 6-digit hex color with an optional leading '#', or returns -1 when invalid.
     */
    public static int parseRgb(String text) {
        if (text == null) return -1;
        String trimmed = text.trim();
        if (trimmed.startsWith("#")) trimmed = trimmed.substring(1);
        if (trimmed.length() != 6) return -1;
        int rgb = 0;
        for (int i = 0; i < 6; i++) {
            int digit = Character.digit(trimmed.charAt(i), 16);
            if (digit < 0) return -1;
            rgb = (rgb << 4) | digit;
        }
        return rgb;
    }

    public static boolean isValid(String text) {
        return parseRgb(text) >= 0;
    }

    public static String normalize(String text) {
        int rgb = parseRgb(text);
        return rgb < 0 ? DEFAULT : format(rgb);
    }

    public static String format(int rgb) {
        return String.format(Locale.ROOT, "#%06X", rgb & 0xFFFFFF);
    }

    public static int argb(String text) {
        int rgb = parseRgb(text);
        return 0xFF000000 | (rgb >= 0 ? rgb : DEFAULT_RGB);
    }

    public static String nextPreset(String current) {
        String normalized = normalize(current);
        for (int i = 0; i < PRESETS.length; i++) {
            if (PRESETS[i].equals(normalized)) return PRESETS[(i + 1) % PRESETS.length];
        }
        return PRESETS[0];
    }
}
