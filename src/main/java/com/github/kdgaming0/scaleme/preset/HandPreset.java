package com.github.kdgaming0.scaleme.preset;

import com.github.kdgaming0.scaleme.config.HandSettings;
import net.minecraft.network.chat.Component;

public interface HandPreset {
    HandSettings build();

    void applyToMain();

    /**
     * Whether the hand view settings applyToMain writes (hand FOV, sway and bobbing) are what the config has now.
     */
    boolean viewMatchesConfig();

    Component label();

    Component tooltip();
}
