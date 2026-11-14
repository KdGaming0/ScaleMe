package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.ItemOverrides;
import com.github.kdgaming0.scaleme.config.MobOverrides;
import com.github.kdgaming0.scaleme.config.PlayerOverrides;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.config.UserHandPresets;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// Remembers the default of every primitive or enum setting, so new ones need no changes here. Only changes the values
// in memory. runTestWorld deletes the instance's config first, so the values read at startup are the defaults.
final class TestConfig {
    private static final Map<Field, Object> DEFAULTS = new HashMap<>();
    // The item overrides of a fresh config: none.
    private static String overrides;
    private static String mobOverrides;
    private static String playerOverrides;

    private TestConfig() {}

    static void captureDefaults() {
        try {
            for (Field field : ScaleMeConfig.class.getFields()) {
                boolean setting = Modifier.isStatic(field.getModifiers()) && !Modifier.isFinal(field.getModifiers())
                        && (field.getType().isPrimitive() || field.getType().isEnum());
                if (setting) DEFAULTS.put(field, field.get(null));
            }
            overrides = ItemOverrides.snapshot();
            mobOverrides = MobOverrides.snapshot();
            playerOverrides = PlayerOverrides.snapshot();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static void reset() {
        try {
            for (Map.Entry<Field, Object> setting : DEFAULTS.entrySet()) {
                setting.getKey().set(null, setting.getValue());
            }
            ItemOverrides.restore(overrides);
            MobOverrides.restore(mobOverrides);
            PlayerOverrides.restore(playerOverrides);
            ThirdPersonCamera.resetZoom();
            // Only in memory; a scene that saves a preset writes the instance's file, which runTestWorld deletes.
            Field ownPresets = UserHandPresets.class.getDeclaredField("presets");
            ownPresets.setAccessible(true);
            ownPresets.set(null, new ArrayList<>());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
