package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.OverrideCode;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.UserHandPresets;
import com.github.kdgaming0.scaleme.util.SwordBlocking;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// Remembers the default of every primitive or enum setting, so new ones need no changes here. Only changes the values
// in memory. runTestWorld deletes the instance's config first, so the values read at startup are the defaults. Override
// files are left alone, so the lists are emptied instead of put back as they were read.
final class TestConfig {
    private static final Map<Field, Object> DEFAULTS = new HashMap<>();

    private TestConfig() {}

    static void captureDefaults() {
        try {
            for (Field field : ScaleMeConfig.class.getFields()) {
                boolean setting = Modifier.isStatic(field.getModifiers()) && !Modifier.isFinal(field.getModifiers())
                        && (field.getType().isPrimitive() || field.getType().isEnum());
                if (setting) DEFAULTS.put(field, field.get(null));
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static void reset() {
        try {
            for (Map.Entry<Field, Object> setting : DEFAULTS.entrySet()) {
                setting.getKey().set(null, setting.getValue());
            }
            for (OverrideCode.Kind<?, ?> kind : OverrideCode.Kind.ALL) kind.list().restore("[]");
            ThirdPersonCamera.resetZoom();
            // Only in memory; a scene that saves a preset writes the instance's file, which runTestWorld deletes.
            Field ownPresets = UserHandPresets.class.getDeclaredField("presets");
            ownPresets.setAccessible(true);
            ownPresets.set(null, new ArrayList<>());
            showBlockPose(false);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    // Shows the sword block pose as if right-click were held, through the settings menu's preview flag.
    static void showBlockPose(boolean shown) {
        try {
            Field preview = SwordBlocking.class.getDeclaredField("preview");
            preview.setAccessible(true);
            preview.setBoolean(null, shown);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
