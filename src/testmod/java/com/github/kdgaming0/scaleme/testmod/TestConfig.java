package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.config.ItemOverrides;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

// Remembers the default of every primitive or enum setting, so new ones need no changes here. Only changes the values
// in memory. runTestWorld deletes the instance's config first, so the values read at startup are the defaults.
final class TestConfig {
    private static final Map<Field, Object> DEFAULTS = new HashMap<>();
    // The item overrides of a fresh config: none.
    private static String overrides;

    private TestConfig() {}

    static void captureDefaults() {
        try {
            for (Field field : ScaleMeConfig.class.getFields()) {
                boolean setting = Modifier.isStatic(field.getModifiers()) && !Modifier.isFinal(field.getModifiers())
                        && (field.getType().isPrimitive() || field.getType().isEnum());
                if (setting) DEFAULTS.put(field, field.get(null));
            }
            overrides = ItemOverrides.snapshot();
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
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
