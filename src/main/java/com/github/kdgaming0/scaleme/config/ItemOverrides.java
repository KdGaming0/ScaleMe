package com.github.kdgaming0.scaleme.config;

import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ItemOverrides {
    private static final OverrideList<ItemOverride, ItemOverride.Entry> LIST = new OverrideList<>("item",
            new TypeToken<List<ItemOverride>>() {
            }.getType(), ItemOverrides::fillMissing);

    private ItemOverrides() {
    }

    public static OverrideList<ItemOverride, ItemOverride.Entry> list() {
        return LIST;
    }

    public static List<ItemOverride> all() {
        return LIST.all();
    }

    public static void changed() {
        LIST.changed();
    }

    public static int revision() {
        return LIST.revision();
    }

    public static String snapshot() {
        return LIST.snapshot();
    }

    public static void restore(String snapshot) {
        LIST.restore(snapshot);
    }

    public static void save() {
        LIST.save();
    }

    // Leave fields missing from a hand-edited file null.
    private static void fillMissing(ItemOverride override) {
        if (override.name == null) override.name = "";
        if (override.entries == null) override.entries = new ArrayList<>();
        override.entries.removeIf(Objects::isNull);
        override.entries.forEach(entry -> {
            if (entry.value == null) entry.value = "";
        });
        if (override.settings == null) override.settings = new HandSettings();
        override.settings.fillMissing();
    }
}
