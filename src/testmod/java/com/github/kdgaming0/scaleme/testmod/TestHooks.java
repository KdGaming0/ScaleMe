package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.compat.OptionalHooks;

import java.lang.reflect.Field;
import java.util.Set;

// Marks an optional hook's feature as turned off by setting OptionalHooks' private state, so the shipped mod needs no
// test hook. Only the feature the test added is taken back, never one a real launch turned off.
final class TestHooks {
    private static String added;

    private TestHooks() {}

    static void set(String feature) {
        Set<String> off = off();
        if (added != null) off.remove(added);
        added = feature != null && off.add(feature) ? feature : null;
    }

    @SuppressWarnings("unchecked")
    private static Set<String> off() {
        try {
            Field field = OptionalHooks.class.getDeclaredField("OFF");
            field.setAccessible(true);
            return (Set<String>) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("OptionalHooks changed, update TestHooks", e);
        }
    }
}
