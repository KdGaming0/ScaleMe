package com.github.kdgaming0.scaleme.testmod;

import com.github.kdgaming0.scaleme.compat.OptionalHooks;
import com.github.kdgaming0.scaleme.config.override.OverrideList;
import com.github.kdgaming0.scaleme.config.override.OverrideLists;
import com.github.kdgaming0.scaleme.config.ScaleMeConfig;
import com.github.kdgaming0.scaleme.preset.UserHandPresets;
import com.github.kdgaming0.scaleme.preview.MenuPreview;
import com.github.kdgaming0.scaleme.util.ThirdPersonCamera;
//? if >=1.21.9
import com.github.kdgaming0.scaleme.util.HypixelParty;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
            for (OverrideList<?, ?> kind : OverrideLists.ALL) kind.restore("[]");
            ThirdPersonCamera.resetZoom();
            // Hypixel code only exists on 1.21.9 and newer.
            //? if >=1.21.9
            HypixelParty.onPartyInfo(false, List.of());

            // Only in memory; a scene that saves a preset writes the instance's file, which runTestWorld deletes.
            Field ownPresets = UserHandPresets.class.getDeclaredField("presets");
            ownPresets.setAccessible(true);
            ownPresets.set(null, new ArrayList<>());
            MenuPreview.clear();
            forceHookOff(MenuPreview.VIEW_HOOK, false);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    // Shows the sword block pose as if right-click were held, through the settings menu's preview flag.
    static void showBlockPose(boolean shown) {
        MenuPreview.setBlockPose(shown);
    }

    // Marks an optional hook's feature as turned off, as if another mod had changed its target.
    @SuppressWarnings("unchecked")
    static void forceHookOff(String feature, boolean off) {
        try {
            Field field = OptionalHooks.class.getDeclaredField("OFF");
            field.setAccessible(true);
            Set<String> features = (Set<String>) field.get(null);
            if (off) features.add(feature);
            else features.remove(feature);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
