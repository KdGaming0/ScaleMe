package com.github.kdgaming0.scaleme.util;

import com.github.kdgaming0.scaleme.config.HandSettings;
import net.minecraft.network.chat.Component;

public interface HandPreset {
    HandSettings build();

    void applyToMain();

    Component label();

    Component tooltip();
}
