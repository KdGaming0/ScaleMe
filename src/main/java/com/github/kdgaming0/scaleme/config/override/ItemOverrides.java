package com.github.kdgaming0.scaleme.config.override;

import com.github.kdgaming0.scaleme.config.HandSettings;
import com.github.kdgaming0.scaleme.util.HandOverrides;
import com.google.gson.reflect.TypeToken;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class ItemOverrides {
    private static final OverrideList<ItemOverride, ItemOverride.Entry> LIST = new OverrideList<>("item",
            new TypeToken<List<ItemOverride>>() {
            }.getType(), ItemOverrides::fillMissing, override -> override.settings.repair());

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

    /**
     * A new override holding a copy of the main settings, so nothing looks different until it is changed.
     */
    public static ItemOverride fromMain() {
        ItemOverride override = new ItemOverride();
        override.settings = new HandSettings().loadFromConfig();
        return override;
    }

    public static ItemOverride create(ItemStack item) {
        ItemOverride override = fromMain();
        override.entries.add(ItemOverride.Entry.of(item));
        return LIST.add(override, HandOverrides.plainName(item));
    }

    // Leave fields missing from a hand-edited file null.
    private static void fillMissing(ItemOverride override) {
        if (override.name == null) override.name = "";
        if (override.entries == null) override.entries = new ArrayList<>();
        if (override.settings == null) override.settings = new HandSettings();
        override.settings.fillMissing();
    }
}
