package com.github.kdgaming0.scaleme.preset;

import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Hand settings the player saved under a name. Saved and shared with Gson, so the fields are the file and code format.
 */
public final class UserHandPreset implements HandPreset {
    public static final int MAX_NAME_LENGTH = 32;

    public String name = "";
    public HandSettings settings = new HandSettings();
    public int handFov = HandPresets.VANILLA_HAND_FOV;
    public int handSway = 100;
    public boolean handBobbing = true;

    public UserHandPreset() {
    }

    /**
     * The given hand settings with the main settings' hand view, which only the main settings have.
     */
    public static UserHandPreset of(String name, HandSettings settings) {
        UserHandPreset preset = new UserHandPreset();
        preset.name = name;
        preset.settings = settings.copy();
        preset.handFov = ScaleMeConfig.handFov;
        preset.handSway = ScaleMeConfig.handSway;
        preset.handBobbing = ScaleMeConfig.handBobbing;
        return preset;
    }

    public static String cleanName(String name) {
        String trimmed = name == null ? "" : name.trim();
        return trimmed.length() > MAX_NAME_LENGTH ? trimmed.substring(0, MAX_NAME_LENGTH).trim() : trimmed;
    }

    @Override
    public HandSettings build() {
        return settings.copy();
    }

    @Override
    public void applyToMain() {
        build().writeToConfig();
        ScaleMeConfig.handFov = handFov;
        ScaleMeConfig.handSway = handSway;
        ScaleMeConfig.handBobbing = handBobbing;
        ScaleMeConfig.customHandEnabled = true;
    }

    @Override
    public boolean viewMatchesConfig() {
        return ScaleMeConfig.handFov == handFov && ScaleMeConfig.handSway == handSway && ScaleMeConfig.handBobbing == handBobbing;
    }

    @Override
    public Component label() {
        return Component.literal(name);
    }

    @Override
    public Component tooltip() {
        return Component.translatable("scaleme.screen.preset.own.tooltip");
    }

    // Fixes a preset read from a hand-edited file or code.
    public void repair() {
        name = cleanName(name);
        if (settings == null) settings = new HandSettings();
        settings.repair();
        handFov = Math.clamp(handFov, 30, 110);
        handSway = Math.clamp(handSway, 0, 100);
    }
}
