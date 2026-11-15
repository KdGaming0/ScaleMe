package com.github.kdgaming0.scaleme.config;

import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.List;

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

    // Leave fields missing from a hand-edited file null.
    private static void fillMissing(ItemOverride override) {
        if (override.name == null) override.name = "";
        if (override.entries == null) override.entries = new ArrayList<>();
        if (override.settings == null) override.settings = new HandSettings();
        override.settings.fillMissing();
    }
}
