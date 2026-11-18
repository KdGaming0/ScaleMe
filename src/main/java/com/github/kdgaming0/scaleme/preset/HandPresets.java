package com.github.kdgaming0.scaleme.preset;

import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.Consumer;

/**
 * Pre-made hand settings. Loading one overwrites every value with the preset's, starting from vanilla. The hand view (FOV, sway, bobbing) is only part of the main settings.
 */
public enum HandPresets implements HandPreset {
    VANILLA(settings -> {
    }),
    SMALL(settings -> {
        settings.mainItemSize = 0.65F;
        settings.mainItemX = -0.007F;
        settings.mainItemY = 0.136F;
        settings.mainItemZ = 0.079F;
        settings.mainItemYaw = -1.4F;
        settings.mainSwingSpeed = 50;
        settings.mainSwingFollowsSize = true;
        settings.mainIgnoreHaste = true;
        settings.mainIgnoreMiningFatigue = true;
    }),
    TINY(settings -> {
        settings.mainItemSize = 0.45F;
        settings.mainItemX = 0.007F;
        settings.mainItemY = 0.176F;
        settings.mainItemZ = 0.065F;
        settings.mainItemYaw = -1.4F;
        settings.mainSwingSpeed = 50;
        settings.mainSwingFollowsSize = true;
        settings.mainIgnoreHaste = true;
        settings.mainIgnoreMiningFatigue = true;
    }),
    LEGACY(settings -> {
        settings.mainItemSize = 0.88F;
        settings.mainItemX = -0.075F;
        settings.mainItemY = 0.052F;
        settings.mainItemZ = -0.071F;
        settings.mainItemYaw = 5.0F;
        settings.lowerOnAttackCooldown = false;
    }),
    STEADY(0, false, settings -> settings.mainEquipAnimation = 0),
    STILL(0, false, settings -> {
        settings.mainEquipAnimation = 0;
        settings.mainSwingSpeed = 0;
    });

    public static final int VANILLA_HAND_FOV = 70;

    private final int handSway;
    private final boolean handBobbing;
    private final Consumer<HandSettings> changes;

    HandPresets(Consumer<HandSettings> changes) {
        this(100, true, changes);
    }

    HandPresets(int handSway, boolean handBobbing, Consumer<HandSettings> changes) {
        this.handSway = handSway;
        this.handBobbing = handBobbing;
        this.changes = changes;
    }

    @Override
    public HandSettings build() {
        HandSettings settings = new HandSettings();
        changes.accept(settings);
        return settings;
    }

    @Override
    public void applyToMain() {
        build().writeToConfig();
        ScaleMeConfig.handFov = VANILLA_HAND_FOV;
        ScaleMeConfig.handSway = handSway;
        ScaleMeConfig.handBobbing = handBobbing;
        ScaleMeConfig.customHandEnabled = true;
    }

    @Override
    public boolean viewMatchesConfig() {
        return ScaleMeConfig.handFov == VANILLA_HAND_FOV && ScaleMeConfig.handSway == handSway
                && ScaleMeConfig.handBobbing == handBobbing;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String translationKey() {
        return "scaleme.preset." + id();
    }

    @Override
    public Component label() {
        return Component.translatable(translationKey());
    }

    @Override
    public Component tooltip() {
        return Component.translatable(translationKey() + ".tooltip");
    }
}
